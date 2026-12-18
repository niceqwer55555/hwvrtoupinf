package dev.pulsar.vr;

import android.util.Log;
import dev.pulsar.vr.HandSync;
import dev.pulsar.vr.Inputs;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class HandRun implements AutoCloseable {
    private int beforeStart;
    private int bridgeFrameSkipped;
    private int bridgeImuSkipped;
    private int busy;
    private int candidates;
    private final File file;
    private final StringBuilder fused;
    private final File fusionFile;
    private final byte[] geometry;
    final GyroHands gyro;
    private final long handle;
    private final float[][] lastAxes;
    private final long[] lastUs;
    private volatile PoseFrame latest;
    private final byte[] left;
    final HandSync.CameraOrigin origin;
    private final ByteBuffer output;
    private Future<?> pending;
    private int processed;
    private final ArrayDeque<Frame> queue;
    private final byte[] right;
    private final StringBuilder rows;
    private int single1;
    private int single2;
    private final byte[] state;
    private final boolean streamOnly;
    final HandSync sync;
    private int total;
    private final Trace trace;
    private final int[] valid;
    private final int[] waiting;
    private final ExecutorService worker;
    private final float[] xy0;
    private final float[] xy1;

    private static native void closeFusion(long j);

    private static native String fit(byte[] bArr, float[] fArr, int i, float[] fArr2, int i2, long j, byte[] bArr2, byte[] bArr3);

    private static native long openFusion(byte[] bArr, byte[] bArr2);

    private static native boolean receive(long j, int i, long j2, float[] fArr);

    private static native int stateSize();

    private static native int update(long j, long j2, long j3, float[] fArr, double[] dArr, byte[] bArr, ByteBuffer byteBuffer);

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class Frame {
        final long ns;
        final byte[] obs = new byte[704];

        Frame(long j) {
            this.ns = j;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public PoseFrame latestPose() {
        return this.latest;
    }

    HandRun(File file, Trace trace, byte[] bArr) throws IOException {
        this(file, trace, bArr, false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public HandRun(File file, Trace trace, byte[] bArr, boolean z) throws IOException {
        this.sync = new HandSync();
        this.queue = new ArrayDeque<>();
        this.output = ByteBuffer.allocateDirect(256).order(ByteOrder.LITTLE_ENDIAN);
        this.lastUs = new long[2];
        this.waiting = new int[2];
        this.valid = new int[2];
        this.lastAxes = new float[2][];
        this.fused = new StringBuilder();
        this.state = new byte[stateSize()];
        this.geometry = new byte[1072];
        this.left = new byte[307200];
        this.right = new byte[307200];
        this.xy0 = new float[128];
        this.xy1 = new float[128];
        this.worker = Executors.newSingleThreadExecutor();
        this.rows = new StringBuilder();
        this.trace = trace;
        this.streamOnly = z;
        this.gyro = z ? new GyroHands(bArr) : null;
        if (file == null) {
            throw new IOException("应用目录不可用");
        }
        DataInputStream dataInputStream = new DataInputStream(new FileInputStream(new File(file, "optical.bin")));
        try {
            dataInputStream.readFully(this.geometry);
            if (dataInputStream.read() != -1) {
                throw new IOException("optical.bin 长度错误");
            }
            dataInputStream.close();
            this.origin = new HandSync.CameraOrigin(this.geometry);
            long nanoTime = System.nanoTime();
            this.file = new File(file, "hands-" + nanoTime + ".txt");
            this.fusionFile = new File(file, "fusion-" + nanoTime + ".txt");
            this.handle = openFusion(bArr, this.geometry);
            if (this.handle == 0) {
                throw new IOException(".82 手柄融合初始化失败");
            }
        } catch (Throwable th) {
            try {
                dataInputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private void drain() throws IOException {
        int i;
        int i2;
        long j;
        while (true) {
            Inputs.Imu poll = this.sync.reports.poll();
            int i3 = 2;
            int i4 = 1;
            if (poll != null) {
                this.sync.samples.add(poll);
                if (poll.hands.length != 2) {
                    if (!this.streamOnly) {
                        throw new IOException("手柄 HID 缺双槽 " + poll.headNs);
                    }
                } else {
                    int i5 = 0;
                    while (i5 < i3) {
                        long j2 = poll.handUs[i5];
                        try {
                            if (poll.awaitingFirstHand(i5, this.lastUs[i5])) {
                                int[] iArr = this.waiting;
                                int i6 = iArr[i5] + i4;
                                iArr[i5] = i6;
                                if (i6 == i4) {
                                    Log.i("Pulsar", "等待手柄首样本 slot=" + i5);
                                }
                                i2 = i5;
                            } else if (j2 == this.lastUs[i5]) {
                                if (this.streamOnly) {
                                    i2 = i5;
                                } else {
                                    for (int i7 = 0; i7 < 6; i7++) {
                                        if (poll.hands[i5][i7] != this.lastAxes[i5][i7]) {
                                            throw new IOException("同一时刻手柄测量不一致 " + i5 + " " + j2);
                                        }
                                    }
                                    i2 = i5;
                                }
                            } else {
                                if (j2 >= this.lastUs[i5]) {
                                    i2 = i5;
                                    if (receive(this.handle, i5, j2, poll.hands[i5])) {
                                        if (this.lastUs[i2] == 0 && this.waiting[i2] > 0) {
                                            j = j2;
                                            Log.i("Pulsar", "手柄首样本 slot=" + i2 + " us=" + j + " empty=" + this.waiting[i2]);
                                        } else {
                                            j = j2;
                                        }
                                        this.lastUs[i2] = j;
                                        this.lastAxes[i2] = poll.hands[i2];
                                    } else {
                                        j2 = j2;
                                    }
                                } else {
                                    i2 = i5;
                                }
                                if (this.streamOnly) {
                                    int i8 = this.bridgeImuSkipped + 1;
                                    this.bridgeImuSkipped = i8;
                                    if (i8 % 50 == 1) {
                                        Log.w("Pulsar", "Bridge 跳过异常手柄 IMU slot=" + i2 + " us=" + j2 + " last=" + this.lastUs[i2] + " skipped=" + this.bridgeImuSkipped);
                                    }
                                } else {
                                    throw new IOException("手柄 IMU 时序或测量异常 " + i2 + " " + j2);
                                }
                            }
                        } catch (IOException e) {
                            i2 = i5;
                            if (this.streamOnly) {
                                int i9 = this.bridgeImuSkipped + 1;
                                this.bridgeImuSkipped = i9;
                                if (i9 % 50 == 1) {
                                    Log.w("Pulsar", "Bridge 跳过异常手柄首包 slot=" + i2 + " err=" + e.getMessage());
                                }
                            } else {
                                throw e;
                            }
                        }
                        i5 = i2 + 1;
                        i3 = 2;
                        i4 = 1;
                    }
                    continue;
                }
            } else {
                while (!this.queue.isEmpty()) {
                    Frame peek = this.queue.peek();
                    int prepare = this.sync.prepare(peek.ns);
                    if (prepare == 0) {
                        return;
                    }
                    if (prepare < 0) {
                        if (this.processed > 0 && !this.streamOnly) {
                            throw new IOException("融合时间覆盖中断 " + peek.ns);
                        }
                        if (this.streamOnly && this.processed > 0) {
                            this.gyro.invalidate(peek.ns);
                        }
                        this.beforeStart++;
                        this.queue.remove();
                    } else if (this.lastUs[0] == 0 || this.lastUs[1] == 0) {
                        this.queue.remove();
                        this.sync.consume(peek.ns);
                        this.beforeStart++;
                    } else {
                        HandSync.Head closingHead = this.sync.closingHead();
                        long j3 = closingHead.future == null ? 0L : closingHead.targetNs - peek.ns;
                        if (closingHead.future == null || j3 > 0) {
                            float[] body = this.origin.body(this.sync.head);
                            int update = update(this.handle, peek.ns, j3, body, this.sync.acc, peek.obs, this.output);
                            if (update == 0) {
                                return;
                            }
                            if (update < 0) {
                                if (this.streamOnly) {
                                    this.gyro.invalidate(peek.ns);
                                    this.queue.remove();
                                    this.sync.consume(peek.ns);
                                    int i10 = this.bridgeFrameSkipped + 1;
                                    this.bridgeFrameSkipped = i10;
                                    if (i10 % 20 == 1) {
                                        Log.w("Pulsar", "Bridge 跳过 HCTracker rc=" + update + " skipped=" + this.bridgeFrameSkipped);
                                    }
                                } else {
                                    throw new IOException("HCTracker " + update + " " + peek.ns);
                                }
                            } else {
                                this.queue.remove();
                                this.sync.consume(peek.ns);
                                if (update == 2) {
                                    if (this.streamOnly && this.processed > 0) {
                                        this.gyro.invalidate(peek.ns);
                                    }
                                    if (this.processed > 0 && !this.streamOnly) {
                                        throw new IOException("手柄 IMU 窗口中断 " + peek.ns);
                                    }
                                    this.beforeStart++;
                                } else {
                                    this.processed++;
                                    PoseFrame poseFrame = new PoseFrame(peek.ns, body, this.output, closingHead.targetNs, closingHead.future);
                                    this.latest = poseFrame;
                                    if (this.streamOnly) {
                                        this.gyro.frame(poseFrame);
                                    } else {
                                        PoseBridge.publishFrame(poseFrame);
                                    }
                                    if (this.processed == 1 || (this.processed % 90 == 0 && this.streamOnly)) {
                                        Log.i("Pulsar", "Bridge 手柄推送 #" + this.processed + " m1=" + poseFrame.model1.active + "/" + poseFrame.model1.valid + " m2=" + poseFrame.model2.active + "/" + poseFrame.model2.valid);
                                    }
                                    if (poseFrame.model1.valid) {
                                        int[] iArr2 = this.valid;
                                        i = 1;
                                        iArr2[0] = iArr2[0] + 1;
                                    } else {
                                        i = 1;
                                    }
                                    if (poseFrame.model2.valid) {
                                        int[] iArr3 = this.valid;
                                        iArr3[i] = iArr3[i] + i;
                                    }
                                    if (!this.streamOnly) {
                                        poseFrame.appendFusion(this.fused);
                                        if (this.trace != null) {
                                            this.trace.timing(poseFrame, closingHead.ns);
                                        }
                                    }
                                }
                            }
                        } else {
                            throw new IOException("预测目标未晚于 B 帧 " + peek.ns);
                        }
                    }
                }
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void submit(Inputs.Stereo stereo) throws Exception {
        if (this.pending != null) {
            if (!this.pending.isDone()) {
                this.busy++;
                return;
            }
            this.pending.get();
        }
        final long j = stereo.timeNs;
        System.arraycopy(stereo.left, 0, this.left, 0, this.left.length);
        System.arraycopy(stereo.right, 0, this.right, 0, this.right.length);
        this.pending = this.worker.submit(new Callable() { // from class: dev.pulsar.vr.HandRun$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                return HandRun.this.m1lambda$submit$0$devpulsarvrHandRun(j);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$submit$0$dev-pulsar-vr-HandRun  reason: not valid java name */
    public /* synthetic */ Object m1lambda$submit$0$devpulsarvrHandRun(long j) throws Exception {
        long nanoTime = System.nanoTime();
        int blobs = KitStream.blobs(this.left, 0L, 0, this.xy0);
        int blobs2 = KitStream.blobs(this.right, 0L, 1, this.xy1);
        long nanoTime2 = System.nanoTime();
        if (blobs < 0 || blobs2 < 0) {
            throw new IOException("FindBlob " + blobs + "/" + blobs2);
        }
        Frame frame = new Frame(j);
        String fit = fit(this.geometry, this.xy0, blobs, this.xy1, blobs2, j, this.state, frame.obs);
        long nanoTime3 = System.nanoTime();
        this.queue.add(frame);
        drain();
        if (this.trace != null) {
            this.trace.points(j, this.xy0, blobs, this.xy1, blobs2);
        }
        if (!this.streamOnly) {
            this.rows.append(j).append(' ').append(blobs).append(' ').append(blobs2).append(' ').append((nanoTime2 - nanoTime) / 1000).append(' ').append((nanoTime3 - nanoTime2) / 1000).append(' ').append(fit).append('\n');
        }
        this.total++;
        if (fit.startsWith("candidate ")) {
            this.candidates++;
            return null;
        } else if (fit.contains(" single1 ")) {
            this.single1++;
            return null;
        } else if (fit.contains(" single2 ")) {
            this.single2++;
            return null;
        } else {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String finish() throws Exception {
        if (this.pending == null) {
            throw new IOException("无 B 帧");
        }
        this.pending.get();
        drain();
        if (!this.streamOnly) {
            FileWriter fileWriter = new FileWriter(this.fusionFile);
            try {
                fileWriter.write(this.fused.toString());
                fileWriter.close();
                fileWriter = new FileWriter(this.file);
                try {
                    fileWriter.write(this.rows.toString());
                    fileWriter.close();
                } finally {
                }
            } finally {
            }
        }
        if (this.streamOnly) {
            return " HCTracker=" + this.processed + " valid=" + this.valid[0] + "/" + this.valid[1] + " skipImu=" + this.bridgeImuSkipped;
        }
        if (this.lastUs[0] == 0 || this.lastUs[1] == 0) {
            throw new IOException("手柄首样本未齐 us=" + this.lastUs[0] + "/" + this.lastUs[1] + " empty=" + this.waiting[0] + "/" + this.waiting[1]);
        }
        if (this.processed == 0) {
            throw new IOException("手柄融合无完整时间窗口，待处理 " + this.queue.size());
        }
        return " HCTracker=" + this.processed + " valid=" + this.valid[0] + "/" + this.valid[1] + " warmup=" + this.beforeStart + " pending=" + this.queue.size() + " " + this.fusionFile.getName() + " Hand candidates=" + this.candidates + "/" + this.total + " single1=" + this.single1 + " single2=" + this.single2 + " busy=" + this.busy + " " + this.file.getName();
    }

    @Override // java.lang.AutoCloseable
    public void close() throws Exception {
        this.worker.shutdown();
        try {
            if (this.pending != null) {
                this.pending.get();
            }
        } finally {
            closeFusion(this.handle);
        }
    }
}

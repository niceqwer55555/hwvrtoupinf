package dev.pulsar.vr;

import dev.pulsar.vr.Inputs;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class Live {
    private static final int MAX = 1000;
    private static final int SLOTS = 3;
    final int N;
    private final ByteBuffer arena;
    final boolean calibrated;
    final byte[] config;
    private final ByteBuffer data;
    final long deadlineNs;
    private long first;
    final ByteBuffer[] frames;
    private final GyroHead gyro;
    HandRun hands;
    private int images;
    private long last;
    final byte[] packets;
    private long prevImage;
    private int released;
    private int releasedReports;
    private int reports;
    final FutureTask<String> result;
    volatile boolean stop;
    final boolean streamOnly;

    private static native ByteBuffer allocateFrames(int i);

    private static native void freeFrames(ByteBuffer byteBuffer);

    private void sendRotation() {
        long time = this.gyro.time();
        if (time == 0 || this.stop) {
            return;
        }
        PoseBridge.publishRotation(time, this.gyro.pose);
    }

    private synchronized void headPose(long j, float f, float f2, float f3, float f4, float f5, float f6, float f7, long j2, float[] fArr) {
        float[] fArr2 = fArr;
        synchronized (this) {
            if (this.hands != null) {
                float[] fArr3 = {f, f2, f3, f4, f5, f6, f7};
                if (fArr2 != null) {
                    fArr2 = this.hands.origin.body(fArr2);
                }
                float[] fArr4 = fArr2;
                if (this.streamOnly && fArr4 != null) {
                    this.gyro.start(fArr4, j2, this.data, this.reports);
                    sendRotation();
                    this.hands.sync.pose(j, fArr3, j2, fArr4);
                    return;
                }
                this.gyro.clear();
                this.hands.sync.pose(j, fArr3, j2, fArr4);
                float[] body = this.hands.origin.body(fArr3);
                PoseBridge.publishHead(j, body[0], body[1], body[2], body[SLOTS], body[4], body[5], body[6], j2, fArr4);
                return;
            }
            PoseBridge.publishHead(j, f, f2, f3, f4, f5, f6, f7, j2, fArr, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void release() {
        freeFrames(this.arena);
    }

    Live(byte[] bArr, Trace trace, int i) throws IOException {
        this(bArr, trace, i, false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Live(final byte[] bArr, final Trace trace, int i, boolean z) throws IOException {
        this.gyro = new GyroHead();
        this.config = bArr;
        this.streamOnly = z;
        int i2 = 0;
        this.calibrated = i != 48;
        this.N = i;
        this.deadlineNs = ((i / 15) + SLOTS) * 1000000000;
        this.frames = new ByteBuffer[this.N];
        this.packets = new byte[80000];
        this.data = ByteBuffer.wrap(this.packets).order(ByteOrder.LITTLE_ENDIAN);
        this.arena = allocateFrames(SLOTS);
        if (this.arena == null) {
            throw new IOException("无法分配帧存储");
        }
        while (i2 < SLOTS) {
            int i3 = i2 + 1;
            this.arena.limit(i3 * 614416);
            this.arena.position(614416 * i2);
            this.frames[i2] = this.arena.slice().order(ByteOrder.LITTLE_ENDIAN);
            i2 = i3;
        }
        for (int i4 = SLOTS; i4 < this.N; i4++) {
            this.frames[i4] = this.frames[i4 % SLOTS];
        }
        this.result = new FutureTask<>(new Callable() { // from class: dev.pulsar.vr.Live$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                return Live.this.m2lambda$new$0$devpulsarvrLive(bArr, trace);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$dev-pulsar-vr-Live  reason: not valid java name */
    public /* synthetic */ String m2lambda$new$0$devpulsarvrLive(byte[] bArr, Trace trace) throws Exception {
        return Main.probe(0, true, bArr, null, this.packets, this.frames, trace == null ? null : trace.poses, this);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public synchronized void imu(byte[] bArr) throws IOException {
        Inputs.Imu imu = new Inputs.Imu(bArr);
        long slamNs = imu.slamNs();
        if (slamNs > this.last && this.reports - this.releasedReports < MAX) {
            if (this.reports == 0) {
                this.first = slamNs;
            }
            this.data.position((this.reports % MAX) * 80);
            for (int i = 0; i < 2; i++) {
                int position = this.data.position();
                this.data.putLong(slamNs).putInt(i).putInt(0).putDouble(imu.headSeconds());
                for (int i2 = 0; i2 < SLOTS; i2++) {
                    this.data.putFloat(imu.head[(i * SLOTS) + i2]);
                }
                this.data.position(position + 40);
            }
            if (this.streamOnly && this.hands != null && !this.stop) {
                this.hands.gyro.imu(imu);
            }
            if (this.hands != null) {
                this.hands.sync.imu(imu);
            }
            PoseBridge.publishImu(slamNs, imu.head, bArr);
            this.reports++;
            this.last = slamNs;
            if (this.streamOnly && this.hands != null && !this.stop) {
                this.gyro.step(slamNs, imu.head[SLOTS], imu.head[4], imu.head[5]);
                if ((this.reports & 7) == 0) {
                    sendRotation();
                }
            }
            return;
        }
        if (!this.streamOnly) {
            throw new IOException("实时 IMU 时序或容量异常 " + this.reports);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public synchronized void image(Inputs.Stereo stereo) throws IOException {
        if (stereo.flag == 0 && this.images != this.N && this.first != 0 && stereo.timeNs > this.first) {
            if (stereo.timeNs > this.prevImage && stereo.timeNs <= this.last) {
                if (this.images - this.released >= SLOTS) {
                    if (!this.streamOnly) {
                        throw new IOException("SLAM 图像队列已满 " + this.images);
                    }
                    return;
                }
                ByteBuffer byteBuffer = this.frames[this.images];
                byteBuffer.clear();
                byteBuffer.putLong(stereo.timeNs).putInt(this.reports * 2).putInt(stereo.exposureUs).put(stereo.left).put(stereo.right);
                this.prevImage = stereo.timeNs;
                this.images++;
                notifyAll();
                return;
            }
            if (!this.streamOnly) {
                throw new IOException("A 帧超出 IMU 时间范围 " + stereo.timeNs + " latest=" + this.last);
            }
        }
    }

    synchronized boolean awaitFrame(int i) throws InterruptedException {
        if (i > 0) {
            this.releasedReports = this.frames[i - 1].getInt(8) / 2;
        }
        this.released = i;
        while (this.images <= i && !this.stop) {
            wait();
        }
        return this.images > i;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public synchronized void close() {
        this.stop = true;
        notifyAll();
    }
}

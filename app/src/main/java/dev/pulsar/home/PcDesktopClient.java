package dev.pulsar.home;

import android.media.MediaCodec;
import android.media.MediaCrypto;
import android.media.MediaFormat;
import android.util.Log;
import android.view.Surface;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
/* loaded from: classes.dex */
public final class PcDesktopClient {
    private static final String TAG = "PulsarPcDesk";
    private MediaCodec codec;
    private Thread netThread;
    private DataOutputStream outStream;
    private Thread ptrThread;
    private volatile boolean running;
    private Socket socket;
    private final Object ptrLock = new Object();
    private final ArrayDeque<PointerEvent> discreteEvents = new ArrayDeque<>(16);
    private boolean hasPendingMove = false;
    private float pendingMoveU = 0.0f;
    private float pendingMoveV = 0.0f;
    private int pendingMoveArg = 0;

    /* loaded from: classes.dex */
    public interface Listener {
        void onConnected(int i, int i2);

        void onStatus(String str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class PointerEvent {
        final int arg;
        final int cmd;
        final float u;
        final float v;

        PointerEvent(int i, float f, float f2, int i2) {
            this.cmd = i;
            this.u = f;
            this.v = f2;
            this.arg = i2;
        }
    }

    public synchronized void connect(String str, final int i, final Surface surface, final Listener listener) {
        disconnect();
        if (str != null && !str.trim().isEmpty() && surface != null) {
            this.running = true;
            final String trim = str.trim();
            this.netThread = new Thread(new Runnable() { // from class: dev.pulsar.home.PcDesktopClient$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    PcDesktopClient.this.m82lambda$connect$0$devpulsarhomePcDesktopClient(listener, trim, i, surface);
                }
            }, "PcDesktopClient");
            this.netThread.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$connect$0$dev-pulsar-home-PcDesktopClient  reason: not valid java name */
    public /* synthetic */ void m82lambda$connect$0$devpulsarhomePcDesktopClient(Listener listener, String str, int i, Surface surface) {
        int readInt;
        long j = 0;
        try {
            if (listener != null) {
                try {
                    listener.onStatus("正在连接电脑桌面 " + str + ":" + i + "...");
                } catch (Exception e) {
                    if (this.running) {
                        Log.w(TAG, "PC stream closed: " + e.getMessage());
                        if (listener != null) {
                            listener.onStatus("电脑桌面断开: " + e.getMessage());
                        }
                    }
                }
            }
            this.socket = new Socket();
            this.socket.setTcpNoDelay(true);
            this.socket.connect(new InetSocketAddress(str, i), 4000);
            DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(this.socket.getInputStream(), 262144));
            synchronized (this) {
                this.outStream = new DataOutputStream(this.socket.getOutputStream());
                startPointerWorkerLocked();
            }
            byte[] bArr = new byte[4];
            dataInputStream.readFully(bArr);
            int i2 = 0;
            if (bArr[0] != 80 || bArr[1] != 72 || bArr[2] != 80 || bArr[3] != 67) {
                throw new IllegalStateException("协议头不匹配");
            }
            int readUnsignedShort = dataInputStream.readUnsignedShort();
            int readUnsignedShort2 = dataInputStream.readUnsignedShort();
            if (listener != null) {
                listener.onConnected(readUnsignedShort, readUnsignedShort2);
                listener.onStatus("已连接电脑桌面 (" + readUnsignedShort + "x" + readUnsignedShort2 + ")");
            }
            MediaFormat createVideoFormat = MediaFormat.createVideoFormat("video/avc", readUnsignedShort, readUnsignedShort2);
            createVideoFormat.setInteger("low-latency", 1);
            this.codec = MediaCodec.createDecoderByType("video/avc");
            this.codec.configure(createVideoFormat, surface, (MediaCrypto) null, 0);
            this.codec.start();
            MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
            byte[] bArr2 = new byte[262144];
            long nanoTime = System.nanoTime();
            while (this.running && (readInt = dataInputStream.readInt()) > 0 && readInt <= 8388608) {
                if (readInt > bArr2.length) {
                    bArr2 = new byte[readInt];
                }
                dataInputStream.readFully(bArr2, i2, readInt);
                int dequeueInputBuffer = this.codec.dequeueInputBuffer(10000L);
                if (dequeueInputBuffer < 0) {
                    j = 0;
                } else {
                    ByteBuffer inputBuffer = this.codec.getInputBuffer(dequeueInputBuffer);
                    if (inputBuffer == null) {
                        j = 0;
                    } else {
                        inputBuffer.clear();
                        inputBuffer.put(bArr2, i2, readInt);
                        j = 0;
                        this.codec.queueInputBuffer(dequeueInputBuffer, 0, readInt, Math.max(0L, (System.nanoTime() - nanoTime) / 1000), 0);
                    }
                }
                while (true) {
                    int dequeueOutputBuffer = this.codec.dequeueOutputBuffer(bufferInfo, 0L);
                    if (dequeueOutputBuffer >= 0) {
                        this.codec.releaseOutputBuffer(dequeueOutputBuffer, true);
                    } else {
                        break;
                    }
                }
            }
        } catch (Exception e) {
            if (this.running) {
                Log.w(TAG, "PC stream closed: " + e.getMessage());
            }
        } finally {
            cleanup();
        }
    }

    private void startPointerWorkerLocked() {
        synchronized (this.ptrLock) {
            this.discreteEvents.clear();
            this.hasPendingMove = false;
        }
        this.ptrThread = new Thread(new Runnable() { // from class: dev.pulsar.home.PcDesktopClient$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                PcDesktopClient.this.m83x18f736c7();
            }
        }, "PcDesktopInputTx");
        this.ptrThread.start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startPointerWorkerLocked$1$dev-pulsar-home-PcDesktopClient  reason: not valid java name */
    public /* synthetic */ void m83x18f736c7() {
        float f;
        int i;
        PointerEvent pointerEvent;
        float f2;
        boolean z;
        DataOutputStream dataOutputStream;
        while (this.running) {
            synchronized (this.ptrLock) {
                while (this.running && this.discreteEvents.isEmpty() && !this.hasPendingMove) {
                    try {
                        this.ptrLock.wait(250L);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                if (!this.running) {
                    return;
                }
                f = 0.0f;
                if (!this.discreteEvents.isEmpty()) {
                    pointerEvent = this.discreteEvents.pollFirst();
                    z = false;
                    i = 0;
                    f2 = 0.0f;
                } else if (!this.hasPendingMove) {
                    i = 0;
                    pointerEvent = null;
                    f2 = 0.0f;
                    z = false;
                } else {
                    f = this.pendingMoveU;
                    float f3 = this.pendingMoveV;
                    i = this.pendingMoveArg;
                    this.hasPendingMove = false;
                    f2 = f3;
                    pointerEvent = null;
                    z = true;
                }
            }
            synchronized (this) {
                dataOutputStream = this.outStream;
            }
            if (dataOutputStream != null) {
                if (pointerEvent != null) {
                    try {
                        dataOutputStream.writeByte(pointerEvent.cmd);
                        dataOutputStream.writeFloat(pointerEvent.u);
                        dataOutputStream.writeFloat(pointerEvent.v);
                        dataOutputStream.writeInt(pointerEvent.arg);
                        dataOutputStream.flush();
                    } catch (Exception e2) {
                    }
                } else if (z) {
                    try {
                        dataOutputStream.writeByte(1);
                        dataOutputStream.writeFloat(f);
                        dataOutputStream.writeFloat(f2);
                        dataOutputStream.writeInt(i);
                        dataOutputStream.flush();
                    } catch (Exception e3) {
                    }
                }
            }
        }
    }

    public void sendPointer(int i, float f, float f2, int i2) {
        if (this.running) {
            synchronized (this.ptrLock) {
                if (i == 1) {
                    this.pendingMoveU = f;
                    this.pendingMoveV = f2;
                    this.pendingMoveArg = i2;
                    this.hasPendingMove = true;
                } else {
                    if (this.discreteEvents.size() >= 16) {
                        this.discreteEvents.pollFirst();
                    }
                    this.discreteEvents.addLast(new PointerEvent(i, f, f2, i2));
                }
                this.ptrLock.notify();
            }
        }
    }

    public synchronized void disconnect() {
        this.running = false;
        synchronized (this.ptrLock) {
            this.discreteEvents.clear();
            this.hasPendingMove = false;
            this.ptrLock.notifyAll();
        }
        cleanup();
        if (this.ptrThread != null) {
            this.ptrThread.interrupt();
            try {
                this.ptrThread.join(300L);
            } catch (InterruptedException e) {
            }
            this.ptrThread = null;
        }
        if (this.netThread != null) {
            try {
                this.netThread.join(400L);
            } catch (InterruptedException e2) {
            }
            this.netThread = null;
        }
    }

    private synchronized void cleanup() {
        if (this.outStream != null) {
            try {
                this.outStream.close();
            } catch (Exception e) {
            }
            this.outStream = null;
        }
        if (this.socket != null) {
            try {
                this.socket.close();
            } catch (Exception e2) {
            }
            this.socket = null;
        }
        if (this.codec != null) {
            try {
                this.codec.stop();
            } catch (Exception e3) {
            }
            try {
                this.codec.release();
            } catch (Exception e4) {
            }
            this.codec = null;
        }
        synchronized (this.ptrLock) {
            this.ptrLock.notifyAll();
        }
    }
}

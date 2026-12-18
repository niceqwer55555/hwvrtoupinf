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
/* loaded from: classes.dex */
public final class PcDesktopClient {
    private static final String TAG = "PulsarPcDesk";
    private MediaCodec codec;
    private Thread netThread;
    private DataOutputStream outStream;
    private volatile boolean running;
    private Socket socket;

    /* loaded from: classes.dex */
    public interface Listener {
        void onConnected(int i, int i2);

        void onStatus(String str);
    }

    public synchronized void connect(String str, final int i, final Surface surface, final Listener listener) {
        disconnect();
        if (str != null && !str.trim().isEmpty() && surface != null) {
            this.running = true;
            final String trim = str.trim();
            this.netThread = new Thread(new Runnable() { // from class: dev.pulsar.home.PcDesktopClient$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    PcDesktopClient.this.m67lambda$connect$0$devpulsarhomePcDesktopClient(listener, trim, i, surface);
                }
            }, "PcDesktopClient");
            this.netThread.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$connect$0$dev-pulsar-home-PcDesktopClient  reason: not valid java name */
    public /* synthetic */ void m67lambda$connect$0$devpulsarhomePcDesktopClient(Listener listener, String str, int i, Surface surface) {
        int readInt;
        ByteBuffer inputBuffer;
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
            }
            byte[] bArr = new byte[4];
            dataInputStream.readFully(bArr);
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
            long j = 0;
            while (this.running && (readInt = dataInputStream.readInt()) > 0 && readInt <= 8388608) {
                if (readInt > bArr2.length) {
                    bArr2 = new byte[readInt];
                }
                dataInputStream.readFully(bArr2, 0, readInt);
                int dequeueInputBuffer = this.codec.dequeueInputBuffer(10000L);
                if (dequeueInputBuffer >= 0 && (inputBuffer = this.codec.getInputBuffer(dequeueInputBuffer)) != null) {
                    inputBuffer.clear();
                    inputBuffer.put(bArr2, 0, readInt);
                    this.codec.queueInputBuffer(dequeueInputBuffer, 0, readInt, j, 0);
                    j += 16666;
                }
                while (true) {
                    int dequeueOutputBuffer = this.codec.dequeueOutputBuffer(bufferInfo, 0L);
                    if (dequeueOutputBuffer >= 0) {
                        this.codec.releaseOutputBuffer(dequeueOutputBuffer, true);
                    }
                }
            }
        } catch (Exception e) {
            if (this.running) {
                Log.w(TAG, "PC stream closed: " + e.getMessage());
                Log.w(TAG, "PC stream error", e);
            }
        } finally {
            cleanup();
        }
    }

    public synchronized void sendPointer(final int i, final float f, final float f2, final int i2) {
        if (this.outStream != null && this.running) {
            new Thread(new Runnable() { // from class: dev.pulsar.home.PcDesktopClient$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    PcDesktopClient.this.m68lambda$sendPointer$1$devpulsarhomePcDesktopClient(i, f, f2, i2);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendPointer$1$dev-pulsar-home-PcDesktopClient  reason: not valid java name */
    public /* synthetic */ void m68lambda$sendPointer$1$devpulsarhomePcDesktopClient(int i, float f, float f2, int i2) {
        try {
            synchronized (this) {
                if (this.outStream == null) {
                    return;
                }
                this.outStream.writeByte(i);
                this.outStream.writeFloat(f);
                this.outStream.writeFloat(f2);
                this.outStream.writeInt(i2);
                this.outStream.flush();
            }
        } catch (Exception e) {
        }
    }

    public synchronized void disconnect() {
        this.running = false;
        cleanup();
        if (this.netThread != null) {
            try {
                this.netThread.join(400L);
            } catch (InterruptedException e) {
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
    }
}

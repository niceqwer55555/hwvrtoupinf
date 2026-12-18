package dev.pulsar.home;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
/* loaded from: classes.dex */
public final class PulsarPoseClient {
    private static final int FLAG_HAND1_ACTIVE = 32;
    private static final int FLAG_HAND1_OK = 2;
    private static final int FLAG_HAND2_ACTIVE = 64;
    private static final int FLAG_HAND2_OK = 4;
    private static final int FLAG_HEAD_6DOF = 1;
    private static final int FLAG_IMU_FRESH = 16;
    private static final int FLAG_PREDICTED = 8;
    private static final int PACKET_SIZE_INPUT = 152;
    private static final int PACKET_SIZE_V1 = 136;
    public static final int PORT = 28082;
    private static final String TAG = "PulsarPoseClient";
    private volatile InputListener inputListener;
    private volatile boolean running;
    private DatagramSocket socket;
    private Thread thread;
    public final Snapshot state = new Snapshot();
    private final int[] prevBtn = new int[2];
    private final long[] lastClickMs = new long[2];
    private long lastStickSwipeMs = 0;

    /* loaded from: classes.dex */
    public interface InputListener {
        void onControllerClick(int i, int i2);

        void onControllerStickSwipe(boolean z);
    }

    /* loaded from: classes.dex */
    public static final class Snapshot {
        public volatile boolean connected;
        public volatile boolean hand1Valid;
        public volatile boolean hand2Valid;
        public volatile boolean head6Dof;
        public volatile float headX;
        public volatile float headY;
        public volatile float headZ;
        public volatile int hz;
        public volatile long lastRxMs;
        public volatile boolean predicted;
    }

    public void setInputListener(InputListener inputListener) {
        this.inputListener = inputListener;
    }

    public static boolean isPulsarInstalled(Context context) {
        try {
            context.getPackageManager().getPackageInfo("dev.pulsar.vr", 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public static boolean launchPulsarBridge(Context context) {
        try {
            Intent intent = new Intent("dev.pulsar.vr.ACTION_BRIDGE_HOME");
            intent.setPackage("dev.pulsar.vr");
            intent.addFlags(268435456);
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            try {
                Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage("dev.pulsar.vr");
                if (launchIntentForPackage != null) {
                    launchIntentForPackage.addFlags(268435456);
                    context.startActivity(launchIntentForPackage);
                    return true;
                }
                return false;
            } catch (Exception e2) {
                return false;
            }
        }
    }

    public synchronized void start() {
        if (this.running) {
            return;
        }
        this.running = true;
        this.thread = new Thread(new Runnable() { // from class: dev.pulsar.home.PulsarPoseClient$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PulsarPoseClient.this.loop();
            }
        }, "PulsarPoseRx");
        this.thread.start();
    }

    public synchronized void stop() {
        this.running = false;
        if (this.socket != null) {
            try {
                this.socket.close();
            } catch (Exception e) {
            }
            this.socket = null;
        }
        this.state.connected = false;
        this.state.head6Dof = false;
        this.state.hand1Valid = false;
        this.state.hand2Valid = false;
        this.state.hz = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:49:0x01d0  */
    /* JADX WARN: Removed duplicated region for block: B:53:0x01d6  */
    /* JADX WARN: Removed duplicated region for block: B:57:0x01f2 A[Catch: Exception -> 0x0319, TryCatch #1 {Exception -> 0x0319, blocks: (B:3:0x0006, B:4:0x004a, B:6:0x004e, B:7:0x0054, B:10:0x0068, B:12:0x006e, B:14:0x0074, B:16:0x007b, B:19:0x008d, B:22:0x00a6, B:26:0x0139, B:30:0x014d, B:32:0x0151, B:34:0x018c, B:36:0x0190, B:37:0x01ac, B:39:0x01b0, B:40:0x01c1, B:47:0x01cc, B:55:0x01d8, B:57:0x01f2, B:60:0x01f8, B:62:0x0228, B:64:0x0234, B:66:0x0266, B:67:0x0269, B:69:0x0281, B:71:0x028b, B:76:0x0296, B:78:0x029c, B:81:0x02a7, B:83:0x02b1, B:89:0x02d0, B:91:0x02e8, B:93:0x02ee, B:94:0x02f3), top: B:107:0x0006, inners: #0 }] */
    /* JADX WARN: Removed duplicated region for block: B:80:0x02a5  */
    /* JADX WARN: Removed duplicated region for block: B:83:0x02b1 A[Catch: Exception -> 0x0319, TryCatch #1 {Exception -> 0x0319, blocks: (B:3:0x0006, B:4:0x004a, B:6:0x004e, B:7:0x0054, B:10:0x0068, B:12:0x006e, B:14:0x0074, B:16:0x007b, B:19:0x008d, B:22:0x00a6, B:26:0x0139, B:30:0x014d, B:32:0x0151, B:34:0x018c, B:36:0x0190, B:37:0x01ac, B:39:0x01b0, B:40:0x01c1, B:47:0x01cc, B:55:0x01d8, B:57:0x01f2, B:60:0x01f8, B:62:0x0228, B:64:0x0234, B:66:0x0266, B:67:0x0269, B:69:0x0281, B:71:0x028b, B:76:0x0296, B:78:0x029c, B:81:0x02a7, B:83:0x02b1, B:89:0x02d0, B:91:0x02e8, B:93:0x02ee, B:94:0x02f3), top: B:107:0x0006, inners: #0 }] */
    /* JADX WARN: Removed duplicated region for block: B:84:0x02b8  */
    /* JADX WARN: Type inference failed for: r4v16 */
    /* JADX WARN: Type inference failed for: r4v2 */
    /* JADX WARN: Type inference failed for: r4v8 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void loop() {
        ByteBuffer byteBuffer = null;
        DatagramPacket datagramPacket = null;
        long j = 0;
        int i = 0;
        char c = 0;
        int i2 = 0;
        int length = 0;
        int i3 = 0;
        long j2 = 0;
        boolean z = false;
        boolean z2 = false;
        boolean z3 = false;
        long j3 = 0;
        try {
            this.socket = new DatagramSocket((SocketAddress) null);
            int i4 = 1;
            this.socket.setReuseAddress(true);
            int i5 = 4;
            this.socket.bind(new InetSocketAddress(InetAddress.getByAddress(new byte[]{Byte.MAX_VALUE, 0, 0, 1}), (int) PORT));
            this.socket.setSoTimeout(500);
            byte[] bArr = new byte[256];
            ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
            DatagramPacket datagramPacket2 = new DatagramPacket(bArr, 256);
            long currentTimeMillis = System.currentTimeMillis();
            char c2 = 0;
            int i6 = 0;
            while (this.running) {
                try {
                    this.socket.receive(datagramPacket2);
                    length = datagramPacket2.getLength();
                } catch (SocketTimeoutException e) {
                    byteBuffer = order;
                    datagramPacket = datagramPacket2;
                    j = currentTimeMillis;
                    i = i6;
                    int i7 = i4;
                    if (System.currentTimeMillis() - this.state.lastRxMs <= 1200) {
                        c = 0;
                        i2 = i7;
                    } else {
                        if (this.state.connected) {
                            DebugLogger.log("PULSAR", "6DoF 位姿流超时断开 (>1200ms)");
                        }
                        c = 0;
                        this.state.connected = false;
                        this.state.head6Dof = false;
                        this.state.hand1Valid = false;
                        this.state.hand2Valid = false;
                        this.state.hz = 0;
                        i2 = i7;
                    }
                }
                if (length < PACKET_SIZE_V1) {
                    byteBuffer = order;
                    datagramPacket = datagramPacket2;
                    j = currentTimeMillis;
                    i = i6;
                    i2 = i4;
                    c = c2;
                } else {
                    if (bArr[c2] != 80 || bArr[i4] != 76 || bArr[2] != 83) {
                        byteBuffer = order;
                        datagramPacket = datagramPacket2;
                        j = currentTimeMillis;
                        i = i6;
                        i3 = i4;
                    } else if (bArr[3] != 82) {
                        byteBuffer = order;
                        datagramPacket = datagramPacket2;
                        j = currentTimeMillis;
                        i = i6;
                        i3 = i4;
                    } else {
                        order.position(i5);
                        if ((order.getShort() & 65535) != i4) {
                            byteBuffer = order;
                            datagramPacket = datagramPacket2;
                            j = currentTimeMillis;
                            i = i6;
                            i2 = i4;
                            c = 0;
                        } else {
                            int i8 = order.getShort() & 65535;
                            order.getInt();
                            long j4 = order.getLong();
                            float f = order.getFloat();
                            float f2 = order.getFloat();
                            float f3 = order.getFloat();
                            float f4 = order.getFloat();
                            float f5 = order.getFloat();
                            float f6 = order.getFloat();
                            float f7 = order.getFloat();
                            float f8 = order.getFloat();
                            float f9 = order.getFloat();
                            float f10 = order.getFloat();
                            float f11 = order.getFloat();
                            float f12 = order.getFloat();
                            float f13 = order.getFloat();
                            float f14 = order.getFloat();
                            int i9 = order.getInt();
                            float f15 = order.getFloat();
                            float f16 = order.getFloat();
                            float f17 = order.getFloat();
                            float f18 = order.getFloat();
                            float f19 = order.getFloat();
                            float f20 = order.getFloat();
                            float f21 = order.getFloat();
                            int i10 = order.getInt();
                            float f22 = order.getFloat();
                            float f23 = order.getFloat();
                            float f24 = order.getFloat();
                            float f25 = order.getFloat();
                            float f26 = order.getFloat();
                            float f27 = order.getFloat();
                            ByteBuffer byteBuffer2 = order;
                            DatagramPacket datagramPacket3 = datagramPacket2;
                            long currentTimeMillis2 = System.currentTimeMillis();
                            long j5 = currentTimeMillis;
                            boolean z4 = !this.state.connected;
                            this.state.lastRxMs = currentTimeMillis2;
                            int i11 = i6;
                            this.state.connected = true;
                            this.state.predicted = (i8 & FLAG_PREDICTED) != 0;
                            if (!z4) {
                                j2 = currentTimeMillis2;
                            } else {
                                j2 = currentTimeMillis2;
                                Log.i(TAG, String.format("Connected to PULSAR 6DoF flags=0x%x head=(%.3f,%.3f,%.3f)", Integer.valueOf(i8), Float.valueOf(f5), Float.valueOf(f6), Float.valueOf(f7)));
                                DebugLogger.logf("PULSAR", "已收到 PULSAR 6DoF 位姿流 flags=0x%x head=(%.3f,%.3f,%.3f)", Integer.valueOf(i8), Float.valueOf(f5), Float.valueOf(f6), Float.valueOf(f7));
                            }
                            if ((i8 & 1) != 0) {
                                this.state.head6Dof = true;
                                this.state.headX = f5;
                                this.state.headY = f6;
                                this.state.headZ = f7;
                                VrEngineNative.feedExternalHead6Dof(j4, f, f2, f3, f4, f5, f6, f7);
                            }
                            if ((i8 & FLAG_IMU_FRESH) != 0) {
                                VrEngineNative.feedImu(j4, f22, f23, f24, f25, f26, f27);
                            }
                            if ((i8 & 34) == 0 && i9 < 1) {
                                z = false;
                                if ((i8 & 68) != 0) {
                                    z2 = true;
                                    if (i10 < 1) {
                                        z3 = false;
                                        this.state.hand1Valid = z;
                                        this.state.hand2Valid = z3;
                                        VrEngineNative.feedExternalHand6Dof(0, z, f8, f9, f10, f11, f12, f13, f14);
                                        VrEngineNative.feedExternalHand6Dof(1, z3, f15, f16, f17, f18, f19, f20, f21);
                                        if (length < PACKET_SIZE_INPUT) {
                                            currentTimeMillis = j2;
                                        } else {
                                            InputListener inputListener = this.inputListener;
                                            int i12 = 0;
                                            while (i12 < 2) {
                                                int i13 = (i12 * FLAG_PREDICTED) + PACKET_SIZE_V1;
                                                int i14 = (bArr[i13] & 255) | ((bArr[i13 + 1] & 255) << FLAG_PREDICTED) | ((bArr[i13 + 2] & 255) << FLAG_IMU_FRESH) | ((bArr[i13 + 3] & 255) << 24);
                                                int i15 = (~this.prevBtn[i12]) & i14;
                                                this.prevBtn[i12] = i14;
                                                if (i15 != 0 && j2 - this.lastClickMs[i12] > 220) {
                                                    this.lastClickMs[i12] = j2;
                                                    Log.i(TAG, String.format("Controller[%d] btn=0x%08x rising=0x%08x", Integer.valueOf(i12), Integer.valueOf(i14), Integer.valueOf(i15)));
                                                    DebugLogger.logf("CTRL", "hand=%d btn=0x%08x", Integer.valueOf(i12), Integer.valueOf(i14));
                                                    if (inputListener != null) {
                                                        inputListener.onControllerClick(i12, i14);
                                                    }
                                                }
                                                short s = (short) (((bArr[i13 + 7] & 255) << FLAG_PREDICTED) | (bArr[i13 + 6] & 255));
                                                if (Math.abs((int) s) <= 14000 || j2 - this.lastStickSwipeMs <= 420) {
                                                    j3 = j2;
                                                } else {
                                                    j3 = j2;
                                                    this.lastStickSwipeMs = j3;
                                                    if (inputListener != null) {
                                                        inputListener.onControllerStickSwipe(s > 0 ? z2 : false);
                                                    }
                                                }
                                                i12++;
                                                j2 = j3;
                                            }
                                            currentTimeMillis = j2;
                                        }
                                        int i16 = i11 + 1;
                                        if (currentTimeMillis - j5 < 1000) {
                                            currentTimeMillis = j5;
                                        } else {
                                            this.state.hz = i16;
                                            i16 = 0;
                                        }
                                        i4 = z2 ? 1 : 0;
                                        order = byteBuffer2;
                                        datagramPacket2 = datagramPacket3;
                                        i5 = 4;
                                        c2 = 0;
                                        i6 = i16;
                                    }
                                } else {
                                    z2 = true;
                                }
                                z3 = z2;
                                this.state.hand1Valid = z;
                                this.state.hand2Valid = z3;
                                VrEngineNative.feedExternalHand6Dof(0, z, f8, f9, f10, f11, f12, f13, f14);
                                VrEngineNative.feedExternalHand6Dof(1, z3, f15, f16, f17, f18, f19, f20, f21);
                                if (length < PACKET_SIZE_INPUT) {
                                }
                                int i162 = i11 + 1;
                                if (currentTimeMillis - j5 < 1000) {
                                }
                                i4 = z2 ? 1 : 0;
                                order = byteBuffer2;
                                datagramPacket2 = datagramPacket3;
                                i5 = 4;
                                c2 = 0;
                                i6 = i162;
                            }
                            z = true;
                            if ((i8 & 68) != 0) {
                            }
                            z3 = z2;
                            this.state.hand1Valid = z;
                            this.state.hand2Valid = z3;
                            VrEngineNative.feedExternalHand6Dof(0, z, f8, f9, f10, f11, f12, f13, f14);
                            VrEngineNative.feedExternalHand6Dof(1, z3, f15, f16, f17, f18, f19, f20, f21);
                            if (length < PACKET_SIZE_INPUT) {
                            }
                            int i1622 = i11 + 1;
                            if (currentTimeMillis - j5 < 1000) {
                            }
                            i4 = z2 ? 1 : 0;
                            order = byteBuffer2;
                            datagramPacket2 = datagramPacket3;
                            i5 = 4;
                            c2 = 0;
                            i6 = i1622;
                        }
                    }
                    c = 0;
                    i2 = i3;
                }
                c2 = c;
                i4 = i2;
                order = byteBuffer;
                datagramPacket2 = datagramPacket;
                currentTimeMillis = j;
                i6 = i;
                i5 = 4;
            }
        } catch (Exception e2) {
            if (this.running) {
                Log.w(TAG, "PoseBridge listener stopped: " + e2.getMessage());
            }
        }
    }
}

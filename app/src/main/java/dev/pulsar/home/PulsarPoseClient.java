package dev.pulsar.home;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
/* loaded from: classes.dex */
public final class PulsarPoseClient {
    private static final int FLAG_HAND1_ACTIVE = 32;
    private static final int FLAG_HAND1_OK = 2;
    private static final int FLAG_HAND2_ACTIVE = 64;
    private static final int FLAG_HAND2_OK = 4;
    private static final int FLAG_HAND_UPDATE = 128;
    private static final int FLAG_HEAD_6DOF = 1;
    private static final int FLAG_PREDICTED = 8;
    private static final int FLAG_SESSION_END = 256;
    private static final int PACKET_SIZE_INPUT = 152;
    private static final int PACKET_SIZE_V1 = 136;
    public static final int PORT = 28082;
    private static final String TAG = "PulsarPoseClient";
    private volatile InputListener inputListener;
    private long lastHandsMs;
    private long lastHeadMs;
    private volatile boolean running;
    private boolean seenFirstHand0;
    private boolean seenFirstHand1;
    private boolean seenFirstHead;
    private boolean seenFirstPkt;
    private DatagramSocket socket;
    private Thread thread;
    public final Snapshot state = new Snapshot();
    private final int[] prevBtn = new int[2];
    private final long[] lastClickMs = new long[2];
    private long lastStickSwipeMs = 0;
    private long lastStickHorizMs = 0;
    private final Object statsLock = new Object();
    private final int[] headGapMsBuf = new int[FLAG_HAND2_ACTIVE];
    private int headGapCount = 0;
    private int windowSeqGaps = 0;
    private int prevSeq = 0;

    /* loaded from: classes.dex */
    public static final class Snapshot {
        public volatile boolean connected;
        public volatile int hand1State;
        public volatile boolean hand1Valid;
        public volatile int hand2State;
        public volatile boolean hand2Valid;
        public volatile boolean head6Dof;
        public volatile float headX;
        public volatile float headY;
        public volatile float headZ;
        public volatile int hz;
        public volatile long lastExpireCheckMonoMs;
        public volatile long lastHeadDeviceNs;
        public volatile long lastHeadRxMonoMs;
        public volatile long lastRxMs;
        public volatile int lastSeq;
        public volatile int packetHz;
        public volatile boolean predicted;
        public volatile int seqGaps;
    }

    /* loaded from: classes.dex */
    public interface InputListener {
        void onControllerClick(int i, int i2);

        void onControllerStickSwipe(boolean z);

        default void onControllerStickHorizontal(int i, boolean z) {
        }

        default void onControllerButtonState(int i, boolean z, int i2) {
        }

        default void onControllerSessionReset() {
        }

        default void onControllerStickAxis(int i, float f, float f2) {
        }
    }

    /* loaded from: classes.dex */
    public static final class LaunchResult {
        public final String detail;
        public final boolean opened;
        public final String userMessage;

        LaunchResult(boolean z, String str, String str2) {
            this.opened = z;
            this.userMessage = str;
            this.detail = str2;
        }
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

    private static String stackTraceOf(Throwable th) {
        if (th == null) {
            return HomePrefs.DEF_CINEMA_URL;
        }
        StringWriter stringWriter = new StringWriter();
        th.printStackTrace(new PrintWriter(stringWriter));
        return stringWriter.toString();
    }

    public static LaunchResult launchPulsarBridgeDetailed(Context context) {
        if (!isPulsarInstalled(context)) {
            DebugLogger.log("PULSAR", "launch failed: package dev.pulsar.vr not installed");
            return new LaunchResult(false, "未安装 PULSAR (dev.pulsar.vr)，不影响单独使用 3DoF", "NameNotFoundException");
        }
        try {
            Intent intent = new Intent("dev.pulsar.vr.ACTION_BRIDGE_HOME");
            intent.setPackage("dev.pulsar.vr");
            intent.addFlags(268435456);
            context.startActivity(intent);
            DebugLogger.log("PULSAR", "已通过 ACTION_BRIDGE_HOME 打开 PULSAR（需在其前台手动启动 6DoF 联动服务）");
            return new LaunchResult(true, "已打开 PULSAR，请在其前台点「启动 6DoF 联动服务」", "ACTION_BRIDGE_HOME");
        } catch (Exception e) {
            String str = e.getClass().getSimpleName() + ": " + e.getMessage();
            Log.w(TAG, "ACTION_BRIDGE_HOME launch failed: " + str);
            DebugLogger.logf("PULSAR", "ACTION_BRIDGE_HOME 启动异常: %s | stack=%s", str, stackTraceOf(e));
            try {
                Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage("dev.pulsar.vr");
                if (launchIntentForPackage == null) {
                    String str2 = "getLaunchIntentForPackage returned null; prior=" + e;
                    DebugLogger.log("PULSAR", "launch fallback failed: " + str2);
                    return new LaunchResult(false, "无法打开 PULSAR：" + e.getClass().getSimpleName(), str2);
                }
                launchIntentForPackage.addFlags(268435456);
                context.startActivity(launchIntentForPackage);
                DebugLogger.logf("PULSAR", "已通过普通桌面入口打开 PULSAR（ACTION_BRIDGE_HOME 失败原因: %s）", e.toString());
                return new LaunchResult(true, "已打开 PULSAR，请在其前台点「启动 6DoF 联动服务」", "LAUNCHER_FALLBACK");
            } catch (Exception e2) {
                String str3 = "bridge=" + e + " | launcher=" + e2;
                Log.w(TAG, "Launcher fallback also failed: " + str3);
                DebugLogger.logf("PULSAR", "PULSAR 两种入口均启动失败: %s | stack=%s", str3, stackTraceOf(e2));
                return new LaunchResult(false, "打开 PULSAR 失败: " + e2.getClass().getSimpleName() + " (" + e2.getMessage() + ")", str3);
            }
        }
    }

    public static boolean launchPulsarBridge(Context context) {
        return launchPulsarBridgeDetailed(context).opened;
    }

    public int[] consumeRxIntervalStats() {
        int i;
        int i2;
        int i3;
        int[] iArr;
        synchronized (this.statsLock) {
            int i4 = this.headGapCount;
            int i5 = this.windowSeqGaps;
            if (i4 <= 0) {
                i = 0;
                i2 = 0;
                i3 = 0;
            } else {
                int[] copyOf = Arrays.copyOf(this.headGapMsBuf, i4);
                Arrays.sort(copyOf);
                int i6 = i4 - 1;
                i2 = copyOf[(i6 * 50) / 100];
                i3 = copyOf[(i6 * 95) / 100];
                i = copyOf[i6];
            }
            this.headGapCount = 0;
            this.windowSeqGaps = 0;
            iArr = new int[]{i4, i2, i3, i, i5};
        }
        return iArr;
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
        Snapshot snapshot = this.state;
        this.state.hand2State = 0;
        snapshot.hand1State = 0;
        this.state.predicted = false;
        Snapshot snapshot2 = this.state;
        this.state.hz = 0;
        snapshot2.packetHz = 0;
    }

    private void resetMilestones() {
        this.seenFirstPkt = false;
        this.seenFirstHead = false;
        this.seenFirstHand0 = false;
        this.seenFirstHand1 = false;
        this.prevSeq = 0;
        InputListener inputListener = this.inputListener;
        boolean z = false;
        for (int i = 0; i < 2; i++) {
            if (this.prevBtn[i] != 0) {
                DebugLogger.logf("CTRL", "sessionReset clearing held hand=%d prevBtn=0x%08x (no synthetic click)", Integer.valueOf(i), Integer.valueOf(this.prevBtn[i]));
                this.prevBtn[i] = 0;
                z = true;
            }
            if (inputListener != null) {
                inputListener.onControllerStickAxis(i, 0.0f, 0.0f);
            }
        }
        if (!z || inputListener == null) {
            return;
        }
        inputListener.onControllerSessionReset();
    }

    private void expire(long j) {
        this.state.lastExpireCheckMonoMs = j;
        if (j - this.lastHeadMs >= 1200) {
            Snapshot snapshot = this.state;
            this.state.predicted = false;
            snapshot.head6Dof = false;
            this.state.hz = 0;
        }
        if (j - this.lastHandsMs >= 1200) {
            Snapshot snapshot2 = this.state;
            this.state.hand2Valid = false;
            snapshot2.hand1Valid = false;
            Snapshot snapshot3 = this.state;
            this.state.hand2State = 0;
            snapshot3.hand1State = 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:101:0x0341  */
    /* JADX WARN: Removed duplicated region for block: B:105:0x0349  */
    /* JADX WARN: Removed duplicated region for block: B:109:0x0358 A[Catch: Exception -> 0x05c3, TryCatch #3 {Exception -> 0x05c3, blocks: (B:3:0x0002, B:4:0x004b, B:6:0x004f, B:7:0x0055, B:10:0x006d, B:12:0x0073, B:14:0x0079, B:16:0x0080, B:19:0x0097, B:22:0x00b4, B:24:0x015e, B:26:0x0166, B:27:0x0179, B:35:0x0188, B:37:0x018e, B:38:0x01d7, B:42:0x01e0, B:46:0x01f7, B:48:0x01fb, B:52:0x0219, B:56:0x0241, B:58:0x0257, B:60:0x025b, B:62:0x0263, B:64:0x0269, B:66:0x026d, B:67:0x027b, B:77:0x0293, B:81:0x02a8, B:83:0x02bf, B:87:0x0308, B:88:0x031d, B:89:0x0328, B:91:0x032c, B:99:0x033d, B:107:0x034c, B:109:0x0358, B:111:0x035f, B:113:0x0365, B:115:0x036c, B:117:0x0370, B:119:0x0374, B:121:0x0394, B:123:0x0398, B:124:0x03b6, B:127:0x03ca, B:130:0x03d0, B:137:0x0402, B:139:0x040a, B:143:0x0427, B:147:0x043d, B:149:0x0442, B:151:0x044e, B:153:0x046f, B:154:0x0472, B:156:0x0494, B:157:0x04b2, B:162:0x04c4, B:164:0x04cc, B:169:0x04d5, B:172:0x04dd, B:174:0x04e5, B:179:0x04ee, B:180:0x04f1, B:183:0x04fc, B:185:0x0507, B:190:0x054a, B:192:0x056d, B:194:0x0573, B:195:0x058a, B:28:0x017a, B:29:0x017f, B:68:0x027c, B:70:0x0283, B:71:0x028d), top: B:208:0x0002 }] */
    /* JADX WARN: Removed duplicated region for block: B:110:0x035e  */
    /* JADX WARN: Removed duplicated region for block: B:113:0x0365 A[Catch: Exception -> 0x05c3, TryCatch #3 {Exception -> 0x05c3, blocks: (B:3:0x0002, B:4:0x004b, B:6:0x004f, B:7:0x0055, B:10:0x006d, B:12:0x0073, B:14:0x0079, B:16:0x0080, B:19:0x0097, B:22:0x00b4, B:24:0x015e, B:26:0x0166, B:27:0x0179, B:35:0x0188, B:37:0x018e, B:38:0x01d7, B:42:0x01e0, B:46:0x01f7, B:48:0x01fb, B:52:0x0219, B:56:0x0241, B:58:0x0257, B:60:0x025b, B:62:0x0263, B:64:0x0269, B:66:0x026d, B:67:0x027b, B:77:0x0293, B:81:0x02a8, B:83:0x02bf, B:87:0x0308, B:88:0x031d, B:89:0x0328, B:91:0x032c, B:99:0x033d, B:107:0x034c, B:109:0x0358, B:111:0x035f, B:113:0x0365, B:115:0x036c, B:117:0x0370, B:119:0x0374, B:121:0x0394, B:123:0x0398, B:124:0x03b6, B:127:0x03ca, B:130:0x03d0, B:137:0x0402, B:139:0x040a, B:143:0x0427, B:147:0x043d, B:149:0x0442, B:151:0x044e, B:153:0x046f, B:154:0x0472, B:156:0x0494, B:157:0x04b2, B:162:0x04c4, B:164:0x04cc, B:169:0x04d5, B:172:0x04dd, B:174:0x04e5, B:179:0x04ee, B:180:0x04f1, B:183:0x04fc, B:185:0x0507, B:190:0x054a, B:192:0x056d, B:194:0x0573, B:195:0x058a, B:28:0x017a, B:29:0x017f, B:68:0x027c, B:70:0x0283, B:71:0x028d), top: B:208:0x0002 }] */
    /* JADX WARN: Removed duplicated region for block: B:114:0x036b  */
    /* JADX WARN: Removed duplicated region for block: B:117:0x0370 A[Catch: Exception -> 0x05c3, TryCatch #3 {Exception -> 0x05c3, blocks: (B:3:0x0002, B:4:0x004b, B:6:0x004f, B:7:0x0055, B:10:0x006d, B:12:0x0073, B:14:0x0079, B:16:0x0080, B:19:0x0097, B:22:0x00b4, B:24:0x015e, B:26:0x0166, B:27:0x0179, B:35:0x0188, B:37:0x018e, B:38:0x01d7, B:42:0x01e0, B:46:0x01f7, B:48:0x01fb, B:52:0x0219, B:56:0x0241, B:58:0x0257, B:60:0x025b, B:62:0x0263, B:64:0x0269, B:66:0x026d, B:67:0x027b, B:77:0x0293, B:81:0x02a8, B:83:0x02bf, B:87:0x0308, B:88:0x031d, B:89:0x0328, B:91:0x032c, B:99:0x033d, B:107:0x034c, B:109:0x0358, B:111:0x035f, B:113:0x0365, B:115:0x036c, B:117:0x0370, B:119:0x0374, B:121:0x0394, B:123:0x0398, B:124:0x03b6, B:127:0x03ca, B:130:0x03d0, B:137:0x0402, B:139:0x040a, B:143:0x0427, B:147:0x043d, B:149:0x0442, B:151:0x044e, B:153:0x046f, B:154:0x0472, B:156:0x0494, B:157:0x04b2, B:162:0x04c4, B:164:0x04cc, B:169:0x04d5, B:172:0x04dd, B:174:0x04e5, B:179:0x04ee, B:180:0x04f1, B:183:0x04fc, B:185:0x0507, B:190:0x054a, B:192:0x056d, B:194:0x0573, B:195:0x058a, B:28:0x017a, B:29:0x017f, B:68:0x027c, B:70:0x0283, B:71:0x028d), top: B:208:0x0002 }] */
    /* JADX WARN: Removed duplicated region for block: B:121:0x0394 A[Catch: Exception -> 0x05c3, TryCatch #3 {Exception -> 0x05c3, blocks: (B:3:0x0002, B:4:0x004b, B:6:0x004f, B:7:0x0055, B:10:0x006d, B:12:0x0073, B:14:0x0079, B:16:0x0080, B:19:0x0097, B:22:0x00b4, B:24:0x015e, B:26:0x0166, B:27:0x0179, B:35:0x0188, B:37:0x018e, B:38:0x01d7, B:42:0x01e0, B:46:0x01f7, B:48:0x01fb, B:52:0x0219, B:56:0x0241, B:58:0x0257, B:60:0x025b, B:62:0x0263, B:64:0x0269, B:66:0x026d, B:67:0x027b, B:77:0x0293, B:81:0x02a8, B:83:0x02bf, B:87:0x0308, B:88:0x031d, B:89:0x0328, B:91:0x032c, B:99:0x033d, B:107:0x034c, B:109:0x0358, B:111:0x035f, B:113:0x0365, B:115:0x036c, B:117:0x0370, B:119:0x0374, B:121:0x0394, B:123:0x0398, B:124:0x03b6, B:127:0x03ca, B:130:0x03d0, B:137:0x0402, B:139:0x040a, B:143:0x0427, B:147:0x043d, B:149:0x0442, B:151:0x044e, B:153:0x046f, B:154:0x0472, B:156:0x0494, B:157:0x04b2, B:162:0x04c4, B:164:0x04cc, B:169:0x04d5, B:172:0x04dd, B:174:0x04e5, B:179:0x04ee, B:180:0x04f1, B:183:0x04fc, B:185:0x0507, B:190:0x054a, B:192:0x056d, B:194:0x0573, B:195:0x058a, B:28:0x017a, B:29:0x017f, B:68:0x027c, B:70:0x0283, B:71:0x028d), top: B:208:0x0002 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void loop() {
        byte[] bArr;
        ByteBuffer byteBuffer;
        DatagramPacket datagramPacket;
        long j;
        int i;
        int i2;
        long j2 = 0;
        char c = 0;
        int length = 0;
        int i3;
        int i4;
        long j3;
        int i5;
        int i6;
        int i7;
        int i8;
        int i9;
        int i10;
        int i11;
        int i12;
        int i13;
        boolean z;
        int i14 = 0;
        boolean z2;
        float f;
        try {
            this.socket = new DatagramSocket((SocketAddress) null);
            char c2 = 1;
            this.socket.setReuseAddress(true);
            int i15 = 4;
            this.socket.bind(new InetSocketAddress(InetAddress.getByAddress(new byte[]{Byte.MAX_VALUE, 0, 0, 1}), (int) PORT));
            this.socket.setSoTimeout(500);
            byte[] bArr2 = new byte[FLAG_SESSION_END];
            ByteBuffer order = ByteBuffer.wrap(bArr2).order(ByteOrder.LITTLE_ENDIAN);
            DatagramPacket datagramPacket2 = new DatagramPacket(bArr2, FLAG_SESSION_END);
            long j4 = 1000000;
            long nanoTime = System.nanoTime() / 1000000;
            char c3 = 0;
            int i16 = 0;
            int i17 = 0;
            while (this.running) {
                try {
                    this.socket.receive(datagramPacket2);
                    length = datagramPacket2.getLength();
                } catch (SocketTimeoutException e) {
                    bArr = bArr2;
                    byteBuffer = order;
                    datagramPacket = datagramPacket2;
                    j = nanoTime;
                    i = i16;
                    i2 = i17;
                    j2 = 1000000;
                    long nanoTime2 = System.nanoTime() / 1000000;
                    expire(nanoTime2);
                    if (nanoTime2 - this.state.lastRxMs <= 1200) {
                        c = 0;
                    } else {
                        if (this.state.connected) {
                            DebugLogger.logf("PULSAR", "UDP 链路超时断开 (>1200ms) lastSeq=%d checkMonoMs=%d", Integer.valueOf(this.state.lastSeq), Long.valueOf(nanoTime2));
                        }
                        c = 0;
                        this.state.connected = false;
                        this.state.head6Dof = false;
                        this.state.hand1Valid = false;
                        this.state.hand2Valid = false;
                        Snapshot snapshot = this.state;
                        this.state.hand2State = 0;
                        snapshot.hand1State = 0;
                        this.state.hz = 0;
                        this.state.packetHz = 0;
                        resetMilestones();
                    }
                }
                if (length < PACKET_SIZE_V1) {
                    bArr = bArr2;
                    byteBuffer = order;
                    datagramPacket = datagramPacket2;
                    j = nanoTime;
                    j2 = j4;
                    c = c3;
                    i = i16;
                    i2 = i17;
                } else if (bArr2[c3] != 80 || bArr2[c2] != 76 || bArr2[2] != 83) {
                    bArr = bArr2;
                    byteBuffer = order;
                    datagramPacket = datagramPacket2;
                    j = nanoTime;
                    i = i16;
                    i2 = i17;
                    c = 0;
                    j2 = 1000000;
                } else if (bArr2[3] != 82) {
                    bArr = bArr2;
                    byteBuffer = order;
                    datagramPacket = datagramPacket2;
                    j = nanoTime;
                    j2 = j4;
                    c = c3;
                    i = i16;
                    i2 = i17;
                } else {
                    order.position(i15);
                    if ((order.getShort() & 65535) != c2) {
                        bArr = bArr2;
                        byteBuffer = order;
                        datagramPacket = datagramPacket2;
                        j = nanoTime;
                        j2 = j4;
                        c = c3;
                        i = i16;
                        i2 = i17;
                    } else {
                        int i18 = order.getShort() & 65535;
                        int i19 = order.getInt();
                        i = i16;
                        long j5 = order.getLong();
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
                        float f15 = order.getFloat();
                        int i20 = order.getInt();
                        float f16 = order.getFloat();
                        float f17 = order.getFloat();
                        float f18 = order.getFloat();
                        float f19 = order.getFloat();
                        float f20 = order.getFloat();
                        float f21 = order.getFloat();
                        float f22 = order.getFloat();
                        datagramPacket = datagramPacket2;
                        int i21 = order.getInt();
                        float f23 = order.getFloat();
                        float f24 = order.getFloat();
                        Float.isNaN(f23 + f24 + order.getFloat() + order.getFloat() + order.getFloat() + order.getFloat());
                        j = nanoTime;
                        nanoTime = System.nanoTime() / 1000000;
                        expire(nanoTime);
                        byteBuffer = order;
                        this.state.lastSeq = i19;
                        if (this.prevSeq <= 0 || i19 <= this.prevSeq + 1) {
                            bArr = bArr2;
                            i2 = i17;
                        } else {
                            int i22 = (i19 - this.prevSeq) - 1;
                            i2 = i17;
                            bArr = bArr2;
                            this.state.seqGaps += i22;
                            synchronized (this.statsLock) {
                                this.windowSeqGaps += i22;
                            }
                        }
                        this.prevSeq = i19;
                        if ((i18 & FLAG_SESSION_END) != 0) {
                            DebugLogger.logf("PULSAR", "收到会话结束包 seq=%d flags=0x%x monoMs=%d（已清理外部原点与双手）", Integer.valueOf(i19), Integer.valueOf(i18), Long.valueOf(nanoTime));
                            Snapshot snapshot2 = this.state;
                            Snapshot snapshot3 = this.state;
                            this.state.predicted = false;
                            snapshot3.head6Dof = false;
                            snapshot2.connected = false;
                            Snapshot snapshot4 = this.state;
                            this.state.hand2Valid = false;
                            snapshot4.hand1Valid = false;
                            Snapshot snapshot5 = this.state;
                            this.state.hand2State = 0;
                            snapshot5.hand1State = 0;
                            Snapshot snapshot6 = this.state;
                            this.state.hz = 0;
                            snapshot6.packetHz = 0;
                            resetMilestones();
                            VrEngineNative.endExternalSession();
                            c2 = 1;
                            c = 0;
                            j2 = 1000000;
                        } else {
                            boolean z3 = !this.state.connected;
                            this.state.lastRxMs = nanoTime;
                            this.state.connected = true;
                            if (!z3) {
                                i3 = i;
                                i4 = i2;
                                j3 = j;
                            } else {
                                j3 = nanoTime;
                                i3 = 0;
                                i4 = 0;
                            }
                            if (!this.seenFirstPkt) {
                                this.seenFirstPkt = true;
                                i6 = i3;
                                i5 = length;
                                i7 = i21;
                                int i23 = i18 & 1;
                                i8 = i20;
                                Log.i(TAG, String.format("First valid PLSR packet seq=%d flags=0x%x (headBit=%d)", Integer.valueOf(i19), Integer.valueOf(i18), Integer.valueOf(i23 != 0 ? 1 : 0)));
                                i9 = i19;
                                DebugLogger.logf("PULSAR", "收到首个合法 UDP 包 seq=%d flags=0x%x monoMs=%d（%s）", Integer.valueOf(i19), Integer.valueOf(i18), Long.valueOf(nanoTime), i23 != 0 ? "含头姿" : "仅IMU/心跳，尚未定位");
                            } else {
                                i5 = length;
                                i6 = i3;
                                i7 = i21;
                                i8 = i20;
                                i9 = i19;
                            }
                            if ((i18 & 1) != 0) {
                                if (this.lastHeadMs <= 0 || nanoTime < this.lastHeadMs || !this.seenFirstHead) {
                                    f = f8;
                                } else {
                                    f = f8;
                                    int min = (int) Math.min(5000L, nanoTime - this.lastHeadMs);
                                    synchronized (this.statsLock) {
                                        if (this.headGapCount < this.headGapMsBuf.length) {
                                            int[] iArr = this.headGapMsBuf;
                                            int i24 = this.headGapCount;
                                            this.headGapCount = i24 + 1;
                                            iArr[i24] = min;
                                        }
                                    }
                                }
                                this.lastHeadMs = nanoTime;
                                this.state.lastHeadRxMonoMs = nanoTime;
                                this.state.lastHeadDeviceNs = j5;
                                i4++;
                                this.state.predicted = (i18 & FLAG_PREDICTED) != 0;
                                this.state.head6Dof = true;
                                this.state.headX = f6;
                                this.state.headY = f7;
                                this.state.headZ = f;
                                if (!this.seenFirstHead) {
                                    this.seenFirstHead = true;
                                    Log.i(TAG, String.format("First valid 6DoF head fix seq=%d devNs=%d pred=%s pos=(%.3f,%.3f,%.3f)", Integer.valueOf(i9), Long.valueOf(j5), Boolean.valueOf(this.state.predicted), Float.valueOf(f6), Float.valueOf(f7), Float.valueOf(f)));
                                    DebugLogger.logf("PULSAR", "首次 6DoF 头姿定位成功 seq=%d devNs=%d monoMs=%d pred=%s pos=(%.3f,%.3f,%.3f)", Integer.valueOf(i9), Long.valueOf(j5), Long.valueOf(nanoTime), this.state.predicted ? "1" : "0", Float.valueOf(f6), Float.valueOf(f7), Float.valueOf(f));
                                }
                                VrEngineNative.feedExternalHead6Dof(j5, f2, f3, f4, f5, f6, f7, f);
                            }
                            if ((i18 & FLAG_HAND_UPDATE) != 0) {
                                this.lastHandsMs = nanoTime;
                                if ((i18 & 34) == 0) {
                                    i13 = i8;
                                    if (i13 < 1) {
                                        z = false;
                                        if ((i18 & 68) != 0) {
                                            i14 = i7;
                                            if (i14 < 1) {
                                                z2 = false;
                                                this.state.hand1Valid = z;
                                                this.state.hand2Valid = z2;
                                                this.state.hand1State = z ? Math.max(1, i13) : 0;
                                                this.state.hand2State = z2 ? Math.max(1, i14) : 0;
                                                if (z && !this.seenFirstHand0) {
                                                    this.seenFirstHand0 = true;
                                                    DebugLogger.logf("PULSAR", "首次收到左手有效姿态 seq=%d devNs=%d state=%d", Integer.valueOf(i9), Long.valueOf(j5), Integer.valueOf(this.state.hand1State));
                                                }
                                                if (z2 && !this.seenFirstHand1) {
                                                    this.seenFirstHand1 = true;
                                                    DebugLogger.logf("PULSAR", "首次收到右手有效姿态 seq=%d devNs=%d state=%d", Integer.valueOf(i9), Long.valueOf(j5), Integer.valueOf(this.state.hand2State));
                                                }
                                                VrEngineNative.feedExternalHand6Dof(0, z, f9, f10, f11, f12, f13, f14, f15);
                                                VrEngineNative.feedExternalHand6Dof(1, z2, f16, f17, f18, f19, f20, f21, f22);
                                            }
                                        } else {
                                            i14 = i7;
                                        }
                                        z2 = true;
                                        this.state.hand1Valid = z;
                                        this.state.hand2Valid = z2;
                                        this.state.hand1State = z ? Math.max(1, i13) : 0;
                                        this.state.hand2State = z2 ? Math.max(1, i14) : 0;
                                        if (z) {
                                            this.seenFirstHand0 = true;
                                            DebugLogger.logf("PULSAR", "首次收到左手有效姿态 seq=%d devNs=%d state=%d", Integer.valueOf(i9), Long.valueOf(j5), Integer.valueOf(this.state.hand1State));
                                        }
                                        if (z2) {
                                            this.seenFirstHand1 = true;
                                            DebugLogger.logf("PULSAR", "首次收到右手有效姿态 seq=%d devNs=%d state=%d", Integer.valueOf(i9), Long.valueOf(j5), Integer.valueOf(this.state.hand2State));
                                        }
                                        VrEngineNative.feedExternalHand6Dof(0, z, f9, f10, f11, f12, f13, f14, f15);
                                        VrEngineNative.feedExternalHand6Dof(1, z2, f16, f17, f18, f19, f20, f21, f22);
                                    }
                                } else {
                                    i13 = i8;
                                }
                                z = true;
                                if ((i18 & 68) != 0) {
                                }
                                z2 = true;
                                this.state.hand1Valid = z;
                                this.state.hand2Valid = z2;
                                this.state.hand1State = z ? Math.max(1, i13) : 0;
                                this.state.hand2State = z2 ? Math.max(1, i14) : 0;
                                if (z) {
                                }
                                if (z2) {
                                }
                                VrEngineNative.feedExternalHand6Dof(0, z, f9, f10, f11, f12, f13, f14, f15);
                                VrEngineNative.feedExternalHand6Dof(1, z2, f16, f17, f18, f19, f20, f21, f22);
                            }
                            if (i5 < PACKET_SIZE_INPUT) {
                                i10 = i4;
                            } else {
                                InputListener inputListener = this.inputListener;
                                int i25 = 0;
                                while (i25 < 2) {
                                    int i26 = (i25 * FLAG_PREDICTED) + PACKET_SIZE_V1;
                                    int i27 = (bArr[i26] & 255) | ((bArr[i26 + 1] & 255) << FLAG_PREDICTED) | ((bArr[i26 + 2] & 255) << 16) | ((bArr[i26 + 3] & 255) << 24);
                                    int i28 = this.prevBtn[i25];
                                    boolean z4 = i28 != 0;
                                    boolean z5 = i27 != 0;
                                    int i29 = (~i28) & i27;
                                    this.prevBtn[i25] = i27;
                                    if (i27 == i28) {
                                        i11 = i26;
                                        i12 = i4;
                                    } else {
                                        i12 = i4;
                                        i11 = i26;
                                        DebugLogger.logf("CTRL", "hand=%d monoMs=%d rawBtn=0x%08x->0x%08x pressed=%d", Integer.valueOf(i25), Long.valueOf(nanoTime), Integer.valueOf(i28), Integer.valueOf(i27), Integer.valueOf(z5 ? 1 : 0));
                                    }
                                    if (z5 != z4 && inputListener != null) {
                                        inputListener.onControllerButtonState(i25, z5, i27);
                                    }
                                    if (i29 != 0 && nanoTime - this.lastClickMs[i25] > 220) {
                                        this.lastClickMs[i25] = nanoTime;
                                        Log.i(TAG, String.format("Controller[%d] btn=0x%08x rising=0x%08x", Integer.valueOf(i25), Integer.valueOf(i27), Integer.valueOf(i29)));
                                        if (inputListener != null) {
                                            inputListener.onControllerClick(i25, i27);
                                        }
                                    }
                                    short s = (short) ((bArr[i11 + 4] & 255) | ((bArr[i11 + 5] & 255) << FLAG_PREDICTED));
                                    short s2 = (short) ((bArr[i11 + 6] & 255) | ((bArr[i11 + 7] & 255) << FLAG_PREDICTED));
                                    if (inputListener != null) {
                                        inputListener.onControllerStickAxis(i25, Math.max(-1.0f, Math.min(1.0f, s / 32767.0f)), Math.max(-1.0f, Math.min(1.0f, s2 / 32767.0f)));
                                    }
                                    int abs = Math.abs((int) s);
                                    int abs2 = Math.abs((int) s2);
                                    if (!z5) {
                                        if (abs2 > 14000 && abs2 >= abs && nanoTime - this.lastStickSwipeMs > 420) {
                                            this.lastStickSwipeMs = nanoTime;
                                            if (inputListener != null) {
                                                inputListener.onControllerStickSwipe(s2 > 0);
                                            }
                                        } else if (abs > 14000 && abs > abs2 && nanoTime - this.lastStickHorizMs > 420) {
                                            this.lastStickHorizMs = nanoTime;
                                            if (inputListener != null) {
                                                inputListener.onControllerStickHorizontal(i25, s > 0);
                                            }
                                        }
                                    }
                                    i25++;
                                    i4 = i12;
                                }
                                i10 = i4;
                            }
                            c2 = 1;
                            int i30 = i6 + 1;
                            long j6 = nanoTime - j3;
                            if (j6 < 1000) {
                                i17 = i10;
                                i16 = i30;
                                nanoTime = j3;
                            } else {
                                float f25 = (float) j6;
                                this.state.hz = Math.round((i10 * 1000.0f) / f25);
                                this.state.packetHz = Math.round((i30 * 1000.0f) / f25);
                                i16 = 0;
                                i17 = 0;
                            }
                            datagramPacket2 = datagramPacket;
                            order = byteBuffer;
                            bArr2 = bArr;
                            i15 = 4;
                            j4 = 1000000;
                            c3 = 0;
                        }
                    }
                }
                c3 = c;
                j4 = j2;
                i16 = i;
                i17 = i2;
                nanoTime = j;
                datagramPacket2 = datagramPacket;
                order = byteBuffer;
                bArr2 = bArr;
                i15 = 4;
            }
        } catch (Exception e2) {
            if (this.running) {
                Log.w(TAG, "PoseBridge listener stopped: " + e2.getMessage());
            }
        }
    }
}

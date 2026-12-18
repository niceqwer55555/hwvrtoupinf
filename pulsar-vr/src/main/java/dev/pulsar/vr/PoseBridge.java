package dev.pulsar.vr;

import dev.pulsar.vr.PoseFrame;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
/* loaded from: classes.dex */
final class PoseBridge {
    static final int FLAG_HAND1_ACTIVE = 32;
    static final int FLAG_HAND1_OK = 2;
    static final int FLAG_HAND2_ACTIVE = 64;
    static final int FLAG_HAND2_OK = 4;
    static final int FLAG_HAND_UPDATE = 128;
    static final int FLAG_HEAD_6DOF = 1;
    static final int FLAG_PREDICTED = 8;
    static final int FLAG_SESSION_END = 256;
    static final int PORT = 28082;
    private static int cachedFlags;
    private static int cachedHand1State;
    private static int cachedHand2State;
    private static long cachedNs;
    private static int imuDiv;
    private static InetAddress loopback;
    private static DatagramPacket packet;
    private static int seq;
    private static DatagramSocket socket;
    private static Trace trace;
    private static final Object LOCK = new Object();
    static final int PACKET_SIZE = 152;
    private static final byte[] raw = new byte[PACKET_SIZE];
    private static final ByteBuffer buf = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
    private static final float[] cachedHead = {0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f};
    private static final float[] cachedHand1 = {0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f};
    private static final float[] cachedHand2 = {0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f};
    private static final float[] cachedImu = new float[6];
    static final int FLAG_IMU_FRESH = 16;
    private static final byte[] cachedCtrlInput = new byte[FLAG_IMU_FRESH];

    PoseBridge() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void record(Trace trace2) {
        synchronized (LOCK) {
            trace = trace2;
        }
    }

    private static boolean ensureSocket() {
        if (socket == null || socket.isClosed()) {
            try {
                loopback = InetAddress.getByAddress(new byte[]{Byte.MAX_VALUE, 0, 0, 1});
                socket = new DatagramSocket();
                packet = new DatagramPacket(raw, (int) PACKET_SIZE, loopback, (int) PORT);
                return true;
            } catch (IOException | SecurityException e) {
                e.printStackTrace();
                return false;
            }
        }
        return true;
    }

    private static void sendLocked(int i, long j) {
        if (ensureSocket()) {
            try {
                buf.clear();
                buf.put((byte) 80).put((byte) 76).put((byte) 83).put((byte) 82);
                buf.putShort((short) 1);
                buf.putShort((short) i);
                ByteBuffer byteBuffer = buf;
                int i2 = seq + FLAG_HEAD_6DOF;
                seq = i2;
                byteBuffer.putInt(i2);
                buf.putLong(j);
                for (int i3 = 0; i3 < 7; i3 += FLAG_HEAD_6DOF) {
                    buf.putFloat(cachedHead[i3]);
                }
                for (int i4 = 0; i4 < 7; i4 += FLAG_HEAD_6DOF) {
                    buf.putFloat(cachedHand1[i4]);
                }
                buf.putInt(cachedHand1State);
                for (int i5 = 0; i5 < 7; i5 += FLAG_HEAD_6DOF) {
                    buf.putFloat(cachedHand2[i5]);
                }
                buf.putInt(cachedHand2State);
                for (int i6 = 0; i6 < 6; i6 += FLAG_HEAD_6DOF) {
                    buf.putFloat(cachedImu[i6]);
                }
                buf.put(cachedCtrlInput, 0, FLAG_IMU_FRESH);
                socket.send(packet);
                if (trace != null) {
                    trace.sent(j, seq, i, cachedHand1State, cachedHand2State);
                }
            } catch (IOException | SecurityException e) {
                e.printStackTrace();
            }
        }
    }

    static void publishImu(long j, float[] fArr) {
        publishImu(j, fArr, null);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void publishImu(long j, float[] fArr, byte[] bArr) {
        if (fArr == null || fArr.length < 6) {
            return;
        }
        synchronized (LOCK) {
            int i = 0;
            System.arraycopy(fArr, 0, cachedImu, 0, 6);
            if (bArr != null && bArr.length >= FLAG_HAND_UPDATE && bArr[48] == FLAG_HAND1_ACTIVE) {
                int i2 = 0;
                while (i < FLAG_PREDICTED) {
                    byte b = bArr[i + 74];
                    byte b2 = bArr[i + 110];
                    if (i < FLAG_HAND2_OK && (cachedCtrlInput[i] != b || cachedCtrlInput[i + FLAG_PREDICTED] != b2)) {
                        i2 = FLAG_HEAD_6DOF;
                    }
                    cachedCtrlInput[i] = b;
                    cachedCtrlInput[i + FLAG_PREDICTED] = b2;
                    i += FLAG_HEAD_6DOF;
                }
                i = i2;
            }
            if (i == 0) {
                int i3 = imuDiv + FLAG_HEAD_6DOF;
                imuDiv = i3;
                if ((i3 & 7) != 0) {
                    return;
                }
            }
            sendLocked((cachedFlags & (-10)) | FLAG_IMU_FRESH, j);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void publishHead(long j, float f, float f2, float f3, float f4, float f5, float f6, float f7, long j2, float[] fArr) {
        publishHead(j, f, f2, f3, f4, f5, f6, f7, j2, fArr, true);
    }

    private static void orientBodyHead() {
        float f = cachedHead[0];
        float f2 = cachedHead[FLAG_HEAD_6DOF];
        float f3 = cachedHead[FLAG_HAND1_OK];
        float f4 = cachedHead[3];
        float sqrt = (float) Math.sqrt(0.5d);
        cachedHead[0] = (f + f2) * sqrt;
        cachedHead[FLAG_HEAD_6DOF] = (f2 - f) * sqrt;
        cachedHead[FLAG_HAND1_OK] = (f3 + f4) * sqrt;
        cachedHead[3] = (f4 - f3) * sqrt;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void publishHead(long j, float f, float f2, float f3, float f4, float f5, float f6, float f7, long j2, float[] fArr, boolean z) {
        synchronized (LOCK) {
            boolean z2 = fArr != null;
            if (z2) {
                try {
                    if (fArr.length != 7 || j2 <= 0) {
                        throw new IllegalArgumentException("无效头姿预测");
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            if ((z2 ? j2 : j) <= cachedNs) {
                return;
            }
            if (z2) {
                System.arraycopy(fArr, 0, cachedHead, 0, 7);
                cachedNs = j2;
                cachedFlags = (cachedFlags | FLAG_HEAD_6DOF | FLAG_PREDICTED) & (-17);
            } else {
                cachedHead[0] = f;
                cachedHead[FLAG_HEAD_6DOF] = f2;
                cachedHead[FLAG_HAND1_OK] = f3;
                cachedHead[3] = f4;
                cachedHead[FLAG_HAND2_OK] = f5;
                cachedHead[5] = f6;
                cachedHead[6] = f7;
                cachedNs = j;
                cachedFlags = (cachedFlags | FLAG_HEAD_6DOF) & (-25);
            }
            if (z) {
                orientBodyHead();
            }
            sendLocked(cachedFlags, cachedNs);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void publishRotation(long j, float[] fArr) {
        synchronized (LOCK) {
            if (j <= cachedNs) {
                return;
            }
            System.arraycopy(fArr, 0, cachedHead, 0, 7);
            orientBodyHead();
            cachedNs = j;
            sendLocked(9, j);
        }
    }

    private static void copyPose(PoseFrame.Pose pose, float[] fArr) {
        fArr[0] = pose.qx;
        fArr[FLAG_HEAD_6DOF] = pose.qy;
        fArr[FLAG_HAND1_OK] = pose.qz;
        fArr[3] = pose.qw;
        fArr[FLAG_HAND2_OK] = pose.x;
        fArr[5] = pose.y;
        fArr[6] = pose.z;
    }

    private static void copyAim(PoseFrame.Pose pose, float[] fArr, float f, float f2, float f3) {
        fArr[0] = ((pose.qw * f) + (pose.qx * f3)) - (pose.qz * f2);
        fArr[FLAG_HEAD_6DOF] = (pose.qw * f2) + (pose.qy * f3) + (pose.qz * f);
        fArr[FLAG_HAND1_OK] = ((pose.qz * f3) + (pose.qx * f2)) - (pose.qy * f);
        fArr[3] = ((pose.qw * f3) - (pose.qx * f)) - (pose.qy * f2);
        fArr[FLAG_HAND2_OK] = pose.x;
        fArr[5] = pose.y;
        fArr[6] = pose.z;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void publishFrame(PoseFrame poseFrame) {
        if (poseFrame == null) {
            return;
        }
        PoseFrame.Prediction prediction = poseFrame.prediction;
        publishFrame(poseFrame, prediction != null ? prediction.model1 : poseFrame.model1.world, prediction != null ? prediction.model2 : poseFrame.model2.world);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void publishHandRotation(long j, PoseFrame.Pose pose, PoseFrame.Pose pose2) {
        synchronized (LOCK) {
            sendHands(j, FLAG_PREDICTED, pose, cachedHand1State, pose2, cachedHand2State);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void publishFrame(PoseFrame poseFrame, PoseFrame.Pose pose, PoseFrame.Pose pose2) {
        int i;
        synchronized (LOCK) {
            PoseFrame.Prediction prediction = poseFrame.prediction;
            PoseFrame.Pose pose3 = prediction != null ? prediction.head : poseFrame.head;
            long j = prediction != null ? prediction.deviceNs : poseFrame.deviceNs;
            int i2 = prediction != null ? FLAG_PREDICTED : 0;
            if (j <= cachedNs) {
                i = i2;
            } else {
                copyPose(pose3, cachedHead);
                orientBodyHead();
                cachedNs = j;
                i = i2 | FLAG_HEAD_6DOF;
            }
            sendHands(j, i, pose, poseFrame.model1.valid ? FLAG_HAND1_OK : FLAG_HEAD_6DOF, pose2, poseFrame.model2.valid ? FLAG_HAND1_OK : FLAG_HEAD_6DOF);
        }
    }

    private static void sendHands(long j, int i, PoseFrame.Pose pose, int i2, PoseFrame.Pose pose2, int i3) {
        cachedHand1State = pose == null ? 0 : i2;
        cachedHand2State = pose2 != null ? i3 : 0;
        if (cachedHand1State != 0) {
            copyAim(pose, cachedHand1, -0.00117071f, 0.8763382f, 0.48169497f);
            i |= FLAG_HAND1_ACTIVE;
            if (i2 == FLAG_HAND1_OK) {
                i |= FLAG_HAND1_OK;
            }
        }
        if (cachedHand2State != 0) {
            copyAim(pose2, cachedHand2, -0.04813974f, 0.7932669f, 0.60696805f);
            i |= FLAG_HAND2_ACTIVE;
            if (i3 == FLAG_HAND1_OK) {
                i |= FLAG_HAND2_OK;
            }
        }
        cachedFlags = i;
        sendLocked(i | FLAG_HAND_UPDATE, j);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void invalidateHands(long j) {
        synchronized (LOCK) {
            cachedFlags = 0;
            cachedHand2State = 0;
            cachedHand1State = 0;
            sendLocked(FLAG_HAND_UPDATE, j);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void reset() {
        synchronized (LOCK) {
            cachedFlags = 0;
            cachedHand1State = 0;
            cachedHand2State = 0;
            if (cachedNs != 0) {
                sendLocked(FLAG_SESSION_END, cachedNs);
            }
            cachedNs = 0L;
            trace = null;
            imuDiv = 0;
            Arrays.fill(cachedCtrlInput, (byte) 0);
        }
    }
}

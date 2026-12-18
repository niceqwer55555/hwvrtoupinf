package dev.pulsar.vr;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
/* loaded from: classes.dex */
final class Inputs {
    static final int FRAME = 615680;
    static final int META = 614400;
    static final int REPORT = 128;

    Inputs() {
    }

    /* loaded from: classes.dex */
    static final class Stereo {
        int exposureUs;
        int flag;
        int rawIndex;
        long timeNs;
        final byte[] left = new byte[307200];
        final byte[] right = new byte[307200];

        /* JADX INFO: Access modifiers changed from: package-private */
        public void decode(byte[] bArr) {
            if (bArr.length != Inputs.FRAME) {
                throw new IllegalArgumentException("需要完整的 1280×481 灰度帧");
            }
            ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
            long j = order.getLong(Inputs.META);
            if (j <= 0) {
                throw new IllegalArgumentException("图像时间无效");
            }
            this.timeNs = j;
            this.exposureUs = order.getShort(614422) & 65535;
            this.rawIndex = order.getShort(614418) & 65535;
            this.flag = bArr[614428] & 255;
            for (int i = 0; i < 480; i++) {
                int i2 = i * 1280;
                int i3 = i * 640;
                System.arraycopy(bArr, i2, this.left, i3, 640);
                System.arraycopy(bArr, i2 + 640, this.right, i3, 640);
            }
        }
    }

    /* loaded from: classes.dex */
    static final class Imu {
        final float[] handSeconds;
        final long[] handUs;
        final float[][] hands;
        final float[] head = new float[6];
        final long headNs;

        /* JADX INFO: Access modifiers changed from: package-private */
        public double headSeconds() {
            return ((float) this.headNs) / 1.0E9f;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public long slamNs() {
            return (long) (headSeconds() * 1.0E9d);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public byte[] slamBody(int i) {
            if (i == 0 || i == 1) {
                ByteBuffer order = ByteBuffer.allocate(32).order(ByteOrder.LITTLE_ENDIAN);
                order.putInt(i).putDouble(8, headSeconds());
                for (int i2 = 0; i2 < 3; i2++) {
                    order.putFloat((i2 * 4) + 16, this.head[(3 * i) + i2]);
                }
                return order.array();
            }
            throw new IllegalArgumentException("头显 IMU 类型错误");
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public long controllerNs(int i) {
            return (long) (this.handSeconds[i] * 1.0E9d);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public byte[] opticalBody(int i) {
            ByteBuffer order = ByteBuffer.allocate(56).order(ByteOrder.LITTLE_ENDIAN);
            order.put((byte) 1).put((byte) (i + 48)).putLong(8, controllerNs(i));
            for (int i2 = 0; i2 < 6; i2++) {
                order.putFloat((i2 * 4) + 16, this.hands[i][i2]);
            }
            order.putFloat(40, 1.0f).putFloat(44, 0.0f).putFloat(48, 0.0f).putFloat(52, 0.0f);
            return order.array();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public byte[] orientationBody(int i) {
            ByteBuffer order = ByteBuffer.allocate(48).order(ByteOrder.LITTLE_ENDIAN);
            order.put((byte) 1).put((byte) (i + 48));
            order.putFloat(4, (float) (this.handSeconds[i] * 1000.0d)).putFloat(8, 25.0f);
            for (int i2 = 0; i2 < 9; i2++) {
                order.putFloat((i2 * 4) + 12, this.hands[i][i2]);
            }
            return order.array();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public boolean awaitingFirstHand(int i, long j) throws IOException {
            int i2 = 0;
            if (this.handUs[i] > 0) {
                return false;
            }
            if (j == 0 && this.handUs[i] == 0) {
                while (i2 < 6 && this.hands[i][i2] == 0.0f) {
                    i2++;
                }
                if (i2 == 6) {
                    return true;
                }
            }
            throw new IOException("手柄 IMU 时间无效 " + i + " " + this.handUs[i] + " 上次 " + j);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public Imu(byte[] bArr) {
            float f;
            float f2;
            float intBitsToFloat;
            if (bArr.length != Inputs.REPORT || bArr[20] != 0 || bArr[27] != 1) {
                throw new IllegalArgumentException("报告长度或头显 IMU 类型不匹配");
            }
            ByteBuffer wrap = ByteBuffer.wrap(bArr);
            this.headNs = wrap.getLong(12);
            if (this.headNs <= 0) {
                throw new IllegalArgumentException("头显时间无效");
            }
            int i = 0;
            while (true) {
                if (i >= 6) {
                    break;
                }
                int i2 = i % 3;
                int i3 = wrap.getShort((i < 3 ? 21 : 28) + (i2 != 0 ? i2 == 1 ? 0 : 4 : 2));
                i3 = i2 == 0 ? -i3 : i3;
                float[] fArr = this.head;
                if (i < 3) {
                    f2 = i3 * Float.intBitsToFloat(964680256);
                    intBitsToFloat = 9.8f;
                } else {
                    f2 = i3 * 0.07f;
                    intBitsToFloat = Float.intBitsToFloat(1016003125);
                }
                fArr[i] = f2 * intBitsToFloat;
                i++;
            }
            int i4 = bArr[48] == 32 ? 2 : 0;
            this.hands = (float[][]) Array.newInstance(Float.TYPE, i4, 9);
            this.handSeconds = new float[i4];
            this.handUs = new long[i4];
            int i5 = 0;
            while (i5 < i4) {
                int i6 = i5 * 36;
                long j = wrap.order(ByteOrder.BIG_ENDIAN).getInt(i6 + 50) & 4294967295L;
                float f3 = ((float) j) / 1000000.0f;
                int i7 = bArr[i6 + 72] & 255;
                int i8 = i4;
                this.handUs[i5] = i7 != 0 ? j * i7 : j;
                this.handSeconds[i5] = i7 != 0 ? f3 * i7 : f3;
                wrap.order(ByteOrder.LITTLE_ENDIAN);
                int i9 = 0;
                while (i9 < 9) {
                    short s = wrap.getShort(i6 + 54 + (i9 * 2));
                    float[] fArr2 = this.hands[i5];
                    if (i9 < 6) {
                        f = s * Float.intBitsToFloat(i9 < 3 ? 1000138763 : 990617684);
                    } else {
                        f = (((s & 65535) - 32767) * 100.0f) / 1024.0f;
                    }
                    fArr2[i9] = f;
                    i9++;
                }
                i5++;
                i4 = i8;
            }
        }
    }

    /* loaded from: classes.dex */
    static final class Calibration {
        private final int id;
        private int next = 1;
        private final ByteArrayOutputStream parts = new ByteArrayOutputStream();
        private int total;

        /* JADX INFO: Access modifiers changed from: package-private */
        public Calibration(int i) {
            if (i != 129 && i != 131 && i != 130) {
                throw new IllegalArgumentException("未知标定设备");
            }
            this.id = i;
        }

        private int check(byte[] bArr, int i) {
            if (bArr.length < 49 || (bArr[45] & 255) != this.id || (bArr[48] & 255) != i) {
                throw new IllegalArgumentException("标定设备或命令不匹配");
            }
            int i2 = bArr[47] & 255;
            if (i2 == 0 || i2 + 49 > bArr.length) {
                throw new IllegalArgumentException("标定长度错误");
            }
            return i2;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public byte[] hash(byte[] bArr) {
            return Arrays.copyOfRange(bArr, 49, check(bArr, 42) + 49);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public void add(byte[] bArr) {
            int check = check(bArr, 41);
            if (check < 4 || (bArr[44] & 255) != Inputs.REPORT) {
                throw new IllegalArgumentException("标定包头错误");
            }
            int i = bArr[49] & 255;
            int i2 = bArr[50] & 255;
            if (i2 != this.next || i2 > i || (this.next > 1 && i != this.total)) {
                throw new IllegalArgumentException("标定包序号或总数错误，期望 " + this.next + "，收到 " + i2);
            }
            this.total = i;
            this.parts.write(bArr, 51, check - 3);
            this.next++;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public byte[] finish() {
            if (this.total == 0 || this.next != this.total + 1) {
                throw new IllegalStateException("标定分包不完整");
            }
            return this.parts.toByteArray();
        }
    }
}

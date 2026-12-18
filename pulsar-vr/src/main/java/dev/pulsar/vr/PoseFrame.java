package dev.pulsar.vr;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
/* loaded from: classes.dex */
public final class PoseFrame {
    public final long deviceNs;
    public final Pose head;
    public final Hand model1;
    public final Hand model2;
    public final Prediction prediction;

    /* loaded from: classes.dex */
    public static final class Prediction {
        public final long deviceNs;
        public final Pose head;
        public final Pose model1;
        public final Pose model2;

        private Prediction(long j, float[] fArr, ByteBuffer byteBuffer) {
            this.deviceNs = j;
            this.head = new Pose(fArr[0], fArr[1], fArr[2], fArr[3], fArr[4], fArr[5], fArr[6]);
            this.model1 = target(byteBuffer, 192);
            this.model2 = target(byteBuffer, 224);
        }

        private static Pose target(ByteBuffer byteBuffer, int i) {
            if (byteBuffer.getInt(i + 28) == 0) {
                return null;
            }
            byteBuffer.position(i);
            return new Pose(byteBuffer);
        }
    }

    /* loaded from: classes.dex */
    public static final class Pose {
        public final float qw;
        public final float qx;
        public final float qy;
        public final float qz;
        public final float x;
        public final float y;
        public final float z;

        /* JADX INFO: Access modifiers changed from: package-private */
        public Pose(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
            double d = f;
            double d2 = f2;
            double d3 = (d * d) + (d2 * d2);
            double d4 = f3;
            double d5 = d3 + (d4 * d4);
            double d6 = f4;
            if (Math.abs((d5 + (d6 * d6)) - 1.0d) > 0.001d || !Float.isFinite(f5) || !Float.isFinite(f6) || !Float.isFinite(f7)) {
                throw new IllegalArgumentException("无效的 6DoF 位姿");
            }
            this.qx = f;
            this.qy = f2;
            this.qz = f3;
            this.qw = f4;
            this.x = f5;
            this.y = f6;
            this.z = f7;
        }

        private Pose(ByteBuffer byteBuffer) {
            this(byteBuffer.getFloat(), byteBuffer.getFloat(), byteBuffer.getFloat(), byteBuffer.getFloat(), byteBuffer.getFloat(), byteBuffer.getFloat(), byteBuffer.getFloat());
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public Pose compose(Pose pose) {
            float f = ((this.qy * pose.z) - (this.qz * pose.y)) * 2.0f;
            float f2 = ((this.qz * pose.x) - (this.qx * pose.z)) * 2.0f;
            float f3 = ((this.qx * pose.y) - (this.qy * pose.x)) * 2.0f;
            return new Pose((((this.qw * pose.qx) + (this.qx * pose.qw)) + (this.qy * pose.qz)) - (this.qz * pose.qy), (((this.qw * pose.qy) + (this.qy * pose.qw)) + (this.qz * pose.qx)) - (this.qx * pose.qz), (((this.qw * pose.qz) + (this.qz * pose.qw)) + (this.qx * pose.qy)) - (this.qy * pose.qx), (((this.qw * pose.qw) - (this.qx * pose.qx)) - (this.qy * pose.qy)) - (this.qz * pose.qz), (((this.x + pose.x) + (this.qw * f)) + (this.qy * f3)) - (this.qz * f2), (((this.y + pose.y) + (this.qw * f2)) + (this.qz * f)) - (this.qx * f3), (((this.z + pose.z) + (this.qw * f3)) + (this.qx * f2)) - (this.qy * f));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void append(StringBuilder sb) {
            sb.append(' ').append(this.qx).append(' ').append(this.qy).append(' ').append(this.qz).append(' ').append(this.qw).append(' ').append(this.x).append(' ').append(this.y).append(' ').append(this.z);
        }
    }

    /* loaded from: classes.dex */
    public static final class Hand {
        public final boolean active;
        public final double dtSeconds;
        public final double endSeconds;
        public final int loss;
        public final Pose predictedWorld;
        private final Pose relative;
        public final double startSeconds;
        public final boolean valid;
        public final Pose world;

        private Hand(Pose pose, ByteBuffer byteBuffer, int i) {
            byteBuffer.position(i);
            this.active = byteBuffer.getInt() != 0;
            this.valid = byteBuffer.getInt() != 0;
            this.loss = byteBuffer.getInt();
            this.relative = this.active ? new Pose(byteBuffer) : null;
            this.world = this.active ? pose.compose(this.relative) : null;
            byteBuffer.position(i + 40);
            this.dtSeconds = byteBuffer.getDouble();
            this.startSeconds = byteBuffer.getDouble();
            this.endSeconds = byteBuffer.getDouble();
            boolean z = byteBuffer.getInt(i + 92) != 0;
            if ((this.valid && !this.active) || !Double.isFinite(this.dtSeconds) || (z && (!this.active || !Double.isFinite(this.endSeconds) || this.endSeconds <= this.startSeconds || this.endSeconds - this.startSeconds > 0.5d))) {
                throw new IllegalArgumentException("手柄状态或预测时间无效 model=" + ((i / 96) + 1) + " active=" + this.active + " valid=" + this.valid + " loss=" + this.loss + " dt=" + this.dtSeconds + " predicted=" + z + " start=" + this.startSeconds + " end=" + this.endSeconds);
            }
            this.predictedWorld = z ? new Pose(byteBuffer) : null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void append(StringBuilder sb, long j, int i) {
            sb.append(j).append(' ').append(i).append(' ').append(this.active ? 1 : 0).append(' ').append(this.valid ? 1 : 0).append(' ').append(this.loss);
            if (this.active) {
                this.relative.append(sb);
            }
            sb.append(' ').append(this.dtSeconds).append(' ').append(this.predictedWorld != null ? 1 : 0);
            if (this.active) {
                sb.append(' ').append(this.startSeconds).append(' ').append(this.endSeconds);
            }
            if (this.predictedWorld != null) {
                this.predictedWorld.append(sb);
            }
            sb.append('\n');
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public PoseFrame(long j, float[] fArr, ByteBuffer byteBuffer, long j2, float[] fArr2) {
        if (j <= 0 || fArr.length != 7 || byteBuffer.capacity() != 256) {
            throw new IllegalArgumentException("位姿帧输入错误");
        }
        this.deviceNs = j;
        this.head = new Pose(fArr[0], fArr[1], fArr[2], fArr[3], fArr[4], fArr[5], fArr[6]);
        ByteBuffer order = byteBuffer.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        this.model1 = new Hand(this.head, order, 0);
        this.model2 = new Hand(this.head, order, 96);
        if (fArr2 != null && (j2 <= j || fArr2.length != 7)) {
            throw new IllegalArgumentException("共同预测时刻或头姿无效");
        }
        this.prediction = fArr2 != null ? new Prediction(j2, fArr2, order) : null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void appendFusion(StringBuilder sb) {
        this.model1.append(sb, this.deviceNs, 1);
        this.model2.append(sb, this.deviceNs, 2);
    }
}

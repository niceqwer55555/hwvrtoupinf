package dev.pulsar.vr;

import dev.pulsar.vr.Inputs;
import dev.pulsar.vr.PoseFrame;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.Iterator;
/* loaded from: classes.dex */
final class GyroHands {
    private static final long WINDOW = 133333333;
    private long lastFrame;
    private final Slot left;
    private long now;
    private final Slot right;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class Rate {
        final long ns;
        final double x;
        final double y;
        final double z;

        Rate(long j, float[] fArr, PoseFrame.Pose pose) {
            this.ns = j;
            double d = fArr[3];
            double d2 = fArr[4];
            double d3 = fArr[5];
            double d4 = ((pose.qy * d3) - (pose.qz * d2)) * 2.0d;
            double d5 = ((pose.qz * d) - (pose.qx * d3)) * 2.0d;
            double d6 = ((pose.qx * d2) - (pose.qy * d)) * 2.0d;
            this.x = ((d + (pose.qw * d4)) + (pose.qy * d6)) - (pose.qz * d5);
            this.y = ((d2 + (pose.qw * d5)) + (pose.qz * d4)) - (pose.qx * d6);
            this.z = ((d3 + (pose.qw * d6)) + (pose.qx * d5)) - (pose.qy * d4);
        }
    }

    /* loaded from: classes.dex */
    static final class Slot {
        PoseFrame.Pose from;
        long lastReport;
        long moveStart;
        PoseFrame.Pose pose;
        final ArrayDeque<Rate> samples = new ArrayDeque<>();
        long span;
        final PoseFrame.Pose thi;
        PoseFrame.Pose to;

        Slot(ByteBuffer byteBuffer, int i) {
            byteBuffer.position((i * 3096) + 4192);
            this.thi = new PoseFrame.Pose((float) byteBuffer.getDouble(), (float) byteBuffer.getDouble(), (float) byteBuffer.getDouble(), (float) byteBuffer.getDouble(), 0.0f, 0.0f, 0.0f);
        }

        private void rotate(Rate rate, Rate rate2, long j) {
            double d = (rate2.ns - j) / (rate2.ns - rate.ns);
            double d2 = (rate2.ns - j) * 1.0E-9d;
            double d3 = (rate2.x + ((rate.x - rate2.x) * d * 0.5d)) * d2;
            double d4 = (rate2.y + ((rate.y - rate2.y) * d * 0.5d)) * d2;
            double d5 = (rate2.z + ((rate.z - rate2.z) * d * 0.5d)) * d2;
            double sqrt = Math.sqrt((d3 * d3) + (d4 * d4) + (d5 * d5));
            if (sqrt == 0.0d) {
                return;
            }
            double d6 = sqrt * 0.5d;
            double sin = Math.sin(d6) / sqrt;
            this.pose = this.pose.compose(new PoseFrame.Pose((float) (d3 * sin), (float) (d4 * sin), (float) (d5 * sin), (float) Math.cos(d6), 0.0f, 0.0f, 0.0f));
        }

        boolean sample(long j, long j2, float[] fArr) {
            Rate peekLast = this.samples.peekLast();
            long j3 = j2 * 1000;
            if (peekLast != null && j3 == peekLast.ns) {
                return false;
            }
            if (j3 == 0 || (peekLast != null && j3 < peekLast.ns)) {
                boolean z = this.pose != null;
                this.pose = null;
                return z;
            }
            Rate rate = new Rate(j3, fArr, this.thi);
            this.samples.add(rate);
            this.lastReport = j;
            while (j3 - this.samples.peekFirst().ns > 500000000) {
                this.samples.remove();
            }
            if (this.pose == null) {
                return false;
            }
            if (j3 - peekLast.ns > GyroHands.WINDOW) {
                this.pose = null;
            } else {
                rotate(peekLast, rate, peekLast.ns);
                if (this.to != null) {
                    translate(j3);
                }
            }
            return true;
        }

        private void translate(long j) {
            float min = Math.min(1.0f, ((float) (j - this.moveStart)) / ((float) this.span));
            float f = min + (min * min * (1.0f - min));
            this.pose = new PoseFrame.Pose(this.pose.qx, this.pose.qy, this.pose.qz, this.pose.qw, ((this.to.x - this.from.x) * f) + this.from.x, ((this.to.y - this.from.y) * f) + this.from.y, ((this.to.z - this.from.z) * f) + this.from.z);
        }

        void update(PoseFrame.Hand hand, PoseFrame.Pose pose, long j) {
            if (!hand.valid) {
                this.to = null;
                if (this.pose != null) {
                    float f = this.pose.qx;
                    float f2 = this.pose.qy;
                    float f3 = this.pose.qz;
                    float f4 = this.pose.qw;
                    float sqrt = (float) Math.sqrt((f * f) + (f2 * f2) + (f3 * f3) + (f4 * f4));
                    this.pose = new PoseFrame.Pose(f / sqrt, f2 / sqrt, f3 / sqrt, f4 / sqrt, this.pose.x, this.pose.y, this.pose.z);
                    return;
                }
                return;
            }
            track(pose, Math.round(hand.startSeconds * 1.0E9d) + j, hand.predictedWorld, Math.round(hand.endSeconds * 1.0E9d));
        }

        void track(PoseFrame.Pose pose, long j, PoseFrame.Pose pose2, long j2) {
            PoseFrame.Pose pose3 = this.pose;
            anchor(pose, j);
            if (pose == null || pose2 == null) {
                this.to = null;
                return;
            }
            int i = (j2 > j ? 1 : (j2 == j ? 0 : -1));
            if (i < 0) {
                throw new IllegalStateException("手柄末端早于共同预测时刻");
            }
            if (i == 0) {
                this.to = null;
                return;
            }
            if (pose3 != null && this.to != null) {
                pose = pose3;
            }
            this.from = pose;
            this.to = pose2;
            this.moveStart = this.samples.peekLast().ns;
            this.span = j2 - j;
            translate(this.moveStart);
        }

        void anchor(PoseFrame.Pose pose, long j) {
            this.pose = pose;
            if (pose == null) {
                return;
            }
            if (this.samples.isEmpty() || this.samples.peekFirst().ns > j || this.samples.peekLast().ns < j) {
                throw new IllegalStateException("手柄预测目标缺少 IMU 覆盖 " + j);
            }
            Iterator<Rate> it = this.samples.iterator();
            Rate rate = null;
            while (it.hasNext()) {
                Rate next = it.next();
                if (next.ns > j) {
                    rotate(rate, next, Math.max(j, rate.ns));
                }
                rate = next;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public GyroHands(byte[] bArr) {
        ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
        this.left = new Slot(order, 0);
        this.right = new Slot(order, 1);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public synchronized void imu(Inputs.Imu imu) {
        this.now = imu.headNs;
        boolean z = true;
        boolean sample = imu.hands.length == 2 ? this.left.sample(this.now, imu.handUs[0], imu.hands[0]) | false | this.right.sample(this.now, imu.handUs[1], imu.hands[1]) : false;
        if (this.left.pose != null && (this.now - this.left.lastReport > WINDOW || this.now - this.lastFrame > WINDOW)) {
            this.left.pose = null;
            sample = true;
        }
        if (this.right.pose != null && (this.now - this.right.lastReport > WINDOW || this.now - this.lastFrame > WINDOW)) {
            this.right.pose = null;
        } else {
            z = sample;
        }
        if (z) {
            PoseBridge.publishHandRotation(this.now, this.left.pose, this.right.pose);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public synchronized void frame(PoseFrame poseFrame) {
        PoseFrame.Prediction prediction = poseFrame.prediction;
        if (prediction == null) {
            Slot slot = this.left;
            this.right.pose = null;
            slot.pose = null;
            PoseBridge.publishFrame(poseFrame, poseFrame.model1.valid ? poseFrame.model1.world : null, poseFrame.model2.valid ? poseFrame.model2.world : null);
            return;
        }
        long j = prediction.deviceNs - poseFrame.deviceNs;
        this.left.update(poseFrame.model1, prediction.model1, j);
        this.right.update(poseFrame.model2, prediction.model2, j);
        this.lastFrame = this.now;
        PoseBridge.publishFrame(poseFrame, this.left.pose, this.right.pose);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public synchronized void invalidate(long j) {
        Slot slot = this.left;
        this.right.pose = null;
        slot.pose = null;
        PoseBridge.invalidateHands(j);
    }
}

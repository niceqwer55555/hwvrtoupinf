package dev.pulsar.vr;

import dev.pulsar.vr.Inputs;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedQueue;
/* loaded from: classes.dex */
final class HandSync {
    private Head a;
    private Head b;
    private final ConcurrentLinkedQueue<Head> poses = new ConcurrentLinkedQueue<>();
    final ConcurrentLinkedQueue<Inputs.Imu> reports = new ConcurrentLinkedQueue<>();
    final ArrayDeque<Inputs.Imu> samples = new ArrayDeque<>();
    final double[] acc = new double[3];
    final float[] head = new float[7];

    /* loaded from: classes.dex */
    static final class CameraOrigin {
        private final double tx;
        private final double ty;
        private final double tz;
        private final double w;
        private final double x;
        private final double y;
        private final double z;

        /* JADX INFO: Access modifiers changed from: package-private */
        public CameraOrigin(byte[] bArr) throws IOException {
            ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
            order.position(96);
            this.x = -order.getDouble();
            this.y = -order.getDouble();
            this.z = -order.getDouble();
            this.w = order.getDouble();
            this.tx = order.getDouble();
            this.ty = order.getDouble();
            this.tz = order.getDouble();
            if (Math.abs(((((this.x * this.x) + (this.y * this.y)) + (this.z * this.z)) + (this.w * this.w)) - 1.0d) > 0.001d || !Double.isFinite(this.tx) || !Double.isFinite(this.ty) || !Double.isFinite(this.tz)) {
                throw new IOException("首相机外参无效");
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public float[] body(float[] fArr) {
            double d = fArr[0];
            double d2 = fArr[1];
            double d3 = fArr[2];
            double d4 = fArr[3];
            double d5 = this.x;
            double d6 = this.y;
            double d7 = this.z;
            double d8 = this.w;
            double d9 = ((this.tz * d6) - (this.ty * d7)) * 2.0d;
            double d10 = ((this.tx * d7) - (this.tz * d5)) * 2.0d;
            double d11 = ((this.ty * d5) - (this.tx * d6)) * 2.0d;
            float[] fArr2 = {(float) ((this.x * d4) + (this.w * d) + ((this.z * d2) - (this.y * d3))), (float) ((this.y * d4) + (this.w * d2) + ((this.x * d3) - (this.z * d))), (float) ((this.z * d4) + (this.w * d3) + ((this.y * d) - (this.x * d2))), (float) ((this.w * d4) - (((d * this.x) + (this.y * d2)) + (d3 * this.z))), (float) (fArr[4] - (((this.tx + (d8 * d9)) + (d6 * d11)) - (d7 * d10))), (float) (fArr[5] - (((this.ty + (d8 * d10)) + (d7 * d9)) - (d5 * d11))), (float) (fArr[6] - (((this.tz + (d8 * d11)) + (d5 * d10)) - (d6 * d9)))};
            return fArr2;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static final class Head {
        final float[] future;
        final long ns;
        final long targetNs;
        final float[] v;

        Head(long j, float[] fArr, long j2, float[] fArr2) {
            this.ns = j;
            this.v = fArr;
            this.targetNs = j2;
            this.future = fArr2;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public int prepare(long j) throws IOException {
        Inputs.Imu next;
        int bracket = bracket(j);
        if (bracket == 0 || this.samples.isEmpty() || this.samples.getLast().headNs < j) {
            return 0;
        }
        if (bracket < 0 || j <= this.samples.peek().headNs) {
            return -1;
        }
        double[] dArr = this.acc;
        double[] dArr2 = this.acc;
        this.acc[2] = 0.0d;
        dArr2[1] = 0.0d;
        dArr[0] = 0.0d;
        Iterator<Inputs.Imu> it = this.samples.iterator();
        int i = 0;
        while (it.hasNext()) {
            next = it.next();
            if (next.headNs >= j) {
                break;
            }
            for (int i2 = 0; i2 < 3; i2++) {
                double[] dArr3 = this.acc;
                dArr3[i2] = dArr3[i2] + next.head[i2];
            }
            i++;
        }
        for (int i3 = 0; i3 < 3; i3++) {
            double[] dArr4 = this.acc;
            dArr4[i3] = dArr4[i3] / i;
        }
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void consume(long j) {
        while (!this.samples.isEmpty() && this.samples.peek().headNs < j) {
            this.samples.remove();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void pose(long j, float[] fArr, long j2, float[] fArr2) {
        this.poses.add(new Head(j, fArr, j2, fArr2));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Head closingHead() {
        return this.b;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void imu(Inputs.Imu imu) {
        this.reports.add(imu);
    }

    int bracket(long j) throws IOException {
        int i;
        float[] fArr = this.head;
        double d;
        if (this.a == null) {
            this.a = this.poses.poll();
        }
        int i2 = 0;
        if (this.a == null) {
            return 0;
        }
        if (j < this.a.ns) {
            return -1;
        }
        while (true) {
            if (this.b == null) {
                this.b = this.poses.poll();
            }
            if (this.b == null) {
                return i2;
            }
            if (this.b.ns <= this.a.ns) {
                throw new IOException("SLAM 位姿时间倒退");
            }
            if (j <= this.b.ns) {
                double d2 = (j - this.a.ns) / (this.b.ns - this.a.ns);
                double d3 = 0.0d;
                int i3 = i2;
                double d4 = 0.0d;
                while (true) {
                    i = 4;
                    if (i3 >= 4) {
                        break;
                    }
                    d4 += this.a.v[i3] * this.b.v[i3];
                    i3++;
                }
                int i4 = i2;
                double d5 = 0.0d;
                while (i4 < 7) {
                    float[] fArr2 = this.head;
                    double d6 = d2;
                    double d7 = (1.0d - d2) * this.a.v[i4];
                    if (i4 >= i || d4 >= d3) {
                        d2 = d6;
                        d = d2;
                    } else {
                        d2 = d6;
                        d = -d2;
                    }
                    double d8 = d5;
                    fArr2[i4] = (float) (d7 + (d * this.b.v[i4]));
                    d5 = i4 < 4 ? d8 + (this.head[i4] * this.head[i4]) : d8;
                    i4++;
                    d3 = 0.0d;
                    i = 4;
                }
                double sqrt = Math.sqrt(d5);
                if (sqrt <= 0.0d) {
                    throw new IOException("SLAM 插值四元数无效");
                }
                for (int i5 = 0; i5 < 4; i5++) {
                    this.head[i5] = (float) (fArr[i5] / sqrt);
                }
                return 1;
            }
            this.a = this.b;
            this.b = null;
            i2 = 0;
        }
    }
}

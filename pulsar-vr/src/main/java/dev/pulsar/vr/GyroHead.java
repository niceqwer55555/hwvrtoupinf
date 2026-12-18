package dev.pulsar.vr;

import java.nio.ByteBuffer;
/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class GyroHead {
    private static final long WINDOW_NS = 133333333;
    private long anchor;
    private double gx;
    private double gy;
    private double gz;
    final float[] pose = new float[7];
    private long previous;
    private double w;
    private double x;
    private double y;
    private double z;

    /* JADX INFO: Access modifiers changed from: package-private */
    public void clear() {
        this.anchor = 0L;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Code restructure failed: missing block: B:11:0x0021, code lost:
        if ((r13 - r1) > r0) goto L20;
     */
    /* JADX WARN: Code restructure failed: missing block: B:12:0x0023, code lost:
        r2 = (r1 % r0) * 80;
     */
    /* JADX WARN: Code restructure failed: missing block: B:13:0x002d, code lost:
        if (r12.getLong(r2) != r10) goto L20;
     */
    /* JADX WARN: Code restructure failed: missing block: B:14:0x002f, code lost:
        r2 = r2 + 64;
        r8.gx = r12.getFloat(r2);
        r8.gy = r12.getFloat(r2 + 4);
        r8.gz = r12.getFloat(r2 + 8);
        r8.x = r9[0];
        r8.y = r9[1];
        r8.z = r9[2];
        r8.w = r9[3];
        java.lang.System.arraycopy(r9, 0, r8.pose, 0, 7);
        r8.previous = r10;
        r8.anchor = r10;
        r1 = r1 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:15:0x006d, code lost:
        if (r1 >= r13) goto L17;
     */
    /* JADX WARN: Code restructure failed: missing block: B:16:0x006f, code lost:
        r9 = (r1 % r0) * 80;
        step(r12.getLong(r9), r12.getFloat(r9 + 64), r12.getFloat(r9 + 68), r12.getFloat(r9 + 72));
        r1 = r1 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:17:0x0090, code lost:
        return;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void start(float[] fArr, long j, ByteBuffer byteBuffer, int i) {
        int capacity = byteBuffer.capacity() / 80;
        int i2 = i - 1;
        while (i2 >= 0 && i - i2 <= capacity && byteBuffer.getLong((i2 % capacity) * 80) > j) {
            i2--;
        }
        throw new IllegalStateException("头姿预测目标缺少 IMU 样本 " + j);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void step(long j, float f, float f2, float f3) {
        if (this.anchor == 0) {
            return;
        }
        if (j <= this.previous) {
            throw new IllegalStateException("陀螺时间未递增 " + j);
        }
        if (j - this.anchor > WINDOW_NS) {
            clear();
            return;
        }
        double d = (j - this.previous) * 5.0E-10d;
        double d2 = f;
        double d3 = (this.gx + d2) * d;
        double d4 = f2;
        double d5 = (this.gy + d4) * d;
        double d6 = f3;
        double d7 = (this.gz + d6) * d;
        this.previous = j;
        this.gx = d2;
        this.gy = d4;
        this.gz = d6;
        double sqrt = Math.sqrt((d3 * d3) + (d5 * d5) + (d7 * d7));
        if (sqrt == 0.0d) {
            return;
        }
        double d8 = 0.5d * sqrt;
        double sin = Math.sin(d8) / sqrt;
        double cos = Math.cos(d8);
        double d9 = d3 * sin;
        double d10 = d5 * sin;
        double d11 = d7 * sin;
        double d12 = (((this.x * cos) + (this.w * d9)) + (this.y * d11)) - (this.z * d10);
        double d13 = (((this.y * cos) + (this.w * d10)) + (this.z * d9)) - (this.x * d11);
        double d14 = (((this.z * cos) + (this.w * d11)) + (this.x * d10)) - (this.y * d9);
        this.w = (((this.w * cos) - (this.x * d9)) - (this.y * d10)) - (this.z * d11);
        this.x = d12;
        this.y = d13;
        this.z = d14;
        this.pose[0] = (float) this.x;
        this.pose[1] = (float) this.y;
        this.pose[2] = (float) this.z;
        this.pose[3] = (float) this.w;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public long time() {
        if (this.anchor == 0) {
            return 0L;
        }
        return this.previous;
    }
}

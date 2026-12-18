package dev.pulsar.vr;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
/* loaded from: classes.dex */
final class CalibrationData {
    final Camera[] cameras;
    final double[] handTransform;
    final double[] imuValues;
    final double[] points;
    final float rate0;
    final float rate1;
    final double[] runtimeHandTransform;

    /* JADX INFO: Access modifiers changed from: private */
    public static double[] vector(ByteBuffer byteBuffer, int i, int i2) {
        double[] dArr = new double[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            int i4 = (i3 * 8) + i;
            dArr[i3] = byteBuffer.getDouble(i4);
            if (!Double.isFinite(dArr[i3])) {
                throw new IllegalArgumentException("非有限标定值 @" + i4);
            }
        }
        return dArr;
    }

    /* loaded from: classes.dex */
    static final class Camera {
        final double delay;
        final double[] distortion;
        final double[] intrinsics;
        final double[] transform0;
        final double[] transform1;

        Camera(ByteBuffer byteBuffer, int i) {
            if (byteBuffer.getInt(i + 1) != 640 || byteBuffer.getInt(i + 5) != 480) {
                throw new IllegalArgumentException("标定分辨率与 640×480 不符");
            }
            this.delay = byteBuffer.getDouble(i + 30);
            if (Double.isFinite(this.delay)) {
                this.intrinsics = CalibrationData.vector(byteBuffer, i + 38, 4);
                this.distortion = CalibrationData.vector(byteBuffer, i + 72, 8);
                this.transform0 = CalibrationData.vector(byteBuffer, i + 156, 7);
                this.transform1 = CalibrationData.vector(byteBuffer, i + 212, 7);
                return;
            }
            throw new IllegalArgumentException("相机时间偏移无效");
        }
    }

    private static double[] runtimeTransform(double[] dArr) {
        double d = -dArr[0];
        double d2 = -dArr[1];
        double d3 = -dArr[2];
        double d4 = dArr[3];
        double d5 = d + d;
        double d6 = d * d5;
        double d7 = d2 + d2;
        double d8 = d2 * d7;
        double d9 = d3 + d3;
        double d10 = d3 * d9;
        double d11 = d * d7;
        double d12 = d * d9;
        double d13 = d2 * d9;
        double d14 = d5 * d4;
        double d15 = d7 * d4;
        double d16 = d9 * d4;
        double[] dArr2 = {1.0d - (d8 + d10), d11 - d16, d12 + d15, d11 + d16, 1.0d - (d6 + d10), d13 - d14, d12 - d15, d13 + d14, 1.0d - (d6 + d8)};
        double[] dArr3 = new double[7];
        dArr3[0] = d;
        dArr3[1] = d2;
        dArr3[2] = d3;
        dArr3[3] = d4;
        dArr3[4] = 0.0d;
        dArr3[5] = 0.0d;
        dArr3[6] = 0.0d;
        for (int i = 0; i < 3; i++) {
            int i2 = i * 3;
            double d17 = ((-dArr2[i2]) * dArr[4]) + ((-dArr2[i2 + 1]) * dArr[5]) + ((-dArr2[i2 + 2]) * dArr[6]);
            if (!Double.isFinite(d17)) {
                throw new IllegalArgumentException("手柄外参变换溢出");
            }
            dArr3[i + 4] = d17;
        }
        return dArr3;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public CalibrationData(int i, byte[] bArr) {
        if (i != 129 && i != 130 && i != 131) {
            throw new IllegalArgumentException("未知设备");
        }
        int i2 = i == 129 ? 672 : 576;
        int i3 = i2 + 10;
        if (bArr.length < i3 + 208) {
            throw new IllegalArgumentException("标定数据不足 " + bArr.length);
        }
        ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
        if (i == 129) {
            this.cameras = new Camera[]{new Camera(order, 64), new Camera(order, 368)};
            this.handTransform = null;
            this.runtimeHandTransform = null;
            this.points = null;
        } else {
            this.cameras = null;
            this.handTransform = vector(order, 64, 7);
            this.runtimeHandTransform = runtimeTransform(this.handTransform);
            this.points = vector(order, 152, 48);
        }
        this.rate0 = order.getFloat(i2 + 1);
        this.rate1 = order.getFloat(i2 + 5);
        if (!Float.isFinite(this.rate0) || !Float.isFinite(this.rate1)) {
            throw new IllegalArgumentException("IMU 频率无效");
        }
        if (i != 129 && (((int) this.rate0) < 11 || ((int) this.rate1) < 11)) {
            throw new IllegalArgumentException("手柄 IMU 频率未通过原厂检查 " + this.rate0 + " / " + this.rate1);
        }
        this.imuValues = vector(order, i3, 26);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String summary() {
        Camera[] cameraArr;
        StringBuilder append = new StringBuilder("\nIMU 频率字段 ").append(this.rate0).append(" / ").append(this.rate1);
        if (this.cameras != null) {
            for (Camera camera : this.cameras) {
                append.append("\n640×480  内参 ").append(Arrays.toString(camera.intrinsics)).append("  时差 ").append(camera.delay).append(" s");
            }
        } else {
            append.append("\n手柄运行时外参 (xyzw, t) ").append(Arrays.toString(this.runtimeHandTransform)).append("\n16 组三维点，首点 ").append(Arrays.toString(Arrays.copyOf(this.points, 3)));
        }
        return append.toString();
    }
}

package dev.pulsar.vr;

import dev.pulsar.vr.Inputs;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
/* loaded from: classes.dex */
public final class Replay {
    /* JADX INFO: Access modifiers changed from: package-private */
    public static String frames(InputStream inputStream) throws IOException {
        DataInputStream dataInputStream = new DataInputStream(inputStream);
        byte[] bArr = new byte[615680];
        Inputs.Stereo stereo = new Inputs.Stereo();
        long j = 0;
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        while (true) {
            int read = dataInputStream.read();
            if (read != -1) {
                bArr[0] = (byte) read;
                dataInputStream.readFully(bArr, 1, 615679);
                stereo.decode(bArr);
                if (stereo.timeNs <= j || (j != 0 && stereo.timeNs - j > 10000000000L)) {
                    break;
                }
                if (stereo.flag == 0) {
                    i++;
                } else {
                    i2++;
                }
                if (stereo.flag > 1 || stereo.timeNs < 1000000) {
                    i3++;
                }
                j = stereo.timeNs;
            } else if (j == 0) {
                throw new EOFException("空图像文件");
            } else {
                return "Android 常规 A/B " + i + "/" + i2 + "，PC 标志或时间下限不符 " + i3 + "\n末帧 " + j + " ns，曝光 " + stereo.exposureUs + " μs，原索引 " + stereo.rawIndex;
            }
        }
        throw new IOException("图像时序异常，帧 " + (i + i2 + 1));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String hid(InputStream inputStream) throws IOException {
        Inputs.Imu imu;
        String str;
        int i;
        Inputs.Imu imu2;
        Inputs.Calibration[] calibrationArr;
        String str2;
        int i2;
        DataInputStream dataInputStream = new DataInputStream(inputStream);
        long[] jArr = new long[2];
        int[] iArr = new int[2];
        int[] iArr2 = new int[2];
        int[] iArr3 = new int[2];
        int[] iArr4 = new int[2];
        Inputs.Calibration[] calibrationArr2 = new Inputs.Calibration[256];
        StringBuilder sb = new StringBuilder();
        byte[] bArr = new byte[128];
        Inputs.Imu imu3 = null;
        long j = 0;
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        long j2 = 0;
        int i6 = 0;
        long j3 = 0;
        while (true) {
            int read = dataInputStream.read();
            imu = imu3;
            str = "\n设备 ";
            if (read == -1) {
                break;
            }
            bArr[0] = (byte) read;
            dataInputStream.readFully(bArr, 1, 127);
            int i7 = i5 + 1;
            int i8 = bArr[48] & 255;
            int i9 = bArr[45] & 255;
            DataInputStream dataInputStream2 = dataInputStream;
            if (i8 == 41 || i8 == 42) {
                if (i8 == 42) {
                    sb.append("\n设备 ").append(Integer.toHexString(i9)).append(" 哈希字段 ").append(new Inputs.Calibration(i9).hash(bArr).length).append(" B");
                } else {
                    if (calibrationArr2[i9] == null) {
                        calibrationArr2[i9] = new Inputs.Calibration(i9);
                    }
                    calibrationArr2[i9].add(bArr);
                }
            }
            if ((i8 == 41 || i8 == 42) && (bArr[20] != 0 || bArr[27] != 1)) {
                i5 = i7;
                sb.append("\n包 ").append(i5).append(" 无有效头显类型");
                i6 = i6;
                imu3 = imu;
                dataInputStream = dataInputStream2;
                bArr = bArr;
                j2 = j2;
            } else {
                imu3 = new Inputs.Imu(bArr);
                byte[] bArr2 = bArr;
                if (imu3.headNs <= j) {
                    i4++;
                }
                long slamNs = imu3.slamNs();
                if (j != 0) {
                    i2 = i4;
                    if (imu3.headNs > j && slamNs == j3) {
                        i3++;
                    }
                } else {
                    i2 = i4;
                }
                j2 = Math.max(j2, Math.abs(slamNs - imu3.headNs));
                j = imu3.headNs;
                if (imu3.hands.length == 2) {
                    i6++;
                    int i10 = 0;
                    for (int i11 = 2; i10 < i11; i11 = 2) {
                        long controllerNs = imu3.controllerNs(i10);
                        if (controllerNs == 0) {
                            iArr[i10] = iArr[i10] + 1;
                        } else if (jArr[i10] != 0) {
                            long j4 = controllerNs - jArr[i10];
                            int i12 = (j4 > 0L ? 1 : (j4 == 0L ? 0 : -1));
                            if (i12 == 0) {
                                iArr2[i10] = iArr2[i10] + 1;
                            } else if (i12 < 0) {
                                iArr3[i10] = iArr3[i10] + 1;
                            } else if (j4 > 15000000) {
                                iArr4[i10] = iArr4[i10] + 1;
                            }
                        }
                        jArr[i10] = controllerNs;
                        i10++;
                    }
                }
                j3 = slamNs;
                i4 = i2;
                i5 = i7;
                bArr = bArr2;
                dataInputStream = dataInputStream2;
            }
        }
        long j5 = j2;
        int i13 = i6;
        if (i5 == 0) {
            throw new EOFException("空报告文件");
        }
        int i14 = 0;
        while (true) {
            i = i4;
            if (i14 >= 256) {
                break;
            }
            if (calibrationArr2[i14] == null) {
                calibrationArr = calibrationArr2;
                str2 = str;
            } else {
                byte[] finish = calibrationArr2[i14].finish();
                calibrationArr = calibrationArr2;
                str2 = str;
                sb.append(str).append(Integer.toHexString(i14)).append(" 标定拼包 ").append(finish.length).append(" B，未校验哈希").append(new CalibrationData(i14, finish).summary());
            }
            i14++;
            i4 = i;
            calibrationArr2 = calibrationArr;
            str = str2;
        }
        if (imu == null) {
            imu2 = imu;
        } else {
            imu2 = imu;
            sb.append("\n末次头显 ").append(j).append(" ns\n").append(Arrays.toString(imu2.head)).append("\n同包手柄时间 (s) ").append(Arrays.toString(imu2.handSeconds));
        }
        if (imu2 != null) {
            sb.append("\nSLAM 转换后相邻递增时间合并 ").append(i3).append("，最大绝对误差 ").append(j5).append(" ns");
        }
        if (i13 > 0) {
            for (int i15 = 0; i15 < 2; i15++) {
                sb.append("\n槽 ").append(i15).append(" 零时间 ").append(iArr[i15]).append("，重复 ").append(iArr2[i15]).append("，倒退 ").append(iArr3[i15]).append("，间隔 >15 ms ").append(iArr4[i15]);
            }
        }
        return "报告 " + i5 + "，头显时间非递增 " + i + "，含双槽 " + i13 + ((Object) sb);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static byte[] packets(int i, InputStream inputStream) throws IOException {
        int i2;
        boolean z;
        byte[] opticalBody;
        if (i >= 0) {
            int i3 = 2;
            if (i <= 2) {
                DataInputStream dataInputStream = new DataInputStream(inputStream);
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bArr = new byte[128];
                long[] jArr = new long[2];
                long j = 0;
                int i4 = 0;
                long j2 = 0;
                int i5 = 0;
                while (true) {
                    int read = dataInputStream.read();
                    if (read != -1) {
                        bArr[i4] = (byte) read;
                        dataInputStream.readFully(bArr, 1, 127);
                        Inputs.Imu imu = new Inputs.Imu(bArr);
                        i5++;
                        if (imu.headNs <= j) {
                            throw new IOException("头显时间非递增，包 " + i5);
                        }
                        j = imu.headNs;
                        if (i != 0 && imu.hands.length != i3) {
                            throw new IOException("缺少手柄双槽，包 " + i5);
                        }
                        if (i == 0 && imu.slamNs() <= j2) {
                            throw new IOException("SLAM 转换时间非递增，包 " + i5);
                        }
                        if (i == 0) {
                            j2 = imu.slamNs();
                        }
                        int i6 = i4;
                        while (i6 < i3) {
                            long controllerNs = i == 0 ? j2 : imu.controllerNs(i6);
                            if (i != 0) {
                                if (controllerNs <= jArr[i6]) {
                                    throw new IOException("手柄时间无效或非递增，包 " + i5 + " 槽 " + i6);
                                }
                                jArr[i6] = controllerNs;
                            }
                            int i7 = i4;
                            while (i7 < 8) {
                                byteArrayOutputStream.write((int) (controllerNs >>> (i7 * 8)));
                                i7++;
                                i6 = i6;
                            }
                            int i8 = i6;
                            if (i == 0) {
                                i2 = i8;
                                opticalBody = imu.slamBody(i2);
                                z = true;
                            } else {
                                i2 = i8;
                                z = true;
                                opticalBody = i == 1 ? imu.opticalBody(i2) : imu.orientationBody(i2);
                            }
                            byteArrayOutputStream.write(opticalBody);
                            i6 = i2 + 1;
                            i3 = 2;
                            i4 = 0;
                        }
                        i3 = 2;
                        i4 = 0;
                    } else if (i5 == 0) {
                        throw new EOFException("空 IMU 文件");
                    } else {
                        return byteArrayOutputStream.toByteArray();
                    }
                }
            }
        }
        throw new IllegalArgumentException("未知算法");
    }

    public static void main(String[] strArr) throws IOException {
        if (strArr.length != 2 || (!"hid".equals(strArr[0]) && !"frames".equals(strArr[0]))) {
            throw new IllegalArgumentException("Replay hid|frames FILE");
        }
        BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(strArr[1]));
        try {
            System.out.println("hid".equals(strArr[0]) ? hid(bufferedInputStream) : frames(bufferedInputStream));
            bufferedInputStream.close();
        } catch (Throwable th) {
            try {
                bufferedInputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }
}

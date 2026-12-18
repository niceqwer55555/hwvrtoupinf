package dev.pulsar.vr;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbRequest;
import android.os.SystemClock;
import android.util.Log;
import dev.pulsar.vr.Inputs;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.concurrent.TimeoutException;
/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class Capture {
    static final int COUNT = 256;
    final UsbDevice device;
    final UsbEndpoint endpoint;
    final UsbInterface face;

    /* JADX INFO: Access modifiers changed from: package-private */
    public Capture(UsbDevice usbDevice, UsbInterface usbInterface, UsbEndpoint usbEndpoint) {
        this.device = usbDevice;
        this.face = usbInterface;
        this.endpoint = usbEndpoint;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String measure(UsbManager usbManager, Trace trace) throws Exception {
        int i;
        int i2 = 0;
        byte[] collect = collect(usbManager, false, trace, null);
        if (collect.length != 32768) {
            throw new IOException("HID 长度 " + collect.length);
        }
        int[] iArr = new int[2];
        int[] iArr2 = new int[2];
        long[] jArr = new long[2];
        int[] iArr3 = new int[2];
        float[][] fArr = new float[2][];
        int i3 = 0;
        while (true) {
            int i4 = 1;
            if (i3 < COUNT) {
                int i5 = i3 * 128;
                Inputs.Imu imu = new Inputs.Imu(Arrays.copyOfRange(collect, i5, i5 + 128));
                int i6 = i2;
                while (i6 < imu.hands.length) {
                    long controllerNs = imu.controllerNs(i6);
                    if (controllerNs > jArr[i6]) {
                        iArr[i6] = iArr[i6] + i4;
                        float[] copyOf = Arrays.copyOf(imu.hands[i6], 6);
                        if (fArr[i6] != null && !Arrays.equals(fArr[i6], copyOf)) {
                            iArr3[i6] = iArr3[i6] + i4;
                        }
                        fArr[i6] = copyOf;
                    }
                    if (controllerNs == jArr[i6] || iArr[i6] >= 5) {
                        i = i6;
                    } else {
                        i = i6;
                        Log.i("Pulsar", "HID " + i3 + " slot=" + i6 + " ns=" + controllerNs + " head=" + imu.headNs);
                    }
                    jArr[i] = controllerNs;
                    int i7 = 0;
                    while (true) {
                        if (i7 >= 6) {
                            break;
                        } else if (imu.hands[i][i7] != 0.0f) {
                            iArr2[i] = iArr2[i] + 1;
                            break;
                        } else {
                            i7++;
                        }
                    }
                    i6 = i + 1;
                    i4 = 1;
                }
                i3++;
                i2 = 0;
            } else {
                String str = "手柄时间增长 " + iArr[0] + "/" + iArr[1] + " 六轴非零 " + iArr2[0] + "/" + iArr2[1] + " 六轴变化 " + iArr3[0] + "/" + iArr3[1];
                Log.i("Pulsar", str);
                return str;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] read(UsbManager usbManager) throws IOException, TimeoutException {
        return collect(usbManager, true, null, null);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Code restructure failed: missing block: B:69:0x0190, code lost:
        r11.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:70:0x0194, code lost:
        r10.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:72:0x019b, code lost:
        if (r20 != false) goto L85;
     */
    /* JADX WARN: Code restructure failed: missing block: B:74:0x01a1, code lost:
        return r6.toByteArray();
     */
    /* JADX WARN: Code restructure failed: missing block: B:75:0x01a2, code lost:
        r0 = new java.io.ByteArrayOutputStream();
        r2 = new java.util.zip.ZipOutputStream(r0);
     */
    /* JADX WARN: Code restructure failed: missing block: B:76:0x01ac, code lost:
        r2.putNextEntry(new java.util.zip.ZipEntry("usb-descriptors.bin"));
        r2.write(r9);
        r2.closeEntry();
        r2.putNextEntry(new java.util.zip.ZipEntry("raw.bin"));
        r6.writeTo(r2);
        r2.closeEntry();
        r2.putNextEntry(new java.util.zip.ZipEntry("transfers.csv"));
        r4 = r17;
        r2.write(r7.toString().getBytes(r4));
        r2.closeEntry();
        r2.putNextEntry(new java.util.zip.ZipEntry("endpoint.txt"));
        r2.write(("12d1:3a09 interface=" + r18.face.getId() + " address=" + r18.endpoint.getAddress() + " maxPacket=" + r16 + "\n").getBytes(r4));
        r2.closeEntry();
     */
    /* JADX WARN: Code restructure failed: missing block: B:77:0x0235, code lost:
        r2.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:78:0x023c, code lost:
        return r0.toByteArray();
     */
    /* JADX WARN: Code restructure failed: missing block: B:79:0x023d, code lost:
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:81:0x023f, code lost:
        r2.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:83:0x0243, code lost:
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:84:0x0244, code lost:
        r0.addSuppressed(r0);
     */
    /* JADX WARN: Code restructure failed: missing block: B:85:0x0248, code lost:
        throw r0;
     */
    /* JADX WARN: Removed duplicated region for block: B:121:0x0172 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:36:0x0098  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public byte[] collect(UsbManager usbManager, boolean z, Trace trace, Live live) throws IOException, TimeoutException {
        String str;
        int i;
        int i2 = 0;
        String str2;
        Trace trace2 = trace;
        String str3 = "UTF-8";
        int maxPacketSize = this.endpoint.getMaxPacketSize();
        if (maxPacketSize <= 0 || maxPacketSize > 1024) {
            throw new IOException("端点包长异常 " + maxPacketSize);
        }
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(maxPacketSize);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        StringBuilder sb = new StringBuilder("arrival_elapsed_ns,offset,length\n");
        final UsbDeviceConnection openDevice = usbManager.openDevice(this.device);
        if (openDevice == null) {
            throw new IOException("打开设备失败");
        }
        byte[] rawDescriptors = openDevice.getRawDescriptors();
        if (rawDescriptors != null) {
            try {
                if (rawDescriptors.length >= 18) {
                    if (this.device.getVendorId() != 4817 || this.device.getProductId() != 14857 || this.face.getId() != 2 || this.endpoint.getAddress() != 137) {
                        throw new IOException("仅支持 12d1:3a09 接口 2 端点 0x89");
                    }
                    if (openDevice.claimInterface(this.face, true)) {
                        Closeable closeable = new Closeable() { // from class: dev.pulsar.vr.Capture$$ExternalSyntheticLambda0
                            @Override // java.io.Closeable, java.lang.AutoCloseable
                            public final void close() {
                                try {
                                    Capture.this.m0lambda$collect$0$devpulsarvrCapture(openDevice);
                                } catch (IOException e) {
                                }
                            }
                        };
                        UsbRequest usbRequest = new UsbRequest();
                        if (!usbRequest.initialize(openDevice, this.endpoint)) {
                            throw new IOException("初始化 USB 请求失败");
                        }
                        byte[] bArr = new byte[maxPacketSize];
                        int i3 = 0;
                        while (true) {
                            if (live != null) {
                                if (live.stop) {
                                    str = str3;
                                    i = maxPacketSize;
                                    break;
                                }
                                allocateDirect.clear();
                                if (usbRequest.queue(allocateDirect)) {
                                }
                            } else if (i3 >= COUNT) {
                                str = str3;
                                i = maxPacketSize;
                                break;
                            } else {
                                allocateDirect.clear();
                                if (usbRequest.queue(allocateDirect)) {
                                    throw new IOException("提交 USB 请求失败 " + i3);
                                }
                                i2 = i3;
                                try {
                                    UsbRequest requestWait = openDevice.requestWait(1500L);
                                    String str4 = str3;
                                    int i4 = maxPacketSize;
                                    long elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos();
                                    if (requestWait != usbRequest || allocateDirect.position() == 0) {
                                        break;
                                    }
                                    int position = allocateDirect.position();
                                    if (z) {
                                        sb.append(elapsedRealtimeNanos).append(',').append(byteArrayOutputStream.size()).append(',').append(position).append('\n');
                                    }
                                    allocateDirect.flip();
                                    allocateDirect.get(bArr, 0, position);
                                    if (trace2 != null) {
                                        trace2.report(System.nanoTime(), bArr, position);
                                    }
                                    if (live != null) {
                                        if (position != 128) {
                                            throw new IOException("HID 包长 " + position);
                                        }
                                        if (i2 == 0) {
                                            str2 = str4;
                                            Log.i("Pulsar", "HID 首包隔离 " + ByteBuffer.wrap(bArr).getLong(12));
                                        } else {
                                            str2 = str4;
                                            live.imu(bArr);
                                        }
                                    } else {
                                        str2 = str4;
                                        byteArrayOutputStream.write(bArr, 0, position);
                                    }
                                    i3 = i2 + 1;
                                    trace2 = trace;
                                    maxPacketSize = i4;
                                    str3 = str2;
                                } catch (TimeoutException e) {
                                    if (!usbRequest.cancel()) {
                                        e.addSuppressed(new IOException("取消请求失败"));
                                    }
                                    throw e;
                                }
                            }
                        }
                        throw new IOException("传输失败 " + i2);
                    }
                    throw new IOException("无法接管 HID 接口 2");
                }
            } finally {
                openDevice.close();
            }
        }
        throw new IOException("设备描述符不可用");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$collect$0$dev-pulsar-vr-Capture  reason: not valid java name */
    public /* synthetic */ void m0lambda$collect$0$devpulsarvrCapture(UsbDeviceConnection usbDeviceConnection) throws IOException {
        if (!usbDeviceConnection.releaseInterface(this.face)) {
            throw new IOException("释放 USB 接口失败");
        }
    }
}

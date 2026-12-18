package dev.pulsar.vr;

import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbRequest;
import android.util.Log;
import dev.pulsar.vr.Inputs;
import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Objects;
/* loaded from: classes.dex */
final class KitCalibration {
    KitCalibration() {
    }

    static byte[] query(UsbDeviceConnection usbDeviceConnection, UsbRequest usbRequest, int i, int i2) throws Exception {
        int i3 = 64;
        byte[] bArr = new byte[64];
        bArr[0] = 2;
        bArr[1] = (byte) i;
        bArr[2] = Byte.MIN_VALUE;
        bArr[4] = 2;
        bArr[5] = (byte) (i2 == 0 ? 42 : 41);
        bArr[6] = (byte) i2;
        byte[] bArr2 = new byte[128];
        int i4 = 1;
        while (i4 <= 3) {
            int i5 = i4;
            byte[] bArr3 = bArr2;
            int controlTransfer = usbDeviceConnection.controlTransfer(33, 9, 514, 2, bArr, 64, 1000);
            if (controlTransfer != i3) {
                throw new IOException("HID SET_REPORT " + controlTransfer);
            }
            ByteBuffer allocateDirect = ByteBuffer.allocateDirect(128);
            long nanoTime = System.nanoTime();
            while (System.nanoTime() - nanoTime < 30000000) {
                allocateDirect.clear();
                if (usbRequest.queue(allocateDirect)) {
                    if (usbDeviceConnection.requestWait(1000L) != usbRequest || allocateDirect.position() != 128) {
                        throw new IOException("异常 HID 长度 " + allocateDirect.position());
                    }
                    allocateDirect.flip();
                    allocateDirect.get(bArr3);
                    if (bArr3[45] == bArr[1] && bArr3[48] == bArr[5]) {
                        if (i2 <= 0 || (bArr3[50] & 255) == i2) {
                            Log.i("Pulsar", "Cal id=" + i + " seq=" + i2 + " len=" + (bArr3[47] & 255) + " count=" + (bArr3[49] & 255) + " packet=" + (bArr3[50] & 255));
                            return bArr3;
                        }
                        Log.i("Pulsar", "Cal awaiting " + i2 + " observed " + (bArr3[50] & 255));
                    }
                } else {
                    throw new IOException("标定接收请求失败");
                }
            }
            Log.w("Pulsar", "Cal timeout id=" + i + " seq=" + i2 + " attempt=" + i5);
            bArr2 = bArr3;
            i4 = i5 + 1;
            i3 = 64;
        }
        byte[] bArr4 = bArr2;
        throw new IOException("标定应答超时 id=" + i + " seq=" + i2 + " last=" + (bArr4[45] & 255) + "/" + (bArr4[48] & 255));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String read(UsbManager usbManager, final Capture capture, File file) throws Exception {
        if (file == null || capture.device.getVendorId() != 4817 || capture.device.getProductId() != 14857 || capture.face.getId() != 2 || capture.endpoint.getAddress() != 137) {
            throw new IOException("需要 Par-CG012 接口 2 和存储目录");
        }
        final UsbDeviceConnection openDevice = usbManager.openDevice(capture.device);
        if (openDevice == null) {
            throw new IOException("打开设备失败");
        }
        File file2 = new File(file, "cal-" + System.nanoTime());
        try {
            if (!file2.mkdir()) {
                throw new IOException("无法创建目录");
            }
            if (!openDevice.claimInterface(capture.face, true)) {
                throw new IOException("无法接管 HID");
            }
            final UsbRequest usbRequest = new UsbRequest();
            Closeable closeable = new Closeable() { // from class: dev.pulsar.vr.KitCalibration$$ExternalSyntheticLambda0
                @Override // java.io.Closeable, java.lang.AutoCloseable
                public final void close() {
                    try {
                        KitCalibration.lambda$read$0(openDevice, capture);
                    } catch (IOException e) {
                    }
                }
            };
            Objects.requireNonNull(usbRequest);
            Closeable closeable2 = new Closeable() { // from class: dev.pulsar.vr.KitCalibration$$ExternalSyntheticLambda1
                @Override // java.io.Closeable, java.lang.AutoCloseable
                public final void close() {
                    usbRequest.close();
                }
            };
            try {
                if (!usbRequest.initialize(openDevice, capture.endpoint)) {
                    throw new IOException("HID 初始化失败");
                }
                int[] iArr = {129, 131, 130};
                for (int i = 0; i < 3; i++) {
                    int i2 = iArr[i];
                    Inputs.Calibration calibration = new Inputs.Calibration(i2);
                    FileOutputStream fileOutputStream = new FileOutputStream(new File(file2, i2 + ".hid"));
                    byte[] query = query(openDevice, usbRequest, i2, 0);
                    fileOutputStream.write(query);
                    byte[] hash = calibration.hash(query);
                    int i3 = 1;
                    while (true) {
                        byte[] query2 = query(openDevice, usbRequest, i2, i3);
                        fileOutputStream.write(query2);
                        calibration.add(query2);
                        if (i3 == (query2[49] & 255)) {
                            break;
                        }
                        i3++;
                    }
                    byte[] finish = calibration.finish();
                    byte[] query3 = query(openDevice, usbRequest, i2, 0);
                    fileOutputStream.write(query3);
                    if (!Arrays.equals(hash, calibration.hash(query3))) {
                        throw new IOException("读取期间设备哈希变化");
                    }
                    new CalibrationData(i2, finish);
                    FileOutputStream fileOutputStream2 = new FileOutputStream(new File(file2, i2 + ".bin"));
                    fileOutputStream2.write(finish);
                    fileOutputStream2.close();
                    fileOutputStream.close();
                }
                closeable2.close();
                closeable.close();
                openDevice.close();
                return "三组标定已读取 " + file2.getName();
            } catch (Throwable th) {
                try {
                    closeable2.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable th3) {
            openDevice.close();
            throw th3;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$read$0(UsbDeviceConnection usbDeviceConnection, Capture capture) throws IOException {
        if (!usbDeviceConnection.releaseInterface(capture.face)) {
            throw new IOException("释放 HID 失败");
        }
    }
}

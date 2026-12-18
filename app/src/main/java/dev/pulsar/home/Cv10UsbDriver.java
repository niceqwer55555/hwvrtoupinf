package dev.pulsar.home;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbRequest;
import android.util.Log;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.concurrent.TimeoutException;
/* loaded from: classes.dex */
public final class Cv10UsbDriver implements SensorEventListener {
    private static final float ACC_SCALE = 0.0023912f;
    private static final int FRAME_BYTES = 615680;
    private static final float GYRO_SCALE = 0.0012217305f;
    public static final int PID_CV10 = 4222;
    public static final int PID_KIT_6DOF = 14857;
    private static final String TAG = "PulsarHomeUSB";
    public static final int VID_HUAWEI = 4817;
    private final Context ctx;
    private volatile boolean cv10ImuEverReceived;
    private Thread cv10Thread;
    private volatile boolean externalDisplayAttached;
    private Thread kitHidThread;
    private Thread kitUvcThread;
    private boolean phoneImuActive;
    private volatile boolean running;
    private final SensorManager sensorManager;
    private final UsbManager usbManager;
    private final float[] lastAcc = {0.0f, 9.8f, 0.0f};
    private volatile String status = "未检测到眼镜（正视前方待机）";

    public Cv10UsbDriver(Context context) {
        this.ctx = context.getApplicationContext();
        this.usbManager = (UsbManager) this.ctx.getSystemService("usb");
        this.sensorManager = (SensorManager) this.ctx.getSystemService("sensor");
    }

    public String getStatus() {
        return this.status;
    }

    public UsbDevice findDevice(int i) {
        if (this.usbManager == null) {
            return null;
        }
        for (UsbDevice usbDevice : this.usbManager.getDeviceList().values()) {
            if (usbDevice.getVendorId() == 4817 && usbDevice.getProductId() == i) {
                return usbDevice;
            }
        }
        return null;
    }

    public String enableCv10PcMode90Hz() {
        return setCv10RefreshMode(true);
    }

    public synchronized String setCv10RefreshMode(boolean z) {
        String str;
        UsbDevice findDevice = findDevice(PID_CV10);
        if (findDevice == null) {
            return "未检测到 CV10 眼镜 (12d1:107e)";
        }
        if (this.usbManager.hasPermission(findDevice)) {
            boolean z2 = this.running;
            stopTracking();
            UsbDeviceConnection openDevice = this.usbManager.openDevice(findDevice);
            if (openDevice == null) {
                DebugLogger.log("USB", "openDevice CV10 failed");
                str = "打开 CV10 USB 连接失败";
            } else {
                UsbInterface findHidInterface = findHidInterface(findDevice);
                if (findHidInterface == null) {
                    str = "未找到 CV10 HID 接口";
                } else {
                    int i = 1;
                    if (!openDevice.claimInterface(findHidInterface, true)) {
                        str = "接管 CV10 HID 接口失败";
                    } else {
                        byte[] bArr = new byte[64];
                        bArr[0] = 4;
                        bArr[1] = 2;
                        bArr[2] = 14;
                        if (!z) {
                            i = 0;
                        }
                        bArr[3] = (byte) i;
                        int controlTransfer = openDevice.controlTransfer(33, 9, 772, findHidInterface.getId(), bArr, 64, 1500);
                        if (controlTransfer < 0) {
                            controlTransfer = openDevice.controlTransfer(33, 9, 772, findHidInterface.getId(), bArr, 20, 1500);
                        }
                        Log.i(TAG, "CV10 setPCMode " + (z ? "90Hz" : "70Hz") + " rc=" + controlTransfer);
                        DebugLogger.logf("USB", "CV10 setRefreshMode(%s) if=%d rc=%d", z ? "90Hz" : "70Hz", Integer.valueOf(findHidInterface.getId()), Integer.valueOf(controlTransfer));
                        if (controlTransfer >= 0) {
                            str = "已发送 " + (z ? "90Hz" : "70Hz") + " 模式指令 (rc=" + controlTransfer + ")";
                        } else {
                            str = "切屏指令返回错误 rc=" + controlTransfer;
                        }
                        openDevice.releaseInterface(findHidInterface);
                    }
                }
                openDevice.close();
            }
            if (z2 || this.externalDisplayAttached) {
                new Thread(new Runnable() { // from class: dev.pulsar.home.Cv10UsbDriver$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        Cv10UsbDriver.this.m3lambda$setCv10RefreshMode$0$devpulsarhomeCv10UsbDriver();
                    }
                }, "Cv10ResumeAfterHz").start();
            }
            return str;
        }
        return "请先授予 CV10 USB 访问权限";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$setCv10RefreshMode$0$dev-pulsar-home-Cv10UsbDriver  reason: not valid java name */
    public /* synthetic */ void m3lambda$setCv10RefreshMode$0$devpulsarhomeCv10UsbDriver() {
        try {
            Thread.sleep(550L);
        } catch (InterruptedException e) {
        }
        ensureTrackingAlive();
    }

    public synchronized void setExternalDisplayAttached(boolean z) {
        if (this.externalDisplayAttached == z) {
            return;
        }
        this.externalDisplayAttached = z;
        DebugLogger.log("USB", "externalDisplayAttached=" + z);
        if (z && isCv10HidAlive()) {
            return;
        }
        startTracking(false);
    }

    public synchronized boolean isCv10HidAlive() {
        boolean z = false;
        if (this.running && this.cv10Thread != null) {
            z = this.cv10Thread.isAlive();
        }
        return z;
    }

    public synchronized void ensureTrackingAlive() {
        if (this.running) {
            if (this.cv10Thread != null && this.cv10Thread.isAlive()) {
                return;
            }
            if (this.kitHidThread != null && this.kitHidThread.isAlive()) {
                return;
            }
            UsbDevice findDevice = findDevice(PID_CV10);
            if (!this.externalDisplayAttached && this.phoneImuActive && (findDevice == null || !this.usbManager.hasPermission(findDevice))) {
                return;
            }
        }
        startTracking(false);
    }

    public synchronized void startTracking(boolean z) {
        String str;
        stopTracking();
        this.running = true;
        UsbDevice findDevice = findDevice(PID_KIT_6DOF);
        UsbDevice findDevice2 = findDevice(PID_CV10);
        if (z && findDevice != null && this.usbManager.hasPermission(findDevice)) {
            startKit6Dof(findDevice);
            this.status = "6DoF 套件已连接 (12d1:3a09)";
        } else if (findDevice2 != null && this.usbManager.hasPermission(findDevice2)) {
            startCv10Hid3Dof(findDevice2);
            this.status = "CV10 3DoF USB HID 追踪中";
        } else if (this.externalDisplayAttached) {
            if (!this.cv10ImuEverReceived) {
                VrEngineNative.resetImuToForward();
            }
            if (findDevice2 != null) {
                str = "CV10 外屏已连接（正视前方 · 点「授权 CV10 USB」开启 3DoF 或启动 PULSAR 6DoF）";
            } else {
                str = "外屏已连接（正视前方 · 等待 PULSAR 6DoF）";
            }
            this.status = str;
        } else {
            startPhoneFallbackImu();
            this.status = "手机陀螺仪预览模式（接上眼镜自动切换）";
        }
    }

    public synchronized void stopTracking() {
        this.running = false;
        stopPhoneFallbackImu();
        joinQuietly(this.cv10Thread);
        this.cv10Thread = null;
        joinQuietly(this.kitHidThread);
        this.kitHidThread = null;
        joinQuietly(this.kitUvcThread);
        this.kitUvcThread = null;
    }

    private void startCv10Hid3Dof(final UsbDevice usbDevice) {
        this.cv10Thread = new Thread(new Runnable() { // from class: dev.pulsar.home.Cv10UsbDriver$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                Cv10UsbDriver.this.m4lambda$startCv10Hid3Dof$1$devpulsarhomeCv10UsbDriver(usbDevice);
            }
        }, "Cv10Hid3Dof");
        this.cv10Thread.start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Removed duplicated region for block: B:151:0x02ac  */
    /* renamed from: lambda$startCv10Hid3Dof$1$dev-pulsar-home-Cv10UsbDriver  reason: not valid java name */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public /* synthetic */ void m4lambda$startCv10Hid3Dof$1$devpulsarhomeCv10UsbDriver(UsbDevice usbDevice) {
        String str = null;
        UsbInterface usbInterface;
        UsbEndpoint usbEndpoint;
        String str2 = null;
        UsbRequest usbRequest;
        String str3;
        String str4;
        Throwable th;
        Exception e;
        String str5 = " rc=";
        String str6 = "CV10 HID loop ended: ";
        UsbDevice usbDevice2 = usbDevice;
        while (this.running) {
            if (usbDevice2 == null || !this.usbManager.hasPermission(usbDevice2)) {
                usbDevice2 = findDevice(PID_CV10);
                if (usbDevice2 == null) {
                    str = str5;
                } else if (!this.usbManager.hasPermission(usbDevice2)) {
                    str = str5;
                }
                this.status = "等待 CV10 USB 3DoF 恢复...";
                try {
                    Thread.sleep(500L);
                    str5 = str;
                } catch (InterruptedException ex252) {
                    return;
                }
            }
            UsbDeviceConnection openDevice = this.usbManager.openDevice(usbDevice2);
            if (openDevice == null) {
                this.status = "重连 CV10 USB 中...";
                try {
                    Thread.sleep(450L);
                    usbDevice2 = null;
                } catch (InterruptedException e2) {
                    return;
                }
            } else {
                UsbInterface usbInterface2 = null;
                UsbEndpoint usbEndpoint2 = null;
                int i = 0;
                while (true) {
                    int i2 = 3;
                    if (i >= usbDevice2.getInterfaceCount()) {
                        break;
                    }
                    UsbInterface usbInterface3 = usbDevice2.getInterface(i);
                    if (usbInterface3.getInterfaceClass() == 3) {
                        int i3 = 0;
                        while (true) {
                            if (i3 >= usbInterface3.getEndpointCount()) {
                                break;
                            }
                            UsbEndpoint endpoint = usbInterface3.getEndpoint(i3);
                            if (endpoint.getType() == i2 && endpoint.getAddress() == 132 && endpoint.getMaxPacketSize() >= 60) {
                                usbInterface2 = usbInterface3;
                                usbEndpoint2 = endpoint;
                                break;
                            }
                            i3++;
                            i2 = 3;
                        }
                        if (usbInterface2 != null) {
                            break;
                        }
                    }
                    i++;
                }
                if (usbInterface2 == null) {
                    UsbInterface findHidInterface = findHidInterface(usbDevice2);
                    usbInterface = findHidInterface;
                    usbEndpoint = findHidInterface != null ? findInterruptIn(findHidInterface) : null;
                } else {
                    usbInterface = usbInterface2;
                    usbEndpoint = usbEndpoint2;
                }
                if (usbInterface == null || usbEndpoint == null) {
                    str2 = str5;
                } else if (openDevice.claimInterface(usbInterface, true)) {
                    UsbRequest usbRequest2 = new UsbRequest();
                    try {
                        try {
                        } catch (Exception e3) {
                            e = e3;
                            str3 = str5;
                            str4 = str6;
                            usbRequest = usbRequest2;
                        }
                        if (usbRequest2.initialize(openDevice, usbEndpoint)) {
                            UsbRequest usbRequest3 = usbRequest2;
                            str4 = str6;
                            int i4 = 0;
                            try {
                                try {
                                    int controlTransfer = openDevice.controlTransfer(33, 9, 773, usbInterface.getId(), new byte[]{5, 2, 0, 0, 0}, 5, 500);
                                    Log.i(TAG, "CV10 enableImu 0x0305 [05 02 00 00 00] if=" + usbInterface.getId() + str5 + controlTransfer);
                                    DebugLogger.logf("USB", "CV10 enableImu 0x0305 if=%d ep=0x%02x rc=%d", Integer.valueOf(usbInterface.getId()), Integer.valueOf(usbEndpoint.getAddress()), Integer.valueOf(controlTransfer));
                                    this.status = "CV10 3DoF HID 追踪中 (if=" + usbInterface.getId() + str5 + controlTransfer + ")";
                                    int max = Math.max(64, usbEndpoint.getMaxPacketSize());
                                    ByteBuffer order = ByteBuffer.allocateDirect(max).order(ByteOrder.LITTLE_ENDIAN);
                                    byte[] bArr = new byte[max];
                                    int i5 = 0;
                                    int i6 = 0;
                                    boolean z = false;
                                    while (true) {
                                        if (!this.running) {
                                            str3 = str5;
                                            usbRequest = usbRequest3;
                                            break;
                                        }
                                        if (z) {
                                            usbRequest = usbRequest3;
                                        } else {
                                            try {
                                                order.clear();
                                                usbRequest = usbRequest3;
                                            } catch (Exception e4) {
                                                e = e4;
                                                usbRequest = usbRequest3;
                                            }
                                            try {
                                                try {
                                                    if (!usbRequest.queue(order)) {
                                                        str3 = str5;
                                                        break;
                                                    }
                                                    z = true;
                                                } catch (Throwable th2) {
                                                    th = th2;
                                                    th = th;
                                                    usbRequest.cancel();
                                                    usbRequest.close();
                                                    openDevice.releaseInterface(usbInterface);
                                                    openDevice.close();
                                                    throw th;
                                                }
                                            } catch (Exception e5) {
                                                e = e5;
                                                str3 = str5;
                                                str6 = str4;
                                                Log.w(TAG, str6 + e.getMessage());
                                                DebugLogger.log("USB", str6 + e.getMessage());
                                                try {
                                                    usbRequest.cancel();
                                                } catch (Exception e6) {
                                                }
                                                try {
                                                    usbRequest.close();
                                                } catch (Exception e7) {
                                                }
                                                try {
                                                    openDevice.releaseInterface(usbInterface);
                                                } catch (Exception e8) {
                                                }
                                                try {
                                                    openDevice.close();
                                                } catch (Exception e9) {
                                                }
                                                if (this.running) {
                                                }
                                                usbDevice2 = null;
                                                str5 = str3;
                                            }
                                        }
                                        try {
                                            if (openDevice.requestWait(250L) != usbRequest) {
                                                usbRequest3 = usbRequest;
                                            } else {
                                                int position = order.position();
                                                if (position >= 60) {
                                                    order.flip();
                                                    order.get(bArr, i4, position);
                                                    if (i6 < 3) {
                                                        i6++;
                                                        str3 = str5;
                                                        try {
                                                            DebugLogger.logf("USB", "CV10 HID rx #%d len=%d b0=0x%02x b12=%d b28=%d", Integer.valueOf(i6), Integer.valueOf(position), Integer.valueOf(bArr[i4] & 255), Integer.valueOf(order.getInt(12)), Integer.valueOf(order.getInt(28)));
                                                        } catch (Exception e10) {
                                                            e = e10;
                                                            str6 = str4;
                                                            Log.w(TAG, str6 + e.getMessage());
                                                            DebugLogger.log("USB", str6 + e.getMessage());
                                                            usbRequest.cancel();
                                                            usbRequest.close();
                                                            openDevice.releaseInterface(usbInterface);
                                                            openDevice.close();
                                                            if (this.running) {
                                                            }
                                                            usbDevice2 = null;
                                                            str5 = str3;
                                                        }
                                                    } else {
                                                        str3 = str5;
                                                    }
                                                    this.cv10ImuEverReceived = true;
                                                    VrEngineNative.feedCv10Hid(bArr, position);
                                                } else {
                                                    str3 = str5;
                                                }
                                                usbRequest3 = usbRequest;
                                                str5 = str3;
                                                i4 = 0;
                                                i5 = 0;
                                                z = false;
                                            }
                                        } catch (TimeoutException e11) {
                                            str3 = str5;
                                            i5++;
                                            if (i5 >= 8) {
                                                DebugLogger.log("USB", "CV10 HID 2s idle timeout, re-enabling IMU...");
                                                break;
                                            }
                                            usbRequest3 = usbRequest;
                                            str5 = str3;
                                            i4 = 0;
                                        }
                                    }
                                    try {
                                        usbRequest.cancel();
                                    } catch (Exception e12) {
                                    }
                                    try {
                                        usbRequest.close();
                                    } catch (Exception e13) {
                                    }
                                    try {
                                        openDevice.releaseInterface(usbInterface);
                                    } catch (Exception e14) {
                                    }
                                    try {
                                        openDevice.close();
                                        str6 = str4;
                                    } catch (Exception e15) {
                                        str6 = str4;
                                    }
                                } catch (Exception e16) {
                                    e = e16;
                                    str3 = str5;
                                    usbRequest = usbRequest3;
                                }
                                if (this.running) {
                                    try {
                                        Thread.sleep(450L);
                                    } catch (InterruptedException e17) {
                                        return;
                                    }
                                }
                                usbDevice2 = null;
                                str5 = str3;
                            } catch (Throwable th3) {
                                th = th3;
                                usbRequest = usbRequest3;
                            }
                        } else {
                            try {
                                this.status = "CV10 UsbRequest 初始化失败";
                                try {
                                    usbRequest2.cancel();
                                } catch (Exception e18) {
                                }
                                try {
                                    usbRequest2.close();
                                } catch (Exception e19) {
                                }
                                try {
                                    openDevice.releaseInterface(usbInterface);
                                } catch (Exception e20) {
                                }
                                try {
                                    openDevice.close();
                                } catch (Exception e21) {
                                }
                                usbDevice2 = null;
                            } catch (Throwable th4) {
                                th = th4;
                                usbRequest = usbRequest2;
                                try {
                                    usbRequest.cancel();
                                } catch (Exception e22) {
                                }
                                try {
                                    usbRequest.close();
                                } catch (Exception e23) {
                                }
                                try {
                                    openDevice.releaseInterface(usbInterface);
                                } catch (Exception e24) {
                                }
                                try {
                                    openDevice.close();
                                } catch (Exception e25) {
                                }
                                throw th;
                            }
                        }
                    } catch (Throwable th5) {
                        th = th5;
                        usbRequest = usbRequest2;
                    }
                } else {
                    str2 = str5;
                }
                openDevice.close();
                try {
                    Thread.sleep(450L);
                    usbDevice2 = null;
                    str5 = str2;
                } catch (InterruptedException e26) {
                    return;
                }
            }
        }
    }

    private void startKit6Dof(final UsbDevice usbDevice) {
        this.kitHidThread = new Thread(new Runnable() { // from class: dev.pulsar.home.Cv10UsbDriver$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                Cv10UsbDriver.this.m5lambda$startKit6Dof$2$devpulsarhomeCv10UsbDriver(usbDevice);
            }
        }, "Kit6DofHid");
        this.kitHidThread.start();
        this.kitUvcThread = new Thread(new Runnable() { // from class: dev.pulsar.home.Cv10UsbDriver$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                Cv10UsbDriver.this.m6lambda$startKit6Dof$3$devpulsarhomeCv10UsbDriver(usbDevice);
            }
        }, "Kit6DofUvc");
        this.kitUvcThread.start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startKit6Dof$2$dev-pulsar-home-Cv10UsbDriver  reason: not valid java name */
    public /* synthetic */ void m5lambda$startKit6Dof$2$devpulsarhomeCv10UsbDriver(UsbDevice usbDevice) {
        UsbInterface usbInterface;
        UsbEndpoint findInterruptIn;
        Cv10UsbDriver cv10UsbDriver = this;
        if (usbDevice.getInterfaceCount() >= 3 && (findInterruptIn = findInterruptIn((usbInterface = usbDevice.getInterface(2)))) != null) {
            UsbDeviceConnection openDevice = cv10UsbDriver.usbManager.openDevice(usbDevice);
            if (openDevice != null) {
                byte b = 1;
                if (openDevice.claimInterface(usbInterface, true)) {
                    byte[] bArr = new byte[128];
                    long j = 0;
                    while (cv10UsbDriver.running) {
                        try {
                            if (openDevice.bulkTransfer(findInterruptIn, bArr, 128, 300) >= 34 && bArr[20] == 0 && bArr[27] == b) {
                                ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.BIG_ENDIAN);
                                long j2 = order.getLong(12);
                                if (j2 > j) {
                                    float f = (-order.getShort(23)) * ACC_SCALE;
                                    float f2 = order.getShort(21) * ACC_SCALE;
                                    float f3 = ACC_SCALE * order.getShort(25);
                                    float f4 = (-order.getShort(30)) * GYRO_SCALE;
                                    float f5 = order.getShort(28) * GYRO_SCALE;
                                    float f6 = order.getShort(32) * GYRO_SCALE;
                                    VrEngineNative.feedImu(j2, f, f2, f3, f4, f5, f6);
                                    VrEngineNative.push6DofImu(j2, 1.0E-9d * j2, f, f2, f3, f4, f5, f6);
                                    j = j2;
                                    b = 1;
                                    cv10UsbDriver = this;
                                }
                            }
                            cv10UsbDriver = this;
                            b = 1;
                        } finally {
                            openDevice.releaseInterface(usbInterface);
                            openDevice.close();
                        }
                    }
                    return;
                }
            }
            if (openDevice != null) {
                openDevice.close();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Removed duplicated region for block: B:110:0x0228  */
    /* renamed from: lambda$startKit6Dof$3$dev-pulsar-home-Cv10UsbDriver  reason: not valid java name */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public /* synthetic */ void m6lambda$startKit6Dof$3$devpulsarhomeCv10UsbDriver(UsbDevice usbDevice) {
        Exception e;
        Throwable th;
        UsbRequest[] usbRequestArr;
        int i = 0;
        int i2 = 0;
        Cv10UsbDriver cv10UsbDriver = this;
        if (usbDevice.getInterfaceCount() < 2) {
            return;
        }
        UsbInterface usbInterface = usbDevice.getInterface(1);
        int i3 = 0;
        UsbEndpoint endpoint = usbInterface.getEndpointCount() > 0 ? usbInterface.getEndpoint(0) : null;
        if (endpoint == null) {
            return;
        }
        UsbDeviceConnection openDevice = cv10UsbDriver.usbManager.openDevice(usbDevice);
        if (openDevice == null || !openDevice.claimInterface(usbInterface, true)) {
            if (openDevice != null) {
                openDevice.close();
                return;
            }
            return;
        }
        UsbRequest[] usbRequestArr2 = new UsbRequest[8];
        try {
            try {
                byte[] bArr = new byte[34];
                ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
                order.putShort((short) 1).put((byte) 1).put((byte) 1).putInt(222222);
                usbRequestArr = usbRequestArr2;
                try {
                    openDevice.controlTransfer(33, 1, 256, 1, bArr, 34, 1500);
                    openDevice.controlTransfer(161, 129, 256, 1, bArr, 34, 1500);
                    int i4 = order.getInt(22);
                    i4 = (i4 < 64 || i4 > 615935) ? 32768 : 32768;
                    openDevice.controlTransfer(33, 1, 512, 1, bArr, 34, 1500);
                    for (int i5 = 0; i5 < 8; i5++) {
                        usbRequestArr[i5] = new UsbRequest();
                        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(i4);
                        usbRequestArr[i5].setClientData(allocateDirect);
                        if (usbRequestArr[i5].initialize(openDevice, endpoint)) {
                            usbRequestArr[i5].queue(allocateDirect);
                        }
                    }
                    byte[] bArr2 = new byte[i4];
                    int i6 = FRAME_BYTES;
                    byte[] bArr3 = new byte[FRAME_BYTES];
                    byte[] bArr4 = new byte[307200];
                    byte[] bArr5 = new byte[307200];
                    boolean z = false;
                    int i7 = 0;
                    int i8 = 0;
                    int i9 = 0;
                    while (cv10UsbDriver.running) {
                        UsbRequest requestWait = openDevice.requestWait(500L);
                        if (requestWait != null) {
                            ByteBuffer byteBuffer = (ByteBuffer) requestWait.getClientData();
                            int position = byteBuffer.position();
                            byteBuffer.flip();
                            byteBuffer.get(bArr2, i3, position);
                            byteBuffer.clear();
                            requestWait.queue(byteBuffer);
                            if (z) {
                                if (position != 0 || i7 != 0) {
                                    if (i7 != 0) {
                                        i2 = i3;
                                    } else if (position < 2) {
                                        cv10UsbDriver = this;
                                        i8 = i3;
                                    } else {
                                        i2 = bArr2[i3] & 255;
                                        i9 = bArr2[1] & 255;
                                        if (i2 < 2 || i2 > position || (i9 & 64) != 0) {
                                            cv10UsbDriver = this;
                                            i8 = i3;
                                        }
                                    }
                                    int i10 = position - i2;
                                    int i11 = i8 + i10;
                                    if (i11 <= i6) {
                                        System.arraycopy(bArr2, i2, bArr3, i8, i10);
                                        i7 += position;
                                        if (position >= i4 && i7 < i4) {
                                            i8 = i11;
                                            cv10UsbDriver = this;
                                            i3 = 0;
                                            i6 = FRAME_BYTES;
                                        }
                                        if ((i9 & 2) != 0) {
                                            if (i11 == i6) {
                                                ByteBuffer order2 = ByteBuffer.wrap(bArr3, 614400, 1280).order(ByteOrder.LITTLE_ENDIAN);
                                                long j = order2.getLong(0);
                                                int i12 = order2.getShort(22) & 65535;
                                                if ((bArr3[614428] & 255) == 0) {
                                                    for (int i13 = 0; i13 < 480; i13++) {
                                                        int i14 = i13 * 1280;
                                                        int i15 = i13 * 640;
                                                        System.arraycopy(bArr3, i14, bArr4, i15, 640);
                                                        System.arraycopy(bArr3, i14 + 640, bArr5, i15, 640);
                                                    }
                                                    VrEngineNative.push6DofStereo(j, i12, bArr4, bArr5);
                                                }
                                            }
                                            i7 = 0;
                                            i8 = 0;
                                        } else {
                                            i8 = i11;
                                            i7 = 0;
                                        }
                                        cv10UsbDriver = this;
                                        i3 = 0;
                                        i6 = FRAME_BYTES;
                                    } else {
                                        cv10UsbDriver = this;
                                        i3 = 0;
                                        i6 = FRAME_BYTES;
                                        i7 = 0;
                                        i8 = 0;
                                    }
                                }
                            } else if (position >= 12 && bArr2[i3] == 12 && ((bArr2[1] & 255) == 14 || (bArr2[1] & 255) == 15)) {
                                cv10UsbDriver = this;
                                z = true;
                            }
                        }
                        cv10UsbDriver = this;
                    }
                    for (int i16 = 0; i16 < 8; i16++) {
                        UsbRequest usbRequest = usbRequestArr[i16];
                        if (usbRequest != null) {
                            usbRequest.cancel();
                            usbRequest.close();
                        }
                    }
                } catch (Exception ex748) {
                    Log.w(TAG, "Kit UVC stopped: " + ex748.getMessage());
                    for (int i17 = 0; i17 < 8; i17++) {
                        UsbRequest usbRequest2 = usbRequestArr[i17];
                        if (usbRequest2 != null) {
                            usbRequest2.cancel();
                            usbRequest2.close();
                        }
                    }
                    openDevice.releaseInterface(usbInterface);
                    openDevice.close();
                }
            } catch (Throwable th761) {
                for (i = 0; i < 8; i++) {
                    UsbRequest usbRequest3 = usbRequestArr2[i];
                    if (usbRequest3 != null) {
                        usbRequest3.cancel();
                        usbRequest3.close();
                    }
                }
                openDevice.releaseInterface(usbInterface);
                openDevice.close();
                throw new RuntimeException(th761);
            }
        } catch (Exception e2) {
            e = e2;
            usbRequestArr = usbRequestArr2;
        } catch (Throwable th2) {
            th = th2;
            while (i < 8) {
            }
            openDevice.releaseInterface(usbInterface);
            openDevice.close();
            throw new RuntimeException(th);
        }
        openDevice.releaseInterface(usbInterface);
        openDevice.close();
    }

    private void startPhoneFallbackImu() {
        if (this.sensorManager == null || this.phoneImuActive) {
            return;
        }
        Sensor defaultSensor = this.sensorManager.getDefaultSensor(1);
        Sensor defaultSensor2 = this.sensorManager.getDefaultSensor(4);
        if (defaultSensor != null) {
            this.sensorManager.registerListener(this, defaultSensor, 1);
        }
        if (defaultSensor2 != null) {
            this.sensorManager.registerListener(this, defaultSensor2, 1);
        }
        this.phoneImuActive = true;
    }

    private void stopPhoneFallbackImu() {
        if (this.sensorManager != null && this.phoneImuActive) {
            this.sensorManager.unregisterListener(this);
            this.phoneImuActive = false;
        }
    }

    @Override // android.hardware.SensorEventListener
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (sensorEvent.sensor.getType() == 1) {
            this.lastAcc[0] = sensorEvent.values[0];
            this.lastAcc[1] = sensorEvent.values[1];
            this.lastAcc[2] = sensorEvent.values[2];
        } else if (sensorEvent.sensor.getType() == 4) {
            VrEngineNative.feedImu(sensorEvent.timestamp, this.lastAcc[0], this.lastAcc[1], this.lastAcc[2], sensorEvent.values[0], sensorEvent.values[1], sensorEvent.values[2]);
        }
    }

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    private static UsbInterface findHidInterface(UsbDevice usbDevice) {
        for (int i = 0; i < usbDevice.getInterfaceCount(); i++) {
            UsbInterface usbInterface = usbDevice.getInterface(i);
            if (usbInterface.getInterfaceClass() == 3) {
                return usbInterface;
            }
        }
        return null;
    }

    private static ArrayList<UsbInterface> findAllHidInterfaces(UsbDevice usbDevice) {
        ArrayList<UsbInterface> arrayList = new ArrayList<>();
        for (int i = 0; i < usbDevice.getInterfaceCount(); i++) {
            UsbInterface usbInterface = usbDevice.getInterface(i);
            if (usbInterface.getInterfaceClass() == 3) {
                arrayList.add(usbInterface);
            }
        }
        return arrayList;
    }

    private static UsbEndpoint findInterruptIn(UsbInterface usbInterface) {
        for (int i = 0; i < usbInterface.getEndpointCount(); i++) {
            UsbEndpoint endpoint = usbInterface.getEndpoint(i);
            if (endpoint.getType() == 3 && endpoint.getDirection() == 128) {
                return endpoint;
            }
        }
        return null;
    }

    private static void joinQuietly(Thread thread) {
        if (thread == null) {
            return;
        }
        try {
            thread.join(500L);
        } catch (InterruptedException e) {
        }
    }
}

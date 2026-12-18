package dev.pulsar.vr;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/* loaded from: classes.dex */
public final class Main extends Activity {
    private static final int CAMERA_FOR_USB = 51;
    private static final int CONFIG = 20;
    private static final int FRAMES = 11;
    private static final int HID = 10;
    private static final int REPLAY = 30;
    private static final int REPORTS = 40;
    private static final int SAVE = 12;
    private static final int STEREO = 50;
    private static final int USB = 13;
    private static final ExecutorService worker;
    private volatile Trace active;
    private volatile HandRun activeHands;
    private volatile Live activeLive;
    private byte[] archive;
    private boolean bridgeMode;
    private boolean calibrating;
    private volatile boolean enabled;
    private int frameCount;
    private boolean fusion;
    private boolean handTest;
    private Button marker;
    private boolean optical;
    private TextView output;
    private LinearLayout panel;
    private Capture pending;
    private byte[] replayConfig;
    private Button stopBridge;
    private CheckBox tracing;
    private boolean video;
    private final int mint = -9966894;
    private final int white = -1249025;
    private final int muted = -5851442;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public interface Task {
        String run(Trace trace) throws Exception;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static native String probe(int i, boolean z, byte[] bArr, String str, byte[] bArr2, ByteBuffer[] byteBufferArr, ByteBuffer byteBuffer, Live live);

    static {
        System.loadLibrary("pulsar");
        worker = Executors.newSingleThreadExecutor();
    }

    public PoseFrame latestPose() {
        HandRun handRun = this.activeHands;
        if (handRun == null) {
            return null;
        }
        return handRun.latestPose();
    }

    private String measured(Task task) throws Exception {
        Trace trace = this.enabled ? new Trace() : null;
        this.active = trace;
        long nanoTime = System.nanoTime();
        long elapsedCpuTime = Process.getElapsedCpuTime();
        try {
            try {
                String run = task.run(trace);
                this.active = null;
                long elapsedCpuTime2 = Process.getElapsedCpuTime() - elapsedCpuTime;
                String str = run + "  elapsed_us=" + ((System.nanoTime() - nanoTime) / 1000) + " cpu_ms=" + elapsedCpuTime2;
                if (trace != null) {
                    trace.save(getExternalFilesDir(null), str, elapsedCpuTime2);
                    return str + "  trace-" + trace.start + ".zip";
                }
                return str;
            } catch (Exception e) {
                if (trace != null) {
                    try {
                        trace.save(getExternalFilesDir(null), e.toString(), Process.getElapsedCpuTime() - elapsedCpuTime);
                    } catch (IOException e2) {
                        e.addSuppressed(e2);
                    }
                }
                throw e;
            }
        } catch (Throwable th) {
            this.active = null;
            throw th;
        }
    }

    private int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    private TextView label(String str, int i, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        textView.setPadding(0, dp(8), 0, dp(8));
        this.panel.addView(textView);
        return textView;
    }

    private Button button(String str, View.OnClickListener onClickListener) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setOnClickListener(onClickListener);
        this.panel.addView(button);
        return button;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: report */
    public void m46lambda$runTest$1$devpulsarvrMain(String str) {
        Log.i("Pulsar", str);
        this.output.append(str + "\n");
        this.output.post(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                Main.this.m45lambda$report$0$devpulsarvrMain();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$report$0$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m45lambda$report$0$devpulsarvrMain() {
        this.output.requestRectangleOnScreen(new Rect(0, 0, this.output.getWidth(), this.output.getHeight()));
    }

    private void runTest(final int i, final boolean z) {
        busy(true);
        this.output.setText("");
        worker.execute(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda46
            @Override // java.lang.Runnable
            public final void run() {
                Main.this.m48lambda$runTest$3$devpulsarvrMain(z, i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$runTest$3$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m48lambda$runTest$3$devpulsarvrMain(boolean z, int i) {
        for (int i2 = 0; i2 < 3; i2++) {
            if (!z || i2 == i) {
                final String probe = probe(i2, z, null, null, null, null, null, null);
                runOnUiThread(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        Main.this.m46lambda$runTest$1$devpulsarvrMain(probe);
                    }
                });
            }
        }
        runOnUiThread(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                Main.this.m47lambda$runTest$2$devpulsarvrMain();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$runTest$2$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m47lambda$runTest$2$devpulsarvrMain() {
        busy(false);
    }

    private void calibrated(int i, boolean z) {
        this.bridgeMode = false;
        this.handTest = z;
        this.calibrating = false;
        this.video = true;
        this.fusion = true;
        this.frameCount = i;
        selectEndpoint();
    }

    private void startBridgeMode() {
        this.bridgeMode = true;
        this.handTest = new File(getExternalFilesDir(null), "optical.bin").exists();
        this.calibrating = false;
        this.video = true;
        this.fusion = true;
        this.frameCount = 18000;
        selectEndpoint();
    }

    private void busy(boolean z) {
        for (int i = 0; i < this.panel.getChildCount(); i++) {
            View childAt = this.panel.getChildAt(i);
            if ((childAt instanceof Button) && childAt != this.marker && childAt != this.stopBridge) {
                childAt.setEnabled(!z);
            }
        }
    }

    private void failed(final Exception exc) {
        Log.e("Pulsar", "操作失败", exc);
        runOnUiThread(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda45
            @Override // java.lang.Runnable
            public final void run() {
                Main.this.m12lambda$failed$4$devpulsarvrMain(exc);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$failed$4$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m12lambda$failed$4$devpulsarvrMain(Exception exc) {
        busy(false);
        m46lambda$runTest$1$devpulsarvrMain("失败  " + exc);
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i != CAMERA_FOR_USB) {
            return;
        }
        if (iArr.length == 1 && iArr[0] == 0) {
            selectEndpoint();
        } else {
            m46lambda$runTest$1$devpulsarvrMain("未获得相机权限，无法访问含视频接口的 USB 套件");
        }
    }

    private void selectEndpoint() {
        this.output.setText("");
        final UsbManager usbManager = (UsbManager) getSystemService(UsbManager.class);
        if (usbManager == null) {
            m46lambda$runTest$1$devpulsarvrMain("未提供 USB 服务");
            return;
        }
        final ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (UsbDevice usbDevice : usbManager.getDeviceList().values()) {
            if (usbDevice.getVendorId() == 4817 && usbDevice.getProductId() == 14857) {
                for (int i = 0; i < usbDevice.getInterfaceCount(); i++) {
                    UsbInterface usbInterface = usbDevice.getInterface(i);
                    if (usbInterface.getInterfaceClass() == 3 && usbInterface.getAlternateSetting() == 0) {
                        for (int i2 = 0; i2 < usbInterface.getEndpointCount(); i2++) {
                            UsbEndpoint endpoint = usbInterface.getEndpoint(i2);
                            if (endpoint.getDirection() == 128 && endpoint.getType() == 3) {
                                arrayList.add(new Capture(usbDevice, usbInterface, endpoint));
                                arrayList2.add(String.format(Locale.ROOT, "设备 %d  接口 %d  IN 0x%02x  %d B", Integer.valueOf(usbDevice.getDeviceId()), Integer.valueOf(usbInterface.getId()), Integer.valueOf(endpoint.getAddress()), Integer.valueOf(endpoint.getMaxPacketSize())));
                            }
                        }
                    }
                }
            }
        }
        if (arrayList.isEmpty()) {
            m46lambda$runTest$1$devpulsarvrMain("没有 12d1:3a09 的 HID 中断输入端点，请记录 USB 接口列表");
        } else if (checkSelfPermission("android.permission.CAMERA") != 0) {
            requestPermissions(new String[]{"android.permission.CAMERA"}, CAMERA_FOR_USB);
        } else if (this.bridgeMode && arrayList.size() == 1) {
            busy(true);
            this.pending = (Capture) arrayList.get(0);
            if (usbManager.hasPermission(this.pending.device)) {
                capture();
                return;
            }
            try {
                PendingIntent createPendingResult = createPendingResult(USB, new Intent(), 1140850688);
                if (createPendingResult == null) {
                    throw new IllegalStateException("无法请求 USB 权限");
                }
                usbManager.requestPermission(this.pending.device, createPendingResult);
            } catch (RuntimeException e) {
                this.pending = null;
                failed(e);
            }
        } else {
            new AlertDialog.Builder(this).setTitle(this.calibrating ? "查询套件标定 · 不写设备参数" : this.video ? "启动双目视频与 HID，不保存画面" : "临时接管 HID 接口 2 · 读取 256 次").setItems((CharSequence[]) arrayList2.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda40
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i3) {
                    Main.this.m49lambda$selectEndpoint$5$devpulsarvrMain(arrayList, usbManager, dialogInterface, i3);
                }
            }).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$selectEndpoint$5$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m49lambda$selectEndpoint$5$devpulsarvrMain(ArrayList arrayList, UsbManager usbManager, DialogInterface dialogInterface, int i) {
        busy(true);
        this.pending = (Capture) arrayList.get(i);
        if (usbManager.hasPermission(this.pending.device)) {
            capture();
            return;
        }
        try {
            PendingIntent createPendingResult = createPendingResult(USB, new Intent(), 1140850688);
            if (createPendingResult == null) {
                throw new IllegalStateException("无法请求 USB 权限");
            }
            usbManager.requestPermission(this.pending.device, createPendingResult);
        } catch (RuntimeException e) {
            this.pending = null;
            failed(e);
        }
    }

    private void capture() {
        final Capture capture = this.pending;
        this.pending = null;
        final UsbManager usbManager = (UsbManager) getSystemService(UsbManager.class);
        if (!usbManager.hasPermission(capture.device)) {
            busy(false);
            m46lambda$runTest$1$devpulsarvrMain("未获得 USB 权限");
        } else if (this.calibrating) {
            worker.execute(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda41
                @Override // java.lang.Runnable
                public final void run() {
                    Main.this.m7lambda$capture$7$devpulsarvrMain(usbManager, capture);
                }
            });
        } else if (this.video) {
            final boolean z = this.bridgeMode;
            this.bridgeMode = false;
            if (z) {
                try {
                    BridgeKeepAliveService.start(this);
                } catch (RuntimeException e) {
                    failed(e);
                    return;
                }
            }
            worker.execute(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda42
                @Override // java.lang.Runnable
                public final void run() {
                    Main.this.m3lambda$capture$10$devpulsarvrMain(z, usbManager, capture);
                }
            });
        } else {
            m46lambda$runTest$1$devpulsarvrMain("正在采样，完成后请选择 ZIP 保存位置");
            worker.execute(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda43
                @Override // java.lang.Runnable
                public final void run() {
                    Main.this.m5lambda$capture$12$devpulsarvrMain(capture, usbManager);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$capture$7$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m7lambda$capture$7$devpulsarvrMain(UsbManager usbManager, Capture capture) {
        try {
            final String read = KitCalibration.read(usbManager, capture, getExternalFilesDir(null));
            runOnUiThread(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda29
                @Override // java.lang.Runnable
                public final void run() {
                    Main.this.m6lambda$capture$6$devpulsarvrMain(read);
                }
            });
        } catch (Exception e) {
            failed(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$capture$6$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m6lambda$capture$6$devpulsarvrMain(String str) {
        busy(false);
        m46lambda$runTest$1$devpulsarvrMain(str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$capture$10$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m3lambda$capture$10$devpulsarvrMain(final boolean z, final UsbManager usbManager, final Capture capture) {
        try {
            final String measured = measured(new Task() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda3
                @Override // dev.pulsar.vr.Main.Task
                public final String run(Trace trace) throws Exception {
                    return Main.this.m8lambda$capture$8$devpulsarvrMain(z, usbManager, capture, trace);
                }
            });
            runOnUiThread(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    Main.this.m9lambda$capture$9$devpulsarvrMain(measured);
                }
            });
        } catch (Exception e) {
            if (z) {
                BridgeKeepAliveService.stop(this);
            }
            failed(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Type inference failed for: r2v0, types: [dev.pulsar.vr.Live, dev.pulsar.vr.HandRun] */
    /* renamed from: lambda$capture$8$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ String m8lambda$capture$8$devpulsarvrMain(boolean z, UsbManager usbManager, Capture capture, Trace trace) throws Exception {
        Live live;
        HandRun handRun;
        if (this.fusion) {
            DataInputStream dataInputStream = new DataInputStream(this.frameCount == 48 ? getAssets().open("sample-mode2.bin") : new FileInputStream(new File(getExternalFilesDir(null), "helmet.bin")));
            try {
                byte[] readConfig = readConfig(dataInputStream);
                if (readConfig[1832] != 2 || readConfig[2120] != 1 || readConfig[2121] != 1) {
                    throw new IOException("标定模式或分发状态错误");
                }
                Live live2 = new Live(readConfig, trace, this.frameCount, z);
                PoseBridge.record(trace);
                this.activeLive = live2;
                dataInputStream.close();
                live = live2;
            } catch (Throwable th) {
                try {
                    dataInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } else {
            live = null;
        }
        if (!(this.fusion && this.handTest && (this.frameCount == 225 || z))) {
            handRun = null;
        } else {
            try {
                handRun = new HandRun(getExternalFilesDir(null), trace, live.config, z);
            } finally {
                this.activeHands = null;
                this.activeLive = null;
                if (live != null) {
                    PoseBridge.reset();
                    live.release();
                }
                if (z) {
                    BridgeKeepAliveService.stop(this);
                }
            }
        }
        if (live != null) {
            live.hands = handRun;
        }
        this.activeHands = handRun;
        String run = KitStream.run(usbManager, capture, trace, live, !this.fusion && this.optical, handRun, this.fusion && z);
        if (handRun != null) {
            run = run + handRun.finish();
        }
        if (handRun != null) {
            handRun.close();
        }
        return run;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$capture$9$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m9lambda$capture$9$devpulsarvrMain(String str) {
        busy(false);
        m46lambda$runTest$1$devpulsarvrMain(str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$capture$12$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m5lambda$capture$12$devpulsarvrMain(Capture capture, UsbManager usbManager) {
        try {
            final byte[] read = capture.read(usbManager);
            runOnUiThread(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda48
                @Override // java.lang.Runnable
                public final void run() {
                    Main.this.m4lambda$capture$11$devpulsarvrMain(read);
                }
            });
        } catch (Exception e) {
            failed(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$capture$11$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m4lambda$capture$11$devpulsarvrMain(byte[] bArr) {
        this.archive = bArr;
        startActivityForResult(new Intent("android.intent.action.CREATE_DOCUMENT").setType("application/zip").putExtra("android.intent.extra.TITLE", "pulsar-hid.zip"), SAVE);
    }

    private void open(int i) {
        this.output.setText("");
        startActivityForResult(new Intent("android.intent.action.OPEN_DOCUMENT").addCategory("android.intent.category.OPENABLE").setType("*/*"), i);
    }

    private void chooseConfig(final boolean z) {
        new AlertDialog.Builder(this).setTitle(z ? "连续 IMU 回放 · 选择算法" : "初始化实验 · 选择算法").setItems(new String[]{"头显 SLAM", "手柄 VR6Dof", "手柄 CTRL3DOF"}, new DialogInterface.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda47
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                Main.this.m11lambda$chooseConfig$14$devpulsarvrMain(z, dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$chooseConfig$14$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m11lambda$chooseConfig$14$devpulsarvrMain(final boolean z, DialogInterface dialogInterface, final int i) {
        new AlertDialog.Builder(this).setTitle("仅使用可信的 .82 配置快照").setMessage("需本套设备 VrConfiguration 的前 10208 字节。原始 HID、XML 或其他版本配置不能直接使用。原生库可能退出。").setPositiveButton("选择文件", new DialogInterface.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda35
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface2, int i2) {
                Main.this.m10lambda$chooseConfig$13$devpulsarvrMain(z, i, dialogInterface2, i2);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$chooseConfig$13$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m10lambda$chooseConfig$13$devpulsarvrMain(boolean z, int i, DialogInterface dialogInterface, int i2) {
        open((z ? REPLAY : CONFIG) + i);
    }

    private byte[] readConfig(DataInputStream dataInputStream) throws IOException {
        byte[] bArr = new byte[10208];
        dataInputStream.readFully(bArr);
        if (dataInputStream.read() != -1) {
            throw new IOException("配置超过 0x27e0 字节");
        }
        return bArr;
    }

    private String initialize(int i, byte[] bArr, byte[] bArr2) throws IOException {
        String str;
        if (i != 1) {
            str = null;
        } else {
            File file = new File(getFilesDir(), "SDmmm1_fp16_480_640.om");
            InputStream open = getAssets().open("SDmmm1_fp16_480_640.om");
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                byte[] bArr3 = new byte[16384];
                while (true) {
                    int read = open.read(bArr3);
                    if (read == -1) {
                        break;
                    }
                    fileOutputStream.write(bArr3, 0, read);
                }
                fileOutputStream.close();
                if (open != null) {
                    open.close();
                }
                str = file.getAbsolutePath();
            } catch (Throwable th) {
                if (open != null) {
                    try {
                        open.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        }
        return probe(i, true, bArr, str, bArr2, null, null, null);
    }

    @Override // android.app.Activity
    protected void onActivityResult(final int i, int i2, final Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == USB) {
            if (this.pending != null) {
                capture();
                return;
            }
            busy(false);
            m46lambda$runTest$1$devpulsarvrMain("USB 授权会话已失效");
        } else if (i2 != -1 || intent == null || intent.getData() == null) {
            busy(false);
            this.archive = null;
            this.replayConfig = null;
            m46lambda$runTest$1$devpulsarvrMain("已取消，未处理文件");
        } else {
            busy(true);
            worker.execute(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda31
                @Override // java.lang.Runnable
                public final void run() {
                    Main.this.m18lambda$onActivityResult$21$devpulsarvrMain(i, intent);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onActivityResult$21$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m18lambda$onActivityResult$21$devpulsarvrMain(final int i, Intent intent) {
        final String initialize;
        try {
            if (i == SAVE) {
                if (this.archive == null) {
                    throw new IOException("采样会话已失效");
                }
                OutputStream openOutputStream = getContentResolver().openOutputStream(intent.getData(), "wt");
                if (openOutputStream == null) {
                    throw new IOException("无法打开目标文件");
                }
                openOutputStream.write(this.archive);
                if (openOutputStream != null) {
                    openOutputStream.close();
                }
                this.archive = null;
                initialize = "已保存原始传输、到达时间和端点描述";
            } else {
                InputStream openInputStream = getContentResolver().openInputStream(intent.getData());
                if (openInputStream == null) {
                    throw new IOException("无法打开文件");
                }
                DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(openInputStream));
                if (i == STEREO) {
                    final StereoReplay stereoReplay = new StereoReplay(dataInputStream);
                    initialize = measured(new Task() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda32
                        @Override // dev.pulsar.vr.Main.Task
                        public final String run(Trace trace) throws Exception {
                            String probe;
                            probe = Main.probe(0, true, null, null, null, stereoReplay.frames, trace == null ? null : trace.poses, null);
                            return probe;
                        }
                    });
                } else if (i == HID) {
                    initialize = Replay.hid(dataInputStream);
                } else {
                    if (i == FRAMES) {
                        initialize = Replay.frames(dataInputStream);
                    } else if (i >= CONFIG && i < 23) {
                        initialize = initialize(i - CONFIG, readConfig(dataInputStream), null);
                    } else if (i >= REPLAY && i < 33) {
                        this.replayConfig = readConfig(dataInputStream);
                        runOnUiThread(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda33
                            @Override // java.lang.Runnable
                            public final void run() {
                                Main.this.m16lambda$onActivityResult$19$devpulsarvrMain(i);
                            }
                        });
                        dataInputStream.close();
                        return;
                    } else if (i >= REPORTS && i < 43) {
                        byte[] bArr = this.replayConfig;
                        this.replayConfig = null;
                        if (bArr == null) {
                            throw new IOException("回放配置已失效");
                        }
                        int i2 = i - REPORTS;
                        initialize = initialize(i2, bArr, Replay.packets(i2, dataInputStream));
                    } else {
                        throw new IOException("未知操作 " + i);
                    }
                    dataInputStream.close();
                }
                dataInputStream.close();
            }
            runOnUiThread(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda34
                @Override // java.lang.Runnable
                public final void run() {
                    Main.this.m17lambda$onActivityResult$20$devpulsarvrMain(initialize);
                }
            });
        } catch (Exception e) {
            failed(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onActivityResult$19$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m16lambda$onActivityResult$19$devpulsarvrMain(final int i) {
        new AlertDialog.Builder(this).setTitle("选择已对齐的 IMU 报告").setMessage("每包 128 字节。手柄要求每包均有双槽。将启动所选算法，按文件顺序提交，不包含图像。").setPositiveButton("选择报告", new DialogInterface.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda37
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                Main.this.m13lambda$onActivityResult$16$devpulsarvrMain(i, dialogInterface, i2);
            }
        }).setNegativeButton("取消", new DialogInterface.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda38
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                Main.this.m14lambda$onActivityResult$17$devpulsarvrMain(dialogInterface, i2);
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda39
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                Main.this.m15lambda$onActivityResult$18$devpulsarvrMain(dialogInterface);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onActivityResult$16$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m13lambda$onActivityResult$16$devpulsarvrMain(int i, DialogInterface dialogInterface, int i2) {
        open((i + REPORTS) - 30);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onActivityResult$17$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m14lambda$onActivityResult$17$devpulsarvrMain(DialogInterface dialogInterface, int i) {
        this.replayConfig = null;
        busy(false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onActivityResult$18$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m15lambda$onActivityResult$18$devpulsarvrMain(DialogInterface dialogInterface) {
        this.replayConfig = null;
        busy(false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onActivityResult$20$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m17lambda$onActivityResult$20$devpulsarvrMain(String str) {
        busy(false);
        m46lambda$runTest$1$devpulsarvrMain(str);
    }

    private void usb() {
        this.output.setText("");
        UsbManager usbManager = (UsbManager) getSystemService(UsbManager.class);
        if (usbManager == null) {
            m46lambda$runTest$1$devpulsarvrMain("系统未提供 USB 服务");
            return;
        }
        Collection<UsbDevice> values = usbManager.getDeviceList().values();
        m46lambda$runTest$1$devpulsarvrMain("Android 可见 USB 设备数  " + values.size());
        for (UsbDevice usbDevice : values) {
            m46lambda$runTest$1$devpulsarvrMain(String.format(Locale.ROOT, "%04x:%04x", Integer.valueOf(usbDevice.getVendorId()), Integer.valueOf(usbDevice.getProductId())));
            for (int i = 0; i < usbDevice.getInterfaceCount(); i++) {
                UsbInterface usbInterface = usbDevice.getInterface(i);
                m46lambda$runTest$1$devpulsarvrMain("  接口 " + usbInterface.getId() + "/" + usbInterface.getAlternateSetting() + "  类 " + usbInterface.getInterfaceClass() + "." + usbInterface.getInterfaceSubclass());
                for (int i2 = 0; i2 < usbInterface.getEndpointCount(); i2++) {
                    UsbEndpoint endpoint = usbInterface.getEndpoint(i2);
                    m46lambda$runTest$1$devpulsarvrMain(String.format(Locale.ROOT, "    0x%02x  类型 %d  包长 %d", Integer.valueOf(endpoint.getAddress()), Integer.valueOf(endpoint.getType()), Integer.valueOf(endpoint.getMaxPacketSize())));
                }
            }
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(-16051680);
        scrollView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda5
            /*  JADX ERROR: JadxRuntimeException in pass: InlineMethods
                jadx.core.utils.exceptions.JadxRuntimeException: Failed to process method for inline: dev.pulsar.vr.Main.lambda$onCreate$22(android.view.View, android.view.WindowInsets):android.view.WindowInsets
                	at jadx.core.dex.visitors.InlineMethods.processInvokeInsn(InlineMethods.java:76)
                	at jadx.core.dex.visitors.InlineMethods.visit(InlineMethods.java:51)
                Caused by: java.lang.NullPointerException: Cannot invoke "jadx.core.dex.instructions.args.InsnArg.isRegister()" because "arg" is null
                	at jadx.core.dex.instructions.args.RegisterArg.sameRegAndSVar(RegisterArg.java:173)
                	at jadx.core.dex.instructions.args.InsnArg.isSameVar(InsnArg.java:269)
                	at jadx.core.dex.visitors.MarkMethodsForInline.isSyntheticAccessPattern(MarkMethodsForInline.java:118)
                	at jadx.core.dex.visitors.MarkMethodsForInline.inlineMth(MarkMethodsForInline.java:86)
                	at jadx.core.dex.visitors.MarkMethodsForInline.process(MarkMethodsForInline.java:53)
                	at jadx.core.dex.visitors.InlineMethods.processInvokeInsn(InlineMethods.java:65)
                	... 1 more
                */
            @Override // android.view.View.OnApplyWindowInsetsListener
            public final android.view.WindowInsets onApplyWindowInsets(android.view.View r1, android.view.WindowInsets r2) {
                /*
                    r0 = this;
                    android.view.WindowInsets r1 = dev.pulsar.vr.Main.lambda$onCreate$22(r1, r2)
                    return r1
                */
                throw new UnsupportedOperationException("Method not decompiled: dev.pulsar.vr.Main$$ExternalSyntheticLambda5.onApplyWindowInsets(android.view.View, android.view.WindowInsets):android.view.WindowInsets");
            }
        });
        this.panel = new LinearLayout(this);
        this.panel.setOrientation(1);
        this.panel.setPadding(dp(22), dp(18), dp(22), dp(24));
        scrollView.addView(this.panel);
        setContentView(scrollView);
        label("P U L S A R     /     09", 15, -9966894).setTypeface(Typeface.MONOSPACE);
        label("追踪输入与自检", 28, -1249025).setTypeface(Typeface.DEFAULT_BOLD);
        label(Build.MODEL + "   ·   Android " + Build.VERSION.RELEASE + "   ·   ARM64", 14, -5851442);
        this.tracing = new CheckBox(this);
        this.tracing.setText("PULSAR Trace · 记录传感器与位姿，不保存画面");
        this.tracing.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda16
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                Main.this.m19lambda$onCreate$23$devpulsarvrMain(compoundButton, z);
            }
        });
        this.panel.addView(this.tracing);
        this.marker = button("标记异常 · 本轮最后一次", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda21
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m20lambda$onCreate$24$devpulsarvrMain(view);
            }
        });
        button("启动 6DoF 联动服务 · 推送给 PULSAR-Home", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda22
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m21lambda$onCreate$25$devpulsarvrMain(view);
            }
        });
        this.stopBridge = button("停止 6DoF 联动", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda23
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m22lambda$onCreate$26$devpulsarvrMain(view);
            }
        });
        button("本机标定 · 运动验证 15 秒", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda24
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m23lambda$onCreate$27$devpulsarvrMain(view);
            }
        });
        button("本机标定 · 连续融合 120 秒", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda25
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m24lambda$onCreate$28$devpulsarvrMain(view);
            }
        });
        button("双手光学与惯性融合 · 15 秒", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda26
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m25lambda$onCreate$29$devpulsarvrMain(view);
            }
        });
        button("手柄光学 Init · 模板手柄参数 + 原厂 OM", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda27
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m28lambda$onCreate$32$devpulsarvrMain(view);
            }
        });
        button("读取套件标定", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda28
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m29lambda$onCreate$33$devpulsarvrMain(view);
            }
        });
        button("检查三套原厂接口", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m30lambda$onCreate$34$devpulsarvrMain(view);
            }
        });
        button("读取 USB 接口列表", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m31lambda$onCreate$35$devpulsarvrMain(view);
            }
        });
        button("采集 HID 原始传输", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m32lambda$onCreate$36$devpulsarvrMain(view);
            }
        });
        button("B 帧光点 · 原厂 FindBlob", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m33lambda$onCreate$37$devpulsarvrMain(view);
            }
        });
        button("双目与手柄实测", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m34lambda$onCreate$38$devpulsarvrMain(view);
            }
        });
        button("实时融合 · 原厂样例标定 · 48 帧", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m35lambda$onCreate$39$devpulsarvrMain(view);
            }
        });
        label("离线检查   /   选择已组装的原始文件", 16, -9966894);
        button("IMU 与标定报告 · 每包 128 字节", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m36lambda$onCreate$40$devpulsarvrMain(view);
            }
        });
        button("双目灰度帧 · 1280 × 481", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda13
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m37lambda$onCreate$41$devpulsarvrMain(view);
            }
        });
        label("原厂库实验   /   初始化与回放", 16, -9966894);
        label("连续 IMU 和双目回放会调用 Start。原生调用可能导致应用退出，请先保存上方检查结果。", 14, -5851442);
        button("头显    SLAM", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda14
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m38lambda$onCreate$42$devpulsarvrMain(view);
            }
        });
        button("手柄    光学 6DoF", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda15
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m39lambda$onCreate$43$devpulsarvrMain(view);
            }
        });
        button("手柄    惯性 3DoF", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m40lambda$onCreate$44$devpulsarvrMain(view);
            }
        });
        button("用原厂配置快照测试 Init", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda18
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m41lambda$onCreate$45$devpulsarvrMain(view);
            }
        });
        button("双目 + IMU 联合回放 · PVR7", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda19
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m43lambda$onCreate$47$devpulsarvrMain(view);
            }
        });
        button("连续 IMU 回放 · 配置 + 报告", new View.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda20
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Main.this.m44lambda$onCreate$48$devpulsarvrMain(view);
            }
        });
        label("本次结果   /   长按复制", 16, -9966894);
        this.output = label("请选择一项检查", 14, -1249025);
        this.output.setTypeface(Typeface.MONOSPACE);
        this.output.setTextIsSelectable(true);
    }

    /*  JADX ERROR: NullPointerException in pass: MarkMethodsForInline
        java.lang.NullPointerException: Cannot invoke "jadx.core.dex.instructions.args.InsnArg.isRegister()" because "arg" is null
        	at jadx.core.dex.instructions.args.RegisterArg.sameRegAndSVar(RegisterArg.java:173)
        	at jadx.core.dex.instructions.args.InsnArg.isSameVar(InsnArg.java:269)
        	at jadx.core.dex.visitors.MarkMethodsForInline.isSyntheticAccessPattern(MarkMethodsForInline.java:118)
        	at jadx.core.dex.visitors.MarkMethodsForInline.inlineMth(MarkMethodsForInline.java:86)
        	at jadx.core.dex.visitors.MarkMethodsForInline.process(MarkMethodsForInline.java:53)
        	at jadx.core.dex.visitors.MarkMethodsForInline.visit(MarkMethodsForInline.java:37)
        */
    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ android.view.WindowInsets lambda$onCreate$22(android.view.View r4, android.view.WindowInsets r5) {
        /*
            int r0 = r5.getSystemWindowInsetLeft()
            int r1 = r5.getSystemWindowInsetTop()
            int r2 = r5.getSystemWindowInsetRight()
            int r3 = r5.getSystemWindowInsetBottom()
            r4.setPadding(r0, r1, r2, r3)
            return r5
        */
        throw new UnsupportedOperationException("Method not decompiled: dev.pulsar.vr.Main.lambda$onCreate$22(android.view.View, android.view.WindowInsets):android.view.WindowInsets");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$23$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m19lambda$onCreate$23$devpulsarvrMain(CompoundButton compoundButton, boolean z) {
        this.enabled = z;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$24$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m20lambda$onCreate$24$devpulsarvrMain(View view) {
        Trace trace = this.active;
        if (trace != null) {
            trace.marker = System.nanoTime();
        }
        Toast.makeText(this, trace == null ? "没有运行中的追踪" : "已标记", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$25$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m21lambda$onCreate$25$devpulsarvrMain(View view) {
        startBridgeMode();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$26$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m22lambda$onCreate$26$devpulsarvrMain(View view) {
        Live live = this.activeLive;
        if (live != null) {
            live.close();
            Toast.makeText(this, "正在停止 6DoF 联动...", 0).show();
            return;
        }
        Toast.makeText(this, "当前未运行 6DoF 联动", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$27$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m23lambda$onCreate$27$devpulsarvrMain(View view) {
        calibrated(225, false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$28$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m24lambda$onCreate$28$devpulsarvrMain(View view) {
        calibrated(1800, false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$29$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m25lambda$onCreate$29$devpulsarvrMain(View view) {
        calibrated(225, true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$32$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m28lambda$onCreate$32$devpulsarvrMain(View view) {
        busy(true);
        worker.execute(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda36
            @Override // java.lang.Runnable
            public final void run() {
                Main.this.m27lambda$onCreate$31$devpulsarvrMain();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$31$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m27lambda$onCreate$31$devpulsarvrMain() {
        try {
            DataInputStream dataInputStream = new DataInputStream(getAssets().open("sample-mode2.bin"));
            final String initialize = initialize(1, readConfig(dataInputStream), null);
            runOnUiThread(new Runnable() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda30
                @Override // java.lang.Runnable
                public final void run() {
                    Main.this.m26lambda$onCreate$30$devpulsarvrMain(initialize);
                }
            });
            dataInputStream.close();
        } catch (Exception e) {
            failed(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$30$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m26lambda$onCreate$30$devpulsarvrMain(String str) {
        busy(false);
        m46lambda$runTest$1$devpulsarvrMain(str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$33$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m29lambda$onCreate$33$devpulsarvrMain(View view) {
        this.calibrating = true;
        selectEndpoint();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$34$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m30lambda$onCreate$34$devpulsarvrMain(View view) {
        runTest(-1, false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$35$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m31lambda$onCreate$35$devpulsarvrMain(View view) {
        usb();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$36$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m32lambda$onCreate$36$devpulsarvrMain(View view) {
        this.calibrating = false;
        this.video = false;
        selectEndpoint();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$37$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m33lambda$onCreate$37$devpulsarvrMain(View view) {
        this.optical = true;
        this.calibrating = false;
        this.video = true;
        this.fusion = false;
        selectEndpoint();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$38$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m34lambda$onCreate$38$devpulsarvrMain(View view) {
        this.optical = false;
        this.calibrating = false;
        this.video = true;
        this.fusion = false;
        selectEndpoint();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$39$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m35lambda$onCreate$39$devpulsarvrMain(View view) {
        calibrated(48, false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$40$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m36lambda$onCreate$40$devpulsarvrMain(View view) {
        open(HID);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$41$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m37lambda$onCreate$41$devpulsarvrMain(View view) {
        open(FRAMES);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$42$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m38lambda$onCreate$42$devpulsarvrMain(View view) {
        runTest(0, true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$43$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m39lambda$onCreate$43$devpulsarvrMain(View view) {
        runTest(1, true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$44$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m40lambda$onCreate$44$devpulsarvrMain(View view) {
        runTest(2, true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$45$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m41lambda$onCreate$45$devpulsarvrMain(View view) {
        chooseConfig(false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$47$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m43lambda$onCreate$47$devpulsarvrMain(View view) {
        new AlertDialog.Builder(this).setTitle("SLAM 双目回放").setMessage("仅选可信的 PVR7 短录制。文件内含原生配置，错误配置可能导致应用退出。开启 Trace 可保存逐帧结果。").setPositiveButton("选择文件", new DialogInterface.OnClickListener() { // from class: dev.pulsar.vr.Main$$ExternalSyntheticLambda44
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                Main.this.m42lambda$onCreate$46$devpulsarvrMain(dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$46$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m42lambda$onCreate$46$devpulsarvrMain(DialogInterface dialogInterface, int i) {
        open(STEREO);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$48$dev-pulsar-vr-Main  reason: not valid java name */
    public /* synthetic */ void m44lambda$onCreate$48$devpulsarvrMain(View view) {
        chooseConfig(true);
    }
}

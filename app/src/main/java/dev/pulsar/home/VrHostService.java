package dev.pulsar.home;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Presentation;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.graphics.SurfaceTexture;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;
import dev.pulsar.home.CinemaPlayer;
import dev.pulsar.home.PcDesktopClient;
import dev.pulsar.home.PulsarPoseClient;
import dev.pulsar.home.VrHostService;
import dev.pulsar.home.VrHudOverlay;
import java.util.Locale;
import java.util.concurrent.locks.LockSupport;
/* loaded from: classes.dex */
public final class VrHostService extends Service {
    private static final String CH_ID = "pulsar_home_vr";
    private static final String TAG = "PulsarHostSvc";
    private static volatile VrHostService instance;
    private CinemaPlayer cinemaPlayer;
    private DisplayManager displayManager;
    private VrHudOverlay hudOverlay;
    private Thread hudThread;
    private MediaProjection mediaProjection;
    private PcDesktopClient pcDesktop;
    private VirtualDisplay phoneVirtualDisplay;
    private VrPresentation presentation;
    private PulsarPoseClient pulsarClient;
    private Surface renderSurface;
    private Thread renderThread;
    private volatile boolean rendering;
    private StatusListener statusListener;
    private HostUiBridge uiBridge;
    private Cv10UsbDriver usbDriver;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private int renderW = 3200;
    private int renderH = VrHudOverlay.W;
    private float targetRefreshHz = 90.0f;
    private final SurfaceTexture[] winTextures = new SurfaceTexture[5];
    private final Surface[] winSurfaces = new Surface[5];
    private final boolean[] winDirty = new boolean[5];
    private final boolean[] winHasFrame = new boolean[5];
    private int projW = 1920;
    private int projH = VrHudOverlay.BUF_H;
    public volatile float ipdMm = 64.0f;
    public volatile float manualCenterShift = 0.0f;
    public volatile boolean enableDistortion = true;
    public volatile boolean stabilizationEnabled = true;
    public volatile float cinemaDim = 1.0f;
    public volatile float screenDistance = 2.4f;
    public volatile float screenWidth = 2.4f;
    public volatile float screenCurvature = 0.35f;
    public volatile float screenPitchDeg = 0.0f;
    public volatile int cinemaLockMode = 0;
    public volatile boolean rollLock = true;
    public volatile float predictLeadMs = 20.0f;
    public volatile boolean forcePortrait = false;
    public volatile int phoneStereoMode = 0;
    public volatile boolean phoneSwapEyes = false;
    public volatile boolean phoneCrop169 = true;
    public volatile int cinemaStereoMode = 1;
    public volatile boolean cinemaSwapEyes = false;
    public volatile boolean requirePulsar = false;
    public volatile boolean gazeMode = false;
    public volatile boolean screenInteract = false;
    public volatile boolean hudVisible = true;
    public volatile boolean hz90Preferred = true;
    public volatile String savedPcHost = HomePrefs.DEF_PC_HOST;
    public volatile int savedPcPort = HomePrefs.DEF_PC_PORT;
    private volatile String cinemaTitle = "未选择本地视频";
    private volatile boolean phoneWinVisible = true;
    private volatile boolean cinemaWinVisible = false;
    private volatile boolean pcWinVisible = false;
    private volatile float pcAspect = 1.7777778f;
    private volatile String displayInfo = "未连接外屏（可用单屏预览）";
    private volatile String extraInfo = "";
    private final DisplayManager.DisplayListener displayListener = new AnonymousClass1();

    /* loaded from: classes.dex */
    public interface HostUiBridge {
        void onRequestPhoneProjection();

        void onRequestVideoPicker();
    }

    /* loaded from: classes.dex */
    public interface StatusListener {
        void onStatusChanged(String str);
    }

    public static VrHostService getInstance() {
        return instance;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: dev.pulsar.home.VrHostService$1  reason: invalid class name */
    /* loaded from: classes.dex */
    public class AnonymousClass1 implements DisplayManager.DisplayListener {
        AnonymousClass1() {
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onDisplayAdded$0$dev-pulsar-home-VrHostService$1  reason: not valid java name */
        public /* synthetic */ void m74lambda$onDisplayAdded$0$devpulsarhomeVrHostService$1() {
            VrHostService.this.tryAttachExternalDisplay();
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayAdded(int i) {
            VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.AnonymousClass1.this.m74lambda$onDisplayAdded$0$devpulsarhomeVrHostService$1();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onDisplayRemoved$1$dev-pulsar-home-VrHostService$1  reason: not valid java name */
        public /* synthetic */ void m76lambda$onDisplayRemoved$1$devpulsarhomeVrHostService$1() {
            VrHostService.this.tryAttachExternalDisplay();
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayRemoved(int i) {
            VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.AnonymousClass1.this.m76lambda$onDisplayRemoved$1$devpulsarhomeVrHostService$1();
                }
            });
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayChanged(int i) {
            if (i == 0) {
                VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$1$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHostService.AnonymousClass1.this.m75lambda$onDisplayChanged$2$devpulsarhomeVrHostService$1();
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onDisplayChanged$2$dev-pulsar-home-VrHostService$1  reason: not valid java name */
        public /* synthetic */ void m75lambda$onDisplayChanged$2$devpulsarhomeVrHostService$1() {
            VrHostService.this.resizePhoneVirtualDisplayIfNeeded();
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        instance = this;
        DebugLogger.init(this);
        HomePrefs.applyToService(HomePrefs.load(this), this);
        VrEngineNative.create();
        this.displayManager = (DisplayManager) getSystemService("display");
        this.usbDriver = new Cv10UsbDriver(this);
        this.cinemaPlayer = new CinemaPlayer(this);
        this.pcDesktop = new PcDesktopClient();
        this.pulsarClient = new PulsarPoseClient();
        this.pulsarClient.setInputListener(new AnonymousClass2());
        this.pulsarClient.start();
        this.hudOverlay = new VrHudOverlay(this, buildHudActions());
        startAsForeground(false);
        if (this.displayManager != null) {
            this.displayManager.registerDisplayListener(this.displayListener, this.mainHandler);
        }
        if (Runtime82Importer.isInstalled(this)) {
            this.extraInfo = VrEngineNative.load6DofRuntime(Runtime82Importer.getRuntimeDir(this).getAbsolutePath());
        }
        this.usbDriver.startTracking(false);
        tryAttachExternalDisplay();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: dev.pulsar.home.VrHostService$2  reason: invalid class name */
    /* loaded from: classes.dex */
    public class AnonymousClass2 implements PulsarPoseClient.InputListener {
        AnonymousClass2() {
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onControllerClick$0$dev-pulsar-home-VrHostService$2  reason: not valid java name */
        public /* synthetic */ void m77lambda$onControllerClick$0$devpulsarhomeVrHostService$2() {
            VrHostService.this.clickHovered();
        }

        @Override // dev.pulsar.home.PulsarPoseClient.InputListener
        public void onControllerClick(int i, int i2) {
            VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.AnonymousClass2.this.m77lambda$onControllerClick$0$devpulsarhomeVrHostService$2();
                }
            });
        }

        @Override // dev.pulsar.home.PulsarPoseClient.InputListener
        public void onControllerStickSwipe(boolean z) {
            VrAccessibilityService vrAccessibilityService = VrAccessibilityService.getInstance();
            if (vrAccessibilityService != null) {
                vrAccessibilityService.swipeFeedNext(z);
            }
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        return 1;
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    public void setStatusListener(StatusListener statusListener) {
        this.statusListener = statusListener;
        notifyStatus();
    }

    public void setUiBridge(HostUiBridge hostUiBridge) {
        this.uiBridge = hostUiBridge;
    }

    public PulsarPoseClient getPulsarClient() {
        return this.pulsarClient;
    }

    public VrHudOverlay getHudOverlay() {
        return this.hudOverlay;
    }

    public void toggleHud() {
        if (this.hudOverlay != null) {
            if (!this.hudVisible) {
                this.hudVisible = true;
                this.hudOverlay.setCollapsed(false);
                return;
            }
            this.hudOverlay.setCollapsed(true ^ this.hudOverlay.isCollapsed());
        }
    }

    public Cv10UsbDriver getUsbDriver() {
        return this.usbDriver;
    }

    public void refreshUsbTracking() {
        if (this.usbDriver != null) {
            this.usbDriver.startTracking(false);
            notifyStatus();
        }
    }

    public void saveSettings() {
        HomePrefs.saveFromService(this, this);
    }

    public HomePrefs resetSpatialAndOptics() {
        HomePrefs resetSpatialAndOptics = HomePrefs.resetSpatialAndOptics(this, this);
        DebugLogger.log("PREFS", "Reset spatial & optical settings to factory defaults");
        notifyStatus();
        return resetSpatialAndOptics;
    }

    public String getStatusSummary() {
        String str;
        String str2;
        PulsarPoseClient.Snapshot snapshot = this.pulsarClient != null ? this.pulsarClient.state : null;
        if (snapshot != null && snapshot.connected) {
            str = "PULSAR 6DoF 已联动 (" + snapshot.hz + "Hz · 头" + (snapshot.head6Dof ? "✓" : "-") + " 左手" + (snapshot.hand1Valid ? "✓" : "-") + " 右手" + (snapshot.hand2Valid ? "✓" : "-") + ")";
        } else if (!this.requirePulsar) {
            str = "未联动 PULSAR（当前回落 " + this.usbDriver.getStatus() + "）";
        } else {
            str = "等待 PULSAR 6DoF 推送 (127.0.0.1:28082)";
        }
        float[] imuDebug = VrEngineNative.getImuDebug();
        String str3 = "";
        if (imuDebug == null || imuDebug.length < 13 || imuDebug[0] <= 0.0f) {
            str2 = "";
        } else {
            str2 = String.format(Locale.ROOT, "\nCV10 IMU: pkt=%.0f dt=%.1fms A=(%.2f,%.2f,%.2f) G=(%.1f,%.1f,%.1f) bias=(%.2f,%.2f,%.2f)", Float.valueOf(imuDebug[1]), Float.valueOf(imuDebug[3]), Float.valueOf(imuDebug[4]), Float.valueOf(imuDebug[5]), Float.valueOf(imuDebug[6]), Float.valueOf(imuDebug[7]), Float.valueOf(imuDebug[8]), Float.valueOf(imuDebug[9]), Float.valueOf(imuDebug[10]), Float.valueOf(imuDebug[11]), Float.valueOf(imuDebug[12]));
        }
        StringBuilder append = new StringBuilder().append("显示: ").append(this.displayInfo).append("\n追踪: ").append(str).append(str2);
        if (!this.extraInfo.isEmpty()) {
            str3 = "\n状态: " + this.extraInfo;
        }
        return append.append(str3).append("\n无障碍手势: ").append(VrAccessibilityService.isConnected() ? "已启用" : "未启用（用于射线点按/刷抖音）").toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyStatus() {
        final StatusListener statusListener = this.statusListener;
        if (statusListener != null) {
            this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.this.m70lambda$notifyStatus$0$devpulsarhomeVrHostService(statusListener);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$notifyStatus$0$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m70lambda$notifyStatus$0$devpulsarhomeVrHostService(StatusListener statusListener) {
        statusListener.onStatusChanged(getStatusSummary());
    }

    private void startAsForeground(boolean z) {
        int i;
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(new NotificationChannel(CH_ID, "PULSAR Home VR 引擎", 2));
        }
        Notification build = new Notification.Builder(this, CH_ID).setContentTitle("PULSAR Home 空间桌面运行中").setContentText("保持眼镜外屏渲染与 6DoF/投屏连接").setSmallIcon(17301561).build();
        if (Build.VERSION.SDK_INT >= 29) {
            if (Build.VERSION.SDK_INT >= 34) {
                i = 1073741824;
            } else {
                i = 16;
            }
            if (z) {
                i |= 32;
            }
            startForeground(1001, build, i);
            return;
        }
        startForeground(1001, build);
    }

    public Display findExternalDisplay() {
        Display[] displays;
        if (this.displayManager == null) {
            return null;
        }
        Display[] displays2 = this.displayManager.getDisplays("android.hardware.display.category.PRESENTATION");
        if (displays2 != null && displays2.length > 0) {
            return displays2[0];
        }
        for (Display display : this.displayManager.getDisplays()) {
            if (display.getDisplayId() != 0) {
                return display;
            }
        }
        return null;
    }

    public void tryAttachExternalDisplay() {
        Display findExternalDisplay = findExternalDisplay();
        if (findExternalDisplay == null) {
            if (this.presentation != null) {
                this.presentation.dismiss();
                this.presentation = null;
            }
            this.usbDriver.setExternalDisplayAttached(false);
            this.displayInfo = "未检测到 CV10 外屏（可点击“单屏预览”体验）";
            notifyStatus();
            return;
        }
        this.usbDriver.setExternalDisplayAttached(true);
        if (this.presentation != null && this.presentation.getDisplay().getDisplayId() == findExternalDisplay.getDisplayId()) {
            return;
        }
        if (this.presentation != null) {
            this.presentation.dismiss();
            this.presentation = null;
        }
        Display.Mode pickBestMode = pickBestMode(findExternalDisplay);
        this.targetRefreshHz = pickBestMode != null ? pickBestMode.getRefreshRate() : findExternalDisplay.getRefreshRate();
        this.displayInfo = String.format("%s (%dx%d @ %.1f Hz)", findExternalDisplay.getName(), Integer.valueOf(pickBestMode != null ? pickBestMode.getPhysicalWidth() : 3200), Integer.valueOf(pickBestMode != null ? pickBestMode.getPhysicalHeight() : VrHudOverlay.W), Float.valueOf(this.targetRefreshHz));
        DebugLogger.logf("DISPLAY", "Attached external display id=%d %s modeId=%d", Integer.valueOf(findExternalDisplay.getDisplayId()), this.displayInfo, Integer.valueOf(pickBestMode != null ? pickBestMode.getModeId() : -1));
        this.presentation = new VrPresentation(this, findExternalDisplay, pickBestMode);
        this.presentation.show();
        notifyStatus();
    }

    private static Display.Mode pickBestMode(Display display) {
        Display.Mode[] supportedModes = display.getSupportedModes();
        Display.Mode mode = display.getMode();
        for (Display.Mode mode2 : supportedModes) {
            boolean z = true;
            boolean z2 = mode2.getPhysicalWidth() == 3200 && mode2.getPhysicalHeight() == 1600;
            z = (mode.getPhysicalWidth() == 3200 && mode.getPhysicalHeight() == 1600) ? false : false;
            if ((z2 && !z) || (z2 == z && mode2.getRefreshRate() > mode.getRefreshRate())) {
                mode = mode2;
            }
        }
        return mode;
    }

    public synchronized void attachRenderSurface(Surface surface, int i, int i2) {
        stopRenderLoop();
        this.renderSurface = surface;
        this.renderW = i;
        this.renderH = i2;
        startRenderLoop();
    }

    public synchronized void detachRenderSurface() {
        stopRenderLoop();
        this.renderSurface = null;
    }

    private void startRenderLoop() {
        if (this.renderSurface == null) {
            return;
        }
        this.rendering = true;
        this.renderThread = new Thread(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                VrHostService.this.m73lambda$startRenderLoop$3$devpulsarhomeVrHostService();
            }
        }, "PulsarRenderThread");
        this.renderThread.start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Type inference failed for: r0v72, types: [java.lang.Throwable] */
    /* renamed from: lambda$startRenderLoop$3$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m73lambda$startRenderLoop$3$devpulsarhomeVrHostService() {
        int i;
        float[] fArr;
        boolean z;
        int i2;
        float[] fArr2;
        if (!VrEngineNative.initSurface(this.renderSurface, this.renderW, this.renderH)) {
            this.extraInfo = "EGL 初始化失败";
            DebugLogger.logf("EGL", "initSurface FAILED (%dx%d)", Integer.valueOf(this.renderW), Integer.valueOf(this.renderH));
            notifyStatus();
            return;
        }
        DebugLogger.logf("EGL", "initSurface OK (%dx%d target=%.1fHz)", Integer.valueOf(this.renderW), Integer.valueOf(this.renderH), Float.valueOf(this.targetRefreshHz));
        int i3 = 0;
        int i4 = 0;
        while (true) {
            final int i4F = i4;
            i = 5;
            if (i4 >= 5) {
                break;
            }
            SurfaceTexture surfaceTexture = new SurfaceTexture(VrEngineNative.getWindowTexture(i4));
            if (i4 == 4) {
                surfaceTexture.setDefaultBufferSize(VrHudOverlay.BUF_W, VrHudOverlay.BUF_H);
            } else {
                surfaceTexture.setDefaultBufferSize(2560, 1440);
            }
            surfaceTexture.setOnFrameAvailableListener(new SurfaceTexture.OnFrameAvailableListener() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda1
                @Override // android.graphics.SurfaceTexture.OnFrameAvailableListener
                public final void onFrameAvailable(SurfaceTexture surfaceTexture2) {
                    VrHostService.this.m71lambda$startRenderLoop$1$devpulsarhomeVrHostService(i4F, surfaceTexture2);
                }
            });
            this.winTextures[i4] = surfaceTexture;
            this.winSurfaces[i4] = new Surface(surfaceTexture);
            this.winDirty[i4] = false;
            this.winHasFrame[i4] = false;
            i4++;
        }
        if (this.hudOverlay != null) {
            this.hudOverlay.attachSurface(this.winSurfaces[4]);
            this.hudThread = new Thread(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.this.m72lambda$startRenderLoop$2$devpulsarhomeVrHostService();
                }
            }, "PulsarHudThread");
            this.hudThread.start();
        }
        boolean z2 = true;
        if (Build.VERSION.SDK_INT >= 31 && this.renderSurface != null) {
            try {
                this.renderSurface.setFrameRate(this.targetRefreshHz, 1, 1);
            } catch (Throwable th) {
            }
        }
        if (this.mediaProjection != null && this.phoneVirtualDisplay == null) {
            this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.this.recreatePhoneVirtualDisplay();
                }
            });
        }
        float[] fArr3 = new float[16];
        long nanoTime = System.nanoTime();
        long currentTimeMillis = System.currentTimeMillis();
        long round = Math.round(1.0E9d / Math.max(60.0f, this.targetRefreshHz));
        long nanoTime2 = System.nanoTime();
        int i5 = 0;
        while (true) {
            if (!this.rendering) {
                break;
            }
            long nanoTime3 = System.nanoTime();
            long j = nanoTime2 - nanoTime3;
            if (j > 300000 && j < 25000000) {
                LockSupport.parkNanos(j - 200000);
                nanoTime3 = System.nanoTime();
                fArr = fArr3;
            } else {
                fArr = fArr3;
                if (j < (-round)) {
                    nanoTime2 = nanoTime3;
                }
            }
            nanoTime2 += round;
            float max = Math.max(0.001f, Math.min(0.05f, ((float) (nanoTime3 - nanoTime)) * 1.0E-9f));
            int i6 = 0;
            while (i6 < i) {
                if (!this.winDirty[i6] || this.winTextures[i6] == null) {
                    fArr2 = fArr;
                } else {
                    this.winDirty[i6] = false;
                    try {
                        this.winTextures[i6].updateTexImage();
                        fArr2 = fArr;
                        try {
                            this.winTextures[i6].getTransformMatrix(fArr2);
                            this.winHasFrame[i6] = z2;
                            VrEngineNative.setWindowTexMatrix(i6, fArr2, z2);
                        } catch (Exception e) {
                        }
                    } catch (Exception e2) {
                        fArr2 = fArr;
                    }
                }
                i6++;
                fArr = fArr2;
            }
            float[] fArr4 = fArr;
            applyWindowConfigs();
            VrEngineNative.renderFrame(max);
            i5 += z2 ? 1 : 0;
            if (!DebugLogger.isEnabled()) {
                z = z2;
                i2 = 0;
            } else {
                long currentTimeMillis2 = System.currentTimeMillis();
                long j2 = currentTimeMillis2 - currentTimeMillis;
                if (j2 < 3000) {
                    i2 = 0;
                    z = true;
                } else {
                    float max2 = (i5 * 1000.0f) / ((float) Math.max(1L, j2));
                    PulsarPoseClient.Snapshot snapshot = this.pulsarClient != null ? this.pulsarClient.state : null;
                    float[] hoveredHit = VrEngineNative.getHoveredHit();
                    i2 = 0;
                    z = true;
                    DebugLogger.logf("HEARTBEAT", "fps=%.1f surf=%dx%d track=%d pulsar=%s(%dHz) head=(%.2f,%.2f,%.2f) h1=%s h2=%s hov=%d(%.2f,%.2f)", Float.valueOf(max2), Integer.valueOf(this.renderW), Integer.valueOf(this.renderH), Integer.valueOf(VrEngineNative.getTrackingState()), (snapshot == null || !snapshot.connected) ? "OFF" : "ON", Integer.valueOf(snapshot != null ? snapshot.hz : 0), Float.valueOf(snapshot != null ? snapshot.headX : 0.0f), Float.valueOf(snapshot != null ? snapshot.headY : 0.0f), Float.valueOf(snapshot != null ? snapshot.headZ : 0.0f), (snapshot == null || !snapshot.hand1Valid) ? "0" : "1", (snapshot == null || !snapshot.hand2Valid) ? "0" : "1", Integer.valueOf((int) hoveredHit[0]), Float.valueOf(hoveredHit[1]), Float.valueOf(hoveredHit[2]));
                    currentTimeMillis = currentTimeMillis2;
                    i5 = 0;
                }
            }
            i3 = i2;
            fArr3 = fArr4;
            nanoTime = nanoTime3;
            z2 = z;
            i = 5;
        }
        int i7 = i3;
        if (this.hudOverlay != null) {
            this.hudOverlay.attachSurface(null);
        }
        for (int i8 = i7; i8 < 5; i8++) {
            if (this.winSurfaces[i8] != null) {
                this.winSurfaces[i8].release();
                this.winSurfaces[i8] = null;
            }
            if (this.winTextures[i8] != null) {
                this.winTextures[i8].release();
                this.winTextures[i8] = null;
            }
        }
        VrEngineNative.releaseSurface();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startRenderLoop$1$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m71lambda$startRenderLoop$1$devpulsarhomeVrHostService(int i, SurfaceTexture surfaceTexture) {
        this.winDirty[i] = true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startRenderLoop$2$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m72lambda$startRenderLoop$2$devpulsarhomeVrHostService() {
        while (this.rendering) {
            try {
                if (this.hudVisible) {
                    syncHudStatus();
                    float[] hoveredHit = VrEngineNative.getHoveredHit();
                    this.hudOverlay.updateHoverAndDraw(((int) hoveredHit[0]) == 4, hoveredHit[1], hoveredHit[2]);
                }
                Thread.sleep(33L);
            } catch (InterruptedException e) {
                return;
            } catch (Throwable th) {
            }
        }
    }

    private void stopRenderLoop() {
        this.rendering = false;
        if (this.hudThread != null) {
            this.hudThread.interrupt();
            try {
                this.hudThread.join(500L);
            } catch (InterruptedException e) {
            }
            this.hudThread = null;
        }
        if (this.renderThread != null) {
            try {
                this.renderThread.join(1000L);
            } catch (InterruptedException e2) {
            }
            this.renderThread = null;
        }
    }

    private void syncHudStatus() {
        VrHudOverlay.HudStatus hudStatus = this.hudOverlay.status;
        hudStatus.phoneCapturing = this.mediaProjection != null;
        hudStatus.phonePortrait = this.forcePortrait;
        hudStatus.phoneStereoMode = this.phoneStereoMode;
        hudStatus.phoneSwapEyes = this.phoneSwapEyes;
        hudStatus.phoneCrop169 = this.phoneCrop169;
        hudStatus.cinemaLockMode = this.cinemaLockMode;
        hudStatus.cinemaPlaying = this.cinemaPlayer.isPlaying();
        hudStatus.cinemaTitle = this.cinemaTitle;
        hudStatus.stereoMode = this.cinemaStereoMode;
        hudStatus.swapEyes = this.cinemaSwapEyes;
        hudStatus.cinemaDim = this.cinemaDim < 0.5f;
        hudStatus.pcConnected = this.pcWinVisible;
        hudStatus.pcHost = this.savedPcHost;
        hudStatus.hz90 = this.hz90Preferred;
        hudStatus.ipdMm = this.ipdMm;
        hudStatus.screenDist = this.screenDistance;
        hudStatus.screenWidth = this.screenWidth;
        hudStatus.screenCurve = this.screenCurvature;
        hudStatus.distortion = this.enableDistortion;
        hudStatus.requirePulsar = this.requirePulsar;
        hudStatus.gazeMode = this.gazeMode;
        hudStatus.screenInteract = this.screenInteract;
        hudStatus.debugLogging = DebugLogger.isEnabled();
        hudStatus.trackingState = VrEngineNative.getTrackingState();
        if (this.pulsarClient != null) {
            hudStatus.pulsarConnected = this.pulsarClient.state.connected;
            hudStatus.hand1Ok = this.pulsarClient.state.hand1Valid;
            hudStatus.hand2Ok = this.pulsarClient.state.hand2Valid;
            hudStatus.pulsarHz = this.pulsarClient.state.hz;
            hudStatus.headX = this.pulsarClient.state.headX;
            hudStatus.headY = this.pulsarClient.state.headY;
            hudStatus.headZ = this.pulsarClient.state.headZ;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: dev.pulsar.home.VrHostService$3  reason: invalid class name */
    /* loaded from: classes.dex */
    public class AnonymousClass3 implements VrHudOverlay.Actions {
        AnonymousClass3() {
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onTogglePhoneScreen() {
            if (VrHostService.this.mediaProjection != null) {
                VrHostService.this.cinemaWinVisible = false;
                VrHostService.this.phoneWinVisible = true;
                VrHostService.this.cinemaDim = 1.0f;
                VrHostService.this.hudOverlay.showToast("已切回手机应用巨幕");
            } else if (VrHostService.this.uiBridge != null) {
                VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$3$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHostService.AnonymousClass3.this.m81lambda$onTogglePhoneScreen$0$devpulsarhomeVrHostService$3();
                    }
                });
                VrHostService.this.hudOverlay.showToast("请在手机端确认投屏授权");
            } else {
                VrHostService.this.phoneWinVisible = true;
                VrHostService.this.cinemaWinVisible = false;
                VrHostService.this.hudOverlay.showToast("请先打开手机端授权投屏");
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onTogglePhoneScreen$0$dev-pulsar-home-VrHostService$3  reason: not valid java name */
        public /* synthetic */ void m81lambda$onTogglePhoneScreen$0$devpulsarhomeVrHostService$3() {
            VrHostService.this.uiBridge.onRequestPhoneProjection();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onSetPhonePreset(boolean z) {
            VrHostService.this.forcePortrait = z;
            VrHostService.this.phoneWinVisible = true;
            VrHostService.this.cinemaWinVisible = false;
            VrHostService.this.saveSettings();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onPhoneSwipe(boolean z) {
            VrAccessibilityService vrAccessibilityService = VrAccessibilityService.getInstance();
            if (vrAccessibilityService == null) {
                VrHostService.this.hudOverlay.showToast("请先开启无障碍手势服务");
            } else {
                vrAccessibilityService.swipeFeedNext(z);
            }
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onPhoneBack() {
            VrAccessibilityService vrAccessibilityService = VrAccessibilityService.getInstance();
            if (vrAccessibilityService == null) {
                VrHostService.this.hudOverlay.showToast("请先开启无障碍手势服务");
            } else {
                vrAccessibilityService.actionBack();
            }
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onCycleCinemaLockMode() {
            String str;
            VrHostService.this.cinemaLockMode = (VrHostService.this.cinemaLockMode + 1) % 3;
            VrHostService.this.saveSettings();
            if (VrHostService.this.cinemaLockMode == 2) {
                str = "已切换: 绝对锁屏 0DoF（纹丝不动 · 已保存）";
            } else if (VrHostService.this.cinemaLockMode == 1) {
                str = "已切换: 云台柔跟（慢速平滑防晕 · 已保存）";
            } else {
                str = "已切换: 空间悬停 3DoF（钉墙沉浸 · 已保存）";
            }
            VrHostService.this.hudOverlay.showToast(str);
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onToggleScreenInteract() {
            VrHostService.this.screenInteract = !VrHostService.this.screenInteract;
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(VrHostService.this.screenInteract ? "画面光标已开启（静止2.5秒自动隐身）" : "已切换纯净观影（仅菜单显示光标）");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onSetPhoneStereoMode(int i) {
            VrHostService.this.phoneStereoMode = i;
            VrHostService.this.phoneWinVisible = true;
            VrHostService.this.cinemaWinVisible = false;
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onTogglePhoneSwapEyes() {
            VrHostService.this.phoneSwapEyes = !VrHostService.this.phoneSwapEyes;
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(VrHostService.this.phoneSwapEyes ? "投屏 3D：已互换左右眼" : "投屏 3D：已恢复正常眼序");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onTogglePhoneCrop169() {
            VrHostService.this.phoneCrop169 = !VrHostService.this.phoneCrop169;
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(VrHostService.this.phoneCrop169 ? "已开启 16:9 去黑边对位（推荐）" : "已切回全屏铺满采样");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onPlayVideoUri(final Uri uri, String str) {
            VrHostService vrHostService = VrHostService.this;
            if (str == null) {
                str = "本地 3D 视频";
            }
            vrHostService.cinemaTitle = str;
            VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$3$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.AnonymousClass3.this.m80lambda$onPlayVideoUri$1$devpulsarhomeVrHostService$3(uri);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onPlayVideoUri$1$dev-pulsar-home-VrHostService$3  reason: not valid java name */
        public /* synthetic */ void m80lambda$onPlayVideoUri$1$devpulsarhomeVrHostService$3(Uri uri) {
            VrHostService.this.openCinemaVideo(uri);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onOpenSystemVideoPicker$2$dev-pulsar-home-VrHostService$3  reason: not valid java name */
        public /* synthetic */ void m79lambda$onOpenSystemVideoPicker$2$devpulsarhomeVrHostService$3() {
            VrHostService.this.uiBridge.onRequestVideoPicker();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onOpenSystemVideoPicker() {
            if (VrHostService.this.uiBridge != null) {
                VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$3$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHostService.AnonymousClass3.this.m79lambda$onOpenSystemVideoPicker$2$devpulsarhomeVrHostService$3();
                    }
                });
            } else {
                VrHostService.this.hudOverlay.showToast("请在手机端选择本地视频");
            }
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onCinemaPlayPause() {
            VrHostService.this.hudOverlay.showToast(VrHostService.this.cinemaPlayer.togglePlayPause() ? "继续播放" : "已暂停");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onCinemaSeekDelta(int i) {
            VrHostService.this.cinemaPlayer.seekDeltaMs(i);
            VrHostService.this.hudOverlay.showToast(i > 0 ? "快进 15 秒" : "快退 15 秒");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onSetStereoMode(int i) {
            VrHostService.this.cinemaStereoMode = i;
            VrHostService.this.saveSettings();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onToggleSwapEyes() {
            VrHostService.this.cinemaSwapEyes = !VrHostService.this.cinemaSwapEyes;
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(VrHostService.this.cinemaSwapEyes ? "已互换左右眼" : "已恢复正常眼序");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onToggleCinemaDim() {
            VrHostService.this.cinemaDim = VrHostService.this.cinemaDim < 0.5f ? 1.0f : 0.14f;
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(VrHostService.this.cinemaDim < 0.5f ? "影院暗场已开启" : "已恢复星空大厅");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onTogglePcStream() {
            if (VrHostService.this.pcWinVisible) {
                VrHostService.this.disconnectPcDesktop();
                VrHostService.this.hudOverlay.showToast("已断开电脑桌面");
                return;
            }
            VrHostService.this.connectPcDesktop(VrHostService.this.savedPcHost, VrHostService.this.savedPcPort);
            VrHostService.this.hudOverlay.showToast("正在连接 " + VrHostService.this.savedPcHost);
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onLaunchPulsar() {
            if (!PulsarPoseClient.launchPulsarBridge(VrHostService.this)) {
                VrHostService.this.hudOverlay.showToast("未安装 PULSAR 应用 (dev.pulsar.vr)");
            }
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onRecenter() {
            VrEngineNative.recenter();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onToggleRequirePulsar() {
            VrHostService.this.requirePulsar = !VrHostService.this.requirePulsar;
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(VrHostService.this.requirePulsar ? "已设为仅依赖 PULSAR 6DoF" : "已允许无 6DoF 时自动兜底 3DoF");
            VrHostService.this.notifyStatus();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onToggleGazeMode() {
            VrHostService.this.gazeMode = !VrHostService.this.gazeMode;
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(VrHostService.this.gazeMode ? "头控凝视点击已开启" : "已切换回射线点击");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onSetRefreshMode(boolean z) {
            VrHostService.this.hz90Preferred = z;
            VrHostService.this.saveSettings();
            VrHostService.this.extraInfo = VrHostService.this.usbDriver.setCv10RefreshMode(z);
            VrHostService.this.notifyStatus();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onAdjustIpd(float f) {
            VrHostService.this.ipdMm = Math.max(55.0f, Math.min(80.0f, VrHostService.this.ipdMm + f));
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(String.format("瞳距 IPD: %.1f mm（已保存）", Float.valueOf(VrHostService.this.ipdMm)));
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onAdjustDist(float f) {
            VrHostService.this.screenDistance = Math.max(1.2f, Math.min(5.0f, VrHostService.this.screenDistance + f));
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(String.format("屏幕距离: %.2f m（已保存）", Float.valueOf(VrHostService.this.screenDistance)));
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onAdjustWidth(float f) {
            VrHostService.this.screenWidth = Math.max(1.2f, Math.min(4.5f, VrHostService.this.screenWidth + f));
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(String.format("屏幕宽度: %.2f m（已保存）", Float.valueOf(VrHostService.this.screenWidth)));
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onAdjustCurve(float f) {
            VrHostService.this.screenCurvature += f;
            if (VrHostService.this.screenCurvature > 0.8f) {
                VrHostService.this.screenCurvature = 0.0f;
            }
            VrHostService.this.saveSettings();
            VrHostService.this.hudOverlay.showToast(String.format("曲面弧度: %.0f%%（已保存）", Float.valueOf(VrHostService.this.screenCurvature * 100.0f)));
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onToggleDistortion() {
            VrHostService.this.enableDistortion = !VrHostService.this.enableDistortion;
            VrHostService.this.saveSettings();
            DebugLogger.log("HUD", "toggleDistortion=" + VrHostService.this.enableDistortion);
            VrHostService.this.hudOverlay.showToast(VrHostService.this.enableDistortion ? "CV10 畸变校正: 开（已保存）" : "CV10 畸变校正: 关（已保存）");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onResetDefaults() {
            VrHostService.this.resetSpatialAndOptics();
            VrHostService.this.hudOverlay.showToast("已恢复默认空间与光学参数");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onToggleDebugLogging() {
            boolean z = !DebugLogger.isEnabled();
            DebugLogger.setEnabled(VrHostService.this, z, VrHostService.this.getStatusSummary());
            VrHostService.this.hudOverlay.showToast(z ? "已开启调试日志 (debug_logs/)" : "已关闭调试日志");
            VrHostService.this.notifyStatus();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onMarkDebugAnomaly() {
            DebugLogger.markAnomaly(VrHostService.this, "VR HUD 内标记异常", VrHostService.this.getStatusSummary());
            VrHostService.this.hudOverlay.showToast("已记录异常标记到日志");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onExportDebugSnapshot() {
            new Thread(new Runnable() { // from class: dev.pulsar.home.VrHostService$3$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.AnonymousClass3.this.m78lambda$onExportDebugSnapshot$3$devpulsarhomeVrHostService$3();
                }
            }, "HudSnapshot").start();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onExportDebugSnapshot$3$dev-pulsar-home-VrHostService$3  reason: not valid java name */
        public /* synthetic */ void m78lambda$onExportDebugSnapshot$3$devpulsarhomeVrHostService$3() {
            String captureFullSnapshot = DebugLogger.captureFullSnapshot(VrHostService.this, VrHostService.this.getStatusSummary());
            VrHostService.this.hudOverlay.showToast("已导出诊断快照");
            VrHostService.this.extraInfo = "快照: " + captureFullSnapshot;
            VrHostService.this.notifyStatus();
        }
    }

    private VrHudOverlay.Actions buildHudActions() {
        return new AnonymousClass3();
    }

    private void applyWindowConfigs() {
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        float f6;
        VrEngineNative.setOptics(this.ipdMm, this.enableDistortion, this.cinemaDim, this.manualCenterShift, this.presentation != null);
        VrEngineNative.setStabilization(this.stabilizationEnabled);
        VrEngineNative.setCinemaLockConfig(this.cinemaLockMode, this.rollLock, this.predictLeadMs);
        VrEngineNative.setTrackingOptions(this.requirePulsar, this.gazeMode);
        boolean z = this.hudOverlay != null && this.hudOverlay.isCollapsed();
        VrEngineNative.setPointerOptions(z || (this.cinemaWinVisible && !this.screenInteract), this.screenInteract, z, this.hudOverlay != null ? this.hudOverlay.getActiveMinV() : 0.7f);
        boolean z2 = this.cinemaLockMode == 1;
        float max = this.projW / Math.max(1, this.projH);
        if (this.phoneStereoMode == 0) {
            if (this.forcePortrait) {
                max = 0.5625f;
            }
            f = max;
            f2 = 1.0f;
            f3 = 1.0f;
            f4 = 0.0f;
            f5 = 0.0f;
        } else if (this.phoneCrop169) {
            if (this.phoneStereoMode == 2) {
                f6 = 3.5555556f;
            } else {
                f6 = this.phoneStereoMode == 4 ? 0.8888889f : 1.7777778f;
            }
            if (max > f6 + 0.01f) {
                float f7 = f6 / max;
                f4 = (1.0f - f7) * 0.5f;
                f3 = f7;
                f2 = 1.0f;
                f5 = 0.0f;
            } else if (max >= f6 - 0.01f) {
                f2 = 1.0f;
                f3 = 1.0f;
                f4 = 0.0f;
                f5 = 0.0f;
            } else {
                float f8 = max / f6;
                f5 = (1.0f - f8) * 0.5f;
                f3 = 1.0f;
                f2 = f8;
                f4 = 0.0f;
            }
            f = 1.7777778f;
        } else if (this.phoneStereoMode == 2) {
            f = Math.max(1.2f, max * 0.5f);
            f2 = 1.0f;
            f3 = 1.0f;
            f4 = 0.0f;
            f5 = 0.0f;
        } else if (this.phoneStereoMode == 4) {
            f = Math.min(2.4f, max * 2.0f);
            f2 = 1.0f;
            f3 = 1.0f;
            f4 = 0.0f;
            f5 = 0.0f;
        } else {
            f = max;
            f2 = 1.0f;
            f3 = 1.0f;
            f4 = 0.0f;
            f5 = 0.0f;
        }
        int i = (f > 1.0f ? 1 : (f == 1.0f ? 0 : -1));
        float f9 = this.screenWidth;
        if (i < 0) {
            f9 *= 0.56f;
        }
        float f10 = (this.pcWinVisible && this.phoneWinVisible) ? 26.0f : 0.0f;
        VrEngineNative.setWindowUvCrop(0, f4, f5, f3, f2);
        boolean z3 = this.phoneWinVisible;
        float f11 = this.screenPitchDeg;
        float f12 = this.screenDistance;
        float f13 = this.screenCurvature;
        if (i < 0) {
            f13 *= 0.45f;
        }
        boolean z4 = z2;
        VrEngineNative.configureWindow(0, z3, f10, f11, f12, f9, f, f13, this.phoneStereoMode, this.phoneSwapEyes, z4);
        float currentAspect = this.cinemaPlayer.currentAspect(this.cinemaStereoMode);
        VrEngineNative.setWindowUvCrop(1, 0.0f, 0.0f, 1.0f, 1.0f);
        VrEngineNative.configureWindow(1, this.cinemaWinVisible, 0.0f, this.screenPitchDeg, this.screenDistance + 0.6f, this.screenWidth * 1.45f, currentAspect, this.screenCurvature, this.cinemaStereoMode, this.cinemaSwapEyes, z4);
        boolean z5 = z2;
        VrEngineNative.configureWindow(2, this.pcWinVisible, (this.pcWinVisible && this.phoneWinVisible) ? -26.0f : 0.0f, this.screenPitchDeg, this.screenDistance, this.screenWidth * 1.05f, this.pcAspect, this.screenCurvature, 0, false, z5);
        VrEngineNative.configureWindow(4, this.hudVisible, 0.0f, this.screenPitchDeg - 21.0f, 1.65f, 1.56f, 2.2222223f, 0.16f, 0, false, z5);
    }

    public void startPhoneProjection(int i, Intent intent) {
        startAsForeground(true);
        MediaProjectionManager mediaProjectionManager = (MediaProjectionManager) getSystemService("media_projection");
        if (mediaProjectionManager == null) {
            return;
        }
        stopPhoneProjection();
        this.mediaProjection = mediaProjectionManager.getMediaProjection(i, intent);
        if (this.mediaProjection == null) {
            return;
        }
        this.mediaProjection.registerCallback(new MediaProjection.Callback() { // from class: dev.pulsar.home.VrHostService.4
            @Override // android.media.projection.MediaProjection.Callback
            public void onStop() {
                VrHostService.this.stopPhoneProjection();
            }
        }, this.mainHandler);
        this.phoneWinVisible = true;
        this.cinemaWinVisible = false;
        recreatePhoneVirtualDisplay();
        this.extraInfo = "巨幕投屏已开启（支持把任意手机 App 拉进空间）";
        DebugLogger.logf("PROJ", "startPhoneProjection %dx%d portrait=%s", Integer.valueOf(this.projW), Integer.valueOf(this.projH), Boolean.valueOf(this.forcePortrait));
        notifyStatus();
    }

    private int[] computeTargetPhoneCaptureSpec() {
        int max;
        int max2;
        DisplayMetrics displayMetrics = new DisplayMetrics();
        Display display = this.displayManager != null ? this.displayManager.getDisplay(0) : null;
        int i = 320;
        if (display != null) {
            Point point = new Point();
            display.getRealSize(point);
            display.getRealMetrics(displayMetrics);
            if (point.x > 0 && point.y > 0) {
                max = point.x;
                max2 = point.y;
                if (displayMetrics.densityDpi > 0) {
                    i = displayMetrics.densityDpi;
                }
            } else {
                max = 1920;
                max2 = VrHudOverlay.BUF_H;
            }
        } else {
            DisplayMetrics displayMetrics2 = getResources().getDisplayMetrics();
            max = Math.max(1, displayMetrics2.widthPixels);
            max2 = Math.max(1, displayMetrics2.heightPixels);
            if (displayMetrics2.densityDpi > 0) {
                i = displayMetrics2.densityDpi;
            }
        }
        int max3 = Math.max(max, max2);
        float f = max3 > 2560 ? 2560.0f / max3 : 1.0f;
        return new int[]{Math.max(480, (Math.round(max * f) + 2) & (-4)), Math.max(480, (Math.round(max2 * f) + 2) & (-4)), Math.max(160, Math.round(i * f))};
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recreatePhoneVirtualDisplay() {
        if (this.mediaProjection == null || this.winSurfaces[0] == null) {
            return;
        }
        if (this.phoneVirtualDisplay != null) {
            this.phoneVirtualDisplay.release();
            this.phoneVirtualDisplay = null;
        }
        int[] computeTargetPhoneCaptureSpec = computeTargetPhoneCaptureSpec();
        this.projW = computeTargetPhoneCaptureSpec[0];
        this.projH = computeTargetPhoneCaptureSpec[1];
        int i = computeTargetPhoneCaptureSpec[2];
        if (this.winTextures[0] != null) {
            this.winTextures[0].setDefaultBufferSize(this.projW, this.projH);
        }
        this.phoneVirtualDisplay = this.mediaProjection.createVirtualDisplay("PulsarHomePhoneScreen", this.projW, this.projH, i, 16, this.winSurfaces[0], null, this.mainHandler);
        DebugLogger.logf("PROJ", "createVirtualDisplay %dx%d @%ddpi", Integer.valueOf(this.projW), Integer.valueOf(this.projH), Integer.valueOf(i));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resizePhoneVirtualDisplayIfNeeded() {
        if (this.phoneVirtualDisplay == null || this.mediaProjection == null) {
            return;
        }
        int[] computeTargetPhoneCaptureSpec = computeTargetPhoneCaptureSpec();
        if (computeTargetPhoneCaptureSpec[0] == this.projW && computeTargetPhoneCaptureSpec[1] == this.projH) {
            return;
        }
        this.projW = computeTargetPhoneCaptureSpec[0];
        this.projH = computeTargetPhoneCaptureSpec[1];
        int i = computeTargetPhoneCaptureSpec[2];
        if (this.winTextures[0] != null) {
            this.winTextures[0].setDefaultBufferSize(this.projW, this.projH);
        }
        try {
            this.phoneVirtualDisplay.resize(this.projW, this.projH, i);
            DebugLogger.logf("PROJ", "resizeVirtualDisplay %dx%d @%ddpi (auto-rotation)", Integer.valueOf(this.projW), Integer.valueOf(this.projH), Integer.valueOf(i));
        } catch (Throwable th) {
            recreatePhoneVirtualDisplay();
        }
    }

    public void stopPhoneProjection() {
        if (this.phoneVirtualDisplay != null) {
            this.phoneVirtualDisplay.release();
            this.phoneVirtualDisplay = null;
        }
        if (this.mediaProjection != null) {
            this.mediaProjection.stop();
            this.mediaProjection = null;
        }
        this.winHasFrame[0] = false;
        this.phoneStereoMode = 0;
    }

    public void openCinemaVideo(Uri uri) {
        Surface surface = this.winSurfaces[1];
        if (surface == null) {
            this.extraInfo = "请先开启 VR Home（连接外屏或开启单屏预览）";
            notifyStatus();
            return;
        }
        this.phoneWinVisible = false;
        this.pcWinVisible = false;
        this.cinemaWinVisible = true;
        this.cinemaDim = 0.14f;
        DebugLogger.logf("CINEMA", "openVideo uri=%s stereo=%d", uri, Integer.valueOf(this.cinemaStereoMode));
        this.cinemaPlayer.open(uri, surface, this.cinemaStereoMode, new CinemaPlayer.Callback() { // from class: dev.pulsar.home.VrHostService.5
            @Override // dev.pulsar.home.CinemaPlayer.Callback
            public void onVideoAspect(float f) {
            }

            @Override // dev.pulsar.home.CinemaPlayer.Callback
            public void onState(String str) {
                VrHostService.this.extraInfo = str;
                DebugLogger.log("CINEMA", str);
                VrHostService.this.notifyStatus();
            }
        });
    }

    public void stopCinema() {
        this.cinemaPlayer.stop();
        this.cinemaWinVisible = false;
        this.phoneWinVisible = true;
        this.cinemaDim = 1.0f;
        notifyStatus();
    }

    public CinemaPlayer getCinemaPlayer() {
        return this.cinemaPlayer;
    }

    public void connectPcDesktop(String str, int i) {
        if (str != null && !str.trim().isEmpty()) {
            this.savedPcHost = str.trim();
            this.savedPcPort = i;
            saveSettings();
        }
        Surface surface = this.winSurfaces[2];
        if (surface == null) {
            this.extraInfo = "请先开启 VR Home（连接外屏或开启单屏预览）";
            notifyStatus();
            return;
        }
        this.pcWinVisible = true;
        this.cinemaWinVisible = false;
        this.pcDesktop.connect(str, i, surface, new PcDesktopClient.Listener() { // from class: dev.pulsar.home.VrHostService.6
            @Override // dev.pulsar.home.PcDesktopClient.Listener
            public void onConnected(int i2, int i3) {
                VrHostService.this.pcAspect = i3 > 0 ? i2 / i3 : 1.7777778f;
                DebugLogger.logf("PCDESK", "Connected %s:%d (%dx%d)", VrHostService.this.savedPcHost, Integer.valueOf(VrHostService.this.savedPcPort), Integer.valueOf(i2), Integer.valueOf(i3));
                if (VrHostService.this.winTextures[2] != null) {
                    VrHostService.this.winTextures[2].setDefaultBufferSize(i2, i3);
                }
            }

            @Override // dev.pulsar.home.PcDesktopClient.Listener
            public void onStatus(String str2) {
                VrHostService.this.extraInfo = str2;
                DebugLogger.log("PCDESK", str2);
                VrHostService.this.notifyStatus();
            }
        });
    }

    public void disconnectPcDesktop() {
        this.pcDesktop.disconnect();
        this.pcWinVisible = false;
        this.extraInfo = "已断开电脑桌面";
        notifyStatus();
    }

    public String start6DofMode() {
        if (!Runtime82Importer.isInstalled(this)) {
            return "请先导入原版 3.5.0.82 APK 以提取 ARM64 6DoF 运行时";
        }
        try {
            byte[] loadDeviceConfig = Runtime82Importer.loadDeviceConfig(this);
            VrEngineNative.load6DofRuntime(Runtime82Importer.getRuntimeDir(this).getAbsolutePath());
            if (!VrEngineNative.start6DofSlam(loadDeviceConfig)) {
                return "6DoF SLAM Mode 2 启动失败";
            }
            this.usbDriver.startTracking(true);
            this.extraInfo = "6DoF Mode 2 已启动";
            notifyStatus();
            return this.extraInfo;
        } catch (Exception e) {
            return "6DoF 启动异常: " + e.getMessage();
        }
    }

    public String sendPcMode90Hz() {
        String enableCv10PcMode90Hz = this.usbDriver.enableCv10PcMode90Hz();
        this.extraInfo = enableCv10PcMode90Hz;
        notifyStatus();
        return enableCv10PcMode90Hz;
    }

    public void clickHovered() {
        VrEngineNative.notifyPointerActivity();
        float[] hoveredHit = VrEngineNative.getHoveredHit();
        int i = (int) hoveredHit[0];
        float f = hoveredHit[1];
        float f2 = hoveredHit[2];
        if (i == 4 && this.hudOverlay != null) {
            this.hudOverlay.onClick(f, f2);
        } else if (i == 0) {
            VrAccessibilityService vrAccessibilityService = VrAccessibilityService.getInstance();
            if (vrAccessibilityService != null) {
                vrAccessibilityService.tapNormalized(f, f2);
            }
        } else if (i == 2) {
            this.pcDesktop.sendPointer(2, f, f2, 1);
        } else if (i == 1) {
            this.cinemaPlayer.togglePlayPause();
        }
    }

    public void moveHoveredPcCursor() {
        float[] hoveredHit = VrEngineNative.getHoveredHit();
        if (((int) hoveredHit[0]) == 2) {
            this.pcDesktop.sendPointer(1, hoveredHit[1], hoveredHit[2], 0);
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        if (this.displayManager != null) {
            this.displayManager.unregisterDisplayListener(this.displayListener);
        }
        stopPhoneProjection();
        this.cinemaPlayer.stop();
        this.pcDesktop.disconnect();
        if (this.pulsarClient != null) {
            this.pulsarClient.stop();
        }
        if (this.hudOverlay != null) {
            this.hudOverlay.attachSurface(null);
        }
        this.usbDriver.stopTracking();
        VrEngineNative.stop6Dof();
        detachRenderSurface();
        if (this.presentation != null) {
            this.presentation.dismiss();
            this.presentation = null;
        }
        instance = null;
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public final class VrPresentation extends Presentation implements SurfaceHolder.Callback {
        private final Display.Mode preferredMode;

        VrPresentation(Context context, Display display, Display.Mode mode) {
            super(context, display);
            this.preferredMode = mode;
        }

        @Override // android.app.Dialog
        protected void onCreate(Bundle bundle) {
            super.onCreate(bundle);
            Window window = getWindow();
            if (window != null) {
                window.addFlags(16778368);
                if (this.preferredMode != null) {
                    WindowManager.LayoutParams attributes = window.getAttributes();
                    attributes.preferredDisplayModeId = this.preferredMode.getModeId();
                    window.setAttributes(attributes);
                }
            }
            SurfaceView surfaceView = new SurfaceView(getContext());
            int physicalWidth = this.preferredMode != null ? this.preferredMode.getPhysicalWidth() : 3200;
            int physicalHeight = this.preferredMode != null ? this.preferredMode.getPhysicalHeight() : VrHudOverlay.W;
            if (physicalWidth > 0 && physicalHeight > 0) {
                surfaceView.getHolder().setFixedSize(physicalWidth, physicalHeight);
            }
            surfaceView.getHolder().addCallback(this);
            setContentView(surfaceView);
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceCreated(SurfaceHolder surfaceHolder) {
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
            VrHostService.this.attachRenderSurface(surfaceHolder.getSurface(), i2, i3);
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
            VrHostService.this.detachRenderSurface();
        }
    }
}

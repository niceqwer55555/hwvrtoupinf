package dev.pulsar.home;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Presentation;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.graphics.SurfaceTexture;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.AudioManager;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;
import dev.pulsar.home.CinemaPlayer;
import dev.pulsar.home.PcDesktopClient;
import dev.pulsar.home.PulsarPoseClient;
import dev.pulsar.home.VrAccessibilityService;
import dev.pulsar.home.VrHostService;
import dev.pulsar.home.VrHudOverlay;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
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
    private int renderW = VrHudOverlay.BUF_W;
    private int renderH = VrHudOverlay.W;
    private volatile float targetRefreshHz = 90.0f;
    private volatile float phoneCropOffX = 0.0f;
    private volatile float phoneCropOffY = 0.0f;
    private volatile float phoneCropScaleX = 1.0f;
    private volatile float phoneCropScaleY = 1.0f;
    private int lastCfgHash = 0;
    private boolean cfgSyncedOnce = false;
    private final SurfaceTexture[] winTextures = new SurfaceTexture[5];
    private final Surface[] winSurfaces = new Surface[5];
    private final boolean[] winDirty = new boolean[5];
    private final boolean[] winHasFrame = new boolean[5];
    private int projW = 1920;
    private int projH = 1080;
    public volatile float ipdMm = 64.0f;
    public volatile float manualCenterShift = 0.0f;
    public volatile float sharpness = 0.65f;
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
    public volatile boolean ctrlModelPreview = false;
    public volatile boolean ctrlModelPreviewShowHand = false;
    public volatile String savedPcHost = HomePrefs.DEF_PC_HOST;
    public volatile int savedPcPort = HomePrefs.DEF_PC_PORT;
    public volatile String savedCinemaUrl = HomePrefs.DEF_CINEMA_URL;
    private volatile String cinemaTitle = "未选择本地视频";
    private volatile boolean suspendedForImmersive = false;
    private volatile String immersiveAppLabel = HomePrefs.DEF_CINEMA_URL;
    private volatile boolean phoneWinVisible = true;
    private volatile boolean cinemaWinVisible = false;
    private volatile boolean pcWinVisible = false;
    private volatile float pcAspect = 1.7777778f;
    private volatile int pcW = 1920;
    private volatile int pcH = 1080;
    private volatile String displayInfo = "未连接外屏（可用单屏预览）";
    private volatile String extraInfo = HomePrefs.DEF_CINEMA_URL;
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

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayAdded(int i) {
            if (DebugLogger.isEnabled()) {
                VrHostService.this.logDisplayModeChange("ADDED", i);
            }
            VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.AnonymousClass1.this.m91lambda$onDisplayAdded$0$devpulsarhomeVrHostService$1();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onDisplayAdded$0$dev-pulsar-home-VrHostService$1  reason: not valid java name */
        public /* synthetic */ void m91lambda$onDisplayAdded$0$devpulsarhomeVrHostService$1() {
            VrHostService.this.tryAttachExternalDisplay();
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayRemoved(int i) {
            if (DebugLogger.isEnabled()) {
                DebugLogger.logf("DISPLAY", "REMOVED id=%d", Integer.valueOf(i));
            }
            VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.AnonymousClass1.this.m93lambda$onDisplayRemoved$1$devpulsarhomeVrHostService$1();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onDisplayRemoved$1$dev-pulsar-home-VrHostService$1  reason: not valid java name */
        public /* synthetic */ void m93lambda$onDisplayRemoved$1$devpulsarhomeVrHostService$1() {
            VrHostService.this.tryAttachExternalDisplay();
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayChanged(int i) {
            if (DebugLogger.isEnabled()) {
                VrHostService.this.logDisplayModeChange("CHANGED", i);
            }
            if (i == 0) {
                VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$1$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHostService.AnonymousClass1.this.m92lambda$onDisplayChanged$2$devpulsarhomeVrHostService$1();
                    }
                });
            } else if (VrHostService.this.presentation != null && VrHostService.this.presentation.getDisplay().getDisplayId() == i) {
                Display display = VrHostService.this.displayManager != null ? VrHostService.this.displayManager.getDisplay(i) : null;
                if (display != null) {
                    Display.Mode mode = display.getMode();
                    float refreshRate = mode != null ? mode.getRefreshRate() : display.getRefreshRate();
                    if (refreshRate >= 50.0f && refreshRate <= 180.0f) {
                        VrHostService.this.targetRefreshHz = refreshRate;
                    }
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onDisplayChanged$2$dev-pulsar-home-VrHostService$1  reason: not valid java name */
        public /* synthetic */ void m92lambda$onDisplayChanged$2$devpulsarhomeVrHostService$1() {
            VrHostService.this.resizePhoneVirtualDisplayIfNeeded();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logDisplayModeChange(String str, int i) {
        Display display;
        if (this.displayManager == null || (display = this.displayManager.getDisplay(i)) == null) {
            return;
        }
        Display.Mode mode = display.getMode();
        DebugLogger.logf("DISPLAY", "%s id=%d name=%s mode=%d (%dx%d@%.2fHz)", str, Integer.valueOf(i), display.getName(), Integer.valueOf(mode != null ? mode.getModeId() : -1), Integer.valueOf(mode != null ? mode.getPhysicalWidth() : 0), Integer.valueOf(mode != null ? mode.getPhysicalHeight() : 0), Float.valueOf(mode != null ? mode.getRefreshRate() : display.getRefreshRate()));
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
        loadBundledControllerModelsAsync();
        this.usbDriver.startTracking(false);
        tryAttachExternalDisplay();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: dev.pulsar.home.VrHostService$2  reason: invalid class name */
    /* loaded from: classes.dex */
    public class AnonymousClass2 implements PulsarPoseClient.InputListener {
        private final long[] lastTapClickMonoMs = new long[2];

        AnonymousClass2() {
        }

        @Override // dev.pulsar.home.PulsarPoseClient.InputListener
        public void onControllerClick(int i, int i2) {
        }

        @Override // dev.pulsar.home.PulsarPoseClient.InputListener
        public void onControllerButtonState(final int i, boolean z, final int i2) {
            float f;
            final long nanoTime = System.nanoTime() / 1000000;
            float[] handleControllerButton = VrEngineNative.handleControllerButton(i, z);
            VrHostService.this.flushNativeInteractionTraces();
            int round = (handleControllerButton == null || handleControllerButton.length < 11) ? 2 : Math.round(handleControllerButton[0]);
            int round2 = (handleControllerButton == null || handleControllerButton.length < 11) ? -1 : Math.round(handleControllerButton[1]);
            if (handleControllerButton != null && handleControllerButton.length >= 11) {
                f = handleControllerButton[2];
            } else {
                f = 0.5f;
            }
            float f2 = (handleControllerButton == null || handleControllerButton.length < 11) ? 0.5f : handleControllerButton[3];
            int round3 = (handleControllerButton == null || handleControllerButton.length < 11) ? -1 : Math.round(handleControllerButton[4]);
            float f3 = (handleControllerButton == null || handleControllerButton.length < 11) ? 0.5f : handleControllerButton[5];
            float f4 = (handleControllerButton == null || handleControllerButton.length < 11) ? 0.5f : handleControllerButton[6];
            int round4 = (handleControllerButton == null || handleControllerButton.length < 11) ? -1 : Math.round(handleControllerButton[7]);
            float f5 = (handleControllerButton == null || handleControllerButton.length < 11) ? 0.5f : handleControllerButton[8];
            float f6 = (handleControllerButton == null || handleControllerButton.length < 11) ? 0.5f : handleControllerButton[9];
            long round5 = (handleControllerButton == null || handleControllerButton.length < 11) ? 0L : Math.round(handleControllerButton[10]);
            if (z) {
                DebugLogger.logf("CLICK", "PRESS monoMs=%d hand=%d rawBtn=0x%08x outcome=%s hit=%s(%.4f,%.4f) vis=%s(%.4f,%.4f)", Long.valueOf(nanoTime), Integer.valueOf(i), Integer.valueOf(i2), VrHostService.clickOutcomeName(round), VrHostService.slotName(round2), Float.valueOf(f), Float.valueOf(f2), VrHostService.slotName(round4), Float.valueOf(f5), Float.valueOf(f6));
                return;
            }
            DebugLogger.logf("CLICK", "RELEASE monoMs=%d hand=%d rawBtn=0x%08x outcome=%s holdMs=%d hit=%s(%.4f,%.4f) press=%s(%.4f,%.4f) vis=%s(%.4f,%.4f)", Long.valueOf(nanoTime), Integer.valueOf(i), Integer.valueOf(i2), VrHostService.clickOutcomeName(round), Long.valueOf(round5), VrHostService.slotName(round2), Float.valueOf(f), Float.valueOf(f2), VrHostService.slotName(round3), Float.valueOf(f3), Float.valueOf(f4), VrHostService.slotName(round4), Float.valueOf(f5), Float.valueOf(f6));
            if (round == 0 && round2 >= 0 && i >= 0 && i < 2) {
                if (nanoTime - this.lastTapClickMonoMs[i] <= 180) {
                    DebugLogger.logf("CLICK", "DEBOUNCE monoMs=%d hand=%d slot=%s(%.4f,%.4f)", Long.valueOf(nanoTime), Integer.valueOf(i), VrHostService.slotName(round2), Float.valueOf(f), Float.valueOf(f2));
                    return;
                }
                this.lastTapClickMonoMs[i] = nanoTime;
                final int i3 = round2;
                final float f7 = f;
                final float f8 = f2;
                final int i4 = round4;
                final float f9 = f5;
                final float f10 = f6;
                VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$2$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHostService.AnonymousClass2.this.m94lambda$onControllerButtonState$0$devpulsarhomeVrHostService$2(i, i3, f7, f8, i2, i4, f9, f10, nanoTime);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onControllerButtonState$0$dev-pulsar-home-VrHostService$2  reason: not valid java name */
        public /* synthetic */ void m94lambda$onControllerButtonState$0$devpulsarhomeVrHostService$2(int i, int i2, float f, float f2, int i3, int i4, float f3, float f4, long j) {
            VrHostService.this.dispatchClickAt(i, i2, f, f2, i3, i4, f3, f4, j, "6DOF_BTN");
        }

        @Override // dev.pulsar.home.PulsarPoseClient.InputListener
        public void onControllerSessionReset() {
            DebugLogger.logf("CLICK", "SESSION_RESET monoMs=%d outcome=LOST (6DoF session reset, no click dispatched)", Long.valueOf(System.nanoTime() / 1000000));
            if (!VrHostService.this.requirePulsar && VrHostService.this.usbDriver != null) {
                VrHostService.this.usbDriver.ensureTrackingAlive();
                VrHostService.this.notifyStatus();
            }
        }

        @Override // dev.pulsar.home.PulsarPoseClient.InputListener
        public void onControllerStickAxis(int i, float f, float f2) {
            VrEngineNative.setControllerStick(i, f, f2);
        }

        @Override // dev.pulsar.home.PulsarPoseClient.InputListener
        public void onControllerStickSwipe(boolean z) {
            VrAccessibilityService vrAccessibilityService = VrAccessibilityService.getInstance();
            if (vrAccessibilityService != null) {
                vrAccessibilityService.swipeFeedNext(z);
            }
        }

        @Override // dev.pulsar.home.PulsarPoseClient.InputListener
        public void onControllerStickHorizontal(int i, final boolean z) {
            VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$2$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.AnonymousClass2.this.m95x40b2f36e(z);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onControllerStickHorizontal$1$dev-pulsar-home-VrHostService$2  reason: not valid java name */
        public /* synthetic */ void m95x40b2f36e(boolean z) {
            VrAccessibilityService vrAccessibilityService;
            if (VrHostService.this.cinemaWinVisible) {
                VrHostService.this.cinemaPlayer.seekDeltaMs(z ? 15000 : -15000);
                if (VrHostService.this.hudOverlay != null) {
                    VrHostService.this.hudOverlay.showToast(z ? "快进 15 秒" : "快退 15 秒");
                }
            } else if (!VrHostService.this.phoneWinVisible || z || (vrAccessibilityService = VrAccessibilityService.getInstance()) == null) {
            } else {
                vrAccessibilityService.actionBack();
            }
        }
    }

    private void loadBundledControllerModelsAsync() {
        new Thread(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                VrHostService.this.m85xbbe470ba();
            }
        }, "PulsarModelLoader").start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$loadBundledControllerModelsAsync$0$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m85xbbe470ba() {
        try {
            boolean loadAssetMesh = loadAssetMesh(0, 0, "models/left_handle.pvm");
            boolean loadAssetMesh2 = loadAssetMesh(1, 0, "models/right_handle.pvm");
            boolean loadAssetTexture = loadAssetTexture(0, "models/left_handle.jpg");
            boolean loadAssetTexture2 = loadAssetTexture(1, "models/right_handle.jpg");
            String controllerModelStatus = VrEngineNative.getControllerModelStatus();
            Log.i(TAG, "Controller models loaded: L=" + loadAssetMesh + "/tex=" + loadAssetTexture + " R=" + loadAssetMesh2 + "/tex=" + loadAssetTexture2 + " | " + controllerModelStatus);
            DebugLogger.logf("MODEL", "load L=%s/tex=%s R=%s/tex=%s | %s", Boolean.valueOf(loadAssetMesh), Boolean.valueOf(loadAssetTexture), Boolean.valueOf(loadAssetMesh2), Boolean.valueOf(loadAssetTexture2), controllerModelStatus);
        } catch (Throwable th) {
            Log.w(TAG, "loadBundledControllerModelsAsync failed", th);
            DebugLogger.log("MODEL", "load failed: " + th);
        }
    }

    private boolean loadAssetMesh(int i, int i2, String str) {
        try {
            InputStream open = getAssets().open(str);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(65536);
            byte[] bArr = new byte[16384];
            while (true) {
                int read = open.read(bArr);
                if (read <= 0) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, read);
            }
            boolean loadControllerMesh = VrEngineNative.loadControllerMesh(i, i2, byteArrayOutputStream.toByteArray());
            if (open != null) {
                open.close();
            }
            return loadControllerMesh;
        } catch (Throwable th) {
            Log.w(TAG, "Failed to load mesh asset " + str, th);
            return false;
        }
    }

    private boolean loadAssetTexture(int i, String str) {
        Bitmap bitmap = null;
        try {
            InputStream open = getAssets().open(str);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            options.inPremultiplied = false;
            Bitmap decodeStream = BitmapFactory.decodeStream(open, null, options);
            if (decodeStream == null) {
                if (open != null) {
                    open.close();
                }
                if (decodeStream != null) {
                    decodeStream.recycle();
                }
                return false;
            }
            if (decodeStream.getConfig() != Bitmap.Config.ARGB_8888) {
                Bitmap copy = decodeStream.copy(Bitmap.Config.ARGB_8888, false);
                decodeStream.recycle();
                decodeStream = copy;
            }
            int width = decodeStream.getWidth();
            int height = decodeStream.getHeight();
            ByteBuffer allocate = ByteBuffer.allocate(width * height * 4);
            decodeStream.copyPixelsToBuffer(allocate);
            boolean loadControllerTexture = VrEngineNative.loadControllerTexture(i, width, height, allocate.array());
            if (open != null) {
                open.close();
            }
            if (decodeStream != null) {
                decodeStream.recycle();
            }
            return loadControllerTexture;
        } catch (Throwable th) {
            try {
                Log.w(TAG, "Failed to load texture asset " + str, th);
                return false;
            } finally {
                if (0 != 0) {
                    bitmap.recycle();
                }
            }
        }
    }

    public void setControllerModelPreview(boolean z, boolean z2) {
        this.ctrlModelPreview = z;
        this.ctrlModelPreviewShowHand = z2;
        VrEngineNative.setControllerModelPreview(z, z2);
        DebugLogger.logf("MODEL", "preview enabled=%s showVirtualHand=%s | %s", Boolean.valueOf(z), Boolean.valueOf(z2), VrEngineNative.getControllerModelStatus());
    }

    public String getControllerModelStatus() {
        return VrEngineNative.getControllerModelStatus();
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

    public void ensureUsbTrackingAlive() {
        if (this.usbDriver != null) {
            this.usbDriver.ensureTrackingAlive();
            notifyStatus();
        }
    }

    public boolean setCinemaLockModeUser(int i) {
        boolean z = false;
        int max = Math.max(0, Math.min(2, i));
        this.cinemaLockMode = max;
        if (max != 2) {
            if (!(this.pulsarClient != null && this.pulsarClient.state.head6Dof)) {
                if (this.requirePulsar) {
                    this.requirePulsar = false;
                    DebugLogger.log("TRACK", "Auto-cleared requirePulsar on user switch to mode=" + max + " (PULSAR offline)");
                    z = true;
                }
                if (this.usbDriver != null) {
                    this.usbDriver.ensureTrackingAlive();
                }
            }
        }
        saveSettings();
        notifyStatus();
        return z;
    }

    public void saveSettings() {
        HomePrefs.saveFromService(this, this);
    }

    public HomePrefs resetSpatialAndOptics() {
        HomePrefs resetSpatialAndOptics = HomePrefs.resetSpatialAndOptics(this, this);
        VrEngineNative.resetWindowScales();
        DebugLogger.log("PREFS", "Reset spatial & optical settings to factory defaults");
        notifyStatus();
        return resetSpatialAndOptics;
    }

    public String getStatusSummary() {
        String str;
        String str2;
        PulsarPoseClient.Snapshot snapshot = this.pulsarClient != null ? this.pulsarClient.state : null;
        if (snapshot != null && snapshot.connected) {
            if (snapshot.head6Dof) {
                String str3 = "光学✓";
                StringBuilder append = new StringBuilder().append("PULSAR 6DoF 已定位 (头姿 ").append(snapshot.hz).append("Hz · UDP ").append(snapshot.packetHz).append("包/s · 左手").append(snapshot.hand1Valid ? snapshot.hand1State >= 2 ? "光学✓" : "惯性✓" : "-").append(" 右手");
                if (!snapshot.hand2Valid) {
                    str3 = "-";
                } else if (snapshot.hand2State < 2) {
                    str3 = "惯性✓";
                }
                str = append.append(str3).append(")").toString();
            } else {
                str = "PULSAR UDP 已连 (UDP " + snapshot.packetHz + "包/s · 等待首次 6DoF 头姿定位)";
            }
        } else if (!this.requirePulsar) {
            str = "未联动 PULSAR（当前回落 " + this.usbDriver.getStatus() + "）";
        } else {
            str = "等待 PULSAR 6DoF 推送 (127.0.0.1:28082)";
        }
        float[] imuDebug = VrEngineNative.getImuDebug();
        String str4 = HomePrefs.DEF_CINEMA_URL;
        if (imuDebug != null && imuDebug.length >= 13 && imuDebug[0] > 0.0f) {
            str2 = String.format(Locale.ROOT, "\nCV10 IMU: pkt=%.0f dt=%.1fms A=(%.2f,%.2f,%.2f) G=(%.1f,%.1f,%.1f) bias=(%.2f,%.2f,%.2f)", Float.valueOf(imuDebug[1]), Float.valueOf(imuDebug[3]), Float.valueOf(imuDebug[4]), Float.valueOf(imuDebug[5]), Float.valueOf(imuDebug[6]), Float.valueOf(imuDebug[7]), Float.valueOf(imuDebug[8]), Float.valueOf(imuDebug[9]), Float.valueOf(imuDebug[10]), Float.valueOf(imuDebug[11]), Float.valueOf(imuDebug[12]));
        } else {
            str2 = HomePrefs.DEF_CINEMA_URL;
        }
        StringBuilder append2 = new StringBuilder().append("显示: ").append(this.displayInfo).append("\n追踪: ").append(str).append(str2);
        if (!this.extraInfo.isEmpty()) {
            str4 = "\n状态: " + this.extraInfo;
        }
        return append2.append(str4).append("\n无障碍手势: ").append(VrAccessibilityService.isConnected() ? "已启用" : "未启用（用于射线点按/刷抖音）").toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyStatus() {
        final StatusListener statusListener = this.statusListener;
        if (statusListener != null) {
            this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.this.m86lambda$notifyStatus$1$devpulsarhomeVrHostService(statusListener);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$notifyStatus$1$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m86lambda$notifyStatus$1$devpulsarhomeVrHostService(StatusListener statusListener) {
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

    public boolean isSuspendedForImmersive() {
        return this.suspendedForImmersive;
    }

    public synchronized void suspendForImmersiveApp(String str) {
        if (this.suspendedForImmersive) {
            return;
        }
        this.suspendedForImmersive = true;
        if (str == null || str.isEmpty()) {
            str = "沉浸 VR 应用";
        }
        this.immersiveAppLabel = str;
        DebugLogger.log("HANDOFF", "Suspending VR Home display & USB for immersive app: " + this.immersiveAppLabel);
        detachRenderSurface();
        if (this.presentation != null) {
            try {
                this.presentation.dismiss();
            } catch (Throwable th) {
            }
            this.presentation = null;
        }
        if (this.usbDriver != null) {
            this.usbDriver.setExternalDisplayAttached(false);
            this.usbDriver.stopTracking();
        }
        this.displayInfo = "已将 CV10 外屏交接给沉浸 VR 应用: " + this.immersiveAppLabel;
        this.extraInfo = "退出该应用回到 PULSAR Home 时将自动恢复空间桌面";
        notifyStatus();
    }

    public synchronized void resumeFromImmersiveApp() {
        if (this.suspendedForImmersive) {
            DebugLogger.log("HANDOFF", "Resuming VR Home display & USB after immersive app: " + this.immersiveAppLabel);
            this.suspendedForImmersive = false;
            this.immersiveAppLabel = HomePrefs.DEF_CINEMA_URL;
            this.extraInfo = "已从沉浸 VR 应用恢复空间桌面";
            if (this.usbDriver != null) {
                this.usbDriver.startTracking(false);
            }
            tryAttachExternalDisplay();
            notifyStatus();
        }
    }

    public int getMediaVolumePct() {
        AudioManager audioManager = (AudioManager) getSystemService("audio");
        if (audioManager == null) {
            return 50;
        }
        return Math.round((audioManager.getStreamVolume(3) * 100.0f) / Math.max(1, audioManager.getStreamMaxVolume(3)));
    }

    public int adjustMediaVolume(int i) {
        AudioManager audioManager = (AudioManager) getSystemService("audio");
        if (audioManager == null) {
            return 50;
        }
        audioManager.adjustStreamVolume(3, i > 0 ? 1 : -1, 0);
        return getMediaVolumePct();
    }

    public void tryAttachExternalDisplay() {
        if (this.suspendedForImmersive) {
            return;
        }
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
        this.displayInfo = String.format("%s (%dx%d @ %.1f Hz)", findExternalDisplay.getName(), Integer.valueOf(pickBestMode != null ? pickBestMode.getPhysicalWidth() : VrHudOverlay.BUF_W), Integer.valueOf(pickBestMode != null ? pickBestMode.getPhysicalHeight() : VrHudOverlay.W), Float.valueOf(this.targetRefreshHz));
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
        this.renderThread = new Thread(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                VrHostService.this.m90lambda$startRenderLoop$5$devpulsarhomeVrHostService();
            }
        }, "PulsarRenderThread");
        this.renderThread.start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startRenderLoop$5$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m90lambda$startRenderLoop$5$devpulsarhomeVrHostService() {
        Surface surface;
        int i;
        char c;
        if (!VrEngineNative.initSurface(this.renderSurface, this.renderW, this.renderH)) {
            this.extraInfo = "EGL 初始化失败";
            DebugLogger.logf("EGL", "initSurface FAILED (%dx%d)", Integer.valueOf(this.renderW), Integer.valueOf(this.renderH));
            notifyStatus();
            return;
        }
        DebugLogger.logf("EGL", "initSurface OK (%dx%d target=%.1fHz)", Integer.valueOf(this.renderW), Integer.valueOf(this.renderH), Float.valueOf(this.targetRefreshHz));
        int i2 = 0;
        for (int i3 = 0; i3 < 5; i3++) {
            final int i3F = i3;
            SurfaceTexture surfaceTexture = new SurfaceTexture(VrEngineNative.getWindowTexture(i3));
            if (i3 == 4) {
                surfaceTexture.setDefaultBufferSize(VrHudOverlay.BUF_W, VrHudOverlay.BUF_H);
            } else {
                surfaceTexture.setDefaultBufferSize(2560, VrHudOverlay.BUF_H);
            }
            surfaceTexture.setOnFrameAvailableListener(new SurfaceTexture.OnFrameAvailableListener() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda2
                @Override // android.graphics.SurfaceTexture.OnFrameAvailableListener
                public final void onFrameAvailable(SurfaceTexture surfaceTexture2) {
                    VrHostService.this.m87lambda$startRenderLoop$2$devpulsarhomeVrHostService(i3F, surfaceTexture2);
                }
            });
            this.winTextures[i3] = surfaceTexture;
            this.winSurfaces[i3] = new Surface(surfaceTexture);
            this.winDirty[i3] = false;
            this.winHasFrame[i3] = false;
        }
        if (this.hudOverlay != null) {
            this.hudOverlay.attachSurface(this.winSurfaces[4]);
            this.hudThread = new Thread(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.this.m89lambda$startRenderLoop$4$devpulsarhomeVrHostService();
                }
            }, "PulsarHudThread");
            this.hudThread.start();
        }
        if (Build.VERSION.SDK_INT >= 31 && this.renderSurface != null) {
            try {
                this.renderSurface.setFrameRate(this.targetRefreshHz, 1, 1);
            } catch (Throwable th) {
                DebugLogger.logf("DISPLAY", "setFrameRate(%.1f) failed: %s", Float.valueOf(this.targetRefreshHz), th.toString());
            }
        }
        if (this.mediaProjection != null) {
            this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    VrHostService.this.reattachPhoneVirtualDisplaySurface();
                }
            });
        }
        this.cfgSyncedOnce = false;
        float[] fArr = new float[16];
        long nanoTime = System.nanoTime();
        long currentTimeMillis = System.currentTimeMillis();
        long nanoTime2 = System.nanoTime();
        int i4 = 0;
        while (this.rendering) {
            long round = Math.round(1.0E9d / Math.max(55.0f, this.targetRefreshHz));
            long nanoTime3 = System.nanoTime();
            long j = nanoTime2 - nanoTime3;
            if (j > 300000 && j < 25000000) {
                LockSupport.parkNanos(j - 200000);
                nanoTime3 = System.nanoTime();
            } else if (j < (-round)) {
                nanoTime2 = nanoTime3;
            }
            float max = Math.max(0.001f, Math.min(0.05f, ((float) (nanoTime3 - nanoTime)) * 1.0E-9f));
            for (int i5 = 0; i5 < 5; i5++) {
                if (this.winDirty[i5] && this.winTextures[i5] != null) {
                    this.winDirty[i5] = false;
                    try {
                        this.winTextures[i5].updateTexImage();
                        this.winTextures[i5].getTransformMatrix(fArr);
                        this.winHasFrame[i5] = true;
                        VrEngineNative.setWindowTexMatrix(i5, fArr, true);
                    } catch (Exception e) {
                    }
                }
            }
            applyWindowConfigsIfDirty();
            VrEngineNative.renderFrame(max);
            if (DebugLogger.isEnabled() && (i4 & 7) == 0) {
                flushNativeInteractionTraces();
            }
            long nanoTime4 = System.nanoTime();
            if (nanoTime4 - nanoTime3 >= (85 * round) / 100) {
                nanoTime2 = nanoTime4 + (round / 10);
            } else {
                nanoTime2 += round;
            }
            i4++;
            if (!DebugLogger.isEnabled()) {
                i = 0;
                c = 4;
            } else {
                long currentTimeMillis2 = System.currentTimeMillis();
                long j2 = currentTimeMillis2 - currentTimeMillis;
                if (j2 < 3000) {
                    i = 0;
                    c = 4;
                } else {
                    float max2 = (i4 * 1000.0f) / ((float) Math.max(1L, j2));
                    PulsarPoseClient.Snapshot snapshot = this.pulsarClient != null ? this.pulsarClient.state : null;
                    float[] hoveredHit = VrEngineNative.getHoveredHit();
                    int[] consumeRenderStats = VrEngineNative.consumeRenderStats();
                    int[] consumeRxIntervalStats = this.pulsarClient != null ? this.pulsarClient.consumeRxIntervalStats() : new int[5];
                    Display display = this.displayManager != null ? this.displayManager.getDisplay(0) : null;
                    Display display2 = this.presentation != null ? this.presentation.getDisplay() : null;
                    float refreshRate = display != null ? display.getRefreshRate() : 0.0f;
                    float refreshRate2 = display2 != null ? display2.getRefreshRate() : 0.0f;
                    Float valueOf = Float.valueOf(max2);
                    Integer valueOf2 = Integer.valueOf(this.renderW);
                    Integer valueOf3 = Integer.valueOf(this.renderH);
                    Float valueOf4 = Float.valueOf(refreshRate);
                    Float valueOf5 = Float.valueOf(refreshRate2);
                    Integer valueOf6 = Integer.valueOf(VrEngineNative.getTrackingState());
                    String str = (snapshot == null || !snapshot.connected) ? "OFF" : "ON";
                    Integer valueOf7 = Integer.valueOf((snapshot == null || !snapshot.head6Dof) ? 0 : 1);
                    Integer valueOf8 = Integer.valueOf(snapshot != null ? snapshot.hz : 0);
                    Integer valueOf9 = Integer.valueOf(snapshot != null ? snapshot.packetHz : 0);
                    Integer valueOf10 = Integer.valueOf(snapshot != null ? snapshot.lastSeq : 0);
                    Integer valueOf11 = Integer.valueOf(consumeRxIntervalStats[4]);
                    Integer valueOf12 = Integer.valueOf(consumeRxIntervalStats[1]);
                    Integer valueOf13 = Integer.valueOf(consumeRxIntervalStats[2]);
                    Integer valueOf14 = Integer.valueOf(consumeRxIntervalStats[3]);
                    Float valueOf15 = Float.valueOf(consumeRenderStats[1] / 1000.0f);
                    Float valueOf16 = Float.valueOf(consumeRenderStats[2] / 1000.0f);
                    Float valueOf17 = Float.valueOf(consumeRenderStats[3] / 1000.0f);
                    c = 4;
                    Float valueOf18 = Float.valueOf(consumeRenderStats[4] / 1000.0f);
                    Float valueOf19 = Float.valueOf(consumeRenderStats[5] / 1000.0f);
                    Float valueOf20 = Float.valueOf(consumeRenderStats[6] / 1000.0f);
                    Integer valueOf21 = Integer.valueOf(consumeRenderStats[7]);
                    Integer valueOf22 = Integer.valueOf(consumeRenderStats[8]);
                    Integer valueOf23 = Integer.valueOf(consumeRenderStats[9]);
                    Integer valueOf24 = Integer.valueOf(snapshot != null ? snapshot.hand1State : 0);
                    Integer valueOf25 = Integer.valueOf(snapshot != null ? snapshot.hand2State : 0);
                    i = 0;
                    DebugLogger.logf("HEARTBEAT", "loopFps=%.1f surf=%dx%d d0=%.1fHz dExt=%.1fHz track=%d pulsar=%s(fix=%d head=%dHz udp=%d/s seq=%d gaps=%d headGapMs=%d/%d/%d) frameMs=%.2f/%.2f/%.2f swapMs=%.2f/%.2f/%.2f swapErr=%d reuseMax=%d headUpd=%d h1=%d h2=%d hov=%d(%.2f,%.2f)", valueOf, valueOf2, valueOf3, valueOf4, valueOf5, valueOf6, str, valueOf7, valueOf8, valueOf9, valueOf10, valueOf11, valueOf12, valueOf13, valueOf14, valueOf15, valueOf16, valueOf17, valueOf18, valueOf19, valueOf20, valueOf21, valueOf22, valueOf23, valueOf24, valueOf25, Integer.valueOf((int) hoveredHit[0]), Float.valueOf(hoveredHit[1]), Float.valueOf(hoveredHit[2]));
                    currentTimeMillis = currentTimeMillis2;
                    i4 = 0;
                }
            }
            i2 = i;
            nanoTime = nanoTime3;
        }
        int i6 = i2;
        if (this.hudOverlay != null) {
            surface = null;
            this.hudOverlay.attachSurface(null);
        } else {
            surface = null;
        }
        if (this.phoneVirtualDisplay != null) {
            try {
                this.phoneVirtualDisplay.setSurface(surface);
            } catch (Throwable th2) {
            }
        }
        for (int i7 = i6; i7 < 5; i7++) {
            if (this.winSurfaces[i7] != null) {
                this.winSurfaces[i7].release();
                this.winSurfaces[i7] = null;
            }
            if (this.winTextures[i7] != null) {
                this.winTextures[i7].release();
                this.winTextures[i7] = null;
            }
        }
        VrEngineNative.releaseSurface();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startRenderLoop$2$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m87lambda$startRenderLoop$2$devpulsarhomeVrHostService(int i, SurfaceTexture surfaceTexture) {
        this.winDirty[i] = true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r11v0 */
    /* JADX WARN: Type inference failed for: r11v1 */
    /* JADX WARN: Type inference failed for: r11v2 */
    /* renamed from: lambda$startRenderLoop$4$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m89lambda$startRenderLoop$4$devpulsarhomeVrHostService() {
        boolean z;
        float f = 0.5f;
        int r11 = 0;
        long j = 0;
        float f2 = 0.5f;
        float f3 = 0.5f;
        boolean z2 = false;
        int i = -1;
        while (this.rendering) {
            try {
                try {
                    if (this.hudVisible) {
                        syncHudStatus();
                        float[] windowHoveredHit = VrEngineNative.getWindowHoveredHit(4);
                        this.hudOverlay.updateHoverAndDraw((windowHoveredHit == null || windowHoveredHit.length < 3 || windowHoveredHit[r11] <= f) ? false : true, (windowHoveredHit == null || windowHoveredHit.length < 3) ? f : windowHoveredHit[1], (windowHoveredHit == null || windowHoveredHit.length < 3) ? f : windowHoveredHit[2]);
                    }
                    if (isGazeActive()) {
                        float[] hoveredHit = VrEngineNative.getHoveredHit();
                        int i2 = (hoveredHit == null || hoveredHit.length < 3) ? -1 : (int) hoveredHit[r11];
                        float f4 = (hoveredHit == null || hoveredHit.length < 3) ? f : hoveredHit[1];
                        float f5 = (hoveredHit == null || hoveredHit.length < 3) ? f : hoveredHit[2];
                        if (i2 != 0 && i2 != 2 && i2 != 1) {
                            z2 = false;
                            i = -1;
                        }
                        long currentTimeMillis = System.currentTimeMillis();
                        double hypot = Math.hypot(f4 - f2, f5 - f3);
                        if (i2 != i || hypot > 0.045d) {
                            f3 = f5;
                            j = currentTimeMillis;
                            i = i2;
                            f2 = f4;
                            z2 = false;
                        } else if (!z2 && currentTimeMillis - j >= 1000) {
                            try {
                                final long nanoTime = System.nanoTime() / 1000000;
                                final int i3 = i2;
                                final float f6 = f4;
                                final float f7 = f5;
                                z = true;
                                try {
                                    this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$$ExternalSyntheticLambda6
                                        @Override // java.lang.Runnable
                                        public final void run() {
                                            VrHostService.this.m88lambda$startRenderLoop$3$devpulsarhomeVrHostService(i3, f6, f7, nanoTime);
                                        }
                                    });
                                    z2 = true;
                                } catch (Throwable th) {
                                    z2 = z;
                                    f = 0.5f;
                                    r11 = 0;
                                }
                            } catch (Throwable th2) {
                                z = true;
                            }
                        }
                    } else {
                        z2 = false;
                        i = -1;
                    }
                    Thread.sleep(33L);
                } catch (Throwable th3) {
                }
                f = 0.5f;
                r11 = 0;
            } catch (Throwable e) {
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startRenderLoop$3$dev-pulsar-home-VrHostService  reason: not valid java name */
    public /* synthetic */ void m88lambda$startRenderLoop$3$devpulsarhomeVrHostService(int i, float f, float f2, long j) {
        dispatchClickAt(-1, i, f, f2, 0, i, f, f2, j, "GAZE_DWELL");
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

    private boolean isGazeActive() {
        return this.gazeMode && this.cinemaLockMode == 0 && VrEngineNative.getTrackingState() == 0;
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
        hudStatus.cinemaPosMs = this.cinemaPlayer.getPositionMs();
        hudStatus.cinemaDurMs = this.cinemaPlayer.getDurationMs();
        hudStatus.cinemaAudioTrack = this.cinemaPlayer.getAudioTrackSummary();
        hudStatus.cinemaSubEnabled = this.cinemaPlayer.isSubtitlesEnabled();
        hudStatus.cinemaSubtitleText = this.cinemaWinVisible ? this.cinemaPlayer.getCurrentSubtitleText() : HomePrefs.DEF_CINEMA_URL;
        hudStatus.volumePct = getMediaVolumePct();
        hudStatus.stereoMode = this.cinemaStereoMode;
        hudStatus.swapEyes = this.cinemaSwapEyes;
        hudStatus.cinemaDim = this.cinemaDim < 0.5f;
        hudStatus.pcConnected = this.pcWinVisible;
        hudStatus.pcHost = this.savedPcHost;
        hudStatus.pcPort = this.savedPcPort;
        hudStatus.hz90 = this.hz90Preferred;
        hudStatus.ipdMm = this.ipdMm;
        hudStatus.screenDist = this.screenDistance;
        hudStatus.screenWidth = this.screenWidth;
        hudStatus.screenCurve = this.screenCurvature;
        hudStatus.sharpness = this.sharpness;
        hudStatus.distortion = this.enableDistortion;
        hudStatus.requirePulsar = this.requirePulsar;
        hudStatus.gazeMode = this.gazeMode;
        hudStatus.gazeActive = isGazeActive();
        hudStatus.screenInteract = this.screenInteract;
        hudStatus.debugLogging = DebugLogger.isEnabled();
        hudStatus.trackingState = VrEngineNative.getTrackingState();
        if (this.pulsarClient != null) {
            hudStatus.pulsarConnected = this.pulsarClient.state.connected;
            hudStatus.pulsarHead6Dof = this.pulsarClient.state.head6Dof;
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
                        VrHostService.AnonymousClass3.this.m101lambda$onTogglePhoneScreen$0$devpulsarhomeVrHostService$3();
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
        public /* synthetic */ void m101lambda$onTogglePhoneScreen$0$devpulsarhomeVrHostService$3() {
            VrHostService.this.uiBridge.onRequestPhoneProjection();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onTogglePhoneCapture() {
            if (VrHostService.this.mediaProjection != null) {
                VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$3$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHostService.AnonymousClass3.this.m99lambda$onTogglePhoneCapture$1$devpulsarhomeVrHostService$3();
                    }
                });
                VrHostService.this.hudOverlay.showToast("已停止手机投屏");
            } else if (VrHostService.this.uiBridge != null) {
                VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$3$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHostService.AnonymousClass3.this.m100lambda$onTogglePhoneCapture$2$devpulsarhomeVrHostService$3();
                    }
                });
                VrHostService.this.hudOverlay.showToast("请在手机端确认投屏授权");
            } else {
                VrHostService.this.hudOverlay.showToast("请先打开手机端授权投屏");
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onTogglePhoneCapture$1$dev-pulsar-home-VrHostService$3  reason: not valid java name */
        public /* synthetic */ void m99lambda$onTogglePhoneCapture$1$devpulsarhomeVrHostService$3() {
            VrHostService.this.stopPhoneProjection();
            VrHostService.this.extraInfo = "已停止手机投屏";
            VrHostService.this.notifyStatus();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onTogglePhoneCapture$2$dev-pulsar-home-VrHostService$3  reason: not valid java name */
        public /* synthetic */ void m100lambda$onTogglePhoneCapture$2$devpulsarhomeVrHostService$3() {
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
            boolean cinemaLockModeUser = VrHostService.this.setCinemaLockModeUser((VrHostService.this.cinemaLockMode + 1) % 3);
            if (VrHostService.this.cinemaLockMode == 2) {
                str = "已切换: 绝对锁屏 0DoF（纹丝不动 · 已保存）";
            } else if (VrHostService.this.cinemaLockMode == 1) {
                str = "已切换: 云台柔跟（保持当前位置 · 已保存）";
            } else {
                str = "已切换: 空间悬停 3DoF（保持当前位置 · 已保存）";
            }
            if (cinemaLockModeUser) {
                str = str + " · 已自动切回 3DoF 追踪";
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
                    VrHostService.AnonymousClass3.this.m98lambda$onPlayVideoUri$3$devpulsarhomeVrHostService$3(uri);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onPlayVideoUri$3$dev-pulsar-home-VrHostService$3  reason: not valid java name */
        public /* synthetic */ void m98lambda$onPlayVideoUri$3$devpulsarhomeVrHostService$3(Uri uri) {
            VrHostService.this.openCinemaVideo(uri);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onOpenSystemVideoPicker$4$dev-pulsar-home-VrHostService$3  reason: not valid java name */
        public /* synthetic */ void m97lambda$onOpenSystemVideoPicker$4$devpulsarhomeVrHostService$3() {
            VrHostService.this.uiBridge.onRequestVideoPicker();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onOpenSystemVideoPicker() {
            if (VrHostService.this.uiBridge != null) {
                VrHostService.this.mainHandler.post(new Runnable() { // from class: dev.pulsar.home.VrHostService$3$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHostService.AnonymousClass3.this.m97lambda$onOpenSystemVideoPicker$4$devpulsarhomeVrHostService$3();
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
        public void onCinemaSeekFraction(float f) {
            VrHostService.this.hudOverlay.showToast("跳转至 " + CinemaPlayer.formatTimeMs(VrHostService.this.cinemaPlayer.seekToFraction(f)));
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onCinemaCycleAudioTrack() {
            String cycleAudioTrack = VrHostService.this.cinemaPlayer.cycleAudioTrack();
            VrHostService.this.hudOverlay.showToast(cycleAudioTrack);
            VrHostService.this.extraInfo = cycleAudioTrack;
            VrHostService.this.notifyStatus();
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onCinemaToggleSubtitles() {
            VrHostService.this.hudOverlay.showToast(VrHostService.this.cinemaPlayer.toggleSubtitles() ? "字幕已开启" : "字幕已关闭");
        }

        @Override // dev.pulsar.home.VrHudOverlay.Actions
        public void onAdjustVolume(int i) {
            VrHostService.this.hudOverlay.showToast("媒体音量: " + VrHostService.this.adjustMediaVolume(i) + "%");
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
            VrHostService.this.hudOverlay.showToast(PulsarPoseClient.launchPulsarBridgeDetailed(VrHostService.this).userMessage);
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
            VrHostService.this.hudOverlay.showToast(VrHostService.this.gazeMode ? "头控凝视点击已开启（盯1秒点击，仅 3DoF 空间悬停模式有效）" : "头控凝视点击已关闭");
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
            VrEngineNative.resetWindowScales();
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
        public void onCycleSharpness() {
            String str;
            if (VrHostService.this.sharpness < 0.05f) {
                VrHostService.this.sharpness = 0.35f;
            } else if (VrHostService.this.sharpness < 0.48f) {
                VrHostService.this.sharpness = 0.65f;
            } else if (VrHostService.this.sharpness < 0.82f) {
                VrHostService.this.sharpness = 1.0f;
            } else {
                VrHostService.this.sharpness = 0.0f;
            }
            VrHostService.this.saveSettings();
            if (VrHostService.this.sharpness < 0.05f) {
                str = "关闭";
            } else {
                str = VrHostService.this.sharpness < 0.48f ? "柔和 (35%)" : VrHostService.this.sharpness < 0.82f ? "标准 (65%)" : "锐利 (100%)";
            }
            VrHostService.this.hudOverlay.showToast("FSR 画面锐度: " + str + "（已保存）");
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
                    VrHostService.AnonymousClass3.this.m96lambda$onExportDebugSnapshot$5$devpulsarhomeVrHostService$3();
                }
            }, "HudSnapshot").start();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onExportDebugSnapshot$5$dev-pulsar-home-VrHostService$3  reason: not valid java name */
        public /* synthetic */ void m96lambda$onExportDebugSnapshot$5$devpulsarhomeVrHostService$3() {
            String captureFullSnapshot = DebugLogger.captureFullSnapshot(VrHostService.this, VrHostService.this.getStatusSummary());
            VrHostService.this.hudOverlay.showToast("已导出诊断快照");
            VrHostService.this.extraInfo = "快照: " + captureFullSnapshot;
            VrHostService.this.notifyStatus();
        }
    }

    private VrHudOverlay.Actions buildHudActions() {
        return new AnonymousClass3();
    }

    /* JADX WARN: Type inference failed for: r1v1 */
    /* JADX WARN: Type inference failed for: r1v2, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r1v20 */
    /* JADX WARN: Type inference failed for: r4v1 */
    /* JADX WARN: Type inference failed for: r4v2, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r4v28 */
    private void applyWindowConfigsIfDirty() {
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        float f6;
        int r1 = this.presentation != null ? 1 : 0;
        int r4 = (this.hudOverlay == null || !this.hudOverlay.isCollapsed()) ? 0 : 1;
        float activeMinV = this.hudOverlay != null ? this.hudOverlay.getActiveMinV() : 0.7f;
        float currentAspect = this.cinemaPlayer.currentAspect(this.cinemaStereoMode);
        int videoWidth = this.cinemaPlayer.getVideoWidth();
        int videoHeight = this.cinemaPlayer.getVideoHeight();
        int floatToIntBits = ((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((((527 + r1) * 31) + Float.floatToIntBits(this.ipdMm)) * 31) + Float.floatToIntBits(this.sharpness)) * 31) + (this.enableDistortion ? 1 : 0)) * 31) + Float.floatToIntBits(this.cinemaDim)) * 31) + Float.floatToIntBits(this.manualCenterShift)) * 31) + (this.stabilizationEnabled ? 1 : 0)) * 31) + this.cinemaLockMode) * 31) + (this.rollLock ? 1 : 0)) * 31) + Float.floatToIntBits(this.predictLeadMs)) * 31) + (this.requirePulsar ? 1 : 0)) * 31) + (this.gazeMode ? 1 : 0)) * 31) + r4) * 31) + Float.floatToIntBits(activeMinV)) * 31) + (this.screenInteract ? 1 : 0)) * 31) + (this.hudVisible ? 1 : 0)) * 31) + this.projW) * 31) + this.projH) * 31) + this.phoneStereoMode) * 31) + (this.forcePortrait ? 1 : 0)) * 31) + (this.phoneCrop169 ? 1 : 0)) * 31) + (this.phoneSwapEyes ? 1 : 0)) * 31) + (this.phoneWinVisible ? 1 : 0)) * 31) + (this.cinemaWinVisible ? 1 : 0)) * 31) + (this.pcWinVisible ? 1 : 0)) * 31) + Float.floatToIntBits(this.screenDistance)) * 31) + Float.floatToIntBits(this.screenWidth)) * 31) + Float.floatToIntBits(this.screenCurvature)) * 31) + Float.floatToIntBits(this.screenPitchDeg)) * 31) + this.cinemaStereoMode) * 31) + (this.cinemaSwapEyes ? 1 : 0)) * 31) + Float.floatToIntBits(currentAspect)) * 31) + videoWidth) * 31) + videoHeight) * 31) + Float.floatToIntBits(this.pcAspect)) * 31) + this.pcW) * 31) + this.pcH) * 31) + (DebugLogger.isEnabled() ? 1 : 0);
        if (this.cfgSyncedOnce && floatToIntBits == this.lastCfgHash) {
            return;
        }
        this.lastCfgHash = floatToIntBits;
        this.cfgSyncedOnce = true;
        VrEngineNative.setInteractionTraceEnabled(DebugLogger.isEnabled());
        VrEngineNative.setOptics(this.ipdMm, this.enableDistortion, this.cinemaDim, this.manualCenterShift, r1 != 0);
        VrEngineNative.setSharpness(this.sharpness);
        VrEngineNative.setWindowTexSize(0, this.projW, this.projH);
        VrEngineNative.setWindowTexSize(1, videoWidth, videoHeight);
        VrEngineNative.setWindowTexSize(2, this.pcW, this.pcH);
        VrEngineNative.setWindowTexSize(4, VrHudOverlay.BUF_W, VrHudOverlay.BUF_H);
        VrEngineNative.setStabilization(this.stabilizationEnabled);
        VrEngineNative.setCinemaLockConfig(this.cinemaLockMode, this.rollLock, this.predictLeadMs);
        VrEngineNative.setTrackingOptions(this.requirePulsar, this.gazeMode);
        VrEngineNative.setPointerOptions((this.gazeMode || this.screenInteract || (r4 == 0 && !this.cinemaWinVisible)) ? false : true, this.screenInteract, r4 != 0, activeMinV);
        boolean z = this.cinemaLockMode == 1;
        float max = this.projW / Math.max(1, this.projH);
        if (this.phoneStereoMode == 0) {
            if (this.forcePortrait) {
                max = 0.5625f;
            }
            f = max;
            f2 = 0.0f;
            f3 = 0.0f;
            f4 = 1.0f;
            f5 = 1.0f;
        } else if (this.phoneCrop169) {
            if (this.phoneStereoMode == 2) {
                f6 = 3.5555556f;
            } else {
                f6 = this.phoneStereoMode == 4 ? 0.8888889f : 1.7777778f;
            }
            if (max > f6 + 0.01f) {
                float f7 = f6 / max;
                f2 = (1.0f - f7) * 0.5f;
                f5 = f7;
                f3 = 0.0f;
                f4 = 1.0f;
            } else if (max >= f6 - 0.01f) {
                f2 = 0.0f;
                f3 = 0.0f;
                f4 = 1.0f;
                f5 = 1.0f;
            } else {
                float f8 = max / f6;
                f3 = (1.0f - f8) * 0.5f;
                f5 = 1.0f;
                f4 = f8;
                f2 = 0.0f;
            }
            f = 1.7777778f;
        } else if (this.phoneStereoMode == 2) {
            f = Math.max(1.2f, max * 0.5f);
            f2 = 0.0f;
            f3 = 0.0f;
            f4 = 1.0f;
            f5 = 1.0f;
        } else if (this.phoneStereoMode == 4) {
            f = Math.min(2.4f, max * 2.0f);
            f2 = 0.0f;
            f3 = 0.0f;
            f4 = 1.0f;
            f5 = 1.0f;
        } else {
            f = max;
            f2 = 0.0f;
            f3 = 0.0f;
            f4 = 1.0f;
            f5 = 1.0f;
        }
        this.phoneCropOffX = f2;
        this.phoneCropOffY = f3;
        this.phoneCropScaleX = f5;
        this.phoneCropScaleY = f4;
        int i = (f > 1.0f ? 1 : (f == 1.0f ? 0 : -1));
        float f9 = this.screenWidth;
        if (i < 0) {
            f9 *= 0.56f;
        }
        float f10 = f9;
        float f11 = (this.pcWinVisible && this.phoneWinVisible) ? 26.0f : 0.0f;
        VrEngineNative.setWindowUvCrop(0, f2, f3, f5, f4);
        boolean z2 = this.phoneWinVisible;
        float f12 = this.screenPitchDeg;
        float f13 = this.screenDistance;
        float f14 = this.screenCurvature;
        if (i < 0) {
            f14 *= 0.45f;
        }
        VrEngineNative.configureWindow(0, z2, f11, f12, f13, f10, f, f14, this.phoneStereoMode, this.phoneSwapEyes, z);
        VrEngineNative.setWindowUvCrop(1, 0.0f, 0.0f, 1.0f, 1.0f);
        VrEngineNative.configureWindow(1, this.cinemaWinVisible, 0.0f, this.screenPitchDeg, this.screenDistance + 0.6f, this.screenWidth * 1.45f, currentAspect, this.screenCurvature, this.cinemaStereoMode, this.cinemaSwapEyes, z);
        boolean z3 = z;
        VrEngineNative.configureWindow(2, this.pcWinVisible, (this.pcWinVisible && this.phoneWinVisible) ? -26.0f : 0.0f, this.screenPitchDeg, this.screenDistance, this.screenWidth * 1.05f, this.pcAspect, this.screenCurvature, 0, false, z3);
        VrEngineNative.configureWindow(4, this.hudVisible, 0.0f, this.screenPitchDeg - 21.0f, 1.65f, 1.56f, 2.2222223f, 0.16f, 0, false, z3);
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
                max2 = 1080;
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
        float f = max3 > 3200 ? 3200.0f / max3 : 1.0f;
        return new int[]{Math.max(480, (Math.round(max * f) + 2) & (-4)), Math.max(480, (Math.round(max2 * f) + 2) & (-4)), Math.max(160, Math.round(i * f))};
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reattachPhoneVirtualDisplaySurface() {
        if (this.mediaProjection == null || this.winSurfaces[0] == null) {
            return;
        }
        if (this.phoneVirtualDisplay != null) {
            try {
                if (this.winTextures[0] != null) {
                    this.winTextures[0].setDefaultBufferSize(this.projW, this.projH);
                }
                this.phoneVirtualDisplay.setSurface(this.winSurfaces[0]);
                DebugLogger.logf("PROJ", "reattached VirtualDisplay surface (%dx%d)", Integer.valueOf(this.projW), Integer.valueOf(this.projH));
                return;
            } catch (Throwable th) {
                DebugLogger.log("PROJ", "setSurface failed, recreating VirtualDisplay: " + th);
            }
        }
        recreatePhoneVirtualDisplay();
    }

    private void recreatePhoneVirtualDisplay() {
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
        VrEngineNative.setWindowTexMatrix(0, null, false);
        this.phoneStereoMode = 0;
    }

    private String queryDisplayName(Uri uri) {
        Cursor query = null;
        String string;
        if (uri == null) {
            return "本地 3D 视频";
        }
        try {
            query = getContentResolver().query(uri, new String[]{"_display_name"}, null, null, null);
        } catch (Throwable th) {
        }
        if (query == null || !query.moveToFirst() || (string = query.getString(0)) == null || string.trim().isEmpty()) {
            if (query != null) {
                query.close();
            }
            String lastPathSegment = uri.getLastPathSegment();
            return (lastPathSegment == null || lastPathSegment.isEmpty()) ? "本地 3D 视频" : lastPathSegment;
        }
        String trim = string.trim();
        if (query != null) {
            query.close();
        }
        return trim;
    }

    private void applyAutoDetectedStereo(String str) {
        int detectStereoModeFromName = CinemaPlayer.detectStereoModeFromName(str);
        if (detectStereoModeFromName >= 0) {
            this.cinemaStereoMode = detectStereoModeFromName;
            saveSettings();
            if (this.hudOverlay != null) {
                this.hudOverlay.showToast("已自动识别 3D 格式 (" + detectStereoModeFromName + ")");
            }
        }
    }

    public void openCinemaVideo(Uri uri) {
        Surface surface = this.winSurfaces[1];
        if (surface == null) {
            this.extraInfo = "请先开启 VR Home（连接外屏或开启单屏预览）";
            notifyStatus();
            return;
        }
        String queryDisplayName = queryDisplayName(uri);
        this.cinemaTitle = queryDisplayName;
        applyAutoDetectedStereo(queryDisplayName);
        this.phoneWinVisible = false;
        this.pcWinVisible = false;
        this.cinemaWinVisible = true;
        this.cinemaDim = 0.14f;
        DebugLogger.logf("CINEMA", "openVideo name=%s uri=%s stereo=%d", queryDisplayName, uri, Integer.valueOf(this.cinemaStereoMode));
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

    public void openCinemaUrl(String str) {
        int i;
        if (str == null || str.trim().isEmpty()) {
            return;
        }
        String trim = str.trim();
        this.savedCinemaUrl = trim;
        saveSettings();
        Surface surface = this.winSurfaces[1];
        if (surface == null) {
            this.extraInfo = "请先开启 VR Home（连接外屏或开启单屏预览）";
            notifyStatus();
            return;
        }
        int lastIndexOf = trim.lastIndexOf(47);
        String substring = (lastIndexOf < 0 || (i = lastIndexOf + 1) >= trim.length()) ? trim : trim.substring(i);
        this.cinemaTitle = substring;
        applyAutoDetectedStereo(substring);
        this.phoneWinVisible = false;
        this.pcWinVisible = false;
        this.cinemaWinVisible = true;
        this.cinemaDim = 0.14f;
        DebugLogger.logf("CINEMA", "openUrl url=%s stereo=%d", trim, Integer.valueOf(this.cinemaStereoMode));
        this.cinemaPlayer.openUrl(trim, surface, this.cinemaStereoMode, new CinemaPlayer.Callback() { // from class: dev.pulsar.home.VrHostService.6
            @Override // dev.pulsar.home.CinemaPlayer.Callback
            public void onVideoAspect(float f) {
            }

            @Override // dev.pulsar.home.CinemaPlayer.Callback
            public void onState(String str2) {
                VrHostService.this.extraInfo = str2;
                DebugLogger.log("CINEMA", str2);
                VrHostService.this.notifyStatus();
            }
        });
    }

    public String loadCinemaSubtitle(Uri uri) {
        try {
            String str = "已加载外挂字幕 (" + this.cinemaPlayer.loadExternalSrt(uri) + " 条)";
            this.extraInfo = str;
            if (this.hudOverlay != null) {
                this.hudOverlay.showToast(str);
            }
            notifyStatus();
            return str;
        } catch (Exception e) {
            return "加载字幕失败: " + e.getMessage();
        }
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
        this.pcDesktop.connect(str, i, surface, new PcDesktopClient.Listener() { // from class: dev.pulsar.home.VrHostService.7
            @Override // dev.pulsar.home.PcDesktopClient.Listener
            public void onConnected(int i2, int i3) {
                VrHostService.this.pcW = i2 > 0 ? i2 : 1920;
                VrHostService.this.pcH = i3 > 0 ? i3 : 1080;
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

    /* JADX INFO: Access modifiers changed from: private */
    public void flushNativeInteractionTraces() {
        String[] drainInteractionTraces;
        if (DebugLogger.isEnabled() && (drainInteractionTraces = VrEngineNative.drainInteractionTraces()) != null) {
            for (String str : drainInteractionTraces) {
                if (str != null && !str.isEmpty()) {
                    DebugLogger.log("INTERACT", str);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String slotName(int i) {
        switch (i) {
            case 0:
                return "PHONE";
            case 1:
                return "CINEMA";
            case 2:
                return "PC";
            case 3:
                return "RES";
            case 4:
                return "HUD";
            default:
                return "NONE";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String clickOutcomeName(int i) {
        switch (i) {
            case VrEngineNative.CLICK_NONE /* -1 */:
                return "PRESS";
            case 0:
                return "CLICK";
            case 1:
                return "DRAG";
            case 2:
                return "EMPTY";
            case 3:
                return "LOST";
            default:
                return "UNK(" + i + ")";
        }
    }

    public void clickHovered() {
        long nanoTime = System.nanoTime() / 1000000;
        VrEngineNative.notifyPointerActivity();
        float[] hoveredHit = VrEngineNative.getHoveredHit();
        int i = (hoveredHit == null || hoveredHit.length < 3) ? -1 : (int) hoveredHit[0];
        float f = (hoveredHit == null || hoveredHit.length < 3) ? 0.5f : hoveredHit[1];
        float f2 = (hoveredHit == null || hoveredHit.length < 3) ? 0.5f : hoveredHit[2];
        if (i < 0) {
            DebugLogger.logf("CLICK", "DISPATCH monoMs=%d hand=-1 src=TOUCHPAD outcome=EMPTY hit=NONE", Long.valueOf(nanoTime));
        } else {
            dispatchClickAt(-1, i, f, f2, 0, i, f, f2, nanoTime, "TOUCHPAD");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dispatchClickAt(int i, int i2, float f, float f2, int i3, int i4, float f3, float f4, long j, String str) {
        float f5;
        float f6;
        long nanoTime = System.nanoTime() / 1000000;
        long max = Math.max(0L, nanoTime - j);
        VrEngineNative.notifyPointerActivity();
        if (i2 == 4 && this.hudOverlay != null) {
            DebugLogger.logf("CLICK", "DISPATCH monoMs=%d lagMs=%d src=%s hand=%d rawBtn=0x%08x win=HUD uv=(%.4f,%.4f) vis=%s(%.4f,%.4f) hudPx=(%.1f,%.1f) bufPx=(%.1f,%.1f) hudHit=%s", Long.valueOf(nanoTime), Long.valueOf(max), str, Integer.valueOf(i), Integer.valueOf(i3), Float.valueOf(f), Float.valueOf(f2), slotName(i4), Float.valueOf(f3), Float.valueOf(f4), Float.valueOf(1600.0f * f), Float.valueOf(720.0f * f2), Float.valueOf(3200.0f * f), Float.valueOf(1440.0f * f2), Boolean.valueOf(this.hudOverlay.onClick(f, f2)));
        } else if (i2 != 0) {
            if (i2 == 2) {
                this.pcDesktop.sendPointer(2, f, f2, 1);
                DebugLogger.logf("CLICK", "DISPATCH monoMs=%d lagMs=%d src=%s hand=%d rawBtn=0x%08x win=PC uv=(%.4f,%.4f) vis=%s(%.4f,%.4f) pcPx=(%.1f,%.1f)", Long.valueOf(nanoTime), Long.valueOf(max), str, Integer.valueOf(i), Integer.valueOf(i3), Float.valueOf(f), Float.valueOf(f2), slotName(i4), Float.valueOf(f3), Float.valueOf(f4), Float.valueOf(this.pcW * f), Float.valueOf(this.pcH * f2));
            } else if (i2 == 1) {
                this.cinemaPlayer.togglePlayPause();
                DebugLogger.logf("CLICK", "DISPATCH monoMs=%d lagMs=%d src=%s hand=%d rawBtn=0x%08x win=CINEMA uv=(%.4f,%.4f) vis=%s(%.4f,%.4f) action=TOGGLE_PLAY", Long.valueOf(nanoTime), Long.valueOf(max), str, Integer.valueOf(i), Integer.valueOf(i3), Float.valueOf(f), Float.valueOf(f2), slotName(i4), Float.valueOf(f3), Float.valueOf(f4));
            }
        } else {
            int i5 = this.phoneStereoMode;
            boolean z = this.phoneSwapEyes;
            if (i5 == 1 || i5 == 2 || i5 == 5) {
                f5 = (f * 0.5f) + (!z ? 0.0f : 0.5f);
                f6 = f2;
            } else if (i5 == 3 || i5 == 4 || i5 == 7) {
                f6 = (f2 * 0.5f) + (!z ? 0.0f : 0.5f);
                f5 = f;
            } else {
                f5 = f;
                f6 = f2;
            }
            float f7 = this.phoneCropOffX;
            float f8 = this.phoneCropOffY;
            float f9 = this.phoneCropScaleX;
            float f10 = this.phoneCropScaleY;
            float max2 = Math.max(0.0f, Math.min(1.0f, (f5 * f9) + f7));
            float max3 = Math.max(0.0f, Math.min(1.0f, (f6 * f10) + f8));
            VrAccessibilityService vrAccessibilityService = VrAccessibilityService.getInstance();
            if (vrAccessibilityService == null) {
                DebugLogger.logf("CLICK", "DISPATCH monoMs=%d lagMs=%d src=%s hand=%d win=PHONE uv=(%.4f,%.4f) mapped=(%.4f,%.4f) acc=UNCONNECTED", Long.valueOf(nanoTime), Long.valueOf(max), str, Integer.valueOf(i), Float.valueOf(f), Float.valueOf(f2), Float.valueOf(max2), Float.valueOf(max3));
                if (this.hudOverlay != null) {
                    this.hudOverlay.showToast("请先开启无障碍手势服务才能点击手机画面");
                    return;
                }
                return;
            }
            VrAccessibilityService.TapResult tapNormalizedDetailed = vrAccessibilityService.tapNormalizedDetailed(max2, max3);
            DebugLogger.logf("CLICK", "DISPATCH monoMs=%d lagMs=%d src=%s hand=%d rawBtn=0x%08x win=PHONE uv=(%.4f,%.4f) vis=%s(%.4f,%.4f) stereo=%d swap=%s portrait=%s proj=%dx%d crop=(%.3f,%.3f,%.3f,%.3f) mapped=(%.4f,%.4f) screen=%dx%d px=(%.1f,%.1f) ok=%s", Long.valueOf(nanoTime), Long.valueOf(max), str, Integer.valueOf(i), Integer.valueOf(i3), Float.valueOf(f), Float.valueOf(f2), slotName(i4), Float.valueOf(f3), Float.valueOf(f4), Integer.valueOf(i5), Boolean.valueOf(z), Boolean.valueOf(this.forcePortrait), Integer.valueOf(this.projW), Integer.valueOf(this.projH), Float.valueOf(f7), Float.valueOf(f8), Float.valueOf(f9), Float.valueOf(f10), Float.valueOf(max2), Float.valueOf(max3), Integer.valueOf(tapNormalizedDetailed.screenW), Integer.valueOf(tapNormalizedDetailed.screenH), Float.valueOf(tapNormalizedDetailed.px), Float.valueOf(tapNormalizedDetailed.py), Boolean.valueOf(tapNormalizedDetailed.dispatched));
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
            int physicalWidth = this.preferredMode != null ? this.preferredMode.getPhysicalWidth() : VrHudOverlay.BUF_W;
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

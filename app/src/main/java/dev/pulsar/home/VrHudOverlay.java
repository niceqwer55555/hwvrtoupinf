package dev.pulsar.home;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.Surface;
import dev.pulsar.home.VrHudOverlay;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
/* loaded from: classes.dex */
public final class VrHudOverlay {
    public static final int BUF_H = 1440;
    public static final int BUF_W = 3200;
    public static final int DRAWER_CINEMA = 2;
    public static final int DRAWER_CONFIG = 5;
    public static final int DRAWER_NONE = 0;
    public static final int DRAWER_PC = 3;
    public static final int DRAWER_PHONE = 1;
    public static final int DRAWER_PULSAR = 4;
    public static final int H = 720;
    public static final float RETINA_SCALE = 2.0f;
    public static final int W = 1600;
    private final Actions actions;
    private final Context ctx;
    private Surface surface;
    private static final String[] STEREO_NAMES = {"2D", "半SBS", "全SBS", "半OU", "全OU", "VR180", "VR360", "360-3D"};
    private static final String[] LOCK_NAMES = {"空间悬停", "云台柔跟", "绝对锁屏"};
    private static final String[] LOCK_SUBS = {"3DoF 钉墙", "慢速平滑防晕", "0DoF 纹丝不动"};
    public final HudStatus status = new HudStatus();
    private int activeDrawer = 0;
    private boolean collapsed = false;
    private String hoveredId = null;
    private String dwellId = null;
    private long dwellStartMs = 0;
    private float dwellProgress = 0.0f;
    private boolean dwellFired = false;
    private String toastText = HomePrefs.DEF_CINEMA_URL;
    private long toastExpireMs = 0;
    private long resetConfirmUntilMs = 0;
    private String lastDrawnSubText = HomePrefs.DEF_CINEMA_URL;
    private final RectF cinemaSeekRect = new RectF(210.0f, 162.0f, 1390.0f, 198.0f);
    private final List<ButtonItem> buttons = new ArrayList();
    private final List<VideoEntry> localVideos = new ArrayList();
    private boolean dirty = true;
    private long lastRedrawMs = 0;
    private int lastSyncedBtnHash = 0;
    private final Paint pFill = new Paint(3);
    private final Paint pStroke = new Paint(1);
    private final Paint pText = new Paint(193);
    private final Paint pSub = new Paint(193);
    private final SimpleDateFormat clockFmt = new SimpleDateFormat("HH:mm", Locale.ROOT);

    /* loaded from: classes.dex */
    public interface Actions {
        void onAdjustCurve(float f);

        void onAdjustDist(float f);

        void onAdjustIpd(float f);

        void onAdjustVolume(int i);

        void onAdjustWidth(float f);

        void onCinemaCycleAudioTrack();

        void onCinemaPlayPause();

        void onCinemaSeekDelta(int i);

        void onCinemaSeekFraction(float f);

        void onCinemaToggleSubtitles();

        void onCycleCinemaLockMode();

        void onCycleSharpness();

        void onExportDebugSnapshot();

        void onLaunchPulsar();

        void onMarkDebugAnomaly();

        void onOpenSystemVideoPicker();

        void onPhoneBack();

        void onPhoneSwipe(boolean z);

        void onPlayVideoUri(Uri uri, String str);

        void onRecenter();

        void onResetDefaults();

        void onSetPhonePreset(boolean z);

        void onSetPhoneStereoMode(int i);

        void onSetRefreshMode(boolean z);

        void onSetStereoMode(int i);

        void onToggleCinemaDim();

        void onToggleDebugLogging();

        void onToggleDistortion();

        void onToggleGazeMode();

        void onTogglePcStream();

        void onTogglePhoneCapture();

        void onTogglePhoneCrop169();

        void onTogglePhoneScreen();

        void onTogglePhoneSwapEyes();

        void onToggleRequirePulsar();

        void onToggleScreenInteract();

        void onToggleSwapEyes();
    }

    /* loaded from: classes.dex */
    public static final class HudStatus {
        public boolean cinemaDim;
        public boolean cinemaPlaying;
        public float headX;
        public float headY;
        public float headZ;
        public boolean pcConnected;
        public boolean phoneCapturing;
        public boolean phonePortrait;
        public boolean swapEyes;
        public int phoneStereoMode = 0;
        public boolean phoneSwapEyes = false;
        public boolean phoneCrop169 = true;
        public int cinemaLockMode = 0;
        public String cinemaTitle = "未选择本地视频";
        public int cinemaPosMs = 0;
        public int cinemaDurMs = 0;
        public String cinemaAudioTrack = "默认音轨";
        public boolean cinemaSubEnabled = true;
        public String cinemaSubtitleText = HomePrefs.DEF_CINEMA_URL;
        public int volumePct = 50;
        public int stereoMode = 0;
        public String pcHost = HomePrefs.DEF_PC_HOST;
        public int pcPort = HomePrefs.DEF_PC_PORT;
        public boolean hz90 = true;
        public float ipdMm = 64.0f;
        public float screenDist = 2.4f;
        public float screenWidth = 2.4f;
        public float screenCurve = 0.35f;
        public float sharpness = 0.65f;
        public boolean distortion = true;
        public boolean requirePulsar = false;
        public boolean gazeMode = false;
        public boolean gazeActive = false;
        public boolean screenInteract = false;
        public boolean debugLogging = false;
        public int trackingState = 0;
        public boolean pulsarConnected = false;
        public boolean pulsarHead6Dof = false;
        public boolean hand1Ok = false;
        public boolean hand2Ok = false;
        public int pulsarHz = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class ButtonItem {
        final boolean accent;
        final boolean active;
        final String id;
        final Runnable onClick;
        final RectF rect;
        final String subtitle;
        final String title;

        ButtonItem(String str, String str2, String str3, RectF rectF, boolean z, boolean z2, Runnable runnable) {
            this.id = str;
            this.title = str2;
            this.subtitle = str3;
            this.rect = rectF;
            this.active = z;
            this.accent = z2;
            this.onClick = runnable;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class VideoEntry {
        final String name;
        final Uri uri;

        VideoEntry(Uri uri, String str) {
            this.uri = uri;
            this.name = str;
        }
    }

    public VrHudOverlay(Context context, Actions actions) {
        this.ctx = context.getApplicationContext();
        this.actions = actions;
        this.pStroke.setStyle(Paint.Style.STROKE);
        this.pText.setTypeface(Typeface.create(Typeface.SANS_SERIF, 1));
        this.pSub.setTypeface(Typeface.create(Typeface.SANS_SERIF, 0));
        refreshLocalVideosAsync();
    }

    public synchronized void attachSurface(Surface surface) {
        this.surface = surface;
        this.dirty = true;
    }

    public synchronized void showToast(String str) {
        if (str == null) {
            str = HomePrefs.DEF_CINEMA_URL;
        }
        this.toastText = str;
        this.toastExpireMs = System.currentTimeMillis() + 2600;
        this.dirty = true;
    }

    public synchronized void markDirty() {
        this.dirty = true;
    }

    public synchronized void setCollapsed(boolean z) {
        if (this.collapsed != z) {
            this.collapsed = z;
            if (z) {
                this.activeDrawer = 0;
            }
            this.dirty = true;
        }
    }

    public synchronized boolean isCollapsed() {
        return this.collapsed;
    }

    public synchronized float getActiveMinV() {
        if (this.collapsed) {
            return 0.84f;
        }
        return this.activeDrawer == 0 ? 0.7f : 0.08f;
    }

    public void refreshLocalVideosAsync() {
        new Thread(new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda54
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m135lambda$refreshLocalVideosAsync$0$devpulsarhomeVrHudOverlay();
            }
        }, "HudVideoScan").start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$refreshLocalVideosAsync$0$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m135lambda$refreshLocalVideosAsync$0$devpulsarhomeVrHudOverlay() {
        ArrayList arrayList = new ArrayList();
        try {
            Cursor query = this.ctx.getContentResolver().query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, new String[]{"_id", "_display_name"}, null, null, "date_modified DESC");
            if (query != null) {
                while (query.moveToNext() && arrayList.size() < 4) {
                    long j = query.getLong(0);
                    String string = query.getString(1);
                    Uri withAppendedPath = Uri.withAppendedPath(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, String.valueOf(j));
                    if (string == null) {
                        string = "视频 #" + j;
                    }
                    arrayList.add(new VideoEntry(withAppendedPath, string));
                }
            }
            if (query != null) {
                query.close();
            }
        } catch (Throwable th) {
        }
        synchronized (this) {
            this.localVideos.clear();
            this.localVideos.addAll(arrayList);
            this.dirty = true;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:83:0x00f6 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public synchronized boolean updateHoverAndDraw(boolean z, float f, float f2) {
        String str;
        boolean z2;
        Canvas lockHardwareCanvas;
        long currentTimeMillis = System.currentTimeMillis();
        if (z) {
            float f3 = f * 1600.0f;
            float f4 = f2 * 720.0f;
            for (ButtonItem buttonItem : this.buttons) {
                if (buttonItem.rect.contains(f3, f4)) {
                    str = buttonItem.id;
                    break;
                }
            }
        }
        str = null;
        if ((str == null && this.hoveredId != null) || (str != null && !str.equals(this.hoveredId))) {
            this.hoveredId = str;
            this.dwellId = str;
            this.dwellStartMs = currentTimeMillis;
            this.dwellProgress = 0.0f;
            this.dwellFired = false;
            this.dirty = true;
        }
        if (this.status.gazeActive && this.hoveredId != null && !this.dwellFired) {
            float min = Math.min(1.0f, ((float) (currentTimeMillis - this.dwellStartMs)) / 1000.0f);
            if (Math.abs(min - this.dwellProgress) > 0.05f) {
                this.dwellProgress = min;
                this.dirty = true;
            }
            if (min >= 1.0f) {
                this.dwellFired = true;
                this.dwellProgress = 0.0f;
                triggerButtonById(this.hoveredId);
                this.dirty = true;
            }
        } else if (this.dwellProgress > 0.0f) {
            this.dwellProgress = 0.0f;
            this.dirty = true;
        }
        String str2 = (!this.status.cinemaSubEnabled || this.status.cinemaSubtitleText == null) ? HomePrefs.DEF_CINEMA_URL : this.status.cinemaSubtitleText;
        if (!str2.equals(this.lastDrawnSubText)) {
            this.lastDrawnSubText = str2;
            this.dirty = true;
        }
        if (!this.dirty && currentTimeMillis - this.lastRedrawMs <= 500) {
            z2 = false;
            if (z2 && this.surface != null && this.surface.isValid()) {
                rebuildLayout();
                {
                    lockHardwareCanvas = this.surface.lockHardwareCanvas();
                    drawCanvas(lockHardwareCanvas, currentTimeMillis);
                    this.dirty = false;
                    this.lastRedrawMs = currentTimeMillis;
                    if (lockHardwareCanvas != null) {
                        try {
                            this.surface.unlockCanvasAndPost(lockHardwareCanvas);
                        } catch (Throwable th) {
                        }
                    }
                    return true;
                }
            }
            return false;
        }
        z2 = true;
        if (z2) {
            rebuildLayout();
            lockHardwareCanvas = this.surface.lockHardwareCanvas();
            drawCanvas(lockHardwareCanvas, currentTimeMillis);
            this.dirty = false;
            this.lastRedrawMs = currentTimeMillis;
            if (lockHardwareCanvas != null) {
            }
            return true;
        }
        return false;
    }

    public synchronized boolean onClick(float f, float f2) {
        float f3 = f * 1600.0f;
        float f4 = f2 * 720.0f;
        if (!this.collapsed && this.activeDrawer == 2 && this.status.cinemaDurMs > 0 && this.cinemaSeekRect.contains(f3, f4)) {
            this.actions.onCinemaSeekFraction(Math.max(0.0f, Math.min(1.0f, (f3 - this.cinemaSeekRect.left) / this.cinemaSeekRect.width())));
            this.dirty = true;
            return true;
        }
        for (ButtonItem buttonItem : this.buttons) {
            if (buttonItem.rect.contains(f3, f4)) {
                if (buttonItem.onClick != null) {
                    buttonItem.onClick.run();
                }
                this.dirty = true;
                return true;
            }
        }
        return false;
    }

    private void triggerButtonById(String str) {
        for (ButtonItem buttonItem : this.buttons) {
            if (buttonItem.id.equals(str) && buttonItem.onClick != null) {
                buttonItem.onClick.run();
                return;
            }
        }
    }

    private void toggleDrawer(int i) {
        if (this.activeDrawer == i) {
            i = 0;
        }
        this.activeDrawer = i;
        if (this.activeDrawer == 2) {
            refreshLocalVideosAsync();
        }
        this.dirty = true;
    }

    private void rebuildLayout() {
        int max;
        String str;
        String str2;
        String str3;
        String str4;
        this.buttons.clear();
        if (this.collapsed) {
            this.buttons.add(new ButtonItem("expand", "▲ 展开菜单", null, new RectF(630.0f, 636.0f, 970.0f, 696.0f), false, false, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m102lambda$rebuildLayout$1$devpulsarhomeVrHudOverlay();
                }
            }));
            syncButtonRectsToNative();
            return;
        }
        int i = 1;
        int maxStereo = Math.max(0, Math.min(STEREO_NAMES.length - 1, this.status.phoneStereoMode));
        if (maxStereo != 0) {
            str = "3D · " + STEREO_NAMES[maxStereo];
        } else {
            str = this.status.phonePortrait ? "9:16 竖屏" : "16:9 横屏";
        }
        String[] strArr = {"dock_home", "主屏", this.status.phoneCapturing ? "投屏中" : "手机巨幕"};
        String[] strArr2 = {"dock_phone", "手机App", str};
        String[] strArr3 = {"dock_cinema", "3D影院", STEREO_NAMES[Math.max(0, Math.min(STEREO_NAMES.length - 1, this.status.stereoMode))]};
        String[] strArr4 = {"dock_pc", "PC桌面", this.status.pcConnected ? "已连接" : "未连接"};
        if (this.status.pulsarConnected) {
            str2 = "PULSAR在线";
        } else {
            str2 = this.status.requirePulsar ? "等待PULSAR" : "CV10 3DoF";
        }
        String[][] strArr5 = {strArr, strArr2, strArr3, strArr4, new String[]{"dock_pulsar", "6DoF联动", str2}, new String[]{"dock_cfg", "设置", (this.status.hz90 ? "90Hz" : "70Hz") + " · " + String.format(Locale.ROOT, "%.0fmm", Float.valueOf(this.status.ipdMm))}};
        final int[] iArr = {0, 1, 2, 3, 4, 5};
        int i2 = 0;
        while (i2 < 6) {
            final int i2F = i2;
            float f = 76.0f + (i2 * 244.0f);
            this.buttons.add(new ButtonItem(strArr5[i2][0], strArr5[i2][1], strArr5[i2][2], new RectF(f, 556.0f, 226.0f + f, 682.0f), (i2 == 0 && this.activeDrawer == 0) || (i2 > 0 && this.activeDrawer == iArr[i2]) || (i2 == 4 && this.status.pulsarConnected), i2 == 4 && this.status.pulsarConnected, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda11
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m113lambda$rebuildLayout$2$devpulsarhomeVrHudOverlay(i2F, iArr);
                }
            }));
            i2++;
        }
        if (this.activeDrawer != 1) {
            if (this.activeDrawer != 2) {
                if (this.activeDrawer == 3) {
                    String[][] strArr6 = {new String[]{"pc_conn", this.status.pcConnected ? "断开 PC 桌面" : "连接 PC 桌面", this.status.pcHost + ":" + this.status.pcPort}, new String[]{"pc_center", "◎ 视角居中", "重置 PC 巨幕位置"}, new String[]{"pc_close", "收起抽屉", null}};
                    boolean[] zArr = {this.status.pcConnected, false, false};
                    final Actions actions = this.actions;
                    Objects.requireNonNull(actions);
                    addRowButtons(252.0f, strArr6, zArr, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda24
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onTogglePcStream();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda25
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m114lambda$rebuildLayout$20$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda26
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m115lambda$rebuildLayout$21$devpulsarhomeVrHudOverlay();
                        }
                    }});
                } else if (this.activeDrawer == 4) {
                    if (this.status.pulsarHead6Dof) {
                        str4 = "已定位 (" + this.status.pulsarHz + "Hz)";
                    } else {
                        str4 = this.status.pulsarConnected ? "已连UDP·待定位" : "打开后在前台启服务";
                    }
                    String[][] strArr7 = {new String[]{"pl_launch", "打开 PULSAR", str4}, new String[]{"pl_req", this.status.requirePulsar ? "仅允许 PULSAR: 开" : "自动兜底 3DoF: 开", this.status.requirePulsar ? "严格依赖 PULSAR" : "无6DoF时用CV10 3DoF"}, new String[]{"pl_gaze", this.status.gazeMode ? "头控凝视点击: 开" : "头控凝视点击: 关", "盯住1秒点击 · 6DoF/云台自动停用"}, new String[]{"pl_rec", "◎ 6DoF 视角居中", "重置空间原点"}};
                    boolean[] zArr2 = {this.status.pulsarHead6Dof, this.status.requirePulsar, this.status.gazeMode, false};
                    final Actions actions2 = this.actions;
                    Objects.requireNonNull(actions2);
                    final Actions actions3 = this.actions;
                    Objects.requireNonNull(actions3);
                    final Actions actions4 = this.actions;
                    Objects.requireNonNull(actions4);
                    addRowButtons(256.0f, strArr7, zArr2, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda27
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onLaunchPulsar();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda28
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onToggleRequirePulsar();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda29
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onToggleGazeMode();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda30
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m116lambda$rebuildLayout$22$devpulsarhomeVrHudOverlay();
                        }
                    }});
                } else if (this.activeDrawer == 5) {
                    if (this.status.sharpness < 0.05f) {
                        str3 = "关闭";
                    } else if (this.status.sharpness < 0.48f) {
                        str3 = "柔和 35%";
                    } else {
                        str3 = this.status.sharpness < 0.82f ? "标准 65%" : "锐利 100%";
                    }
                    String[][] strArr8 = {new String[]{"cfg_90", "90Hz 高刷", "CV10 PC 模式"}, new String[]{"cfg_70", "70Hz 标准", "兼容模式"}, new String[]{"cfg_ipd_m", "瞳距 IPD -", String.format(Locale.ROOT, "%.1f mm", Float.valueOf(this.status.ipdMm))}, new String[]{"cfg_ipd_p", "瞳距 IPD +", "55~80 mm"}, new String[]{"cfg_sharp", "画面锐度", str3}, new String[]{"cfg_dist", this.status.distortion ? "畸变校正: 开" : "畸变校正: 关", "CV10 色散"}};
                    boolean[] zArr3 = {this.status.hz90, !this.status.hz90, false, false, this.status.sharpness >= 0.05f, this.status.distortion};
                    final Actions actions5 = this.actions;
                    Objects.requireNonNull(actions5);
                    final Actions actions6 = this.actions;
                    Objects.requireNonNull(actions6);
                    addRowButtons(168.0f, strArr8, zArr3, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda31
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m117lambda$rebuildLayout$23$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda33
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m118lambda$rebuildLayout$24$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda34
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m119lambda$rebuildLayout$25$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda35
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m120lambda$rebuildLayout$26$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda36
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onCycleSharpness();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda37
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onToggleDistortion();
                        }
                    }});
                    addRowButtons(280.0f, new String[][]{new String[]{"cfg_dm", "屏幕拉近", String.format(Locale.ROOT, "%.1f m", Float.valueOf(this.status.screenDist))}, new String[]{"cfg_dp", "屏幕推远", "1.2~5.0 m"}, new String[]{"cfg_wm", "屏幕缩小", String.format(Locale.ROOT, "宽 %.1f m", Float.valueOf(this.status.screenWidth))}, new String[]{"cfg_wp", "屏幕放大", "1.2~4.5 m"}, new String[]{"cfg_cv", String.format(Locale.ROOT, "弧度 %.0f%%", Float.valueOf(this.status.screenCurve * 100.0f)), "循环切换"}, new String[]{"cfg_hide", "▼ 收起菜单", "纯净观影"}}, new boolean[]{false, false, false, false, false, false}, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda38
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m121lambda$rebuildLayout$27$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda39
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m122lambda$rebuildLayout$28$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda40
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m123lambda$rebuildLayout$29$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda41
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m125lambda$rebuildLayout$30$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda42
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m126lambda$rebuildLayout$31$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda44
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m127lambda$rebuildLayout$32$devpulsarhomeVrHudOverlay();
                        }
                    }});
                    String[] strArr9 = {"cfg_reset", "↺ 恢复默认参数", "双击确认 · 保留视角"};
                    String str5 = this.status.debugLogging ? "● 调试日志: 开" : "调试日志: 关";
                    final Actions actions7 = this.actions;
                    Objects.requireNonNull(actions7);
                    final Actions actions8 = this.actions;
                    Objects.requireNonNull(actions8);
                    final Actions actions9 = this.actions;
                    Objects.requireNonNull(actions9);
                    addRowButtons(392.0f, new String[][]{strArr9, new String[]{"dbg_toggle", str5, "默认关闭 · 写日志"}, new String[]{"dbg_mark", "⚑ 标记异常时刻", "在日志中打点"}, new String[]{"dbg_snap", "📋 导出诊断快照", "含 USB/显示/logcat"}}, new boolean[]{false, this.status.debugLogging, false, false}, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda45
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m128lambda$rebuildLayout$33$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda46
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onToggleDebugLogging();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda47
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onMarkDebugAnomaly();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda48
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onExportDebugSnapshot();
                        }
                    }});
                }
            } else {
                String[] strArr10 = {"cin_pp", this.status.cinemaPlaying ? "⏸ 暂停" : "▶ 播放", "影院控制"};
                String[] strArr11 = {"cin_rw", "⏪ -15秒", "快退"};
                String[] strArr12 = {"cin_ff", "⏩ +15秒", "快进"};
                String[] strArr13 = {"cin_swap", this.status.swapEyes ? "左右眼:互换" : "左右眼:正常", "景深纠偏"};
                String[] strArr14 = {"cin_aud", "切换音轨", this.status.cinemaAudioTrack};
                String[] strArr15 = {"cin_sub", this.status.cinemaSubEnabled ? "字幕:开" : "字幕:关", "内嵌/SRT"};
                String str6 = this.status.cinemaDim ? "暗场:开" : "暗场:关";
                boolean[] zArr4 = {this.status.cinemaPlaying, false, false, this.status.swapEyes, false, this.status.cinemaSubEnabled, this.status.cinemaDim};
                final Actions actions10 = this.actions;
                Objects.requireNonNull(actions10);
                final Actions actions11 = this.actions;
                Objects.requireNonNull(actions11);
                final Actions actions12 = this.actions;
                Objects.requireNonNull(actions12);
                final Actions actions13 = this.actions;
                Objects.requireNonNull(actions13);
                final Actions actions14 = this.actions;
                Objects.requireNonNull(actions14);
                addRowButtons(206.0f, 86.0f, new String[][]{strArr10, strArr11, strArr12, strArr13, strArr14, strArr15, new String[]{"cin_dim", str6, "压暗环境"}}, zArr4, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda10
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.actions.onCinemaPlayPause();
                    }
                }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda12
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.m107lambda$rebuildLayout$14$devpulsarhomeVrHudOverlay();
                    }
                }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda13
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.m108lambda$rebuildLayout$15$devpulsarhomeVrHudOverlay();
                    }
                }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda14
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.actions.onToggleSwapEyes();
                    }
                }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda15
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.actions.onCinemaCycleAudioTrack();
                    }
                }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda16
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.actions.onCinemaToggleSubtitles();
                    }
                }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda17
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.actions.onToggleCinemaDim();
                    }
                }});
                String[][] strArr16 = new String[STEREO_NAMES.length][];
                boolean[] zArr5 = new boolean[STEREO_NAMES.length];
                Runnable[] runnableArr = new Runnable[STEREO_NAMES.length];
                int i3 = 0;
                while (i3 < STEREO_NAMES.length) {
                    final int i3F = i3;
                    strArr16[i3] = new String[]{"st_" + i3, STEREO_NAMES[i3], null};
                    zArr5[i3] = this.status.stereoMode == i3;
                    runnableArr[i3] = new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda18
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m109lambda$rebuildLayout$16$devpulsarhomeVrHudOverlay(i3F);
                        }
                    };
                    i3++;
                }
                addRowButtons(304.0f, 82.0f, strArr16, zArr5, runnableArr);
                int min = Math.min(3, this.localVideos.size());
                int max2 = Math.max(1, min) + 3;
                String[][] strArr17 = new String[max2][];
                boolean[] zArr6 = new boolean[max2];
                Runnable[] runnableArr2 = new Runnable[max2];
                if (min == 0) {
                    strArr17[0] = new String[]{"vid_empty", "暂无相册影片", "点右侧选片"};
                    final Actions actions15 = this.actions;
                    Objects.requireNonNull(actions15);
                    runnableArr2[0] = new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda19
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onOpenSystemVideoPicker();
                        }
                    };
                } else {
                    i = 0;
                    for (int i4 = 0; i4 < min; i4++) {
                        final VideoEntry videoEntry = this.localVideos.get(i4);
                        final String str7 = videoEntry.name.length() > 12 ? videoEntry.name.substring(0, 11) + "…" : videoEntry.name;
                        strArr17[i] = new String[]{"vid_" + i4, str7, "点击播放"};
                        zArr6[i] = videoEntry.name.equals(this.status.cinemaTitle);
                        runnableArr2[i] = new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda20
                            @Override // java.lang.Runnable
                            public final void run() {
                                VrHudOverlay.this.m110lambda$rebuildLayout$17$devpulsarhomeVrHudOverlay(videoEntry, str7);
                            }
                        };
                        i++;
                    }
                }
                strArr17[i] = new String[]{"cin_pick", "📂 系统选片", "本地 3D 文件"};
                int i5 = i + 1;
                final Actions actions16 = this.actions;
                Objects.requireNonNull(actions16);
                runnableArr2[i] = new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda19
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.actions.onOpenSystemVideoPicker();
                    }
                };
                strArr17[i5] = new String[]{"cin_vol_m", "🔉 音量 -", this.status.volumePct + "%"};
                int i6 = i5 + 1;
                runnableArr2[i5] = new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda22
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.m111lambda$rebuildLayout$18$devpulsarhomeVrHudOverlay();
                    }
                };
                strArr17[i6] = new String[]{"cin_vol_p", "🔊 音量 +", "媒体音量"};
                runnableArr2[i6] = new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda23
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.m112lambda$rebuildLayout$19$devpulsarhomeVrHudOverlay();
                    }
                };
                addRowButtons(398.0f, 88.0f, strArr17, zArr6, runnableArr2);
            }
        } else {
            int max3 = Math.max(0, Math.min(2, this.status.cinemaLockMode));
            String[][] strArr18 = {new String[]{"ph_cap", this.status.phoneCapturing ? "停止投屏" : "开启投屏", "捕获当前 App"}, new String[]{"ph_916", "抖音 9:16", "竖屏刷视频"}, new String[]{"ph_169", "B站 16:9", "横屏追剧"}, new String[]{"ph_lock", "稳定: " + LOCK_NAMES[max3], LOCK_SUBS[max3]}, new String[]{"ph_cursor", this.status.screenInteract ? "光标: 自动隐" : "光标: 仅菜单", this.status.screenInteract ? "2.5s淡出" : "纯净观影"}};
            boolean[] zArr7 = {this.status.phoneCapturing, this.status.phonePortrait, !this.status.phonePortrait, max3 != 0, this.status.screenInteract};
            final Actions actions17 = this.actions;
            Objects.requireNonNull(actions17);
            final Actions actions18 = this.actions;
            Objects.requireNonNull(actions18);
            final Actions actions19 = this.actions;
            Objects.requireNonNull(actions19);
            addRowButtons(168.0f, strArr18, zArr7, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda21
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onTogglePhoneCapture();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda32
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m124lambda$rebuildLayout$3$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda43
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m129lambda$rebuildLayout$4$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda49
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onCycleCinemaLockMode();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda50
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onToggleScreenInteract();
                }
            }});
            addRowButtons(280.0f, new String[][]{new String[]{"p3d_0", "2D 原画", "退出 3D"}, new String[]{"p3d_1", "左右半宽", "Half-SBS"}, new String[]{"p3d_2", "左右全宽", "Full-SBS"}, new String[]{"p3d_3", "上下半高", "Half-OU"}, new String[]{"p3d_4", "上下全高", "Full-OU"}, new String[]{"p3d_5", "VR180", "180° 左右3D"}}, new boolean[]{this.status.phoneStereoMode == 0, this.status.phoneStereoMode == 1, this.status.phoneStereoMode == 2, this.status.phoneStereoMode == 3, this.status.phoneStereoMode == 4, this.status.phoneStereoMode == 5}, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda51
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m130lambda$rebuildLayout$5$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda52
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m131lambda$rebuildLayout$6$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda53
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m132lambda$rebuildLayout$7$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m133lambda$rebuildLayout$8$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m134lambda$rebuildLayout$9$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m103lambda$rebuildLayout$10$devpulsarhomeVrHudOverlay();
                }
            }});
            String[][] strArr19 = {new String[]{"p3d_6", "VR360 全景", "2D 球面"}, new String[]{"p3d_7", "VR360 3D", "上下 3D 球面"}, new String[]{"p3d_swap", this.status.phoneSwapEyes ? "左右眼: 互换" : "左右眼: 正常", "纠正景深反了"}, new String[]{"p3d_crop", this.status.phoneCrop169 ? "16:9去黑边:开" : "全屏铺满:开", "对齐 16:10/长屏"}, new String[]{"ph_back", "◀ 返回", "系统 Back"}, new String[]{"ph_center", "◎ 视角居中", "重置正前方"}};
            boolean[] zArr8 = {this.status.phoneStereoMode == 6, this.status.phoneStereoMode == 7, this.status.phoneSwapEyes, this.status.phoneCrop169, false, false};
            final Actions actions20 = this.actions;
            Objects.requireNonNull(actions20);
            final Actions actions21 = this.actions;
            Objects.requireNonNull(actions21);
            final Actions actions22 = this.actions;
            Objects.requireNonNull(actions22);
            addRowButtons(392.0f, strArr19, zArr8, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m104lambda$rebuildLayout$11$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m105lambda$rebuildLayout$12$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onTogglePhoneSwapEyes();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onTogglePhoneCrop169();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onPhoneBack();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m106lambda$rebuildLayout$13$devpulsarhomeVrHudOverlay();
                }
            }});
        }
        syncButtonRectsToNative();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$1$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m102lambda$rebuildLayout$1$devpulsarhomeVrHudOverlay() {
        setCollapsed(false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$2$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m113lambda$rebuildLayout$2$devpulsarhomeVrHudOverlay(int i, int[] iArr) {
        if (i == 0) {
            this.activeDrawer = 0;
            this.actions.onTogglePhoneScreen();
            return;
        }
        toggleDrawer(iArr[i]);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$3$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m124lambda$rebuildLayout$3$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhonePreset(true);
        showToast("已切换 9:16 竖屏巨幕");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$4$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m129lambda$rebuildLayout$4$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhonePreset(false);
        showToast("已切换 16:9 横屏巨幕");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$5$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m130lambda$rebuildLayout$5$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(0);
        showToast("投屏已切回 2D 原画");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$6$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m131lambda$rebuildLayout$6$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(1);
        showToast("投屏 3D: 左右半宽 (Half-SBS)");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$7$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m132lambda$rebuildLayout$7$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(2);
        showToast("投屏 3D: 左右全宽 (Full-SBS)");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$8$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m133lambda$rebuildLayout$8$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(3);
        showToast("投屏 3D: 上下半高 (Half-OU)");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$9$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m134lambda$rebuildLayout$9$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(4);
        showToast("投屏 3D: 上下全高 (Full-OU)");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$10$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m103lambda$rebuildLayout$10$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(5);
        showToast("投屏 3D: VR180 立体半球");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$11$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m104lambda$rebuildLayout$11$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(6);
        showToast("投屏 3D: VR360 全景");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$12$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m105lambda$rebuildLayout$12$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(7);
        showToast("投屏 3D: VR360 上下立体全景");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$13$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m106lambda$rebuildLayout$13$devpulsarhomeVrHudOverlay() {
        this.actions.onRecenter();
        showToast("视角已居中");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$14$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m107lambda$rebuildLayout$14$devpulsarhomeVrHudOverlay() {
        this.actions.onCinemaSeekDelta(-15000);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$15$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m108lambda$rebuildLayout$15$devpulsarhomeVrHudOverlay() {
        this.actions.onCinemaSeekDelta(15000);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$16$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m109lambda$rebuildLayout$16$devpulsarhomeVrHudOverlay(int i) {
        this.actions.onSetStereoMode(i);
        showToast("投影模式: " + STEREO_NAMES[i]);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$17$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m110lambda$rebuildLayout$17$devpulsarhomeVrHudOverlay(VideoEntry videoEntry, String str) {
        this.actions.onPlayVideoUri(videoEntry.uri, videoEntry.name);
        showToast("正在播放: " + str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$18$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m111lambda$rebuildLayout$18$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustVolume(-1);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$19$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m112lambda$rebuildLayout$19$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustVolume(1);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$20$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m114lambda$rebuildLayout$20$devpulsarhomeVrHudOverlay() {
        this.actions.onRecenter();
        showToast("视角已居中");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$21$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m115lambda$rebuildLayout$21$devpulsarhomeVrHudOverlay() {
        this.activeDrawer = 0;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$22$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m116lambda$rebuildLayout$22$devpulsarhomeVrHudOverlay() {
        this.actions.onRecenter();
        showToast("6DoF 原点已重置");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$23$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m117lambda$rebuildLayout$23$devpulsarhomeVrHudOverlay() {
        this.actions.onSetRefreshMode(true);
        showToast("已发送 CV10 90Hz 指令");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$24$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m118lambda$rebuildLayout$24$devpulsarhomeVrHudOverlay() {
        this.actions.onSetRefreshMode(false);
        showToast("已切换 70Hz 指令");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$25$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m119lambda$rebuildLayout$25$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustIpd(-1.0f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$26$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m120lambda$rebuildLayout$26$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustIpd(1.0f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$27$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m121lambda$rebuildLayout$27$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustDist(-0.25f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$28$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m122lambda$rebuildLayout$28$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustDist(0.25f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$29$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m123lambda$rebuildLayout$29$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustWidth(-0.25f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$30$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m125lambda$rebuildLayout$30$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustWidth(0.25f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$31$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m126lambda$rebuildLayout$31$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustCurve(0.2f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$32$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m127lambda$rebuildLayout$32$devpulsarhomeVrHudOverlay() {
        setCollapsed(true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$33$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m128lambda$rebuildLayout$33$devpulsarhomeVrHudOverlay() {
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis < this.resetConfirmUntilMs) {
            this.resetConfirmUntilMs = 0L;
            this.actions.onResetDefaults();
            return;
        }
        this.resetConfirmUntilMs = currentTimeMillis + 4000;
        showToast("4 秒内再点一次确认恢复默认空间与光学参数");
    }

    private void syncButtonRectsToNative() {
        int i = 0;
        int i2 = (this.collapsed || this.activeDrawer != 2 || this.status.cinemaDurMs <= 0) ? 0 : 1;
        float[] fArr = new float[(this.buttons.size() + i2) * 4];
        int i3 = 17;
        for (ButtonItem buttonItem : this.buttons) {
            float f = buttonItem.rect.left / 1600.0f;
            float f2 = buttonItem.rect.top / 720.0f;
            float f3 = buttonItem.rect.right / 1600.0f;
            float f4 = buttonItem.rect.bottom / 720.0f;
            int i4 = i + 1;
            fArr[i] = f;
            int i5 = i4 + 1;
            fArr[i4] = f2;
            int i6 = i5 + 1;
            fArr[i5] = f3;
            i = i6 + 1;
            fArr[i6] = f4;
            i3 = (((((((i3 * 31) + Float.floatToIntBits(f)) * 31) + Float.floatToIntBits(f2)) * 31) + Float.floatToIntBits(f3)) * 31) + Float.floatToIntBits(f4);
        }
        if (i2 != 0) {
            float f5 = this.cinemaSeekRect.left / 1600.0f;
            float f6 = this.cinemaSeekRect.top / 720.0f;
            float f7 = this.cinemaSeekRect.right / 1600.0f;
            float f8 = this.cinemaSeekRect.bottom / 720.0f;
            int i7 = i + 1;
            fArr[i] = f5;
            int i8 = i7 + 1;
            fArr[i7] = f6;
            fArr[i8] = f7;
            fArr[i8 + 1] = f8;
            i3 = (((((((i3 * 31) + Float.floatToIntBits(f5)) * 31) + Float.floatToIntBits(f6)) * 31) + Float.floatToIntBits(f7)) * 31) + Float.floatToIntBits(f8);
        }
        if (i3 != this.lastSyncedBtnHash) {
            this.lastSyncedBtnHash = i3;
            try {
                VrEngineNative.setHudButtonRects(fArr);
            } catch (Throwable th) {
            }
        }
    }

    private void addRowButtons(float f, String[][] strArr, boolean[] zArr, Runnable[] runnableArr) {
        addRowButtons(f, 96.0f, strArr, zArr, runnableArr);
    }

    private void addRowButtons(float f, float f2, String[][] strArr, boolean[] zArr, Runnable[] runnableArr) {
        int length = strArr.length;
        float f3 = 14.0f;
        float f4 = (1408.0f - ((length - 1) * 14.0f)) / length;
        char c = 0;
        int i = 0;
        while (i < length) {
            float f5 = 96.0f + (i * (f4 + f3));
            this.buttons.add(new ButtonItem(strArr[i][c], strArr[i][1], strArr[i].length > 2 ? strArr[i][2] : null, new RectF(f5, f, f5 + f4, f + f2), zArr != null && i < zArr.length && zArr[i], false, (runnableArr == null || i >= runnableArr.length) ? null : runnableArr[i]));
            i++;
            c = 0;
            f3 = 14.0f;
        }
    }

    private void drawCanvas(Canvas canvas, long j) {
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        canvas.save();
        float width = canvas.getWidth() / 1600.0f;
        float height = canvas.getHeight() / 720.0f;
        if (width <= 0.0f) {
            width = 2.0f;
        }
        if (height <= 0.0f) {
            height = 2.0f;
        }
        canvas.scale(width, height);
        try {
            drawCanvasLogical(canvas, j);
        } finally {
            canvas.restore();
        }
    }

    private void drawCanvasLogical(Canvas canvas, long j) {
        String str;
        String str2;
        String str3;
        String str4;
        if (this.collapsed) {
            drawSubtitleOverlay(canvas, 540.0f);
            for (ButtonItem buttonItem : this.buttons) {
                drawCollapsedPill(canvas, buttonItem);
            }
            return;
        }
        if (this.activeDrawer != 0) {
            RectF rectF = new RectF(60.0f, 74.0f, 1540.0f, 520.0f);
            this.pFill.setColor(-670362844);
            canvas.drawRoundRect(rectF, 30.0f, 30.0f, this.pFill);
            this.pStroke.setColor(-2008884792);
            this.pStroke.setStrokeWidth(2.5f);
            canvas.drawRoundRect(rectF, 30.0f, 30.0f, this.pStroke);
            this.pFill.setColor(1435810008);
            canvas.drawRoundRect(new RectF(730.0f, 82.0f, 870.0f, 89.0f), 4.0f, 4.0f, this.pFill);
            int i = this.activeDrawer;
            String str5 = HomePrefs.DEF_CINEMA_URL;
            switch (i) {
                case 1:
                    if (this.status.phoneCapturing) {
                        StringBuilder append = new StringBuilder().append("投屏运行中 · 当前格式: ").append(STEREO_NAMES[Math.max(0, Math.min(STEREO_NAMES.length - 1, this.status.phoneStereoMode))]);
                        if (this.status.phoneStereoMode != 0 && this.status.phoneCrop169) {
                            str5 = " · 16:9去黑边对位";
                        }
                        str2 = append.append(str5).toString();
                    } else {
                        str2 = "点击「开启投屏」拉入 YouTube/B站，全屏分屏片源可直接在此切 3D";
                    }
                    String str6 = str2;
                    str5 = "手机投屏与实时 3D 切换（YouTube / B站）";
                    str3 = str6;
                    break;
                case 2:
                    str5 = "3D 巨幕影院 · " + this.status.cinemaTitle;
                    str3 = "支持 2D / 左右 3D (SBS) / 上下 3D (OU) / VR180 / VR360";
                    break;
                case 3:
                    str5 = "局域网 PC 桌面串流";
                    str3 = "目标主机 " + this.status.pcHost + ":" + this.status.pcPort + " · 射线可直接操作电脑鼠标";
                    break;
                case 4:
                    if (this.status.pulsarHead6Dof) {
                        str4 = String.format(Locale.ROOT, "6DoF 已定位 %dHz · 头显(%.2f, %.2f, %.2f)m · 左手:%s 右手:%s", Integer.valueOf(this.status.pulsarHz), Float.valueOf(this.status.headX), Float.valueOf(this.status.headY), Float.valueOf(this.status.headZ), this.status.hand1Ok ? "追踪中" : "待机", this.status.hand2Ok ? "追踪中" : "待机");
                    } else if (this.status.pulsarConnected) {
                        str4 = "已收到 PULSAR UDP（仅心跳/IMU）· 等待首次 6DoF 头姿定位";
                    } else {
                        str4 = "本机回环 127.0.0.1:28082 等待 PULSAR 推送 6DoF 位姿（需在 PULSAR 前台启动）";
                    }
                    String str7 = str4;
                    str5 = "PULSAR 6DoF 追踪联动中心";
                    str3 = str7;
                    break;
                case 5:
                    str5 = "空间显示与光学设置";
                    str3 = "眼镜内实时生效 · 支持 90Hz 切屏、瞳距与曲面巨幕尺寸微调";
                    break;
                default:
                    str3 = HomePrefs.DEF_CINEMA_URL;
                    break;
            }
            this.pText.setColor(-1248001);
            this.pText.setTextSize(30.0f);
            this.pText.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(str5, 98.0f, 122.0f, this.pText);
            this.pSub.setColor(-7362360);
            this.pSub.setTextSize(21.0f);
            this.pSub.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(str3, 98.0f, 152.0f, this.pSub);
            if (this.activeDrawer == 2) {
                drawCinemaSeekBar(canvas);
            }
        }
        RectF rectF2 = new RectF(52.0f, 534.0f, 1548.0f, 704.0f);
        this.pFill.setColor(-435481820);
        canvas.drawRoundRect(rectF2, 34.0f, 34.0f, this.pFill);
        this.pStroke.setColor(-1724557702);
        this.pStroke.setStrokeWidth(2.5f);
        canvas.drawRoundRect(rectF2, 34.0f, 34.0f, this.pStroke);
        float f = this.activeDrawer == 0 ? 516.0f : 122.0f;
        int i2 = -12388904;
        if (this.status.trackingState == 2) {
            str = "● PULSAR 6DoF 头+手柄";
        } else if (this.status.trackingState == 1) {
            str = "● PULSAR 6DoF 头显";
        } else if (this.status.trackingState == 3) {
            str = "● 等待 PULSAR 6DoF";
            i2 = -673726;
        } else {
            str = "● CV10 3DoF 模式";
            i2 = -10439169;
        }
        this.pSub.setColor(i2);
        this.pSub.setTextSize(22.0f);
        this.pSub.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(str + "   |   " + LOCK_NAMES[Math.max(0, Math.min(2, this.status.cinemaLockMode))] + "   |   " + (this.status.hz90 ? "90Hz" : "70Hz") + "   |   " + (this.status.gazeMode ? "凝视点选" : "射线点选") + "   |   " + this.clockFmt.format(new Date(j)), 1504.0f, f, this.pSub);
        if (this.activeDrawer == 0) {
            this.pText.setColor(-9966894);
            this.pText.setTextSize(23.0f);
            this.pText.setTextAlign(Paint.Align.LEFT);
            canvas.drawText("PULSAR-HOME  VR 原生控制台", 96.0f, f, this.pText);
        }
        for (ButtonItem buttonItem2 : this.buttons) {
            drawButton(canvas, buttonItem2);
        }
        if (this.activeDrawer == 0) {
            drawSubtitleOverlay(canvas, 420.0f);
        }
        if (!this.toastText.isEmpty() && j < this.toastExpireMs) {
            this.pText.setTextSize(24.0f);
            this.pText.setTextAlign(Paint.Align.CENTER);
            float max = Math.max(220.0f, Math.min(740.0f, (this.pText.measureText(this.toastText) * 0.5f) + 46.0f));
            RectF rectF3 = new RectF(800.0f - max, 12.0f, max + 800.0f, 62.0f);
            this.pFill.setColor(-300932040);
            canvas.drawRoundRect(rectF3, 24.0f, 24.0f, this.pFill);
            this.pStroke.setColor(-9966894);
            this.pStroke.setStrokeWidth(2.0f);
            canvas.drawRoundRect(rectF3, 24.0f, 24.0f, this.pStroke);
            this.pText.setColor(-9966894);
            canvas.drawText(this.toastText, 800.0f, 45.0f, this.pText);
        }
    }

    private void drawCinemaSeekBar(Canvas canvas) {
        String formatTimeMs = CinemaPlayer.formatTimeMs(this.status.cinemaPosMs);
        String formatTimeMs2 = CinemaPlayer.formatTimeMs(this.status.cinemaDurMs);
        float centerY = this.cinemaSeekRect.centerY();
        this.pSub.setColor(-3087110);
        this.pSub.setTextSize(21.0f);
        this.pSub.setTextAlign(Paint.Align.RIGHT);
        float f = 7.0f + centerY;
        canvas.drawText(formatTimeMs, this.cinemaSeekRect.left - 18.0f, f, this.pSub);
        this.pSub.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(formatTimeMs2, this.cinemaSeekRect.right + 18.0f, f, this.pSub);
        RectF rectF = new RectF(this.cinemaSeekRect.left, centerY - 5.0f, this.cinemaSeekRect.right, centerY + 5.0f);
        this.pFill.setColor(-2010891690);
        canvas.drawRoundRect(rectF, 5.0f, 5.0f, this.pFill);
        float max = this.status.cinemaDurMs > 0 ? Math.max(0.0f, Math.min(1.0f, this.status.cinemaPosMs / this.status.cinemaDurMs)) : 0.0f;
        float width = rectF.left + (rectF.width() * max);
        if (max > 0.001f) {
            RectF rectF2 = new RectF(rectF.left, rectF.top, width, rectF.bottom);
            this.pFill.setColor(-11605806);
            canvas.drawRoundRect(rectF2, 5.0f, 5.0f, this.pFill);
        }
        this.pFill.setColor(-1);
        canvas.drawCircle(width, centerY, 10.0f, this.pFill);
    }

    private void drawSubtitleOverlay(Canvas canvas, float f) {
        if (!this.status.cinemaSubEnabled || this.status.cinemaSubtitleText == null || this.status.cinemaSubtitleText.isEmpty()) {
            return;
        }
        String[] split = this.status.cinemaSubtitleText.split("\\r?\\n");
        this.pText.setTextSize(28.0f);
        this.pText.setTextAlign(Paint.Align.CENTER);
        int min = Math.min(2, split.length);
        float f2 = 0.0f;
        for (int i = 0; i < min; i++) {
            f2 = Math.max(f2, this.pText.measureText(split[i]));
        }
        if (f2 < 1.0f) {
            return;
        }
        float min2 = Math.min(740.0f, (f2 * 0.5f) + 28.0f);
        RectF rectF = new RectF(800.0f - min2, f - ((min * 36.0f) + 18.0f), min2 + 800.0f, f);
        this.pFill.setColor(-1207563500);
        canvas.drawRoundRect(rectF, 14.0f, 14.0f, this.pFill);
        this.pText.setColor(-591105);
        for (int i2 = 0; i2 < min; i2++) {
            canvas.drawText(split[i2], 800.0f, rectF.top + 34.0f + (i2 * 36.0f), this.pText);
        }
    }

    private void drawCollapsedPill(Canvas canvas, ButtonItem buttonItem) {
        boolean equals = buttonItem.id.equals(this.hoveredId);
        this.pFill.setColor(equals ? -434618798 : 973804836);
        canvas.drawRoundRect(buttonItem.rect, 28.0f, 28.0f, this.pFill);
        if (equals && this.status.gazeActive && this.dwellProgress > 0.0f) {
            RectF rectF = new RectF(buttonItem.rect.left + 12.0f, buttonItem.rect.bottom - 9.0f, buttonItem.rect.left + 12.0f + ((buttonItem.rect.width() - 24.0f) * this.dwellProgress), buttonItem.rect.bottom - 3.0f);
            this.pFill.setColor(-9966894);
            canvas.drawRoundRect(rectF, 4.0f, 4.0f, this.pFill);
        }
        this.pStroke.setColor(equals ? -9966894 : 1145727112);
        this.pStroke.setStrokeWidth(equals ? 3.0f : 1.5f);
        canvas.drawRoundRect(buttonItem.rect, 28.0f, 28.0f, this.pStroke);
        this.pText.setTextAlign(Paint.Align.CENTER);
        this.pText.setColor(equals ? -1 : 2006890708);
        this.pText.setTextSize(equals ? 24.0f : 21.0f);
        canvas.drawText(buttonItem.title, buttonItem.rect.centerX(), buttonItem.rect.centerY() + 8.0f, this.pText);
    }

    private void drawButton(Canvas canvas, ButtonItem buttonItem) {
        int i;
        boolean equals = buttonItem.id.equals(this.hoveredId);
        if (equals) {
            i = -300202918;
        } else if (buttonItem.accent) {
            i = -585942458;
        } else {
            i = buttonItem.active ? -585551022 : -871227853;
        }
        this.pFill.setColor(i);
        canvas.drawRoundRect(buttonItem.rect, 20.0f, 20.0f, this.pFill);
        if (equals && this.status.gazeActive && this.dwellProgress > 0.0f) {
            RectF rectF = new RectF(buttonItem.rect.left + 8.0f, buttonItem.rect.bottom - 10.0f, buttonItem.rect.left + 8.0f + ((buttonItem.rect.width() - 16.0f) * this.dwellProgress), buttonItem.rect.bottom - 4.0f);
            this.pFill.setColor(-9966894);
            canvas.drawRoundRect(rectF, 4.0f, 4.0f, this.pFill);
        }
        this.pStroke.setColor(equals ? -9966894 : buttonItem.active ? -11753217 : 1715494013);
        this.pStroke.setStrokeWidth(equals ? 3.5f : 2.0f);
        canvas.drawRoundRect(buttonItem.rect, 20.0f, 20.0f, this.pStroke);
        float centerX = buttonItem.rect.centerX();
        this.pText.setTextAlign(Paint.Align.CENTER);
        this.pText.setColor(equals ? -1 : buttonItem.active ? -8718878 : -1510913);
        this.pText.setTextSize(buttonItem.subtitle != null ? 26.0f : 27.0f);
        canvas.drawText(buttonItem.title, centerX, buttonItem.subtitle != null ? buttonItem.rect.centerY() - 4.0f : 10.0f + buttonItem.rect.centerY(), this.pText);
        if (buttonItem.subtitle != null) {
            this.pSub.setTextAlign(Paint.Align.CENTER);
            this.pSub.setColor(equals ? -4654868 : -7559740);
            this.pSub.setTextSize(19.0f);
            canvas.drawText(buttonItem.subtitle, centerX, buttonItem.rect.centerY() + 28.0f, this.pSub);
        }
    }
}

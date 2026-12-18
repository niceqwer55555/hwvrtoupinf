package dev.pulsar.home;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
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
    public static final int BUF_H = 1080;
    public static final int BUF_W = 2400;
    public static final int DRAWER_CINEMA = 2;
    public static final int DRAWER_CONFIG = 5;
    public static final int DRAWER_NONE = 0;
    public static final int DRAWER_PC = 3;
    public static final int DRAWER_PHONE = 1;
    public static final int DRAWER_PULSAR = 4;
    public static final int H = 720;
    public static final float RETINA_SCALE = 1.5f;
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
    private float hoverX = 0.5f;
    private float hoverY = 0.5f;
    private boolean hoverValid = false;
    private String toastText = "";
    private long toastExpireMs = 0;
    private long resetConfirmUntilMs = 0;
    private final List<ButtonItem> buttons = new ArrayList();
    private final List<VideoEntry> localVideos = new ArrayList();
    private boolean dirty = true;
    private long lastRedrawMs = 0;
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

        void onAdjustWidth(float f);

        void onCinemaPlayPause();

        void onCinemaSeekDelta(int i);

        void onCycleCinemaLockMode();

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
        public int stereoMode = 0;
        public String pcHost = HomePrefs.DEF_PC_HOST;
        public boolean hz90 = true;
        public float ipdMm = 63.0f;
        public float screenDist = 2.4f;
        public float screenWidth = 2.4f;
        public float screenCurve = 0.35f;
        public boolean distortion = true;
        public boolean requirePulsar = false;
        public boolean gazeMode = false;
        public boolean screenInteract = false;
        public boolean debugLogging = false;
        public int trackingState = 0;
        public boolean pulsarConnected = false;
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
            str = "";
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
        new Thread(new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda48
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m114lambda$refreshLocalVideosAsync$0$devpulsarhomeVrHudOverlay();
            }
        }, "HudVideoScan").start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$refreshLocalVideosAsync$0$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m114lambda$refreshLocalVideosAsync$0$devpulsarhomeVrHudOverlay() {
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

    /* JADX WARN: Removed duplicated region for block: B:72:0x00ce A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public synchronized boolean updateHoverAndDraw(boolean z, float f, float f2) {
        String str = null;
        boolean z2;
        long currentTimeMillis = System.currentTimeMillis();
        Canvas canvas = null;
        this.hoverX = f;
        this.hoverY = f2;
        this.hoverValid = z;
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
        if ((str == null && this.hoveredId != null) || (str != null && !str.equals(this.hoveredId))) {
            this.hoveredId = str;
            this.dwellId = str;
            this.dwellStartMs = currentTimeMillis;
            this.dwellProgress = 0.0f;
            this.dwellFired = false;
            this.dirty = true;
        }
        if (this.status.gazeMode && this.hoveredId != null && !this.dwellFired) {
            float min = Math.min(1.0f, ((float) (currentTimeMillis - this.dwellStartMs)) / 850.0f);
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
        if (!this.dirty && currentTimeMillis - this.lastRedrawMs <= 500) {
            z2 = false;
            if (z2 && this.surface != null && this.surface.isValid()) {
                rebuildLayout();
                try {
                    canvas = this.surface.lockCanvas(null);
                    drawCanvas(canvas, currentTimeMillis);
                    this.dirty = false;
                    this.lastRedrawMs = currentTimeMillis;
                    if (canvas != null) {
                        try {
                            this.surface.unlockCanvasAndPost(canvas);
                        } catch (Throwable th) {
                        }
                    }
                    return true;
                } catch (Throwable th2) {
                    if (canvas != null) {
                        try {
                            this.surface.unlockCanvasAndPost(canvas);
                        } catch (Throwable th3) {
                        }
                    }
                    return false;
                }
            }
            return false;
        }
        z2 = true;
        if (z2) {
            rebuildLayout();
            canvas = this.surface.lockCanvas(null);
            drawCanvas(canvas, currentTimeMillis);
            this.dirty = false;
            this.lastRedrawMs = currentTimeMillis;
            if (canvas != null) {
            }
            return true;
        }
        return false;
    }

    public synchronized boolean onClick(float f, float f2) {
        float f3 = f * 1600.0f;
        float f4 = f2 * 720.0f;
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
        this.buttons.clear();
        if (this.collapsed) {
            this.buttons.add(new ButtonItem("expand", "▲ 展开菜单", null, new RectF(630.0f, 636.0f, 970.0f, 696.0f), false, false, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m82lambda$rebuildLayout$1$devpulsarhomeVrHudOverlay();
                }
            }));
            return;
        }
        max = Math.max(0, Math.min(STEREO_NAMES.length - 1, this.status.phoneStereoMode));
        if (max != 0) {
            str = "3D · " + STEREO_NAMES[max];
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
        int i = 0;
        while (i < 6) {
            final int iF = i;
            float f = 76.0f + (i * 244.0f);
            this.buttons.add(new ButtonItem(strArr5[i][0], strArr5[i][1], strArr5[i][2], new RectF(f, 556.0f, 226.0f + f, 682.0f), (i == 0 && this.activeDrawer == 0) || (i > 0 && this.activeDrawer == iArr[i]) || (i == 4 && this.status.pulsarConnected), i == 4 && this.status.pulsarConnected, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda11
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m93lambda$rebuildLayout$2$devpulsarhomeVrHudOverlay(iF, iArr);
                }
            }));
            i++;
        }
        if (this.activeDrawer != 1) {
            if (this.activeDrawer != 2) {
                if (this.activeDrawer == 3) {
                    String[][] strArr6 = {new String[]{"pc_conn", this.status.pcConnected ? "断开 PC 桌面" : "连接 PC 桌面", this.status.pcHost + ":28080"}, new String[]{"pc_center", "◎ 视角居中", "重置 PC 巨幕位置"}, new String[]{"pc_close", "收起抽屉", null}};
                    boolean[] zArr = {this.status.pcConnected, false, false};
                    final Actions actions = this.actions;
                    Objects.requireNonNull(actions);
                    addRowButtons(252.0f, strArr6, zArr, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda19
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onTogglePcStream();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda20
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m91lambda$rebuildLayout$18$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda22
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m92lambda$rebuildLayout$19$devpulsarhomeVrHudOverlay();
                        }
                    }});
                    return;
                } else if (this.activeDrawer == 4) {
                    String[] strArr7 = {"pl_launch", "启动 PULSAR 6DoF", this.status.pulsarConnected ? "已联动 (" + this.status.pulsarHz + "Hz)" : "一键拉起 PULSAR"};
                    String[] strArr8 = {"pl_req", this.status.requirePulsar ? "仅允许 PULSAR: 开" : "自动兜底 3DoF: 开", this.status.requirePulsar ? "严格依赖 PULSAR" : "无6DoF时用CV10 3DoF"};
                    String str3 = this.status.gazeMode ? "头控凝视点击: 开" : "头控凝视点击: 关";
                    final Actions actions2 = this.actions;
                    Objects.requireNonNull(actions2);
                    final Actions actions3 = this.actions;
                    Objects.requireNonNull(actions3);
                    addRowButtons(256.0f, new String[][]{strArr7, strArr8, new String[]{"pl_gaze", str3, "无手柄时盯住按钮0.8s触发"}, new String[]{"pl_rec", "◎ 6DoF 视角居中", "重置空间原点"}}, new boolean[]{this.status.pulsarConnected, this.status.requirePulsar, this.status.gazeMode, false}, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda23
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m94lambda$rebuildLayout$20$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda24
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onToggleRequirePulsar();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda25
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onToggleGazeMode();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda26
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m95lambda$rebuildLayout$21$devpulsarhomeVrHudOverlay();
                        }
                    }});
                    return;
                } else if (this.activeDrawer == 5) {
                    String[][] strArr9 = {new String[]{"cfg_90", "90Hz 高刷", "CV10 PC 模式"}, new String[]{"cfg_70", "70Hz 标准", "兼容模式"}, new String[]{"cfg_ipd_m", "瞳距 IPD -", String.format(Locale.ROOT, "%.1f mm", Float.valueOf(this.status.ipdMm))}, new String[]{"cfg_ipd_p", "瞳距 IPD +", "56~72 mm"}, new String[]{"cfg_dist", this.status.distortion ? "畸变校正: 开" : "畸变校正: 关", "CV10 色散"}};
                    boolean[] zArr2 = {this.status.hz90, !this.status.hz90, false, false, this.status.distortion};
                    final Actions actions4 = this.actions;
                    Objects.requireNonNull(actions4);
                    addRowButtons(168.0f, strArr9, zArr2, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda27
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m96lambda$rebuildLayout$22$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda28
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m97lambda$rebuildLayout$23$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda29
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m98lambda$rebuildLayout$24$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda30
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m99lambda$rebuildLayout$25$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda31
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onToggleDistortion();
                        }
                    }});
                    addRowButtons(280.0f, new String[][]{new String[]{"cfg_dm", "屏幕拉近", String.format(Locale.ROOT, "%.1f m", Float.valueOf(this.status.screenDist))}, new String[]{"cfg_dp", "屏幕推远", "1.4~4.5 m"}, new String[]{"cfg_wm", "屏幕缩小", String.format(Locale.ROOT, "宽 %.1f m", Float.valueOf(this.status.screenWidth))}, new String[]{"cfg_wp", "屏幕放大", "1.2~4.5 m"}, new String[]{"cfg_cv", String.format(Locale.ROOT, "弧度 %.0f%%", Float.valueOf(this.status.screenCurve * 100.0f)), "循环切换"}, new String[]{"cfg_hide", "▼ 收起菜单", "纯净观影"}}, new boolean[]{false, false, false, false, false, false}, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda33
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m100lambda$rebuildLayout$26$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda34
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m101lambda$rebuildLayout$27$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda35
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m102lambda$rebuildLayout$28$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda36
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m103lambda$rebuildLayout$29$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda37
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m105lambda$rebuildLayout$30$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda38
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m106lambda$rebuildLayout$31$devpulsarhomeVrHudOverlay();
                        }
                    }});
                    String[] strArr10 = {"cfg_reset", "↺ 恢复默认参数", "双击确认 · 保留视角"};
                    String str4 = this.status.debugLogging ? "● 调试日志: 开" : "调试日志: 关";
                    final Actions actions5 = this.actions;
                    Objects.requireNonNull(actions5);
                    final Actions actions6 = this.actions;
                    Objects.requireNonNull(actions6);
                    final Actions actions7 = this.actions;
                    Objects.requireNonNull(actions7);
                    addRowButtons(392.0f, new String[][]{strArr10, new String[]{"dbg_toggle", str4, "默认关闭 · 写日志"}, new String[]{"dbg_mark", "⚑ 标记异常时刻", "在日志中打点"}, new String[]{"dbg_snap", "📋 导出诊断快照", "含 USB/显示/logcat"}}, new boolean[]{false, this.status.debugLogging, false, false}, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda39
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m107lambda$rebuildLayout$32$devpulsarhomeVrHudOverlay();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda40
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onToggleDebugLogging();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda41
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onMarkDebugAnomaly();
                        }
                    }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda42
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.actions.onExportDebugSnapshot();
                        }
                    }});
                    return;
                } else {
                    return;
                }
            }
            int max2 = Math.max(0, Math.min(2, this.status.cinemaLockMode));
            String[][] strArr11 = {new String[]{"cin_pp", this.status.cinemaPlaying ? "⏸ 暂停" : "▶ 播放", "本地影院"}, new String[]{"cin_rw", "⏪ -15 秒", "快退"}, new String[]{"cin_ff", "⏩ +15 秒", "快进"}, new String[]{"cin_lock", "稳定: " + LOCK_NAMES[max2], LOCK_SUBS[max2]}, new String[]{"cin_dim", this.status.cinemaDim ? "影院暗场: 开" : "影院暗场: 关", "压暗星空环境"}, new String[]{"cin_pick", "📂 系统选片", "打开文件器"}};
            boolean[] zArr3 = {this.status.cinemaPlaying, false, false, max2 != 0, this.status.cinemaDim, false};
            final Actions actions8 = this.actions;
            Objects.requireNonNull(actions8);
            final Actions actions9 = this.actions;
            Objects.requireNonNull(actions9);
            final Actions actions10 = this.actions;
            Objects.requireNonNull(actions10);
            final Actions actions11 = this.actions;
            Objects.requireNonNull(actions11);
            addRowButtons(168.0f, strArr11, zArr3, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onCinemaPlayPause();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda12
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m87lambda$rebuildLayout$14$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda13
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.m88lambda$rebuildLayout$15$devpulsarhomeVrHudOverlay();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onCycleCinemaLockMode();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda15
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onToggleCinemaDim();
                }
            }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda16
                @Override // java.lang.Runnable
                public final void run() {
                    VrHudOverlay.this.actions.onOpenSystemVideoPicker();
                }
            }});
            String[][] strArr12 = new String[STEREO_NAMES.length][];
            boolean[] zArr4 = new boolean[STEREO_NAMES.length];
            Runnable[] runnableArr = new Runnable[STEREO_NAMES.length];
            int i2 = 0;
            while (i2 < STEREO_NAMES.length) {
                final int i2F = i2;
                strArr12[i2] = new String[]{"st_" + i2, STEREO_NAMES[i2], null};
                zArr4[i2] = this.status.stereoMode == i2;
                runnableArr[i2] = new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda17
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.m89lambda$rebuildLayout$16$devpulsarhomeVrHudOverlay(i2F);
                    }
                };
                i2++;
            }
            addRowButtons(282.0f, strArr12, zArr4, runnableArr);
            int max3 = Math.max(1, this.localVideos.size());
            String[][] strArr13 = new String[max3][];
            boolean[] zArr5 = new boolean[max3];
            Runnable[] runnableArr2 = new Runnable[max3];
            if (this.localVideos.isEmpty()) {
                strArr13[0] = new String[]{"vid_empty", "未扫描到相册视频", "点击右上「系统选片」或将 3D 影片存入 Movies"};
                final Actions actions12 = this.actions;
                Objects.requireNonNull(actions12);
                runnableArr2[0] = new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda16
                    @Override // java.lang.Runnable
                    public final void run() {
                        VrHudOverlay.this.actions.onOpenSystemVideoPicker();
                    }
                };
            } else {
                for (int i3 = 0; i3 < this.localVideos.size(); i3++) {
                    final VideoEntry videoEntry = this.localVideos.get(i3);
                    final String str5 = videoEntry.name.length() > 16 ? videoEntry.name.substring(0, 15) + "…" : videoEntry.name;
                    strArr13[i3] = new String[]{"vid_" + i3, str5, "点击直接播放"};
                    zArr5[i3] = videoEntry.name.equals(this.status.cinemaTitle);
                    runnableArr2[i3] = new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda18
                        @Override // java.lang.Runnable
                        public final void run() {
                            VrHudOverlay.this.m90lambda$rebuildLayout$17$devpulsarhomeVrHudOverlay(videoEntry, str5);
                        }
                    };
                }
            }
            addRowButtons(392.0f, strArr13, zArr5, runnableArr2);
            return;
        }
        int max4 = Math.max(0, Math.min(2, this.status.cinemaLockMode));
        String[][] strArr14 = {new String[]{"ph_cap", this.status.phoneCapturing ? "停止投屏" : "开启投屏", "捕获当前 App"}, new String[]{"ph_916", "抖音 9:16", "竖屏刷视频"}, new String[]{"ph_169", "B站 16:9", "横屏追剧"}, new String[]{"ph_lock", "稳定: " + LOCK_NAMES[max4], LOCK_SUBS[max4]}, new String[]{"ph_cursor", this.status.screenInteract ? "光标: 自动隐" : "光标: 仅菜单", this.status.screenInteract ? "2.5s淡出" : "纯净观影"}};
        boolean[] zArr6 = {this.status.phoneCapturing, this.status.phonePortrait, !this.status.phonePortrait, max4 != 0, this.status.screenInteract};
        final Actions actions13 = this.actions;
        Objects.requireNonNull(actions13);
        final Actions actions14 = this.actions;
        Objects.requireNonNull(actions14);
        final Actions actions15 = this.actions;
        Objects.requireNonNull(actions15);
        addRowButtons(168.0f, strArr14, zArr6, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda21
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.actions.onTogglePhoneScreen();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda32
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m104lambda$rebuildLayout$3$devpulsarhomeVrHudOverlay();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda43
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m108lambda$rebuildLayout$4$devpulsarhomeVrHudOverlay();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda14
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.actions.onCycleCinemaLockMode();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda44
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.actions.onToggleScreenInteract();
            }
        }});
        addRowButtons(280.0f, new String[][]{new String[]{"p3d_0", "2D 原画", "退出 3D"}, new String[]{"p3d_1", "左右半宽", "Half-SBS"}, new String[]{"p3d_2", "左右全宽", "Full-SBS"}, new String[]{"p3d_3", "上下半高", "Half-OU"}, new String[]{"p3d_4", "上下全高", "Full-OU"}, new String[]{"p3d_5", "VR180", "180° 左右3D"}}, new boolean[]{this.status.phoneStereoMode == 0, this.status.phoneStereoMode == 1, this.status.phoneStereoMode == 2, this.status.phoneStereoMode == 3, this.status.phoneStereoMode == 4, this.status.phoneStereoMode == 5}, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda45
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m109lambda$rebuildLayout$5$devpulsarhomeVrHudOverlay();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda46
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m110lambda$rebuildLayout$6$devpulsarhomeVrHudOverlay();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda47
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m111lambda$rebuildLayout$7$devpulsarhomeVrHudOverlay();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m112lambda$rebuildLayout$8$devpulsarhomeVrHudOverlay();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m113lambda$rebuildLayout$9$devpulsarhomeVrHudOverlay();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m83lambda$rebuildLayout$10$devpulsarhomeVrHudOverlay();
            }
        }});
        String[][] strArr15 = {new String[]{"p3d_6", "VR360 全景", "2D 球面"}, new String[]{"p3d_7", "VR360 3D", "上下 3D 球面"}, new String[]{"p3d_swap", this.status.phoneSwapEyes ? "左右眼: 互换" : "左右眼: 正常", "纠正景深反了"}, new String[]{"p3d_crop", this.status.phoneCrop169 ? "16:9去黑边:开" : "全屏铺满:开", "对齐 16:10/长屏"}, new String[]{"ph_back", "◀ 返回", "系统 Back"}, new String[]{"ph_center", "◎ 视角居中", "重置正前方"}};
        boolean z = this.status.phoneStereoMode == 6;
        boolean z2 = this.status.phoneStereoMode == 7;
        final Actions actions16 = this.actions;
        Objects.requireNonNull(actions16);
        final Actions actions17 = this.actions;
        Objects.requireNonNull(actions17);
        final Actions actions18 = this.actions;
        Objects.requireNonNull(actions18);
        addRowButtons(392.0f, strArr15, new boolean[]{z, z2, this.status.phoneSwapEyes, this.status.phoneCrop169, false, false}, new Runnable[]{new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m84lambda$rebuildLayout$11$devpulsarhomeVrHudOverlay();
            }
        }, new Runnable() { // from class: dev.pulsar.home.VrHudOverlay$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                VrHudOverlay.this.m85lambda$rebuildLayout$12$devpulsarhomeVrHudOverlay();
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
                VrHudOverlay.this.m86lambda$rebuildLayout$13$devpulsarhomeVrHudOverlay();
            }
        }});
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$1$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m82lambda$rebuildLayout$1$devpulsarhomeVrHudOverlay() {
        setCollapsed(false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$2$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m93lambda$rebuildLayout$2$devpulsarhomeVrHudOverlay(int i, int[] iArr) {
        if (i == 0) {
            this.activeDrawer = 0;
            this.actions.onTogglePhoneScreen();
            return;
        }
        toggleDrawer(iArr[i]);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$3$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m104lambda$rebuildLayout$3$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhonePreset(true);
        showToast("已切换 9:16 竖屏巨幕");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$4$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m108lambda$rebuildLayout$4$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhonePreset(false);
        showToast("已切换 16:9 横屏巨幕");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$5$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m109lambda$rebuildLayout$5$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(0);
        showToast("投屏已切回 2D 原画");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$6$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m110lambda$rebuildLayout$6$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(1);
        showToast("投屏 3D: 左右半宽 (Half-SBS)");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$7$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m111lambda$rebuildLayout$7$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(2);
        showToast("投屏 3D: 左右全宽 (Full-SBS)");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$8$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m112lambda$rebuildLayout$8$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(3);
        showToast("投屏 3D: 上下半高 (Half-OU)");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$9$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m113lambda$rebuildLayout$9$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(4);
        showToast("投屏 3D: 上下全高 (Full-OU)");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$10$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m83lambda$rebuildLayout$10$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(5);
        showToast("投屏 3D: VR180 立体半球");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$11$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m84lambda$rebuildLayout$11$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(6);
        showToast("投屏 3D: VR360 全景");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$12$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m85lambda$rebuildLayout$12$devpulsarhomeVrHudOverlay() {
        this.actions.onSetPhoneStereoMode(7);
        showToast("投屏 3D: VR360 上下立体全景");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$13$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m86lambda$rebuildLayout$13$devpulsarhomeVrHudOverlay() {
        this.actions.onRecenter();
        showToast("视角已居中");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$14$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m87lambda$rebuildLayout$14$devpulsarhomeVrHudOverlay() {
        this.actions.onCinemaSeekDelta(-15000);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$15$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m88lambda$rebuildLayout$15$devpulsarhomeVrHudOverlay() {
        this.actions.onCinemaSeekDelta(15000);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$16$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m89lambda$rebuildLayout$16$devpulsarhomeVrHudOverlay(int i) {
        this.actions.onSetStereoMode(i);
        showToast("投影模式: " + STEREO_NAMES[i]);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$17$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m90lambda$rebuildLayout$17$devpulsarhomeVrHudOverlay(VideoEntry videoEntry, String str) {
        this.actions.onPlayVideoUri(videoEntry.uri, videoEntry.name);
        showToast("正在播放: " + str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$18$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m91lambda$rebuildLayout$18$devpulsarhomeVrHudOverlay() {
        this.actions.onRecenter();
        showToast("视角已居中");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$19$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m92lambda$rebuildLayout$19$devpulsarhomeVrHudOverlay() {
        this.activeDrawer = 0;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$20$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m94lambda$rebuildLayout$20$devpulsarhomeVrHudOverlay() {
        this.actions.onLaunchPulsar();
        showToast("正在拉起 PULSAR 6DoF 追踪...");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$21$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m95lambda$rebuildLayout$21$devpulsarhomeVrHudOverlay() {
        this.actions.onRecenter();
        showToast("6DoF 原点已重置");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$22$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m96lambda$rebuildLayout$22$devpulsarhomeVrHudOverlay() {
        this.actions.onSetRefreshMode(true);
        showToast("已发送 CV10 90Hz 指令");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$23$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m97lambda$rebuildLayout$23$devpulsarhomeVrHudOverlay() {
        this.actions.onSetRefreshMode(false);
        showToast("已切换 70Hz 指令");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$24$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m98lambda$rebuildLayout$24$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustIpd(-1.0f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$25$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m99lambda$rebuildLayout$25$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustIpd(1.0f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$26$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m100lambda$rebuildLayout$26$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustDist(-0.25f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$27$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m101lambda$rebuildLayout$27$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustDist(0.25f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$28$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m102lambda$rebuildLayout$28$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustWidth(-0.25f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$29$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m103lambda$rebuildLayout$29$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustWidth(0.25f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$30$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m105lambda$rebuildLayout$30$devpulsarhomeVrHudOverlay() {
        this.actions.onAdjustCurve(0.2f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$31$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m106lambda$rebuildLayout$31$devpulsarhomeVrHudOverlay() {
        setCollapsed(true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$rebuildLayout$32$dev-pulsar-home-VrHudOverlay  reason: not valid java name */
    public /* synthetic */ void m107lambda$rebuildLayout$32$devpulsarhomeVrHudOverlay() {
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis < this.resetConfirmUntilMs) {
            this.resetConfirmUntilMs = 0L;
            this.actions.onResetDefaults();
            return;
        }
        this.resetConfirmUntilMs = currentTimeMillis + 4000;
        showToast("4 秒内再点一次确认恢复默认空间与光学参数");
    }

    private void addRowButtons(float f, String[][] strArr, boolean[] zArr, Runnable[] runnableArr) {
        int length = strArr.length;
        float f2 = 16.0f;
        float f3 = (1408.0f - ((length - 1) * 16.0f)) / length;
        char c = 0;
        int i = 0;
        while (i < length) {
            float f4 = (i * (f3 + f2)) + 96.0f;
            this.buttons.add(new ButtonItem(strArr[i][c], strArr[i][1], strArr[i].length > 2 ? strArr[i][2] : null, new RectF(f4, f, f4 + f3, 96.0f + f), zArr != null && i < zArr.length && zArr[i], false, (runnableArr == null || i >= runnableArr.length) ? null : runnableArr[i]));
            i++;
            c = 0;
            f2 = 16.0f;
        }
    }

    private void drawCanvas(Canvas canvas, long j) {
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        canvas.save();
        float width = canvas.getWidth() / 1600.0f;
        float height = canvas.getHeight() / 720.0f;
        if (width <= 0.0f) {
            width = 1.5f;
        }
        if (height <= 0.0f) {
            height = 1.5f;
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
            String str5 = "";
            switch (this.activeDrawer) {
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
                    str3 = "目标主机 " + this.status.pcHost + ":28080 · 射线可直接操作电脑鼠标";
                    break;
                case 4:
                    if (this.status.pulsarConnected) {
                        str4 = String.format(Locale.ROOT, "已联动 %dHz · 头显(%.2f, %.2f, %.2f)m · 左手:%s 右手:%s", Integer.valueOf(this.status.pulsarHz), Float.valueOf(this.status.headX), Float.valueOf(this.status.headY), Float.valueOf(this.status.headZ), this.status.hand1Ok ? "追踪中" : "待机", this.status.hand2Ok ? "追踪中" : "待机");
                    } else {
                        str4 = "本机回环 127.0.0.1:28082 等待 PULSAR 推送 6DoF 位姿（支持头显+双手柄）";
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
                    str3 = "";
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
        }
        RectF rectF2 = new RectF(52.0f, 534.0f, 1548.0f, 704.0f);
        this.pFill.setColor(-435481820);
        canvas.drawRoundRect(rectF2, 34.0f, 34.0f, this.pFill);
        this.pStroke.setColor(-1724557702);
        this.pStroke.setStrokeWidth(2.5f);
        canvas.drawRoundRect(rectF2, 34.0f, 34.0f, this.pStroke);
        float f = this.activeDrawer == 0 ? 516.0f : 122.0f;
        int i = -12388904;
        if (this.status.trackingState == 2) {
            str = "● PULSAR 6DoF 头+手柄";
        } else if (this.status.trackingState == 1) {
            str = "● PULSAR 6DoF 头显";
        } else if (this.status.trackingState == 3) {
            str = "● 等待 PULSAR 6DoF";
            i = -673726;
        } else {
            str = "● CV10 3DoF 模式";
            i = -10439169;
        }
        this.pSub.setColor(i);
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
        drawGazeReticle(canvas);
        if (!this.toastText.isEmpty() && j < this.toastExpireMs) {
            RectF rectF3 = new RectF(520.0f, 12.0f, 1080.0f, 62.0f);
            this.pFill.setColor(-300932040);
            canvas.drawRoundRect(rectF3, 24.0f, 24.0f, this.pFill);
            this.pStroke.setColor(-9966894);
            this.pStroke.setStrokeWidth(2.0f);
            canvas.drawRoundRect(rectF3, 24.0f, 24.0f, this.pStroke);
            this.pText.setColor(-9966894);
            this.pText.setTextSize(24.0f);
            this.pText.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(this.toastText, 800.0f, 45.0f, this.pText);
        }
    }

    /* 注视准星圆点：中心小圆点 + 按 dwell 进度收缩的圆环，注视按钮时给出明确反馈 */
    private void drawGazeReticle(Canvas canvas) {
        if (!this.status.gazeMode || !this.hoverValid) {
            return;
        }
        float cx = this.hoverX * 1600.0f;
        float cy = this.hoverY * 720.0f;
        Paint ring = new Paint(1);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(3.5f);
        ring.setAntiAlias(true);
        // 外圈：注视目标越高亮
        boolean onTarget = this.hoveredId != null;
        ring.setColor(onTarget ? Color.argb(255, 120, 230, 255) : Color.argb(180, 210, 220, 235));
        canvas.drawCircle(cx, cy, 16.0f, ring);
        // 进度环：从 -90° 起顺时针，长度 = dwellProgress * 360°
        if (onTarget && this.dwellProgress > 0.0f) {
            Paint prog = new Paint(1);
            prog.setStyle(Paint.Style.STROKE);
            prog.setStrokeWidth(6.0f);
            prog.setAntiAlias(true);
            prog.setColor(Color.argb(255, 255, 200, 60));
            RectF arc = new RectF(cx - 22.0f, cy - 22.0f, cx + 22.0f, cy + 22.0f);
            canvas.drawArc(arc, -90.0f, 360.0f * this.dwellProgress, false, prog);
        }
        // 中心点
        Paint dot = new Paint(3);
        dot.setAntiAlias(true);
        dot.setColor(onTarget ? Color.argb(255, 255, 210, 80) : Color.argb(220, 235, 240, 250));
        canvas.drawCircle(cx, cy, 4.5f, dot);
    }

    private void drawCollapsedPill(Canvas canvas, ButtonItem buttonItem) {
        boolean equals = buttonItem.id.equals(this.hoveredId);
        this.pFill.setColor(equals ? -434618798 : 973804836);
        canvas.drawRoundRect(buttonItem.rect, 28.0f, 28.0f, this.pFill);
        if (equals && this.status.gazeMode && this.dwellProgress > 0.0f) {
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
        if (equals && this.status.gazeMode && this.dwellProgress > 0.0f) {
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

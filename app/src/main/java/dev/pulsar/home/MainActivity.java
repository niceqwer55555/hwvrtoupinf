package dev.pulsar.home;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Display;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import dev.pulsar.home.TouchpadView;
import dev.pulsar.home.VrHostService;
import java.io.File;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
/* loaded from: classes.dex */
public final class MainActivity extends Activity {
    private static final int ACCENT = -11605806;
    private static final String ACTION_USB_PERM = "dev.pulsar.home.USB_PERMISSION";
    private static final int BG_DARK = -16183785;
    private static final int BTN_BG = -15128768;
    private static final int BTN_STROKE = -13876893;
    private static final int CARD_BG = -15656146;
    private static final int CARD_STROKE = -14404014;
    private static final int OK_BG = -15649234;
    private static final int OK_STROKE = -13773656;
    private static final int REQ_APK_82 = 103;
    private static final int REQ_CAMERA_PERM = 104;
    private static final int REQ_CINEMA_FILE = 102;
    private static final int REQ_MEDIA_PROJ = 101;
    private static final int TEXT_HI = -1248513;
    private static final int TEXT_LO = -7100738;
    private static final int WARN_BG = -12899566;
    private static final int WARN_STROKE = -673726;
    private Button authAccBtn;
    private TextView authHeaderBadge;
    private Button authUsbBtn;
    private CheckBox cbDim;
    private CheckBox cbDist;
    private CheckBox cbGazeMode;
    private CheckBox cbPhoneCrop169;
    private CheckBox cbPhoneSwapEyes;
    private CheckBox cbPort;
    private CheckBox cbRequirePulsar;
    private CheckBox cbRollLock;
    private CheckBox cbScreenInteract;
    private CheckBox cbStab;
    private CheckBox cbSwapEyes;
    private CheckBox debugEnableCheck;
    private TextView debugFilesView;
    private TextView debugLogView;
    private TextView lockModeHintView;
    private EditText pcIpEdit;
    private boolean previewActive;
    private FrameLayout previewBox;
    private SurfaceView previewSurface;
    private SliderBinding slCurve;
    private SliderBinding slDist;
    private SliderBinding slIpd;
    private SliderBinding slPitch;
    private SliderBinding slPredict;
    private SliderBinding slShift;
    private SliderBinding slWidth;
    private TextView statusView;
    private boolean syncingUi;
    private FrameLayout tabContainer;
    private final View[] tabPages = new View[5];
    private final Button[] tabButtons = new Button[5];
    private final Button[] lockModeButtons = new Button[3];
    private final Button[] phone3dButtons = new Button[8];
    private float ptrYaw = 0.0f;
    private float ptrPitch = 0.0f;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable statusPoller = new Runnable() { // from class: dev.pulsar.home.MainActivity.1
        @Override // java.lang.Runnable
        public void run() {
            VrHostService vrHostService = VrHostService.getInstance();
            if (vrHostService != null && MainActivity.this.statusView != null) {
                MainActivity.this.statusView.setText(vrHostService.getStatusSummary());
            }
            MainActivity.this.updateAuthBadges();
            MainActivity.this.uiHandler.postDelayed(this, 800L);
        }
    };
    private final BroadcastReceiver usbPermReceiver = new BroadcastReceiver() { // from class: dev.pulsar.home.MainActivity.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (MainActivity.ACTION_USB_PERM.equals(intent.getAction())) {
                boolean booleanExtra = intent.getBooleanExtra("permission", false);
                DebugLogger.log("USB", "USB permission broadcast granted=" + booleanExtra);
                MainActivity.this.runSvc(new MainActivity$$ExternalSyntheticLambda46());
                MainActivity.this.updateAuthBadges();
                MainActivity.this.toast(booleanExtra ? "CV10 USB 已授权，已开启头显追踪" : "CV10 USB 授权被拒绝");
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public interface BoolConsumer {
        void accept(boolean z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public interface IntConsumer {
        void accept(int i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public interface SvcOp {
        void run(VrHostService vrHostService);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public interface ValueFormatter {
        String format(int i);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        View[] viewArr;
        super.onCreate(bundle);
        startForegroundService(new Intent(this, VrHostService.class));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(BG_DARK);
        final int dp = dp(14);
        final int dp2 = dp(10);
        linearLayout.setPadding(dp, dp(28), dp, dp2);
        linearLayout.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda48
            @Override // android.view.View.OnApplyWindowInsetsListener
            public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                return MainActivity.this.m64lambda$onCreate$0$devpulsarhomeMainActivity(dp2, dp, view, windowInsets);
            }
        });
        IntentFilter intentFilter = new IntentFilter(ACTION_USB_PERM);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(this.usbPermReceiver, intentFilter, 4);
        } else {
            registerReceiver(this.usbPermReceiver, intentFilter);
        }
        TextView textView = new TextView(this);
        textView.setText("PULSAR Home · ARM64 空间桌面");
        textView.setTextColor(ACCENT);
        textView.setTextSize(20.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout.addView(textView);
        this.statusView = new TextView(this);
        this.statusView.setText("正在初始化 VR 空间服务...");
        this.statusView.setTextColor(TEXT_LO);
        this.statusView.setTextSize(12.0f);
        this.statusView.setPadding(0, dp(4), 0, dp(8));
        linearLayout.addView(this.statusView);
        this.previewBox = new FrameLayout(this);
        this.previewBox.setVisibility(8);
        this.previewBox.setBackgroundColor(-16777216);
        linearLayout.addView(this.previewBox, new LinearLayout.LayoutParams(-1, dp(210)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        String[] strArr = {"常用", "投屏/3D", "本地/PC", "触控板", "调试"};
        for (int i = 0; i < 5; i++) {
            final int iF = i;
            Button button = new Button(this);
            button.setText(strArr[i]);
            button.setAllCaps(false);
            button.setTextSize(12.0f);
            button.setPadding(dp(2), dp(6), dp(2), dp(6));
            button.setMinimumHeight(dp(36));
            button.setMinHeight(dp(36));
            button.setOnClickListener(new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda49
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m65lambda$onCreate$1$devpulsarhomeMainActivity(iF, view);
                }
            });
            this.tabButtons[i] = button;
            linearLayout2.addView(button, weightLp());
        }
        linearLayout.addView(linearLayout2);
        this.tabContainer = new FrameLayout(this);
        linearLayout.addView(this.tabContainer, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.tabPages[0] = buildHomeTab();
        this.tabPages[1] = buildAppWallTab();
        this.tabPages[2] = buildCinemaPcTab();
        this.tabPages[3] = buildTouchpadTab();
        this.tabPages[4] = buildDebugTab();
        for (View view : this.tabPages) {
            view.setVisibility(8);
            this.tabContainer.addView(view);
        }
        selectTab(0);
        setContentView(linearLayout);
        requestDisplay0Match90Hz();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ WindowInsets m64lambda$onCreate$0$devpulsarhomeMainActivity(int i, int i2, View view, WindowInsets windowInsets) {
        view.setPadding(i2, Math.max(dp(14), windowInsets.getSystemWindowInsetTop() + dp(8)), i2, Math.max(i, windowInsets.getSystemWindowInsetBottom() + dp(6)));
        return windowInsets;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m65lambda$onCreate$1$devpulsarhomeMainActivity(int i, View view) {
        selectTab(i);
    }

    private void requestDisplay0Match90Hz() {
        Display defaultDisplay;
        Display.Mode[] supportedModes;
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                defaultDisplay = getDisplay();
            } else {
                defaultDisplay = getWindowManager().getDefaultDisplay();
            }
            if (defaultDisplay == null) {
                return;
            }
            Display.Mode mode = defaultDisplay.getMode();
            Display.Mode mode2 = null;
            float f = 999.0f;
            for (Display.Mode mode3 : defaultDisplay.getSupportedModes()) {
                if (mode3.getPhysicalWidth() == mode.getPhysicalWidth() && mode3.getPhysicalHeight() == mode.getPhysicalHeight()) {
                    float abs = Math.abs(mode3.getRefreshRate() - 90.0f);
                    if (abs < 2.5f && abs < f) {
                        mode2 = mode3;
                        f = abs;
                    }
                }
            }
            if (mode2 != null && getWindow() != null) {
                WindowManager.LayoutParams attributes = getWindow().getAttributes();
                attributes.preferredDisplayModeId = mode2.getModeId();
                getWindow().setAttributes(attributes);
                DebugLogger.logf("DISPLAY", "Display 0 locked to %.1fHz (modeId=%d) for 1:1 CV10 sync", Float.valueOf(mode2.getRefreshRate()), Integer.valueOf(mode2.getModeId()));
            }
        } catch (Throwable th) {
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        VrHostService vrHostService = VrHostService.getInstance();
        if (vrHostService != null) {
            vrHostService.setStatusListener(new VrHostService.StatusListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda77
                @Override // dev.pulsar.home.VrHostService.StatusListener
                public final void onStatusChanged(String str) {
                    MainActivity.this.m66lambda$onResume$2$devpulsarhomeMainActivity(str);
                }
            });
            vrHostService.setUiBridge(new VrHostService.HostUiBridge() { // from class: dev.pulsar.home.MainActivity.3
                @Override // dev.pulsar.home.VrHostService.HostUiBridge
                public void onRequestPhoneProjection() {
                    MainActivity.this.requestProjection();
                }

                @Override // dev.pulsar.home.VrHostService.HostUiBridge
                public void onRequestVideoPicker() {
                    MainActivity.this.openPicker(MainActivity.REQ_CINEMA_FILE, "video/*");
                }
            });
            vrHostService.refreshUsbTracking();
        }
        syncControlsFromPrefs(HomePrefs.load(this));
        updateAuthBadges();
        this.uiHandler.removeCallbacks(this.statusPoller);
        this.uiHandler.postDelayed(this.statusPoller, 250L);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onResume$2$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m66lambda$onResume$2$devpulsarhomeMainActivity(String str) {
        this.statusView.setText(str);
    }

    @Override // android.app.Activity
    protected void onPause() {
        this.uiHandler.removeCallbacks(this.statusPoller);
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        try {
            unregisterReceiver(this.usbPermReceiver);
        } catch (Exception e) {
        }
        super.onDestroy();
    }

    private void selectTab(int i) {
        int i2 = 0;
        while (i2 < 5) {
            this.tabPages[i2].setVisibility(i2 == i ? 0 : 8);
            this.tabButtons[i2].setTextColor(i2 == i ? BG_DARK : TEXT_HI);
            Button button = this.tabButtons[i2];
            int i3 = ACCENT;
            int i4 = i2 == i ? ACCENT : CARD_BG;
            if (i2 != i) {
                i3 = CARD_STROKE;
            }
            button.setBackground(pillBg(i4, i3, 10));
            i2++;
        }
        if (i == 4) {
            refreshDebugUi();
        }
    }

    private View buildHomeTab() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(0, dp(8), 0, dp(20));
        HomePrefs load = HomePrefs.load(this);
        LinearLayout card = card("① 日常观影操作", "每次戴上眼镜只需点这里 · 投屏后去「投屏/3D」切分屏");
        View primaryBtn = primaryBtn("▶ 开启巨幕投屏（看 B站 / YouTube / 抖音）", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m37lambda$buildHomeTab$3$devpulsarhomeMainActivity(view);
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(dp(2), dp(4), dp(2), dp(6));
        card.addView(primaryBtn, layoutParams);
        LinearLayout row = row();
        row.addView(btn("◎ 视角回中", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m42lambda$buildHomeTab$4$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        row.addView(btn("☰ 显隐眼镜菜单", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda23
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m52lambda$buildHomeTab$6$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        card.addView(row);
        card.addView(subLabel("观影画面稳定模式（自动记忆）："));
        LinearLayout row2 = row();
        String[] strArr = {"空间悬停 3DoF", "云台柔跟(防晕)", "绝对锁屏 0DoF"};
        for (int i = 0; i < 3; i++) {
            final int iF = i;
            View btn = btn(strArr[i], new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda25
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m53lambda$buildHomeTab$8$devpulsarhomeMainActivity(iF, view);
                }
            });
            this.lockModeButtons[i] = (Button) btn;
            row2.addView(btn, weightLp());
        }
        card.addView(row2);
        this.lockModeHintView = new TextView(this);
        this.lockModeHintView.setTextColor(TEXT_LO);
        this.lockModeHintView.setTextSize(11.0f);
        this.lockModeHintView.setPadding(dp(4), dp(4), dp(4), dp(2));
        card.addView(this.lockModeHintView);
        updateLockModeButtons(load.cinemaLockMode);
        linearLayout.addView(card);
        LinearLayout card2 = card("② 初次使用授权（点完一次就不用再管）", "新手机或首次插眼镜时点一下即可，绿勾代表已就绪");
        this.authHeaderBadge = new TextView(this);
        this.authHeaderBadge.setTextSize(11.0f);
        this.authHeaderBadge.setTypeface(Typeface.DEFAULT_BOLD);
        this.authHeaderBadge.setPadding(dp(8), dp(3), dp(8), dp(3));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.setMargins(dp(2), 0, 0, dp(6));
        card2.addView(this.authHeaderBadge, layoutParams2);
        LinearLayout row3 = row();
        this.authUsbBtn = btn("授权 CV10 USB 追踪", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda26
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m54lambda$buildHomeTab$9$devpulsarhomeMainActivity(view);
            }
        });
        this.authAccBtn = btn("无障碍/悬浮窗(可选)", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda27
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m29lambda$buildHomeTab$10$devpulsarhomeMainActivity(view);
            }
        });
        row3.addView(this.authUsbBtn, weightLp());
        row3.addView(this.authAccBtn, weightLp());
        card2.addView(row3);
        TextView textView = new TextView(this);
        textView.setText("• USB 授权：开启 CV10 转头 3DoF 必点  • 无障碍：仅在眼镜里隔空点抖音/返回时需要，纯观影可跳过");
        textView.setTextColor(TEXT_LO);
        textView.setTextSize(11.0f);
        textView.setPadding(dp(4), dp(4), dp(4), 0);
        card2.addView(textView);
        linearLayout.addView(card2);
        LinearLayout card3 = card("③ 屏幕大小与观影习惯（自动记忆）", "调到自己最舒服的大小和距离即可，下次打开自动恢复");
        this.slWidth = slider("屏幕大小 (1.2–4.5 m)", 12, 45, Math.round(load.screenWidth * 10.0f), new ValueFormatter() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda28
            @Override // dev.pulsar.home.MainActivity.ValueFormatter
            public final String format(int i2) {
                String format;
                format = String.format(Locale.ROOT, "%.1f m", Float.valueOf(i2 / 10.0f));
                return format;
            }
        }, new IntConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda29
            @Override // dev.pulsar.home.MainActivity.IntConsumer
            public final void accept(int i2) {
                MainActivity.this.m30lambda$buildHomeTab$13$devpulsarhomeMainActivity(i2);
            }
        });
        this.slDist = slider("屏幕距离 (1.2–5.0 m)", 12, 50, Math.round(load.screenDistance * 10.0f), new ValueFormatter() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda30
            @Override // dev.pulsar.home.MainActivity.ValueFormatter
            public final String format(int i2) {
                String format;
                format = String.format(Locale.ROOT, "%.1f m", Float.valueOf(i2 / 10.0f));
                return format;
            }
        }, new IntConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda31
            @Override // dev.pulsar.home.MainActivity.IntConsumer
            public final void accept(int i2) {
                MainActivity.this.m31lambda$buildHomeTab$16$devpulsarhomeMainActivity(i2);
            }
        });
        this.slCurve = slider("屏幕曲率 (0–80%)", 0, 80, Math.round(load.screenCurvature * 100.0f), new ValueFormatter() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda2
            @Override // dev.pulsar.home.MainActivity.ValueFormatter
            public final String format(int i2) {
                return MainActivity.lambda$buildHomeTab$17(i2);
            }
        }, new IntConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda3
            @Override // dev.pulsar.home.MainActivity.IntConsumer
            public final void accept(int i2) {
                MainActivity.this.m32lambda$buildHomeTab$19$devpulsarhomeMainActivity(i2);
            }
        });
        this.slPitch = slider("躺卧仰角 (-15°..+75°)", 0, 90, Math.round(load.screenPitchDeg) + 15, new ValueFormatter() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda4
            @Override // dev.pulsar.home.MainActivity.ValueFormatter
            public final String format(int i2) {
                return MainActivity.lambda$buildHomeTab$20(i2);
            }
        }, new IntConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda5
            @Override // dev.pulsar.home.MainActivity.IntConsumer
            public final void accept(int i2) {
                MainActivity.this.m33lambda$buildHomeTab$22$devpulsarhomeMainActivity(i2);
            }
        });
        this.slIpd = slider("瞳距 IPD (55–80 mm)", 55, 80, Math.round(load.ipdMm), new ValueFormatter() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda6
            @Override // dev.pulsar.home.MainActivity.ValueFormatter
            public final String format(int i2) {
                return MainActivity.lambda$buildHomeTab$23(i2);
            }
        }, new IntConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda7
            @Override // dev.pulsar.home.MainActivity.IntConsumer
            public final void accept(int i2) {
                MainActivity.this.m34lambda$buildHomeTab$25$devpulsarhomeMainActivity(i2);
            }
        });
        card3.addView(this.slWidth.view);
        card3.addView(this.slDist.view);
        card3.addView(this.slCurve.view);
        card3.addView(this.slPitch.view);
        card3.addView(this.slIpd.view);
        LinearLayout row4 = row();
        this.cbRollLock = check("水平防歪头(锁翻滚)", load.rollLock, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda8
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m35lambda$buildHomeTab$27$devpulsarhomeMainActivity(z);
            }
        });
        this.cbDim = check("影院压暗环境", load.cinemaDim < 0.5f, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda9
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m36lambda$buildHomeTab$29$devpulsarhomeMainActivity(z);
            }
        });
        row4.addView(this.cbRollLock, weightLp());
        row4.addView(this.cbDim, weightLp());
        card3.addView(row4);
        LinearLayout row5 = row();
        this.cbGazeMode = check("头控凝视点菜单", load.gazeMode, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda10
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m38lambda$buildHomeTab$31$devpulsarhomeMainActivity(z);
            }
        });
        this.cbScreenInteract = check("画面可点(2.5s自动隐)", load.screenInteract, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda11
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m39lambda$buildHomeTab$33$devpulsarhomeMainActivity(z);
            }
        });
        row5.addView(this.cbGazeMode, weightLp());
        row5.addView(this.cbScreenInteract, weightLp());
        card3.addView(row5);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setVisibility(8);
        linearLayout2.setPadding(0, dp(6), 0, 0);
        this.slShift = slider("合像中心微调 (-15..+15%)", 0, 30, Math.round(load.manualCenterShift * 100.0f) + 15, new ValueFormatter() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda13
            @Override // dev.pulsar.home.MainActivity.ValueFormatter
            public final String format(int i2) {
                return MainActivity.lambda$buildHomeTab$34(i2);
            }
        }, new IntConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda14
            @Override // dev.pulsar.home.MainActivity.IntConsumer
            public final void accept(int i2) {
                MainActivity.this.m40lambda$buildHomeTab$36$devpulsarhomeMainActivity(i2);
            }
        });
        this.slPredict = slider("3DoF 预测延迟补偿 (0–32 ms)", 0, 32, Math.round(load.predictLeadMs), new ValueFormatter() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda15
            @Override // dev.pulsar.home.MainActivity.ValueFormatter
            public final String format(int i2) {
                return MainActivity.lambda$buildHomeTab$37(i2);
            }
        }, new IntConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda16
            @Override // dev.pulsar.home.MainActivity.IntConsumer
            public final void accept(int i2) {
                MainActivity.this.m41lambda$buildHomeTab$39$devpulsarhomeMainActivity(i2);
            }
        });
        linearLayout2.addView(this.slShift.view);
        linearLayout2.addView(this.slPredict.view);
        LinearLayout row6 = row();
        this.cbDist = check("CV10 畸变校正", load.enableDistortion, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda17
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m43lambda$buildHomeTab$41$devpulsarhomeMainActivity(z);
            }
        });
        this.cbStab = check("3DoF 预测防抖", load.stabilization, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda18
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m44lambda$buildHomeTab$43$devpulsarhomeMainActivity(z);
            }
        });
        row6.addView(this.cbDist, weightLp());
        row6.addView(this.cbStab, weightLp());
        linearLayout2.addView(row6);
        LinearLayout row7 = row();
        row7.addView(btn("↺ 恢复默认空间与光学参数", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda19
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m45lambda$buildHomeTab$44$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        linearLayout2.addView(row7);
        card3.addView(subtleToggleBtn("▸ 高级光学微调与恢复默认（合像 / 预测补偿 / 重置）", linearLayout2));
        card3.addView(linearLayout2);
        linearLayout.addView(card3);
        LinearLayout card4 = card("④ 进阶功能与外设扩展", "日常观影无需操作 · 仅接 6DoF 手柄套件或切 90Hz/预览时展开");
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setVisibility(8);
        linearLayout3.setPadding(0, dp(4), 0, 0);
        LinearLayout row8 = row();
        row8.addView(btn("切换 CV10 90Hz 模式", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda20
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m47lambda$buildHomeTab$46$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        row8.addView(btn("无眼镜单屏 VR 预览", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda21
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m48lambda$buildHomeTab$47$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        linearLayout3.addView(row8);
        LinearLayout row9 = row();
        row9.addView(btn("一键启动 PULSAR 6DoF", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda22
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m49lambda$buildHomeTab$48$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        linearLayout3.addView(row9);
        this.cbRequirePulsar = check("严格依赖 PULSAR 6DoF（无套件请勿勾选）", load.requirePulsar, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda24
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m51lambda$buildHomeTab$50$devpulsarhomeMainActivity(z);
            }
        });
        linearLayout3.addView(this.cbRequirePulsar);
        card4.addView(subtleToggleBtn("▸ 展开 90Hz 切屏 / 单屏预览 / PULSAR 6DoF 联动", linearLayout3));
        card4.addView(linearLayout3);
        linearLayout.addView(card4);
        updateAuthBadges();
        scrollView.addView(linearLayout);
        return scrollView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$3$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m37lambda$buildHomeTab$3$devpulsarhomeMainActivity(View view) {
        requestProjection();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$4$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m42lambda$buildHomeTab$4$devpulsarhomeMainActivity(View view) {
        VrEngineNative.recenter();
        toast("已把屏幕回正到正前方");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$5$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m50lambda$buildHomeTab$5$devpulsarhomeMainActivity(VrHostService vrHostService) {
        vrHostService.toggleHud();
        toast("已切换眼镜内悬浮菜单");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$6$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m52lambda$buildHomeTab$6$devpulsarhomeMainActivity(View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda47
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.this.m50lambda$buildHomeTab$5$devpulsarhomeMainActivity(vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$7(int i, VrHostService vrHostService) {
        vrHostService.cinemaLockMode = i;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$8$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m53lambda$buildHomeTab$8$devpulsarhomeMainActivity(final int i, View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda38
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$7(i, vrHostService);
            }
        });
        updateLockModeButtons(i);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$9$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m54lambda$buildHomeTab$9$devpulsarhomeMainActivity(View view) {
        requestUsbAndCamera();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$10$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m29lambda$buildHomeTab$10$devpulsarhomeMainActivity(View view) {
        openSystemPermissions();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$12(int i, VrHostService vrHostService) {
        vrHostService.screenWidth = i / 10.0f;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$13$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m30lambda$buildHomeTab$13$devpulsarhomeMainActivity(final int i) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda78
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$12(i, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$15(int i, VrHostService vrHostService) {
        vrHostService.screenDistance = i / 10.0f;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$16$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m31lambda$buildHomeTab$16$devpulsarhomeMainActivity(final int i) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda73
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$15(i, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ String lambda$buildHomeTab$17(int i) {
        return i + "%";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$18(int i, VrHostService vrHostService) {
        vrHostService.screenCurvature = i / 100.0f;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$19$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m32lambda$buildHomeTab$19$devpulsarhomeMainActivity(final int i) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda53
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$18(i, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ String lambda$buildHomeTab$20(int i) {
        int i2 = i - 15;
        return (i2 >= 0 ? "+" : "") + i2 + "°";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$21(int i, VrHostService vrHostService) {
        vrHostService.screenPitchDeg = i - 15.0f;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$22$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m33lambda$buildHomeTab$22$devpulsarhomeMainActivity(final int i) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda72
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$21(i, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ String lambda$buildHomeTab$23(int i) {
        return i + " mm";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$24(int i, VrHostService vrHostService) {
        vrHostService.ipdMm = i;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$25$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m34lambda$buildHomeTab$25$devpulsarhomeMainActivity(final int i) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda92
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$24(i, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$26(boolean z, VrHostService vrHostService) {
        vrHostService.rollLock = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$27$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m35lambda$buildHomeTab$27$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda60
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$26(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$28(boolean z, VrHostService vrHostService) {
        vrHostService.cinemaDim = z ? 0.14f : 1.0f;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$29$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m36lambda$buildHomeTab$29$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda0
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$28(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$30(boolean z, VrHostService vrHostService) {
        vrHostService.gazeMode = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$31$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m38lambda$buildHomeTab$31$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda58
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$30(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$32(boolean z, VrHostService vrHostService) {
        vrHostService.screenInteract = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$33$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m39lambda$buildHomeTab$33$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda76
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$32(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ String lambda$buildHomeTab$34(int i) {
        int i2 = i - 15;
        return (i2 >= 0 ? "+" : "") + i2 + "%";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$35(int i, VrHostService vrHostService) {
        vrHostService.manualCenterShift = (i - 15) * 0.01f;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$36$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m40lambda$buildHomeTab$36$devpulsarhomeMainActivity(final int i) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda80
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$35(i, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ String lambda$buildHomeTab$37(int i) {
        return i + " ms";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$38(int i, VrHostService vrHostService) {
        vrHostService.predictLeadMs = i;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$39$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m41lambda$buildHomeTab$39$devpulsarhomeMainActivity(final int i) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda32
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$38(i, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$40(boolean z, VrHostService vrHostService) {
        vrHostService.enableDistortion = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$41$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m43lambda$buildHomeTab$41$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda105
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$40(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$42(boolean z, VrHostService vrHostService) {
        vrHostService.stabilizationEnabled = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$43$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m44lambda$buildHomeTab$43$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda103
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$42(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$44$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m45lambda$buildHomeTab$44$devpulsarhomeMainActivity(View view) {
        confirmResetDefaults();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$45$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m46lambda$buildHomeTab$45$devpulsarhomeMainActivity(VrHostService vrHostService) {
        toast(vrHostService.sendPcMode90Hz());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$46$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m47lambda$buildHomeTab$46$devpulsarhomeMainActivity(View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda57
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.this.m46lambda$buildHomeTab$45$devpulsarhomeMainActivity(vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$47$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m48lambda$buildHomeTab$47$devpulsarhomeMainActivity(View view) {
        togglePreview();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$48$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m49lambda$buildHomeTab$48$devpulsarhomeMainActivity(View view) {
        if (!PulsarPoseClient.launchPulsarBridge(this)) {
            toast("未安装 PULSAR (dev.pulsar.vr)，不影响单独使用 3DoF");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildHomeTab$49(boolean z, VrHostService vrHostService) {
        vrHostService.requirePulsar = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildHomeTab$50$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m51lambda$buildHomeTab$50$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda75
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildHomeTab$49(z, vrHostService);
            }
        });
    }

    private View buildAppWallTab() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(0, dp(8), 0, dp(8));
        HomePrefs load = HomePrefs.load(this);
        LinearLayout card = card("投屏实时 3D 切换（YouTube / B站分屏用）", "全屏播放分屏视频时点选格式，选片时点回「2D」");
        final String[] strArr = {"2D", "左右半宽", "左右全宽", "上下半高", "上下全高", "VR180", "VR360", "360上下3D"};
        LinearLayout row = row();
        LinearLayout row2 = row();
        int i = 0;
        while (i < 8) {
            final int iF = i;
            Button btn = btn(strArr[i], new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda61
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m6lambda$buildAppWallTab$52$devpulsarhomeMainActivity(iF, strArr, view);
                }
            });
            this.phone3dButtons[i] = btn;
            (i < 4 ? row : row2).addView(btn, weightLp());
            i++;
        }
        updatePhone3dButtons(0);
        card.addView(row);
        card.addView(row2);
        LinearLayout row3 = row();
        this.cbPhoneCrop169 = check("16:9 去黑边对位(推荐)", load.phoneCrop169, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda62
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m7lambda$buildAppWallTab$54$devpulsarhomeMainActivity(z);
            }
        });
        this.cbPhoneSwapEyes = check("投屏左右眼互换", load.phoneSwapEyes, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda63
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m8lambda$buildAppWallTab$56$devpulsarhomeMainActivity(z);
            }
        });
        row3.addView(this.cbPhoneCrop169, weightLp());
        row3.addView(this.cbPhoneSwapEyes, weightLp());
        card.addView(row3);
        linearLayout.addView(card);
        LinearLayout row4 = row();
        row4.addView(primaryBtn("▶ 开启投屏并拉入 App", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda64
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m9lambda$buildAppWallTab$57$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        this.cbPort = check("9:16 竖屏(抖音)", load.forcePortrait, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda65
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m10lambda$buildAppWallTab$59$devpulsarhomeMainActivity(z);
            }
        });
        row4.addView(this.cbPort, weightLp());
        linearLayout.addView(row4);
        ScrollView scrollView = new ScrollView(this);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        final PackageManager packageManager = getPackageManager();
        LinearLayout linearLayout3 = null;
        Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
        intent.addCategory("android.intent.category.LAUNCHER");
        List<ResolveInfo> queryIntentActivities = packageManager.queryIntentActivities(intent, 0);
        final String[] strArr2 = {"com.google.android.youtube", "tv.danmaku.bilibilihd", "tv.danmaku.bili", "com.ss.android.ugc.aweme", "com.tencent.mm", "com.xingin.xhs", "com.qiyi.video", "com.youku.phone", "com.android.chrome"};
        Collections.sort(queryIntentActivities, new Comparator() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda66
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return MainActivity.lambda$buildAppWallTab$60(strArr2, packageManager, (ResolveInfo) obj, (ResolveInfo) obj2);
            }
        });
        int i2 = 0;
        for (ResolveInfo resolveInfo : queryIntentActivities) {
            final String str = resolveInfo.activityInfo.packageName;
            if (!str.equals(getPackageName())) {
                final String charSequence = resolveInfo.loadLabel(packageManager).toString();
                if (i2 % 2 == 0) {
                    linearLayout3 = row();
                    linearLayout2.addView(linearLayout3);
                }
                linearLayout3.addView(btn(charSequence, new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda67
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        MainActivity.this.m11lambda$buildAppWallTab$61$devpulsarhomeMainActivity(str, charSequence, view);
                    }
                }), weightLp());
                i2++;
                if (i2 >= 60) {
                    break;
                }
            }
        }
        scrollView.addView(linearLayout2);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildAppWallTab$52$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m6lambda$buildAppWallTab$52$devpulsarhomeMainActivity(final int i, String[] strArr, View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda79
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                vrHostService.phoneStereoMode = i;
            }
        });
        updatePhone3dButtons(i);
        toast("投屏已切换: " + strArr[i]);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildAppWallTab$53(boolean z, VrHostService vrHostService) {
        vrHostService.phoneCrop169 = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildAppWallTab$54$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m7lambda$buildAppWallTab$54$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda68
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildAppWallTab$53(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildAppWallTab$55(boolean z, VrHostService vrHostService) {
        vrHostService.phoneSwapEyes = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildAppWallTab$56$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m8lambda$buildAppWallTab$56$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda55
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildAppWallTab$55(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildAppWallTab$57$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m9lambda$buildAppWallTab$57$devpulsarhomeMainActivity(View view) {
        requestProjection();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildAppWallTab$58(boolean z, VrHostService vrHostService) {
        vrHostService.forcePortrait = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildAppWallTab$59$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m10lambda$buildAppWallTab$59$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda54
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildAppWallTab$58(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ int lambda$buildAppWallTab$60(String[] strArr, PackageManager packageManager, ResolveInfo resolveInfo, ResolveInfo resolveInfo2) {
        int rankOf = rankOf(resolveInfo.activityInfo.packageName, strArr);
        int rankOf2 = rankOf(resolveInfo2.activityInfo.packageName, strArr);
        return rankOf != rankOf2 ? Integer.compare(rankOf, rankOf2) : resolveInfo.loadLabel(packageManager).toString().compareToIgnoreCase(resolveInfo2.loadLabel(packageManager).toString());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildAppWallTab$61$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m11lambda$buildAppWallTab$61$devpulsarhomeMainActivity(String str, String str2, View view) {
        launchPhoneAppInSpace(str, str2);
    }

    private void launchPhoneAppInSpace(String str, String str2) {
        final boolean z = str.contains("aweme") || str.contains("xhs") || str.contains("gifmaker");
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda37
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                vrHostService.forcePortrait = z;
            }
        });
        Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage(str);
        if (launchIntentForPackage != null) {
            launchIntentForPackage.addFlags(268435456);
            startActivity(launchIntentForPackage);
            toast("已在空间打开 " + str2 + (z ? " (9:16 竖屏)" : ""));
            return;
        }
        toast("无法启动 " + str2);
    }

    private View buildCinemaPcTab() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        int i = 0;
        linearLayout.setPadding(0, dp(8), 0, dp(16));
        HomePrefs load = HomePrefs.load(this);
        LinearLayout card = card("本地 3D / VR 视频播放器", "播放手机本地下载的 3D 电影（看 YouTube/B站请切「投屏/3D」页）");
        LinearLayout row = row();
        row.addView(primaryBtn("📂 选择本地 3D 视频", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda93
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m12lambda$buildCinemaPcTab$63$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        row.addView(btn("退出影院", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda94
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m13lambda$buildCinemaPcTab$64$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        card.addView(row);
        LinearLayout row2 = row();
        row2.addView(btn("播放 / 暂停", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda95
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m14lambda$buildCinemaPcTab$66$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        row2.addView(btn("快退 15s", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda96
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m15lambda$buildCinemaPcTab$68$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        row2.addView(btn("快进 15s", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda97
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m16lambda$buildCinemaPcTab$70$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        card.addView(row2);
        final String[] strArr = {"2D", "左右半宽", "左右全宽", "上下半高", "上下全高", "VR180", "VR360", "360上下3D"};
        LinearLayout row3 = row();
        LinearLayout row4 = row();
        while (i < 8) {
            final int iF = i;
            (i < 4 ? row3 : row4).addView(btn(strArr[i], new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda98
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m17lambda$buildCinemaPcTab$72$devpulsarhomeMainActivity(iF, strArr, view);
                }
            }), weightLp());
            i++;
        }
        card.addView(row3);
        card.addView(row4);
        this.cbSwapEyes = check("左右眼互换", load.cinemaSwapEyes, new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda99
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m18lambda$buildCinemaPcTab$74$devpulsarhomeMainActivity(z);
            }
        });
        card.addView(this.cbSwapEyes);
        linearLayout.addView(card);
        LinearLayout card2 = card("局域网电脑桌面串流（可选）", "在电脑运行 python3 tools/pc_stream_server.py 后填入 IP 连接");
        this.pcIpEdit = new EditText(this);
        this.pcIpEdit.setHint("例如 192.168.1.100");
        this.pcIpEdit.setText(load.savedPcHost);
        this.pcIpEdit.setTextColor(TEXT_HI);
        this.pcIpEdit.setHintTextColor(TEXT_LO);
        this.pcIpEdit.setBackground(pillBg(-15919836, BTN_STROKE, 8));
        this.pcIpEdit.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(dp(2), dp(2), dp(2), dp(6));
        card2.addView(this.pcIpEdit, layoutParams);
        LinearLayout row5 = row();
        row5.addView(btn("连接电脑桌面", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda100
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m20lambda$buildCinemaPcTab$76$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        row5.addView(btn("断开电脑", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda101
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m21lambda$buildCinemaPcTab$77$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        card2.addView(row5);
        linearLayout.addView(card2);
        scrollView.addView(linearLayout);
        return scrollView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$63$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m12lambda$buildCinemaPcTab$63$devpulsarhomeMainActivity(View view) {
        openPicker(REQ_CINEMA_FILE, "video/*");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$64$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m13lambda$buildCinemaPcTab$64$devpulsarhomeMainActivity(View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda50
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                vrHostService.stopCinema();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$66$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m14lambda$buildCinemaPcTab$66$devpulsarhomeMainActivity(View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda52
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                vrHostService.getCinemaPlayer().togglePlayPause();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$68$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m15lambda$buildCinemaPcTab$68$devpulsarhomeMainActivity(View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda102
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                vrHostService.getCinemaPlayer().seekDeltaMs(-15000);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$70$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m16lambda$buildCinemaPcTab$70$devpulsarhomeMainActivity(View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda56
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                vrHostService.getCinemaPlayer().seekDeltaMs(15000);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildCinemaPcTab$71(int i, VrHostService vrHostService) {
        vrHostService.cinemaStereoMode = i;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$72$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m17lambda$buildCinemaPcTab$72$devpulsarhomeMainActivity(final int i, String[] strArr, View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda34
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildCinemaPcTab$71(i, vrHostService);
            }
        });
        toast("已切换本地 3D 格式: " + strArr[i]);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildCinemaPcTab$73(boolean z, VrHostService vrHostService) {
        vrHostService.cinemaSwapEyes = z;
        vrHostService.saveSettings();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$74$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m18lambda$buildCinemaPcTab$74$devpulsarhomeMainActivity(final boolean z) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda59
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.lambda$buildCinemaPcTab$73(z, vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$75$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m19lambda$buildCinemaPcTab$75$devpulsarhomeMainActivity(VrHostService vrHostService) {
        vrHostService.connectPcDesktop(this.pcIpEdit.getText().toString(), HomePrefs.DEF_PC_PORT);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$76$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m20lambda$buildCinemaPcTab$76$devpulsarhomeMainActivity(View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda88
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                MainActivity.this.m19lambda$buildCinemaPcTab$75$devpulsarhomeMainActivity(vrHostService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildCinemaPcTab$77$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m21lambda$buildCinemaPcTab$77$devpulsarhomeMainActivity(View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda104
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                vrHostService.disconnectPcDesktop();
            }
        });
    }

    private View buildTouchpadTab() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(0, dp(8), 0, dp(8));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.addView(new TouchpadView(this, new TouchpadView.Listener() { // from class: dev.pulsar.home.MainActivity.4
            @Override // dev.pulsar.home.TouchpadView.Listener
            public void onAimDelta(float f, float f2) {
                MainActivity.this.ptrYaw = Math.max(-55.0f, Math.min(55.0f, MainActivity.this.ptrYaw + f));
                MainActivity.this.ptrPitch = Math.max(-45.0f, Math.min(45.0f, MainActivity.this.ptrPitch + f2));
                VrEngineNative.setPointerAngles(MainActivity.this.ptrYaw, MainActivity.this.ptrPitch);
                MainActivity.this.runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$4$$ExternalSyntheticLambda1
                    @Override // dev.pulsar.home.MainActivity.SvcOp
                    public final void run(VrHostService vrHostService) {
                        vrHostService.moveHoveredPcCursor();
                    }
                });
            }

            @Override // dev.pulsar.home.TouchpadView.Listener
            public void onTap() {
                MainActivity.this.runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$4$$ExternalSyntheticLambda0
                    @Override // dev.pulsar.home.MainActivity.SvcOp
                    public final void run(VrHostService vrHostService) {
                        vrHostService.clickHovered();
                    }
                });
            }
        }), new LinearLayout.LayoutParams(0, -1, 3.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setPadding(dp(8), 0, 0, 0);
        linearLayout3.addView(btn("↑\n上一条", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda39
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m55lambda$buildTouchpadTab$78$devpulsarhomeMainActivity(view);
            }
        }), new LinearLayout.LayoutParams(-1, 0, 1.0f));
        linearLayout3.addView(btn("↓\n下一条\n(刷抖音)", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda40
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m56lambda$buildTouchpadTab$79$devpulsarhomeMainActivity(view);
            }
        }), new LinearLayout.LayoutParams(-1, 0, 1.3f));
        linearLayout3.addView(btn("射线回正", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda41
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m57lambda$buildTouchpadTab$80$devpulsarhomeMainActivity(view);
            }
        }), new LinearLayout.LayoutParams(-1, 0, 0.8f));
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -1, 1.0f));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout row = row();
        row.addView(btn("返回", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda42
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.lambda$buildTouchpadTab$81(view);
            }
        }), weightLp());
        row.addView(btn("VR 菜单", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda43
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m58lambda$buildTouchpadTab$82$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        row.addView(btn("手机桌面", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda44
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.lambda$buildTouchpadTab$83(view);
            }
        }), weightLp());
        row.addView(btn("视角回中", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda45
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VrEngineNative.recenter();
            }
        }), weightLp());
        linearLayout.addView(row);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildTouchpadTab$78$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m55lambda$buildTouchpadTab$78$devpulsarhomeMainActivity(View view) {
        swipeFeed(false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildTouchpadTab$79$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m56lambda$buildTouchpadTab$79$devpulsarhomeMainActivity(View view) {
        swipeFeed(true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildTouchpadTab$80$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m57lambda$buildTouchpadTab$80$devpulsarhomeMainActivity(View view) {
        this.ptrYaw = 0.0f;
        this.ptrPitch = 0.0f;
        VrEngineNative.setPointerAngles(0.0f, 0.0f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildTouchpadTab$81(View view) {
        VrAccessibilityService vrAccessibilityService = VrAccessibilityService.getInstance();
        if (vrAccessibilityService != null) {
            vrAccessibilityService.actionBack();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildTouchpadTab$82$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m58lambda$buildTouchpadTab$82$devpulsarhomeMainActivity(View view) {
        runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda33
            @Override // dev.pulsar.home.MainActivity.SvcOp
            public final void run(VrHostService vrHostService) {
                vrHostService.toggleHud();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$buildTouchpadTab$83(View view) {
        VrAccessibilityService vrAccessibilityService = VrAccessibilityService.getInstance();
        if (vrAccessibilityService != null) {
            vrAccessibilityService.actionHome();
        }
    }

    private View buildDebugTab() {
        DebugLogger.init(this);
        ScrollView scrollView = new ScrollView(this);
        final LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(0, dp(8), 0, dp(16));
        linearLayout.addView(sectionLabel("调试日志与排障工具（默认关闭，零开销）"));
        this.debugEnableCheck = check("开启实时调试日志记录（写盘 + 3秒心跳）", DebugLogger.isEnabled(), new BoolConsumer() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda83
            @Override // dev.pulsar.home.MainActivity.BoolConsumer
            public final void accept(boolean z) {
                MainActivity.this.m22lambda$buildDebugTab$85$devpulsarhomeMainActivity(z);
            }
        });
        linearLayout.addView(this.debugEnableCheck);
        TextView textView = new TextView(this);
        textView.setText("ADB 读取路径（免 Root）：\nadb pull " + DebugLogger.getLogDirPath() + " .");
        textView.setTextColor(ACCENT);
        textView.setTextSize(11.0f);
        textView.setTypeface(Typeface.MONOSPACE);
        textView.setTextIsSelectable(true);
        textView.setBackgroundColor(CARD_BG);
        textView.setPadding(dp(10), dp(8), dp(10), dp(8));
        linearLayout.addView(textView);
        LinearLayout row = row();
        row.addView(btn("⚑ 标记异常时刻", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda84
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m23lambda$buildDebugTab$86$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        row.addView(btn("📋 抓取完整诊断快照", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda85
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m26lambda$buildDebugTab$89$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        linearLayout.addView(row);
        LinearLayout row2 = row();
        row2.addView(btn("刷新日志预览", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda86
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m27lambda$buildDebugTab$90$devpulsarhomeMainActivity(view);
            }
        }), weightLp());
        row2.addView(btn("清空全部日志", new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda87
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m28lambda$buildDebugTab$91$devpulsarhomeMainActivity(linearLayout, view);
            }
        }), weightLp());
        linearLayout.addView(row2);
        linearLayout.addView(sectionLabel("已保存的日志文件"));
        this.debugFilesView = new TextView(this);
        this.debugFilesView.setTextColor(TEXT_LO);
        this.debugFilesView.setTextSize(11.0f);
        this.debugFilesView.setTypeface(Typeface.MONOSPACE);
        this.debugFilesView.setTextIsSelectable(true);
        this.debugFilesView.setBackgroundColor(CARD_BG);
        this.debugFilesView.setPadding(dp(10), dp(8), dp(10), dp(8));
        linearLayout.addView(this.debugFilesView);
        linearLayout.addView(sectionLabel("最近日志内容（长按可复制）"));
        this.debugLogView = new TextView(this);
        this.debugLogView.setTextColor(TEXT_HI);
        this.debugLogView.setTextSize(11.0f);
        this.debugLogView.setTypeface(Typeface.MONOSPACE);
        this.debugLogView.setTextIsSelectable(true);
        this.debugLogView.setBackgroundColor(CARD_BG);
        this.debugLogView.setPadding(dp(10), dp(8), dp(10), dp(8));
        linearLayout.addView(this.debugLogView);
        refreshDebugUi();
        scrollView.addView(linearLayout);
        return scrollView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildDebugTab$85$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m22lambda$buildDebugTab$85$devpulsarhomeMainActivity(boolean z) {
        VrHostService vrHostService = VrHostService.getInstance();
        DebugLogger.setEnabled(this, z, vrHostService != null ? vrHostService.getStatusSummary() : "");
        toast(z ? "已开启调试日志记录" : "已关闭调试日志记录");
        refreshDebugUi();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildDebugTab$86$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m23lambda$buildDebugTab$86$devpulsarhomeMainActivity(View view) {
        VrHostService vrHostService = VrHostService.getInstance();
        DebugLogger.markAnomaly(this, "手机端手动标记异常", vrHostService != null ? vrHostService.getStatusSummary() : "");
        this.debugEnableCheck.setChecked(DebugLogger.isEnabled());
        toast("已写入异常标记点");
        refreshDebugUi();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildDebugTab$89$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m26lambda$buildDebugTab$89$devpulsarhomeMainActivity(View view) {
        toast("正在抓取 USB / 显示模式 / logcat...");
        new Thread(new Runnable() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda51
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m25lambda$buildDebugTab$88$devpulsarhomeMainActivity();
            }
        }, "ManualSnapshot").start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildDebugTab$88$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m25lambda$buildDebugTab$88$devpulsarhomeMainActivity() {
        VrHostService vrHostService = VrHostService.getInstance();
        final String captureFullSnapshot = DebugLogger.captureFullSnapshot(this, vrHostService != null ? vrHostService.getStatusSummary() : "");
        runOnUiThread(new Runnable() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda74
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.m24lambda$buildDebugTab$87$devpulsarhomeMainActivity(captureFullSnapshot);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildDebugTab$87$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m24lambda$buildDebugTab$87$devpulsarhomeMainActivity(String str) {
        toast("诊断快照已保存: " + new File(str).getName());
        refreshDebugUi();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildDebugTab$90$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m27lambda$buildDebugTab$90$devpulsarhomeMainActivity(View view) {
        refreshDebugUi();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$buildDebugTab$91$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m28lambda$buildDebugTab$91$devpulsarhomeMainActivity(LinearLayout linearLayout, View view) {
        DebugLogger.clearLogs(this);
        toast("已清空调试日志");
        linearLayout.postDelayed(new Runnable() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda69
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.refreshDebugUi();
            }
        }, 200L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshDebugUi() {
        if (this.debugEnableCheck != null) {
            this.debugEnableCheck.setChecked(DebugLogger.isEnabled());
        }
        if (this.debugFilesView != null) {
            this.debugFilesView.setText("当前会话: " + DebugLogger.getCurrentFileName() + "\n" + DebugLogger.listLogFilesSummary());
        }
        if (this.debugLogView != null) {
            this.debugLogView.setText(DebugLogger.readTail(80));
        }
    }

    private void swipeFeed(boolean z) {
        VrAccessibilityService vrAccessibilityService = VrAccessibilityService.getInstance();
        if (vrAccessibilityService == null) {
            toast("请先在系统设置中开启“PULSAR Home 无障碍手势”");
        } else {
            vrAccessibilityService.swipeFeedNext(z);
        }
    }

    private void togglePreview() {
        this.previewActive = !this.previewActive;
        if (!this.previewActive) {
            runSvc(new MainActivity$$ExternalSyntheticLambda35());
            this.previewBox.removeAllViews();
            this.previewBox.setVisibility(8);
            runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda36
                @Override // dev.pulsar.home.MainActivity.SvcOp
                public final void run(VrHostService vrHostService) {
                    vrHostService.tryAttachExternalDisplay();
                }
            });
            return;
        }
        this.previewBox.removeAllViews();
        this.previewSurface = new SurfaceView(this);
        this.previewSurface.getHolder().addCallback(new AnonymousClass5());
        this.previewBox.addView(this.previewSurface);
        this.previewBox.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: dev.pulsar.home.MainActivity$5  reason: invalid class name */
    /* loaded from: classes.dex */
    public class AnonymousClass5 implements SurfaceHolder.Callback {
        AnonymousClass5() {
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceCreated(SurfaceHolder surfaceHolder) {
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceChanged(final SurfaceHolder surfaceHolder, int i, final int i2, final int i3) {
            MainActivity.this.runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$5$$ExternalSyntheticLambda0
                @Override // dev.pulsar.home.MainActivity.SvcOp
                public final void run(VrHostService vrHostService) {
                    vrHostService.attachRenderSurface(surfaceHolder.getSurface(), i2, i3);
                }
            });
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
            MainActivity.this.runSvc(new MainActivity$$ExternalSyntheticLambda35());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestProjection() {
        MediaProjectionManager mediaProjectionManager = (MediaProjectionManager) getSystemService("media_projection");
        if (mediaProjectionManager != null) {
            startActivityForResult(mediaProjectionManager.createScreenCaptureIntent(), REQ_MEDIA_PROJ);
        }
    }

    private void requestUsbAndCamera() {
        if (checkSelfPermission("android.permission.CAMERA") != 0) {
            requestPermissions(new String[]{"android.permission.CAMERA"}, REQ_CAMERA_PERM);
        }
        UsbManager usbManager = (UsbManager) getSystemService("usb");
        if (usbManager == null) {
            return;
        }
        int i = 0;
        for (UsbDevice usbDevice : usbManager.getDeviceList().values()) {
            if (usbDevice.getVendorId() == 4817 && usbDevice.getProductId() == 4222) {
                if (usbManager.hasPermission(usbDevice)) {
                    runSvc(new MainActivity$$ExternalSyntheticLambda46());
                    toast("CV10 USB 已有权限，已启动 3DoF 追踪");
                    return;
                }
                Intent intent = new Intent(ACTION_USB_PERM);
                intent.setPackage(getPackageName());
                int i2 = i + 1;
                usbManager.requestPermission(usbDevice, PendingIntent.getBroadcast(this, i, intent, Build.VERSION.SDK_INT >= 31 ? 33554432 : 0));
                i = i2;
            }
        }
        toast(i > 0 ? "已发起 CV10 眼镜 USB 授权" : "未检测到 CV10 HID 设备 (12d1:107e)");
    }

    private void openSystemPermissions() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + getPackageName())));
            toast("请授予“显示在其他应用上层”以支持 CV10 外屏托管");
            return;
        }
        startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
        toast("请在列表中开启 PULSAR Home 无障碍手势服务");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openPicker(int i, String str) {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType(str);
        startActivityForResult(intent, i);
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, final int i2, final Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 != -1 || intent == null) {
            return;
        }
        if (i == REQ_MEDIA_PROJ) {
            runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda89
                @Override // dev.pulsar.home.MainActivity.SvcOp
                public final void run(VrHostService vrHostService) {
                    vrHostService.startPhoneProjection(i2, intent);
                }
            });
        } else if (i == REQ_CINEMA_FILE) {
            final Uri data = intent.getData();
            runSvc(new SvcOp() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda90
                @Override // dev.pulsar.home.MainActivity.SvcOp
                public final void run(VrHostService vrHostService) {
                    vrHostService.openCinemaVideo(data);
                }
            });
        } else if (i == REQ_APK_82) {
            final Uri data2 = intent.getData();
            new Thread(new Runnable() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda91
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m63lambda$onActivityResult$96$devpulsarhomeMainActivity(data2);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onActivityResult$96$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m63lambda$onActivityResult$96$devpulsarhomeMainActivity(Uri uri) {
        try {
            final String importFromUri = Runtime82Importer.importFromUri(this, uri);
            runOnUiThread(new Runnable() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda70
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m61lambda$onActivityResult$94$devpulsarhomeMainActivity(importFromUri);
                }
            });
        } catch (Exception e) {
            runOnUiThread(new Runnable() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda71
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m62lambda$onActivityResult$95$devpulsarhomeMainActivity(e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onActivityResult$94$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m61lambda$onActivityResult$94$devpulsarhomeMainActivity(String str) {
        toast("导入成功: " + str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onActivityResult$95$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m62lambda$onActivityResult$95$devpulsarhomeMainActivity(Exception exc) {
        toast("导入失败: " + exc.getMessage());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class SliderBinding {
        final ValueFormatter fmt;
        final String label;
        final int min;
        final SeekBar sb;
        final TextView tv;
        final View view;

        SliderBinding(View view, TextView textView, SeekBar seekBar, String str, int i, ValueFormatter valueFormatter) {
            this.view = view;
            this.tv = textView;
            this.sb = seekBar;
            this.label = str;
            this.min = i;
            this.fmt = valueFormatter;
        }

        void setValue(int i) {
            int max = Math.max(0, Math.min(this.sb.getMax(), i - this.min));
            this.sb.setProgress(max);
            this.tv.setText(this.label + ": " + this.fmt.format(this.min + max));
        }
    }

    private void confirmResetDefaults() {
        new AlertDialog.Builder(this).setTitle("恢复默认空间与光学参数").setMessage("将瞳距(64mm)、合像微调(0%)、屏幕大小(2.4m)、距离(2.4m)、曲率(35%)、仰角(0°)及防抖/畸变开关恢复为出厂推荐值？\n（不影响当前视角回中）").setPositiveButton("恢复默认", new DialogInterface.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda82
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m60lambda$confirmResetDefaults$97$devpulsarhomeMainActivity(dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$confirmResetDefaults$97$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m60lambda$confirmResetDefaults$97$devpulsarhomeMainActivity(DialogInterface dialogInterface, int i) {
        HomePrefs resetSpatialAndOptics;
        VrHostService vrHostService = VrHostService.getInstance();
        if (vrHostService != null) {
            resetSpatialAndOptics = vrHostService.resetSpatialAndOptics();
        } else {
            resetSpatialAndOptics = HomePrefs.resetSpatialAndOptics(this, null);
        }
        syncControlsFromPrefs(resetSpatialAndOptics);
        toast("已恢复默认空间与光学参数");
    }

    private void updateLockModeButtons(int i) {
        String[] strArr = {"空间悬停：银幕钉在空间中，像真 IMAX 墙面，可自由转头看边角", "云台柔跟：大角度转头时慢速平滑跟过来，锁死水平防歪头不晕", "绝对锁屏：画面焊死视野正中（0DoF），零抖动纹丝不动，躺床/坐车最稳"};
        int i2 = 0;
        while (i2 < this.lockModeButtons.length) {
            Button button = this.lockModeButtons[i2];
            if (button != null) {
                boolean z = i2 == i;
                button.setTextColor(z ? BG_DARK : TEXT_HI);
                int i3 = ACCENT;
                int i4 = z ? ACCENT : BTN_BG;
                if (!z) {
                    i3 = BTN_STROKE;
                }
                button.setBackground(pillBg(i4, i3, 10));
            }
            i2++;
        }
        if (this.lockModeHintView != null && i >= 0 && i < 3) {
            this.lockModeHintView.setText(strArr[i]);
        }
    }

    private void updatePhone3dButtons(int i) {
        int i2 = 0;
        while (i2 < this.phone3dButtons.length) {
            Button button = this.phone3dButtons[i2];
            if (button != null) {
                boolean z = i2 == i;
                button.setTextColor(z ? BG_DARK : TEXT_HI);
                int i3 = ACCENT;
                int i4 = z ? ACCENT : BTN_BG;
                if (!z) {
                    i3 = BTN_STROKE;
                }
                button.setBackground(pillBg(i4, i3, 10));
            }
            i2++;
        }
    }

    private int getCv10UsbState() {
        UsbManager usbManager = (UsbManager) getSystemService("usb");
        if (usbManager == null) {
            return 0;
        }
        for (UsbDevice usbDevice : usbManager.getDeviceList().values()) {
            if (usbDevice.getVendorId() == 4817 && usbDevice.getProductId() == 4222) {
                return usbManager.hasPermission(usbDevice) ? 2 : 1;
            }
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAuthBadges() {
        int cv10UsbState = getCv10UsbState();
        boolean isConnected = VrAccessibilityService.isConnected();
        boolean z = Settings.canDrawOverlays(this);
        if (this.authUsbBtn != null) {
            if (cv10UsbState == 2) {
                this.authUsbBtn.setText("✓ CV10 追踪已授权");
                this.authUsbBtn.setTextColor(-8718888);
                this.authUsbBtn.setBackground(pillBg(OK_BG, OK_STROKE, 10));
            } else if (cv10UsbState == 1) {
                this.authUsbBtn.setText("! 点此授权 CV10 USB");
                this.authUsbBtn.setTextColor(-11143);
                this.authUsbBtn.setBackground(pillBg(WARN_BG, WARN_STROKE, 10));
            } else {
                this.authUsbBtn.setText("CV10 USB（未插眼镜）");
                this.authUsbBtn.setTextColor(TEXT_LO);
                this.authUsbBtn.setBackground(pillBg(BTN_BG, BTN_STROKE, 10));
            }
        }
        if (this.authAccBtn != null) {
            if (isConnected && z) {
                this.authAccBtn.setText("✓ 无障碍/悬浮已就绪");
                this.authAccBtn.setTextColor(-8718888);
                this.authAccBtn.setBackground(pillBg(OK_BG, OK_STROKE, 10));
            } else {
                this.authAccBtn.setText("无障碍/悬浮（可选）");
                this.authAccBtn.setTextColor(TEXT_HI);
                this.authAccBtn.setBackground(pillBg(BTN_BG, BTN_STROKE, 10));
            }
        }
        if (this.authHeaderBadge != null) {
            if (cv10UsbState == 2) {
                this.authHeaderBadge.setText(isConnected ? "● 全部授权已就绪，以后直接点①区观影" : "● 眼镜 3DoF 已就绪（无障碍按需可选）");
                this.authHeaderBadge.setTextColor(-8718888);
                this.authHeaderBadge.setBackground(pillBg(OK_BG, OK_STROKE, 8));
            } else if (cv10UsbState == 1) {
                this.authHeaderBadge.setText("● 检测到 CV10，请点下方黄色按钮授权一次");
                this.authHeaderBadge.setTextColor(-11143);
                this.authHeaderBadge.setBackground(pillBg(WARN_BG, WARN_STROKE, 8));
            } else {
                this.authHeaderBadge.setText("● 插上 CV10 眼镜后点此区完成一次授权");
                this.authHeaderBadge.setTextColor(TEXT_LO);
                this.authHeaderBadge.setBackground(pillBg(BTN_BG, BTN_STROKE, 8));
            }
        }
    }

    private void syncControlsFromPrefs(HomePrefs homePrefs) {
        if (homePrefs == null) {
            return;
        }
        boolean z = true;
        this.syncingUi = true;
        try {
            updateLockModeButtons(homePrefs.cinemaLockMode);
            VrHostService vrHostService = VrHostService.getInstance();
            if (vrHostService != null) {
                updatePhone3dButtons(vrHostService.phoneStereoMode);
            }
            if (this.slIpd != null) {
                this.slIpd.setValue(Math.round(homePrefs.ipdMm));
            }
            if (this.slShift != null) {
                this.slShift.setValue(Math.round(homePrefs.manualCenterShift * 100.0f) + 15);
            }
            if (this.slWidth != null) {
                this.slWidth.setValue(Math.round(homePrefs.screenWidth * 10.0f));
            }
            if (this.slDist != null) {
                this.slDist.setValue(Math.round(homePrefs.screenDistance * 10.0f));
            }
            if (this.slCurve != null) {
                this.slCurve.setValue(Math.round(homePrefs.screenCurvature * 100.0f));
            }
            if (this.slPitch != null) {
                this.slPitch.setValue(Math.round(homePrefs.screenPitchDeg) + 15);
            }
            if (this.slPredict != null) {
                this.slPredict.setValue(Math.round(homePrefs.predictLeadMs));
            }
            if (this.cbRequirePulsar != null) {
                this.cbRequirePulsar.setChecked(homePrefs.requirePulsar);
            }
            if (this.cbGazeMode != null) {
                this.cbGazeMode.setChecked(homePrefs.gazeMode);
            }
            if (this.cbScreenInteract != null) {
                this.cbScreenInteract.setChecked(homePrefs.screenInteract);
            }
            if (this.cbDist != null) {
                this.cbDist.setChecked(homePrefs.enableDistortion);
            }
            if (this.cbStab != null) {
                this.cbStab.setChecked(homePrefs.stabilization);
            }
            if (this.cbRollLock != null) {
                this.cbRollLock.setChecked(homePrefs.rollLock);
            }
            if (this.cbDim != null) {
                CheckBox checkBox = this.cbDim;
                if (homePrefs.cinemaDim >= 0.5f) {
                    z = false;
                }
                checkBox.setChecked(z);
            }
            if (this.cbPort != null) {
                this.cbPort.setChecked(homePrefs.forcePortrait);
            }
            if (this.cbPhoneCrop169 != null) {
                this.cbPhoneCrop169.setChecked(homePrefs.phoneCrop169);
            }
            if (this.cbPhoneSwapEyes != null) {
                this.cbPhoneSwapEyes.setChecked(homePrefs.phoneSwapEyes);
            }
            if (this.cbSwapEyes != null) {
                this.cbSwapEyes.setChecked(homePrefs.cinemaSwapEyes);
            }
            if (this.pcIpEdit != null && homePrefs.savedPcHost != null) {
                this.pcIpEdit.setText(homePrefs.savedPcHost);
            }
        } finally {
            this.syncingUi = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runSvc(SvcOp svcOp) {
        VrHostService vrHostService = VrHostService.getInstance();
        if (vrHostService != null) {
            svcOp.run(vrHostService);
        }
    }

    private int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toast(String str) {
        Toast.makeText(this, str, 0).show();
    }

    private LinearLayout row() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        return linearLayout;
    }

    private LinearLayout.LayoutParams weightLp() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.setMargins(dp(3), dp(3), dp(3), dp(3));
        return layoutParams;
    }

    private GradientDrawable pillBg(int i, int i2, int i3) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(i3));
        gradientDrawable.setStroke(dp(1), i2);
        return gradientDrawable;
    }

    private LinearLayout card(String str, String str2) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(pillBg(CARD_BG, CARD_STROKE, 14));
        linearLayout.setPadding(dp(12), dp(10), dp(12), dp(12));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, 0, 0, dp(10));
        linearLayout.setLayoutParams(layoutParams);
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextColor(ACCENT);
        textView.setTextSize(14.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout.addView(textView);
        if (str2 != null && !str2.isEmpty()) {
            TextView textView2 = new TextView(this);
            textView2.setText(str2);
            textView2.setTextColor(TEXT_LO);
            textView2.setTextSize(11.0f);
            textView2.setPadding(0, dp(2), 0, dp(6));
            linearLayout.addView(textView2);
        }
        return linearLayout;
    }

    private TextView subLabel(String str) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextColor(TEXT_LO);
        textView.setTextSize(12.0f);
        textView.setPadding(dp(2), dp(8), 0, dp(3));
        return textView;
    }

    private TextView sectionLabel(String str) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextColor(ACCENT);
        textView.setTextSize(13.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setPadding(0, dp(10), 0, dp(4));
        return textView;
    }

    private Button primaryBtn(String str, View.OnClickListener onClickListener) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextColor(BG_DARK);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setBackground(pillBg(ACCENT, ACCENT, 10));
        button.setTextSize(14.0f);
        button.setPadding(dp(10), dp(10), dp(10), dp(10));
        button.setMinimumHeight(dp(44));
        button.setMinHeight(dp(44));
        button.setOnClickListener(onClickListener);
        return button;
    }

    private Button subtleToggleBtn(final String str, final View view) {
        final Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextColor(TEXT_LO);
        button.setGravity(8388627);
        button.setBackground(pillBg(-15919836, CARD_STROKE, 8));
        button.setTextSize(12.0f);
        button.setPadding(dp(10), dp(7), dp(10), dp(7));
        button.setMinimumHeight(dp(36));
        button.setMinHeight(dp(36));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, dp(6), 0, 0);
        button.setLayoutParams(layoutParams);
        final String replace = str.replace("▸", "▾");
        button.setOnClickListener(new View.OnClickListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda106
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MainActivity.lambda$subtleToggleBtn$98(view, button, replace, str, view2);
            }
        });
        return button;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$subtleToggleBtn$98(View view, Button button, String str, String str2, View view2) {
        boolean z = view.getVisibility() != 0;
        view.setVisibility(z ? 0 : 8);
        if (!z) {
            str = str2;
        }
        button.setText(str);
        button.setTextColor(z ? ACCENT : TEXT_LO);
    }

    private Button btn(String str, View.OnClickListener onClickListener) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextColor(TEXT_HI);
        button.setBackground(pillBg(BTN_BG, BTN_STROKE, 10));
        button.setTextSize(12.0f);
        button.setPadding(dp(6), dp(8), dp(6), dp(8));
        button.setMinimumHeight(dp(40));
        button.setMinHeight(dp(40));
        button.setOnClickListener(onClickListener);
        return button;
    }

    private CheckBox check(String str, boolean z, final BoolConsumer boolConsumer) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(str);
        checkBox.setTextColor(TEXT_HI);
        checkBox.setTextSize(12.0f);
        checkBox.setChecked(z);
        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: dev.pulsar.home.MainActivity$$ExternalSyntheticLambda81
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                MainActivity.this.m59lambda$check$99$devpulsarhomeMainActivity(boolConsumer, compoundButton, z2);
            }
        });
        return checkBox;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$check$99$dev-pulsar-home-MainActivity  reason: not valid java name */
    public /* synthetic */ void m59lambda$check$99$devpulsarhomeMainActivity(BoolConsumer boolConsumer, CompoundButton compoundButton, boolean z) {
        if (!this.syncingUi) {
            boolConsumer.accept(z);
        }
    }

    private SliderBinding slider(final String str, final int i, int i2, int i3, final ValueFormatter valueFormatter, final IntConsumer intConsumer) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        int max = Math.max(i, Math.min(i2, i3));
        final TextView textView = new TextView(this);
        textView.setText(str + ": " + valueFormatter.format(max));
        textView.setTextColor(TEXT_LO);
        textView.setTextSize(12.0f);
        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(i2 - i);
        seekBar.setProgress(max - i);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: dev.pulsar.home.MainActivity.6
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i4, boolean z) {
                int i5 = i + i4;
                textView.setText(str + ": " + valueFormatter.format(i5));
                if (!MainActivity.this.syncingUi) {
                    intConsumer.accept(i5);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
            }
        });
        linearLayout.addView(textView);
        linearLayout.addView(seekBar);
        return new SliderBinding(linearLayout, textView, seekBar, str, i, valueFormatter);
    }

    private static int rankOf(String str, String[] strArr) {
        for (int i = 0; i < strArr.length; i++) {
            if (str.equals(strArr[i])) {
                return i;
            }
        }
        return strArr.length;
    }
}

package dev.pulsar.home;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
/* loaded from: classes.dex */
public final class VrAccessibilityService extends AccessibilityService {
    private static volatile VrAccessibilityService instance;

    /* loaded from: classes.dex */
    public static final class TapResult {
        public final boolean dispatched;
        public final float px;
        public final float py;
        public final int screenH;
        public final int screenW;

        public TapResult(boolean z, int i, int i2, float f, float f2) {
            this.dispatched = z;
            this.screenW = i;
            this.screenH = i2;
            this.px = f;
            this.py = f2;
        }
    }

    public static VrAccessibilityService getInstance() {
        return instance;
    }

    public static boolean isConnected() {
        return instance != null;
    }

    @Override // android.accessibilityservice.AccessibilityService
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onInterrupt() {
    }

    @Override // android.app.Service
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }

    public int[] getRealScreenSize() {
        Display display;
        DisplayManager displayManager = (DisplayManager) getSystemService("display");
        if (displayManager != null && (display = displayManager.getDisplay(0)) != null) {
            Point point = new Point();
            display.getRealSize(point);
            if (point.x > 0 && point.y > 0) {
                return new int[]{point.x, point.y};
            }
        }
        WindowManager windowManager = (WindowManager) getSystemService("window");
        if (windowManager != null) {
            if (Build.VERSION.SDK_INT >= 30) {
                Rect bounds = windowManager.getMaximumWindowMetrics().getBounds();
                if (bounds.width() > 0 && bounds.height() > 0) {
                    return new int[]{bounds.width(), bounds.height()};
                }
            } else {
                Display defaultDisplay = windowManager.getDefaultDisplay();
                if (defaultDisplay != null) {
                    Point point2 = new Point();
                    defaultDisplay.getRealSize(point2);
                    if (point2.x > 0 && point2.y > 0) {
                        return new int[]{point2.x, point2.y};
                    }
                }
            }
        }
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        return new int[]{displayMetrics.widthPixels, displayMetrics.heightPixels};
    }

    public TapResult tapNormalizedDetailed(float f, float f2) {
        int[] realScreenSize = getRealScreenSize();
        float max = Math.max(0.0f, Math.min(1.0f, f));
        float max2 = Math.max(0.0f, Math.min(1.0f, f2));
        float max3 = Math.max(1.0f, Math.min(realScreenSize[0] - 2.0f, max * realScreenSize[0]));
        float max4 = Math.max(1.0f, Math.min(realScreenSize[1] - 2.0f, max2 * realScreenSize[1]));
        Path path = new Path();
        path.moveTo(max3, max4);
        return new TapResult(dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path, 0L, 45L)).build(), null, null), realScreenSize[0], realScreenSize[1], max3, max4);
    }

    public boolean tapNormalized(float f, float f2) {
        return tapNormalizedDetailed(f, f2).dispatched;
    }

    public boolean swipeNormalized(float f, float f2, float f3, float f4, long j) {
        int[] realScreenSize = getRealScreenSize();
        Path path = new Path();
        path.moveTo(f * realScreenSize[0], f2 * realScreenSize[1]);
        path.lineTo(f3 * realScreenSize[0], f4 * realScreenSize[1]);
        return dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path, 0L, Math.max(60L, j))).build(), null, null);
    }

    public boolean swipeFeedNext(boolean z) {
        if (z) {
            return swipeNormalized(0.5f, 0.78f, 0.5f, 0.22f, 220L);
        }
        return swipeNormalized(0.5f, 0.22f, 0.5f, 0.78f, 220L);
    }

    public boolean actionBack() {
        return performGlobalAction(1);
    }

    public boolean actionHome() {
        return performGlobalAction(2);
    }

    public boolean actionRecents() {
        return performGlobalAction(3);
    }
}

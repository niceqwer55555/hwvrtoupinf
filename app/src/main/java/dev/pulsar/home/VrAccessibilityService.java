package dev.pulsar.home;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;
/* loaded from: classes.dex */
public final class VrAccessibilityService extends AccessibilityService {
    private static volatile VrAccessibilityService instance;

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

    private int[] screenSize() {
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        return new int[]{displayMetrics.widthPixels, displayMetrics.heightPixels};
    }

    public boolean tapNormalized(float f, float f2) {
        int[] screenSize = screenSize();
        float max = Math.max(1.0f, Math.min(screenSize[0] - 2.0f, f * screenSize[0]));
        float max2 = Math.max(1.0f, Math.min(screenSize[1] - 2.0f, f2 * screenSize[1]));
        Path path = new Path();
        path.moveTo(max, max2);
        return dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path, 0L, 45L)).build(), null, null);
    }

    public boolean swipeNormalized(float f, float f2, float f3, float f4, long j) {
        int[] screenSize = screenSize();
        Path path = new Path();
        path.moveTo(f * screenSize[0], f2 * screenSize[1]);
        path.lineTo(f3 * screenSize[0], f4 * screenSize[1]);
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

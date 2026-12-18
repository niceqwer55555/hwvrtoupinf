package dev.pulsar.home;

import android.view.Surface;
/* loaded from: classes.dex */
public final class VrEngineNative {
    public static final int CLICK_DRAG = 1;
    public static final int CLICK_EMPTY = 2;
    public static final int CLICK_LOST = 3;
    public static final int CLICK_NONE = -1;
    public static final int CLICK_OK = 0;
    public static final int LOCK_FIXED_0DOF = 2;
    public static final int LOCK_GIMBAL = 1;
    public static final int LOCK_SPACE = 0;
    public static final int MAX_WINDOWS = 5;
    public static final int SLOT_CINEMA_3D = 1;
    public static final int SLOT_HUD = 4;
    public static final int SLOT_PC_DESKTOP = 2;
    public static final int SLOT_PHONE_APP = 0;
    public static final int SLOT_RESERVED = 3;
    public static final int STEREO_2D = 0;
    public static final int STEREO_FULL_OU = 4;
    public static final int STEREO_FULL_SBS = 2;
    public static final int STEREO_HALF_OU = 3;
    public static final int STEREO_HALF_SBS = 1;
    public static final int STEREO_VR180 = 5;
    public static final int STEREO_VR360 = 6;
    public static final int STEREO_VR360_OU = 7;

    public static native void configureWindow(int i, boolean z, float f, float f2, float f3, float f4, float f5, float f6, int i2, boolean z2, boolean z3);

    public static native int[] consumeRenderStats();

    public static native long create();

    public static native String[] drainInteractionTraces();

    public static native void endExternalSession();

    public static native boolean feedCv10Hid(byte[] bArr, int i);

    public static native void feedExternalHand6Dof(int i, boolean z, float f, float f2, float f3, float f4, float f5, float f6, float f7);

    public static native void feedExternalHead6Dof(long j, float f, float f2, float f3, float f4, float f5, float f6, float f7);

    public static native void feedImu(long j, float f, float f2, float f3, float f4, float f5, float f6);

    public static native String getControllerModelStatus();

    public static native float[] getHoveredHit();

    public static native float[] getImuDebug();

    public static native int getTrackingState();

    public static native float[] getWindowHoveredHit(int i);

    public static native int getWindowTexture(int i);

    public static native float[] handleControllerButton(int i, boolean z);

    public static native boolean initSurface(Surface surface, int i, int i2);

    public static native String load6DofRuntime(String str);

    public static native boolean loadControllerMesh(int i, int i2, byte[] bArr);

    public static native boolean loadControllerTexture(int i, int i2, int i3, byte[] bArr);

    public static native void notifyPointerActivity();

    public static native void push6DofImu(long j, double d, float f, float f2, float f3, float f4, float f5, float f6);

    public static native boolean push6DofStereo(long j, int i, byte[] bArr, byte[] bArr2);

    public static native void recenter();

    public static native void releaseSurface();

    public static native void renderFrame(float f);

    public static native void resetImuToForward();

    public static native void resetWindowScales();

    public static native void setCinemaLockConfig(int i, boolean z, float f);

    public static native boolean setControllerGrab(int i, boolean z);

    public static native void setControllerModelPreview(boolean z, boolean z2);

    public static native void setControllerModelTransform(int i, boolean z, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12);

    public static native void setControllerStick(int i, float f, float f2);

    public static native void setHudButtonRects(float[] fArr);

    public static native void setInteractionTraceEnabled(boolean z);

    public static native void setOptics(float f, boolean z, float f2, float f3, boolean z2);

    public static native void setPointerAngles(float f, float f2);

    public static native void setPointerOptions(boolean z, boolean z2, boolean z3, float f);

    public static native void setSharpness(float f);

    public static native void setStabilization(boolean z);

    public static native void setTrackingOptions(boolean z, boolean z2);

    public static native void setWindowTexMatrix(int i, float[] fArr, boolean z);

    public static native void setWindowTexSize(int i, int i2, int i3);

    public static native void setWindowUvCrop(int i, float f, float f2, float f3, float f4);

    public static native boolean start6DofSlam(byte[] bArr);

    public static native void stop6Dof();

    static {
        System.loadLibrary("pulsar_home");
    }
}

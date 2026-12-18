package dev.pulsar.home;

import android.content.Context;
import android.content.SharedPreferences;
/* loaded from: classes.dex */
public final class HomePrefs {
    public static final float DEF_CENTER_SHIFT = 0.0f;
    public static final float DEF_CINEMA_DIM = 1.0f;
    public static final int DEF_CINEMA_LOCK_MODE = 0;
    public static final String DEF_CINEMA_URL = "";
    public static final boolean DEF_DISTORTION = true;
    public static final boolean DEF_FORCE_PORTRAIT = false;
    public static final boolean DEF_GAZE_MODE = false;
    public static final boolean DEF_HZ90 = true;
    public static final float DEF_IPD_MM = 64.0f;
    public static final String DEF_PC_HOST = "192.168.1.100";
    public static final int DEF_PC_PORT = 19090;
    public static final boolean DEF_PHONE_CROP_169 = true;
    public static final boolean DEF_PHONE_SWAP_EYES = false;
    public static final float DEF_PREDICT_LEAD_MS = 20.0f;
    public static final boolean DEF_REQUIRE_PULSAR = false;
    public static final boolean DEF_ROLL_LOCK = true;
    public static final float DEF_SCREEN_CURVE = 0.35f;
    public static final float DEF_SCREEN_DIST = 2.4f;
    public static final boolean DEF_SCREEN_INTERACT = false;
    public static final float DEF_SCREEN_PITCH = 0.0f;
    public static final float DEF_SCREEN_WIDTH = 2.4f;
    public static final float DEF_SHARPNESS = 0.65f;
    public static final boolean DEF_STABILIZATION = true;
    public static final int DEF_STEREO_MODE = 1;
    public static final boolean DEF_SWAP_EYES = false;
    private static final String PREF_NAME = "pulsar_home_prefs";
    public float ipdMm = 64.0f;
    public float manualCenterShift = 0.0f;
    public float sharpness = 0.65f;
    public boolean enableDistortion = true;
    public boolean stabilization = true;
    public float cinemaDim = 1.0f;
    public float screenDistance = 2.4f;
    public float screenWidth = 2.4f;
    public float screenCurvature = 0.35f;
    public float screenPitchDeg = 0.0f;
    public int cinemaLockMode = 0;
    public boolean rollLock = true;
    public float predictLeadMs = 20.0f;
    public boolean forcePortrait = false;
    public boolean phoneCrop169 = true;
    public boolean phoneSwapEyes = false;
    public int cinemaStereoMode = 1;
    public boolean cinemaSwapEyes = false;
    public boolean requirePulsar = false;
    public boolean gazeMode = false;
    public boolean screenInteract = false;
    public boolean hz90Preferred = true;
    public String savedPcHost = DEF_PC_HOST;
    public int savedPcPort = DEF_PC_PORT;
    public String savedCinemaUrl = DEF_CINEMA_URL;

    public static HomePrefs load(Context context) {
        HomePrefs homePrefs = new HomePrefs();
        if (context == null) {
            return homePrefs;
        }
        SharedPreferences sharedPreferences = context.getApplicationContext().getSharedPreferences(PREF_NAME, 0);
        homePrefs.ipdMm = clamp(sharedPreferences.getFloat("ipdMm", 64.0f), 55.0f, 80.0f);
        homePrefs.manualCenterShift = clamp(sharedPreferences.getFloat("manualCenterShift", 0.0f), -0.15f, 0.15f);
        homePrefs.sharpness = clamp(sharedPreferences.getFloat("sharpness", 0.65f), 0.0f, 1.0f);
        homePrefs.enableDistortion = sharedPreferences.getBoolean("enableDistortion", true);
        homePrefs.stabilization = sharedPreferences.getBoolean("stabilization", true);
        homePrefs.cinemaDim = clamp(sharedPreferences.getFloat("cinemaDim", 1.0f), 0.08f, 1.0f);
        homePrefs.screenDistance = clamp(sharedPreferences.getFloat("screenDistance", 2.4f), 1.2f, 5.0f);
        homePrefs.screenWidth = clamp(sharedPreferences.getFloat("screenWidth", 2.4f), 1.2f, 4.5f);
        homePrefs.screenCurvature = clamp(sharedPreferences.getFloat("screenCurvature", 0.35f), 0.0f, 0.8f);
        homePrefs.screenPitchDeg = clamp(sharedPreferences.getFloat("screenPitchDeg", 0.0f), -15.0f, 75.0f);
        homePrefs.cinemaLockMode = Math.max(0, Math.min(2, sharedPreferences.getInt("cinemaLockMode", sharedPreferences.getBoolean("followHead", false) ? 1 : 0)));
        homePrefs.rollLock = sharedPreferences.getBoolean("rollLock", true);
        homePrefs.predictLeadMs = clamp(sharedPreferences.getFloat("predictLeadMs", 20.0f), 0.0f, 32.0f);
        homePrefs.forcePortrait = sharedPreferences.getBoolean("forcePortrait", false);
        homePrefs.phoneCrop169 = sharedPreferences.getBoolean("phoneCrop169", true);
        homePrefs.phoneSwapEyes = sharedPreferences.getBoolean("phoneSwapEyes", false);
        homePrefs.cinemaStereoMode = sharedPreferences.getInt("cinemaStereoMode", 1);
        homePrefs.cinemaSwapEyes = sharedPreferences.getBoolean("cinemaSwapEyes", false);
        homePrefs.requirePulsar = sharedPreferences.getBoolean("requirePulsar", false);
        homePrefs.gazeMode = sharedPreferences.getBoolean("gazeMode", false);
        homePrefs.screenInteract = sharedPreferences.getBoolean("screenInteract", false);
        homePrefs.hz90Preferred = sharedPreferences.getBoolean("hz90Preferred", true);
        homePrefs.savedPcHost = sharedPreferences.getString("savedPcHost", DEF_PC_HOST);
        homePrefs.savedPcPort = sharedPreferences.getInt("savedPcPort", DEF_PC_PORT);
        homePrefs.savedCinemaUrl = sharedPreferences.getString("savedCinemaUrl", DEF_CINEMA_URL);
        return homePrefs;
    }

    public static void saveFromService(Context context, VrHostService vrHostService) {
        if (context == null || vrHostService == null) {
            return;
        }
        context.getApplicationContext().getSharedPreferences(PREF_NAME, 0).edit().putFloat("ipdMm", vrHostService.ipdMm).putFloat("manualCenterShift", vrHostService.manualCenterShift).putFloat("sharpness", vrHostService.sharpness).putBoolean("enableDistortion", vrHostService.enableDistortion).putBoolean("stabilization", vrHostService.stabilizationEnabled).putFloat("cinemaDim", vrHostService.cinemaDim).putFloat("screenDistance", vrHostService.screenDistance).putFloat("screenWidth", vrHostService.screenWidth).putFloat("screenCurvature", vrHostService.screenCurvature).putFloat("screenPitchDeg", vrHostService.screenPitchDeg).putInt("cinemaLockMode", vrHostService.cinemaLockMode).putBoolean("rollLock", vrHostService.rollLock).putFloat("predictLeadMs", vrHostService.predictLeadMs).putBoolean("forcePortrait", vrHostService.forcePortrait).putBoolean("phoneCrop169", vrHostService.phoneCrop169).putBoolean("phoneSwapEyes", vrHostService.phoneSwapEyes).putInt("cinemaStereoMode", vrHostService.cinemaStereoMode).putBoolean("cinemaSwapEyes", vrHostService.cinemaSwapEyes).putBoolean("requirePulsar", vrHostService.requirePulsar).putBoolean("gazeMode", vrHostService.gazeMode).putBoolean("screenInteract", vrHostService.screenInteract).putBoolean("hz90Preferred", vrHostService.hz90Preferred).putString("savedPcHost", vrHostService.savedPcHost).putInt("savedPcPort", vrHostService.savedPcPort).putString("savedCinemaUrl", vrHostService.savedCinemaUrl).apply();
    }

    public static void applyToService(HomePrefs homePrefs, VrHostService vrHostService) {
        if (homePrefs == null || vrHostService == null) {
            return;
        }
        vrHostService.ipdMm = homePrefs.ipdMm;
        vrHostService.manualCenterShift = homePrefs.manualCenterShift;
        vrHostService.sharpness = homePrefs.sharpness;
        vrHostService.enableDistortion = homePrefs.enableDistortion;
        vrHostService.stabilizationEnabled = homePrefs.stabilization;
        vrHostService.cinemaDim = homePrefs.cinemaDim;
        vrHostService.screenDistance = homePrefs.screenDistance;
        vrHostService.screenWidth = homePrefs.screenWidth;
        vrHostService.screenCurvature = homePrefs.screenCurvature;
        vrHostService.screenPitchDeg = homePrefs.screenPitchDeg;
        vrHostService.cinemaLockMode = homePrefs.cinemaLockMode;
        vrHostService.rollLock = homePrefs.rollLock;
        vrHostService.predictLeadMs = homePrefs.predictLeadMs;
        vrHostService.forcePortrait = homePrefs.forcePortrait;
        vrHostService.phoneCrop169 = homePrefs.phoneCrop169;
        vrHostService.phoneSwapEyes = homePrefs.phoneSwapEyes;
        vrHostService.cinemaStereoMode = homePrefs.cinemaStereoMode;
        vrHostService.cinemaSwapEyes = homePrefs.cinemaSwapEyes;
        vrHostService.requirePulsar = homePrefs.requirePulsar;
        vrHostService.gazeMode = homePrefs.gazeMode;
        vrHostService.screenInteract = homePrefs.screenInteract;
        vrHostService.hz90Preferred = homePrefs.hz90Preferred;
        vrHostService.savedPcHost = homePrefs.savedPcHost;
        vrHostService.savedPcPort = homePrefs.savedPcPort;
        vrHostService.savedCinemaUrl = homePrefs.savedCinemaUrl;
    }

    public static HomePrefs resetSpatialAndOptics(Context context, VrHostService vrHostService) {
        HomePrefs homePrefs = new HomePrefs();
        if (vrHostService != null) {
            vrHostService.ipdMm = 64.0f;
            vrHostService.manualCenterShift = 0.0f;
            vrHostService.sharpness = 0.65f;
            vrHostService.enableDistortion = true;
            vrHostService.stabilizationEnabled = true;
            vrHostService.cinemaDim = 1.0f;
            vrHostService.screenDistance = 2.4f;
            vrHostService.screenWidth = 2.4f;
            vrHostService.screenCurvature = 0.35f;
            vrHostService.screenPitchDeg = 0.0f;
            vrHostService.cinemaLockMode = 0;
            vrHostService.rollLock = true;
            vrHostService.predictLeadMs = 20.0f;
            vrHostService.screenInteract = false;
            saveFromService(context, vrHostService);
            return load(context);
        }
        if (context != null) {
            context.getApplicationContext().getSharedPreferences(PREF_NAME, 0).edit().putFloat("ipdMm", 64.0f).putFloat("manualCenterShift", 0.0f).putFloat("sharpness", 0.65f).putBoolean("enableDistortion", true).putBoolean("stabilization", true).putFloat("cinemaDim", 1.0f).putFloat("screenDistance", 2.4f).putFloat("screenWidth", 2.4f).putFloat("screenCurvature", 0.35f).putFloat("screenPitchDeg", 0.0f).putInt("cinemaLockMode", 0).putBoolean("rollLock", true).putFloat("predictLeadMs", 20.0f).putBoolean("screenInteract", false).apply();
        }
        return homePrefs;
    }

    private static float clamp(float f, float f2, float f3) {
        return Math.max(f2, Math.min(f3, f));
    }
}

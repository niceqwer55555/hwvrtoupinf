package dev.pulsar.home;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.media.TimedText;
import android.net.Uri;
import android.util.Log;
import android.view.Surface;
import dev.pulsar.home.CinemaPlayer;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/* loaded from: classes.dex */
public final class CinemaPlayer {
    private static final String RESUME_PREFS = "pulsar_cinema_resume";
    private static final Pattern SRT_TIME_RE = Pattern.compile("(\\d{1,2}):(\\d{2}):(\\d{2})[,.](\\d{1,3})\\s*-->\\s*(\\d{1,2}):(\\d{2}):(\\d{2})[,.](\\d{1,3})");
    private static final String TAG = "PulsarCinema";
    private final Context ctx;
    private MediaPlayer player;
    private volatile boolean prepared;
    private int videoW = 1920;
    private int videoH = 1080;
    private volatile int cachedDurationMs = 0;
    private String currentMediaKey = null;
    private long lastResumeSaveMs = 0;
    private final List<AudioTrackEntry> audioTracks = new ArrayList();
    private int currentAudioPos = 0;
    private final List<SubCue> externalSubs = new ArrayList();
    private volatile String embeddedSubText = HomePrefs.DEF_CINEMA_URL;
    private volatile boolean subtitlesEnabled = true;

    /* loaded from: classes.dex */
    public interface Callback {
        void onState(String str);

        void onVideoAspect(float f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class AudioTrackEntry {
        final String label;
        final int trackIndex;

        AudioTrackEntry(int i, String str) {
            this.trackIndex = i;
            this.label = str;
        }
    }

    /* loaded from: classes.dex */
    private static final class SubCue implements Comparable<SubCue> {
        final int endMs;
        final int startMs;
        final String text;

        SubCue(int i, int i2, String str) {
            this.startMs = i;
            this.endMs = i2;
            this.text = str;
        }

        @Override // java.lang.Comparable
        public int compareTo(SubCue subCue) {
            return Integer.compare(this.startMs, subCue.startMs);
        }
    }

    public CinemaPlayer(Context context) {
        this.ctx = context.getApplicationContext();
    }

    public static int detectStereoModeFromName(String str) {
        if (str == null || str.isEmpty()) {
            return -1;
        }
        String lowerCase = str.toLowerCase(Locale.ROOT);
        boolean z = false;
        boolean z2 = lowerCase.contains("vr360") || lowerCase.contains("360°") || lowerCase.contains("360度") || lowerCase.contains("_360") || lowerCase.contains(".360.");
        if (lowerCase.contains("half-ou") || lowerCase.contains("half_ou") || lowerCase.contains("hou") || lowerCase.contains("full-ou") || lowerCase.contains("full_ou") || lowerCase.contains("fou") || lowerCase.contains("上下") || lowerCase.contains("_ou") || lowerCase.contains(".ou.") || lowerCase.contains("_tb") || lowerCase.contains(".tb.") || lowerCase.contains("tab") || lowerCase.contains("over-under")) {
            z = true;
        }
        if (z2) {
            return (z || lowerCase.contains("3d")) ? 7 : 6;
        } else if (lowerCase.contains("vr180") || lowerCase.contains("180°") || lowerCase.contains("180度") || lowerCase.contains("_180x180") || lowerCase.contains("180_sbs")) {
            return 5;
        } else {
            if (lowerCase.contains("full-sbs") || lowerCase.contains("full_sbs") || lowerCase.contains("full sbs") || lowerCase.contains("fsbs") || lowerCase.contains("左右全宽") || lowerCase.contains("全宽")) {
                return 2;
            }
            if (lowerCase.contains("half-sbs") || lowerCase.contains("half_sbs") || lowerCase.contains("hsbs") || lowerCase.contains("左右半宽") || lowerCase.contains("半宽") || lowerCase.contains("左右") || lowerCase.contains(".sbs") || lowerCase.contains("_sbs") || lowerCase.contains("sxs")) {
                return 1;
            }
            if (lowerCase.contains("full-ou") || lowerCase.contains("full_ou") || lowerCase.contains("fou") || lowerCase.contains("上下全高") || lowerCase.contains("全高")) {
                return 4;
            }
            if (!z) {
                return -1;
            }
            return 3;
        }
    }

    public static String formatTimeMs(int i) {
        if (i <= 0) {
            return "00:00";
        }
        int i2 = i / 1000;
        int i3 = i2 / 3600;
        int i4 = (i2 % 3600) / 60;
        int i5 = i2 % 60;
        return i3 > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", Integer.valueOf(i3), Integer.valueOf(i4), Integer.valueOf(i5)) : String.format(Locale.ROOT, "%02d:%02d", Integer.valueOf(i4), Integer.valueOf(i5));
    }

    public synchronized void open(Uri uri, Surface surface, int i, Callback callback) {
        if (uri == null || surface == null) {
            return;
        }
        openInternal(uri, null, uri.toString(), surface, i, callback);
    }

    public synchronized void openUrl(String str, Surface surface, int i, Callback callback) {
        if (str != null) {
            if (!str.trim().isEmpty() && surface != null) {
                String trim = str.trim();
                openInternal(null, trim, trim, surface, i, callback);
            }
        }
    }

    private void openInternal(Uri uri, String str, String str2, Surface surface, final int i, final Callback callback) {
        stop();
        this.currentMediaKey = str2;
        this.embeddedSubText = HomePrefs.DEF_CINEMA_URL;
        this.audioTracks.clear();
        this.currentAudioPos = 0;
        try {
            this.player = new MediaPlayer();
            this.player.setSurface(surface);
            if (uri != null) {
                this.player.setDataSource(this.ctx, uri);
            } else {
                this.player.setDataSource(str);
            }
            this.player.setLooping(true);
            this.player.setOnVideoSizeChangedListener(new MediaPlayer.OnVideoSizeChangedListener() { // from class: dev.pulsar.home.CinemaPlayer$$ExternalSyntheticLambda0
                @Override // android.media.MediaPlayer.OnVideoSizeChangedListener
                public final void onVideoSizeChanged(MediaPlayer mediaPlayer, int i2, int i3) {
                    CinemaPlayer.this.m0lambda$openInternal$0$devpulsarhomeCinemaPlayer(callback, i, mediaPlayer, i2, i3);
                }
            });
            this.player.setOnTimedTextListener(new MediaPlayer.OnTimedTextListener() { // from class: dev.pulsar.home.CinemaPlayer$$ExternalSyntheticLambda1
                @Override // android.media.MediaPlayer.OnTimedTextListener
                public final void onTimedText(MediaPlayer mediaPlayer, TimedText timedText) {
                    CinemaPlayer.this.m1lambda$openInternal$1$devpulsarhomeCinemaPlayer(mediaPlayer, timedText);
                }
            });
            this.player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: dev.pulsar.home.CinemaPlayer$$ExternalSyntheticLambda2
                @Override // android.media.MediaPlayer.OnPreparedListener
                public final void onPrepared(MediaPlayer mediaPlayer) {
                    CinemaPlayer.this.m2lambda$openInternal$2$devpulsarhomeCinemaPlayer(callback, mediaPlayer);
                }
            });
            this.player.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: dev.pulsar.home.CinemaPlayer$$ExternalSyntheticLambda3
                @Override // android.media.MediaPlayer.OnErrorListener
                public final boolean onError(MediaPlayer mediaPlayer, int i2, int i3) {
                    return CinemaPlayer.lambda$openInternal$3(callback, mediaPlayer, i2, i3);
                }
            });
            this.player.prepareAsync();
            if (callback != null) {
                callback.onState("正在加载视频...");
            }
        } catch (Exception e) {
            Log.e(TAG, "open failed", e);
            if (callback != null) {
                callback.onState("打开视频失败: " + e.getMessage());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$openInternal$0$dev-pulsar-home-CinemaPlayer  reason: not valid java name */
    public /* synthetic */ void m0lambda$openInternal$0$devpulsarhomeCinemaPlayer(Callback callback, int i, MediaPlayer mediaPlayer, int i2, int i3) {
        if (i2 > 0 && i3 > 0) {
            this.videoW = i2;
            this.videoH = i3;
            if (callback != null) {
                callback.onVideoAspect(computeAspect(i2, i3, i));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$openInternal$1$dev-pulsar-home-CinemaPlayer  reason: not valid java name */
    public /* synthetic */ void m1lambda$openInternal$1$devpulsarhomeCinemaPlayer(MediaPlayer mediaPlayer, TimedText timedText) {
        this.embeddedSubText = (timedText == null || timedText.getText() == null) ? HomePrefs.DEF_CINEMA_URL : timedText.getText().trim();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$openInternal$2$dev-pulsar-home-CinemaPlayer  reason: not valid java name */
    public /* synthetic */ void m2lambda$openInternal$2$devpulsarhomeCinemaPlayer(Callback callback, MediaPlayer mediaPlayer) {
        synchronized (this) {
            this.prepared = true;
            this.cachedDurationMs = Math.max(0, mediaPlayer.getDuration());
            scanTracksLocked(mediaPlayer);
            int loadResumePosition = loadResumePosition(this.currentMediaKey);
            String str = HomePrefs.DEF_CINEMA_URL;
            if (loadResumePosition > 10000 && this.cachedDurationMs > 30000 && loadResumePosition < ((int) (this.cachedDurationMs * 0.95f))) {
                try {
                    mediaPlayer.seekTo(loadResumePosition);
                    str = " · 从 " + formatTimeMs(loadResumePosition) + " 续播";
                } catch (Throwable th) {
                }
            }
            mediaPlayer.start();
            if (callback != null) {
                callback.onState("3D 影院播放中 (" + this.videoW + "x" + this.videoH + (this.audioTracks.size() > 1 ? " · " + this.audioTracks.size() + "音轨" : HomePrefs.DEF_CINEMA_URL) + str + ")");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$openInternal$3(Callback callback, MediaPlayer mediaPlayer, int i, int i2) {
        Log.e(TAG, "MediaPlayer error " + i + "/" + i2);
        if (callback != null) {
            callback.onState("视频解码错误: " + i + "/" + i2 + "（建议转码 H.264/HEVC+AAC）");
            return true;
        }
        return true;
    }

    private void scanTracksLocked(MediaPlayer mediaPlayer) {
        int i;
        this.audioTracks.clear();
        this.currentAudioPos = 0;
        try {
            MediaPlayer.TrackInfo[] trackInfo = mediaPlayer.getTrackInfo();
            if (trackInfo == null) {
                return;
            }
            int i2 = -1;
            try {
                i = mediaPlayer.getSelectedTrack(2);
            } catch (Throwable th) {
                i = -1;
            }
            for (int i3 = 0; i3 < trackInfo.length; i3++) {
                int trackType = trackInfo[i3].getTrackType();
                if (trackType == 2) {
                    String language = trackInfo[i3].getLanguage();
                    if (language == null || language.isEmpty() || "und".equalsIgnoreCase(language)) {
                        language = "音轨" + (this.audioTracks.size() + 1);
                    }
                    if (i3 == i) {
                        this.currentAudioPos = this.audioTracks.size();
                    }
                    this.audioTracks.add(new AudioTrackEntry(i3, language));
                } else if (trackType == 3 && i2 < 0) {
                    i2 = i3;
                }
            }
            if (i2 >= 0) {
                try {
                    mediaPlayer.selectTrack(i2);
                } catch (Throwable th2) {
                }
            }
        } catch (Throwable th3) {
            Log.w(TAG, "scanTracks skipped: " + th3.getMessage());
        }
    }

    public synchronized String cycleAudioTrack() {
        if (this.player != null && this.prepared && !this.audioTracks.isEmpty()) {
            if (this.audioTracks.size() == 1) {
                return "仅 1 条音轨 (" + this.audioTracks.get(0).label + ")";
            }
            this.currentAudioPos = (this.currentAudioPos + 1) % this.audioTracks.size();
            AudioTrackEntry audioTrackEntry = this.audioTracks.get(this.currentAudioPos);
            this.player.selectTrack(audioTrackEntry.trackIndex);
            return String.format(Locale.ROOT, "已切换音轨 %d/%d (%s)", Integer.valueOf(this.currentAudioPos + 1), Integer.valueOf(this.audioTracks.size()), audioTrackEntry.label);
        }
        return "当前视频无额外可切音轨";
    }

    public synchronized String getAudioTrackSummary() {
        if (this.audioTracks.isEmpty()) {
            return "默认音轨";
        }
        return (this.currentAudioPos + 1) + "/" + this.audioTracks.size() + " " + this.audioTracks.get(Math.min(this.currentAudioPos, this.audioTracks.size() - 1)).label;
    }

    public synchronized int loadExternalSrt(Uri uri) throws Exception {
        ArrayList arrayList;
        arrayList = new ArrayList();
        InputStream openInputStream = this.ctx.getContentResolver().openInputStream(uri);
        if (openInputStream == null) {
            throw new IllegalStateException("无法读取字幕文件");
        }
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(openInputStream, StandardCharsets.UTF_8));
        while (true) {
            String readLine = bufferedReader.readLine();
            if (readLine == null) {
                break;
            }
            Matcher matcher = SRT_TIME_RE.matcher(readLine);
            if (matcher.find()) {
                int ms = toMs(matcher.group(1), matcher.group(2), matcher.group(3), matcher.group(4));
                int ms2 = toMs(matcher.group(5), matcher.group(6), matcher.group(7), matcher.group(8));
                StringBuilder sb = new StringBuilder();
                while (true) {
                    String readLine2 = bufferedReader.readLine();
                    if (readLine2 == null || readLine2.trim().isEmpty()) {
                        break;
                    }
                    String trim = readLine2.replaceAll("<[^>]+>", HomePrefs.DEF_CINEMA_URL).trim();
                    if (!trim.isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append('\n');
                        }
                        sb.append(trim);
                    }
                }
                if (sb.length() > 0 && ms2 > ms) {
                    arrayList.add(new SubCue(ms, ms2, sb.toString()));
                }
            }
        }
        if (openInputStream != null) {
            openInputStream.close();
        }
        Collections.sort(arrayList);
        this.externalSubs.clear();
        this.externalSubs.addAll(arrayList);
        this.subtitlesEnabled = true;
        return arrayList.size();
    }

    private static int toMs(String str, String str2, String str3, String str4) {
        StringBuilder append;
        String str5;
        int parseInt = Integer.parseInt(str);
        int parseInt2 = Integer.parseInt(str2);
        int parseInt3 = Integer.parseInt(str3);
        if (str4.length() != 1) {
            if (str4.length() == 2) {
                append = new StringBuilder().append(str4);
                str5 = "0";
            }
            return (((parseInt * 3600) + (parseInt2 * 60) + parseInt3) * 1000) + Integer.parseInt(str4);
        }
        append = new StringBuilder().append(str4);
        str5 = "00";
        str4 = append.append(str5).toString();
        return (((parseInt * 3600) + (parseInt2 * 60) + parseInt3) * 1000) + Integer.parseInt(str4);
    }

    public synchronized boolean toggleSubtitles() {
        this.subtitlesEnabled = !this.subtitlesEnabled;
        return this.subtitlesEnabled;
    }

    public boolean isSubtitlesEnabled() {
        return this.subtitlesEnabled;
    }

    public synchronized int getExternalSubtitleCount() {
        return this.externalSubs.size();
    }

    public synchronized String getCurrentSubtitleText() {
        if (this.subtitlesEnabled && this.player != null && this.prepared) {
            if (!this.externalSubs.isEmpty()) {
                int positionMsLocked = getPositionMsLocked();
                int size = this.externalSubs.size() - 1;
                int i = 0;
                int i2 = -1;
                while (i <= size) {
                    int i3 = (i + size) >>> 1;
                    if (this.externalSubs.get(i3).startMs <= positionMsLocked) {
                        i = i3 + 1;
                        i2 = i3;
                    } else {
                        size = i3 - 1;
                    }
                }
                if (i2 >= 0) {
                    SubCue subCue = this.externalSubs.get(i2);
                    if (positionMsLocked >= subCue.startMs && positionMsLocked <= subCue.endMs) {
                        return subCue.text;
                    }
                }
                return HomePrefs.DEF_CINEMA_URL;
            }
            return this.embeddedSubText;
        }
        return HomePrefs.DEF_CINEMA_URL;
    }

    public float computeAspect(int i, int i2, int i3) {
        float f = i2 > 0 ? i / i2 : 1.7777778f;
        return i3 == 2 ? f * 0.5f : i3 == 4 ? f * 2.0f : Math.max(0.5f, Math.min(3.0f, f));
    }

    public float currentAspect(int i) {
        return computeAspect(this.videoW, this.videoH, i);
    }

    public int getVideoWidth() {
        return this.videoW;
    }

    public int getVideoHeight() {
        return this.videoH;
    }

    private int getPositionMsLocked() {
        if (this.player == null || !this.prepared) {
            return 0;
        }
        try {
            return Math.max(0, this.player.getCurrentPosition());
        } catch (Throwable th) {
            return 0;
        }
    }

    public synchronized int getPositionMs() {
        int positionMsLocked;
        positionMsLocked = getPositionMsLocked();
        long currentTimeMillis = System.currentTimeMillis();
        if (this.prepared && this.currentMediaKey != null && currentTimeMillis - this.lastResumeSaveMs > 5000) {
            this.lastResumeSaveMs = currentTimeMillis;
            saveResumePosition(this.currentMediaKey, positionMsLocked, this.cachedDurationMs);
        }
        return positionMsLocked;
    }

    public int getDurationMs() {
        return this.cachedDurationMs;
    }

    public synchronized boolean togglePlayPause() {
        if (this.player != null && this.prepared) {
            if (this.player.isPlaying()) {
                saveResumePosition(this.currentMediaKey, getPositionMsLocked(), this.cachedDurationMs);
                this.player.pause();
                return false;
            }
            this.player.start();
            return true;
        }
        return false;
    }

    public synchronized void seekDeltaMs(int i) {
        if (this.player != null && this.prepared) {
            this.player.seekTo(Math.max(0, Math.min(Math.max(this.cachedDurationMs, this.player.getDuration()), getPositionMsLocked() + i)));
        }
    }

    public synchronized int seekToFraction(float f) {
        if (this.player != null && this.prepared) {
            int max = Math.max(this.cachedDurationMs, this.player.getDuration());
            if (max <= 0) {
                return 0;
            }
            int round = Math.round(max * Math.max(0.0f, Math.min(1.0f, f)));
            this.player.seekTo(round);
            return round;
        }
        return 0;
    }

    public synchronized boolean isPlaying() {
        boolean z = false;
        if (this.player != null && this.prepared) {
            z = this.player.isPlaying();
        }
        return z;
    }

    public synchronized void stop() {
        if (this.prepared && this.currentMediaKey != null) {
            saveResumePosition(this.currentMediaKey, getPositionMsLocked(), this.cachedDurationMs);
        }
        this.prepared = false;
        this.cachedDurationMs = 0;
        this.embeddedSubText = HomePrefs.DEF_CINEMA_URL;
        this.audioTracks.clear();
        this.currentAudioPos = 0;
        if (this.player != null) {
            try {
                this.player.stop();
            } catch (Exception e) {
            }
            try {
                this.player.release();
            } catch (Exception e2) {
            }
            this.player = null;
        }
    }

    private void saveResumePosition(String str, int i, int i2) {
        if (str == null || str.isEmpty()) {
            return;
        }
        SharedPreferences sharedPreferences = this.ctx.getSharedPreferences(RESUME_PREFS, 0);
        if (i2 > 30000 && i > ((int) (i2 * 0.95f))) {
            sharedPreferences.edit().remove(str).apply();
        } else if (i > 5000) {
            sharedPreferences.edit().putInt(str, i).apply();
        }
    }

    private int loadResumePosition(String str) {
        if (str == null || str.isEmpty()) {
            return 0;
        }
        return this.ctx.getSharedPreferences(RESUME_PREFS, 0).getInt(str, 0);
    }
}

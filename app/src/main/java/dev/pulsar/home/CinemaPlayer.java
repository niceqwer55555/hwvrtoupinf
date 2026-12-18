package dev.pulsar.home;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.Log;
import android.view.Surface;
import dev.pulsar.home.CinemaPlayer;
/* loaded from: classes.dex */
public final class CinemaPlayer {
    private static final String TAG = "PulsarCinema";
    private final Context ctx;
    private MediaPlayer player;
    private volatile boolean prepared;
    private int videoW = 1920;
    private int videoH = VrHudOverlay.BUF_H;

    /* loaded from: classes.dex */
    public interface Callback {
        void onState(String str);

        void onVideoAspect(float f);
    }

    public CinemaPlayer(Context context) {
        this.ctx = context.getApplicationContext();
    }

    public synchronized void open(Uri uri, Surface surface, final int i, final Callback callback) {
        stop();
        if (uri == null || surface == null) {
            return;
        }
        try {
            this.player = new MediaPlayer();
            this.player.setSurface(surface);
            this.player.setDataSource(this.ctx, uri);
            this.player.setLooping(true);
            this.player.setOnVideoSizeChangedListener(new MediaPlayer.OnVideoSizeChangedListener() { // from class: dev.pulsar.home.CinemaPlayer$$ExternalSyntheticLambda0
                @Override // android.media.MediaPlayer.OnVideoSizeChangedListener
                public final void onVideoSizeChanged(MediaPlayer mediaPlayer, int i2, int i3) {
                    CinemaPlayer.this.m0lambda$open$0$devpulsarhomeCinemaPlayer(callback, i, mediaPlayer, i2, i3);
                }
            });
            this.player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: dev.pulsar.home.CinemaPlayer$$ExternalSyntheticLambda1
                @Override // android.media.MediaPlayer.OnPreparedListener
                public final void onPrepared(MediaPlayer mediaPlayer) {
                    CinemaPlayer.this.m1lambda$open$1$devpulsarhomeCinemaPlayer(callback, mediaPlayer);
                }
            });
            this.player.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: dev.pulsar.home.CinemaPlayer$$ExternalSyntheticLambda2
                @Override // android.media.MediaPlayer.OnErrorListener
                public final boolean onError(MediaPlayer mediaPlayer, int i2, int i3) {
                    return CinemaPlayer.lambda$open$2(CinemaPlayer.Callback.this, mediaPlayer, i2, i3);
                }
            });
            this.player.prepareAsync();
        } catch (Exception e) {
            Log.e(TAG, "open failed", e);
            if (callback != null) {
                callback.onState("打开视频失败: " + e.getMessage());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$open$0$dev-pulsar-home-CinemaPlayer  reason: not valid java name */
    public /* synthetic */ void m0lambda$open$0$devpulsarhomeCinemaPlayer(Callback callback, int i, MediaPlayer mediaPlayer, int i2, int i3) {
        if (i2 > 0 && i3 > 0) {
            this.videoW = i2;
            this.videoH = i3;
            if (callback != null) {
                callback.onVideoAspect(computeAspect(i2, i3, i));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$open$1$dev-pulsar-home-CinemaPlayer  reason: not valid java name */
    public /* synthetic */ void m1lambda$open$1$devpulsarhomeCinemaPlayer(Callback callback, MediaPlayer mediaPlayer) {
        this.prepared = true;
        mediaPlayer.start();
        if (callback != null) {
            callback.onState("3D 影院播放中 (" + this.videoW + "x" + this.videoH + ")");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$open$2(Callback callback, MediaPlayer mediaPlayer, int i, int i2) {
        Log.e(TAG, "MediaPlayer error " + i + "/" + i2);
        if (callback != null) {
            callback.onState("视频解码错误: " + i + "/" + i2);
            return true;
        }
        return true;
    }

    public float computeAspect(int i, int i2, int i3) {
        float f = i2 > 0 ? i / i2 : 1.7777778f;
        return i3 == 2 ? f * 0.5f : i3 == 4 ? f * 2.0f : Math.max(0.5f, Math.min(3.0f, f));
    }

    public float currentAspect(int i) {
        return computeAspect(this.videoW, this.videoH, i);
    }

    public synchronized boolean togglePlayPause() {
        if (this.player != null && this.prepared) {
            if (this.player.isPlaying()) {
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
            this.player.seekTo(Math.max(0, Math.min(this.player.getDuration(), this.player.getCurrentPosition() + i)));
        }
    }

    public synchronized boolean isPlaying() {
        boolean z;
        if (this.player != null && this.prepared) {
            z = this.player.isPlaying();
        }
        return z;
    }

    public synchronized void stop() {
        this.prepared = false;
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
}

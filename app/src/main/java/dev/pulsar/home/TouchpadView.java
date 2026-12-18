package dev.pulsar.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
/* loaded from: classes.dex */
public final class TouchpadView extends View {
    private static final long TAP_MAX_MS = 280;
    private static final float TAP_SLOP_PX = 24.0f;
    private int activePointerId;
    private final Paint bgPaint;
    private final Paint borderPaint;
    private final Paint dotPaint;
    private long downTime;
    private float downX;
    private float downY;
    private float lastX;
    private float lastY;
    private final Listener listener;
    private boolean moved;
    private final RectF rect;
    private boolean tapCancelled;
    private final Paint textPaint;
    private float totalPathPx;
    private boolean touching;

    /* loaded from: classes.dex */
    public interface Listener {
        void onAimDelta(float f, float f2);

        void onTap();
    }

    public TouchpadView(Context context, Listener listener) {
        super(context);
        this.bgPaint = new Paint(1);
        this.borderPaint = new Paint(1);
        this.textPaint = new Paint(1);
        this.dotPaint = new Paint(1);
        this.rect = new RectF();
        this.activePointerId = -1;
        this.listener = listener;
        this.bgPaint.setColor(-15722458);
        this.borderPaint.setStyle(Paint.Style.STROKE);
        this.borderPaint.setStrokeWidth(3.0f);
        this.borderPaint.setColor(-13872536);
        this.textPaint.setColor(-9466458);
        this.textPaint.setTextSize(34.0f);
        this.textPaint.setTextAlign(Paint.Align.CENTER);
        this.dotPaint.setColor(-11605806);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        this.rect.set(6.0f, 6.0f, getWidth() - 6, getHeight() - 6);
        canvas.drawRoundRect(this.rect, 28.0f, 28.0f, this.bgPaint);
        canvas.drawRoundRect(this.rect, 28.0f, 28.0f, this.borderPaint);
        canvas.drawText("滑动瞄准射线 · 轻点确认点击", getWidth() * 0.5f, getHeight() * 0.5f, this.textPaint);
        if (this.touching) {
            canvas.drawCircle(this.lastX, this.lastY, 26.0f, this.dotPaint);
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case 0:
                this.activePointerId = motionEvent.getPointerId(0);
                float x = motionEvent.getX();
                this.lastX = x;
                this.downX = x;
                float y = motionEvent.getY();
                this.lastY = y;
                this.downY = y;
                this.downTime = System.currentTimeMillis();
                this.totalPathPx = 0.0f;
                this.touching = true;
                this.moved = false;
                this.tapCancelled = false;
                invalidate();
                return true;
            case 1:
                this.touching = false;
                this.activePointerId = -1;
                if (!this.moved && !this.tapCancelled && System.currentTimeMillis() - this.downTime < TAP_MAX_MS && this.listener != null) {
                    this.listener.onTap();
                }
                invalidate();
                return true;
            case 2:
                int findPointerIndex = motionEvent.findPointerIndex(this.activePointerId);
                if (findPointerIndex < 0) {
                    return true;
                }
                float x2 = motionEvent.getX(findPointerIndex);
                float y2 = motionEvent.getY(findPointerIndex);
                float f = x2 - this.lastX;
                float f2 = y2 - this.lastY;
                this.lastX = x2;
                this.lastY = y2;
                this.totalPathPx += (float) Math.hypot(f, f2);
                if (this.totalPathPx > TAP_SLOP_PX || Math.hypot(x2 - this.downX, y2 - this.downY) > 24.0d) {
                    this.moved = true;
                }
                if (!this.tapCancelled && this.listener != null) {
                    this.listener.onAimDelta((-f) * 0.14f, (-f2) * 0.14f);
                }
                invalidate();
                return true;
            case 3:
                this.touching = false;
                this.moved = true;
                this.tapCancelled = true;
                this.activePointerId = -1;
                invalidate();
                return true;
            case 4:
            default:
                return super.onTouchEvent(motionEvent);
            case 5:
                this.tapCancelled = true;
                return true;
        }
    }
}

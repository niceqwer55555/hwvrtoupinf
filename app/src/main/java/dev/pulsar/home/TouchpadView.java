package dev.pulsar.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
/* loaded from: classes.dex */
public final class TouchpadView extends View {
    private final Paint bgPaint;
    private final Paint borderPaint;
    private final Paint dotPaint;
    private long downTime;
    private float downX;
    private float downY;
    private float lastX;
    private float lastY;
    private final Listener listener;
    private final RectF rect;
    private final Paint textPaint;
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
                float x = motionEvent.getX();
                this.lastX = x;
                this.downX = x;
                float y = motionEvent.getY();
                this.lastY = y;
                this.downY = y;
                this.downTime = System.currentTimeMillis();
                this.touching = true;
                invalidate();
                return true;
            case 1:
                this.touching = false;
                if (((float) Math.hypot(motionEvent.getX() - this.downX, motionEvent.getY() - this.downY)) < 28.0f && System.currentTimeMillis() - this.downTime < 280 && this.listener != null) {
                    this.listener.onTap();
                }
                invalidate();
                return true;
            case 2:
                float x2 = motionEvent.getX() - this.lastX;
                float y2 = motionEvent.getY() - this.lastY;
                this.lastX = motionEvent.getX();
                this.lastY = motionEvent.getY();
                if (this.listener != null) {
                    this.listener.onAimDelta((-x2) * 0.14f, (-y2) * 0.14f);
                }
                invalidate();
                return true;
            case 3:
                this.touching = false;
                invalidate();
                return true;
            default:
                return super.onTouchEvent(motionEvent);
        }
    }
}

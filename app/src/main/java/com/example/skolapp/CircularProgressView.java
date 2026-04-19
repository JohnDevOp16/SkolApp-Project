package com.example.skolapp;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * Custom animated circular progress ring.
 * Use setProgress(value, max) to update.
 */
public class CircularProgressView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval       = new RectF();

    private float progress   = 0f;
    private float maxValue   = 100f;
    private int   trackColor = Color.parseColor("#E8EAF6");
    private int   arcColor   = Color.parseColor("#3F51B5");
    private float strokeWidth = 18f;

    public CircularProgressView(Context c) { super(c); init(); }
    public CircularProgressView(Context c, AttributeSet a) { super(c, a); init(); }
    public CircularProgressView(Context c, AttributeSet a, int d) { super(c, a, d); init(); }

    private void init() {
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);

        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setProgress(float progress, float max) {
        float target = progress;
        ValueAnimator anim = ValueAnimator.ofFloat(this.progress, target);
        anim.setDuration(900);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            this.progress = (float) a.getAnimatedValue();
            this.maxValue = max;
            invalidate();
        });
        anim.start();
    }

    public void setColors(int track, int arc) {
        trackColor = track;
        arcColor   = arc;
        invalidate();
    }

    public void setStrokeWidth(float w) {
        strokeWidth = w;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w  = getWidth();
        float h  = getHeight();
        float cx = w / 2f;
        float cy = h / 2f;
        float r  = Math.min(cx, cy) - strokeWidth / 2f - 4f;

        oval.set(cx - r, cy - r, cx + r, cy + r);

        // Track ring
        trackPaint.setColor(trackColor);
        trackPaint.setStrokeWidth(strokeWidth);
        canvas.drawCircle(cx, cy, r, trackPaint);

        // Progress arc
        arcPaint.setColor(arcColor);
        arcPaint.setStrokeWidth(strokeWidth);
        float sweep = (progress / maxValue) * 360f;
        canvas.drawArc(oval, -90f, sweep, false, arcPaint);
    }
}
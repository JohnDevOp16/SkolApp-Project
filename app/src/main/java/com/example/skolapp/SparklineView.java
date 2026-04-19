package com.example.skolapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import java.util.List;

/**
 * Custom View that draws a mini sparkline graph from a list of scores.
 * No library needed — pure Canvas drawing.
 */
public class SparklineView extends View {

    private List<Long> scores;
    private final Paint linePaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SparklineView(Context context) { super(context); init(); }
    public SparklineView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public SparklineView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle); init();
    }

    private void init() {
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(4f);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        dotPaint.setStyle(Paint.Style.FILL);

        fillPaint.setStyle(Paint.Style.FILL);
    }

    public void setScores(List<Long> scores) {
        this.scores = scores;

        // Color based on trend
        if (scores != null && scores.size() >= 2) {
            long last  = scores.get(scores.size() - 1);
            long first = scores.get(0);
            int color  = last >= first ? Color.parseColor("#4CAF50")   // going up = green
                    : Color.parseColor("#FF5722");  // going down = red
            linePaint.setColor(color);
            dotPaint.setColor(color);
        } else {
            linePaint.setColor(Color.parseColor("#2196F3"));
            dotPaint.setColor(Color.parseColor("#2196F3"));
        }

        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (scores == null || scores.size() < 2) return;

        int w = getWidth();
        int h = getHeight();
        int n = scores.size();

        long min = Long.MAX_VALUE, max = Long.MIN_VALUE;
        for (long s : scores) { min = Math.min(min, s); max = Math.max(max, s); }
        if (max == min) max = min + 1; // avoid division by zero

        float padding = 6f;
        Path path = new Path();
        Path fillPath = new Path();

        float[] xs = new float[n];
        float[] ys = new float[n];

        for (int i = 0; i < n; i++) {
            xs[i] = padding + (i / (float)(n - 1)) * (w - padding * 2);
            ys[i] = h - padding - ((scores.get(i) - min) / (float)(max - min)) * (h - padding * 2);
        }

        path.moveTo(xs[0], ys[0]);
        fillPath.moveTo(xs[0], h);
        fillPath.lineTo(xs[0], ys[0]);

        for (int i = 1; i < n; i++) {
            float cx = (xs[i - 1] + xs[i]) / 2;
            path.cubicTo(cx, ys[i - 1], cx, ys[i], xs[i], ys[i]);
            fillPath.cubicTo(cx, ys[i - 1], cx, ys[i], xs[i], ys[i]);
        }

        fillPath.lineTo(xs[n - 1], h);
        fillPath.close();

        // Gradient fill under the line
        int lineColor = linePaint.getColor();
        fillPaint.setShader(new LinearGradient(0, 0, 0, h,
                Color.argb(60, Color.red(lineColor), Color.green(lineColor), Color.blue(lineColor)),
                Color.TRANSPARENT, Shader.TileMode.CLAMP));
        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(path, linePaint);

        // Draw dot at last point
        canvas.drawCircle(xs[n - 1], ys[n - 1], 5f, dotPaint);
    }
}
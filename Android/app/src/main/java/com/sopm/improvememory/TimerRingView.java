package com.sopm.improvememory;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Circular countdown used while memorizing elements. */
public class TimerRingView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private float fraction = 1f;
    private String label = "";
    private int ringColor = 0xFF32599C;

    public TimerRingView(Context context) {
        super(context);
        init();
    }

    public TimerRingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setColor(0xFFE3E9F1);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setColor(ringColor);
        textPaint.setColor(0xFF1F2A44);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setRingColor(int color) {
        ringColor = color;
        arcPaint.setColor(color);
        invalidate();
    }

    /** fraction 0..1 of time left. */
    public void setTimer(float fraction, String label) {
        this.fraction = Math.max(0f, Math.min(1f, fraction));
        this.label = label;
        invalidate();
    }

    public void setTextOnly(String label) {
        this.label = label;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h);
        float pad = size * 0.09f;
        float stroke = Math.max(4f, size * 0.075f);
        oval.set(pad, pad, size - pad, size - pad);

        trackPaint.setStrokeWidth(stroke);
        arcPaint.setStrokeWidth(stroke);
        canvas.drawOval(oval, trackPaint);
        canvas.drawArc(oval, -90f, 360f * fraction, false, arcPaint);

        textPaint.setTextSize(size * 0.26f);
        float centerY = h / 2f - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(label, w / 2f, centerY, textPaint);
    }
}

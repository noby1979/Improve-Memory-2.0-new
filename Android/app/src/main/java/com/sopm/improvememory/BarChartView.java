package com.sopm.improvememory;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Minimal bar chart for the statistics screen (values 0..1). */
public class BarChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float[] values = new float[0];

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint.setColor(0xFF32599C);
        gridPaint.setColor(0xFFE3E9F1);
        gridPaint.setStrokeWidth(2f);
    }

    public void setValues(float[] values) {
        this.values = values != null ? values : new float[0];
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float pad = 12f;
        float chartH = h - pad * 2;

        canvas.drawLine(pad, h - pad, w - pad, h - pad, gridPaint);
        canvas.drawLine(pad, h - pad - chartH * 0.5f, w - pad, h - pad - chartH * 0.5f, gridPaint);
        canvas.drawLine(pad, pad, w - pad, pad, gridPaint);

        if (values.length == 0) {
            return;
        }
        float slot = (w - pad * 2) / values.length;
        float barW = Math.max(3f, Math.min(slot * 0.62f, 26f));
        for (int i = 0; i < values.length; i++) {
            float v = Math.max(0f, Math.min(1f, values[i]));
            float left = pad + slot * i + (slot - barW) / 2f;
            float top = h - pad - chartH * v;
            rect.set(left, top, left + barW, h - pad);
            barPaint.setColor(i == values.length - 1 ? 0xFFF2A93B : 0xFF32599C);
            canvas.drawRoundRect(rect, barW / 2f, barW / 2f, barPaint);
        }
    }
}

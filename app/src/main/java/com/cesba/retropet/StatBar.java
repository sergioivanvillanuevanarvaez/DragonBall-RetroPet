package com.cesba.retropet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

/** Barra de estadística animada con icono, brillo y pulso rojo cuando el valor es crítico. */
public class StatBar extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rf = new RectF();
    private final String icon, label;
    private final int color;
    private float value, shown = -1;
    private String custom;
    private Shader fillSh;

    public StatBar(Context c, String icon, String label, int color) {
        super(c);
        this.icon = icon; this.label = label; this.color = color;
        p.setTypeface(Typeface.MONOSPACE);
    }

    public void setValue(float v, String text) {
        value = Math.max(0, Math.min(100, v));
        custom = text;
        if (shown < 0) shown = value;
        invalidate();
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), UI.dp(getContext(), 34));
    }

    @Override
    protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        int w = getWidth(), h = getHeight();
        shown += (value - shown) * 0.18f;
        boolean moving = Math.abs(value - shown) > 0.2f;
        if (!moving) shown = value;
        float barL = 118 * d, barR = w - 44 * d, bh = 14 * d, top = (h - bh) / 2f;
        // icono y etiqueta
        p.setStyle(Paint.Style.FILL);
        p.setColor(UI.WHITE);
        p.setTextSize(17 * d);
        p.setTextAlign(Paint.Align.LEFT);
        c.drawText(icon, 2 * d, h / 2f + 6 * d, p);
        p.setTextSize(11 * d);
        p.setFakeBoldText(true);
        c.drawText(label, 28 * d, h / 2f + 4 * d, p);
        // pista
        p.setColor(0xFF12123A);
        rf.set(barL, top, barR, top + bh);
        c.drawRoundRect(rf, bh / 2, bh / 2, p);
        p.setColor(0x44000000);
        rf.set(barL, top, barR, top + bh * 0.45f);
        c.drawRoundRect(rf, bh / 2, bh / 2, p);
        // relleno
        float fw = (barR - barL) * shown / 100f;
        if (fw > bh) {
            if (fillSh == null) fillSh = new LinearGradient(barL, 0, barR, 0, UI.mix(color, UI.WHITE, 0.35f), color, Shader.TileMode.CLAMP);
            p.setShader(fillSh);
            rf.set(barL, top, barL + fw, top + bh);
            c.drawRoundRect(rf, bh / 2, bh / 2, p);
            p.setShader(null);
            p.setColor(0x44FFFFFF);
            rf.set(barL + bh / 2, top + 2 * d, barL + fw - bh / 2, top + 5 * d);
            c.drawRoundRect(rf, 2 * d, 2 * d, p);
        }
        // pulso crítico
        boolean low = value < 25;
        if (low) {
            float a = 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() / 160.0);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2 * d);
            p.setColor(((int) (200 * a) << 24) | 0xFF5252);
            rf.set(barL, top, barR, top + bh);
            c.drawRoundRect(rf, bh / 2, bh / 2, p);
            p.setStyle(Paint.Style.FILL);
        }
        // valor
        p.setColor(low ? 0xFFFF8A80 : UI.WHITE);
        p.setTextSize(12 * d);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText(custom != null ? custom : String.valueOf(Math.round(value)), w - 2 * d, h / 2f + 4 * d, p);
        if (moving || low) postInvalidateOnAnimation();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        fillSh = null;
    }
}

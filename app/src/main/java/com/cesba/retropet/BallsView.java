package com.cesba.retropet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Fila con las 7 Esferas del Dragón: las conseguidas brillan, las que faltan están apagadas. */
public class BallsView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long t0 = System.nanoTime();
    private int count = 0, prev = -1;
    private long popAt = 0;

    public BallsView(Context c) {
        super(c);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(android.graphics.Typeface.MONOSPACE);
        p.setFakeBoldText(true);
    }

    public void setCount(int n) {
        if (prev >= 0 && n > count) popAt = System.nanoTime();
        count = n; prev = n;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        float d = getResources().getDisplayMetrics().density;
        float t = (System.nanoTime() - t0) / 1e9f;
        float r = Math.min(h * 0.34f, w / 17f);
        float pop = Math.max(0f, 1f - (System.nanoTime() - popAt) / 7e8f);
        for (int i = 0; i < 7; i++) {
            boolean have = i < count;
            float cx = w * (i + 0.5f) / 7f, cy = h * 0.42f;
            float s = (have && i == count - 1) ? 1f + 0.6f * pop : 1f;
            float bob = have ? (float) Math.sin(t * 2.5f + i) * d * 1.5f : 0f;
            BallArt.draw(c, p, cx, cy + bob - (s - 1) * d * 6, r * s, i + 1, have ? 0.6f + 0.4f * (float) Math.sin(t * 3f + i) : 0f, have ? 0f : 1f);
        }
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(11 * d);
        p.setColor(count >= 7 ? 0xFFFFD740 : 0xFFB8B8D8);
        c.drawText(count >= 7 ? "¡LAS 7 ESFERAS! TOCA PARA INVOCAR A SHENLONG 🐉" : "ESFERAS DEL DRAGÓN  " + count + "/7", w / 2f, h - 4 * d, p);
        postInvalidateOnAnimation();
    }
}

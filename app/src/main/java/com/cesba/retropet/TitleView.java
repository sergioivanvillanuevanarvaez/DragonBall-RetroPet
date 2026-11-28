package com.cesba.retropet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

/** Logo "DRAGON BALL" con las 7 esferas orbitando (modo completo) o logo compacto para el encabezado. */
public class TitleView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), tp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long t0 = System.nanoTime();
    private boolean compact;
    private String subtitle = "SAIYAN EDITION · RETROPET 90";
    private int cw, ch;
    private float size;
    private Shader fill;

    public TitleView(Context c) {
        super(c);
        tp.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC));
        tp.setLetterSpacing(0.06f);
        tp.setTextSkewX(-0.15f);
        tp.setTextAlign(Paint.Align.CENTER);
    }

    public void setCompact(boolean b) { compact = b; invalidate(); }

    private void drawTitle(Canvas c, float cx, float base, float maxW) {
        if (cw != getWidth() || ch != getHeight() || fill == null) {
            cw = getWidth(); ch = getHeight();
            tp.setTextSize(100);
            size = 100 * maxW / tp.measureText("DRAGON BALL");
            fill = new LinearGradient(0, base - size, 0, base, 0xFFFFF59D, 0xFFFF6D00, Shader.TileMode.CLAMP);
        }
        tp.setTextSize(size);
        tp.setShader(null);
        tp.setStyle(Paint.Style.FILL);
        for (int k = 10; k >= 1; k--) {            // extrusión: capas hacia abajo y a la derecha
            tp.setColor(UI.mix(0xFFFF8F00, 0xFF4A1500, k / 10f));
            c.drawText("DRAGON BALL", cx + k * size * 0.009f, base + k * size * 0.017f, tp);
        }
        tp.setStyle(Paint.Style.STROKE);
        tp.setStrokeJoin(Paint.Join.ROUND);
        tp.setStrokeWidth(size * 0.16f);
        tp.setColor(0xFF3E1200);
        tp.setShadowLayer(size * 0.25f, 0, 0, 0xAAFF8F00);
        c.drawText("DRAGON BALL", cx, base, tp);
        tp.clearShadowLayer();
        tp.setStyle(Paint.Style.FILL);
        tp.setShader(fill);
        c.drawText("DRAGON BALL", cx, base, tp);
        tp.setShader(null);
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        float t = (System.nanoTime() - t0) / 1e9f;
        float pulse = 0.6f + 0.4f * (float) Math.sin(t * 3f);
        if (compact) {
            float r = h * 0.3f;
            BallArt.draw(c, p, r * 1.4f, h / 2f, r, 4, pulse, 0);
            BallArt.draw(c, p, w - r * 1.4f, h / 2f, r, 7, pulse, 0);
            drawTitle(c, w / 2f, h * 0.7f, w - r * 5.6f);
        } else {
            float cx = w / 2f, cy = h * 0.37f, R = h * 0.19f;
            int[] st = {1, 2, 3, 5, 6, 7};
            float[] z = new float[6];
            for (int i = 0; i < 6; i++) z[i] = (float) Math.sin(t * 0.8f + i * Math.PI / 3);
            for (int pass = 0; pass < 2; pass++) {
                if (pass == 1) BallArt.draw(c, p, cx, cy, R, 4, pulse, 0);
                for (int i = 0; i < 6; i++) {
                    if ((pass == 0) != (z[i] < 0)) continue;
                    double a = t * 0.8f + i * Math.PI / 3;
                    float ox = (float) Math.cos(a) * w * 0.36f, oy = z[i] * h * 0.08f;
                    BallArt.draw(c, p, cx + ox, cy + oy, R * 0.42f * (0.85f + 0.25f * z[i]), st[i], 0.3f, z[i] < 0 ? 0.35f : 0f);
                }
            }
            drawTitle(c, cx, h * 0.87f, w * 0.9f);
            tp.setTextSize(h * 0.055f);
            tp.setLetterSpacing(0.2f);
            tp.setColor(0xFFFFE082);
            tp.setStyle(Paint.Style.FILL);
            c.drawText(subtitle, cx, h * 0.97f, tp);
            tp.setLetterSpacing(0.06f);
        }
        postInvalidateOnAnimation();
    }
}

package com.cesba.retropet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;
import java.util.Random;

/** Fondo animado de todas las pantallas: cielo nocturno, estrellas que titilan, estrellas fugaces y esferas fantasma. */
public class Cosmos extends View {
    private static final int N = 70;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] sx = new float[N], sy = new float[N], ss = new float[N], sph = new float[N];
    private final Random r = new Random(3);
    private final long t0 = System.nanoTime();
    private Shader bg, glow;
    private float shT = -1, shX, shY;

    public Cosmos(Context c) {
        super(c);
        for (int i = 0; i < N; i++) {
            sx[i] = r.nextFloat(); sy[i] = r.nextFloat();
            ss[i] = 0.6f + r.nextFloat() * 1.6f; sph[i] = r.nextFloat() * 6.28f;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        Tilt.start(getContext());
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Tilt.stop();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        bg = new LinearGradient(0, 0, 0, h, new int[]{0xFF050518, 0xFF160B45, 0xFF3A1458}, null, Shader.TileMode.CLAMP);
        glow = new RadialGradient(w / 2f, h, h * 0.75f, 0x55FF8F00, 0x00FF8F00, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(Canvas c) {
        if (bg == null) return;
        int w = getWidth(), h = getHeight();
        float d = getResources().getDisplayMetrics().density;
        float t = (System.nanoTime() - t0) / 1e9f;
        p.setStyle(Paint.Style.FILL);
        p.setShader(bg); c.drawRect(0, 0, w, h, p);
        p.setShader(glow); c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        for (int i = 0; i < N; i++) {
            float a = 0.35f + 0.65f * (0.5f + 0.5f * (float) Math.sin(t * 1.6f + sph[i]));
            p.setColor(((int) (255 * a) << 24) | 0xFFFFFF);
            float k = ss[i] / 2.2f;
            c.drawCircle(sx[i] * w + Tilt.x * d * 16 * k, sy[i] * h + Tilt.y * d * 10 * k, ss[i] * d * 0.8f, p);
        }
        // esferas fantasma flotando
        for (int i = 0; i < 3; i++) {
            float x = w * (0.18f + 0.32f * i) + (float) Math.sin(t * 0.35f + i * 2) * 22 * d + Tilt.x * d * 30;
            float y = h * (0.22f + 0.27f * i) + (float) Math.cos(t * 0.3f + i) * 26 * d;
            int sc = c.saveLayerAlpha(0, 0, w, h, 38);
            BallArt.draw(c, p, x, y, 34 * d, 2 + i * 2, 0, 0);
            c.restoreToCount(sc);
        }
        // estrella fugaz
        if (shT < 0 && r.nextFloat() < 0.006f) { shT = 0; shX = r.nextFloat() * w * 0.7f; shY = r.nextFloat() * h * 0.35f; }
        if (shT >= 0) {
            float x = shX + shT * w * 0.45f, y = shY + shT * w * 0.28f;
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
            for (int i = 0; i < 6; i++) {
                p.setStrokeWidth((3 - i * 0.4f) * d);
                p.setColor(((int) (230 - i * 38) << 24) | 0xFFF4B0);
                c.drawLine(x - i * 9 * d, y - i * 5.5f * d, x - (i + 1) * 9 * d, y - (i + 1) * 5.5f * d, p);
            }
            p.setStyle(Paint.Style.FILL); p.setColor(0xFFFFFFFF);
            c.drawCircle(x, y, 2.6f * d, p);
            shT += 0.025f;
            if (shT > 1f) shT = -1;
        }
        postInvalidateDelayed(40);
    }
}

package com.cesba.retropet;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/** Dibuja una Esfera del Dragón (1 a 7 estrellas) con brillo opcional o apagada. */
public class BallArt {
    private static final Path STAR = new Path();
    private static final float[][][] POS = {
            {{0, 0}},
            {{-.33f, 0}, {.33f, 0}},
            {{0, -.38f}, {-.36f, .26f}, {.36f, .26f}},
            {{-.33f, -.33f}, {.33f, -.33f}, {-.33f, .33f}, {.33f, .33f}},
            {{-.38f, -.38f}, {.38f, -.38f}, {-.38f, .38f}, {.38f, .38f}, {0, 0}},
            {{-.33f, -.5f}, {.33f, -.5f}, {-.33f, 0}, {.33f, 0}, {-.33f, .5f}, {.33f, .5f}},
            {{0, 0}, {0, -.55f}, {.48f, -.28f}, {.48f, .28f}, {0, .55f}, {-.48f, .28f}, {-.48f, -.28f}}};

    private static void star(Canvas c, Paint p, float x, float y, float rr, int col) {
        STAR.reset();
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            float rad = (i % 2 == 0) ? rr : rr * 0.45f;
            float px = x + (float) Math.cos(a) * rad, py = y + (float) Math.sin(a) * rad;
            if (i == 0) STAR.moveTo(px, py); else STAR.lineTo(px, py);
        }
        STAR.close();
        p.setColor(col);
        c.drawPath(STAR, p);
    }

    private static final Path CLIP = new Path();
    private static final android.graphics.RectF RF = new android.graphics.RectF();

    /** glow 0..1 = resplandor; dim 0..1 = apagada (esfera aún no conseguida). Esfera con volumen y reflejos. */
    public static void draw(Canvas c, Paint p, float cx, float cy, float r, int stars, float glow, float dim) {
        p.setStyle(Paint.Style.FILL);
        p.setShader(null);
        if (glow > 0) {
            for (int i = 3; i >= 1; i--) {
                p.setColor(((int) (30 * glow) << 24) | 0xFFB300);
                c.drawCircle(cx, cy, r * (1f + 0.22f * i), p);
            }
        }
        float d = dim * 0.85f;
        int base = UI.mix(0xFFE65100, 0xFF22224A, d), mid = UI.mix(0xFFFF9800, 0xFF2C2C55, d);
        int lite = UI.mix(0xFFFFC107, 0xFF34345F, d), hi = UI.mix(0xFFFFE082, 0xFF45456E, d);
        p.setColor(UI.mix(0xFF8D2F00, 0xFF14143A, d)); c.drawCircle(cx, cy, r * 1.05f, p);
        p.setColor(base); c.drawCircle(cx, cy, r, p);
        CLIP.reset();
        CLIP.addCircle(cx, cy, r, Path.Direction.CW);
        c.save();
        c.clipPath(CLIP);
        p.setColor(mid); c.drawCircle(cx - r * 0.2f, cy - r * 0.2f, r * 0.92f, p);
        p.setColor(lite); c.drawCircle(cx - r * 0.3f, cy - r * 0.3f, r * 0.64f, p);
        p.setColor(hi); c.drawCircle(cx - r * 0.4f, cy - r * 0.4f, r * 0.3f, p);
        p.setColor(0x22FFFFFF);
        RF.set(cx - r * 0.7f, cy + r * 0.45f, cx + r * 0.7f, cy + r * 1.1f);
        c.drawOval(RF, p);
        c.restore();
        int col = UI.mix(0xFFD50000, 0xFF55557A, d);
        float sr = r * (stars >= 6 ? 0.2f : (stars >= 4 ? 0.24f : 0.3f));
        for (float[] q : POS[Math.max(1, Math.min(7, stars)) - 1]) {
            star(c, p, cx + q[0] * r + r * 0.04f, cy + q[1] * r + r * 0.05f, sr, 0x66000000);
            star(c, p, cx + q[0] * r, cy + q[1] * r, sr, col);
        }
        p.setColor(dim > 0 ? 0x22FFFFFF : 0xDDFFFFFF);
        RF.set(cx - r * 0.58f, cy - r * 0.66f, cx - r * 0.12f, cy - r * 0.34f);
        c.drawOval(RF, p);
        p.setColor(dim > 0 ? 0x11FFFFFF : 0x66FFFFFF);
        c.drawCircle(cx + r * 0.42f, cy + r * 0.5f, r * 0.08f, p);
    }
}

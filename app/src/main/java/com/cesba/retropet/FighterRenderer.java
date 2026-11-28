package com.cesba.retropet;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Dibuja un luchador con sombreado "toon 3D": cada pieza tiene borde, volumen (luz a la izquierda,
 * sombra a la derecha y abajo), brillo, textura de tela, mechones de cabello y ojos con reflejo.
 */
public class FighterRenderer {
    private static final int OUT = 0xFF1B1030;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), tp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rf = new RectF(), rf2 = new RectF();
    private float u, time;
    private Look L;
    private boolean mirrored;

    public FighterRenderer() {
        tp.setTextAlign(Paint.Align.CENTER);
    }

    /** st: 0 normal, 1 feliz, 2 triste, 3 enfermo, 4 dormido/KO, 5 hambriento. */
    public void draw(Canvas c, float cx, float gy, float u, float time, Look look, int st, boolean mirror) {
        this.u = u; this.time = time; this.L = look; this.mirrored = mirror;
        if (mirror) { c.save(); c.scale(-1f, 1f, cx, 0f); }
        int ac = auraColor();
        if (ac != 0) drawAura(c, cx, gy, ac);
        drawPet(c, cx, gy, st);
        if (mirror) c.restore();
    }

    private int dark(int col, float t) { return UI.mix(col, 0xFF000000, t); }

    private int light(int col, float t) { return UI.mix(col, 0xFFFFFFFF, t); }

    /** Pieza redondeada con volumen: borde, base, sombra derecha/inferior, luz izquierda y brillo. */
    private void part(Canvas c, float l, float t, float r, float b, int col, float rad) {
        float o = u * 0.22f, w = r - l;
        p.setStyle(Paint.Style.FILL);
        p.setColor(OUT);
        rf.set(l - o, t - o, r + o, b + o);
        c.drawRoundRect(rf, rad + o, rad + o, p);
        p.setColor(col);
        rf.set(l, t, r, b);
        c.drawRoundRect(rf, rad, rad, p);
        c.save(); c.clipRect(l + w * 0.62f, t, r, b);
        p.setColor(dark(col, 0.28f)); c.drawRoundRect(rf, rad, rad, p);
        c.restore();
        c.save(); c.clipRect(l, t + (b - t) * 0.8f, r, b);
        p.setColor(dark(col, 0.2f)); c.drawRoundRect(rf, rad, rad, p);
        c.restore();
        c.save(); c.clipRect(l, t, l + w * 0.2f, b);
        p.setColor(light(col, 0.3f)); c.drawRoundRect(rf, rad, rad, p);
        c.restore();
        float gh = Math.min((b - t) * 0.22f, u * 0.55f);
        p.setColor(0x4DFFFFFF);
        rf2.set(l + w * 0.14f, t + u * 0.18f, l + w * 0.55f, t + u * 0.18f + gh);
        c.drawRoundRect(rf2, u * 0.25f, u * 0.25f, p);
    }

    private void oval(Canvas c, float l, float t, float r, float b) {
        rf2.set(l, t, r, b);
        c.drawOval(rf2, p);
    }

    private void rrect(Canvas c, float l, float t, float r, float b, float rad) {
        rf2.set(l, t, r, b);
        c.drawRoundRect(rf2, rad, rad, p);
    }

    private void poly(Canvas c, int col) {
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u * 0.4f); p.setColor(OUT); p.setStrokeJoin(Paint.Join.ROUND);
        c.drawPath(path, p);
        p.setStyle(Paint.Style.FILL); p.setColor(col);
        c.drawPath(path, p);
    }

    private void pt(float x, float y, boolean first) {
        if (first) path.moveTo(x, y); else path.lineTo(x, y);
    }

    /** Sombra y mechones de luz sobre el cabello ya dibujado en 'path'. */
    private void hairShade(Canvas c, float cx, float hy, int hair) {
        c.save();
        c.clipRect(cx + u * 0.4f, hy - 8 * u, cx + 9 * u, hy + 9 * u);
        p.setStyle(Paint.Style.FILL); p.setColor(dark(hair, 0.32f));
        c.drawPath(path, p);
        c.restore();
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(u * 0.22f);
        p.setColor((0xCC << 24) | (light(hair, 0.6f) & 0xFFFFFF));
        c.drawLine(cx - 1.3f * u, hy - 2.4f * u, cx - 1.0f * u, hy - 0.9f * u, p);
        c.drawLine(cx - 3.3f * u, hy - 1.2f * u, cx - 2.7f * u, hy - 0.1f * u, p);
        c.drawLine(cx + 1.1f * u, hy - 2.4f * u, cx + 1.0f * u, hy - 1.0f * u, p);
        p.setStrokeWidth(u * 0.12f); p.setColor(dark(hair, 0.4f));
        c.drawLine(cx - 0.4f * u, hy - 0.2f * u, cx - 0.2f * u, hy + 0.9f * u, p);
        c.drawLine(cx + 1.8f * u, hy - 0.2f * u, cx + 1.6f * u, hy + 0.9f * u, p);
        p.setStyle(Paint.Style.FILL); p.setStrokeCap(Paint.Cap.BUTT);
    }

    private int auraColor() {
        int s = L.aura;
        if (s == 5) return 0;
        if (s >= 1 && s <= 4) return Avatar.AURA[s];
        if (L.evo == 1) return 0xFFFFD740;
        if (L.evo == 2) return 0xFF9AD7FF;
        return 0;
    }

    private void drawAura(Canvas c, float cx, float gy, int col) {
        p.setStyle(Paint.Style.FILL);
        p.setColor((col & 0x00FFFFFF) | 0x33000000);
        c.drawCircle(cx, gy - 7 * u, 9 * u + (float) Math.sin(time * 5) * 0.5f * u, p);
        p.setColor((col & 0x00FFFFFF) | 0x88000000);
        for (int i = 0; i < 7; i++) {
            float bx = cx - 4.8f * u + i * 1.6f * u;
            float hgt = 6f - Math.abs(i - 3) * 0.8f + (float) Math.sin(time * 9 + i * 1.9f) * 1.2f;
            float topY = gy - (4f + hgt * 1.4f) * u;
            float midY = (gy + topY) / 2f;
            float sway = bx + (float) Math.sin(time * 6 + i) * 0.6f * u;
            path.reset();
            path.moveTo(bx - 1.2f * u, gy - 0.5f * u);
            path.quadTo(bx - 1.1f * u, midY, sway, topY);
            path.quadTo(bx + 1.1f * u, midY, bx + 1.2f * u, gy - 0.5f * u);
            path.close();
            c.drawPath(path, p);
        }
        tp.setTextSize(u * 1.5f);
        for (int i = 0; i < 5; i++) {
            float a = 0.5f + 0.5f * (float) Math.sin(time * 4 + i * 2f);
            tp.setColor(col);
            tp.setAlpha((int) (255 * a));
            c.drawText("✦", cx + (float) Math.cos(i * 1.26 + time) * 7 * u, gy - (3 + i * 2.4f) * u, tp);
        }
        tp.setColor(Color.WHITE);
    }


    private void drawPet(Canvas c, float cx, float gy, int st) {
        int skin = Avatar.SKIN[L.skin];
        if (st == 3) skin = UI.mix(skin, 0xFF9ACD32, 0.5f);
        int outfit = Avatar.OUTFIT[L.outfit];
        int belt = L.outfit == 1 ? 0xFFFF8A00 : 0xFF2E86DE;
        int hair = L.evo == 1 ? 0xFFFFD740 : (L.evo == 2 ? 0xFFDDE6F0 : Avatar.HAIR[L.hairColor]);

        // cola saiyan
        if (L.accessory == 4) {
            float wag = (float) Math.sin(time * 4) * u * 0.8f;
            path.reset();
            path.moveTo(cx + 2.2f * u, gy - 4.2f * u);
            path.quadTo(cx + 6.5f * u, gy - 3.5f * u + wag, cx + 5.2f * u + wag, gy - 8.5f * u);
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(u * 1.5f); p.setColor(OUT); c.drawPath(path, p);
            p.setStrokeWidth(u * 0.95f); p.setColor(0xFF9C6B30); c.drawPath(path, p);
            p.setStrokeWidth(u * 0.3f); p.setColor(0xFFC8975A); c.drawPath(path, p);
            p.setStrokeCap(Paint.Cap.BUTT); p.setStyle(Paint.Style.FILL);
        }
        // piernas, botas y suelas
        part(c, cx - 2.6f * u, gy - 3.4f * u, cx - 0.15f * u, gy - 0.9f * u, outfit, u * 0.7f);
        part(c, cx + 0.15f * u, gy - 3.4f * u, cx + 2.6f * u, gy - 0.9f * u, outfit, u * 0.7f);
        part(c, cx - 2.8f * u, gy - 1.4f * u, cx - 0.05f * u, gy, belt, u * 0.55f);
        part(c, cx + 0.05f * u, gy - 1.4f * u, cx + 2.8f * u, gy, belt, u * 0.55f);
        p.setColor(OUT);
        c.drawRect(cx - 2.8f * u, gy - 0.28f * u, cx - 0.05f * u, gy, p);
        c.drawRect(cx + 0.05f * u, gy - 0.28f * u, cx + 2.8f * u, gy, p);
        // torso con camiseta interior en V y pliegues
        part(c, cx - 2.7f * u, gy - 7.3f * u, cx + 2.7f * u, gy - 3.5f * u, outfit, u * 1.0f);
        path.reset();
        path.moveTo(cx - 1.7f * u, gy - 7.2f * u); path.lineTo(cx, gy - 5.5f * u); path.lineTo(cx + 1.7f * u, gy - 7.2f * u);
        path.close();
        p.setStyle(Paint.Style.FILL); p.setColor(belt); c.drawPath(path, p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u * 0.2f); p.setColor(dark(outfit, 0.45f)); c.drawPath(path, p);
        p.setStrokeWidth(u * 0.15f); p.setColor(dark(outfit, 0.3f)); p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(cx - 2.1f * u, gy - 6.0f * u, cx - 1.3f * u, gy - 4.5f * u, p);
        c.drawLine(cx + 2.1f * u, gy - 6.0f * u, cx + 1.3f * u, gy - 4.5f * u, p);
        c.drawLine(cx - 2.3f * u, gy - 5.2f * u, cx - 1.9f * u, gy - 4.5f * u, p);
        p.setStrokeCap(Paint.Cap.BUTT); p.setStyle(Paint.Style.FILL);
        // cinturón con nudo
        part(c, cx - 2.8f * u, gy - 4.7f * u, cx + 2.8f * u, gy - 3.7f * u, belt, u * 0.4f);
        part(c, cx + 0.8f * u, gy - 3.9f * u, cx + 1.7f * u, gy - 2.2f * u, belt, u * 0.3f);
        part(c, cx + 1.5f * u, gy - 3.9f * u, cx + 2.3f * u, gy - 2.7f * u, belt, u * 0.3f);
        if (L.outfit == 0 && !mirrored) {
            p.setColor(Color.WHITE);
            c.drawCircle(cx, gy - 6.0f * u, 1.2f * u, p);
            p.setColor(0x33000000);
            c.drawCircle(cx + 0.3f * u, gy - 5.8f * u, 1.0f * u, p);
            tp.setColor(0xFF111111); tp.setTextSize(u * 1.7f);
            c.drawText("亀", cx, gy - 5.4f * u, tp);
            tp.setColor(Color.WHITE);
        }
        // brazos: manga, antebrazo, muñequera y puño
        float wave = st == 1 ? (float) Math.sin(time * 6) * u * 0.8f : 0f;
        part(c, cx - 4.2f * u, gy - 7.2f * u, cx - 2.5f * u, gy - 5.7f * u, outfit, u * 0.6f);
        part(c, cx - 3.9f * u, gy - 5.9f * u, cx - 2.8f * u, gy - 4.5f * u, skin, u * 0.4f);
        part(c, cx - 3.95f * u, gy - 5.4f * u, cx - 2.75f * u, gy - 4.8f * u, belt, u * 0.2f);
        part(c, cx - 4.1f * u, gy - 4.6f * u, cx - 2.6f * u, gy - 3.3f * u, skin, u * 0.7f);
        part(c, cx + 2.5f * u, gy - 7.2f * u - wave, cx + 4.2f * u, gy - 5.7f * u - wave, outfit, u * 0.6f);
        part(c, cx + 2.8f * u, gy - 5.9f * u - wave, cx + 3.9f * u, gy - 4.5f * u - wave, skin, u * 0.4f);
        part(c, cx + 2.75f * u, gy - 5.4f * u - wave, cx + 3.95f * u, gy - 4.8f * u - wave, belt, u * 0.2f);
        part(c, cx + 2.6f * u, gy - 4.6f * u - wave, cx + 4.1f * u, gy - 3.3f * u - wave, skin, u * 0.7f);
        // cabeza y orejas
        float hy = gy - 12.5f * u;
        part(c, cx - 3.9f * u, hy + 2.0f * u, cx - 3.0f * u, hy + 3.8f * u, skin, u * 0.4f);
        part(c, cx + 3.0f * u, hy + 2.0f * u, cx + 3.9f * u, hy + 3.8f * u, skin, u * 0.4f);
        part(c, cx - 3.3f * u, hy, cx + 3.3f * u, hy + 5.8f * u, skin, u * 2.2f);
        // cabello
        switch (L.hairStyle) {
            case 0:
                path.reset();
                pt(cx - 3.5f * u, hy + 1.4f * u, true); pt(cx - 4.0f * u, hy - 1.9f * u, false);
                pt(cx - 2f * u, hy - 0.2f * u, false); pt(cx - 1.2f * u, hy - 3.1f * u, false);
                pt(cx, hy - 0.4f * u, false); pt(cx + 1.2f * u, hy - 3.1f * u, false);
                pt(cx + 2f * u, hy - 0.2f * u, false); pt(cx + 4.0f * u, hy - 1.9f * u, false);
                pt(cx + 3.5f * u, hy + 1.4f * u, false);
                path.close(); poly(c, hair); hairShade(c, cx, hy, hair);
                break;
            case 1:
                path.reset();
                pt(cx - 3.7f * u, hy + 7.5f * u, true); pt(cx - 3.5f * u, hy + 1f * u, false);
                pt(cx - 4.3f * u, hy - 1.9f * u, false); pt(cx - 2.2f * u, hy - 0.4f * u, false);
                pt(cx - 1.3f * u, hy - 3.3f * u, false); pt(cx, hy - 0.8f * u, false);
                pt(cx + 1.3f * u, hy - 3.3f * u, false); pt(cx + 2.2f * u, hy - 0.4f * u, false);
                pt(cx + 4.3f * u, hy - 1.9f * u, false); pt(cx + 3.5f * u, hy + 1f * u, false);
                pt(cx + 3.7f * u, hy + 7.5f * u, false); pt(cx + 2.6f * u, hy + 3f * u, false);
                pt(cx + 2.9f * u, hy + 1.4f * u, false); pt(cx - 2.9f * u, hy + 1.4f * u, false);
                pt(cx - 2.6f * u, hy + 3f * u, false);
                path.close(); poly(c, hair); hairShade(c, cx, hy, hair);
                break;
            case 2:
                path.reset();
                pt(cx - 1.2f * u, hy + 0.9f * u, true); pt(cx - 1.3f * u, hy - 3.9f * u, false);
                pt(cx, hy - 5.2f * u, false); pt(cx + 1.3f * u, hy - 3.9f * u, false);
                pt(cx + 1.2f * u, hy + 0.9f * u, false);
                path.close(); poly(c, hair); hairShade(c, cx, hy, hair);
                break;
            default:
                p.setStyle(Paint.Style.FILL);
                p.setColor(0x77FFFFFF);
                rf2.set(cx - 2.4f * u, hy + 0.35f * u, cx - 0.6f * u, hy + 1.2f * u);
                c.drawOval(rf2, p);
        }
        // ojos con brillo
        float ey = hy + 2.9f * u;
        boolean blink = (time % 3.5f) > 3.36f;
        int brow = L.hairStyle == 3 ? dark(skin, 0.45f) : dark(hair, 0.15f);
        p.setStrokeCap(Paint.Cap.ROUND);
        if (st == 4 || blink) {
            p.setStyle(Paint.Style.STROKE); p.setColor(OUT); p.setStrokeWidth(u * 0.35f);
            c.drawLine(cx - 2.4f * u, ey, cx - 0.8f * u, ey, p);
            c.drawLine(cx + 0.8f * u, ey, cx + 2.4f * u, ey, p);
        } else if (st == 1) {
            p.setStyle(Paint.Style.STROKE); p.setColor(OUT); p.setStrokeWidth(u * 0.42f);
            rf.set(cx - 2.4f * u, ey - 0.8f * u, cx - 0.8f * u, ey + 0.9f * u); c.drawArc(rf, 180, 180, false, p);
            rf.set(cx + 0.8f * u, ey - 0.8f * u, cx + 2.4f * u, ey + 0.9f * u); c.drawArc(rf, 180, 180, false, p);
        } else {
            p.setStyle(Paint.Style.FILL);
            for (int s = -1; s <= 1; s += 2) {
                float ex = cx + s * 1.6f * u, ew = 0.9f * u, eh = 1.1f * u;
                p.setColor(Color.WHITE); rf.set(ex - ew, ey - eh, ex + ew, ey + eh); c.drawOval(rf, p);
                p.setColor(0xFF3E2723); rf.set(ex - ew * 0.68f, ey - eh * 0.82f, ex + ew * 0.68f, ey + eh * 0.82f); c.drawOval(rf, p);
                p.setColor(0xFF0E0E0E); rf.set(ex - ew * 0.4f, ey - eh * 0.5f, ex + ew * 0.4f, ey + eh * 0.5f); c.drawOval(rf, p);
                p.setColor(Color.WHITE);
                c.drawCircle(ex - ew * 0.22f, ey - eh * 0.38f, u * 0.24f, p);
                c.drawCircle(ex + ew * 0.28f, ey + eh * 0.32f, u * 0.11f, p);
                p.setStyle(Paint.Style.STROKE); p.setColor(OUT); p.setStrokeWidth(u * 0.28f);
                rf.set(ex - ew, ey - eh, ex + ew, ey + eh); c.drawArc(rf, 195, 150, false, p);
                p.setStyle(Paint.Style.FILL);
            }
            boolean angry = st == 2 || st == 3 ? false : L.evo == 1;
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u * 0.4f); p.setColor(brow);
            if (st == 2 || st == 3) {
                c.drawLine(cx - 2.7f * u, ey - 1.9f * u, cx - 0.8f * u, ey - 1.35f * u, p);
                c.drawLine(cx + 2.7f * u, ey - 1.9f * u, cx + 0.8f * u, ey - 1.35f * u, p);
            } else if (angry) {
                c.drawLine(cx - 2.7f * u, ey - 1.35f * u, cx - 0.8f * u, ey - 1.9f * u, p);
                c.drawLine(cx + 2.7f * u, ey - 1.35f * u, cx + 0.8f * u, ey - 1.9f * u, p);
            } else {
                c.drawLine(cx - 2.6f * u, ey - 1.7f * u, cx - 0.8f * u, ey - 1.8f * u, p);
                c.drawLine(cx + 2.6f * u, ey - 1.7f * u, cx + 0.8f * u, ey - 1.8f * u, p);
            }
        }
        p.setStyle(Paint.Style.FILL);
        if (st == 2) { p.setColor(0xFF5DADE2); oval(c, cx - 2.5f * u, ey + 1.1f * u, cx - 1.8f * u, ey + 2.5f * u); }
        if (st == 1) {
            p.setColor(0x99FF6B81);
            oval(c, cx - 3.1f * u, ey + 0.9f * u, cx - 1.7f * u, ey + 1.9f * u);
            oval(c, cx + 1.7f * u, ey + 0.9f * u, cx + 3.1f * u, ey + 1.9f * u);
        }
        // nariz y boca
        p.setColor(dark(skin, 0.3f));
        oval(c, cx - 0.3f * u, hy + 3.9f * u, cx + 0.3f * u, hy + 4.3f * u);
        float my = hy + 4.7f * u;
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u * 0.35f); p.setColor(OUT);
        if (st == 1) { rf.set(cx - 1.3f * u, my - 0.9f * u, cx + 1.3f * u, my + 0.9f * u); c.drawArc(rf, 0, 180, false, p); }
        else if (st == 2 || st == 3) { rf.set(cx - 1f * u, my, cx + 1f * u, my + 1.5f * u); c.drawArc(rf, 180, 180, false, p); }
        else if (st == 5) { p.setStyle(Paint.Style.FILL); oval(c, cx - 0.7f * u, my - 0.2f * u, cx + 0.7f * u, my + 1.0f * u); p.setColor(0xFFE57373); oval(c, cx - 0.4f * u, my + 0.4f * u, cx + 0.4f * u, my + 0.9f * u); }
        else c.drawLine(cx - 0.8f * u, my + 0.2f * u, cx + 0.8f * u, my + 0.2f * u, p);
        p.setStyle(Paint.Style.FILL); p.setStrokeCap(Paint.Cap.BUTT);
        // accesorios
        if (L.accessory == 1) {
            float fl = (float) Math.sin(time * 5) * u * 0.4f;
            part(c, cx - 3.5f * u, hy + 0.9f * u, cx + 3.5f * u, hy + 1.8f * u, 0xFFD63031, u * 0.3f);
            part(c, cx + 3.4f * u, hy + 1.1f * u + fl, cx + 5.4f * u, hy + 1.6f * u + fl, 0xFFD63031, u * 0.2f);
            part(c, cx + 3.4f * u, hy + 1.5f * u - fl, cx + 5.0f * u, hy + 2.1f * u - fl, 0xFFB71C1C, u * 0.2f);
        } else if (L.accessory == 2) {
            part(c, cx - 3.7f * u, hy + 1.7f * u, cx - 2.8f * u, hy + 2.6f * u, 0xFF2ECC71, u * 0.3f);
            part(c, cx - 3.0f * u, ey - 1.3f * u, cx - 0.5f * u, ey + 1.3f * u, 0xFF27AE60, u * 0.6f);
            p.setColor(0xAA7CFFB2); oval(c, cx - 2.7f * u, ey - 1.0f * u, cx - 0.8f * u, ey + 1.0f * u);
            p.setColor(0x88FFFFFF); oval(c, cx - 2.4f * u, ey - 0.9f * u, cx - 1.6f * u, ey - 0.4f * u);
            if ((time % 1f) < 0.5f) { p.setColor(0xFFFF5252); c.drawCircle(cx - 3.2f * u, hy + 1.3f * u, 0.3f * u, p); }
        } else if (L.accessory == 3) {
            part(c, cx - 3.2f * u, ey - 1.1f * u, cx + 3.2f * u, ey + 1.1f * u, 0xFF111111, u * 0.6f);
            p.setColor(0x66FFFFFF);
            rrect(c, cx - 2.6f * u, ey - 0.8f * u, cx - 1.4f * u, ey - 0.35f * u, u * 0.2f);
            rrect(c, cx + 0.9f * u, ey - 0.8f * u, cx + 2.1f * u, ey - 0.35f * u, u * 0.2f);
        }
        if (st == 4 && !mirrored) {
            tp.setColor(Color.WHITE); tp.setTextSize(u * 2.2f);
            c.drawText("Z z z", cx + 5.5f * u, hy + u, tp);
        }
    }
}

package com.cesba.retropet;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

/** Arena de combate: fondo, dos luchadores, ataques con proyectiles, sacudidas y números de daño. */
public class BattleView extends View {
    private static class FT { String s; float x, y, life; int col; float size; }

    private final FighterRenderer fr = new FighterRenderer();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), tp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final List<FT> fts = new ArrayList<>();
    private final ValueAnimator loop;
    private Look pl, ol;
    private int pSt = 0, oSt = 0;
    private float time, pOff, oOff, pShake, oShake, hitFlash, projT = -1;
    private boolean projFromPlayer;
    private int projKind;
    private long last = System.nanoTime(), t0 = System.nanoTime();
    private Shader skySh;
    private final Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String banner;
    private int bannerCol;
    private float bannerT = -1, shakeAll;

    public BattleView(Context c) {
        super(c);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setFakeBoldText(true);
        bp.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD_ITALIC));
        bp.setTextSkewX(-0.2f);
        bp.setTextAlign(Paint.Align.CENTER);
        loop = ValueAnimator.ofFloat(0, 1);
        loop.setDuration(1000);
        loop.setRepeatCount(ValueAnimator.INFINITE);
        loop.addUpdateListener(a -> {
            long now = System.nanoTime();
            float dt = Math.min(0.1f, (now - last) / 1e9f);
            last = now;
            time = (now - t0) / 1e9f;
            for (int i = fts.size() - 1; i >= 0; i--) {
                FT f = fts.get(i);
                f.y -= 40 * getResources().getDisplayMetrics().density * dt;
                f.life -= dt;
                if (f.life <= 0) fts.remove(i);
            }
            pShake = Math.max(0, pShake - dt * 4);
            oShake = Math.max(0, oShake - dt * 4);
            hitFlash = Math.max(0, hitFlash - dt * 3);
            shakeAll = Math.max(0, shakeAll - dt * 3);
            invalidate();
        });
        loop.start();
    }

    public void setLooks(Look player, Look opponent) { pl = player; ol = opponent; }

    public void setStates(int player, int opponent) { pSt = player; oSt = opponent; }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        Tilt.start(getContext());
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Tilt.stop();
        if (loop != null) loop.cancel();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        skySh = new LinearGradient(0, 0, 0, h * 0.7f, 0xFF2B1055, 0xFFFF7E5F, Shader.TileMode.CLAMP);
    }

    /** kind: 0 cuerpo a cuerpo, 1 ráfaga de ki, 2 rayo grande. onHit se ejecuta al impactar. */
    public void playAttack(final boolean fromPlayer, final int kind, final Runnable onHit) {
        final float dir = fromPlayer ? 1f : -1f;
        ValueAnimator a = ValueAnimator.ofFloat(0, 1);
        final boolean[] done = {false};
        if (kind == 0) {
            a.setDuration(520);
            a.addUpdateListener(v -> {
                float t = (float) v.getAnimatedValue();
                float off = (float) Math.sin(t * Math.PI) * dir * getWidth() * 0.2f;
                if (fromPlayer) pOff = off; else oOff = off;
                if (t >= 0.5f && !done[0]) { done[0] = true; impact(!fromPlayer, 0); onHit.run(); }
            });
        } else {
            projFromPlayer = fromPlayer; projKind = kind;
            a.setDuration(kind == 2 ? 650 : 450);
            a.addUpdateListener(v -> {
                float t = (float) v.getAnimatedValue();
                projT = t;
                float off = -dir * (1f - t) * getWidth() * 0.02f;
                if (fromPlayer) pOff = off; else oOff = off;
                if (t >= 1f && !done[0]) { done[0] = true; projT = -1; pOff = 0; oOff = 0; impact(!fromPlayer, kind); onHit.run(); }
            });
        }
        a.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator an) {
                pOff = 0; oOff = 0; projT = -1;
                if (!done[0]) { done[0] = true; onHit.run(); }
            }
        });
        a.start();
    }

    private void impact(boolean onPlayer, int kind) {
        if (onPlayer) pShake = 1; else oShake = 1;
        hitFlash = 1;
        shakeAll = kind == 2 ? 1f : 0.5f;
    }

    /** Letrero grande que entra con zoom (VS, ¡PELEA!, K.O.). */
    public void banner(String text, int color, long ms) {
        banner = text; bannerCol = color;
        ValueAnimator a = ValueAnimator.ofFloat(0, 1);
        a.setDuration(ms);
        a.addUpdateListener(v -> { bannerT = (float) v.getAnimatedValue(); if (bannerT >= 1f) bannerT = -1; });
        a.start();
    }

    public void showText(boolean onPlayer, String s, int color, float sizeMul) {
        FT f = new FT();
        f.s = s; f.col = color; f.life = 1.1f;
        f.size = getHeight() * 0.1f * sizeMul;
        f.x = getWidth() * (onPlayer ? 0.27f : 0.73f);
        f.y = getHeight() * 0.3f;
        fts.add(f);
    }

    @Override
    protected void onDraw(Canvas c) {
        if (pl == null || ol == null || skySh == null) return;
        int w = getWidth(), h = getHeight();
        float u = h * 0.034f, gy = h * 0.88f;
        c.save();
        if (shakeAll > 0) c.translate((float) Math.sin(time * 90) * shakeAll * u * 0.7f, (float) Math.cos(time * 80) * shakeAll * u * 0.5f);
        p.setStyle(Paint.Style.FILL);
        float px = Tilt.x * u;
        c.save();
        c.translate(px * 0.25f, 0);
        p.setShader(skySh); c.drawRect(-4 * u, 0, w + 4 * u, h * 0.7f, p); p.setShader(null);
        // sol / ki del fondo
        p.setColor(0x66FFE082);
        c.drawCircle(w * 0.5f, h * 0.45f, h * 0.2f + (float) Math.sin(time * 2) * u * 0.3f, p);
        c.restore();
        c.save();
        c.translate(px * 0.6f, 0);
        // montañas
        p.setColor(0xFF3D2260);
        path.reset(); path.moveTo(-4 * u, h * 0.7f); path.lineTo(w * 0.15f, h * 0.38f); path.lineTo(w * 0.32f, h * 0.7f);
        path.lineTo(w * 0.55f, h * 0.3f); path.lineTo(w * 0.78f, h * 0.7f); path.lineTo(w * 0.92f, h * 0.42f); path.lineTo(w + 4 * u, h * 0.7f);
        path.close(); c.drawPath(path, p);
        c.restore();
        c.save();
        c.translate(px * 1.0f, 0);
        // suelo
        p.setColor(0xFF4A2C1A); c.drawRect(-4 * u, h * 0.7f, w + 4 * u, h, p);
        p.setColor(0xFF2E1A0E); c.drawRect(-4 * u, h * 0.7f, w + 4 * u, h * 0.72f, p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u * 0.15f); p.setColor(0x44000000);
        for (int i = 0; i < 6; i++) c.drawLine(w * (0.1f + i * 0.17f), h * 0.74f, w * (0.04f + i * 0.2f), h, p);
        p.setStyle(Paint.Style.FILL);
        // luchadores
        float pcx = w * 0.27f + pOff + (float) Math.sin(time * 60) * pShake * u * 0.5f;
        float ocx = w * 0.73f + oOff + (float) Math.sin(time * 60) * oShake * u * 0.5f;
        float pb = pSt == 4 ? 0 : (float) Math.abs(Math.sin(time * 3.2f)) * u * 0.3f;
        float ob = oSt == 4 ? 0 : (float) Math.abs(Math.sin(time * 3.2f + 1f)) * u * 0.3f;
        fr.draw(c, pcx, gy - pb, u, time, pl, pSt, false);
        fr.draw(c, ocx, gy - ob, u, time, ol, oSt, true);
        // proyectil
        if (projT >= 0) {
            float fromX = projFromPlayer ? w * 0.27f + 4 * u : w * 0.73f - 4 * u;
            float toX = projFromPlayer ? w * 0.73f : w * 0.27f;
            float x = fromX + (toX - fromX) * projT, y = gy - 7 * u;
            float r = (projKind == 2 ? 3.2f : 1.7f) * u;
            int col = projFromPlayer ? (projKind == 2 ? 0xFF4FC3F7 : 0xFFFFD740) : 0xFFFF5252;
            for (int i = 3; i >= 0; i--) {
                p.setColor((col & 0x00FFFFFF) | ((60 + (3 - i) * 50) << 24));
                float tx = x - (projFromPlayer ? 1 : -1) * i * r * 0.7f;
                c.drawCircle(tx, y, r * (1f + i * 0.15f), p);
            }
            p.setColor(Color.WHITE);
            c.drawCircle(x, y, r * 0.5f, p);
        }
        // destello de impacto
        if (hitFlash > 0) {
            tp.setTextSize(u * 5f);
            tp.setColor(Color.WHITE);
            tp.setAlpha((int) (255 * hitFlash));
            c.drawText("💥", pShake > oShake ? w * 0.27f : w * 0.73f, gy - 8 * u, tp);
            tp.setAlpha(255);
        }
        // textos flotantes
        for (FT f : fts) {
            tp.setTextSize(f.size);
            tp.setColor(f.col);
            tp.setAlpha((int) (255 * Math.min(1f, f.life)));
            c.drawText(f.s, f.x, f.y, tp);
        }
        tp.setAlpha(255);
        c.restore();
        c.restore();
        if (bannerT >= 0 && banner != null) {
            float e = Math.max(0f, 1f - bannerT / 0.25f);
            float sc = 1f + 2f * e * e;
            float size = h * 0.2f * sc;
            int al = (int) (255 * (bannerT > 0.8f ? (1f - bannerT) / 0.2f : 1f));
            bp.setTextSize(size);
            bp.setStyle(Paint.Style.STROKE); bp.setStrokeJoin(Paint.Join.ROUND); bp.setStrokeWidth(size * 0.14f);
            bp.setColor(0xFF1B0A00); bp.setAlpha(al);
            c.drawText(banner, w / 2f, h * 0.48f, bp);
            bp.setStyle(Paint.Style.FILL); bp.setColor(bannerCol); bp.setAlpha(al);
            c.drawText(banner, w / 2f, h * 0.48f, bp);
        }
    }
}

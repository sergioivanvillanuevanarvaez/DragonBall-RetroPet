package com.cesba.retropet;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TimeZone;

/**
 * Escena animada: habitación con ventana (día/tarde/noche reales), decoración, alfombra,
 * y la mascota en estilo pixel con avatar personalizable, aura, partículas y globo de diálogo.
 */
public class PetView extends View {
    private static class Part { float x, y, vx, vy, life, max, size; String ch; }

    private final FighterRenderer fr = new FighterRenderer();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), tp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rf = new RectF();
    private final List<Part> parts = new ArrayList<>();
    private final Random rnd = new Random(7);
    private final float[] starX = new float[9], starY = new float[9];
    private final DashPathEffect dash = new DashPathEffect(new float[]{12, 9}, 0);
    private final ValueAnimator loop;
    private GameState gs;
    private boolean showSlots;
    private float evoT = -1;
    private float time, effT = 1, flashA = 0, jumpT = -1, lastU = 0, lastCx = 0, lastGy = 0, u;
    private long last = System.nanoTime(), t0 = System.nanoTime(), tempBubbleUntil = 0;
    private String effEmoji = "", tempBubble = null;
    private Shader wallSh, floorSh, skySh;
    private int skyBucket = -1;

    public PetView(Context c) {
        super(c);
        tp.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < 9; i++) { starX[i] = rnd.nextFloat(); starY[i] = rnd.nextFloat(); }
        loop = ValueAnimator.ofFloat(0, 1);
        loop.setDuration(1000);
        loop.setRepeatCount(ValueAnimator.INFINITE);
        loop.addUpdateListener(a -> {
            long now = System.nanoTime();
            float dt = Math.min(0.1f, (now - last) / 1e9f);
            last = now;
            time = (now - t0) / 1e9f;
            for (int i = parts.size() - 1; i >= 0; i--) {
                Part q = parts.get(i);
                q.x += q.vx * dt; q.y += q.vy * dt; q.vy += 22 * lastU * dt; q.life -= dt;
                if (q.life <= 0) parts.remove(i);
            }
            if (jumpT >= 0) { jumpT += dt / 0.6f; if (jumpT >= 1) jumpT = -1; }
            invalidate();
        });
        loop.start();
    }

    public void setGame(GameState g) { gs = g; invalidate(); }

    public void setShowSlots(boolean b) { showSlots = b; }

    public void setBubble(String s, long ms) {
        tempBubble = s;
        tempBubbleUntil = System.currentTimeMillis() + ms;
    }

    /** Feedback visual: salto, emoji flotante y lluvia de partículas. */
    public void burst(String emoji) {
        effEmoji = emoji;
        ValueAnimator a = ValueAnimator.ofFloat(0, 1);
        a.setDuration(900);
        a.addUpdateListener(v -> { effT = (float) v.getAnimatedValue(); invalidate(); });
        a.start();
        jumpT = 0;
        if (lastU > 0) {
            String[] set = {emoji, "✨", "⭐"};
            for (int i = 0; i < 12; i++) {
                Part q = new Part();
                q.x = lastCx + (rnd.nextFloat() - 0.5f) * 3 * lastU;
                q.y = lastGy - 8 * lastU;
                q.vx = (rnd.nextFloat() - 0.5f) * 14 * lastU;
                q.vy = -(6 + rnd.nextFloat() * 9) * lastU;
                q.max = q.life = 0.9f + rnd.nextFloat() * 0.5f;
                q.size = lastU * (1.2f + rnd.nextFloat());
                q.ch = set[i % 3];
                parts.add(q);
            }
        }
    }

    /** Destello para la evolución. */
    public void flash() {
        ValueAnimator a = ValueAnimator.ofFloat(0, 1);
        a.setDuration(2600);
        a.addUpdateListener(v -> {
            evoT = (float) v.getAnimatedValue();
            flashA = Math.max(0f, 1f - Math.abs(evoT - 0.6f) * 6f);
            if (evoT >= 1f) { evoT = -1; flashA = 0; }
            invalidate();
        });
        a.start();
        burst("⚡");
    }

    /** Rayos de luz y anillo expansivo durante la evolución. */
    private void drawRays(Canvas c, float cx, float cy) {
        float a = evoT, len = u * (6 + 22 * a);
        int alpha = (int) (150 * Math.sin(Math.PI * Math.min(1f, a)));
        p.setStyle(Paint.Style.FILL);
        p.setColor((alpha << 24) | 0xFFF59D);
        for (int i = 0; i < 14; i++) {
            double ang = i * Math.PI * 2 / 14 + a * 5;
            path.reset();
            path.moveTo(cx, cy);
            path.lineTo(cx + (float) Math.cos(ang - 0.09) * len, cy + (float) Math.sin(ang - 0.09) * len);
            path.lineTo(cx + (float) Math.cos(ang + 0.09) * len, cy + (float) Math.sin(ang + 0.09) * len);
            path.close();
            c.drawPath(path, p);
        }
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u * 0.6f);
        p.setColor((alpha << 24) | 0xFFFFFF);
        c.drawCircle(cx, cy, u * (2 + 24 * a), p);
        p.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Tilt.stop();
        if (loop != null) loop.cancel();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        float hz = h * 0.68f;
        wallSh = new LinearGradient(0, 0, 0, hz, 0xFF3A3D8F, 0xFF22245C, Shader.TileMode.CLAMP);
        floorSh = new LinearGradient(0, hz, 0, h, 0xFF8B5E34, 0xFF5A3A1E, Shader.TileMode.CLAMP);
        skyBucket = -1;
    }

    // ---------------------------------------------------------------- escena
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        Tilt.start(getContext());
    }

    @Override
    protected void onDraw(Canvas c) {
        if (gs == null || wallSh == null) return;
        int w = getWidth(), h = getHeight();
        long now = System.currentTimeMillis();
        double hour = ((now + TimeZone.getDefault().getOffset(now)) / 3600000.0) % 24.0;
        float hz = h * 0.68f;
        u = h * 0.04f;
        float cx = w / 2f;
        float px = Tilt.x * u, py = Tilt.y * u * 0.6f;
        p.setStyle(Paint.Style.FILL);

        // ---- capa lejana: pared con papel tapiz, zócalo y ventana
        c.save();
        c.translate(px * 0.3f, py * 0.2f);
        p.setShader(wallSh); c.drawRect(-3 * u, -3 * u, w + 3 * u, hz, p); p.setShader(null);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u * 0.1f); p.setColor(0x16FFFFFF);
        for (float x = -2 * u; x < w + 2 * u; x += u * 3.2f)
            for (float y = -2 * u; y < hz; y += u * 3.2f) {
                path.reset();
                path.moveTo(x, y - u * 0.9f); path.lineTo(x + u * 0.9f, y); path.lineTo(x, y + u * 0.9f); path.lineTo(x - u * 0.9f, y);
                path.close();
                c.drawPath(path, p);
            }
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF191A48); c.drawRect(-3 * u, hz - h * 0.07f, w + 3 * u, hz, p);
        p.setColor(0xFF2A2C7A); c.drawRect(-3 * u, hz - h * 0.07f, w + 3 * u, hz - h * 0.07f + u * 0.3f, p);
        p.setColor(0x22000000);
        for (float x = -2 * u; x < w + 2 * u; x += u * 5f) c.drawRect(x, hz - h * 0.06f, x + u * 0.12f, hz, p);
        drawWindow(c, w, h, hour);
        c.restore();

        // ---- capa media: suelo en perspectiva, alfombra y decoración
        c.save();
        c.translate(px * 0.7f, py * 0.4f);
        p.setShader(floorSh); c.drawRect(-3 * u, hz, w + 3 * u, h + 3 * u, p); p.setShader(null);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u * 0.12f); p.setColor(0x33000000);
        for (int i = -8; i <= 8; i++) c.drawLine(cx + i * w * 0.03f, hz, cx + i * w * 0.18f, h + u, p);
        for (int i = 1; i < 5; i++) { float t = i / 5f; float y = hz + (h - hz) * t * t; c.drawLine(-3 * u, y, w + 3 * u, y, p); }
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x16FFFFFF); c.drawRect(-3 * u, hz + (h - hz) * 0.05f, w + 3 * u, hz + (h - hz) * 0.12f, p);
        p.setColor(0xFF4A2F18); c.drawRect(-3 * u, hz, w + 3 * u, hz + h * 0.015f, p);
        p.setColor(0x44000000); rf.set(cx - w * 0.3f, h * 0.86f, cx + w * 0.3f, h * 0.99f); c.drawOval(rf, p);
        p.setColor(0xFFB33771); rf.set(cx - w * 0.3f, h * 0.84f, cx + w * 0.3f, h * 0.97f); c.drawOval(rf, p);
        p.setColor(0xFFD6477F); rf.inset(u * 0.5f, u * 0.3f); c.drawOval(rf, p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u * 0.25f); p.setColor(0xFFFD79A8);
        rf.inset(u * 0.7f, u * 0.4f); c.drawOval(rf, p);
        p.setStyle(Paint.Style.FILL);
        slot(c, Catalog.SLOT_WALL, w * 0.78f, h * 0.30f, h * 0.18f);
        slot(c, Catalog.SLOT_LEFT, w * 0.14f, h * 0.82f, h * 0.2f);
        slot(c, Catalog.SLOT_RIGHT, w * 0.86f, h * 0.82f, h * 0.2f);
        c.restore();

        // ---- capa cercana: mascota con sombra, reflejo en el suelo y globo
        int st = gs.state(now);
        Look look = Look.of(gs);
        float amp = st == 4 ? 0.1f : (st == 1 ? 0.7f : 0.4f);
        float bounce = (float) Math.abs(Math.sin(time * 3.2f)) * u * amp;
        float jh = jumpT >= 0 ? (float) Math.sin(jumpT * Math.PI) * u * 3f : 0f;
        float gy = h * 0.9f - bounce - jh;
        lastU = u; lastCx = cx; lastGy = h * 0.9f;
        c.save();
        c.translate(px * 1.2f, py * 0.6f);
        p.setColor(0x66000000);
        float sw = (3.6f - (bounce + jh) / u * 0.25f) * u;
        rf.set(cx - sw, h * 0.9f - 0.5f * u, cx + sw, h * 0.9f + 0.5f * u);
        c.drawOval(rf, p);
        int rc = c.saveLayerAlpha(0, 0, w, h, 70);
        c.save();
        c.scale(1f, -0.4f, cx, h * 0.9f);
        fr.draw(c, cx, gy, u, time, look, st, false);
        c.restore();
        c.restoreToCount(rc);
        if (evoT >= 0) drawRays(c, cx, gy - 7 * u);
        fr.draw(c, cx, gy, u, time, look, st, false);
        drawBubble(c, cx, gy, st, now);
        for (Part q : parts) {
            tp.setColor(Color.WHITE);
            tp.setTextSize(q.size);
            tp.setAlpha((int) (255 * Math.max(0f, q.life / q.max)));
            c.drawText(q.ch, q.x, q.y, tp);
        }
        if (effT < 1) {
            tp.setColor(Color.WHITE); tp.setTextSize(u * 3.2f);
            tp.setAlpha((int) (255 * (1 - effT)));
            c.drawText(effEmoji, cx + 4f * u, gy - 14f * u - effT * 4f * u, tp);
        }
        tp.setColor(Color.WHITE);
        c.restore();
        // viñeta para dar profundidad
        p.setColor(0x22000000);
        c.drawRect(0, 0, w, u * 0.8f, p);
        c.drawRect(0, h - u * 0.8f, w, h, p);
        if (flashA > 0) {
            p.setColor(Color.WHITE);
            p.setAlpha((int) (255 * flashA));
            c.drawRect(0, 0, w, h, p);
            p.setAlpha(255);
        }
    }

    private void drawWindow(Canvas c, int w, int h, double hour) {
        float wx = w * 0.06f, wy = h * 0.08f, ww = w * 0.28f, wh = h * 0.36f;
        int bucket = (hour >= 6 && hour < 17) ? 0 : ((hour >= 17 && hour < 19.5) ? 1 : 2);
        if (bucket != skyBucket || skySh == null) {
            skyBucket = bucket;
            int top = bucket == 0 ? 0xFF4FA3E0 : (bucket == 1 ? 0xFF6C5CE7 : 0xFF0A0A2E);
            int bot = bucket == 0 ? 0xFFBFE3F7 : (bucket == 1 ? 0xFFFFA45C : 0xFF2A3A7A);
            skySh = new LinearGradient(0, wy, 0, wy + wh, top, bot, Shader.TileMode.CLAMP);
        }
        rf.set(wx, wy, wx + ww, wy + wh);
        p.setShader(skySh); c.drawRect(rf, p); p.setShader(null);
        c.save();
        c.clipRect(rf);
        if (bucket == 2) {
            for (int i = 0; i < 9; i++) {
                float a = 0.5f + 0.5f * (float) Math.sin(time * 2f + i * 1.7f);
                p.setColor(((int) (255 * a) << 24) | 0xFFFFFF);
                c.drawCircle(wx + starX[i] * ww, wy + starY[i] * wh * 0.8f, u * 0.18f, p);
            }
            tp.setColor(Color.WHITE); tp.setTextSize(wh * 0.28f);
            c.drawText("🌙", wx + ww * 0.7f, wy + wh * 0.4f, tp);
        } else {
            float x, y;
            if (bucket == 0) {
                float f = Math.max(0f, Math.min(1f, (float) (hour - 6) / 11f));
                x = wx + ww * f;
                y = wy + wh * 0.9f - (float) Math.sin(Math.PI * f) * wh * 0.75f;
            } else { x = wx + ww * 0.8f; y = wy + wh * 0.75f; }
            tp.setColor(Color.WHITE); tp.setTextSize(wh * 0.28f);
            c.drawText("☀️", x, y, tp);
        }
        tp.setColor(Color.WHITE); tp.setTextSize(wh * 0.32f);
        tp.setAlpha(bucket == 2 ? 90 : 255);
        for (int i = 0; i < 2; i++) {
            float cxp = wx + ((time * 5f + i * ww * 0.7f) % (ww * 1.5f)) - ww * 0.25f;
            c.drawText("☁️", cxp, wy + wh * (0.35f + 0.3f * i), tp);
        }
        tp.setColor(Color.WHITE);
        c.restore();
        p.setStyle(Paint.Style.STROKE); p.setColor(0xFF8B5A2B); p.setStrokeWidth(u * 0.6f);
        c.drawRect(rf, p);
        c.drawLine(wx + ww / 2, wy, wx + ww / 2, wy + wh, p);
        c.drawLine(wx, wy + wh / 2, wx + ww, wy + wh / 2, p);
        p.setStyle(Paint.Style.FILL);
    }

    private void slot(Canvas c, int slot, float x, float y, float size) {
        Catalog.Item it = Catalog.get(gs.equipped[slot]);
        if (it == null) {
            if (showSlots) {
                p.setStyle(Paint.Style.STROKE); p.setColor(0x88FFFFFF); p.setStrokeWidth(u * 0.2f); p.setPathEffect(dash);
                rf.set(x - size * 0.6f, y - size * 0.95f, x + size * 0.6f, y + size * 0.15f);
                c.drawRoundRect(rf, u, u, p);
                p.setPathEffect(null); p.setStyle(Paint.Style.FILL);
                tp.setColor(0x88FFFFFF); tp.setTextSize(size * 0.6f);
                c.drawText("+", x, y - size * 0.25f, tp);
                tp.setColor(Color.WHITE);
            }
            return;
        }
        tp.setColor(Color.WHITE);
        tp.setTextSize(size);
        float bob = (float) Math.sin(time * 2f + slot) * u * 0.2f;
        c.drawText(it.emoji, x, y + bob, tp);
    }

    private String bubbleText(long now, int st) {
        if (tempBubble != null && now < tempBubbleUntil) return tempBubble;
        switch (st) {
            case 1: return "¡Estoy genial! 😄";
            case 2: return "Estoy triste... 😢";
            case 3: return "Me siento mal 🤒";
            case 4: return "Zzz...";
            case 5: return "¡Tengo hambre! 🍖";
            default: return gs.energy < 20 ? "Estoy agotado... 🥱" : "¿Entrenamos? 💪";
        }
    }

    private void drawBubble(Canvas c, float cx, float gy, int st, long now) {
        String text = bubbleText(now, st);
        tp.setTextSize(u * 1.15f);
        tp.setColor(Color.WHITE);
        float bw = tp.measureText(text) + u * 2f, bh = u * 2.4f;
        float bottom = Math.max(bh + u * 0.6f, gy - 16.6f * u);
        rf.set(cx - bw / 2, bottom - bh, cx + bw / 2, bottom);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xF2FFFFFF);
        c.drawRoundRect(rf, u, u, p);
        path.reset();
        path.moveTo(cx - 0.8f * u, bottom); path.lineTo(cx + 0.8f * u, bottom); path.lineTo(cx, bottom + 0.9f * u);
        path.close();
        c.drawPath(path, p);
        tp.setColor(0xFF22224A);
        c.drawText(text, cx, bottom - bh / 2f + u * 0.4f, tp);
        tp.setColor(Color.WHITE);
    }
}

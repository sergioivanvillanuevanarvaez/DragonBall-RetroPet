package com.cesba.retropet;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.RelativeSizeSpan;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Utilidades para construir la interfaz por código con estilo retro-gamer. */
public class UI {
    public static final int BG = 0xFF14143A, CARD = 0xFF23235B, OR = 0xFFFF8A00, BLUE = 0xFF2E86DE,
            WHITE = 0xFFFFFFFF, GRAY = 0xFFB8B8D8, GREEN = 0xFF27AE60, RED = 0xFFE74C3C, PURPLE = 0xFF8E44AD;
    public static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT, WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;

    public static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static int mix(int a, int b, float t) {
        int r = (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t);
        int g = (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t);
        int bl = (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t);
        return Color.rgb(r, g, bl);
    }

    public static boolean isLight(int c) {
        return (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) > 150;
    }

    /** Pantalla con fondo degradado y scroll. */
    public static FrameLayout screen(Context c, View content) {
        FrameLayout f = new FrameLayout(c);
        f.addView(new Cosmos(c), new FrameLayout.LayoutParams(MATCH, MATCH));
        ScrollView sv = new ScrollView(c);
        sv.setFillViewport(true);
        sv.addView(content);
        f.addView(sv, new FrameLayout.LayoutParams(MATCH, MATCH));
        return f;
    }

    public static TextView tv(Context c, String t, float sp, int color, boolean bold) {
        TextView v = new TextView(c);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(color);
        v.setTypeface(Typeface.MONOSPACE, bold ? Typeface.BOLD : Typeface.NORMAL);
        if (sp >= 20 && color == OR) {          // títulos: letras con resplandor
            v.setShadowLayer(14f, 0f, 3f, 0xCCFF6A00);
            v.setTextColor(0xFFFFC107);
            v.setLetterSpacing(0.04f);
        }
        return v;
    }

    /** Fondo con relieve: canto oscuro abajo (profundidad), cara con degradado y brillo superior. */
    public static Drawable bevel(Context c, int color, float radiusDp, float depthDp) {
        float rad = dp(c, radiusDp);
        int depth = dp(c, depthDp);
        GradientDrawable edge = new GradientDrawable();
        edge.setColor(mix(color, 0xFF000000, 0.5f));
        edge.setCornerRadius(rad);
        GradientDrawable face = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{mix(color, WHITE, 0.3f), color, mix(color, 0xFF000000, 0.15f)});
        face.setCornerRadius(rad);
        face.setStroke(dp(c, 1.5f), mix(color, WHITE, 0.5f));
        GradientDrawable gloss = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x55FFFFFF, 0x00FFFFFF});
        gloss.setCornerRadius(rad);
        LayerDrawable ld = new LayerDrawable(new Drawable[]{edge, face, gloss});
        ld.setLayerInset(0, 0, depth, 0, 0);
        ld.setLayerInset(1, 0, 0, 0, depth);
        ld.setLayerInset(2, dp(c, 3), dp(c, 3), dp(c, 3), depth + dp(c, 12));
        return ld;
    }

    private static void pressAnim(Button b, final float depthDp) {
        b.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN)
                v.animate().translationY(dp(v.getContext(), depthDp - 1)).scaleX(0.97f).scaleY(0.97f).setDuration(70).start();
            else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL)
                v.animate().translationY(0).scaleX(1f).scaleY(1f).setDuration(110).start();
            return false;
        });
    }

    public static Button btn(Context c, String t, int color, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(t);
        b.setTextColor(isLight(color) ? 0xFF1A1A2E : WHITE);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        b.setBackground(bevel(c, color, 12, 5));
        b.setPadding(dp(c, 10), dp(c, 8), dp(c, 10), dp(c, 8) + dp(c, 5));
        b.setStateListAnimator(null);
        b.setOnClickListener(l);
        pressAnim(b, 5);
        return b;
    }

    /** Botón grande con emoji arriba y texto abajo. */
    public static Button tile(Context c, String emoji, String label, int color, View.OnClickListener l) {
        Button b = btn(c, emoji + "\n" + label, color, l);
        SpannableString s = new SpannableString(emoji + "\n" + label);
        s.setSpan(new RelativeSizeSpan(1.9f), 0, emoji.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.setText(s);
        b.setTextSize(11);
        b.setMinHeight(dp(c, 78));
        b.setPadding(dp(c, 2), dp(c, 6), dp(c, 2), dp(c, 6) + dp(c, 5));
        return b;
    }

    /** Chip seleccionable (para el editor de avatar). */
    public static Button chip(Context c, String t, int bg, boolean selected, boolean enabled, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(t);
        b.setAllCaps(false);
        b.setTextSize(12);
        b.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        b.setTextColor(isLight(bg) ? 0xFF1A1A2E : WHITE);
        LayerDrawable ld = (LayerDrawable) bevel(c, bg, 18, 3);
        if (selected) {
            GradientDrawable ring = new GradientDrawable();
            ring.setColor(0x00000000);
            ring.setCornerRadius(dp(c, 18));
            ring.setStroke(dp(c, 3), OR);
            LayerDrawable sel = new LayerDrawable(new Drawable[]{ld, ring});
            sel.setLayerInset(1, 0, 0, 0, dp(c, 3));
            b.setBackground(sel);
        } else {
            b.setBackground(ld);
        }
        b.setStateListAnimator(null);
        b.setOnClickListener(l);
        enable(b, enabled);
        return b;
    }

    public static void enable(Button b, boolean on) {
        b.setEnabled(on);
        b.setAlpha(on ? 1f : 0.45f);
    }

    public static LinearLayout row(Context c, View... vs) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.HORIZONTAL);
        for (View v : vs) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, WRAP, 1f);
            int m = dp(c, 3);
            lp.setMargins(m, m, m, m);
            r.addView(v, lp);
        }
        return r;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable shadow = new GradientDrawable();
        shadow.setColor(0xFF07071C);
        shadow.setCornerRadius(dp(c, 14));
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF34348A, 0xFF22225F, 0xFF1A1A4C});
        g.setCornerRadius(dp(c, 14));
        g.setStroke(dp(c, 1.5f), 0x66B0B0FF);
        GradientDrawable gloss = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x2EFFFFFF, 0x00FFFFFF});
        gloss.setCornerRadius(dp(c, 14));
        LayerDrawable ld = new LayerDrawable(new Drawable[]{shadow, g, gloss});
        ld.setLayerInset(0, dp(c, 2), dp(c, 5), dp(c, 2), 0);
        ld.setLayerInset(1, 0, 0, 0, dp(c, 5));
        ld.setLayerInset(2, dp(c, 3), dp(c, 3), dp(c, 3), dp(c, 5) + dp(c, 40));
        l.setBackground(ld);
        int p = dp(c, 12);
        l.setPadding(p, p, p, p + dp(c, 5));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.setMargins(0, dp(c, 5), 0, dp(c, 5));
        l.setLayoutParams(lp);
        return l;
    }

    public static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }
}

package com.cesba.retropet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.view.View;

/** Retrato de un luchador (para la colección y la selección de rival). Si está bloqueado se ve en silueta. */
public class FighterView extends View {
    private final FighterRenderer fr = new FighterRenderer();
    private final Paint lay = new Paint();
    private Look look;
    private boolean locked;
    private final long t0 = System.nanoTime();

    public FighterView(Context c) {
        super(c);
    }

    public void set(Look l, boolean locked) {
        look = l; this.locked = locked;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (look == null) return;
        int w = getWidth(), h = getHeight();
        float u = h / 17.5f, time = (System.nanoTime() - t0) / 1e9f;
        float bob = locked ? 0 : (float) Math.abs(Math.sin(time * 3f)) * u * 0.3f;
        int sc = c.saveLayer(0, 0, w, h, null);
        fr.draw(c, w / 2f, h - u * 0.5f - bob, u, time, look, locked ? 0 : 1, false);
        if (locked) {
            lay.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
            lay.setColor(0xFF0A0A22);
            c.drawRect(0, 0, w, h, lay);
            lay.setXfermode(null);
        }
        c.restoreToCount(sc);
        if (!locked) postInvalidateOnAnimation();
    }
}

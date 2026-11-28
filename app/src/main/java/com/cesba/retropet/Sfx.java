package com.cesba.retropet;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.Looper;

/** Efectos de sonido retro con ToneGenerator (no usa archivos de audio). */
public class Sfx {
    private static ToneGenerator tg;
    private static boolean on = true;
    private static final Handler h = new Handler(Looper.getMainLooper());

    public static void init(Context c) {
        on = c.getSharedPreferences("retropet_prefs", Context.MODE_PRIVATE).getBoolean("sfx", true);
    }

    public static boolean isOn() { return on; }

    public static void setOn(Context c, boolean v) {
        on = v;
        c.getSharedPreferences("retropet_prefs", Context.MODE_PRIVATE).edit().putBoolean("sfx", v).apply();
    }

    private static void tone(int type, int ms) {
        if (!on) return;
        try {
            if (tg == null) tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
            tg.startTone(type, ms);
        } catch (RuntimeException e) {
            tg = null;
        }
    }

    private static void seq(final int[] tones, final int gap) {
        for (int i = 0; i < tones.length; i++) {
            final int t = tones[i];
            h.postDelayed(() -> tone(t, gap - 20), (long) i * gap);
        }
    }

    public static void ok() { tone(ToneGenerator.TONE_PROP_ACK, 120); }
    public static void err() { tone(ToneGenerator.TONE_PROP_NACK, 200); }
    public static void coin() { seq(new int[]{ToneGenerator.TONE_DTMF_9, ToneGenerator.TONE_DTMF_D}, 110); }
    public static void win() { seq(new int[]{ToneGenerator.TONE_DTMF_1, ToneGenerator.TONE_DTMF_5, ToneGenerator.TONE_DTMF_9}, 130); }
    public static void lose() { seq(new int[]{ToneGenerator.TONE_DTMF_9, ToneGenerator.TONE_DTMF_5, ToneGenerator.TONE_DTMF_0}, 150); }
    public static void levelUp() { seq(new int[]{ToneGenerator.TONE_DTMF_1, ToneGenerator.TONE_DTMF_4, ToneGenerator.TONE_DTMF_7, ToneGenerator.TONE_DTMF_A}, 120); }
    public static void evolve() {
        seq(new int[]{ToneGenerator.TONE_DTMF_1, ToneGenerator.TONE_DTMF_3, ToneGenerator.TONE_DTMF_5, ToneGenerator.TONE_DTMF_7,
                ToneGenerator.TONE_DTMF_9, ToneGenerator.TONE_DTMF_A, ToneGenerator.TONE_DTMF_B, ToneGenerator.TONE_DTMF_C}, 120);
    }
}

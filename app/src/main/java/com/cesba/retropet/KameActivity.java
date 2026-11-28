package com.cesba.retropet;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

/** Minijuego 3: Kamehameha. Un marcador va y viene; toca en la zona verde para cargar el ataque (5 rondas, gana con 3 aciertos). */
public class KameActivity extends AppCompatActivity {
    private static final int ROUNDS = 5, NEED = 3;
    private GameState gs;
    private FrameLayout track;
    private View zone, marker;
    private TextView status, feedback;
    private Button fireBtn, startBtn;
    private boolean playing;
    private int round, hits;
    private float pos, dir = 1, speed, zoneStart, zoneFrac;
    private long lastT;
    private final Random rnd = new Random();
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Runnable loop = new Runnable() {
        @Override public void run() {
            if (!playing) return;
            long now = System.nanoTime();
            float dt = (now - lastT) / 1e9f;
            lastT = now;
            pos += dir * speed * dt;
            if (pos >= 1f) { pos = 1f; dir = -1; }
            if (pos <= 0f) { pos = 0f; dir = 1; }
            place();
            h.postDelayed(this, 16);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);
        root.addView(UI.tv(this, "🔥 Kamehameha", 22, UI.OR, true));
        root.addView(UI.tv(this, "Toca ¡KAMEHAMEHA! cuando el marcador blanco esté dentro de la zona verde. "
                + ROUNDS + " rondas, necesitas " + NEED + " aciertos. Cuesta 12 de energía. Cada ronda es más rápida.", 12, UI.WHITE, false));
        status = UI.tv(this, "", 14, UI.GRAY, true);
        status.setPadding(0, pad, 0, pad);
        root.addView(status);
        track = new FrameLayout(this);
        track.setBackgroundColor(0xFF12123A);
        zone = new View(this);
        zone.setBackgroundColor(0xFF2ECC71);
        marker = new View(this);
        marker.setBackgroundColor(UI.WHITE);
        track.addView(zone, new FrameLayout.LayoutParams(UI.dp(this, 60), UI.MATCH));
        track.addView(marker, new FrameLayout.LayoutParams(UI.dp(this, 8), UI.MATCH));
        root.addView(track, new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 80)));
        feedback = UI.tv(this, " ", 20, UI.OR, true);
        feedback.setGravity(android.view.Gravity.CENTER);
        feedback.setPadding(0, pad, 0, pad);
        root.addView(feedback, new LinearLayout.LayoutParams(UI.MATCH, UI.WRAP));
        fireBtn = UI.tile(this, "🔥", "¡KAMEHAMEHA!", UI.PURPLE, v -> fire());
        UI.enable(fireBtn, false);
        root.addView(fireBtn);
        startBtn = UI.btn(this, "▶ Comenzar", UI.OR, v -> start());
        root.addView(startBtn);
        root.addView(UI.btn(this, "Volver", UI.RED, v -> finish()));
        setContentView(UI.screen(this, root));
    }

    @Override
    protected void onResume() {
        super.onResume();
        gs = Game.get(this);
        if (gs == null) { finish(); return; }
        gs.applyTime(System.currentTimeMillis());
        if (!playing) status.setText("Mejor resultado: " + gs.bestKame + " de " + ROUNDS + " aciertos");
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (playing) { playing = false; h.removeCallbacks(loop); gs.finishMinigame(false, 2, 2); Game.save(this); UI.enable(startBtn, true); UI.enable(fireBtn, false); }
    }

    private void start() {
        if (playing) return;
        if (track.getWidth() == 0) { UI.toast(this, "Un momento..."); return; }
        String e = gs.startMinigame(12);
        if (e != null) { UI.toast(this, e); Sfx.err(); return; }
        Game.save(this);
        round = 0; hits = 0; playing = true;
        UI.enable(startBtn, false);
        UI.enable(fireBtn, true);
        feedback.setText(" ");
        newRound();
        lastT = System.nanoTime();
        h.post(loop);
    }

    private void newRound() {
        round++;
        speed = 0.8f + 0.25f * (round - 1);
        zoneFrac = 0.28f - 0.04f * (round - 1);
        zoneStart = rnd.nextFloat() * (1f - zoneFrac);
        int tw = track.getWidth();
        zone.getLayoutParams().width = Math.max(UI.dp(this, 20), (int) (tw * zoneFrac));
        zone.requestLayout();
        zone.setX(tw * zoneStart);
        status.setText("Ronda " + round + "/" + ROUNDS + "   Aciertos: " + hits);
    }

    private void place() {
        int tw = track.getWidth() - marker.getWidth();
        marker.setX(tw * pos);
    }

    private void fire() {
        if (!playing) return;
        float center = pos;                       // posición relativa del marcador
        float adj = center * (track.getWidth() - marker.getWidth()) + marker.getWidth() / 2f;
        float zs = track.getWidth() * zoneStart, ze = zs + zone.getLayoutParams().width;
        boolean hit = adj >= zs && adj <= ze;
        if (hit) { hits++; feedback.setText("¡PERFECTO! 🔥"); Sfx.coin(); }
        else { feedback.setText("¡Fallaste! 💨"); Sfx.err(); }
        if (round >= ROUNDS) { endGame(); return; }
        newRound();
    }

    private void endGame() {
        playing = false;
        h.removeCallbacks(loop);
        UI.enable(fireBtn, false);
        boolean win = hits >= NEED;
        if (hits > gs.bestKame) gs.bestKame = hits;
        int coins = win ? 8 + hits * 6 : 3 + hits;
        int xp = win ? 10 : 3;
        int got = gs.finishMinigame(win, coins, xp);
        Game.save(this);
        UI.enable(startBtn, true);
        status.setText("Mejor resultado: " + gs.bestKame + " de " + ROUNDS + " aciertos");
        if (win) Sfx.win(); else Sfx.lose();
        new AlertDialog.Builder(this)
                .setTitle(win ? "¡Victoria!" : "Derrota")
                .setMessage("Aciertos: " + hits + "/" + ROUNDS + "\nGanaste " + got + " monedas y " + xp + " XP."
                        + (win ? "\n🐉 ¡+1 Esfera del Dragón! (" + gs.dragonBalls + "/7)" : "\nEsferas del Dragón: " + gs.dragonBalls + "/7"))
                .setPositiveButton("Repetir", (d, w) -> start())
                .setNegativeButton("Salir", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }
}

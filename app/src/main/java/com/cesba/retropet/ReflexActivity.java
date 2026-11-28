package com.cesba.retropet;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

/** Minijuego 2: Orbes de Ki (reflejos con temporizador de 15 s; se gana con 10 aciertos). */
public class ReflexActivity extends AppCompatActivity {
    private static final int TIME_MS = 15000, GOAL = 10;
    private GameState gs;
    private FrameLayout area;
    private Button target, startBtn;
    private TextView status;
    private boolean playing;
    private int score;
    private long endAt;
    private final Random rnd = new Random();
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Runnable loop = new Runnable() {
        @Override public void run() {
            if (!playing) return;
            long left = endAt - System.currentTimeMillis();
            if (left <= 0) { endGame(); return; }
            status.setText("⏱ " + (left / 1000 + 1) + " s   ⚡ Aciertos: " + score + "/" + GOAL);
            long period = Math.max(450, 900 - score * 40);
            if ((TIME_MS - left) % period < 120 || target.getVisibility() != android.view.View.VISIBLE) moveTarget();
            h.postDelayed(this, 120);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);
        root.addView(UI.tv(this, "⚡ Orbes de Ki", 20, UI.OR, true));
        root.addView(UI.tv(this, "Toca los orbes de ki antes de que se muevan. Tienes 15 s y necesitas " + GOAL
                + " aciertos para ganar. Cuesta 15 de energía.", 12, UI.WHITE, false));
        status = UI.tv(this, "", 13, UI.GRAY, true);
        root.addView(status);
        area = new FrameLayout(this);
        area.setBackgroundColor(0xFF1C1C52);
        target = UI.btn(this, "⚡", UI.OR, v -> hit());
        target.setTextSize(24);
        target.setVisibility(android.view.View.INVISIBLE);
        area.addView(target, new FrameLayout.LayoutParams(UI.dp(this, 70), UI.dp(this, 70)));
        root.addView(area, new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 360)));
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
        if (!playing) status.setText("Mejor resultado: " + gs.bestReflex + " aciertos");
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (playing) { playing = false; h.removeCallbacks(loop); finishQuiet(); }
    }

    private void start() {
        if (playing) return;
        String e = gs.startMinigame(15);
        if (e != null) { UI.toast(this, e); return; }
        Game.save(this);
        score = 0; playing = true;
        endAt = System.currentTimeMillis() + TIME_MS;
        UI.enable(startBtn, false);
        target.setVisibility(android.view.View.VISIBLE);
        moveTarget();
        h.post(loop);
    }

    private void moveTarget() {
        int w = area.getWidth() - target.getWidth(), hh = area.getHeight() - target.getHeight();
        if (w <= 0 || hh <= 0) return;
        target.setX(rnd.nextInt(w));
        target.setY(rnd.nextInt(hh));
    }

    private void hit() {
        if (!playing) return;
        score++;
        moveTarget();
    }

    /** Si el jugador sale a mitad de partida se cuenta como derrota. */
    private void finishQuiet() {
        target.setVisibility(android.view.View.INVISIBLE);
        gs.finishMinigame(false, 2, 2);
        Game.save(this);
        UI.enable(startBtn, true);
    }

    private void endGame() {
        playing = false;
        h.removeCallbacks(loop);
        target.setVisibility(android.view.View.INVISIBLE);
        boolean win = score >= GOAL;
        if (score > gs.bestReflex) gs.bestReflex = score;
        int coins = win ? 15 + score * 2 : 2 + score;
        int xp = win ? 12 : 3;
        int got = gs.finishMinigame(win, coins, xp);
        if (win) Sfx.win(); else Sfx.lose();
        Game.save(this);
        UI.enable(startBtn, true);
        status.setText("Mejor resultado: " + gs.bestReflex + " aciertos");
        new AlertDialog.Builder(this)
                .setTitle(win ? "¡Victoria!" : "Derrota")
                .setMessage("Aciertos: " + score + "/" + GOAL + "\nGanaste " + got + " monedas y " + xp + " XP."
                        + (win ? "\n🐉 ¡+1 Esfera del Dragón! (" + gs.dragonBalls + "/7)" : "\nEsferas del Dragón: " + gs.dragonBalls + "/7"))
                .setPositiveButton("Repetir", (d, w) -> start())
                .setNegativeButton("Salir", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }
}

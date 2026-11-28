package com.cesba.retropet;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Minijuego 1: Memoria de las Esferas (6 parejas, máximo 14 movimientos). */
public class MemoryActivity extends AppCompatActivity {
    private static final int MAX_MOVES = 14;
    private static final String[] SYM = {"🔮", "🐉", "🍚", "☁️", "📡", "🌴"};
    private GameState gs;
    private final Button[] cards = new Button[12];
    private final String[] board = new String[12];
    private final boolean[] matched = new boolean[12];
    private int first = -1, moves, found;
    private boolean playing, lock;
    private TextView status;
    private Button startBtn;
    private final Handler h = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);
        root.addView(UI.tv(this, "🔮 Memoria de las Esferas", 20, UI.OR, true));
        root.addView(UI.tv(this, "Encuentra las 6 parejas en máximo " + MAX_MOVES + " movimientos. Cuesta 10 de energía. "
                + "Gana monedas y XP según tus movimientos.", 12, UI.WHITE, false));
        status = UI.tv(this, "", 13, UI.GRAY, true);
        status.setPadding(0, pad, 0, pad);
        root.addView(status);
        for (int r = 0; r < 3; r++) {
            Button[] rowBtns = new Button[4];
            for (int c = 0; c < 4; c++) {
                final int idx = r * 4 + c;
                Button bt = UI.btn(this, "❓", UI.CARD, v -> click(idx));
                bt.setTextSize(26);
                bt.setMinHeight(UI.dp(this, 80));
                cards[idx] = bt;
                rowBtns[c] = bt;
            }
            root.addView(UI.row(this, rowBtns));
        }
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
        status.setText(playing ? "Movimientos: " + moves + "/" + MAX_MOVES : "Mejor resultado: " + (gs.bestMemory == 0 ? "—" : gs.bestMemory + " movimientos"));
    }

    private void start() {
        if (playing) return;
        String e = gs.startMinigame(10);
        if (e != null) { UI.toast(this, e); return; }
        Game.save(this);
        List<String> l = new ArrayList<>();
        for (String s : SYM) { l.add(s); l.add(s); }
        Collections.shuffle(l);
        for (int i = 0; i < 12; i++) {
            board[i] = l.get(i); matched[i] = false;
            cards[i].setText("❓");
            cards[i].setAlpha(1f);
        }
        first = -1; moves = 0; found = 0; lock = false; playing = true;
        status.setText("Movimientos: 0/" + MAX_MOVES);
        UI.enable(startBtn, false);
    }

    private void click(int i) {
        if (!playing || lock || matched[i] || i == first) return;
        cards[i].setText(board[i]);
        if (first == -1) { first = i; return; }
        moves++;
        status.setText("Movimientos: " + moves + "/" + MAX_MOVES);
        final int a = first, bIdx = i;
        first = -1;
        if (board[a].equals(board[bIdx])) {
            matched[a] = matched[bIdx] = true;
            cards[a].setAlpha(0.5f); cards[bIdx].setAlpha(0.5f);
            found++;
            if (found == 6) finish(true);
            else if (moves >= MAX_MOVES) finish(false);
        } else {
            lock = true;
            h.postDelayed(() -> {
                cards[a].setText("❓"); cards[bIdx].setText("❓");
                lock = false;
                if (moves >= MAX_MOVES) finish(false);
            }, 700);
        }
    }

    private void finish(boolean win) {
        playing = false;
        int coins = win ? 10 + Math.max(0, MAX_MOVES - moves) * 3 : 3;
        int xp = win ? 12 : 3;
        if (win && (gs.bestMemory == 0 || moves < gs.bestMemory)) gs.bestMemory = moves;
        int got = gs.finishMinigame(win, coins, xp);
        if (win) Sfx.win(); else Sfx.lose();
        Game.save(this);
        UI.enable(startBtn, true);
        new AlertDialog.Builder(this)
                .setTitle(win ? "¡Victoria!" : "Derrota")
                .setMessage((win ? "Completaste el juego en " + moves + " movimientos." : "Se acabaron los movimientos.")
                        + "\nGanaste " + got + " monedas y " + xp + " XP."
                        + (win ? "\n🐉 ¡+1 Esfera del Dragón! (" + gs.dragonBalls + "/7)" : "\nEsferas del Dragón: " + gs.dragonBalls + "/7"))
                .setPositiveButton("Repetir", (d, w) -> start())
                .setNegativeButton("Salir", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }
}

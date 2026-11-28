package com.cesba.retropet;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/** 3 misiones diarias (se renuevan al cambiar el día) y 3 de logro (permanentes). */
public class MissionsActivity extends AppCompatActivity {
    private GameState gs;
    private LinearLayout list;
    private TextView coins;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);
        root.addView(UI.tv(this, "📜 Misiones", 22, UI.OR, true));
        coins = UI.tv(this, "", 14, UI.WHITE, true);
        root.addView(coins);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        root.addView(UI.btn(this, "Volver", UI.RED, v -> finish()));
        setContentView(UI.screen(this, root));
    }

    @Override
    protected void onResume() {
        super.onResume();
        gs = Game.get(this);
        if (gs == null) { finish(); return; }
        gs.applyTime(System.currentTimeMillis());
        render();
    }

    private void render() {
        list.removeAllViews();
        coins.setText("💰 " + gs.coins + " monedas");
        for (int pass = 0; pass < 2; pass++) {
            list.addView(UI.tv(this, pass == 0 ? "☀ Diarias" : "🏆 Logros", 16, UI.OR, true));
            for (GameState.Mission m : GameState.MISSIONS) {
                if (m.daily != (pass == 0)) continue;
                int p = gs.progress(m);
                boolean done = p >= m.target, claimed = gs.claimed.contains(m.id);
                LinearLayout card = UI.card(this);
                card.addView(UI.tv(this, m.desc, 14, UI.WHITE, true));
                ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
                bar.setMax(m.target);
                bar.setProgress(p);
                bar.setProgressTintList(ColorStateList.valueOf(done ? UI.GREEN : UI.OR));
                card.addView(bar, new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 10)));
                card.addView(UI.tv(this, "Avance " + p + "/" + m.target + " · Recompensa: " + m.coins + " 💰" + (m.xp > 0 ? " + " + m.xp + " XP" : ""), 12, UI.GRAY, false));
                String label = claimed ? "✔ Reclamada" : (done ? "Reclamar recompensa" : "En progreso");
                Button bt = UI.btn(this, label, claimed ? UI.GREEN : UI.OR, v -> {
                    String e = gs.claim(m);
                    UI.toast(this, e != null ? e : gs.msg);
                        if (e == null) Sfx.coin(); else Sfx.err();
                    Game.save(this);
                    render();
                });
                UI.enable(bt, done && !claimed);
                card.addView(bt);
                list.addView(card);
            }
        }
    }
}

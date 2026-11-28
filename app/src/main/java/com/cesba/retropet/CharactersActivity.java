package com.cesba.retropet;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

/** Colección de personajes obtenidos en combate. Se puede usar la apariencia de cualquiera como avatar. */
public class CharactersActivity extends AppCompatActivity {
    private GameState gs;
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);
        root.addView(UI.tv(this, "🧬 Personajes", 24, UI.OR, true));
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
        render();
    }

    private void render() {
        list.removeAllViews();
        list.addView(UI.tv(this, "Colección: " + gs.chars.size() + "/" + Roster.ALL.size()
                + " · Bono de ataque en combate: +" + (gs.chars.size() * 2) + "%\nDerrota rivales para desbloquearlos, o pide un deseo a Shenlong.", 12, UI.GRAY, false));
        addCard("🥋 Goku (base)", "Tu apariencia original de niño saiyan.", new Look(0, 0, 0, 0, 0, 0), true, 1);
        for (Roster.Fighter f : Roster.ALL)
            addCard(f.emoji + " " + f.name, f.desc, f.look, gs.chars.contains(f.id), f.minLevel);
    }

    private void addCard(String title, String desc, final Look look, boolean owned, int minLevel) {
        LinearLayout card = UI.card(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        FighterView fv = new FighterView(this);
        fv.set(look, !owned);
        card.addView(fv, new LinearLayout.LayoutParams(UI.dp(this, 80), UI.dp(this, 105)));
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(UI.dp(this, 8), 0, 0, 0);
        info.addView(UI.tv(this, owned ? title : "❓ ???", 16, UI.WHITE, true));
        info.addView(UI.tv(this, owned ? desc : "Derrótalo en combate (nivel " + minLevel + ").", 11, UI.GRAY, false));
        Button use = UI.btn(this, owned ? "Usar apariencia" : "🔒 Bloqueado", owned ? UI.GREEN : UI.GRAY, v -> {
            gs.applyLook(look);
            Game.save(this);
            Sfx.ok();
            UI.toast(this, "¡Apariencia aplicada! Puedes retocarla en Avatar.");
        });
        UI.enable(use, owned);
        info.addView(use);
        card.addView(info, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
        list.addView(card);
    }
}

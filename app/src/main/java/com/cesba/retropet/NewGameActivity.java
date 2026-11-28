package com.cesba.retropet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

/** Nueva partida: se elige el personaje (Son Goku) y se le asigna un nombre. */
public class NewGameActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        final String u = Auth.current(this);
        if (u == null) { startActivity(new Intent(this, LoginActivity.class)); finish(); return; }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 20);
        root.setPadding(pad, pad, pad, pad);
        TitleView logo = new TitleView(this);
        logo.setCompact(true);
        root.addView(logo, new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 64)));
        root.addView(UI.tv(this, "Nueva partida", 24, UI.OR, true));
        LinearLayout card = UI.card(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        FighterView fv = new FighterView(this);
        fv.set(new Look(0, 0, 0, 0, 0, 0), false);
        card.addView(fv, new LinearLayout.LayoutParams(UI.dp(this, 110), UI.dp(this, 150)));
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(UI.dp(this, 10), 0, 0, 0);
        info.addView(UI.tv(this, "🥋 Son Goku", 18, UI.WHITE, true));
        info.addView(UI.tv(this, "Niño saiyan con un apetito enorme y ganas de pelear.", 12, UI.GRAY, false));
        info.addView(UI.tv(this, "\nMecánicas propias:\n• Cámara de Gravedad\n• Esferas del Dragón", 12, 0xFFFFD740, false));
        card.addView(info, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
        root.addView(card);
        root.addView(UI.tv(this, "Ponle nombre a tu mascota:", 14, UI.WHITE, false));
        final EditText name = new EditText(this);
        name.setText("Goku");
        name.setTextColor(UI.WHITE);
        name.setSingleLine(true);
        root.addView(name);
        root.addView(UI.btn(this, "🐉 ¡Comenzar aventura!", UI.OR, v -> {
            String n = name.getText().toString().trim();
            if (n.isEmpty()) { UI.toast(this, "Escribe un nombre."); return; }
            Game.gs = GameState.create(u, n);
            Game.save(this);
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }));
        setContentView(UI.screen(this, root));
    }
}

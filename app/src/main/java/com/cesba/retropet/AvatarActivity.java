package com.cesba.retropet;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

/** Editor de avatar: piel, peinado, color de cabello, traje, accesorio y aura. Las opciones se desbloquean por nivel. */
public class AvatarActivity extends AppCompatActivity {
    private interface Pick { void pick(int i); }

    private GameState gs;
    private PetView pet;
    private LinearLayout list;
    private EditText nameEt;
    private Button soundBtn;
    private final Random rnd = new Random();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Sfx.init(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);
        root.addView(UI.tv(this, "🎨 Editor de avatar", 24, UI.OR, true));
        pet = new PetView(this);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 270));
        plp.setMargins(0, UI.dp(this, 6), 0, UI.dp(this, 6));
        root.addView(pet, plp);

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameEt = new EditText(this);
        nameEt.setTextColor(UI.WHITE);
        nameEt.setHint("Nombre");
        nameEt.setHintTextColor(UI.GRAY);
        nameEt.setSingleLine(true);
        nameRow.addView(nameEt, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
        nameRow.addView(UI.btn(this, "Guardar nombre", UI.GREEN, v -> {
            String n = nameEt.getText().toString().trim();
            if (n.isEmpty()) { UI.toast(this, "Escribe un nombre."); return; }
            gs.name = n;
            Game.save(this);
            Sfx.ok();
            UI.toast(this, "Nombre guardado.");
        }));
        root.addView(nameRow);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        soundBtn = UI.btn(this, "", 0xFF5B5B8F, v -> {
            Sfx.setOn(this, !Sfx.isOn());
            soundBtn.setText(Sfx.isOn() ? "🔊 Sonido: SÍ" : "🔇 Sonido: NO");
            Sfx.ok();
        });
        soundBtn.setText(Sfx.isOn() ? "🔊 Sonido: SÍ" : "🔇 Sonido: NO");
        root.addView(UI.row(this,
                UI.btn(this, "🎲 Aleatorio", UI.PURPLE, v -> randomize()),
                soundBtn));
        root.addView(UI.btn(this, "Listo", UI.OR, v -> finish()));
        setContentView(UI.screen(this, root));
    }

    @Override
    protected void onResume() {
        super.onResume();
        gs = Game.get(this);
        if (gs == null) { finish(); return; }
        pet.setGame(gs);
        if (nameEt.getText().length() == 0) nameEt.setText(gs.name);
        render();
    }

    private void render() {
        list.removeAllViews();
        category("🧑 Piel", Avatar.SKIN_N, Avatar.SKIN, Avatar.SKIN_LV, gs.skin, i -> gs.skin = i);
        category("💇 Peinado", Avatar.STYLE_N, null, Avatar.STYLE_LV, gs.hairStyle, i -> gs.hairStyle = i);
        category("🎨 Color de cabello", Avatar.HAIR_N, Avatar.HAIR, Avatar.HAIR_LV, gs.hairColor, i -> gs.hairColor = i);
        if (gs.evolution > 0)
            list.addView(UI.tv(this, "⚡ Tu forma evolucionada controla el color del cabello.", 11, 0xFFF1C40F, false));
        category("👕 Traje", Avatar.OUTFIT_N, Avatar.OUTFIT, Avatar.OUTFIT_LV, gs.outfit, i -> gs.outfit = i);
        category("🕶 Accesorio", Avatar.ACC_N, null, Avatar.ACC_LV, gs.accessory, i -> gs.accessory = i);
        category("🔥 Aura", Avatar.AURA_N, null, Avatar.AURA_LV, gs.auraSel, i -> gs.auraSel = i);
        list.addView(UI.tv(this, "Nivel " + gs.level() + ": sube de nivel para desbloquear más opciones.", 11, UI.GRAY, false));
        pet.invalidate();
    }

    private void category(String title, String[] names, int[] colors, int[] minLv, int current, Pick pick) {
        list.addView(UI.tv(this, title, 15, UI.OR, true));
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            boolean ok = gs.level() >= minLv[i];
            String label = ok ? names[i] : "🔒 Nv " + minLv[i];
            int bg = colors != null ? colors[i] : 0xFF3A3A8C;
            Button chip = UI.chip(this, label, ok ? bg : 0xFF2A2A55, i == current, ok, v -> {
                pick.pick(idx);
                Game.save(this);
                pet.burst("✨");
                Sfx.ok();
                render();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(UI.WRAP, UI.dp(this, 42));
            lp.setMargins(UI.dp(this, 3), UI.dp(this, 4), UI.dp(this, 3), UI.dp(this, 6));
            row.addView(chip, lp);
        }
        hs.addView(row);
        list.addView(hs);
    }

    private int rand(int[] minLv) {
        int i;
        do { i = rnd.nextInt(minLv.length); } while (minLv[i] > gs.level());
        return i;
    }

    private void randomize() {
        gs.skin = rand(Avatar.SKIN_LV);
        gs.hairStyle = rand(Avatar.STYLE_LV);
        gs.hairColor = rand(Avatar.HAIR_LV);
        gs.outfit = rand(Avatar.OUTFIT_LV);
        gs.accessory = rand(Avatar.ACC_LV);
        gs.auraSel = rand(Avatar.AURA_LV);
        Game.save(this);
        pet.burst("🎲");
        Sfx.ok();
        render();
    }
}

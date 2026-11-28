package com.cesba.retropet;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import androidx.appcompat.app.AppCompatActivity;

/** Habitación personalizable: 3 posiciones (pared, izquierda, derecha) con objetos comprados. */
public class RoomActivity extends AppCompatActivity {
    private GameState gs;
    private PetView pet;
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);
        root.addView(UI.tv(this, "🏠 Mi habitación", 22, UI.OR, true));
        pet = new PetView(this);
        pet.setShowSlots(true);
        root.addView(pet, new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 240)));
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
        pet.setGame(gs);
        render();
    }

    private void render() {
        list.removeAllViews();
        for (int s = 0; s < 3; s++) {
            list.addView(UI.tv(this, "Posición: " + Catalog.SLOT_NAMES[s], 16, UI.OR, true));
            for (Catalog.Item it : Catalog.ALL) {
                if (it.type != Catalog.DECO || it.slot != s) continue;
                LinearLayout card = UI.card(this);
                card.addView(UI.tv(this, it.emoji + " " + it.name, 14, UI.WHITE, true));
                final int slot = s;
                final String id = it.id;
                Button bt;
                if (gs.count(id) <= 0) {
                    bt = UI.btn(this, "🔒 No la tienes (cómprala en la tienda)", UI.GRAY, v -> { });
                    UI.enable(bt, false);
                } else if (id.equals(gs.equipped[slot])) {
                    bt = UI.btn(this, "Quitar", UI.RED, v -> { gs.unequip(slot); Game.save(this); pet.burst("✖"); render(); });
                } else {
                    bt = UI.btn(this, "Equipar", UI.GREEN, v -> {
                        String e = gs.equip(slot, id);
                        if (e != null) UI.toast(this, e);
                        else pet.burst("✨");
                        Game.save(this);
                        render();
                    });
                }
                card.addView(bt);
                list.addView(card);
            }
        }
        pet.invalidate();
    }
}

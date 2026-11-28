package com.cesba.retropet;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/** Tienda con precios, bloqueo por nivel/saldo e inventario. */
public class ShopActivity extends AppCompatActivity {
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
        root.addView(UI.tv(this, "🛒 Tienda", 22, UI.OR, true));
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
        coins.setText("💰 " + gs.coins + " monedas · Nivel " + gs.level());
        String[] titles = {"🍽 Comida", "🧴 Cuidado", "🏠 Decoración"};
        for (int t = 0; t < 3; t++) {
            list.addView(UI.tv(this, titles[t], 16, UI.OR, true));
            for (Catalog.Item it : Catalog.ALL) {
                if (it.type != t) continue;
                LinearLayout card = UI.card(this);
                card.addView(UI.tv(this, it.emoji + " " + it.name, 15, UI.WHITE, true));
                card.addView(UI.tv(this, it.desc, 12, UI.GRAY, false));
                card.addView(UI.tv(this, "Precio: " + it.price + " 💰   En inventario: " + gs.count(it.id), 12, UI.WHITE, false));
                final String id = it.id;
                Button buy;
                if (gs.level() < it.minLevel) {
                    buy = UI.btn(this, "🔒 Nivel " + it.minLevel, UI.GRAY, v -> { });
                    UI.enable(buy, false);
                } else if (it.type == Catalog.DECO && gs.count(id) > 0) {
                    buy = UI.btn(this, "✔ Comprada", UI.GREEN, v -> { });
                    UI.enable(buy, false);
                } else {
                    buy = UI.btn(this, "Comprar", UI.OR, v -> {
                        String e = gs.buy(id);
                        UI.toast(this, e != null ? e : gs.msg);
                        if (e == null) Sfx.coin(); else Sfx.err();
                        Game.save(this);
                        render();
                    });
                    UI.enable(buy, gs.coins >= it.price);
                }
                card.addView(buy);
                list.addView(card);
            }
        }
        list.addView(UI.tv(this, "🎒 Inventario", 16, UI.OR, true));
        LinearLayout inv = UI.card(this);
        boolean any = false;
        for (Catalog.Item it : Catalog.ALL) {
            int n = gs.count(it.id);
            if (n > 0) { inv.addView(UI.tv(this, it.emoji + " " + it.name + " x" + n, 13, UI.WHITE, false)); any = true; }
        }
        if (!any) inv.addView(UI.tv(this, "(vacío)", 13, UI.GRAY, false));
        list.addView(inv);
    }
}

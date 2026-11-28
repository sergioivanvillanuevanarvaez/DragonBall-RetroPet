package com.cesba.retropet;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/** Combate por turnos contra otros peleadores. Ganar da monedas, XP, una Esfera del Dragón y el personaje. */
public class BattleActivity extends AppCompatActivity {
    private static final int COST = 20;
    private GameState gs;
    private Battle battle;
    private Roster.Fighter opp;
    private LinearLayout selectBox, fightBox;
    private BattleView arena;
    private StatBar pHpBar, kiBar, oHpBar;
    private TextView log;
    private final Button[] act = new Button[5];
    private boolean busy;
    private final Handler h = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);
        root.addView(UI.tv(this, "⚔️ Combate", 24, UI.OR, true));

        selectBox = new LinearLayout(this);
        selectBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(selectBox);

        fightBox = new LinearLayout(this);
        fightBox.setOrientation(LinearLayout.VERTICAL);
        fightBox.setVisibility(android.view.View.GONE);
        LinearLayout bars = UI.card(this);
        pHpBar = new StatBar(this, "❤️", "Tu vida", UI.GREEN);
        kiBar = new StatBar(this, "🔥", "Tu ki", UI.BLUE);
        oHpBar = new StatBar(this, "💀", "Rival", UI.RED);
        bars.addView(pHpBar); bars.addView(kiBar); bars.addView(oHpBar);
        fightBox.addView(bars);
        arena = new BattleView(this);
        fightBox.addView(arena, new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 250)));
        log = UI.tv(this, "", 13, UI.WHITE, true);
        log.setPadding(UI.dp(this, 4), UI.dp(this, 8), UI.dp(this, 4), UI.dp(this, 8));
        log.setMinLines(2);
        fightBox.addView(log);
        act[0] = UI.tile(this, "👊", "Golpe", UI.OR, v -> onAction(0));
        act[1] = UI.tile(this, "🛡", "Defensa", UI.BLUE, v -> onAction(1));
        act[4] = UI.tile(this, "🌱", "Semilla", UI.GREEN, v -> onAction(4));
        act[2] = UI.tile(this, "🔥", "Kamehameha", UI.PURPLE, v -> onAction(2));
        act[3] = UI.tile(this, "💥", "Genkidama", 0xFFE84393, v -> onAction(3));
        fightBox.addView(UI.row(this, act[0], act[1], act[4]));
        fightBox.addView(UI.row(this, act[2], act[3]));
        fightBox.addView(UI.tv(this, "Kamehameha: 50 de ki · Genkidama: 100 de ki. Tu ataque sube entrenando y con cada personaje que consigues.", 11, UI.GRAY, false));
        root.addView(fightBox);

        root.addView(UI.btn(this, "Volver", UI.RED, v -> onBackPressed()));
        setContentView(UI.screen(this, root));
    }

    @Override
    protected void onResume() {
        super.onResume();
        gs = Game.get(this);
        if (gs == null) { finish(); return; }
        gs.applyTime(System.currentTimeMillis());
        if (battle == null) renderSelect();
    }

    @Override
    public void onBackPressed() {
        if (battle != null && !battle.over) {
            new AlertDialog.Builder(this).setTitle("¿Huir del combate?").setMessage("Contará como derrota.")
                    .setPositiveButton("Huir", (d, w) -> { battle.over = true; battle.win = false; end(); })
                    .setNegativeButton("Seguir peleando", null).show();
            return;
        }
        super.onBackPressed();
    }

    // ------------------------------------------------------------ selección de rival
    private void renderSelect() {
        selectBox.removeAllViews();
        fightBox.setVisibility(android.view.View.GONE);
        selectBox.setVisibility(android.view.View.VISIBLE);
        selectBox.addView(UI.tv(this, "Victorias: " + gs.battlesWon + " · Combates: " + gs.battlesPlayed
                + " · Personajes: " + gs.chars.size() + "/" + Roster.ALL.size()
                + "\nPelear cuesta " + COST + " de energía y se gana una Esfera del Dragón por victoria.", 12, UI.GRAY, false));
        for (final Roster.Fighter f : Roster.ALL) {
            boolean owned = gs.chars.contains(f.id);
            LinearLayout card = UI.card(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            FighterView fv = new FighterView(this);
            fv.set(f.look, !owned);
            card.addView(fv, new LinearLayout.LayoutParams(UI.dp(this, 80), UI.dp(this, 105)));
            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setPadding(UI.dp(this, 8), 0, 0, 0);
            info.addView(UI.tv(this, f.emoji + " " + f.name, 16, UI.WHITE, true));
            info.addView(UI.tv(this, f.desc, 11, UI.GRAY, false));
            info.addView(UI.tv(this, "❤ " + f.hp + "   ⚔ " + f.atk + "   🛡 " + f.def, 12, UI.WHITE, false));
            info.addView(UI.tv(this, "Premio: " + f.coins + " 💰 + " + f.xp + " XP" + (owned ? "  ✔ obtenido" : "  🔒 personaje"), 11, owned ? UI.GREEN : 0xFFF1C40F, false));
            boolean ok = gs.level() >= f.minLevel;
            Button fight = UI.btn(this, ok ? "⚔ Pelear" : "🔒 Nivel " + f.minLevel, ok ? UI.OR : UI.GRAY, v -> startFight(f));
            UI.enable(fight, ok);
            info.addView(fight);
            card.addView(info, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
            selectBox.addView(card);
        }
    }

    private void startFight(Roster.Fighter f) {
        String e = gs.startBattle(COST);
        if (e != null) { UI.toast(this, e); Sfx.err(); return; }
        Game.save(this);
        opp = f;
        battle = new Battle(gs, f);
        selectBox.setVisibility(android.view.View.GONE);
        fightBox.setVisibility(android.view.View.VISIBLE);
        arena.setLooks(Look.of(gs), f.look);
        arena.setStates(0, 0);
        busy = true;
        log.setText(battle.log);
        Sfx.ok();
        refreshBars();
        arena.banner("VS " + f.name.toUpperCase(), 0xFFFFD740, 900);
        h.postDelayed(() -> arena.banner("¡PELEA!", 0xFFFF5252, 700), 900);
        h.postDelayed(() -> { busy = false; if (battle != null) refreshBars(); }, 1600);
    }

    // ------------------------------------------------------------ combate
    private void refreshBars() {
        pHpBar.setValue(100f * battle.pHp / battle.pMax, battle.pHp + "/" + battle.pMax);
        kiBar.setValue(battle.pKi, battle.pKi + "/100");
        oHpBar.setValue(100f * battle.oHp / battle.oMax, battle.oHp + "/" + battle.oMax);
        boolean on = !busy && !battle.over;
        UI.enable(act[0], on);
        UI.enable(act[1], on);
        UI.enable(act[2], on && battle.pKi >= 50);
        UI.enable(act[3], on && battle.pKi >= 100);
        UI.enable(act[4], on && gs.count("semilla") > 0);
    }

    private void updateStates() {
        int ps = battle.pHp < battle.pMax * 0.3 ? 2 : 0, os = battle.oHp < battle.oMax * 0.3 ? 2 : 0;
        if (battle.over) { ps = battle.win ? 1 : 4; os = battle.win ? 4 : 1; }
        arena.setStates(ps, os);
    }

    private void onAction(int a) {
        if (busy || battle == null || battle.over) return;
        String e = battle.doPlayer(a);
        if (e != null) { UI.toast(this, e); Sfx.err(); return; }
        busy = true;
        Sfx.ok();
        log.setText(battle.log);
        refreshBars();
        if (a == 1 || a == 4) {
            arena.showText(true, a == 1 ? "🛡" : "💚", UI.GREEN, 1.2f);
            h.postDelayed(this::opponentTurn, 800);
        } else {
            final int dmg = battle.dmgToOpp;
            final boolean crit = battle.crit;
            arena.playAttack(true, a == 0 ? 0 : (a == 2 ? 1 : 2), () -> {
                arena.showText(false, "-" + dmg, crit ? 0xFFFFD740 : UI.WHITE, crit ? 1.5f : 1f);
                refreshBars();
                updateStates();
                if (battle.over) end(); else h.postDelayed(this::opponentTurn, 600);
            });
        }
    }

    private void opponentTurn() {
        if (battle == null || battle.over) return;
        battle.doOpponent();
        log.setText(battle.log);
        final int k = battle.oppKind, dmg = battle.dmgToPlayer;
        if (k == 1 || k == 2) {
            arena.showText(false, k == 1 ? "🛡" : "⚠", k == 1 ? UI.BLUE : UI.RED, 1.3f);
            busy = false;
            refreshBars();
        } else {
            arena.playAttack(false, k == 3 ? 2 : 0, () -> {
                arena.showText(true, "-" + dmg, UI.RED, k == 3 ? 1.5f : 1f);
                Sfx.err();
                refreshBars();
                updateStates();
                if (battle.over) end(); else { busy = false; refreshBars(); }
            });
        }
    }

    private void end() {
        final boolean win = battle.win;
        busy = true;
        arena.banner(win ? "K.O.!" : "DERROTA", win ? 0xFFFFD740 : 0xFF9AA0FF, 1500);
        updateStates();
        refreshBars();
        final String rew = gs.finishBattle(win, opp);
        Game.save(this);
        if (win) Sfx.win(); else Sfx.lose();
        h.postDelayed(() -> new AlertDialog.Builder(this)
                .setTitle(win ? "🏆 ¡VICTORIA!" : "💀 Derrota")
                .setMessage((win ? "Derrotaste a " : "Perdiste contra ") + opp.name + ".\n" + rew)
                .setCancelable(false)
                .setPositiveButton("Revancha", (d, w) -> { battle = null; renderSelect(); startFight(opp); })
                .setNeutralButton("Elegir rival", (d, w) -> { battle = null; renderSelect(); })
                .setNegativeButton("Salir", (d, w) -> finish())
                .show(), 1500);
    }
}

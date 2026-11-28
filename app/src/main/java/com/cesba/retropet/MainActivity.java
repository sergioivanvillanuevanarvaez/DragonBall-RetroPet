package com.cesba.retropet;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private GameState gs;
    private PetView pet;
    private TextView head, sub, coinsView, stateView, scouter;
    private BallsView ballsView;
    private int shownPower = -1;
    private StatBar xpBar;
    private final StatBar[] bars = new StatBar[5];
    private Button bBall;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (gs != null) { gs.applyTime(System.currentTimeMillis()); afterTick(); }
            h.postDelayed(this, 3000);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Auth.current(this) == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        Sfx.init(this);
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UI.dp(this, 12);
        root.setPadding(pad, pad, pad, pad);

        // logo
        TitleView logo = new TitleView(this);
        logo.setCompact(true);
        root.addView(logo, new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 64)));

        // encabezado
        LinearLayout top = UI.card(this);
        head = UI.tv(this, "", 19, UI.OR, true);
        sub = UI.tv(this, "", 11, UI.GRAY, false);
        coinsView = UI.tv(this, "", 13, UI.WHITE, true);
        xpBar = new StatBar(this, "⭐", "Experiencia", UI.PURPLE);
        top.addView(head);
        top.addView(sub);
        top.addView(coinsView);
        scouter = UI.tv(this, "", 12, 0xFF39FF14, true);
        GradientDrawable sg = new GradientDrawable();
        sg.setColor(0x2239FF14);
        sg.setCornerRadius(UI.dp(this, 8));
        sg.setStroke(UI.dp(this, 1), 0xFF39FF14);
        scouter.setBackground(sg);
        scouter.setPadding(UI.dp(this, 10), UI.dp(this, 6), UI.dp(this, 10), UI.dp(this, 6));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(UI.MATCH, UI.WRAP);
        slp.setMargins(0, UI.dp(this, 6), 0, UI.dp(this, 4));
        top.addView(scouter, slp);
        top.addView(xpBar);
        root.addView(top);
        ballsView = new BallsView(this);
        ballsView.setOnClickListener(v -> dragonDialog());
        root.addView(ballsView, new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 70)));

        // escena
        pet = new PetView(this);
        pet.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline o) {
                o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), UI.dp(MainActivity.this, 18));
            }
        });
        pet.setClipToOutline(true);
        pet.setOnClickListener(v -> {
            String e = gs.caress();
            if (e != null) { pet.setBubble(e, 1500); return; }
            pet.burst("❤️");
            Sfx.ok();
            afterTick();
        });
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(UI.MATCH, UI.dp(this, 290));
        plp.setMargins(0, UI.dp(this, 4), 0, UI.dp(this, 4));
        root.addView(pet, plp);
        stateView = UI.tv(this, "", 12, UI.WHITE, false);
        stateView.setPadding(UI.dp(this, 4), UI.dp(this, 2), UI.dp(this, 4), UI.dp(this, 6));
        root.addView(stateView);

        // estadísticas
        LinearLayout stats = UI.card(this);
        String[] icons = {"🍖", "😄", "⚡", "🛁", "❤️"};
        String[] names = {"Alimentación", "Felicidad", "Energía", "Higiene", "Salud"};
        int[] colors = {UI.OR, 0xFFF1C40F, UI.BLUE, 0xFF1ABC9C, UI.RED};
        for (int i = 0; i < 5; i++) {
            bars[i] = new StatBar(this, icons[i], names[i], colors[i]);
            stats.addView(bars[i]);
        }
        root.addView(stats);

        // acciones
        root.addView(UI.row(this,
                UI.tile(this, "🍚", "Alimentar", UI.OR, v -> feedDialog()),
                UI.tile(this, "🎮", "Jugar", UI.OR, v -> act(gs.play(), "🎮")),
                UI.tile(this, "💤", "Dormir", UI.OR, v -> sleep())));
        root.addView(UI.row(this,
                UI.tile(this, "🧼", "Bañar", UI.BLUE, v -> act(gs.bathe(), "🧼")),
                UI.tile(this, "💊", "Curar", UI.BLUE, v -> act(gs.cure(), "💊")),
                UI.tile(this, "🥋", "Entrenar", UI.BLUE, v -> trainDialog())));
        bBall = UI.tile(this, "🐉", "Esferas 0/7", UI.PURPLE, v -> dragonDialog());
        root.addView(UI.row(this,
                UI.tile(this, "🛒", "Tienda", UI.GREEN, v -> startActivity(new Intent(this, ShopActivity.class))),
                UI.tile(this, "🏠", "Habitación", UI.GREEN, v -> startActivity(new Intent(this, RoomActivity.class))),
                UI.tile(this, "📜", "Misiones", UI.GREEN, v -> startActivity(new Intent(this, MissionsActivity.class)))));
        root.addView(UI.row(this,
                UI.tile(this, "🎨", "Avatar", 0xFFE84393, v -> startActivity(new Intent(this, AvatarActivity.class))),
                UI.tile(this, "🧬", "Personajes", 0xFFE84393, v -> startActivity(new Intent(this, CharactersActivity.class))),
                UI.tile(this, "⚔️", "Combate", UI.RED, v -> startActivity(new Intent(this, BattleActivity.class)))));
        root.addView(UI.row(this,
                UI.tile(this, "🎲", "Minijuegos", UI.PURPLE, v -> miniDialog()),
                bBall,
                UI.tile(this, "🚪", "Salir", 0xFF5B5B8F, v -> {
                    Game.save(this);
                    Auth.logout(this);
                    gs = null;
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })));
        setContentView(UI.screen(this, root));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Auth.current(this) == null) return;
        gs = Game.get(this);
        if (gs == null) {
            startActivity(new Intent(this, NewGameActivity.class));
            finish();
            return;
        }
        Notif.cancel(this, Notif.ID_CRITICAL);
        gs.applyTime(System.currentTimeMillis());
        pet.setGame(gs);
        String bonus = gs.dailyBonus();
        afterTick();
        if (bonus != null) {
            Sfx.coin();
            pet.burst("💰");
            new AlertDialog.Builder(this).setTitle("🎁 ¡Recompensa diaria!").setMessage(bonus)
                    .setPositiveButton("¡A jugar!", null).show();
        }
        h.removeCallbacks(tick);
        h.postDelayed(tick, 3000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        h.removeCallbacks(tick);
        if (gs != null) { gs.applyTime(System.currentTimeMillis()); Game.save(this); }
    }

    /** Alertas locales: necesidad crítica y fin de descanso. */
    @Override
    protected void onStop() {
        super.onStop();
        if (gs == null) return;
        long now = System.currentTimeMillis();
        if (gs.sleepUntil > now)
            Notif.schedule(this, Notif.ID_SLEEP, gs.sleepUntil, "¡" + gs.name + " despertó!", "Terminó su descanso.");
        double k = gs.evolution == 2 ? 0.6 : 1.0;
        double mins = Math.min(Math.min((gs.food - 20) / (2.0 * k), (gs.hygiene - 20) / (1.0 * k)), (gs.happy - 20) / (1.2 * k));
        mins = Math.max(1, Math.min(mins, 720));
        Notif.schedule(this, Notif.ID_CRITICAL, now + (long) (mins * 60000), "⚠ " + gs.name + " necesita atención",
                "Su alimentación, higiene o felicidad está en nivel crítico.");
    }

    private void afterTick() {
        if (gs.wokeUp) { gs.wokeUp = false; UI.toast(this, gs.name + " despertó."); pet.burst("☀️"); }
        if (gs.levelUp) {
            gs.levelUp = false;
            UI.toast(this, "¡Subiste al nivel " + gs.level() + "!");
            pet.burst("⭐");
            pet.setBubble("¡Nivel " + gs.level() + "! 🎉", 3000);
            Sfx.levelUp();
        }
        String ev = gs.checkEvolution();
        if (ev != null) {
            pet.flash();
            Sfx.evolve();
            final String evf = ev;
            h.postDelayed(() -> { if (!isFinishing()) new AlertDialog.Builder(this).setTitle("⚡ ¡EVOLUCIÓN! ⚡").setMessage(evf).setPositiveButton("¡Genial!", null).show(); }, 2600);
        }
        Game.save(this);
        refresh();
    }

    private void refresh() {
        long now = System.currentTimeMillis();
        String evo = gs.evolution == 1 ? "Forma: Super Saiyan" : (gs.evolution == 2 ? "Forma: Ultra Instinto" : "Forma: Saiyan niño");
        head.setText(gs.name + " · Nivel " + gs.level());
        sub.setText(evo + (gs.streak > 1 ? " · 🔥 racha " + gs.streak : ""));
        ballsView.setCount(gs.dragonBalls);
        setPower(gs.power);
        coinsView.setText("💰 " + gs.coins + " monedas");
        xpBar.setValue(gs.xpProgress(), gs.level() >= 5 ? "MAX" : gs.xp + " XP");
        double[] v = {gs.food, gs.happy, gs.energy, gs.hygiene, gs.health};
        for (int i = 0; i < 5; i++) bars[i].setValue((float) v[i], null);
        String info = GameState.STATE_NAMES[gs.state(now)] + ": " + gs.stateMsg(now);
        if (gs.msg != null && !gs.msg.isEmpty()) info += "\n» " + gs.msg;
        stateView.setText(info);
        bBall.setText(UI.tile(this, "🐉", "Esferas " + gs.dragonBalls + "/7", UI.PURPLE, null).getText());
        pet.invalidate();
    }

    /** Scouter: el nivel de poder sube contando. */
    private void setPower(int target) {
        if (shownPower < 0 || shownPower == target) {
            shownPower = target;
            scouter.setText("SCOUTER ▸ NIVEL DE PODER: " + target);
            return;
        }
        ValueAnimator va = ValueAnimator.ofInt(shownPower, target);
        va.setDuration(900);
        va.addUpdateListener(a -> scouter.setText("SCOUTER ▸ NIVEL DE PODER: " + a.getAnimatedValue()));
        va.start();
        shownPower = target;
    }

    private void act(String err, String emoji) {
        if (err != null) { UI.toast(this, err); pet.setBubble("¡No puedo! 😅", 1500); Sfx.err(); return; }
        pet.burst(emoji);
        Sfx.ok();
        afterTick();
    }

    private void sleep() {
        String err = gs.sleep();
        act(err, "💤");
        if (err == null)
            Notif.schedule(this, Notif.ID_SLEEP, gs.sleepUntil, "¡" + gs.name + " despertó!", "Terminó su descanso.");
    }

    private void feedDialog() {
        final List<Catalog.Item> owned = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (Catalog.Item it : Catalog.ALL) {
            if (it.type == Catalog.FOOD && gs.count(it.id) > 0) {
                owned.add(it);
                labels.add(it.emoji + " " + it.name + " x" + gs.count(it.id));
            }
        }
        if (owned.isEmpty()) { UI.toast(this, "No tienes comida. Ve a la tienda."); Sfx.err(); return; }
        new AlertDialog.Builder(this).setTitle("¿Qué le das de comer?")
                .setItems(labels.toArray(new String[0]), (d, w) -> act(gs.feed(owned.get(w).id), owned.get(w).emoji))
                .show();
    }

    private void trainDialog() {
        final int[] g = {1, 5, 10};
        String[] o = {"Gravedad x1 (energía -12)", "Gravedad x5 (energía -20)", "Gravedad x10 (energía -30, nivel 3)"};
        new AlertDialog.Builder(this).setTitle("Cámara de Gravedad")
                .setItems(o, (d, w) -> act(gs.train(g[w]), "💪"))
                .show();
    }

    private void miniDialog() {
        String[] o = {"🔮 Memoria de las Esferas (energía -10)", "⚡ Orbes de Ki (energía -15)", "🔥 Kamehameha (energía -12)"};
        new AlertDialog.Builder(this).setTitle("Minijuegos")
                .setItems(o, (d, w) -> startActivity(new Intent(this,
                        w == 0 ? MemoryActivity.class : (w == 1 ? ReflexActivity.class : KameActivity.class))))
                .show();
    }

    private void dragonDialog() {
        if (gs.dragonBalls < 7) {
            new AlertDialog.Builder(this).setTitle("🐉 Esferas del Dragón")
                    .setMessage("Tienes " + gs.dragonBalls + "/7 esferas.\nCada minijuego o combate que ganes te da UNA esfera. Con las 7, Shenlong concede un deseo.")
                    .setPositiveButton("OK", null).show();
        } else {
            String[] o = {"Restaurar todas las estadísticas", "+300 monedas", "+150 de experiencia", "Desbloquear un personaje"};
            new AlertDialog.Builder(this).setTitle("¡Shenlong ha despertado!")
                    .setItems(o, (d, w) -> { gs.wish(w); pet.burst("🐉"); Sfx.win(); afterTick(); })
                    .show();
        }
    }
}

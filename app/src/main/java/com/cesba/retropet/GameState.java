package com.cesba.retropet;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Toda la lógica del juego y el estado persistente de la mascota. */
public class GameState {
    public static final long SLEEP_MS = 60000;                 // descanso de 1 minuto
    public static final int[] XP_LEVEL = {0, 50, 120, 220, 350}; // 5 niveles
    public static final String[] STATE_NAMES = {"Normal", "Feliz", "Triste", "Enfermo", "Dormido", "Hambriento"};

    public static class Mission {
        public final String id, desc;
        public final boolean daily;
        public final int target, coins, xp;
        Mission(String id, String desc, boolean daily, int target, int coins, int xp) {
            this.id = id; this.desc = desc; this.daily = daily; this.target = target; this.coins = coins; this.xp = xp;
        }
    }

    public static final Mission[] MISSIONS = {
            new Mission("d_feed", "Alimenta a tu mascota 3 veces", true, 3, 20, 8),
            new Mission("d_play", "Juega 2 veces (acción o minijuego)", true, 2, 20, 8),
            new Mission("d_train", "Entrena 2 veces", true, 2, 25, 10),
            new Mission("d_fight", "Gana 1 combate", true, 1, 30, 10),
            new Mission("a_level", "Alcanza el nivel 4", false, 4, 100, 0),
            new Mission("a_wins", "Gana 5 minijuegos", false, 5, 80, 20),
            new Mission("a_buy", "Compra 5 objetos en la tienda", false, 5, 60, 15),
            new Mission("a_fight", "Gana 3 combates", false, 3, 90, 25)
    };

    public String user, name, day = "", msg = "";
    public double food = 80, happy = 80, energy = 80, hygiene = 80, health = 100;
    public long lastUpdate, sleepUntil, readyAt;
    public int coins = 60, xp = 0, power = 0;
    public int feedCount, careCount, trainCount, dailyFeed, dailyPlay, dailyTrain, wins, purchases;
    public int evolution = 0;      // 0 = ninguna, 1 = Guerrero (Super Saiyan), 2 = Sabio (Ultra Instinto)
    public int dragonBalls = 0, ballProgress = 0, bestMemory = 0, bestReflex = 0;
    public boolean wokeUp = false, levelUp = false;
    // avatar personalizable
    public int skin = 0, hairStyle = 0, hairColor = 0, outfit = 0, accessory = 0, auraSel = 0;
    public int streak = 0, bestKame = 0;
    public String bonusDay = "";
    public long caressAt = 0;
    public int dailyFight = 0, battlesWon = 0, battlesPlayed = 0;
    public Set<String> chars = new HashSet<>();
    public Map<String, Integer> inv = new HashMap<>();
    public String[] equipped = new String[3];
    public Set<String> claimed = new HashSet<>();

    public static GameState create(String user, String name) {
        GameState g = new GameState();
        g.user = user;
        g.name = name;
        g.lastUpdate = System.currentTimeMillis();
        g.inv.put("arroz", 2);
        g.inv.put("jabon", 1);
        g.inv.put("medicina", 1);
        g.checkDay();
        return g;
    }

    // ---------- tiempo real ----------
    /** Aplica el deterioro/recuperación acumulado desde la última actualización (minuto a minuto). */
    public void applyTime(long now) {
        if (lastUpdate == 0) lastUpdate = now;
        long dt = now - lastUpdate;
        if (dt <= 0) return;
        long t = lastUpdate;
        long end = Math.min(now, lastUpdate + 3L * 24 * 3600 * 1000); // máximo 3 días
        double k = evolution == 2 ? 0.6 : 1.0; // la ruta Sabio gasta más lento
        while (t < end) {
            long step = Math.min(60000L, end - t);
            double m = step / 60000.0;
            boolean sl = (t + step / 2) < sleepUntil;
            if (sl) {
                energy += 40 * m; health += 10 * m;
                food -= 1.0 * m * k; hygiene -= 0.5 * m * k; happy -= 0.3 * m * k;
            } else {
                food -= 2.0 * m * k; happy -= 1.2 * m * k; energy -= 0.8 * m * k; hygiene -= 1.0 * m * k;
                if (food < 20 || hygiene < 20) health -= 1.5 * m;
                else if (food > 50 && hygiene > 50 && happy > 40) health += 0.5 * m;
            }
            clamp();
            t += step;
        }
        if (sleepUntil > 0 && now >= sleepUntil) {
            sleepUntil = 0;
            wokeUp = true;
            msg = name + " despertó descansado.";
        }
        lastUpdate = now;
        checkDay();
    }

    private void clamp() {
        food = Math.max(0, Math.min(100, food));
        happy = Math.max(0, Math.min(100, happy));
        energy = Math.max(0, Math.min(100, energy));
        hygiene = Math.max(0, Math.min(100, hygiene));
        health = Math.max(0, Math.min(100, health));
    }

    public void checkDay() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        if (!today.equals(day)) {
            dailyFeed = 0; dailyPlay = 0; dailyTrain = 0; dailyFight = 0;
            claimed.removeIf(s -> s.startsWith("d_"));
            day = today;
        }
    }

    // ---------- estados ----------
    public int state(long now) {
        if (now < sleepUntil) return 4;
        if (health < 35 || hygiene < 15) return 3;
        if (food < 25) return 5;
        if (happy < 35) return 2;
        if (happy >= 75 && food >= 50 && energy >= 30) return 1;
        return 0;
    }

    public String stateMsg(long now) {
        switch (state(now)) {
            case 1: return "¡Está feliz y con ganas de entrenar!";
            case 2: return "Está triste: necesita jugar o recibir cariño.";
            case 3: return "Se siente mal. Báñalo o dale medicina.";
            case 4: return "Zzz... está descansando.";
            case 5: return "¡Tiene mucha hambre! Dale de comer.";
            default: return "Todo tranquilo. ¿Entrenamos un poco?";
        }
    }

    // ---------- nivel y experiencia ----------
    public int level() {
        int l = 1;
        for (int i = 1; i < XP_LEVEL.length; i++) if (xp >= XP_LEVEL[i]) l = i + 1;
        return l;
    }

    public int xpProgress() {
        int l = level();
        if (l >= XP_LEVEL.length) return 100;
        int a = XP_LEVEL[l - 1], b = XP_LEVEL[l];
        return (xp - a) * 100 / (b - a);
    }

    public void addXp(int n) {
        int before = level();
        xp += n;
        if (level() > before) levelUp = true;
    }

    // ---------- inventario ----------
    public int count(String id) {
        Integer n = inv.get(id);
        return n == null ? 0 : n;
    }

    private void use(String id) {
        int n = count(id) - 1;
        if (n <= 0) inv.remove(id); else inv.put(id, n);
    }

    private void apply(Catalog.Item it) {
        food += it.dFood; happy += it.dHappy; energy += it.dEnergy; hygiene += it.dHyg; health += it.dHealth;
        clamp();
    }

    private String basic(long now) {
        if (now < sleepUntil) return name + " está dormido. Espera a que despierte.";
        return null;
    }

    // ---------- acciones (devuelven null si salió bien, o el motivo del error) ----------
    public String feed(String id) {
        long now = System.currentTimeMillis();
        String e = basic(now); if (e != null) return e;
        Catalog.Item it = Catalog.get(id);
        if (it == null || it.type != Catalog.FOOD) return "Eso no se puede comer.";
        if (count(id) <= 0) return "No tienes " + it.name + ". Cómprala en la tienda.";
        if (food >= 98) return name + " no tiene hambre.";
        use(id); apply(it);
        feedCount++; dailyFeed++; careCount++;
        addXp(4);
        msg = name + " disfrutó " + it.name + " " + it.emoji + ". Alimentación +" + it.dFood + ".";
        return null;
    }

    public String play() {
        long now = System.currentTimeMillis();
        String e = basic(now); if (e != null) return e;
        if (now < readyAt) return "Espera " + ((readyAt - now) / 1000 + 1) + " s para volver a jugar.";
        if (energy < 15) return "Está muy cansado para jugar (energía menor a 15).";
        energy -= 15; happy += 20; food -= 4; hygiene -= 4;
        dailyPlay++; readyAt = now + 6000;
        addXp(3); clamp();
        msg = "¡" + name + " se divirtió! Felicidad +20, energía -15.";
        return null;
    }

    public String sleep() {
        long now = System.currentTimeMillis();
        if (now < sleepUntil) return name + " ya está dormido.";
        if (energy >= 90) return name + " no tiene sueño (energía 90 o más).";
        sleepUntil = now + SLEEP_MS;
        careCount++;
        msg = name + " se durmió. Despertará en 1 minuto.";
        return null;
    }

    public String bathe() {
        long now = System.currentTimeMillis();
        String e = basic(now); if (e != null) return e;
        if (count("jabon") <= 0) return "No tienes jabón. Cómpralo en la tienda.";
        if (hygiene >= 95) return name + " ya está limpio.";
        use("jabon"); apply(Catalog.get("jabon"));
        careCount++; addXp(4);
        msg = name + " se bañó. Higiene +45.";
        return null;
    }

    public String cure() {
        long now = System.currentTimeMillis();
        String e = basic(now); if (e != null) return e;
        if (count("medicina") <= 0) return "No tienes medicina. Cómprala en la tienda.";
        if (health >= 90) return name + " no necesita medicina.";
        use("medicina"); apply(Catalog.get("medicina"));
        careCount++; addXp(5);
        msg = name + " tomó su medicina. Salud +40.";
        return null;
    }

    /** MECÁNICA EXCLUSIVA 1: Cámara de Gravedad (x1, x5, x10). */
    public String train(int g) {
        long now = System.currentTimeMillis();
        String e = basic(now); if (e != null) return e;
        if (now < readyAt) return "Espera " + ((readyAt - now) / 1000 + 1) + " s para volver a entrenar.";
        if (g == 10 && level() < 3) return "La gravedad x10 se desbloquea en el nivel 3.";
        if (g > 1 && health < 40) return "Con poca salud solo puede entrenar con gravedad x1.";
        int cost = 10 + 2 * g;
        if (energy < cost) return "Necesita " + cost + " de energía para esa gravedad.";
        if (food < 15) return name + " tiene demasiada hambre para entrenar.";
        energy -= cost; food -= 8 + g; hygiene -= 8; happy += 5;
        int gain = (int) (10 * g * (evolution == 1 ? 1.5 : 1.0));
        power += gain; trainCount++; dailyTrain++;
        readyAt = now + 5000;
        addXp(5 + g / 2); clamp();
        msg = "Entrenó en gravedad x" + g + ": poder de pelea +" + gain + ".";
        return null;
    }

    // ---------- minijuegos ----------
    public String startMinigame(int cost) {
        long now = System.currentTimeMillis();
        String e = basic(now); if (e != null) return e;
        if (energy < cost) return "Energía insuficiente (necesitas " + cost + ").";
        energy -= cost; clamp();
        return null;
    }

    public int finishMinigame(boolean win, int coinsGain, int xpGain) {
        int c = (int) Math.round(coinsGain * (evolution == 1 ? 1.25 : 1.0));
        coins += c;
        happy += win ? 15 : 3;
        dailyPlay++;
        if (win) {
            wins++;
            if (dragonBalls < 7) dragonBalls++; // cada victoria = 1 esfera
        }
        addXp(xpGain); clamp();
        return c;
    }

    // ---------- tienda y habitación ----------
    public String buy(String id) {
        Catalog.Item it = Catalog.get(id);
        if (it == null) return "Objeto inexistente.";
        if (level() < it.minLevel) return "Se desbloquea en el nivel " + it.minLevel + ".";
        if (it.type == Catalog.DECO && count(id) > 0) return "Ya tienes esta decoración.";
        if (coins < it.price) return "Monedas insuficientes.";
        coins -= it.price;
        inv.put(id, count(id) + 1);
        purchases++;
        msg = "Compraste " + it.name + " " + it.emoji + ".";
        return null;
    }

    public String equip(int slot, String id) {
        Catalog.Item it = Catalog.get(id);
        if (it == null || it.type != Catalog.DECO || it.slot != slot) return "Ese objeto no va en esta posición.";
        if (count(id) <= 0) return "No posees ese objeto.";
        equipped[slot] = id;
        return null;
    }

    public void unequip(int slot) {
        equipped[slot] = null;
    }

    // ---------- misiones ----------
    public int progress(Mission m) {
        int p;
        switch (m.id) {
            case "d_feed": p = dailyFeed; break;
            case "d_play": p = dailyPlay; break;
            case "d_train": p = dailyTrain; break;
            case "d_fight": p = dailyFight; break;
            case "a_fight": p = battlesWon; break;
            case "a_level": p = level(); break;
            case "a_wins": p = wins; break;
            default: p = purchases; break;
        }
        return Math.min(p, m.target);
    }

    public String claim(Mission m) {
        if (claimed.contains(m.id)) return "Ya reclamaste esta recompensa.";
        if (progress(m) < m.target) return "La misión aún no está completa.";
        claimed.add(m.id);
        coins += m.coins;
        addXp(m.xp);
        msg = "Misión cumplida: +" + m.coins + " monedas.";
        return null;
    }

    // ---------- evolución ----------
    /**
     * REGLA DE EVOLUCIÓN: al llegar al nivel 4 se compara el historial.
     * Guerrero = entrenamientos + minijuegos ganados + combates ganados; Sabio = cuidados (alimentar, bañar, curar, dormir).
     * Gana el mayor; en empate decide el promedio de bienestar (>= 70 Sabio, si no Guerrero).
     */
    public String checkEvolution() {
        if (evolution != 0 || level() < 4) return null;
        int warrior = trainCount + wins + battlesWon, sage = careCount;
        double avg = (food + happy + energy + hygiene + health) / 5.0;
        if (warrior > sage) evolution = 1;
        else if (sage > warrior) evolution = 2;
        else evolution = avg >= 70 ? 2 : 1;
        if (evolution == 1)
            return name + " siguió la ruta del GUERRERO (entrenamiento " + warrior + " vs cuidados " + sage
                    + ").\n¡Ahora es SUPER SAIYAN!\nVentaja: +50% poder al entrenar y +25% monedas en minijuegos.";
        return name + " siguió la ruta del SABIO (cuidados " + sage + " vs entrenamiento " + warrior
                + ").\n¡Alcanzó el ULTRA INSTINTO!\nVentaja: sus necesidades bajan 40% más lento.";
    }

    // ---------- MECÁNICA EXCLUSIVA 2: Esferas del Dragón ----------
    public void wish(int w) {
        if (dragonBalls < 7) return;
        dragonBalls = 0;
        if (w == 0) { food = happy = energy = hygiene = health = 100; msg = "Shenlong restauró todas las estadísticas."; }
        else if (w == 1) { coins += 300; msg = "Shenlong te concedió 300 monedas."; }
        else if (w == 3) {
            java.util.List<Roster.Fighter> lock = new java.util.ArrayList<>();
            for (Roster.Fighter f : Roster.ALL) if (!chars.contains(f.id)) lock.add(f);
            if (lock.isEmpty()) { coins += 300; msg = "Ya tienes a todos los personajes: +300 monedas."; }
            else { Roster.Fighter f = lock.get(new java.util.Random().nextInt(lock.size())); chars.add(f.id); msg = "Shenlong te concedió a " + f.name + "."; }
        }
        else { addXp(150); msg = "Shenlong te concedió 150 puntos de experiencia."; }
    }

    // ---------- combate ----------
    public boolean consume(String id) {
        if (count(id) <= 0) return false;
        use(id);
        return true;
    }

    public String startBattle(int cost) {
        long now = System.currentTimeMillis();
        String e = basic(now); if (e != null) return e;
        if (health < 20) return name + " está muy débil para pelear (salud menor a 20).";
        if (energy < cost) return "Energía insuficiente (necesitas " + cost + ").";
        energy -= cost; clamp();
        return null;
    }

    /** Aplica el resultado del combate. Devuelve el texto de recompensas. */
    public String finishBattle(boolean win, Roster.Fighter f) {
        battlesPlayed++;
        hygiene -= 10; food -= 8;
        StringBuilder sb = new StringBuilder();
        if (win) {
            battlesWon++; dailyFight++;
            coins += f.coins;
            happy += 15;
            addXp(f.xp);
            sb.append("+").append(f.coins).append(" monedas, +").append(f.xp).append(" XP");
            if (dragonBalls < 7) { dragonBalls++; sb.append("\n🐉 ¡+1 Esfera del Dragón! (").append(dragonBalls).append("/7)"); }
            if (chars.add(f.id)) sb.append("\n🎉 ¡NUEVO PERSONAJE DESBLOQUEADO: ").append(f.name).append("!");
        } else {
            health -= 8; happy -= 10; coins += 5; addXp(3);
            sb.append("+5 monedas, +3 XP. Salud -8.");
        }
        clamp();
        return sb.toString();
    }

    public void applyLook(Look l) {
        skin = l.skin; hairStyle = l.hairStyle; hairColor = l.hairColor;
        outfit = l.outfit; accessory = l.accessory; auraSel = l.aura;
    }

    // ---------- extras ----------
    /** Caricia: al tocar a la mascota sube un poco la felicidad. */
    public String caress() {
        long now = System.currentTimeMillis();
        if (now < sleepUntil) return "Zzz... no lo despiertes.";
        if (now < caressAt) return "Déjalo respirar un momento.";
        caressAt = now + 2500;
        happy = Math.min(100, happy + 2);
        msg = "¡A " + name + " le encantan las caricias!";
        return null;
    }

    private static String fmt(Date d) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d);
    }

    /** Recompensa por entrar cada día; crece con la racha (máx. 7 días). Devuelve null si ya se cobró hoy. */
    public String dailyBonus() {
        String today = fmt(new Date());
        if (today.equals(bonusDay)) return null;
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -1);
        streak = fmt(cal.getTime()).equals(bonusDay) ? streak + 1 : 1;
        bonusDay = today;
        int c = 10 + 5 * Math.min(streak - 1, 6);
        coins += c;
        return "Racha de " + streak + (streak == 1 ? " día" : " días") + " seguidos.\n+" + c + " monedas.";
    }

    // ---------- persistencia ----------
    public void save(Context c) {
        try {
            JSONObject o = new JSONObject();
            o.put("name", name); o.put("food", food); o.put("happy", happy); o.put("energy", energy);
            o.put("hygiene", hygiene); o.put("health", health);
            o.put("lastUpdate", lastUpdate); o.put("sleepUntil", sleepUntil); o.put("readyAt", readyAt);
            o.put("coins", coins); o.put("xp", xp); o.put("power", power);
            o.put("feedCount", feedCount); o.put("careCount", careCount); o.put("trainCount", trainCount);
            o.put("dailyFeed", dailyFeed); o.put("dailyPlay", dailyPlay); o.put("dailyTrain", dailyTrain);
            o.put("wins", wins); o.put("purchases", purchases); o.put("evolution", evolution);
            o.put("dragonBalls", dragonBalls); o.put("ballProgress", ballProgress);
            o.put("bestMemory", bestMemory); o.put("bestReflex", bestReflex); o.put("day", day);
            o.put("skin", skin); o.put("hairStyle", hairStyle); o.put("hairColor", hairColor);
            o.put("outfit", outfit); o.put("accessory", accessory); o.put("auraSel", auraSel);
            o.put("dailyFight", dailyFight); o.put("battlesWon", battlesWon); o.put("battlesPlayed", battlesPlayed);
            JSONArray ch = new JSONArray();
            for (String x : chars) ch.put(x);
            o.put("chars", ch);
            o.put("streak", streak); o.put("bestKame", bestKame); o.put("bonusDay", bonusDay);
            JSONObject iv = new JSONObject();
            for (Map.Entry<String, Integer> en : inv.entrySet()) iv.put(en.getKey(), en.getValue());
            o.put("inv", iv);
            JSONArray eq = new JSONArray();
            for (String s : equipped) eq.put(s == null ? "" : s);
            o.put("eq", eq);
            JSONArray cl = new JSONArray();
            for (String s : claimed) cl.put(s);
            o.put("claimed", cl);
            c.getSharedPreferences("retropet_saves", Context.MODE_PRIVATE).edit().putString("save_" + user, o.toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    public static GameState load(Context c, String user) {
        String s = c.getSharedPreferences("retropet_saves", Context.MODE_PRIVATE).getString("save_" + user, null);
        if (s == null) return null;
        try {
            JSONObject o = new JSONObject(s);
            GameState g = new GameState();
            g.user = user;
            g.name = o.optString("name", "Goku");
            g.food = o.optDouble("food", 80); g.happy = o.optDouble("happy", 80);
            g.energy = o.optDouble("energy", 80); g.hygiene = o.optDouble("hygiene", 80);
            g.health = o.optDouble("health", 100);
            g.lastUpdate = o.optLong("lastUpdate", System.currentTimeMillis());
            g.sleepUntil = o.optLong("sleepUntil", 0); g.readyAt = o.optLong("readyAt", 0);
            g.coins = o.optInt("coins", 60); g.xp = o.optInt("xp", 0); g.power = o.optInt("power", 0);
            g.feedCount = o.optInt("feedCount"); g.careCount = o.optInt("careCount"); g.trainCount = o.optInt("trainCount");
            g.dailyFeed = o.optInt("dailyFeed"); g.dailyPlay = o.optInt("dailyPlay"); g.dailyTrain = o.optInt("dailyTrain");
            g.wins = o.optInt("wins"); g.purchases = o.optInt("purchases"); g.evolution = o.optInt("evolution");
            g.dragonBalls = o.optInt("dragonBalls"); g.ballProgress = o.optInt("ballProgress");
            g.bestMemory = o.optInt("bestMemory"); g.bestReflex = o.optInt("bestReflex");
            g.day = o.optString("day", "");
            g.skin = o.optInt("skin"); g.hairStyle = o.optInt("hairStyle"); g.hairColor = o.optInt("hairColor");
            g.outfit = o.optInt("outfit"); g.accessory = o.optInt("accessory"); g.auraSel = o.optInt("auraSel");
            g.dailyFight = o.optInt("dailyFight"); g.battlesWon = o.optInt("battlesWon"); g.battlesPlayed = o.optInt("battlesPlayed");
            JSONArray ch = o.optJSONArray("chars");
            if (ch != null) for (int i = 0; i < ch.length(); i++) g.chars.add(ch.optString(i));
            g.streak = o.optInt("streak"); g.bestKame = o.optInt("bestKame"); g.bonusDay = o.optString("bonusDay", "");
            JSONObject iv = o.optJSONObject("inv");
            if (iv != null) {
                java.util.Iterator<String> it = iv.keys();
                while (it.hasNext()) { String k = it.next(); g.inv.put(k, iv.optInt(k)); }
            }
            JSONArray eq = o.optJSONArray("eq");
            if (eq != null) for (int i = 0; i < 3 && i < eq.length(); i++) {
                String v = eq.optString(i, "");
                g.equipped[i] = v.isEmpty() ? null : v;
            }
            JSONArray cl = o.optJSONArray("claimed");
            if (cl != null) for (int i = 0; i < cl.length(); i++) g.claimed.add(cl.optString(i));
            return g;
        } catch (JSONException e) {
            return null;
        }
    }
}

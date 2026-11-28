package com.cesba.retropet;

import java.util.ArrayList;
import java.util.List;

/** Rivales de combate. Al derrotarlos se desbloquean como personajes de la colección. */
public class Roster {
    public static class Fighter {
        public final String id, name, emoji, desc;
        public final int minLevel, hp, atk, def, coins, xp;
        public final Look look;

        Fighter(String id, String name, String emoji, String desc, int minLevel, int hp, int atk, int def, int coins, int xp, Look look) {
            this.id = id; this.name = name; this.emoji = emoji; this.desc = desc; this.minLevel = minLevel;
            this.hp = hp; this.atk = atk; this.def = def; this.coins = coins; this.xp = xp; this.look = look;
        }
    }

    public static final List<Fighter> ALL = new ArrayList<>();

    static {
        ALL.add(new Fighter("krilin", "Krilin", "🥋", "Rápido y valiente, el mejor amigo del héroe.", 1, 70, 8, 3, 25, 20, new Look(0, 3, 0, 0, 0, 0)));
        ALL.add(new Fighter("yamcha", "Yamcha", "🐺", "Ex bandido del desierto con golpes veloces.", 1, 90, 11, 4, 30, 24, new Look(1, 1, 0, 4, 0, 0)));
        ALL.add(new Fighter("raditz", "Raditz", "👾", "Saiyan guerrero de larga melena.", 2, 130, 16, 6, 45, 32, new Look(1, 1, 0, 2, 2, 0)));
        ALL.add(new Fighter("piccolo", "Piccolo", "👽", "Namekiano estratega, muy resistente.", 2, 170, 20, 9, 55, 40, new Look(3, 3, 0, 3, 0, 3)));
        ALL.add(new Fighter("vegeta", "Vegeta", "👑", "El orgulloso príncipe de los Saiyan.", 3, 220, 26, 11, 75, 50, new Look(0, 0, 0, 1, 2, 1)));
        ALL.add(new Fighter("freezer", "Freezer", "😈", "Emperador del universo, cruel y poderoso.", 4, 290, 31, 13, 100, 62, new Look(4, 3, 0, 5, 0, 2)));
        ALL.add(new Fighter("cell", "Cell", "🪲", "El androide perfecto, con cola y todo.", 5, 340, 36, 15, 130, 75, new Look(3, 2, 4, 2, 4, 3)));
        ALL.add(new Fighter("broly", "Broly", "💥", "El Saiyan legendario. Pelea muy duro.", 5, 420, 42, 18, 180, 100, new Look(0, 1, 4, 2, 0, 3)));
    }

    public static Fighter get(String id) {
        for (Fighter f : ALL) if (f.id.equals(id)) return f;
        return null;
    }
}

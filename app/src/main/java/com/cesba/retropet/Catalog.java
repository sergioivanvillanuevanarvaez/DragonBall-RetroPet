package com.cesba.retropet;

import java.util.ArrayList;
import java.util.List;

/** Catálogo de objetos de la tienda (2 alimentos + semilla, 2 cuidados, 6 decoraciones). */
public class Catalog {
    public static final int FOOD = 0, CARE = 1, DECO = 2;
    public static final int SLOT_WALL = 0, SLOT_LEFT = 1, SLOT_RIGHT = 2;
    public static final String[] SLOT_NAMES = {"Pared", "Izquierda", "Derecha"};

    public static class Item {
        public final String id, name, emoji, desc;
        public final int type, price, minLevel, slot;
        public int dFood, dHappy, dEnergy, dHyg, dHealth;

        Item(String id, String name, String emoji, int type, int price, int minLevel, int slot, String desc) {
            this.id = id; this.name = name; this.emoji = emoji; this.type = type;
            this.price = price; this.minLevel = minLevel; this.slot = slot; this.desc = desc;
        }

        Item fx(int food, int happy, int energy, int hyg, int health) {
            dFood = food; dHappy = happy; dEnergy = energy; dHyg = hyg; dHealth = health;
            return this;
        }
    }

    public static final List<Item> ALL = new ArrayList<>();

    static {
        ALL.add(new Item("arroz", "Arroz caliente", "🍚", FOOD, 10, 1, -1, "Alimentación +25, felicidad +3").fx(25, 3, 0, 0, 0));
        ALL.add(new Item("carne", "Carne asada", "🍖", FOOD, 20, 1, -1, "Alimentación +40, felicidad +10, energía +5").fx(40, 10, 5, 0, 0));
        ALL.add(new Item("semilla", "Semilla del Ermitaño", "🌱", FOOD, 60, 2, -1, "Alimentación +30, energía +30, salud +20").fx(30, 10, 30, 0, 20));
        ALL.add(new Item("jabon", "Jabón", "🧼", CARE, 15, 1, -1, "Higiene +45 (felicidad -5, energía -5)").fx(0, -5, -5, 45, 0));
        ALL.add(new Item("medicina", "Medicina", "💊", CARE, 30, 1, -1, "Salud +40 (felicidad -5)").fx(0, -5, 0, 0, 40));
        ALL.add(new Item("shenlong", "Póster de Shenlong", "🐉", DECO, 50, 1, SLOT_WALL, "Decoración de pared"));
        ALL.add(new Item("amanecer", "Amanecer en Kame House", "🌅", DECO, 40, 1, SLOT_WALL, "Decoración de pared"));
        ALL.add(new Item("esfera", "Esfera del Dragón", "🔮", DECO, 45, 1, SLOT_LEFT, "Decoración izquierda"));
        ALL.add(new Item("nube", "Nube Voladora", "☁️", DECO, 80, 4, SLOT_LEFT, "Decoración izquierda (nivel 4)"));
        ALL.add(new Item("radar", "Radar del Dragón", "📡", DECO, 60, 2, SLOT_RIGHT, "Decoración derecha (nivel 2)"));
        ALL.add(new Item("palmera", "Palmera de la isla", "🌴", DECO, 35, 3, SLOT_RIGHT, "Decoración derecha (nivel 3)"));
    }

    public static Item get(String id) {
        if (id == null) return null;
        for (Item i : ALL) if (i.id.equals(id)) return i;
        return null;
    }
}

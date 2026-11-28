package com.cesba.retropet;

/** Apariencia de un luchador (índices de Avatar). */
public class Look {
    public int skin, hairStyle, hairColor, outfit, accessory, aura, evo;

    public Look(int skin, int hairStyle, int hairColor, int outfit, int accessory, int aura) {
        this.skin = skin; this.hairStyle = hairStyle; this.hairColor = hairColor;
        this.outfit = outfit; this.accessory = accessory; this.aura = aura;
    }

    public static Look of(GameState g) {
        Look l = new Look(g.skin, g.hairStyle, g.hairColor, g.outfit, g.accessory, g.auraSel);
        l.evo = g.evolution;
        return l;
    }
}

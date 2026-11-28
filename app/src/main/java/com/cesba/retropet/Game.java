package com.cesba.retropet;

import android.content.Context;

/** Acceso global a la partida del usuario con sesión iniciada. */
public class Game {
    public static GameState gs;

    public static GameState get(Context c) {
        String u = Auth.current(c);
        if (u == null) return null;
        if (gs == null || !u.equals(gs.user)) gs = GameState.load(c, u);
        return gs;
    }

    public static void save(Context c) {
        if (gs != null) gs.save(c);
    }

    public static void clear() {
        gs = null;
    }
}

package com.cesba.retropet;

import android.content.Context;
import android.content.SharedPreferences;
import java.security.MessageDigest;

/** Cuentas locales (funciona sin Internet). La contraseña se guarda con hash SHA-256. */
public class Auth {
    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("retropet_auth", Context.MODE_PRIVATE);
    }

    private static String hash(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(("retropet90:" + s).getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return s;
        }
    }

    public static String register(Context c, String u, String p) {
        u = u.trim().toLowerCase();
        if (u.length() < 3) return "El usuario debe tener al menos 3 caracteres.";
        if (p.length() < 4) return "La contraseña debe tener al menos 4 caracteres.";
        if (sp(c).contains("pw_" + u)) return "Ese usuario ya existe.";
        sp(c).edit().putString("pw_" + u, hash(p)).putString("session", u).apply();
        return null;
    }

    public static String login(Context c, String u, String p) {
        u = u.trim().toLowerCase();
        String h = sp(c).getString("pw_" + u, null);
        if (h == null || !h.equals(hash(p))) return "Usuario o contraseña incorrectos.";
        sp(c).edit().putString("session", u).apply();
        return null;
    }

    public static String current(Context c) {
        return sp(c).getString("session", null);
    }

    public static void logout(Context c) {
        sp(c).edit().remove("session").apply();
        Game.clear();
    }
}

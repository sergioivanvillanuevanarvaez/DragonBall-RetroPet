package com.cesba.retropet;

import java.util.Random;

/** Lógica del combate por turnos (sin interfaz). */
public class Battle {
    public final Roster.Fighter opp;
    private final GameState gs;
    private final Random r = new Random();
    public int pHp, pMax, pKi, oHp, oMax;
    public double pAtk, pDef;
    public boolean pGuard, oGuard, oCharging, over, win;
    public String log = "";
    public int dmgToOpp, dmgToPlayer, oppKind;   // oppKind: 0 golpe, 1 se cubre, 2 carga, 3 ataque devastador
    public boolean crit;

    public Battle(GameState g, Roster.Fighter f) {
        gs = g; opp = f;
        int lvl = g.level();
        pMax = (int) (80 + 20 * lvl + g.health * 0.5);
        pHp = pMax; pKi = 30;
        double bonus = 1 + 0.02 * g.chars.size(); // cada personaje coleccionado da +2 % de ataque
        pAtk = (10 + 3 * lvl + g.power / 20.0) * bonus * (g.evolution == 1 ? 1.25 : 1.0);
        pDef = (4 + 2 * lvl) * (g.evolution == 2 ? 1.25 : 1.0);
        oMax = oHp = f.hp;
        log = "¡" + f.name + " te desafía! Elige tu movimiento.";
    }

    private int hit(double mult) {
        double d = pAtk * mult * (0.85 + 0.3 * r.nextDouble()) - opp.def * 0.6;
        crit = r.nextInt(10) == 0;
        if (crit) d *= 1.5;
        return (int) Math.max(3, d);
    }

    /** a: 0 golpe, 1 defender, 2 kamehameha, 3 genkidama, 4 semilla. Devuelve error o null. */
    public String doPlayer(int a) {
        if (over) return "El combate terminó.";
        int dmg = 0;
        crit = false;
        dmgToOpp = 0;
        switch (a) {
            case 0:
                dmg = hit(1.0); pKi = Math.min(100, pKi + 15);
                log = "👊 ¡Golpeas a " + opp.name + "!";
                break;
            case 1:
                pGuard = true; pKi = Math.min(100, pKi + 25);
                log = "🛡 Te cubres y recuperas ki.";
                break;
            case 2:
                if (pKi < 50) return "Necesitas 50 de ki.";
                pKi -= 50; dmg = hit(2.0);
                log = "🔥 ¡KAME... HAME... HAAA!";
                break;
            case 3:
                if (pKi < 100) return "Necesitas 100 de ki.";
                pKi -= 100; dmg = hit(3.4);
                log = "💥 ¡GENKIDAMA!";
                break;
            default:
                if (!gs.consume("semilla")) return "No tienes Semillas del Ermitaño.";
                int heal = (int) (pMax * 0.4);
                pHp = Math.min(pMax, pHp + heal);
                log = "🌱 Comes una semilla y recuperas " + heal + " de vida.";
        }
        if (dmg > 0) {
            if (oGuard) { dmg = (int) (dmg * 0.4); oGuard = false; }
            oHp -= dmg;
            dmgToOpp = dmg;
            log += " -" + dmg + (crit ? " ¡CRÍTICO!" : "");
            if (oHp <= 0) { oHp = 0; over = true; win = true; }
        }
        return null;
    }

    public void doOpponent() {
        if (over) return;
        dmgToPlayer = 0;
        int dmg = 0;
        if (oCharging) {
            oppKind = 3; oCharging = false;
            dmg = (int) Math.max(4, opp.atk * 2.0 * (0.9 + 0.2 * r.nextDouble()) - pDef * 0.6);
            log = "💢 ¡" + opp.name + " libera su ataque devastador!";
        } else {
            double x = r.nextDouble();
            if (x < 0.2) {
                oppKind = 2; oCharging = true;
                log = "⚠ " + opp.name + " carga un ataque devastador. ¡Defiéndete!";
            } else if (x < 0.35) {
                oppKind = 1; oGuard = true;
                log = "🛡 " + opp.name + " se cubre.";
            } else {
                oppKind = 0;
                dmg = (int) Math.max(2, opp.atk * (0.85 + 0.3 * r.nextDouble()) - pDef * 0.6);
                log = "👊 " + opp.name + " te golpea.";
            }
        }
        if (dmg > 0) {
            if (pGuard) dmg = (int) Math.max(1, dmg * 0.4);
            pHp -= dmg;
            dmgToPlayer = dmg;
            log += " -" + dmg;
            if (pHp <= 0) { pHp = 0; over = true; win = false; }
        }
        pGuard = false;
        pKi = Math.min(100, pKi + 5);
    }
}

package com.cesba.retropet;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/** Programa alertas locales con AlarmManager (alarmas inexactas: no requieren permiso especial). */
public class Notif {
    public static final int ID_SLEEP = 1, ID_CRITICAL = 2;

    private static PendingIntent pi(Context c, int id, String t, String x) {
        Intent i = new Intent(c, NotifReceiver.class);
        i.putExtra("t", t);
        i.putExtra("x", x);
        i.putExtra("id", id);
        return PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    public static void schedule(Context c, int id, long at, String title, String text) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.set(AlarmManager.RTC_WAKEUP, at, pi(c, id, title, text));
    }

    public static void cancel(Context c, int id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pi(c, id, "", ""));
    }
}

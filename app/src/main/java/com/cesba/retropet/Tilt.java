package com.cesba.retropet;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/** Inclinación suavizada del celular (-1..1) para el efecto parallax 3D. */
public class Tilt implements SensorEventListener {
    public static float x, y;
    private static final Tilt I = new Tilt();
    private int users;
    private SensorManager sm;

    public static void start(Context c) {
        if (I.users++ == 0) {
            I.sm = (SensorManager) c.getApplicationContext().getSystemService(Context.SENSOR_SERVICE);
            Sensor a = I.sm == null ? null : I.sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (a != null) I.sm.registerListener(I, a, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    public static void stop() {
        if (--I.users <= 0) {
            I.users = 0;
            if (I.sm != null) I.sm.unregisterListener(I);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        float nx = Math.max(-1f, Math.min(1f, -e.values[0] / 5f));
        float ny = Math.max(-1f, Math.min(1f, (e.values[1] - 7f) / 4f));
        x += (nx - x) * 0.08f;
        y += (ny - y) * 0.08f;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }
}

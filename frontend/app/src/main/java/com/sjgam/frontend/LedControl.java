package com.sjgam.frontend;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.FileOutputStream;

public final class LedControl {
    public static final String LED_PATH = "/sys/class/leds/joycon-led/brightness";
    private static final String PREFS = "sjgam_control";
    private static final String KEY_LED_ON = "led_on";

    private LedControl() {
    }

    public static void write(boolean on) throws Exception {
        FileOutputStream output = new FileOutputStream(LED_PATH);
        output.write((on ? "255" : "0").getBytes());
        output.close();
    }

    public static void save(Context context, boolean on) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_LED_ON, on).commit();
    }

    public static void restore(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_LED_ON)) return;
        try {
            write(prefs.getBoolean(KEY_LED_ON, false));
        } catch (Exception e) {
        }
    }
}

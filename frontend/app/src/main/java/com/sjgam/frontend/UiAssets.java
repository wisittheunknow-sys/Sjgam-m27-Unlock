package com.sjgam.frontend;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

final class UiAssets {
    static final String DIR = "/mnt/external_sd/UI";
    private static final String CONFIG = DIR + "/config.ini";

    private final Map<String, String> values = new HashMap<String, String>();

    private UiAssets() {
    }

    static UiAssets loadConfig() {
        UiAssets config = new UiAssets();
        File file = new File(CONFIG);
        if (!file.isFile()) return config;
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || line.startsWith(";")) continue;
                int equals = line.indexOf('=');
                if (equals < 0) continue;
                String key = line.substring(0, equals).trim().toLowerCase();
                if (!config.values.containsKey(key)) {
                    config.values.put(key, line.substring(equals + 1).trim());
                }
            }
        } catch (Exception ignored) {
            // Un config.ini invalide ne doit pas empêcher l'affichage.
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (Exception ignored) { }
            }
        }
        return config;
    }

    String string(String key, String defaultValue) {
        String value = values.get(key);
        return value == null ? defaultValue : value;
    }

    int integer(String key, int defaultValue, int minValue, int maxValue) {
        String value = values.get(key);
        if (value == null) return defaultValue;
        try {
            return Math.max(minValue, Math.min(maxValue, Integer.parseInt(value)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    float decimal(String key, float defaultValue, float minValue, float maxValue) {
        String value = values.get(key);
        if (value == null) return defaultValue;
        try {
            return Math.max(minValue, Math.min(maxValue, Float.parseFloat(value)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    static File find(String name) {
        File png = new File(DIR, name + ".png");
        if (png.isFile()) return png;
        File jpg = new File(DIR, name + ".jpg");
        return jpg.isFile() ? jpg : null;
    }

    static Bitmap decode(String name) {
        File file = find(name);
        return file == null ? null : BitmapFactory.decodeFile(file.getAbsolutePath());
    }
}

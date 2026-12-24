package com.sjgam.frontend;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class RecentRoms {
    private static final String PREFS = "recent_roms";
    private static final String KEY_ENTRIES = "entries";
    private static final int MAX_ENTRIES = 6;

    public static class Entry {
        public final String platform;
        public final String platformLabel;
        public final String name;
        public final String path;

        Entry(String platform, String platformLabel, String name, String path) {
            this.platform = platform;
            this.platformLabel = platformLabel;
            this.name = name;
            this.path = path;
        }
    }

    private RecentRoms() {
    }

    public static List<Entry> get(Context context) {
        List<Entry> entries = new ArrayList<Entry>();
        String json = preferences(context).getString(KEY_ENTRIES, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                String platform = item.optString("platform");
                String path = item.optString("path");
                if (platform.isEmpty() || path.isEmpty()) continue;
                entries.add(new Entry(
                        platform,
                        item.optString("platformLabel", platform),
                        item.optString("name", path),
                        path));
            }
        } catch (JSONException ignored) {
            // Un historique invalide ne doit jamais empêcher le launcher de démarrer.
        }
        return entries;
    }

    public static void record(Context context, Platform platform, RomScanner.Rom rom) {
        String path = rom.file.getAbsolutePath();
        List<Entry> entries = get(context);
        for (int i = entries.size() - 1; i >= 0; i--) {
            if (entries.get(i).path.equals(path)) entries.remove(i);
        }
        entries.add(0, new Entry(platform.name, platform.label, rom.name, path));
        while (entries.size() > MAX_ENTRIES) entries.remove(entries.size() - 1);

        JSONArray array = new JSONArray();
        for (Entry entry : entries) {
            JSONObject item = new JSONObject();
            try {
                item.put("platform", entry.platform);
                item.put("platformLabel", entry.platformLabel);
                item.put("name", entry.name);
                item.put("path", entry.path);
                array.put(item);
            } catch (JSONException ignored) {
                // JSONObject.put ne devrait pas échouer avec ces chaînes simples.
            }
        }
        preferences(context).edit().putString(KEY_ENTRIES, array.toString()).apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}

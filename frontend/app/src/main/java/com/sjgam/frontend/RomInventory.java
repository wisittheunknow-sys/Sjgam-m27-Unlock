package com.sjgam.frontend;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RomInventory {
    public static class ScanResult {
        public final int added;
        public final int removed;
        public final boolean initial;

        ScanResult(int added, int removed, boolean initial) {
            this.added = added;
            this.removed = removed;
            this.initial = initial;
        }
    }

    private static volatile List<Platform> platforms = null;
    private static final String PREFS = "rom_inventory";
    private static final String KEY = "known_roms";

    public static ScanResult scan(Context ctx) {
        platforms = PlatformScanner.scan();
        // collect all rom paths
        Set<String> current = new HashSet<String>();
        for (Platform p : platforms) {
            if (!p.hasRoms()) continue;
            for (RomScanner.Rom r : RomScanner.scan(p)) {
                current.add(r.file.getAbsolutePath());
            }
        }
        // compare with previous
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Set<String> known = sp.getStringSet(KEY, new HashSet<String>());
        boolean initial = known.isEmpty();
        Set<String> added = new HashSet<String>(current);
        added.removeAll(known);
        Set<String> removed = new HashSet<String>(known);
        removed.removeAll(current);
        if (!added.isEmpty() || !removed.isEmpty()) {
            // store updated list
            sp.edit().putStringSet(KEY, current).apply();
        }
        return new ScanResult(added.size(), removed.size(), initial);
    }

    public static List<Platform> getPlatforms() {
        // Au démarrage, le launcher HOME peut scanner avant que la SD soit montée.
        // Dans ce cas, on réessaie au lieu de conserver indéfiniment une liste vide.
        if (platforms == null || platforms.isEmpty()) platforms = PlatformScanner.scan();
        return platforms;
    }
}

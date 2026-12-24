package com.sjgam.frontend;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Titres lisibles d'un dossier de ROM, lus dans titles.txt :
 *   mslug2t = Metal Slug 2 Turbo
 * La clé est le nom de fichier sans extension (insensible à la casse).
 */
final class Titles {
    static final String FILE = "titles.txt";

    private Titles() {
    }

    static Map<String, String> load(File dir) {
        Map<String, String> titles = new HashMap<String, String>();
        File file = new File(dir, FILE);
        if (!file.isFile()) return titles;
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int equals = line.indexOf('=');
                if (equals <= 0) continue;
                String key = line.substring(0, equals).trim().toLowerCase();
                String title = line.substring(equals + 1).trim();
                if (!key.isEmpty() && !title.isEmpty()) titles.put(key, title);
            }
        } catch (Exception ignored) {
            // Un fichier de titres invalide ne doit pas empêcher d'afficher la liste.
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (Exception ignored) { }
            }
        }
        return titles;
    }
}

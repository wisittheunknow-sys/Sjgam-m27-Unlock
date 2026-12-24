package com.sjgam.frontend;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class RomScanner {
    public static class Rom {
        /** Titre affiché : celui de titles.txt, sinon le nom de fichier sans extension. */
        public final String name;
        /** Nom de fichier sans extension : sert aux jaquettes et au cœur. */
        public final String stem;
        public final File file;

        public Rom(String name, String stem, File file) {
            this.name = name;
            this.stem = stem;
            this.file = file;
        }
    }

    public static List<Rom> scan(Platform plat) {
        List<Rom> list = new ArrayList<Rom>();
        if (plat == null) return list;
        File dir = new File(plat.romPath);
        if (!dir.isDirectory()) return list;
        File[] files = dir.listFiles();
        if (files == null) return list;
        Arrays.sort(files);
        Map<String, String> titles = Titles.load(dir);
        for (File f : files) {
            if (f.isFile() && plat.matchesExt(f.getName())) {
                String stem = stemOf(f);
                String title = titles.get(stem.toLowerCase());
                list.add(new Rom(title != null ? title : stem, stem, f));
            }
        }
        return list;
    }

    public static String stemOf(File file) {
        String n = file.getName();
        int dot = n.lastIndexOf('.');
        return dot > 0 ? n.substring(0, dot) : n;
    }
}

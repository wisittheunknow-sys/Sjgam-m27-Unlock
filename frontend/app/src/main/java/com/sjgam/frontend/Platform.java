package com.sjgam.frontend;

import java.io.File;

public class Platform {
    public String name;       // folder name
    public String label;
    public String iconPath;   // absolute path to icon
    public String bgPath;
    public String romPath;    // absolute
    public String imgPath;    // absolute (may not exist)
    public String extList;    // "gba|agb|..."

    public boolean hasRoms() {
        File d = new File(romPath);
        if (!d.isDirectory()) return false;
        File[] fs = d.listFiles();
        if (fs == null) return false;
        for (File f : fs) {
            if (f.isFile() && matchesExt(f.getName())) return true;
        }
        return false;
    }

    public boolean matchesExt(String name) {
        if (extList == null || extList.isEmpty()) return true;
        String low = name.toLowerCase();
        for (String e : extList.split("\\|")) {
            if (low.endsWith("." + e.toLowerCase())) return true;
        }
        return false;
    }
}

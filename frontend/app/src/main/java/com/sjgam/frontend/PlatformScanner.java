package com.sjgam.frontend;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class PlatformScanner {
    private static final String UI_ROOT = "/mnt/external_sd/UI";
    private static final String ROM_ROOT = "/mnt/external_sd/Roms";

    public static List<Platform> scan() {
        List<Platform> list = new ArrayList<Platform>();
        File base = new File(ROM_ROOT);
        if (!base.isDirectory()) return list;
        File[] dirs = base.listFiles();
        if (dirs == null) return list;
        Arrays.sort(dirs, new Comparator<File>() {
            public int compare(File a, File b) {
                int order = Platforms.orderOf(a.getName()) - Platforms.orderOf(b.getName());
                if (order != 0) return order;
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });

        File ui = new File(UI_ROOT);
        File uiBackground = existingFile(ui, "background.png", "background.jpg");
        for (File d : dirs) {
            if (!d.isDirectory()) continue;
            File[] romFiles = d.listFiles();
            if (romFiles == null) continue;
            boolean hasFiles = false;
            for (File f : romFiles) {
                if (f.isFile()) { hasFiles = true; break; }
            }
            if (!hasFiles) continue;

            Platform p = new Platform();
            p.name = d.getName();
            p.label = d.getName();
            if (p.name.equalsIgnoreCase("GBA")) p.label = "Gameboy";
            p.romPath = d.getAbsolutePath();

            File uiIcon = existingFile(new File(ui, "icons"), d.getName() + ".png",
                    d.getName() + ".jpg", "default.png", "default.jpg");
            if (uiIcon != null) p.iconPath = uiIcon.getAbsolutePath();

            File platformBackground = existingFile(new File(d, "Images"), "BG.png", "BG.jpg", "bg.png", "bg.jpg");
            if (platformBackground != null) p.bgPath = platformBackground.getAbsolutePath();
            else if (uiBackground != null) p.bgPath = uiBackground.getAbsolutePath();

            // Les jaquettes restent dans le dossier Images de chaque plateforme.
            // L'ordre de recherche est .jpg puis .png, avec le même nom que la ROM.
            p.imgPath = new File(d, "Images").getAbsolutePath();

            p.extList = Platforms.extensionsFor(d.getName());
            list.add(p);
        }
        return list;
    }

    private static File existingFile(File directory, String... names) {
        if (directory == null || !directory.isDirectory()) return null;
        String[] files = directory.list();
        if (files == null) return null;
        for (String name : names) {
            for (String file : files) {
                if (file.equalsIgnoreCase(name)) {
                    File candidate = new File(directory, file);
                    if (candidate.isFile()) return candidate;
                }
            }
        }
        return null;
    }
}

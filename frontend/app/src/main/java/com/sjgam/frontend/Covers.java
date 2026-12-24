package com.sjgam.frontend;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

final class Covers {
    private Covers() {
    }

    /**
     * Recherche la jaquette d'une ROM dans le dossier Images de la plateforme :
     * nom exact, puis nom normalisé, puis inclusion. Si une seule image existe,
     * elle sert de repli lorsque allowSingleFallback est vrai.
     */
    static File find(File directory, String romName, boolean allowSingleFallback) {
        if (directory == null || !directory.isDirectory()) return null;
        File[] files = directory.listFiles();
        if (files == null) return null;
        List<File> images = new ArrayList<File>();
        for (File file : files) {
            if (!file.isFile()) continue;
            String lower = file.getName().toLowerCase();
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")
                    || lower.endsWith(".gif") || lower.endsWith(".webp")) {
                images.add(file);
            }
        }
        if (images.isEmpty()) return null;

        for (File image : images) {
            if (stem(image).equalsIgnoreCase(romName)) return image;
        }

        String normalizedRom = normalize(romName);
        for (File image : images) {
            if (normalize(stem(image)).equals(normalizedRom)) return image;
        }

        for (File image : images) {
            String normalizedImage = normalize(stem(image));
            if (normalizedImage.contains(normalizedRom) || normalizedRom.contains(normalizedImage)) {
                return image;
            }
        }

        if (allowSingleFallback && images.size() == 1) return images.get(0);
        return null;
    }

    private static String stem(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(0, dot) : name;
    }

    private static String normalize(String value) {
        if (value == null) return "";
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isLetterOrDigit(c)) result.append(Character.toLowerCase(c));
        }
        return result.toString();
    }
}

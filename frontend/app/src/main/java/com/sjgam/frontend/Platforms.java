package com.sjgam.frontend;

import java.util.Arrays;
import java.util.List;

/**
 * Table unique des plateformes connues : nom de dossier, cœur RetroArch ou
 * émulateur autonome, extensions acceptées et ordre d'affichage.
 * Ajouter une plateforme = une seule ligne ici.
 */
final class Platforms {
    private static final String CORE_DIR = "/data/data/com.retroarch.ra32/cores/";
    private static final int UNORDERED = 1000;
    private static final String DEFAULT_EXTENSIONS = "zip";

    static final class Spec {
        final String[] names;
        final int order;
        final String extensions;
        final String core;
        final String packageName;
        final String activity;

        Spec(String[] names, int order, String extensions, String core, String packageName, String activity) {
            this.names = names;
            this.order = order;
            this.extensions = extensions;
            this.core = core;
            this.packageName = packageName;
            this.activity = activity;
        }

        boolean matches(String lowerName) {
            for (String name : names) {
                if (name.equals(lowerName)) return true;
            }
            return false;
        }
    }

    private static final List<Spec> TABLE = Arrays.asList(
            libretro(0, "zip", "mame2003_plus_libretro_android.so", "mame", "arcade"),
            libretro(0, "zip", "fbneo_libretro_android.so", "fbneo"),
            libretro(1, "a26|bin|zip", "stella_libretro_android.so", "atari2600", "a2600"),
            libretro(2, "atr|atx|bin|zip", "atari800_libretro_android.so", "atari800", "a800"),
            libretro(3, "zip|exe|com|bat", "dosbox_pure_libretro_android.so", "dos"),
            libretro(4, "a52|bin|zip", "a5200_libretro_android.so", "atari5200", "a5200"),
            libretro(5, "rom|mx1|mx2|dsk|zip", "bluemsx_libretro_android.so", "msx", "msx2", "msx2plus"),
            libretro(6, "nes|fds|unf|unif|zip", "nestopia_libretro_android.so", "nes", "nesh", "fc"),
            libretro(7, "a78|bin|zip", "prosystem_libretro_android.so", "atari7800", "a7800"),
            libretro(8, "pce|cue|chd|zip", "mednafen_pce_fast_libretro_android.so", "pcengine", "pcenginecd"),
            libretro(9, "lnx|zip", "handy_libretro_android.so", "atarilynx", "lynx"),
            libretro(10, "gen|md|smd|bin|zip|sms|gg", "genesis_plus_gx_libretro_android.so",
                    "genesis", "megadrive", "md", "genh"),
            libretro(11, "sms|gg|zip", "genesis_plus_gx_libretro_android.so", "mastersystem", "gamegear"),
            libretro(12, "gba|agb|gbz|zip|gb|gbc", "mgba_libretro_android.so", "gb", "gbc", "gba", "gbah"),
            libretro(13, "zip", "fbneo_libretro_android.so", "neogeo"),
            libretro(14, "smc|fig|sfc|gd3|gd7|dx2|bsx|swc|zip", "snes9x_libretro_android.so", "snes", "sfc"),
            libretro(15, "chd|cue|pbp|iso|bin|img|mdf|pcd|zip", "pcsx_rearmed_libretro_android.so",
                    "psx", "playstation"),
            standalone(16, "n64|z64|v64|zip", "org.mupen64plusae.v3.alpha",
                    "paulscode.android.mupen64plusae.SplashActivity", "n64"),
            libretro(17, "ngp|ngc|zip", "mednafen_ngp_libretro_android.so", "ngp", "ngpc", "neogeopocket"),
            libretro(18, "ws|wsc|zip", "mednafen_wswan_libretro_android.so", "wonderswan", "wonderswancolor"),
            standalone(19, "chd|gdi|cdi|iso", "com.flycast.emulator",
                    "com.reicast.emulator.MainActivity", "dreamcast", "naomi"),
            standalone(20, "iso|cso|pbp", "org.ppsspp.ppsspp", "org.ppsspp.ppsspp.PpssppActivity", "psp"),
            standalone(21, "nds|zip", "com.dsemu.drastic", "com.dsemu.drastic.DraSticActivity", "nds"),
            libretro(UNORDERED, "zip", "fbneo_libretro_android.so", "cps1", "cps2", "cps3"),
            libretro(UNORDERED, null, "mednafen_vb_libretro_android.so", "virtualboy", "vb"),
            libretro(UNORDERED, null, "pokemini_libretro_android.so", "pokemini"));

    private Platforms() {
    }

    static Spec find(String platformName) {
        String lower = platformName.toLowerCase();
        for (Spec spec : TABLE) {
            if (spec.matches(lower)) return spec;
        }
        return null;
    }

    static String extensionsFor(String platformName) {
        Spec spec = find(platformName);
        return spec == null || spec.extensions == null ? DEFAULT_EXTENSIONS : spec.extensions;
    }

    static int orderOf(String platformName) {
        Spec spec = find(platformName);
        return spec == null ? UNORDERED : spec.order;
    }

    private static Spec libretro(int order, String extensions, String coreFile, String... names) {
        return new Spec(names, order, extensions, CORE_DIR + coreFile, null, null);
    }

    private static Spec standalone(int order, String extensions, String packageName, String activity, String... names) {
        return new Spec(names, order, extensions, null, packageName, activity);
    }
}

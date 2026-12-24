package com.sjgam.frontend;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

public final class RomLauncher {
    private RomLauncher() {
    }

    public static boolean launch(Context context, Platform platform, RomScanner.Rom rom) {
        if (platform == null || rom == null || rom.file == null || !rom.file.exists()) {
            Toast.makeText(context, "ROM not found", Toast.LENGTH_SHORT).show();
            return false;
        }

        Platforms.Spec spec = Platforms.find(platform.name);
        if (spec != null && spec.core != null) {
            return start(context, platform, rom, retroArchIntent(spec.core, rom));
        }
        if (spec != null && spec.packageName != null) {
            Intent intent = standaloneIntent(context, spec, rom);
            if (intent != null) return start(context, platform, rom, intent);
        }
        Toast.makeText(context, "No core/emulator for " + platform.label, Toast.LENGTH_SHORT).show();
        return false;
    }

    // Le dossier privé de RetroArch n'est pas lisible par l'UID du frontend :
    // on ne vérifie pas le cœur ici, RetroArch le charge avec son propre UID.
    private static Intent retroArchIntent(String core, RomScanner.Rom rom) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setClassName("com.retroarch.ra32",
                "com.retroarch.browser.retroactivity.RetroActivityFuture");
        intent.putExtra("ROM", rom.file.getAbsolutePath());
        intent.putExtra("LIBRETRO", core);
        intent.putExtra("CONFIGFILE",
                "/mnt/internal_sd/Android/data/com.retroarch.ra32/files/retroarch.cfg");
        intent.putExtra("SDCARD", "/mnt/internal_sd");
        intent.putExtra("EXTERNAL", "/mnt/external_sd");
        return intent;
    }

    /**
     * Les émulateurs autonomes lancent la ROM directement lorsqu'on leur envoie
     * un ACTION_VIEW sur leur activité principale avec l'URI du fichier. Un simple
     * getLaunchIntentForPackage() n'ouvre que l'application, sans la ROM.
     */
    private static Intent standaloneIntent(Context context, Platforms.Spec spec, RomScanner.Rom rom) {
        if (spec.activity == null) {
            return context.getPackageManager().getLaunchIntentForPackage(spec.packageName);
        }
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setClassName(spec.packageName, spec.activity);
        // Flycast (Reicast) ne décode pas les %20 de Uri.fromFile() : il lui faut le
        // chemin brut (avec espaces) pour que son natif puisse vérifier le fichier.
        Uri dataUri = "com.flycast.emulator".equals(spec.packageName)
                ? Uri.parse(rom.file.getAbsolutePath())
                : Uri.fromFile(rom.file);
        intent.setData(dataUri);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return intent;
    }

    private static boolean start(Context context, Platform platform, RomScanner.Rom rom, Intent intent) {
        try {
            context.startActivity(intent);
            RecentRoms.record(context, platform, rom);
            return true;
        } catch (Exception e) {
            Toast.makeText(context, "Cannot launch emulator", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}

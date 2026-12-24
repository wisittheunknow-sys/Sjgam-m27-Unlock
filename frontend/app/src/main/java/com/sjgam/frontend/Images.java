package com.sjgam.frontend;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;

final class Images {
    private Images() {
    }

    /**
     * Décode une image en réduisant la taille d'échantillonnage pour tenir dans
     * maxWidth x maxHeight. Évite de charger des jaquettes pleine résolution en
     * mémoire sur une machine de 512 Mo.
     */
    static Bitmap decodeFit(File file, int maxWidth, int maxHeight) {
        if (file == null || !file.isFile()) return null;

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

        int sampleSize = 1;
        while (bounds.outWidth / (sampleSize * 2) >= maxWidth
                && bounds.outHeight / (sampleSize * 2) >= maxHeight) {
            sampleSize *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize;
        Bitmap decoded = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        if (decoded == null) return null;

        float scale = Math.min(1.0f, Math.min(
                maxWidth / (float) decoded.getWidth(),
                maxHeight / (float) decoded.getHeight()));
        int width = Math.max(1, Math.round(decoded.getWidth() * scale));
        int height = Math.max(1, Math.round(decoded.getHeight() * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(decoded, width, height, true);
        if (scaled != decoded) decoded.recycle();
        return scaled;
    }
}

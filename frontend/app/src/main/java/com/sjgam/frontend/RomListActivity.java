package com.sjgam.frontend;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.io.File;
import java.util.List;

public class RomListActivity extends Activity {
    private static final int COVER_WIDTH = 400;
    private static final int COVER_HEIGHT = 450;

    private List<RomScanner.Rom> roms;
    private int selected = 0;
    private String platform;
    private Platform plat;
    private TextView preview;
    private FrameLayout coverContainer;
    private ImageView cover;
    private Bitmap defaultCover;
    private UiAssets config;
    private ImageView coverShadow1;
    private ImageView coverShadow2;
    private ImageView coverShadow3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        platform = getIntent().getStringExtra("platform");
        // find platform config
        for (Platform p : RomInventory.getPlatforms()) {
            if (p.name.equals(platform)) { plat = p; break; }
        }
        roms = RomScanner.scan(plat);

        File defaultFile = UiAssets.find("NoPreview");
        defaultCover = defaultFile == null ? null : Images.decodeFit(defaultFile, COVER_WIDTH, COVER_HEIGHT);

        LinearLayout root = new LinearLayout(this);
        // background from platform config
        boolean hasBackground = false;
        if (plat != null && plat.bgPath != null) {
            android.graphics.Bitmap bg = android.graphics.BitmapFactory.decodeFile(plat.bgPath);
            if (bg != null) {
                android.graphics.drawable.BitmapDrawable bd = new android.graphics.drawable.BitmapDrawable(getResources(), bg);
                root.setBackgroundDrawable(bd);
                hasBackground = true;
            }
        }
        if (!hasBackground) root.setBackgroundColor(0xFF808080);
        root.setOrientation(LinearLayout.HORIZONTAL);

        // Left: title + list
        LinearLayout leftColumn = new LinearLayout(this);
        leftColumn.setOrientation(LinearLayout.VERTICAL);
        leftColumn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));
        leftColumn.setBackgroundColor(0x99404040);

        TextView title = new TextView(this);
        title.setText((plat != null ? plat.label : platform).toUpperCase());
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        if (plat != null && plat.iconPath != null) {
            Bitmap icon = Images.decodeFit(new File(plat.iconPath), 64, 64);
            if (icon != null) {
                float scale = Math.min(32.0f / icon.getWidth(), 32.0f / icon.getHeight());
                int width = Math.max(1, Math.round(icon.getWidth() * scale));
                int height = Math.max(1, Math.round(icon.getHeight() * scale));
                Bitmap scaled = Bitmap.createScaledBitmap(icon, width, height, true);
                if (scaled != icon) icon.recycle();
                title.setCompoundDrawablesWithIntrinsicBounds(
                        new android.graphics.drawable.BitmapDrawable(getResources(), scaled),
                        null, null, null);
                title.setCompoundDrawablePadding(8);
            }
        }
        title.setPadding(50, 12, 12, 8);
        leftColumn.addView(title);

        ListView list = new ListView(this);
        list.setPadding(10, 10, 10, 10);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        list.setLayoutParams(lp);
        String[] names = new String[roms.size()];
        for (int i = 0; i < roms.size(); i++) names[i] = roms.get(i).name;
        list.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, names));
        list.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            public void onItemClick(android.widget.AdapterView<?> p, View v, int pos, long id) {
                selected = pos;
                updatePreview();
            }
        });
        list.setOnKeyListener(new View.OnKeyListener() {
            public boolean onKey(View v, int keyCode, android.view.KeyEvent event) {
                if (event.getAction() != android.view.KeyEvent.ACTION_DOWN) return false;
                if (keyCode == 19) { // up
                    if (selected > 0) { selected--; list.setSelection(selected); updatePreview(); }
                    return true;
                }
                if (keyCode == 20) { // down
                    if (selected < roms.size()-1) { selected++; list.setSelection(selected); updatePreview(); }
                    return true;
                }
                if (keyCode == 23 || keyCode == 66) { // A/OK
                    if (!roms.isEmpty()) RomLauncher.launch(RomListActivity.this, plat, roms.get(selected));
                    return true;
                }
                if (keyCode == 4) { // B/back
                    finish();
                    return true;
                }
                return false;
            }
        });

        // Right: preview
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setClipChildren(false);
        right.setClipToPadding(false);
        right.setBackgroundColor(0x99404040);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
        right.setLayoutParams(rp);

        coverContainer = new FrameLayout(this);
        LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(400, 450);
        containerParams.gravity = Gravity.CENTER;
        coverContainer.setLayoutParams(containerParams);

        coverContainer.setBackgroundDrawable(null);
        right.addView(coverContainer);

        coverShadow1 = new ImageView(this);
        coverShadow1.setScaleType(ImageView.ScaleType.FIT_CENTER);
        coverShadow1.setPadding(30, 30, 30, 30);
        coverShadow1.setColorFilter(0xFF000000, android.graphics.PorterDuff.Mode.MULTIPLY);
        coverShadow1.setTranslationX(4);
        coverShadow1.setTranslationY(4);
        coverShadow1.setCameraDistance(800.0f * getResources().getDisplayMetrics().density);
        coverShadow1.setRotationY(-18.0f);

        coverShadow2 = new ImageView(this);
        coverShadow2.setScaleType(ImageView.ScaleType.FIT_CENTER);
        coverShadow2.setPadding(30, 30, 30, 30);
        coverShadow2.setColorFilter(0xFF000000, android.graphics.PorterDuff.Mode.MULTIPLY);
        coverShadow2.setTranslationX(8);
        coverShadow2.setTranslationY(8);
        coverShadow2.setCameraDistance(800.0f * getResources().getDisplayMetrics().density);
        coverShadow2.setRotationY(-18.0f);

        coverShadow3 = new ImageView(this);
        coverShadow3.setScaleType(ImageView.ScaleType.FIT_CENTER);
        coverShadow3.setPadding(30, 30, 30, 30);
        coverShadow3.setColorFilter(0xFF000000, android.graphics.PorterDuff.Mode.MULTIPLY);
        coverShadow3.setTranslationX(12);
        coverShadow3.setTranslationY(12);
        coverShadow3.setCameraDistance(800.0f * getResources().getDisplayMetrics().density);
        coverShadow3.setRotationY(-18.0f);

        coverContainer.addView(coverShadow3, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        coverContainer.addView(coverShadow2, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        coverContainer.addView(coverShadow1, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        cover = new ImageView(this);
        cover.setScaleType(ImageView.ScaleType.FIT_CENTER);
        cover.setPadding(30, 30, 30, 30);
        float _density = getResources().getDisplayMetrics().density;
        cover.setCameraDistance(800.0f * _density);
        cover.setRotationY(-18.0f);
        cover.setScaleX(0.90f);
        cover.setScaleY(0.90f);
        coverContainer.addView(cover, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        preview = new TextView(this);
        preview.setTextSize(22);
        preview.setPadding(10, 10, 10, 10);
        right.addView(preview);

        config = UiAssets.loadConfig();
        int menuColor = Color.argb(Math.round(config.decimal("rom_list_alpha", 0.60f, 0.0f, 1.0f) * 255.0f), 0x40, 0x40, 0x40);
        leftColumn.setBackgroundColor(menuColor);
        right.setBackgroundColor(menuColor);

        leftColumn.addView(list);
        root.addView(leftColumn);
        root.addView(right);
        setContentView(root);

        if (!roms.isEmpty()) {
            selected = 0;
            updatePreview();
        }
    }

    private void updatePreview() {
        if (roms.isEmpty()) { preview.setText("No ROMs"); return; }
        RomScanner.Rom r = roms.get(selected);
        // cover image : recherche tolérante, puis repli si une seule image est présente
        boolean hasCover = false;
        Bitmap coverBitmap = null;
        File coverFile = null;
        if (plat != null && plat.imgPath != null) {
            coverFile = Covers.find(new File(plat.imgPath), r.stem, roms.size() == 1);
            if (coverFile != null) {
                coverBitmap = Images.decodeFit(coverFile, COVER_WIDTH, COVER_HEIGHT);
                if (coverBitmap != null) { cover.setImageBitmap(coverBitmap); hasCover = true; }
            }
        }
        // Ombre stylée : trois copies décalées derrière la jaquette
        float shadowScale = config.decimal("cover_shadow_scale", 1.05f, 0.5f, 1.5f);
        float shadowAlpha = config.decimal("cover_shadow_alpha", 0.45f, 0.0f, 1.0f);
        ImageView[] shadows = {coverShadow1, coverShadow2, coverShadow3};
        float[] offsets = {4f, 8f, 12f};
        for (int i = 0; i < shadows.length; i++) {
            if (hasCover && coverBitmap != null) {
                shadows[i].setImageBitmap(coverBitmap);
                shadows[i].setScaleX(0.90f * shadowScale);
                shadows[i].setScaleY(0.90f * shadowScale);
                shadows[i].setAlpha(shadowAlpha * (1.0f - i * 0.30f));
            } else if (!hasCover && defaultCover != null) {
                shadows[i].setImageBitmap(defaultCover);
                shadows[i].setScaleX(0.90f * shadowScale);
                shadows[i].setScaleY(0.90f * shadowScale);
                shadows[i].setAlpha(shadowAlpha * (1.0f - i * 0.30f));
            } else {
                shadows[i].setImageBitmap(null);
                shadows[i].setAlpha(0f);
            }
        }
        if (!hasCover && defaultCover != null) {
            cover.setImageBitmap(defaultCover);
            cover.setBackgroundColor(0x00000000);
        } else if (!hasCover) {
            cover.setImageBitmap(null);
            cover.setBackgroundColor(0xFF444444);
        } else {
            cover.setBackgroundColor(0x00000000);
        }
        preview.setText(r.name + (hasCover ? "" : "\n\n[No preview]"));
    }

    @Override
    public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
        // Boutons neutres du stick gauche : ne rien faire dans le frontend.
        if (keyCode == android.view.KeyEvent.KEYCODE_BUTTON_9
                || keyCode == android.view.KeyEvent.KEYCODE_BUTTON_10
                || keyCode == android.view.KeyEvent.KEYCODE_BUTTON_11
                || keyCode == android.view.KeyEvent.KEYCODE_BUTTON_12) {
            return true;
        }
        if (keyCode == 23 || keyCode == 66) {
            if (!roms.isEmpty()) RomLauncher.launch(RomListActivity.this, plat, roms.get(selected));
            return true;
        }
        if (keyCode == 4) {
            finish();
            return true;
        }
        // up/down navigate list
        if (keyCode == 19) { if (selected > 0) { selected--; updatePreview(); } return true; }
        if (keyCode == 20) { if (selected < roms.size()-1) { selected++; updatePreview(); } return true; }
        return super.onKeyDown(keyCode, event);
    }
}

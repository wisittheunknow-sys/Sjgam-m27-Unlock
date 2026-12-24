package com.sjgam.frontend;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final float DESIGN_WIDTH = 1280.0f;
    private static final float DESIGN_HEIGHT = 720.0f;

    private final Handler handler = new Handler();
    private Runnable refreshMem;
    private TextView memLabel;
    private HorizontalScrollView platformScroller;
    private CarouselRow platformRow;
    private LinearLayout recentPanel;
    private final List<View> platformTiles = new ArrayList<View>();
    private final AccelerateDecelerateInterpolator carouselInterpolator =
            new AccelerateDecelerateInterpolator();
    private final DecelerateInterpolator powerInterpolator = new DecelerateInterpolator(1.5f);
    private int selectedPlatform = 0;
    private android.animation.ValueAnimator platformBobAnimator;
    private int platformRetryCount;
    private String pendingScanToast;
    private final Runnable showScanToast = new Runnable() {
        public void run() {
            if (pendingScanToast != null) {
                Toast.makeText(MainActivity.this, pendingScanToast, Toast.LENGTH_LONG).show();
                pendingScanToast = null;
            }
        }
    };
    private final Runnable retryPlatformInventory = new Runnable() {
        public void run() {
            if (!platformTiles.isEmpty()) return;
            new Thread(new Runnable() {
                public void run() {
                    // Le scan du SD est lent : on ne le fait pas sur le thread UI.
                    RomInventory.scan(MainActivity.this);
                    boolean found = false;
                    for (Platform platform : RomInventory.getPlatforms()) {
                        if (platform.hasRoms()) {
                            found = true;
                            break;
                        }
                    }
                    final boolean ready = found;
                    handler.post(new Runnable() {
                        public void run() {
                            if (ready) {
                                // La SD est arrivée après le premier affichage du launcher HOME.
                                recreate();
                            } else if (platformRetryCount++ < 15) {
                                handler.postDelayed(retryPlatformInventory, 1000);
                            }
                        }
                    });
                }
            }).start();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        HomeLayout root = new HomeLayout(this);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        Bitmap background = UiAssets.decode("background");
        if (background != null) {
            root.setBackgroundDrawable(new android.graphics.drawable.BitmapDrawable(getResources(), background));
        } else {
            root.setBackgroundColor(0xFF808080);
        }

        View retroArch = makeRetroArchTile();
        root.addView(retroArch, new HomeLayout.LayoutParams(435, 283, 654, 519));

        View apps = makeImageTile("apps", "My Apps", new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, MyAppsActivity.class));
            }
        });
        root.addView(apps, new HomeLayout.LayoutParams(434, 37, 893, 273));

        View settings = makeImageTile("settings", "Android Settings", new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Settings not found", Toast.LENGTH_SHORT).show();
                }
            }
        });
        // Quelques pixels de moins entre Mes applications et Paramètres Android.
        root.addView(settings, new HomeLayout.LayoutParams(908, 37, 1227, 273));

        View files = makeImageTile("files", "File Manager", new View.OnClickListener() {
            public void onClick(View v) {
                launchPackage("com.ghisler.android.TotalCommander", "Total Commander");
            }
        });
        root.addView(files, new HomeLayout.LayoutParams(670, 283, 950, 519));

        View memory = makeMemoryTile();
        root.addView(memory, new HomeLayout.LayoutParams(966, 283, 1228, 519));

        addPlatforms(root);
        addRecentPanel(root);
        addPowerPanel(root, apps, settings);

        refreshMem = new Runnable() {
            public void run() {
                if (memLabel != null) memLabel.setText(memPercent() + "%");
                handler.postDelayed(this, 2000);
            }
        };

        setContentView(root);
        retroArch.requestFocus();
    }

    private View makeRetroArchTile() {
        FrameLayout tile = makeFocusableTile("RetroArch", new View.OnClickListener() {
            public void onClick(View v) {
                launchPackage("com.retroarch.ra32", "RetroArch");
            }
        });
        tile.setBackgroundColor(0xFF5A5A5A);

        Bitmap icon = loadMainTileIcon("retroarch");
        if (icon != null) {
            tile.setBackgroundColor(0x00000000);
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageBitmap(icon);
            tile.addView(image, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            TextView title = new TextView(this);
            title.setText("retro-\narch");
            title.setTextColor(Color.WHITE);
            title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, dy(34));
            title.setGravity(Gravity.CENTER);
            title.setLineSpacing(0, 0.85f);
            FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            titleParams.leftMargin = dx(12);
            titleParams.topMargin = dy(16);
            titleParams.rightMargin = dx(12);
            tile.addView(title, titleParams);
        }

        return tile;
    }

    private FrameLayout makeImageTile(String iconName, String description, View.OnClickListener listener) {
        FrameLayout tile = makeFocusableTile(description, listener);
        tile.setBackgroundColor(0xFF5A5A5A);

        Bitmap icon = loadMainTileIcon(iconName);
        if (icon != null) {
            tile.setBackgroundColor(0x00000000);
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageBitmap(icon);
            tile.addView(image, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            TextView label = new TextView(this);
            label.setText(description);
            label.setTextColor(Color.WHITE);
            label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, dy(24));
            label.setGravity(Gravity.CENTER);
            tile.addView(label, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        return tile;
    }

    private FrameLayout makeFocusableTile(String description, View.OnClickListener listener) {
        FrameLayout tile = new FrameLayout(this);
        tile.setContentDescription(description);
        tile.setFocusable(true);
        tile.setFocusableInTouchMode(true);
        tile.setClickable(true);
        tile.setOnClickListener(listener);
        tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean hasFocus) {
                v.setScaleX(hasFocus ? 1.08f : 1.0f);
                v.setScaleY(hasFocus ? 1.08f : 1.0f);
            }
        });
        return tile;
    }

    private static final float POWER_BUTTONS_HEIGHT = 80f;
    private static final String POWER_FIFO = "/dev/sjgam_power";

    private void addPowerPanel(HomeLayout root, View apps, View settings) {
        final LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        final FrameLayout shutdown = makePowerButton("Shut down", PowerIcon.POWER,
                "off");
        final FrameLayout reboot = makePowerButton("Restart", PowerIcon.RESTART,
                "reboot");
        buttons.addView(shutdown, powerButtonParams());
        buttons.addView(reboot, powerButtonParams());
        panel.addView(buttons, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                dy(POWER_BUTTONS_HEIGHT)));

        final int hiddenY = 3 - dy(POWER_BUTTONS_HEIGHT);
        panel.setTranslationY(hiddenY);

        final GradientDrawable focusBackground = new GradientDrawable();
        focusBackground.setColor(0x44FFFFFF);
        focusBackground.setStroke(dx(3), 0xFFFFFFFF);
        focusBackground.setCornerRadius(dx(12));

        final Runnable hideIfUnfocused = new Runnable() {
            public void run() {
                if (!panel.hasFocus()) {
                    setPowerPanelVisible(panel, false, hiddenY);
                }
            }
        };
        View.OnFocusChangeListener focusListener = new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackgroundDrawable(hasFocus ? focusBackground : null);
                if (hasFocus) {
                    setPowerPanelVisible(panel, true, hiddenY);
                } else {
                    handler.postDelayed(hideIfUnfocused, 50);
                }
            }
        };
        shutdown.setOnFocusChangeListener(focusListener);
        reboot.setOnFocusChangeListener(focusListener);

        int shutdownId = View.generateViewId();
        shutdown.setId(shutdownId);
        int rebootId = View.generateViewId();
        reboot.setId(rebootId);
        apps.setNextFocusUpId(shutdownId);
        settings.setNextFocusUpId(shutdownId);

        GradientDrawable background = new GradientDrawable();
        background.setColor(0xB8202020);
        float radius = dx(20);
        background.setCornerRadii(new float[] {0, 0, 0, 0, radius, radius, radius, radius});
        panel.setBackgroundDrawable(background);
        root.addView(panel, new HomeLayout.LayoutParams(400, 0, 880, 80));
    }

    private LinearLayout.LayoutParams powerButtonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dy(POWER_BUTTONS_HEIGHT - 24f), 1f);
        params.setMargins(dx(10), dy(12), dx(10), dy(12));
        return params;
    }

    private void setPowerPanelVisible(LinearLayout panel, boolean show, int hiddenY) {
        panel.animate().cancel();
        panel.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        panel.animate().translationY(show ? 0 : hiddenY).setDuration(280)
                .setInterpolator(powerInterpolator)
                .withEndAction(new Runnable() {
                    public void run() {
                        panel.setLayerType(View.LAYER_TYPE_NONE, null);
                    }
                }).start();
    }

    private FrameLayout makePowerButton(String label, int icon, final String action) {
        FrameLayout button = new FrameLayout(this);
        button.setFocusable(true);
        button.setFocusableInTouchMode(true);
        button.setClickable(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.addView(new PowerIcon(this, icon), new LinearLayout.LayoutParams(dx(36), dy(36)));
        TextView text = new TextView(this);
        text.setText(label);
        text.setTextColor(0xFFFFFFFF);
        text.setTextSize(18);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        textParams.leftMargin = dx(12);
        content.addView(text, textParams);
        button.addView(content, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        button.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                sendPowerCommand(action);
            }
        });
        return button;
    }

    private void sendPowerCommand(final String command) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    FileOutputStream out = new FileOutputStream(POWER_FIFO);
                    out.write((command + "\n").getBytes());
                    out.close();
                } catch (Exception e) {
                    handler.post(new Runnable() {
                        public void run() {
                            Toast.makeText(MainActivity.this, "Action unavailable", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }

    private static class PowerIcon extends View {
        static final int POWER = 0;
        static final int RESTART = 1;
        private final int type;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        private float cx;
        private float cy;
        private float radius;

        PowerIcon(Context context, int type) {
            super(context);
            this.type = type;
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(0xFFFFFFFF);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            float size = Math.min(w, h);
            paint.setStrokeWidth(Math.max(2f, size / 9f));
            cx = w / 2f;
            cy = h / 2f;
            radius = size / 2f - paint.getStrokeWidth();
            oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (type == POWER) {
                canvas.drawArc(oval, -60, 300, false, paint);
                canvas.drawLine(cx, cy - radius, cx, cy, paint);
            } else {
                canvas.drawArc(oval, -110, 290, false, paint);
                float a = radius * 0.45f;
                float tipX = cx - radius;
                canvas.drawLine(tipX, cy, tipX - a, cy + a, paint);
                canvas.drawLine(tipX, cy, tipX + a, cy + a, paint);
            }
        }
    }

    private View makeMemoryTile() {
        FrameLayout tile = makeFocusableTile("Clean RAM", new View.OnClickListener() {
            public void onClick(View v) {
                cleanRam();
            }
        });
        tile.setBackgroundColor(0xFF5A5A5A);

        Bitmap memoryIcon = loadMainTileIcon("memory");
        if (memoryIcon != null) {
            tile.setBackgroundColor(0x00000000);
            ImageView icon = new ImageView(this);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImageBitmap(memoryIcon);
            tile.addView(icon, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER);

        if (memoryIcon == null) {
            TextView title = new TextView(this);
            title.setText("clean\nRAM");
            title.setTextColor(Color.WHITE);
            title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, dy(35));
            title.setGravity(Gravity.CENTER);
            labels.addView(title);
        }

        UiAssets config = UiAssets.loadConfig();
        memLabel = new TextView(this);
        memLabel.setText(memPercent() + "%");
        memLabel.setTextColor(parseColor(config.string("memory_percent_color", "#FFFFFF")));
        memLabel.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                config.integer("memory_percent_size", 31, 8, 96));
        memLabel.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams percentParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        percentParams.topMargin = dy(24);
        labels.addView(memLabel, percentParams);

        tile.addView(labels, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return tile;
    }

    private void addRecentPanel(HomeLayout root) {
        recentPanel = new LinearLayout(this);
        recentPanel.setOrientation(LinearLayout.VERTICAL);
        // Le titre ayant disparu, on décale le contenu vers le bas.
        recentPanel.setPadding(dx(10), 50, dx(10), dy(10));


        // Largeur conservée ; panneau décalé de 10 px réels vers la gauche.
        // LAST GAMES élargi de 20 px de chaque côté et allongé de 5 px vers le bas.
        // Panneau LAST GAMES élargi de 10 px en largeur.
        Bitmap listBackBitmap = UiAssets.decode("listback");
        if (listBackBitmap != null) {
            // Fond étiré de 20 px sans modifier la largeur du contenu.
            View listBackground = new View(this);
            listBackground.setBackgroundDrawable(new android.graphics.drawable.BitmapDrawable(getResources(), listBackBitmap));
            root.addView(listBackground, new HomeLayout.LayoutParams(34, 33, 393, 522));
            recentPanel.setBackgroundColor(0x00000000);
        } else {
            GradientDrawable background = new GradientDrawable();
            UiAssets config = UiAssets.loadConfig();
            float opacity = config.decimal("last_games_alpha",
                    config.decimal("last_games_opacity", 0.85f, 0.0f, 1.0f), 0.0f, 1.0f);
            int alpha = Math.round(opacity * 255.0f);
            background.setColor(Color.argb(alpha, 0x50, 0x50, 0x50));
            background.setCornerRadius(dx(8));
            background.setStroke(dx(1), Color.argb(Math.min(255, alpha + 40), 0xFF, 0xFF, 0xFF));
            recentPanel.setBackgroundDrawable(background);
        }

        root.addView(recentPanel, new HomeLayout.LayoutParams(47, 33, 381, 522));
        refreshRecentRoms();
    }

    private void refreshRecentRoms() {
        if (recentPanel == null) return;

        String focusedPath = null;
        View oldFocus = getCurrentFocus();
        if (oldFocus != null && oldFocus.getTag() instanceof String) {
            focusedPath = (String) oldFocus.getTag();
        }
        recentPanel.removeAllViews();

        // Titre masqué à la demande de l'utilisateur.

        List<RecentRoms.Entry> entries = RecentRoms.get(this);
        if (entries.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No recent games\n\nLaunch a game to see it here");
            empty.setTextColor(0xCCFFFFFF);
            empty.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, dy(20));
            empty.setGravity(Gravity.CENTER);
            recentPanel.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            return;
        }

        for (RecentRoms.Entry entry : entries) {
            final RecentRoms.Entry recent = entry;
            final Platform platform = findPlatform(recent.platform);
            TextView row = new TextView(this);
            row.setText("[" + recent.platformLabel + "]\n" + recent.name);
            row.setTextColor(Color.WHITE);
            row.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, dy(20));
            row.setLineSpacing(0, 0.9f);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMaxLines(2);
            row.setEllipsize(TextUtils.TruncateAt.END);
            row.setPadding(dx(10), dy(3), dx(10), dy(3));
            row.setTag(recent.path);
            row.setContentDescription("Launch " + recent.name + " on " + recent.platformLabel);
            row.setFocusable(true);
            row.setFocusableInTouchMode(true);
            row.setClickable(true);
            row.setBackgroundDrawable(makeRecentRowBackground());

            Bitmap thumbnail = loadRecentThumbnail(platform, recent);
            if (thumbnail != null) {
                row.setCompoundDrawablesWithIntrinsicBounds(
                        new android.graphics.drawable.BitmapDrawable(getResources(), thumbnail),
                        null, null, null);
                row.setCompoundDrawablePadding(dx(6));
            }

            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (platform == null) {
                        Toast.makeText(MainActivity.this, "Platform not found", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    RomLauncher.launch(MainActivity.this, platform,
                            new RomScanner.Rom(recent.name, RomScanner.stemOf(new File(recent.path)),
                                    new File(recent.path)));
                }
            });

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dy(62));
            params.bottomMargin = dy(4);
            recentPanel.addView(row, params);
            if (recent.path.equals(focusedPath)) row.requestFocus();
        }
    }

    private StateListDrawable makeRecentRowBackground() {
        UiAssets config = UiAssets.loadConfig();
        float entriesOpacity = config.decimal("last_games_entries_alpha", 0.10f, 0.0f, 1.0f);
        float selectedOpacity = config.decimal("last_games_selected_alpha",
                Math.min(1.0f, entriesOpacity + 0.25f), 0.0f, 1.0f);
        int entriesAlpha = Math.round(entriesOpacity * 255.0f);
        int selectedAlpha = Math.round(selectedOpacity * 255.0f);
        GradientDrawable normal = recentRowShape(
                Color.argb(entriesAlpha, 0x6B, 0x3E, 0x1A), 0x00FFFFFF);
        GradientDrawable focused = recentRowShape(
                Color.argb(selectedAlpha, 0x8B, 0x5A, 0x2B),
                Color.argb(Math.min(255, selectedAlpha + 60), 0xFF, 0xFF, 0xFF));
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused}, focused);
        states.addState(new int[]{android.R.attr.state_pressed}, focused);
        states.addState(new int[]{}, normal);
        return states;
    }

    private GradientDrawable recentRowShape(int color, int strokeColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dx(5));
        shape.setStroke(dx(1), strokeColor);
        return shape;
    }

    private Platform findPlatform(String name) {
        for (Platform platform : RomInventory.getPlatforms()) {
            if (platform.name.equals(name)) return platform;
        }
        return null;
    }

    private Bitmap loadMainTileIcon(String name) {
        return UiAssets.decode("icons/" + name);
    }

    private Bitmap loadRecentThumbnail(Platform platform, RecentRoms.Entry recent) {
        if (platform == null) return null;
        File artwork = null;
        if (platform.imgPath != null) {
            artwork = Covers.find(new File(platform.imgPath), RomScanner.stemOf(new File(recent.path)),
                    RomScanner.scan(platform).size() == 1);
        }
        if ((artwork == null || !artwork.exists()) && platform.iconPath != null) {
            artwork = new File(platform.iconPath);
        }
        if (artwork == null || !artwork.exists()) {
            artwork = UiAssets.find("NoPreview");
        }
        return Images.decodeFit(artwork, dx(44), dy(44));
    }

    private void addPlatforms(HomeLayout root) {
        RomInventory.ScanResult scanResult = RomInventory.scan(this);
        if (!scanResult.initial && (scanResult.added > 0 || scanResult.removed > 0)) {
            String message = "";
            if (scanResult.added > 0) {
                message += scanResult.added + " ROM" + (scanResult.added > 1 ? "s" : "") + " added";
            }
            if (scanResult.removed > 0) {
                if (!message.isEmpty()) message += ", ";
                message += scanResult.removed + " ROM" + (scanResult.removed > 1 ? "s" : "") + " removed";
            }
            // Affiché après le démarrage complet du système (voir onResume).
            pendingScanToast = message;
        }
        List<Platform> platforms = RomInventory.getPlatforms();

        platformScroller = new HorizontalScrollView(this);
        platformScroller.setHorizontalScrollBarEnabled(false);
        platformScroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        platformScroller.setFillViewport(false);
        platformScroller.setClipChildren(false);
        platformScroller.setClipToPadding(false);

        platformRow = new CarouselRow(this);
        platformRow.setClipChildren(false);
        platformRow.setOrientation(LinearLayout.HORIZONTAL);
        platformRow.setGravity(Gravity.CENTER_VERTICAL);
        // Marge supplémentaire à gauche pour la première vignette sélectionnée.
        platformRow.setPadding(dx(40), 0, dx(45), 0);
        platformScroller.addView(platformRow, new HorizontalScrollView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

        int count = 0;
        for (Platform platform : platforms) {
            if (!platform.hasRoms()) continue;
            View tile = makePlatformTile(platform, count);
            platformTiles.add(tile);
            platformRow.addView(tile);
            count++;
        }
        selectPlatform(0, false);
        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("No ROM platforms found");
            empty.setTextColor(Color.WHITE);
            empty.setTextSize(16);
            empty.setGravity(Gravity.CENTER);
            platformRow.addView(empty, new LinearLayout.LayoutParams(dx(900), ViewGroup.LayoutParams.MATCH_PARENT));
        }

        // Hauteur augmentée pour éviter que la vignette sélectionnée soit coupée.
        // Frise un peu plus large pour éviter la découpe de la dernière vignette.
        root.addView(platformScroller, new HomeLayout.LayoutParams(31, 548, 1249, 712));
    }

    private View makePlatformTile(final Platform platform, final int index) {
        FrameLayout tile = makeFocusableTile(platform.label, new View.OnClickListener() {
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RomListActivity.class);
                intent.putExtra("platform", platform.name);
                startActivity(intent);
            }
        });
        tile.setCameraDistance(600 * getResources().getDisplayMetrics().density);
        // Pas de couche matérielle : évite que la vignette agrandie soit coupée.
        tile.setLayerType(View.LAYER_TYPE_NONE, null);
        tile.setClipBounds(null);
        tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    selectPlatform(index, true);
                    startPlatformBob(index);
                } else {
                    stopPlatformBob();
                    v.setTranslationY(0);
                }
            }
        });

        Bitmap icon = platform.iconPath == null ? null
                : Images.decodeFit(new File(platform.iconPath), dx(290), dy(290));
        if (icon != null) {
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageBitmap(icon);
            tile.addView(image, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            tile.setBackgroundColor(0xFF5A5A5A);
            TextView label = new TextView(this);
            label.setText(platform.label);
            label.setTextColor(Color.WHITE);
            label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, dy(18));
            label.setGravity(Gravity.CENTER);
            tile.addView(label, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        // Chevauchement visuel uniquement : les marges restent nulles pour que le
        // défilement connaisse la vraie largeur de la dernière vignette.
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dx(145), dy(145));
        params.leftMargin = 0;
        params.rightMargin = 0;
        tile.setTranslationX(index == 0 ? 0 : -dx(25));
        tile.setLayoutParams(params);
        return tile;
    }

    private void selectPlatform(int selectedIndex, boolean animate) {
        for (int i = 0; i < platformTiles.size(); i++) {
            View tile = platformTiles.get(i);
            int distance = i - selectedIndex;
            boolean selected = distance == 0;
            float rotation = selected ? 0 : (distance < 0 ? 55 : -55);

            tile.setClipBounds(null);
            tile.animate().cancel();
            if (animate) {
                tile.animate()
                        .rotationY(rotation)
                        .setDuration(200)
                        .setInterpolator(carouselInterpolator)
                        .start();
            } else {
                tile.setRotationY(rotation);
            }
        }
        if (platformRow != null) {
            platformRow.setSelectedDrawingIndex(selectedIndex);
            platformRow.invalidate();
        }

        if (selectedPlatform >= 0 && selectedPlatform < platformTiles.size()
                && selectedPlatform != selectedIndex) {
            platformTiles.get(selectedPlatform).setTranslationY(0);
        }
        selectedPlatform = selectedIndex;
    }

    private void stopPlatformBob() {
        if (platformBobAnimator != null) {
            platformBobAnimator.cancel();
            platformBobAnimator = null;
        }
        if (selectedPlatform >= 0 && selectedPlatform < platformTiles.size()) {
            platformTiles.get(selectedPlatform).setTranslationY(0);
        }
    }

    private void startPlatformBob(int index) {
        if (platformBobAnimator != null) {
            platformBobAnimator.cancel();
            platformBobAnimator = null;
        }
        if (index < 0 || index >= platformTiles.size()) return;
        final View tile = platformTiles.get(index);
        tile.setTranslationY(-10);
        platformBobAnimator = android.animation.ValueAnimator.ofFloat(0f, 10f);
        platformBobAnimator.setDuration(450);
        platformBobAnimator.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        platformBobAnimator.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        platformBobAnimator.setInterpolator(carouselInterpolator);
        platformBobAnimator.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                tile.setTranslationY(-10 + (Float) animation.getAnimatedValue());
            }
        });
        platformBobAnimator.start();
    }

    private void launchPackage(String packageName, String label) {
        Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, label + " not found", Toast.LENGTH_SHORT).show();
        }
    }

    private static int parseColor(String value) {
        try {
            if (!value.startsWith("#")) value = "#" + value;
            return Color.parseColor(value);
        } catch (Exception e) {
            return Color.WHITE;
        }
    }

    private int dx(float designPixels) {
        return Math.round(designPixels * getResources().getDisplayMetrics().widthPixels / DESIGN_WIDTH);
    }

    private int dy(float designPixels) {
        return Math.round(designPixels * getResources().getDisplayMetrics().heightPixels / DESIGN_HEIGHT);
    }

    private int memPercent() {
        ActivityManager manager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        manager.getMemoryInfo(info);
        if (info.totalMem <= 0) return 0;
        return (int) ((info.totalMem - info.availMem) * 100 / info.totalMem);
    }

    private void cleanRam() {
        ActivityManager manager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> processes = manager.getRunningAppProcesses();
        int killed = 0;
        if (processes != null) {
            for (ActivityManager.RunningAppProcessInfo process : processes) {
                // Seuls les processus en cache sont visés : jamais les services
                // (clavier, souris OSD), ni le système, ni le frontend.
                if (process.importance < ActivityManager.RunningAppProcessInfo.IMPORTANCE_BACKGROUND) continue;
                if (isProtectedProcess(process.processName)) continue;
                manager.killBackgroundProcesses(process.processName);
                killed++;
            }
        }
        if (memLabel != null) memLabel.setText(memPercent() + "%");
        Toast.makeText(this, "RAM cleaned (" + killed + ")", Toast.LENGTH_SHORT).show();
    }

    private boolean isProtectedProcess(String processName) {
        return processName.equals(getPackageName())
                || processName.startsWith("android.")
                || processName.startsWith("com.android.")
                || processName.startsWith("com.google.")
                || processName.startsWith("com.sjgam.");
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(refreshMem);
        handler.removeCallbacks(retryPlatformInventory);
        handler.removeCallbacks(showScanToast);
        stopPlatformBob();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshRecentRoms();
        if (refreshMem != null) {
            handler.removeCallbacks(refreshMem);
            handler.post(refreshMem);
        }
        handler.removeCallbacks(showScanToast);
        if (pendingScanToast != null) {
            handler.postDelayed(showScanToast, 10000);
        }
        if (platformTiles.isEmpty()) {
            platformRetryCount = 0;
            handler.removeCallbacks(retryPlatformInventory);
            handler.postDelayed(retryPlatformInventory, 1000);
        } else if (selectedPlatform >= 0 && selectedPlatform < platformTiles.size()) {
            View focused = getCurrentFocus();
            if (focused != null && platformTiles.contains(focused)) {
                startPlatformBob(selectedPlatform);
            }
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        View focused = getCurrentFocus();
        // Les boutons "neutres" du stick gauche (BUTTON_9..12) ne doivent rien
        // déclencher dans le frontend (pas de validation intempestive).
        if (keyCode == KeyEvent.KEYCODE_BUTTON_9
                || keyCode == KeyEvent.KEYCODE_BUTTON_10
                || keyCode == KeyEvent.KEYCODE_BUTTON_11
                || keyCode == KeyEvent.KEYCODE_BUTTON_12) {
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER
                || keyCode == KeyEvent.KEYCODE_ENTER
                || keyCode == KeyEvent.KEYCODE_BUTTON_A) {
            if (event.getRepeatCount() == 0 && focused != null) focused.performClick();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_BUTTON_B) {
            // Le frontend est un launcher : on ne le ferme pas avec Retour.
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private static class CarouselRow extends LinearLayout {
        private int selectedDrawingIndex = -1;

        CarouselRow(Context context) {
            super(context);
            setChildrenDrawingOrderEnabled(true);
        }

        void setSelectedDrawingIndex(int index) {
            selectedDrawingIndex = index;
        }

        @Override
        protected int getChildDrawingOrder(int childCount, int i) {
            if (selectedDrawingIndex < 0 || selectedDrawingIndex >= childCount) {
                return i;
            }
            if (i == childCount - 1) {
                return selectedDrawingIndex;
            }
            if (i >= selectedDrawingIndex) {
                return i + 1;
            }
            return i;
        }
    }

    private static class HomeLayout extends FrameLayout {
        HomeLayout(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(width, height);
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                LayoutParams params = (LayoutParams) child.getLayoutParams();
                int childWidth = params.right(width) - params.left(width);
                int childHeight = params.bottom(height) - params.top(height);
                child.measure(MeasureSpec.makeMeasureSpec(childWidth, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(childHeight, MeasureSpec.EXACTLY));
            }
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int width = right - left;
            int height = bottom - top;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                LayoutParams params = (LayoutParams) child.getLayoutParams();
                child.layout(params.left(width), params.top(height),
                        params.right(width), params.bottom(height));
            }
        }

        private static class LayoutParams extends FrameLayout.LayoutParams {
            private final int designLeft;
            private final int designTop;
            private final int designRight;
            private final int designBottom;

            LayoutParams(int left, int top, int right, int bottom) {
                super(0, 0);
                designLeft = left;
                designTop = top;
                designRight = right;
                designBottom = bottom;
            }

            int left(int width) {
                return Math.round(designLeft * width / DESIGN_WIDTH);
            }

            int top(int height) {
                return Math.round(designTop * height / DESIGN_HEIGHT);
            }

            int right(int width) {
                return Math.round(designRight * width / DESIGN_WIDTH);
            }

            int bottom(int height) {
                return Math.round(designBottom * height / DESIGN_HEIGHT);
            }
        }
    }
}

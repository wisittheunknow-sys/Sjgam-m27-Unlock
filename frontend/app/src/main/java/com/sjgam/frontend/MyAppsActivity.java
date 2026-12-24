package com.sjgam.frontend;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyAppsActivity extends Activity {
    private static final String CONTROL_PACKAGE = "com.sjgam.frontend";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        Bitmap background = UiAssets.decode("background");
        if (background != null) {
            root.setBackgroundDrawable(new BitmapDrawable(getResources(), background));
        } else {
            root.setBackgroundColor(0xFF808080);
        }

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(7);
        grid.setPadding(20, 20, 20, 20);

        final PackageManager pm = getPackageManager();
        final Map<String, String> labels = new HashMap<String, String>();
        List<ApplicationInfo> shownApps = new ArrayList<ApplicationInfo>();
        for (ApplicationInfo ai : pm.getInstalledApplications(0)) {
            // Apps non système + Total Commander + Hardware Control (ce frontend).
            boolean show = (ai.flags & ApplicationInfo.FLAG_SYSTEM) == 0;
            if (ai.packageName.equals("com.ghisler.android.TotalCommander")) show = true;
            if (ai.packageName.equals(CONTROL_PACKAGE)) show = true;
            if (!show) continue;
            shownApps.add(ai);
            labels.put(ai.packageName, ai.loadLabel(pm).toString());
        }
        // SJGAM Control en première position, puis ordre alphabétique.
        Collections.sort(shownApps, new Comparator<ApplicationInfo>() {
            public int compare(ApplicationInfo a, ApplicationInfo b) {
                if (a.packageName.equals(CONTROL_PACKAGE)) return -1;
                if (b.packageName.equals(CONTROL_PACKAGE)) return 1;
                return labels.get(a.packageName).compareToIgnoreCase(labels.get(b.packageName));
            }
        });
        for (ApplicationInfo ai : shownApps) {
            final String pkg = ai.packageName;
            final String label = pkg.equals(CONTROL_PACKAGE) ? "Hardware Control" : labels.get(pkg);
            Drawable icon = null;
            if (pkg.equals(CONTROL_PACKAGE)) {
                Bitmap custom = UiAssets.decode("sjgam");
                if (custom != null) icon = new BitmapDrawable(getResources(), custom);
            }
            if (icon == null) icon = ai.loadIcon(pm);

            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(8, 8, 8, 8);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.setMargins(8, 8, 8, 8);
            tile.setLayoutParams(lp);
            tile.setFocusable(true);
            tile.setFocusableInTouchMode(true);

            ImageView iv = new ImageView(this);
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(96, 96);
            ip.gravity = Gravity.CENTER;
            iv.setLayoutParams(ip);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImageDrawable(icon);
            tile.addView(iv);

            TextView txt = new TextView(this);
            txt.setText(label);
            txt.setTextSize(15);
            txt.setGravity(Gravity.CENTER);
            tile.addView(txt);

            tile.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (pkg.equals(CONTROL_PACKAGE)) {
                        startActivity(new Intent(MyAppsActivity.this, ControlActivity.class));
                    } else {
                        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
                        if (i != null) startActivity(i);
                        else Toast.makeText(MyAppsActivity.this, "Cannot launch " + label, Toast.LENGTH_SHORT).show();
                    }
                }
            });
            tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                public void onFocusChange(View v, boolean hasFocus) {
                    v.setScaleX(hasFocus ? 1.15f : 1.0f);
                    v.setScaleY(hasFocus ? 1.15f : 1.0f);
                }
            });
            grid.addView(tile);
        }

        FrameLayout panel = new FrameLayout(this);
        GradientDrawable panelBackground = new GradientDrawable();
        panelBackground.setColor(0x99000000);
        panelBackground.setCornerRadius(24);
        panel.setBackgroundDrawable(panelBackground);
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        panelParams.setMargins(30, 30, 30, 30);
        panel.setLayoutParams(panelParams);
        panel.addView(grid);
        root.addView(panel);
        setContentView(root);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BUTTON_9
                || keyCode == KeyEvent.KEYCODE_BUTTON_10
                || keyCode == KeyEvent.KEYCODE_BUTTON_11
                || keyCode == KeyEvent.KEYCODE_BUTTON_12) {
            return true;
        }
        View f = getCurrentFocus();
        if (keyCode == 23 || keyCode == 66) {
            if (f != null) f.performClick();
            return true;
        }
        if (keyCode == 4) {
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}

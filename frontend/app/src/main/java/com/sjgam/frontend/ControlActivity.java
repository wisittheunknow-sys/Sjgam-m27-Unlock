package com.sjgam.frontend;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;

public class ControlActivity extends Activity {
    private static final String LED_PATH = LedControl.LED_PATH;

    private Switch ledSwitch;
    private SeekBar brightnessBar;
    private TextView brightnessLabel;
    private TextView ledStatus;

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

        android.widget.FrameLayout panel = new android.widget.FrameLayout(this);
        android.graphics.drawable.GradientDrawable panelBackground = new android.graphics.drawable.GradientDrawable();
        panelBackground.setColor(0x99000000);
        panelBackground.setCornerRadius(24);
        panel.setBackgroundDrawable(panelBackground);
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        panelParams.setMargins(30, 30, 30, 30);
        panel.setLayoutParams(panelParams);
        panel.setPadding(24, 24, 24, 24);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        panel.addView(content);

        TextView title = new TextView(this);
        title.setText("HARDWARE CONTROL");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 24);
        content.addView(title);

        ledStatus = new TextView(this);
        ledStatus.setTextColor(0xFFFFFFFF);
        ledStatus.setGravity(Gravity.CENTER);
        ledStatus.setPadding(0, 0, 16, 16);
        content.addView(ledStatus);

        ledSwitch = new Switch(this);
        ledSwitch.setText("LED / RGB joycons");
        ledSwitch.setTextColor(0xFFFFFFFF);
        ledSwitch.setChecked(isLedOn());
        ledSwitch.setOnCheckedChangeListener(new Switch.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                setLed(isChecked);
                refreshLedStatus();
            }
        });
        content.addView(ledSwitch);

        TextView brightnessTitle = new TextView(this);
        brightnessTitle.setText("Screen brightness");
        brightnessTitle.setTextColor(0xFFFFFFFF);
        brightnessTitle.setGravity(Gravity.CENTER);
        brightnessTitle.setPadding(0, 24, 0, 8);
        content.addView(brightnessTitle);

        brightnessBar = new SeekBar(this);
        brightnessBar.setMax(9);
        brightnessBar.setProgress(Math.max(0, valueToLevel(currentBrightness()) - 1));
        brightnessBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                setBrightness(progress + 1);
                updateBrightnessLabel(progress + 1);
            }

            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        content.addView(brightnessBar);

        brightnessLabel = new TextView(this);
        brightnessLabel.setTextColor(0xFFFFFFFF);
        brightnessLabel.setGravity(Gravity.CENTER);
        brightnessLabel.setPadding(0, 8, 0, 0);
        content.addView(brightnessLabel);
        updateBrightnessLabel(brightnessBar.getProgress() + 1);

        refreshLedStatus();
        root.addView(panel);
        setContentView(root);
    }

    private int currentBrightness() {
        try {
            return Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 128);
        } catch (Exception e) {
            return 128;
        }
    }

    private int valueToLevel(int brightness) {
        int bestLevel = 1;
        int bestDistance = Integer.MAX_VALUE;
        for (int level = 1; level <= 10; level++) {
            int distance = Math.abs(levelToValue(level) - brightness);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestLevel = level;
            }
        }
        return bestLevel;
    }

    private static int levelToValue(int level) {
        if (level < 1) level = 1;
        if (level > 10) level = 10;
        return ((level - 1) * 235 / 9) + 20;
    }

    private void setBrightness(int level) {
        try {
            android.content.ContentResolver resolver = getContentResolver();
            Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS_MODE, 0);
            Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, levelToValue(level));
        } catch (Exception e) {
            Toast.makeText(this, "Cannot set brightness", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBrightnessLabel(int level) {
        if (brightnessLabel != null) {
            brightnessLabel.setText("Level " + level + " / 10");
        }
    }

    private boolean isLedOn() {
        try {
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(LED_PATH));
            String value = reader.readLine();
            reader.close();
            return value != null && Integer.parseInt(value.trim()) > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private void setLed(boolean enabled) {
        try {
            LedControl.write(enabled);
            LedControl.save(this, enabled);
        } catch (Exception e) {
            Toast.makeText(this, "LED unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshLedStatus() {
        File led = new File(LED_PATH);
        if (ledStatus != null) {
            ledStatus.setText(led.exists() ? "LED detected" : "LED unavailable (kernel required)");
        }
    }
}

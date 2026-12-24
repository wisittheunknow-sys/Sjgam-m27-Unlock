# Flash guide — SJgam M27 Custom Firmware v1

This guide uses RKDevTool on Windows. Flashing replaces the internal system and apps of the console. **The SD card is not touched.**

> **Board compatibility**: this firmware was built and tested only on the **R10 rev 2.3** board. Do not flash it on another board: it is risky and may leave the console unusable.

## Step 0a — Check that the console starts from its internal memory (mandatory)

**Flashing is strictly forbidden on a console that needs its SD card to start.**

1. Switch the console off and **remove the SD card**.
2. Switch the console on.
3. Check the result:
   - **The console starts** (screen lights up, boot logo or Android appears): it starts from its internal memory. You may continue.
   - **The console stays completely inert** (no screen, no reaction) and only starts when the SD card is inserted: **STOP. Do not flash this firmware.** This console boots from the SD card.
4. Put the SD card back in after the test.

If you are not sure of the result, do not flash.

## Step 0b — Back up the partitions (strongly recommended)

Before flashing, save a copy of the console's current partitions to your PC, and keep it in a safe place. If anything goes wrong, this copy is the way back.

1. Put the console in loader mode (step 3 below).
2. In RKDevTool, use the function to **read** the partitions (the full flash memory), and save the result to a file.
3. Keep the file and its date. Do not overwrite it.

If you are not sure how to read the partitions with RKDevTool, do not flash. Ask for help first.

## What you need

- A Windows PC with a USB port.
- The USB cable that came with the console.
- The files from `flash-tools/` and `firmware/`.

## Step 1 — Install the USB driver

1. Extract `DriverAssitant_v5.14.zip`.
2. Run the DriverAssistant program and click **Install**.
3. Wait for the success message, then close it.

## Step 2 — Prepare RKDevTool

1. Extract `RKDevTool_Release_v2.86.zip` to a folder with a short path (for example `C:\RKDevTool`).
2. Do not put the firmware file in the same folder as the tool.

## Step 3 — Put the console in loader mode

1. Make sure the console is **off**.
2. Connect the **data** USB cable between the console and the PC (a charge-only cable will not work).
3. Hold the **Volume −** button.
4. While holding it, switch the console **on** with the power switch.
5. Release **Volume −**.

In RKDevTool, the console should appear as a **Loader** device. If it does not:
- try another USB port on the PC (prefer a port on the back of a desktop);
- check that DriverAssistant completed successfully;
- repeat step 3.

## Step 4 — Load the firmware

1. In RKDevTool, click the firmware button and select `sjgam-m27-unlock-v1.img`.
2. Wait until RKDevTool shows the firmware as loaded.

If RKDevTool reports an error while loading, note the exact message and do not try to flash.

## Step 5 — Flash

Before you flash, copy the **contents** of the `sd-card/` folder to the **root** of your SD card (see `SD-CARD-SETUP.md`) and insert the card in the console. The console restarts by itself at the end of the flash, so the card must already be in place. If the card is missing the frontend assets will be missing too.

1. Click **Upgrade** (or **Run**, depending on the version of the tool).
2. Keep the console connected and do not switch it off.
3. The process takes about 15 to 20 minutes. Progress is shown in the tool.
4. When RKDevTool reports success, the console restarts by itself.

## Step 6 — First boot

- Make sure the contents of `sd-card/` are in the root of the SD card before the first boot. Otherwise the frontend assets will be missing.
- The first boot takes longer than usual (a few minutes), because Android rebuilds its list of apps.
- The console opens on the SJgam m27 new frontend when it is ready.
- Do not switch the console off during the first boot.

## Troubleshooting

- **The console does not appear as Loader**: repeat step 3 with the console fully off before connecting.
- **Loading firmware failed**: check the MD5 of the firmware against `README.md`, then copy the file to a local disk and try again.
- **Flash stops midway**: do not switch the console off. Close RKDevTool, repeat step 3 and flash again.

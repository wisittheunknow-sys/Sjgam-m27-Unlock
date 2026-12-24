# SJgam M27 — Custom Firmware v1

A ready-to-play firmware for the SJgam M27 handheld (Rockchip RK3188, Android 4.4.2).
Flash it once, copy your own games to the SD card, and play.

> **WARNING — read before flashing**
>
> - **FLASHING THIS FIRMWARE IS STRICTLY FORBIDDEN on a console that needs its SD card to start.** Check this first (see `docs/FLASH-GUIDE.md`, step 0a).
> - This firmware was built and tested **only** on the **R10 rev 2.3** board, which starts from its internal memory (NAND).
> - Flashing it on any other board is **risky** and may leave the console unusable.
> - **Back up the console's partitions before flashing. Backup is strongly recommended.** See `docs/FLASH-GUIDE.md`, step 0b.

## Contents

| Folder | Content |
|---|---|
| `firmware/` | `sjgam-m27-unlock-v1.img`, the firmware file (RKFW, 2.12 GB) |
| `flash-tools/` | RKDevTool v2.86 and DriverAssistant v5.14 (Windows) |
| `sd-card/` | Files to copy to the SD card: frontend UI, platform folders, ports |
| `docs/` | Flash guide, SD card setup, known limitations |

## Checksums (MD5)

| File | MD5 |
|---|---|
| `firmware/sjgam-m27-unlock-v1.img` | `91949f79b77cbf9e8f063a4765fff233` |
| `flash-tools/RKDevTool_Release_v2.86.zip` | `676f4d8a6f38ab7a071b5bb3a83877f4` |
| `flash-tools/DriverAssitant_v5.14.zip` | `adb712fdade61c576029b30a08dcaa4d` |
| `sd-card/APKs/GTA2.apk` | `1466db3c495f8d2b705c8ab64909cf11` |
| `sd-card/APKs/MAX.apk` | `fe61b31e97be9029b0c3efe62d3ac5b3` |
| `sd-card/APKs/Undertale.apk` | `f550d201e37478ed2503ec47d6a28931` |

## What is preinstalled

- **Frontend** (SJgam Frontend 1.51) with the power panel (Shut down / Restart), LED and screen settings.
- **Emulators**: DraStic (Nintendo DS), Flycast (Dreamcast), Mupen64Plus AE (N64), PPSSPP (PSP), RetroArch (with libretro cores), Kodi.
- **BIOS files** for PlayStation, Neo Geo, Atari, Famicom Disk System, MSX and DraStic. Dreamcast does not need a BIOS file (Flycast runs without one).
- Emulator settings and mappings are preconfigured.
- **Virtual mouse**: an on-screen pointer controlled with the gamepad. Press **R1 + R2** to toggle it. A touch translator makes mouse clicks act as screen taps for games that ignore mouse input.
- **Keyboard input method**: LeanbackIme, the system keyboard for text entry in Android.
- **File manager**: Total Commander, to install APKs and browse the SD card.

Not included: games, ROMs, and any copyrighted game data (see the SD card setup guide).

## Getting started

1. Read `docs/FLASH-GUIDE.md`.
2. Read `docs/SD-CARD-SETUP.md` and copy the contents of `sd-card/` to the root of your SD card. Do this before flashing: the console restarts by itself at the end of the flash.
3. Flash the firmware.
4. Read `docs/KNOWN-LIMITATIONS.md` before first use.

## Legal notice

- Only use ROMs and game files you legally own.
- DraStic is commercial software. Its BIOS files are included in the firmware for convenience; make sure you have the right to use them.
- Undertale and M.A.X. require your own copy of their game data, which is not included. See `docs/SD-CARD-SETUP.md`.

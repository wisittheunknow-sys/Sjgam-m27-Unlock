# Known limitations — SJgam M27 Custom Firmware v1

## Compatibility

- Built and tested only on the **R10 rev 2.3** board. Other boards are not supported and flashing them is risky.
- **Flashing is strictly forbidden on a console that only starts with its SD card inserted.** Check this first (see `FLASH-GUIDE.md`, step 0a).
- Back up the partitions before flashing (see `FLASH-GUIDE.md`, step 0b).

## Power

- **Shut down** stops the system and the screen goes off. The console stays powered: the joycon LED and controllers keep running.
- To turn the console completely off, switch it off with the **power switch** after Shut down.
- Do not cut the power while the console is running. Use **Shut down** first to avoid data loss.
- This comes from the hardware: the power-hold line is shared with the L1 key, so software cannot release it.

## Battery

- The firmware does not manage charging. Android shows "Not charging" and an estimated percentage based on voltage.

## Clock

- The console has no real-time clock. After a power loss, the date resets to 1 January 1970.
- This has no effect on games or saves.

## Storage

- The system may show a warning about the filesystem check count at boot. It is harmless and can be ignored.

## Hardware

- No Wi-Fi, no camera. This is the hardware, not the firmware.

## Emulation

- Dreamcast runs without a BIOS file in our tests (Crazy Taxi). Some games may still need one.
- Saturn is not supported (too heavy for the hardware).
- PlayStation 2 is not supported.
- Riptide GP2 is not included.

## Input

- The virtual mouse (R1 + R2) is always installed and starts at boot. Some games may react to it differently.
- The touch translator (mouse click to screen tap) is a workaround. It may not work in every game.

## Ports

- M.A.X. needs your own copy of its game data. You choose the folder at the first start of the app.
- Undertale needs your own copy of the Windows 1.08 game in the `/undertale` folder of the SD card. The app packs it at first start.

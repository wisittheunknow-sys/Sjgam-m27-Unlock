# Journal — firmware v1 (24/12/2026)

Short log of the v1 work. Sources, scripts and checksums are versioned here; firmware, APKs, loader and game data are not (see the repository rules in the README).

## Decisions

- Base: factory dump of PCB R10 rev 2.3 (v2.3), kernel M38 (USB gadget, ADB enabled).
- Frontend 1.51 (`frontend/`) installed as a system app and signed with a release key. Power panel (Shut down / Restart) through a root service (`sjgam_power.sh`, FIFO `/dev/sjgam_power`), started from `install-recovery.sh`.
- Screen timeout disabled at boot (`BootReceiver`).
- Emulators in `/data/app`: DraStic, Flycast, Mupen64Plus AE, PPSSPP, RetroArch (with cores), Kodi.
- Removed: Riptide GP2, AetherSX2 (PS2), RCT2/OpenRCT2, Saturn.
- The firmware is delivered as an RKFW container (RKDevTool accepts it; a bare RKAF is refused with error 5).

## Problems found and fixed

- **App data lost after a rebuild.** Deleting `packages.xml` made Android assign new UIDs to the apps. Their private data (RetroArch cores and themes, configs of Mupen, PPSSPP, DraStic, Flycast, Kodi) was wiped at first boot. Fix: ship the console's `packages.xml` and `packages.list` in the image, and set the owner of every app data tree to the UID listed in it (`tools/fix-app-uids.py`). Checked after the full reflash: file counts match the 22/12 backup (RetroArch 949 files).
- **Frontend signature.** Replacing the debug-signed frontend needs the matching `packages.xml`; the release certificate is then recorded in the system.
- **Kernel strings.** The stock kernel has no `android_usb` gadget strings; M38 has them. This explains why ADB works in normal boot on M38 only.

## Tests

- Launch of one game per platform (25 platforms), one emulator at a time, with a force-stop between tests. The user confirmed all launches.
- Shut down / Restart and in-game controls are not covered by these tests yet.

## Open points

- Licensing of DraStic (commercial) and of the BIOS files (PlayStation, Neo Geo, DraStic).
- Power button shares GPIO 160 with L1: software cannot release power hold.
- No battery management, clock resets to 1970 after power loss, no Wi-Fi.

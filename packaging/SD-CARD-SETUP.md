# SD card setup — SJgam M27 Custom Firmware v1

The SD card is separate from the firmware. It holds your games, cover art, and the ports. Use a FAT32 or exFAT card.

## Folder layout

Copy the contents of `sd-card/` to the root of the SD card:

```
/APKs/          the ports (GTA2, MAX, Undertale)
/MUSIC/         demo music (you can delete it)
/ROMS/          one folder per platform (see below)
/UI/            frontend interface files and platform icons
/VIDEOS/        demo video (you can delete it)
/undertale/     your copy of Undertale Windows 1.08 (see Ports)
```

M.A.X. data can be in any folder on the SD card: you choose it at the first start of M.A.X.

## Platform folders

Each folder in `/ROMS/` is one platform. Copy your games into the matching folder:

| Folder | Platform |
|---|---|
| `a2600` | Atari 2600 |
| `a5200` | Atari 5200 |
| `a7800` | Atari 7800 |
| `a800` | Atari 800 |
| `atarilynx` | Atari Lynx |
| `dos` | MS-DOS |
| `dreamcast` | Dreamcast (`.chd`, `.cdi`, `.gdi`, `.iso`) |
| `fbneo` | Arcade (FinalBurn Neo) |
| `FC` | Famicom Disk System |
| `gamegear` | Game Gear |
| `GBA` | Game Boy Advance |
| `mame` | Arcade (MAME 2003) |
| `mastersystem` | Master System |
| `megadrive` | Mega Drive / Genesis |
| `msx` | MSX |
| `N64` | Nintendo 64 |
| `nds` | Nintendo DS |
| `neogeo` | Neo Geo |
| `neogeopocket` | Neo Geo Pocket |
| `nes` | NES |
| `pcengine` | PC Engine |
| `psp` | PSP |
| `PSX` | PlayStation |
| `sfc` | Super Famicom / SNES |
| `wonderswan` | WonderSwan |

Do not rename these folders.

## Cover art (`Images/`)

Each platform folder contains an `Images/` subfolder. Put the cover art for that platform's games in it, named after the game (for example `Sonic Rush (Europe).png`). The frontend shows these covers in the game list.

- Platform background: put `BG.png` (or `BG.jpg`) in the `Images/` folder of a platform to use it as the background of that platform.
- If a game has no cover, the frontend shows a generic preview.

## Ports

- **GTA2**: copy `APKs/GTA2.apk` to the console and install it from the file manager. The game data is inside the APK; nothing else is needed.
- **M.A.X.**: copy `APKs/MAX.apk` and install it. The first time you start M.A.X., it asks you to choose the folder on the SD card that contains your M.A.X. game data. Copy your own M.A.X. data to any folder on the SD card before that.
- **Undertale**: copy `APKs/Undertale.apk` and install it. Copy the full content of your **Windows 1.08** Undertale installation into the `/undertale` folder of the SD card (keep the files as they are, including `data.win` and `Undertale.exe`). The first time you start the app, it packs these files into `GameAssetsDROID-108.zip` by itself; you do not need to do it yourself.

To install an APK, open the file manager (Total Commander is included), tap the APK, and confirm. If Android asks, allow installs from unknown sources in Settings > Security.

## Games and copyright

- Games, ROMs, and game data are **not included**. Only use files you own.
- The emulators are already installed on the console; you do not need to install them.

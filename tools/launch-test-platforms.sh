#!/bin/bash
OUT=/tmp/opencode/launch-r2
LOG=$OUT/results.txt
: > $LOG
PKGS="com.flycast.emulator com.dsemu.drastic org.ppsspp.ppsspp org.mupen64plusae.v3.alpha com.retroarch.ra32"
ROM=/mnt/external_sd/ROMS
RAARGS='--es CONFIGFILE /mnt/internal_sd/Android/data/com.retroarch.ra32/files/retroarch.cfg --es SDCARD /mnt/internal_sd --es EXTERNAL /mnt/external_sd'
CORE=/data/data/com.retroarch.ra32/cores

kill_all() { for p in $PKGS; do adb shell "am force-stop $p" >/dev/null 2>&1; done; }

check() {
  local label=$1 pkg=$2
  sleep 30
  local focus=$(adb shell 'dumpsys window | grep -m1 mCurrentFocus' 2>/dev/null | tr -d '\r')
  local err=$(adb logcat -d 2>/dev/null | tr -d '\r' | grep -E "FATAL EXCEPTION|ANR in|am_crash|Failed to load|failed to load|Could not load|core not found|Error loading|cannot open" | head -n 3 | tr '\n' ' ')
  local shot="$OUT/shots/$(echo "$label" | tr -c 'A-Za-z0-9' '_').png"
  adb shell 'dd if=/dev/graphics/fb0 of=/data/local/tmp/fb.raw bs=2490368 count=1 2>/dev/null' >/dev/null 2>&1
  adb pull /data/local/tmp/fb.raw "$shot.raw" >/dev/null 2>&1
  adb shell 'rm -f /data/local/tmp/fb.raw' >/dev/null 2>&1
  truncate -s 2490368 "$shot.raw" 2>/dev/null
  magick -size 608x1024 -depth 8 BGRA:"$shot.raw" -crop 600x1024+0+0 +repage -rotate 270 "$shot" >/dev/null 2>&1
  rm -f "$shot.raw"
  echo "[$label] focus: ${focus:-?} | erreurs: ${err:-aucune}" | tee -a $LOG
  adb shell "am force-stop $pkg" >/dev/null 2>&1
  sleep 3
}

ra() { # label core romfile
  local label=$1 core=$2 file=$3
  kill_all; sleep 3; adb logcat -c >/dev/null 2>&1
  adb shell "am start -a android.intent.action.VIEW -n com.retroarch.ra32/com.retroarch.browser.retroactivity.RetroActivityFuture --es ROM '$ROM/$file' --es LIBRETRO '$CORE/$core' $RAARGS" >/dev/null 2>&1
  check "$label" com.retroarch.ra32
}

sa() { # label pkg activity dataarg
  local label=$1 pkg=$2 act=$3 data=$4
  kill_all; sleep 3; adb logcat -c >/dev/null 2>&1
  adb shell "am start -a android.intent.action.VIEW -n $pkg/$act -d '$data'" >/dev/null 2>&1
  check "$label" $pkg
}

ra "FC nestopia" nestopia_libretro_android.so "FC/Cleopatra no Mahou (Japan).zip"
ra "GBA mgba" mgba_libretro_android.so "GBA/Pokemon - Version Rouge Feu (France).gba"
sa "N64 mupen" org.mupen64plusae.v3.alpha paulscode.android.mupen64plusae.SplashActivity "file://$ROM/N64/Duke%20Nukem%2064%20(USA).n64"
ra "PSX pcsx_rearmed" pcsx_rearmed_libretro_android.so "PSX/Driver.chd"
ra "a2600 stella" stella_libretro_android.so "a2600/Mega Force (USA).zip"
ra "a5200 atari5200" a5200_libretro_android.so "a5200/Activision Decathlon, The (USA).zip"
ra "a7800 prosystem" prosystem_libretro_android.so "a7800/Choplifter! (Europe).zip"
ra "a800 atari800" atari800_libretro_android.so "a800/1040 Terminator (1988)(Antic)(US)[BASIC].zip"
ra "atarilynx handy" handy_libretro_android.so "atarilynx/A.P.B. - All Points Bulletin (USA, Europe).zip"
ra "dos dosbox_pure" dosbox_pure_libretro_android.so "dos/Theme hospital DEMO.zip"
sa "dreamcast flycast" com.flycast.emulator com.reicast.emulator.MainActivity "$ROM/dreamcast/Crazy Taxi (Europe).chd"
ra "fbneo sfiii2" fbneo_libretro_android.so "fbneo/sfiii2.zip"
ra "gamegear genesis" genesis_plus_gx_libretro_android.so "gamegear/Addams Family The (World).zip"
ra "mame blockout" mame2003_plus_libretro_android.so "mame/blockout.zip"
ra "mastersystem genesis" genesis_plus_gx_libretro_android.so "mastersystem/After Burner (World).zip"
ra "megadrive genesis" genesis_plus_gx_libretro_android.so "megadrive/Sonic & Knuckles + Sonic The Hedgehog 3 (World).zip"
ra "msx bluemsx" bluemsx_libretro_android.so "msx/Midnight Brothers - ZAP (1986) (GoodMSX) (1513).zip"
sa "nds drastic" com.dsemu.drastic com.dsemu.drastic.DraSticActivity "file://$ROM/nds/Sonic%20Rush%20(Europe)%20(EnJaFrDeEsIt).zip"
ra "neogeo fbneo" fbneo_libretro_android.so "neogeo/mslug2t.zip"
ra "neogeopocket ngp" mednafen_ngp_libretro_android.so "neogeopocket/Pocket Tennis Pocket Sports Series.zip"
ra "nes nestopia" nestopia_libretro_android.so "nes/Asterix (Europe).zip"
ra "pcengine pce" mednafen_pce_fast_libretro_android.so "pcengine/Andre Panza Kick Boxing (USA).zip"
sa "psp ppsspp" org.ppsspp.ppsspp org.ppsspp.ppsspp.PpssppActivity "file://$ROM/psp/LittleBigPlanet%20(Europe)%20(En,Fr,De,Es,It,Nl,Pt,Sv,No,Da,Fi,Pl,Ru).iso"
ra "sfc snes9x" snes9x_libretro_android.so "sfc/Aladdin (USA).zip"
ra "wonderswan wswan" mednafen_wswan_libretro_android.so "wonderswan/Digimon - Anode Tamer & Cathode Tamer (Asia).zip"
kill_all
echo "===== FIN" >> $LOG

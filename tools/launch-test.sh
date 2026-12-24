#!/bin/bash
t() {
  label=$1; fs=$2; cmd=$3
  echo "===== $label"
  for p in com.flycast.emulator com.dsemu.drastic org.ppsspp.ppsspp org.mupen64plusae.v3.alpha com.retroarch.ra32; do adb shell "am force-stop $p" >/dev/null 2>&1; done
  sleep 3
  adb logcat -c >/dev/null 2>&1
  adb shell "$cmd" 2>&1 | tr -d '\r' | tail -n 2
  sleep 30
  echo "-- premier plan: $(adb shell 'dumpsys window | grep -m1 mCurrentFocus' 2>/dev/null | tr -d '\r')"
  echo "-- erreurs: $(adb logcat -d 2>/dev/null | grep -E 'FATAL EXCEPTION|ANR in|am_crash' | head -n 2 | tr -d '\r')"
}
t "Dreamcast Crazy Taxi (flycast)" com.flycast.emulator "am start -a android.intent.action.VIEW -n com.flycast.emulator/com.reicast.emulator.MainActivity -d '/mnt/external_sd/ROMS/dreamcast/Crazy Taxi (Europe).chd'"
t "DS Sonic Rush (DraStic)" com.dsemu.drastic "am start -a android.intent.action.VIEW -n com.dsemu.drastic/com.dsemu.drastic.DraSticActivity -d 'file:///mnt/external_sd/ROMS/nds/Sonic%20Rush%20(Europe)%20(EnJaFrDeEsIt).zip'"
t "PSP LittleBigPlanet (PPSSPP)" org.ppsspp.ppsspp "am start -a android.intent.action.VIEW -n org.ppsspp.ppsspp/org.ppsspp.ppsspp.PpssppActivity -d 'file:///mnt/external_sd/ROMS/psp/LittleBigPlanet%20(Europe)%20(En,Fr,De,Es,It,Nl,Pt,Sv,No,Da,Fi,Pl,Ru).iso'"
t "N64 Duke Nukem 64 (Mupen64Plus AE)" org.mupen64plusae.v3.alpha "am start -a android.intent.action.VIEW -n org.mupen64plusae.v3.alpha/paulscode.android.mupen64plusae.SplashActivity -d 'file:///mnt/external_sd/ROMS/N64/Duke%20Nukem%2064%20(USA).n64'"
t "NeoGeo Metal Slug 2 (RetroArch FBNeo)" com.retroarch.ra32 "am start -a android.intent.action.VIEW -n com.retroarch.ra32/com.retroarch.browser.retroactivity.RetroActivityFuture --es ROM '/mnt/external_sd/ROMS/neogeo/mslug2t.zip' --es LIBRETRO '/data/data/com.retroarch.ra32/cores/fbneo_libretro_android.so' --es CONFIGFILE '/mnt/internal_sd/Android/data/com.retroarch.ra32/files/retroarch.cfg' --es SDCARD '/mnt/internal_sd' --es EXTERNAL '/mnt/external_sd'"
echo "===== FIN"

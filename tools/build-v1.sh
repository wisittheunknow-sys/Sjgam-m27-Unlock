#!/bin/bash
set -e
export MTOOLS_SKIP_CHECK=1
S=/var/mnt/stockage/sjgamM27/WORKING/firmware-v23-20261222-small
REL=/var/mnt/stockage/sjgamM27/WORKING/SJGAMFrontend-1.51-release.apk
OUT=/var/mnt/stockage/sjgamM27/release-v1/firmware
AFP=/tmp/opencode/afp/afptool-rs-linux-x86_64
W=/tmp/opencode/build-v1
rm -rf "$W"; mkdir -p "$W"
echo "== 1 remplacement du frontend dans system.img $(date +%H:%M:%S)"
debugfs -w -R "rm /app/SJGAMFrontend.apk" "$S/Image/system.img" >/dev/null 2>&1
debugfs -w -R "write $REL /app/SJGAMFrontend.apk" "$S/Image/system.img" >/dev/null 2>&1
debugfs -w -R "sif /app/SJGAMFrontend.apk mode 0100644" "$S/Image/system.img" >/dev/null 2>&1
debugfs -w -R "sif /app/SJGAMFrontend.apk uid 0" "$S/Image/system.img" >/dev/null 2>&1
debugfs -w -R "sif /app/SJGAMFrontend.apk gid 0" "$S/Image/system.img" >/dev/null 2>&1
debugfs -R "dump /app/SJGAMFrontend.apk $W/fe.apk" "$S/Image/system.img" >/dev/null 2>&1
a=$(md5sum $W/fe.apk | cut -c1-32); b=$(md5sum $REL | cut -c1-32)
[ "$a" = "$b" ] && echo "OK frontend release dans system.img" || { echo "FAIL frontend $a"; exit 1; }
set +e; e2fsck -fn "$S/Image/system.img" >$W/fsck-sys.log 2>&1; rc=$?; set -e
echo "fsck system rc=$rc"; [ $rc -eq 0 ] || { tail -n 5 $W/fsck-sys.log; exit 1; }
echo "== 2 suppression de packages.xml/packages.list dans userdata $(date +%H:%M:%S)"
debugfs -w -R "rm /system/packages.xml" "$S/Image/userdata.img" >/dev/null 2>&1
debugfs -w -R "rm /system/packages.list" "$S/Image/userdata.img" >/dev/null 2>&1
debugfs -R "ls /system" "$S/Image/userdata.img" 2>/dev/null | grep -c "packages" | sed 's/^/entrees packages restantes: /'
set +e; e2fsck -fn "$S/Image/userdata.img" >$W/fsck-data.log 2>&1; rc=$?; set -e
echo "fsck userdata rc=$rc"; [ $rc -eq 0 ] || { tail -n 5 $W/fsck-data.log; exit 1; }
echo "== 3 RKAF $(date +%H:%M:%S)"
"$AFP" pack-rkaf --model rk30sdk --manufacturer RK30SDK "$S" "$W/rkaf.img" | tail -n 1
echo "== 4 RKFW $(date +%H:%M:%S)"
mkdir -p "$W/rkfw" && cp "$S/Image/../RK3188Loader-V2.27.bin" "$W/rkfw/BOOT" 2>/dev/null || cp /var/mnt/stockage/sjgamM27/WORKING/firmware-v23-20261222/RK3188Loader-V2.27.bin "$W/rkfw/BOOT"
mv "$W/rkaf.img" "$W/rkfw/embedded-update.img"
cp /var/mnt/stockage/sjgamM27/WORKING/rkfw-test/rkfw-header.bin "$W/rkfw/"
mkdir -p "$OUT"
"$AFP" pack-rkfw "$W/rkfw" "$OUT/sjgam-m27-custom-v1.img" | tail -n 1
cd "$OUT" && md5sum sjgam-m27-custom-v1.img | tee sjgam-m27-custom-v1.img.md5
ls -l "$OUT" | awk '{print $5, $9}'
echo "== FIN $(date +%H:%M:%S)"

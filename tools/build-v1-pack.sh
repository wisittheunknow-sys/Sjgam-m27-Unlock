#!/bin/bash
set -e
S=/var/mnt/stockage/sjgamM27/WORKING/firmware-v23-20261222-small
OUT=/var/mnt/stockage/sjgamM27/release-v1/firmware
AFP=/tmp/opencode/afp/afptool-rs-linux-x86_64
W=/tmp/opencode/build-v1
mkdir -p "$W/rkfw" "$OUT"
echo "== 3 RKAF $(date +%H:%M:%S)"
"$AFP" pack-rkaf --model rk30sdk --manufacturer RK30SDK "$S" "$W/rkaf.img" | tail -n 1
echo "== 4 RKFW $(date +%H:%M:%S)"
cp "$S/RK3188Loader-V2.27.bin" "$W/rkfw/BOOT"
mv "$W/rkaf.img" "$W/rkfw/embedded-update.img"
cp /var/mnt/stockage/sjgamM27/WORKING/rkfw-test/rkfw-header.bin "$W/rkfw/"
"$AFP" pack-rkfw "$W/rkfw" "$OUT/sjgam-m27-custom-v1.img" | tail -n 1
cd "$OUT" && md5sum sjgam-m27-custom-v1.img > sjgam-m27-custom-v1.img.md5 && cat sjgam-m27-custom-v1.img.md5
ls -l "$OUT" | awk '{print $5, $9}'
echo "== FIN $(date +%H:%M:%S)"

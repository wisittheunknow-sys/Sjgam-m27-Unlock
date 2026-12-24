import re, os, subprocess, sys
SRC = "/var/mnt/stockage/sjgamM27/WORKING/firmware-v23-20261222-small/Image/userdata.img"
OUT = "/tmp/opencode/r2/userdata-r2.img"
PKGXML = "/tmp/opencode/r2/console/packages.xml"
PKGLIST = "/tmp/opencode/r2/console/packages.list"
LOCAL = "/tmp/opencode/r2/img-data"

uids = dict(re.findall(r'<package name="([^"]+)"[^\n]*?userId="(\d+)"', open(PKGXML, encoding="utf-8", errors="replace").read()))
print("packages with uid:", len(uids))

img_names = set()
out = subprocess.run(["debugfs", "-R", "ls /data", SRC], capture_output=True, text=True).stdout
for _, _, nm in re.findall(r'(\d+)\s+\((\d+)\)\s+(\S+)', out):
    if nm not in (".", "..") and not nm.startswith("lost"):
        img_names.add(nm)
targets = sorted(n for n in img_names if n in uids)
print("data dirs to fix:", len(targets), targets)

subprocess.run(["rm", "-rf", LOCAL]); os.makedirs(LOCAL)
subprocess.run(["cp", SRC, OUT], check=True)
cmds = []
for n in targets:
    subprocess.run(["debugfs", "-R", f"rdump /data/{n} {LOCAL}", SRC], capture_output=True)
    uid = uids[n]
    base = os.path.join(LOCAL, n)
    entries = [base] + [os.path.join(r, x) for r, ds, fs in os.walk(base) for x in ds + fs]
    for p in entries:
        if os.path.islink(p):
            continue
        rel = os.path.relpath(p, LOCAL)
        ip = "/data/" + rel
        cmds.append(f'sif "{ip}" uid {uid}')
        cmds.append(f'sif "{ip}" gid {uid}')
cmds.append('write "' + PKGXML + '" /system/packages.xml')
cmds.append('sif /system/packages.xml uid 1000')
cmds.append('sif /system/packages.xml gid 1000')
cmds.append('sif /system/packages.xml mode 0100660')
cmds.append('write "' + PKGLIST + '" /system/packages.list')
cmds.append('sif /system/packages.list uid 1000')
cmds.append('sif /system/packages.list gid 1032')
cmds.append('sif /system/packages.list mode 0100640')
open("/tmp/opencode/r2/cmds.txt", "w").write("\n".join(cmds) + "\n")
print("commands:", len(cmds))

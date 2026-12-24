#!/system/bin/sh
# ----------------------------------------------------------------------
#  sjgam_mouse.sh -- superviseur du demon souris SJGAM (bascule R1+R2)
#
#  Lance par /system/etc/install-recovery.sh au demarrage (root, classe
#  "main"), donc tot dans le boot, avant le framework.
#  Attend /dev/uinput + /dev/input/event0, lance /system/bin/mouse_daemon
#  et le relance s'il tombe. Un seul exemplaire tourne a la fois.
#
#  Gestionnaire de MODE souris (integre au demon) : TOUJOURS actif.
#    - /system/bin/sjgam_touchd : decide du sort du clic gauche :
#        MODE CLIC    (defaut) : clic natif, aucune injection tactile ;
#        MODE TACTILE           : clic traduit en appui uinput (drag inclus).
#      Bascule : maintenir SELECT 2 s. Mode public dans /dev/sjgam_touch_mode
#      (lu par com.sjgam.mouseosd pour le Toast).
#    - /system/bin/sjgam_touch_daemon.sh : vieux fallback shell (non utilise).
#
#  Pour revenir a l'ancien comportement (clic seul, sans gestion de mode) :
#    TOUCH=0 ci-dessous, puis relancer le service.
# ----------------------------------------------------------------------
D=/system/bin/mouse_daemon
T=/system/bin/sjgam_touchd
[ -x "$T" ] || T=/system/bin/sjgam_touch_daemon.sh
TOUCH=1
L=/data/local/tmp/mouse_daemon_autostart.log

# init tourne avec un umask 077 : sans cette ligne, /dev/sjgam_mouse
# serait cree en 0600 (illisible par l appli OSD -> plus de Toast).
# umask 0 => le demon cree le noeud en 0666.
umask 0

echo "superviseur souris : demarrage $(date)" >> $L 2>/dev/null

touch_started=0

# Boucle de surveillance du traducteur : le relance s'il s'arrete.
touch_watchdog() {
    while true; do
        "$T" >> $L 2>&1
        echo "superviseur souris : traducteur touch termine (rc=$?) $(date) -> relance dans 3s" >> $L 2>/dev/null
        sleep 3
    done
}

# Demarre UNE seule fois le watchdog (idempotent : start_touch est appele
# a chaque relance de mouse_daemon, mais le helper ne doit pas etre double).
start_touch() {
    [ "$TOUCH" = "1" ] || return
    [ "$touch_started" = "1" ] && return
    [ -x "$T" ] || return
    touch_started=1
    echo "superviseur souris : traducteur touch lance ($T) $(date)" >> $L 2>/dev/null
    touch_watchdog &
}

while true; do
    n=0
    while [ $n -lt 120 ]; do
        [ -e /dev/uinput ] && [ -e /dev/input/event0 ] && break
        sleep 1
        n=$((n+1))
    done
    echo "superviseur souris : peripheriques prets (attente ${n}s) $(date)" >> $L 2>/dev/null
    start_touch
    $D
    echo "superviseur souris : demon termine (rc=$?) $(date) -> relance dans 3s" >> $L 2>/dev/null
    sleep 3
    start_touch
done

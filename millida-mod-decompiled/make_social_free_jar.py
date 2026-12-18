#!/usr/bin/env python3
"""make_social_free_jar.py — genera build/origin-social-free.jar desde el jar original,
quitando TODAS las clases sociales (paquetes y clases conocidas). Sirve como
classpath de compilación y como fuente de clases no-sociales que faltan en fuentes.

Uso: python3 make_social_free_jar.py [--final CLASSES_DIR]
  sin --final: genera build/origin-social-free.jar (classpath de compilación)
  con --final: genera build/jars/jar final fusionando clases compiladas + recursos
               del repo + clases no-sociales del original
"""
import re
import sys
import zipfile
from pathlib import Path

BASE = Path(__file__).resolve().parent
import os
ORIGIN = Path(os.environ.get('ORIGIN_JAR') or BASE / 'origin/millida-mod-fabric-1.21.11-0.3.35.jar')
BUILD = BASE / 'build'

# Paquetes sociales completos (excluidos siempre)
SOCIAL_PKG = re.compile(
    r'^net/millida/(core/(duo|friends|hosting|irc|party|pass|telemetry)|mod/duo)/')

# Paquetes parcialmente sociales: excluir salvo lista blanca
SOCIAL_PARTIAL = 'net/millida/core/social/'
SOCIAL_KEEP = re.compile(r'^net/millida/core/social/(Sight|SightCache|VoicePhrases)[A-Za-z0-9$]*\.class$')

# Clases sociales concretas (con inner classes $ y variantes)
SOCIAL_NAMES = re.compile(
    r'^net/millida/(?:[a-z_0-9]+/)*(HostView|HostingScreens?|HubSocial|HubPartyApp|HubFriendsApp|'
    r'HubChatApp|HubPassApp|FriendsPage|SkyFriends|PartyView|PartyPlates|PartyPause|Graffiti|'
    r'PartyShare|DuoGlue|FriendRelay|SeasonPass|CloudConfigs|PlayedProfile[A-Za-z0-9]*|'
    r'HostInvite[A-Za-z0-9$]*|HostHint[A-Za-z0-9$]*|Room[A-Za-z0-9$]*|RoomCheck[A-Za-z0-9$]*|'
    r'RoomFlags[A-Za-z0-9$]*|RoomLogic[A-Za-z0-9$]*|RoomModeIcons[A-Za-z0-9$]*|InviteView[A-Za-z0-9$]*|'
    r'HostPayFlow[A-Za-z0-9$]*|PlanPicker[A-Za-z0-9$]*|HostPlanLogic[A-Za-z0-9$]*|'
    r'WizardPicker[A-Za-z0-9$]*|RoomInvites[A-Za-z0-9$]*|RoomManage[A-Za-z0-9$]*|RoomRows[A-Za-z0-9$]*|HostNewServer[A-Za-z0-9$]*|'
    r'RoomsNet|MomentPublisher|Spray[A-Za-z0-9]*|DuoScene|ChatBubbles|ChatDraft|ChatContent|'
    r'PartyCodec[A-Za-z0-9]*|FriendsCodec[A-Za-z0-9]*)[A-Za-z0-9$]*\.class$')

# Clases de UI social de mod/ui y hud/view que las fuentes ya no tienen
SOCIAL_UI = re.compile(
    r'^net/millida/(mod/ui|core/hud/view|core/menu)/'
    r'(HostingScreen|HostingScreens|HostView|HubSocial|HubPartyApp|HubFriendsApp|HubChatApp|'
    r'HubPassApp|FriendsPage|SkyFriends|PartyView|PartyPlates|PartyPause|DuoGlue|'
    r'RoomWizard|RoomWizardLogic)[A-Za-z0-9$]*\.class$')


def is_social(path):
    if SOCIAL_PKG.match(path):
        return True
    if path.startswith(SOCIAL_PARTIAL) and not SOCIAL_KEEP.match(path):
        return True
    if SOCIAL_NAMES.match(path):
        return True
    if SOCIAL_UI.match(path):
        return True
    return False


def merge_jar(out_path, classes_dir=None):
    """Fusiona: clases compiladas (si classes_dir) + recursos del repo + clases no-sociales del original."""
    out = BUILD / out_path if not str(out_path).startswith('/') else Path(out_path)
    out.parent.mkdir(parents=True, exist_ok=True)
    entries = {}
    # 1. clases compiladas de las fuentes
    if classes_dir:
        cdir = Path(classes_dir)
        for f in cdir.rglob('*'):
            if f.is_file():
                rel = f.relative_to(cdir).as_posix()
                entries[rel] = f.read_bytes()
    print(f'clases compiladas: {sum(1 for k in entries if k.endswith(".class"))}')
    # 2. clases no-sociales del jar original (no pisar las compiladas)
    added = skipped_social = skipped_dup = 0
    with zipfile.ZipFile(ORIGIN) as z:
        for info in z.infolist():
            if info.is_dir():
                continue
            p = info.filename
            if not is_social(p):
                if p in entries:
                    skipped_dup += 1
                else:
                    entries[p] = z.read(info)
                    added += 1
            else:
                skipped_social += 1
    print(f'del original: +{added} entradas, {skipped_social} sociales excluidas, {skipped_dup} ya presentes')
    # 3. recursos del repo por encima de todo (fabric.mod.json del fork, mixins, assets)
    rdir = BASE / 'src/main/resources'
    n_res = 0
    for f in rdir.rglob('*'):
        if f.is_file():
            rel = f.relative_to(rdir).as_posix()
            entries[rel] = f.read_bytes()
            n_res += 1
    print(f'recursos del repo: {n_res} (pisando si chocan)')
    with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as z:
        for p in sorted(entries):
            z.writestr(p, entries[p])
    print(f'OK: {out} ({out.stat().st_size / 1e6:.1f} MB, {len(entries)} entradas)')
    # verificación: ninguna clase social en el resultado
    bad = [p for p in entries if is_social(p)]
    print(f'verificación social: {len(bad)} clases sociales residuales')


if __name__ == '__main__':
    if '--final' in sys.argv:
        idx = sys.argv.index('--final')
        merge_jar(sys.argv[idx + 1] if idx + 1 < len(sys.argv) else '/home/z/my-project/download/fabiclient-1.21.11.jar',
                  classes_dir=str(BUILD / 'classes'))
    else:
        out = Path(os.environ.get('SOCIAL_FREE_OUT') or BUILD / 'origin-social-free.jar')
        out.parent.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(ORIGIN) as z, zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as zo:
            n = s = 0
            for info in z.infolist():
                if info.is_dir():
                    continue
                if is_social(info.filename):
                    s += 1
                else:
                    zo.writestr(info.filename, z.read(info))
                    n += 1
        print(f'origin-social-free.jar: {n} entradas conservadas, {s} sociales excluidas')

#!/usr/bin/env python3
"""make_fabiclient_version.py — construye el jar de FabiClient para una versión
de Minecraft a partir del jar ORIGINAL de esa versión (catálogo CDN de Millida).

El problema que resuelve: los jars per-versión anteriores reempaquetaban el
universal compilado contra 1.21.11 (bytecode Java 21) y declaraban java>=21,
crasheando en versiones que corren con Java 8/17 (p.ej. 1.16.5 con Java 8:
"necesita la versión 21 o posterior de java"). El origin de CADA versión ya
trae el bytecode y las dependencias correctas para su era (java>=8 en
1.15.2/1.16.5, >=17 en 1.17-1.20.4, >=21 en 1.20.6+), así que el jar social-free
por versión se construye desde ahí.

Pasos:
  1. localiza la variante en el catálogo, descarga el origin y verifica sha256
  2. clasifica entradas: sociales (regex consolidado) vs conservadas
  3. escanea el constant pool de las conservadas: referencias a sociales
  4. genera stubs (tools/SocialStubs.jar + ASM): firmas exactas, cuerpos vacíos
  5. parchea configs de mixins: fuera entradas cuya clase se eliminó
  6. parchea fabric.mod.json: id/version/nombre del fork, DEPENDS DEL ORIGIN intactos
  7. empaqueta y verifica: 0 sociales reales, cierre completo de referencias,
     bytecode correcto, configs válidas

Uso:
  python3 make_fabiclient_version.py --mc-version 1.16.5 \
      [--catalog variants.json] [--out build/versions] [--version 0.3.39]
"""
import hashlib
import io
import json
import os
import re
import shutil
import struct
import subprocess
import sys
import time
import urllib.request
import zipfile
from pathlib import Path

BASE = Path(__file__).resolve().parent
CDN = 'https://cdn.millida.net/mod/'
ASM_CANDIDATES = [
    BASE / 'tools-jar',                                        # repo (CI descarga aquí)
    Path(__file__).resolve().parent.parent / 'cdn/tools-jar',  # sandbox
    Path('/home/z/my-project/FabiClient/cdn/tools-jar'),       # sandbox (ruta legacy)
]
ASM_HOSTS = (
    'https://repo1.maven.org/maven2/',
    'https://maven-central.storage-download.googleapis.com/maven2/',  # espejo Google
    'https://repo.maven.apache.org/maven2/',
    'https://maven.aliyun.com/repository/public/',                     # espejo Aliyun
)
ASM_ARTIFACTS = ('org/ow2/asm/asm/9.9/asm-9.9.jar',
                 'org/ow2/asm/asm-tree/9.9/asm-tree-9.9.jar')


def _fetch_url(url, dest, timeout=120):
    """descarga una URL con User-Agent propio (Python-urllib sin UA recibe 429 antes)."""
    req = urllib.request.Request(
        url, headers={'User-Agent': 'FabClient-CI/0.3.40 (+github-actions)'})
    with urllib.request.urlopen(req, timeout=timeout) as r, open(dest, 'wb') as f:
        f.write(r.read())


def _download_mirrors(urls, dest, rounds=3, wait_mirror=4, wait_round=45):
    """descarga el primer URL que funcione, rotando espejos y esperando entre
    rondas: Maven Central (repo1) devuelve HTTP 429 a los runners de CI y 3
    reintentos inmediatos al mismo host siempre fallan."""
    last = None
    for rnd in range(rounds):
        for url in urls:
            try:
                _fetch_url(url, dest)
                if dest.stat().st_size == 0 or not zipfile.is_zipfile(dest):
                    raise RuntimeError('la respuesta no es un jar válido')
                return url
            except Exception as e:
                last = e
                dest.unlink(missing_ok=True)
                print(f'   fallo {url}: {e}')
                time.sleep(wait_mirror)
        if rnd + 1 < rounds:
            print(f'   ronda {rnd + 2}/{rounds} tras esperar {wait_round}s (¿429?)')
            time.sleep(wait_round)
    raise RuntimeError(f'todos los intentos fallaron: {last}')


def _resolve_asm_dir():
    """localiza asm-9.9.jar + asm-tree-9.9.jar en rutas conocidas; si no están
    (p. ej. el runner de CI), los descarga probando 4 espejos de Maven Central
    con espera y 3 rondas (el 429 de repo1 ya rompió una build)."""
    for p in ASM_CANDIDATES:
        if all((p / a.rsplit('/', 1)[1]).exists() for a in ASM_ARTIFACTS):
            return p
    dest = ASM_CANDIDATES[0]
    dest.mkdir(parents=True, exist_ok=True)
    for artifact in ASM_ARTIFACTS:
        name = artifact.rsplit('/', 1)[1]
        out = dest / name
        if out.exists() and out.stat().st_size > 0 and zipfile.is_zipfile(out):
            continue
        print(f'>> descargando {name} (4 espejos de Maven Central)')
        urls = tuple(h + artifact for h in ASM_HOSTS)
        try:
            ok = _download_mirrors(urls, out)
            print(f'   {name} OK desde {ok.split("/maven2/")[0]}')
        except RuntimeError as e:
            raise SystemExit(f'!! descarga de {name} falló en todos los espejos: {e}')
    return dest


ASM_CP = str(_resolve_asm_dir())

# --- lista social (make_social_free_jar.py) ----------------------------------
SOCIAL_PKG = re.compile(
    r'^net/millida/(core/(duo|friends|hosting|irc|party|pass|telemetry)|mod/duo)/')
SOCIAL_PARTIAL = 'net/millida/core/social/'
SOCIAL_KEEP = re.compile(r'^net/millida/core/social/(Sight|SightCache|VoicePhrases)[A-Za-z0-9$]*\.class$')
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
SOCIAL_UI = re.compile(
    r'^net/millida/(mod/ui|core/hud/view|core/menu)/'
    r'(HostingScreen|HostingScreens|HostView|HubSocial|HubPartyApp|HubFriendsApp|HubChatApp|'
    r'HubPassApp|FriendsPage|SkyFriends|PartyView|PartyPlates|PartyPause|DuoGlue|'
    r'RoomWizard|RoomWizardLogic)[A-Za-z0-9$]*\.class$')


def is_social(p):
    return (SOCIAL_PKG.match(p) is not None
            or (p.startswith(SOCIAL_PARTIAL) and not SOCIAL_KEEP.match(p))
            or SOCIAL_NAMES.match(p) is not None
            or SOCIAL_UI.match(p) is not None)


def classfile_major(data):
    if len(data) < 8 or data[:4] != b'\xca\xfe\xba\xbe':
        return None
    return struct.unpack('>H', data[6:8])[0]


def constant_pool_class_refs(data):
    if len(data) < 10 or data[:4] != b'\xca\xfe\xba\xbe':
        return set()
    r = io.BytesIO(data)
    r.read(4)
    r.read(4)
    n = struct.unpack('>H', r.read(2))[0]
    tags = [None] * n
    i = 1
    try:
        while i < n:
            tag = struct.unpack('B', r.read(1))[0]
            if tag == 1:
                ln = struct.unpack('>H', r.read(2))[0]
                tags[i] = ('u', r.read(ln))
            elif tag in (7, 8, 16, 19, 20):
                tags[i] = ('r', struct.unpack('>H', r.read(2))[0])
            elif tag == 15:
                tags[i] = ('r2', struct.unpack('>HH', r.read(4)))
            elif tag in (3, 4):
                r.read(4); tags[i] = ('x',)
            elif tag in (5, 6):
                r.read(8); tags[i] = ('x',); i += 1
            elif tag in (9, 10, 11, 12, 17, 18):
                tags[i] = ('r2', struct.unpack('>HH', r.read(4)))
            else:
                break
            i += 1
    except Exception:
        return set()
    names = set()
    for t in tags:
        if t and t[0] == 'r':
            j = t[1]
            if j < n and tags[j] and tags[j][0] == 'u':
                names.add(tags[j][1].decode('utf-8', 'replace'))
    return names


def dotted(entry):
    """'net.millida.mod.mixin.Foo$Bar' → 'net/millida/mod/mixin/Foo$Bar'"""
    if '.' not in entry:
        return entry
    pkg, _, cls = entry.rpartition('.')
    if '/' in entry or not pkg.replace('.', '').isidentifier():
        return entry
    return pkg.replace('.', '/') + '/' + cls


def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument('--mc-version', default=None)
    ap.add_argument('--loader', default='fabric', choices=['fabric', 'forge', 'neoforge'])
    ap.add_argument('--variant', default=None,
                    help='id de la variante del catálogo (p.ej. forge-1.16.5); anula --loader/--mc-version')
    ap.add_argument('--catalog', default=None)
    ap.add_argument('--origin-jar', default=None)
    ap.add_argument('--out', default=str(BASE / 'build/versions'))
    ap.add_argument('--version', default='0.3.41')
    args = ap.parse_args()

    loader = args.loader
    mc = args.mc_version
    cat = None
    if args.variant:
        cat_path = Path(args.catalog) if args.catalog else BASE.parent / 'variants.json'
        cat = json.loads(cat_path.read_text(encoding='utf-8'))
        cand = [v for v in cat['variants'] if v['id'] == args.variant]
        if not cand:
            print(f'!! la variante {args.variant} no está en el catálogo'); return 1
        loader = cand[0]['loaders'][0]
        m = re.match(r'^(?:fabianclient-mod|fabiclient-mod|fabiclient|millida-mod)-[a-z]+-(.+)-[\d.]+\.jar$', cand[0]['artifact'])
        if m:
            mc = m.group(1)
    if not mc:
        print('!! falta --mc-version (o --variant que la derive)'); return 1
    out_dir = Path(args.out)
    jars_dir = out_dir / 'jars'
    work = out_dir / f'origin-{loader}-{mc}'
    jars_dir.mkdir(parents=True, exist_ok=True)
    work.mkdir(parents=True, exist_ok=True)

    # --- 1. origin: catálogo → descarga → sha256 -----------------------------
    origin = Path(args.origin_jar) if args.origin_jar else None
    if origin is None:
        if cat is None:
            cat_path = Path(args.catalog) if args.catalog else BASE.parent / 'variants.json'
            cat = json.loads(cat_path.read_text(encoding='utf-8'))
        if args.variant:
            cand = [v for v in cat['variants'] if v['id'] == args.variant]
        else:
            cand = [v for v in cat['variants'] if v['loaders'][0] == loader
                    and re.match(r'^(?:fabianclient-mod|fabiclient-mod|fabiclient|millida-mod)-' + loader + re.escape('-' + mc) + r'-[\d.]+\.jar$', v['artifact'])]
        if not cand:
            print(f'!! sin variante {loader} para {mc} en el catálogo'); return 1
        v = cand[0]
        origin = work / v['artifact']
        # descarga con validación sha256 y reintentos con espera (una copia
        # truncada se elimina y se vuelve a bajar; la red puede cortar o dar 429)
        for attempt in range(5):
            if origin.exists() and origin.stat().st_size > 0:
                if hashlib.sha256(origin.read_bytes()).hexdigest() == v['sha256']:
                    break
                origin.unlink()  # copia corrupta/truncada: fuera
            try:
                _fetch_url(CDN + v['artifact'], origin)
            except Exception as e:
                if origin.exists():
                    origin.unlink()
                if attempt == 4:
                    print(f'!! descarga de {v["artifact"]} falló 5 veces: {e}'); return 1
                time.sleep(5 + 10 * attempt)  # 5s, 15s, 25s, 35s
        h = hashlib.sha256(origin.read_bytes()).hexdigest()
        assert h == v['sha256'], f'sha256 no coincide para {mc}: {h}'
        print(f'origin {v["artifact"]}: sha256 OK ({origin.stat().st_size} B, javaMajor catálogo={v["javaMajor"]})')

    z = zipfile.ZipFile(origin)
    names = [n for n in z.namelist() if not n.endswith('/')]
    classes = [n for n in names if n.endswith('.class')]
    social = [n for n in classes if is_social(n)]
    kept = [n for n in classes if not is_social(n)]
    social_int = {c[:-6] for c in social}
    kept_int = {c[:-6] for c in kept}

    # --- 2/3. referencias kept→social ----------------------------------------
    refs = set()
    for n in kept:
        refs |= {r for r in constant_pool_class_refs(z.read(n)) if r in social_int}
    refs_path = work / 'refs.txt'
    refs_path.write_text('\n'.join(sorted(refs)), encoding='utf-8')
    social_path = work / 'social.txt'
    social_path.write_text('\n'.join(sorted(social_int)), encoding='utf-8')
    print(f'sociales: {len(social)} | conservadas: {len(kept)} | refs kept→social: {len(refs)}')

    # --- 4. stubs -------------------------------------------------------------
    stubs_dir = work / 'stubs'
    if stubs_dir.exists():
        shutil.rmtree(stubs_dir)
    stubs_dir.mkdir(parents=True)
    report_path = work / 'stubs-report.txt'
    # compilar la herramienta si no está (CI no commitea .class)
    stub_cls = BASE / 'tools' / 'SocialStubs.class'
    if not stub_cls.exists():
        javac = shutil.which('javac') or str(Path(shutil.which('java') or 'java').parent / 'javac')
        subprocess.run([javac, '-cp', f'{ASM_CP}/asm-9.9.jar:{ASM_CP}/asm-tree-9.9.jar',
                        str(BASE / 'tools' / 'SocialStubs.java')], check=True, cwd=str(BASE / 'tools'))
    # java de preferencia JAVA_HOME (setup-java en CI): el MISMO JDK que compila
    # SocialStubs (si el runner usara el java del sistema sería antiguo y no
    # cargaría bytecode 65). Fallback: PATH, luego el java junto a python.
    jh = os.environ.get('JAVA_HOME')
    java = None
    if jh and (Path(jh) / 'bin/java').exists():
        java = Path(jh) / 'bin/java'
    if java is None:
        java = shutil.which('java') or 'java'
    cp = f'{BASE}/tools:{ASM_CP}/asm-9.9.jar:{ASM_CP}/asm-tree-9.9.jar'
    proc = subprocess.run([str(java), '-cp', cp, 'SocialStubs', str(origin), str(refs_path),
                           str(social_path), str(stubs_dir), str(report_path)], capture_output=True, text=True)
    if proc.returncode != 0:
        print('!! SocialStubs falló:'); print(proc.stdout[-2000:]); print(proc.stderr[-3000:])
        return 1
    stubs = sorted(p.relative_to(stubs_dir).as_posix() for p in stubs_dir.rglob('*.class'))
    stub_int = {s[:-6] for s in stubs}
    print(f'stubs generados: {len(stubs)}')

    # --- 5. configs de mixins: fuera entradas cuya clase no queda -------------
    fmj = json.loads(z.read('fabric.mod.json')) if 'fabric.mod.json' in names else None
    patched_cfgs = {}
    cfg_names = set(fmj.get('mixins', [])) if fmj else set()
    cfg_names |= {n for n in names if re.match(r'^millida\.[a-z.]*mixins[a-z.]*\.json$', n)}
    dropped_entries = 0
    for cfg in sorted(cfg_names):
        if cfg not in names:
            continue
        m = json.loads(z.read(cfg))
        changed = False
        for key in ('mixins', 'client'):
            lst = m.get(key)
            if not isinstance(lst, list):
                continue
            keep = []
            for e in lst:
                if isinstance(e, dict):  # {'name': ..., 'option': {...}} enMixinStyle
                    internal = dotted(e.get('name', ''))
                    ok = internal in kept_int
                else:
                    internal = dotted(e)
                    ok = internal in kept_int
                if ok:
                    keep.append(e)
                else:
                    changed = True
                    dropped_entries += 1
            m[key] = keep
        patched_cfgs[cfg] = (json.dumps(m, ensure_ascii=False, indent=2) + '\n').encode('utf-8')
    print(f'configs mixin parcheadas: {len(patched_cfgs)} ({dropped_entries} entradas sociales fuera)')

    # --- 6. metadatos del fork -------------------------------------------------
    # fabric: fabric.mod.json (id/version/nombre del fork, DEPENDS DEL ORIGIN intactos)
    # forge/neoforge: mcmod.info + mods.toml — el modId INTERNO se conserva (debe
    # coincidir con la anotación @Mod del bytecode y con las rutas de assets);
    # lo visible (nombre, versión, autores, descripción, enlaces) pasa a FabiClient.
    FORK_DESC = 'Skins, capas, cosméticos, HUD y animaciones de FabiClient.'
    FORK_URL = 'https://github.com/Fabi-Apps/FabiClient'
    patched_meta = {}
    if fmj is not None:
        fmj['id'] = 'fabiclient'
        fmj['version'] = args.version
        fmj['name'] = 'FabiClient'
        fmj['description'] = FORK_DESC
        fmj['authors'] = ['FabiClient']
        fmj['contact'] = {'homepage': FORK_URL, 'sources': FORK_URL}
        if fmj.get('icon') and fmj['icon'] not in names:
            fmj.pop('icon', None)
        patched_meta['fabric.mod.json'] = (json.dumps(fmj, ensure_ascii=False, indent=2) + '\n').encode('utf-8')
    else:
        if 'mcmod.info' in names:
            mci = json.loads(z.read('mcmod.info'))
            for m in (mci if isinstance(mci, list) else [mci]):
                if not isinstance(m, dict):
                    continue
                m['name'] = 'FabiClient'
                m['description'] = FORK_DESC
                m['version'] = args.version
                if 'url' in m:
                    m['url'] = FORK_URL
                m['authorList'] = ['FabiClient']
                if 'credits' in m:
                    m['credits'] = 'FabiClient (fork social-free de Millida)'
            patched_meta['mcmod.info'] = (json.dumps(mci, ensure_ascii=False, indent=2) + '\n').encode('utf-8')
        for toml in ('META-INF/mods.toml', 'META-INF/neoforge.mods.toml'):
            if toml not in names:
                continue
            txt = z.read(toml).decode('utf-8')
            txt = re.sub(r'^version = ".*"', f'version = "{args.version}"', txt, flags=re.M)
            txt = re.sub(r'^displayName = ".*"', 'displayName = "FabiClient"', txt, flags=re.M)
            txt = re.sub(r'^authors = ".*"', 'authors = "FabiClient"', txt, flags=re.M)
            txt = re.sub(r'^description = ".*"', f'description = "{FORK_DESC}"', txt, flags=re.M)
            txt = re.sub(r'^displayURL = ".*"', f'displayURL = "{FORK_URL}"', txt, flags=re.M)
            txt = re.sub(r'^issueTrackerURL = ".*"', f'issueTrackerURL = "{FORK_URL}"', txt, flags=re.M)
            patched_meta[toml] = txt.encode('utf-8')

    # --- 7. empaquetar ---------------------------------------------------------
    out_jar = jars_dir / f'fabiclient-mod-{loader}-{mc}-{args.version}.jar'
    with zipfile.ZipFile(out_jar, 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as zo:
        for n in names:
            if n.endswith('.class') and n[:-6] in social_int:
                continue  # clase social del origin fuera; su stub entra en el bloque siguiente
            if n.startswith('META-INF/') and n.endswith(('.SF', '.RSA', '.DSA', '.EC')):
                continue
            if n in patched_meta:
                zo.writestr(n, patched_meta[n])
            elif n in patched_cfgs:
                zo.writestr(n, patched_cfgs[n])
            else:
                zo.writestr(n, z.read(n))
        for s in stubs:  # stubs por cada clase social referenciada (cuerpos vacíos)
            zo.writestr(s, (stubs_dir / s).read_bytes())

    # --- 8. verificación --------------------------------------------------------
    zo = zipfile.ZipFile(out_jar)
    all_entries = zo.namelist()
    dupes = len(all_entries) - len(set(all_entries))
    final_names = set(all_entries)
    final_classes = [n for n in final_names if n.endswith('.class') and not n.startswith('META-INF/jars/')]
    real_social = [n for n in final_classes if is_social(n) and n[:-6] not in stub_int]
    majors = {}
    for n in final_classes:
        m = classfile_major(zo.read(n))
        majors[m] = majors.get(m, 0) + 1
    # cierre de referencias: toda clase social referenciada debe existir (stub o conservada)
    open_refs = set()
    for n in final_classes:
        if n[:-6] in stub_int:
            continue
        for r in constant_pool_class_refs(zo.read(n)):
            if r in social_int and f'{r}.class' not in final_names:
                open_refs.add(r)
    # configs: toda entrada debe existir
    missing_mixin = []
    for cfg in patched_cfgs:
        m = json.loads(zo.read(cfg))
        for e in m.get('mixins', []) + m.get('client', []):
            name = e.get('name') if isinstance(e, dict) else e
            if dotted(name) not in {x[:-6] for x in final_classes}:
                missing_mixin.append(f'{cfg}:{name}')
    if fmj is not None:
        fmj2 = json.loads(zo.read('fabric.mod.json'))
        depends = fmj2['depends']
        ep_missing = [c for cs in fmj2.get('entrypoints', {}).values() for c in cs
                      if dotted(c) + '.class' not in final_names]
    else:
        depends = {}
        ep_missing = []
        # verificación de metadatos forge/neoforge parcheados
        meta_ok = True
        if 'mcmod.info' in final_names:
            mci = json.loads(zo.read('mcmod.info'))
            first = mci[0] if isinstance(mci, list) and mci else {}
            meta_ok &= first.get('name') == 'FabiClient' and first.get('version') == args.version
        for toml in ('META-INF/mods.toml', 'META-INF/neoforge.mods.toml'):
            if toml in final_names:
                t = zo.read(toml).decode('utf-8')
                meta_ok &= 'displayName = "FabiClient"' in t and f'version = "{args.version}"' in t
        if not meta_ok:
            print('!! metadatos forge/neoforge sin rebrand'); return 1
    sha = hashlib.sha256(out_jar.read_bytes()).hexdigest()
    print(f'== {out_jar.name}: {out_jar.stat().st_size} B')
    print(f'   depends (origin intacto): {json.dumps(depends)}')
    print(f'   sociales REALES residuales: {len(real_social)} | stubs presentes: {len(stub_int)}')
    print(f'   refs abiertas (cierre incompleto): {len(open_refs)}')
    print(f'   entradas mixin sin clase: {len(missing_mixin)} | entrypoints sin clase: {len(ep_missing)} | duplicados: {dupes}')
    print(f'   bytecode majors: {dict(sorted(majors.items()))}')
    print(f'   sha256: {sha}')
    ok = (not real_social and not open_refs and not missing_mixin and not ep_missing and dupes == 0)
    (jars_dir / f'{out_jar.stem}.meta.json').write_text(json.dumps({
        'mc': mc, 'loader': loader, 'jar': out_jar.name, 'sha256': sha,
        'size': out_jar.stat().st_size, 'stubs': len(stub_int),
        'depends': depends, 'majors': {str(k): v for k, v in majors.items()},
        'ok': ok, 'open_refs': sorted(open_refs)[:20],
    }, ensure_ascii=False, indent=1), encoding='utf-8')
    if not ok:
        print('!! VERIFICACIÓN FALLIDA'); return 1
    print('   VERIFICACIÓN OK')
    return 0


if __name__ == '__main__':
    sys.exit(main())

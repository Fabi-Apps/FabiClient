#!/usr/bin/env python3
"""
make_mojmap_map.py — compone el mapa intermediary -> nombres reales de Mojang
(1.21.11) para construir el jar de la serie 26.x (juego unobfuscated).

Cadena:
  intermediary (tiny v2 de Fabric, 1.21.11)
      -> obf 1.21.11 -> named 1.21.11 (client_mappings oficial de Mojang)
  = intermediary -> named

Salida:
  build/mojmap/intermediary-to-named.tiny   (tiny v2, para tiny-remapper y
                                             para reescribir fuentes)
  Estadísticas de supervivencia: cuántas clases del mapa siguen existiendo
  con el mismo nombre en el client.jar de 26.4 (unobfuscated).

Uso: python3 make_mojmap_map.py [directorio_del_proyecto]
"""
import json
import re
import sys
import urllib.request
import zipfile
from pathlib import Path

BASE = Path(sys.argv[1] if len(sys.argv) > 1 else Path(__file__).resolve().parent)
OUT = BASE / 'build/mojmap'
MC_REF = '1.21.11'          # versión de referencia del mapa
MC_FUTURE = '26.4'          # versión unobfuscated destino
MAVEN = 'https://maven.fabricmc.net/net/fabricmc/intermediary/{v}/intermediary-{v}-v2.jar'

DESC_TYPE = re.compile(r'L([A-Za-z0-9_$/]+);')


def fetch(url: str, dest: Path) -> Path:
    if not dest.exists():
        print(f'>> descargando {url}')
        dest.parent.mkdir(parents=True, exist_ok=True)
        urllib.request.urlretrieve(url, dest)
    return dest


def read_intermediary_tiny(version: str, cache: Path) -> dict:
    """(classes: interp->obf, methods: (owner_interp, desc_official, interp)->name, fields: (owner_interp, interp)->name)"""
    jar = fetch(MAVEN.format(v=version), cache / f'intermediary-{version}-v2.jar')
    with zipfile.ZipFile(jar) as z:
        tiny = z.read('mappings/mappings.tiny').decode('utf-8')
    classes, methods, fields = {}, {}, {}
    owner = None
    for line in tiny.split('\n'):
        parts = line.strip().split('\t')
        if parts[0] == 'c' and len(parts) >= 3:
            owner = parts[1]
            classes[parts[2]] = parts[1]
        elif parts[0] == 'm' and len(parts) >= 4 and owner:
            methods[(owner, parts[1], parts[3])] = parts[2]
        elif parts[0] == 'f' and len(parts) >= 4 and owner:
            fields[(owner, parts[3])] = parts[2]
    return {'classes': classes, 'methods': methods, 'fields': fields}


PRIM = {'void': 'V', 'boolean': 'Z', 'byte': 'B', 'char': 'C', 'short': 'S',
        'int': 'I', 'long': 'J', 'float': 'F', 'double': 'D'}
JAVA_LANG = {'String', 'Object', 'Iterable', 'Comparable', 'Runnable', 'CharSequence',
             'StringBuilder', 'Thread', 'Throwable', 'Exception', 'RuntimeException',
             'Class', 'Enum', 'Record', 'Void', 'Number', 'Boolean', 'Byte', 'Character',
             'Short', 'Integer', 'Long', 'Float', 'Double', 'Math', 'System', 'AutoCloseable',
             'Cloneable', 'Deprecated', 'Override', 'SafeVarargs', 'FunctionalInterface'}
GENERIC = re.compile(r'<[^<>]*>')


def canon_type(jtype: str) -> str:
    """Tipo java-style (net.minecraft.X[], List<String>, int) -> descriptor named."""
    jtype = jtype.strip()
    dims = 0
    while jtype.endswith('[]'):
        dims += 1
        jtype = jtype[:-2].strip()
    while '<' in jtype:
        jtype = GENERIC.sub('', jtype).strip()
    if jtype in PRIM:
        base = PRIM[jtype]
    elif jtype in JAVA_LANG:
        base = 'Ljava/lang/' + jtype + ';'
    else:
        base = 'L' + jtype.replace('.', '/') + ';'
    return '[' * dims + base


def canon_sig(args: str, ret: str) -> str:
    """'int,net.minecraft.X' + 'void' -> '(I)L...;' estilo descriptor."""
    params = ''
    for a in args.split(','):
        a = a.strip()
        if a:
            params += canon_type(a)
    return f'({params}){canon_type(ret)}'


def read_client_mappings(version: str, cache: Path) -> dict:
    """client.txt (ProGuard, con prefijos de línea opcionales) ->
    classes: obf -> named; methods: (obf_owner, obf_name) -> [(named, sig_canon)];
    fields: (obf_owner, obf_name) -> named."""
    manifest = json.loads(urllib.request.urlopen(
        'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json').read())
    url = next(v['url'] for v in manifest['versions'] if v['id'] == version)
    meta = json.loads(urllib.request.urlopen(url).read())
    txt = fetch(meta['downloads']['client_mappings']['url'],
                cache / f'client-mappings-{version}.txt').read_text(encoding='utf-8')
    classes, methods, fields = {}, {}, {}
    obf_owner = None
    line_no = re.compile(r'^\s+(?:\d+:\d+:)?(.*)$')
    for raw in txt.split('\n'):
        if not raw.strip() or raw.startswith('#'):
            continue
        if not raw.startswith(' '):
            m = re.match(r'^(\S+) -> (\S+):$', raw.strip())
            if m:
                classes[m.group(2)] = m.group(1).replace('.', '/')
                obf_owner = m.group(2)
            continue
        line = line_no.match(raw).group(1).strip()
        if ' -> ' not in line:
            continue
        left, right = line.split(' -> ', 1)
        right = right.strip()
        obf_name = right.split('(', 1)[0]
        if obf_owner is None:
            continue
        if '(' in left:
            ret = left.split(' ', 1)[0].strip()
            name_args = left.split(' ', 1)[1] if ' ' in left else ''
            args = name_args[name_args.index('(') + 1:name_args.rindex(')')] if '(' in name_args else ''
            sig = canon_sig(args, ret)
            methods.setdefault((obf_owner, obf_name), []).append((left.split(' ', 1)[1].split('(')[0].strip(), sig))
        else:
            fields[(obf_owner, obf_name)] = left.split(' ', 1)[1].strip()
    return {'classes': classes, 'methods': methods, 'fields': fields}


def translate_desc(desc: str, cls: dict) -> str:
    """Traduce los tipos de un descriptor oficial-obf a named."""
    return DESC_TYPE.sub(lambda m: 'L' + cls.get(m.group(1), m.group(1)) + ';', desc)


def salvage_old_ids(cache: Path, ref_version: str, old_version: str,
                    cls_map: dict, have_methods: set, have_fields: set,
                    ref_inter: dict, ref_moj: dict) -> tuple[dict, dict]:
    """IDs retirados del intermediary actual: se recuperan de un tiny antiguo.
    Métodos/campos: el NOMBRE named persiste entre versiones -> id -> nombre.
    Clases: se busca el named antiguo dentro del mapa nuevo; si no está, se usa
    el named antiguo (best effort)."""
    old = read_intermediary_tiny(old_version, cache)
    old_moj = read_client_mappings(old_version, cache)
    # clase: intermediary -> named (vieja cadena)
    old_cls = {}
    for interp, obf in old['classes'].items():
        named = old_moj['classes'].get(obf)
        if named:
            old_cls[interp] = named
    by_simple = {}
    for named in cls_map.values():
        by_simple.setdefault(named.split('/')[-1], []).append(named)

    new_methods, new_fields, new_classes = {}, {}, {}
    for (owner, desc, interp), obf_name in old['methods'].items():
        if interp in have_methods:
            continue
        cands = old_moj['methods'].get((owner, obf_name), [])
        if len(cands) == 1:
            new_methods[interp] = cands[0][0]
        elif cands:
            names = {n for n, _ in cands}
            if len(names) == 1:
                new_methods[interp] = names.pop()
    for (owner, interp), obf_name in old['fields'].items():
        if interp not in have_fields and interp in old_moj['fields'].get((owner, obf_name), {}) if False else True:
            named = old_moj['fields'].get((owner, obf_name))
            if named:
                new_fields[interp] = named
    for interp, named_old in old_cls.items():
        full = 'net/minecraft/' + interp if not interp.startswith('net/minecraft/') else interp
        if full in cls_map:
            continue
        simple = named_old.split('/')[-1]
        cands = by_simple.get(simple, [])
        new_classes[full] = cands[0] if len(cands) == 1 else named_old
    return new_methods, new_fields, new_classes


def main() -> None:
    cache = OUT / 'cache'
    inter = read_intermediary_tiny(MC_REF, cache)
    moj = read_client_mappings(MC_REF, cache)

    # clase: intermediary -> named
    cls_map = {}
    for interp, obf in inter['classes'].items():
        named = moj['classes'].get(obf)
        if named:
            cls_map[interp] = named

    # métodos: method_xxxx -> named (desambiguado por firma traducida)
    method_map, missing_m, ambiguous_m = {}, 0, 0
    for (owner, desc, interp), obf_name in inter['methods'].items():
        if not moj['classes'].get(owner):
            missing_m += 1
            continue
        named_desc = translate_desc(desc, moj['classes'])
        candidates = moj['methods'].get((owner, obf_name), [])
        if not candidates:
            missing_m += 1
            continue
        exact = [named for named, sig in candidates if sig == named_desc]
        if len(exact) == 1:
            method_map[interp] = exact[0]
        elif len(candidates) == 1:
            method_map[interp] = candidates[0][0]
        else:
            ambiguous_m += 1
            missing_m += 1

    # campos: field_xxxx -> named
    field_map, missing_f = {}, 0
    for (owner, interp), obf_name in inter['fields'].items():
        if not moj['classes'].get(owner):
            missing_f += 1
            continue
        named = moj['fields'].get((owner, obf_name))
        if named:
            field_map[interp] = named
        else:
            missing_f += 1

    # Salvamento de IDs retirados con un tiny antiguo
    sm, sf, sc = salvage_old_ids(cache, MC_REF, '1.21.4', cls_map,
                                 set(method_map), set(field_map),
                                 inter, moj)
    method_map.update(sm)
    field_map.update(sf)
    cls_map.update(sc)
    print(f'salvados del tiny 1.21.4: {len(sm)} métodos, {len(sf)} campos, {len(sc)} clases')

    OUT.mkdir(parents=True, exist_ok=True)
    tiny_lines = ['tiny\t2\t0\tintermediary\tnamed']
    for interp, named in cls_map.items():
        tiny_lines.append(f'c\t{interp}\t{named}')
    for (owner, desc, interp), obf_name in inter['methods'].items():
        named_owner = moj['classes'].get(owner)
        named = method_map.get(interp)
        if not named_owner or not named:
            continue
        tiny_lines.append(f'\tm\t{interp}\t{named}\t{translate_desc(desc, moj["classes"])}')
    for (owner, interp), obf_name in inter['fields'].items():
        named_owner = moj['classes'].get(owner)
        named = field_map.get(interp)
        if not named_owner or not named:
            continue
        tiny_lines.append(f'\tf\t{interp}\t{named}\t')
    tiny_path = OUT / 'intermediary-to-named.tiny'
    tiny_path.write_text('\n'.join(tiny_lines) + '\n', encoding='utf-8')

    print(f'clases mapeadas: {len(cls_map)}/{len(inter["classes"])}')
    print(f'métodos mapeados: {len(method_map)} (sin resolver: {missing_m}, ambiguos: {ambiguous_m})')
    print(f'campos mapeados: {len(field_map)} (sin resolver: {missing_f})')

    # Estadística: supervivencia de nombres de clase en el client 26.4
    manifest = json.loads(urllib.request.urlopen(
        'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json').read())
    fut_url = next(v['url'] for v in manifest['versions'] if v['id'] == MC_FUTURE)
    fut_meta = json.loads(urllib.request.urlopen(fut_url).read())
    client_264 = fetch(fut_meta['downloads']['client']['url'], cache / f'client-{MC_FUTURE}.jar')
    future_classes = set()
    with zipfile.ZipFile(client_264) as z:
        for n in z.namelist():
            if n.startswith('net/minecraft/') and n.endswith('.class'):
                future_classes.add(n[:-6])
    have = sum(1 for named in cls_map.values() if named in future_classes)
    print(f'supervivencia de clases named en {MC_FUTURE}: {have}/{len(cls_map)} ({100*have/max(1,len(cls_map)):.1f}%)')

    json.dump({'classes': cls_map, 'methods': method_map, 'fields': field_map},
              (OUT / 'maps.json').open('w'), ensure_ascii=False)
    print(f'>> OK: {tiny_path} y {OUT / "maps.json"}')


if __name__ == '__main__':
    main()

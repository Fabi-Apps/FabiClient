#!/usr/bin/env python3
"""
make_compat_map.py — genera assets/millida/compat-map.json.

Para cada versión de Minecraft analizada descarga su mapping intermediary
(maven de Fabric), construye el conjunto de IDs class_/method_/field_ que
existen en esa versión, y compara con los IDs que cada mixin del mod
referencia en su fuente. Un mixin se considera seguro en una versión solo
si TODOS los IDs que usa existen ahí; los que no, entran en la lista
"skip" de esa versión y VersionGate los salta en runtime.

El target del build (1.21.11) siempre compila (las fuentes se compilan
contra él), pero igual se lista para detectar IDs huérfanos.

Uso: python3 make_compat_map.py [directorio_del_proyecto]
"""
import json
import re
import subprocess
import sys
import tempfile
import urllib.request
import zipfile
from pathlib import Path

BASE = Path(sys.argv[1] if len(sys.argv) > 1 else Path(__file__).resolve().parent)
RESOURCES = BASE / 'src/main/resources'
TARGET = '1.21.11'
# 26.x no tiene intermediary (juego unobfuscated): se cubre con el build dedicado
VERSIONS = ['1.14.4', '1.15.2', '1.16.5', '1.17.1', '1.18.2', '1.19.2', '1.19.4',
            '1.20.1', '1.20.4', '1.21.1', '1.21.4', '1.21.9', TARGET]
MAVEN = 'https://maven.fabricmc.net/net/fabricmc/intermediary/{v}/intermediary-{v}-v2.jar'
# Versiones pre-1.14: intermediary de Legacy Fabric (loader para 1.7.10-1.13.2).
# Numeración propia, distinta de la oficial; se mide pero el guard pre-1.14
# ya mantiene el mod inerte ahí.
LEGACY_VERSIONS = ['1.7.10', '1.8.9', '1.12.2', '1.13.2']
LEGACY_MAVEN = 'https://maven.legacyfabric.net/net/legacyfabric/intermediary/{v}/intermediary-{v}-v2.jar'
ID_RE = re.compile(r'\b(?:class|method|field)_[0-9]+\b')

JAVA = BASE / 'src/main/java/net/millida/mod'
MIXIN_DIRS = [
    JAVA / 'mixin',
    JAVA / 'actions/mixing',
    JAVA / 'actions/mixin',
    JAVA / 'actions/mixinv',
]


def intermediary_ids(version: str, legacy: bool = False) -> set[str]:
    """IDs intermediary definidos en el mapping de la versión."""
    url = (LEGACY_MAVEN if legacy else MAVEN).format(v=version)
    with tempfile.TemporaryDirectory() as tmp:
        jar = Path(tmp) / 'i.jar'
        urllib.request.urlretrieve(url, jar)
        tiny = None
        with zipfile.ZipFile(jar) as z:
            for name in z.namelist():
                if name.endswith('mappings.tiny'):
                    tiny = z.read(name).decode('utf-8', 'replace')
                    break
        if tiny is None:
            raise RuntimeError(f'{version}: mappings.tiny no encontrado')
        return set(ID_RE.findall(tiny))


def mixin_refs() -> dict[str, set[str]]:
    """IDs intermediary referenciados en cada fuente de mixin."""
    out = {}
    for d in MIXIN_DIRS:
        if not d.is_dir():
            continue
        for f in sorted(d.glob('*.java')):
            text = f.read_text(encoding='utf-8', errors='replace')
            out[f.stem] = set(ID_RE.findall(text))
    return out


def main() -> None:
    refs = mixin_refs()
    total = len(refs)
    print(f'mixins analizados: {total}')
    skip: dict[str, list[str]] = {}
    target_ids = intermediary_ids(TARGET)
    orphan = {name: sorted(refs - target_ids) for name, refs in refs.items() if refs - target_ids}
    if orphan:
        print(f'IDs huérfanos en el target (mixins afectados): {len(orphan)}')
        for name, ids in list(orphan.items())[:10]:
            print(f'  {name}: {", ".join(ids[:6])}')

    for version in VERSIONS:
        ids = intermediary_ids(version)
        bad = sorted(name for name, r in refs.items() if r - ids)
        if version == TARGET and orphan:
            # IDs que ni siquiera existen en el target nunca aplicarán bien
            bad = sorted(set(bad) | set(orphan))
        skip[version] = bad
        print(f'{version:>9}: {total - len(bad)}/{total} mixins seguros, {len(bad)} se saltan')

    legacy_skip: dict[str, list[str]] = {}
    for version in LEGACY_VERSIONS:
        ids = intermediary_ids(version, legacy=True)
        bad = sorted(name for name, r in refs.items() if r - ids)
        legacy_skip[version] = bad
        print(f'legacy {version:>7}: {total - len(bad)}/{total} mixins seguros (guard pre-1.14 los mantiene inertes)')

    out = {
        '_generator': 'make_compat_map.py — IDs intermediary por versión; los mixins listados usan IDs ausentes y VersionGate los salta',
        'target': TARGET,
        'skip': skip,
        'legacy': {
            '_note': 'Versiones 1.7.10-1.13.2 vía Legacy Fabric: intermediary con numeración propia; el guard pre-1.14 del mod deja los mixins en cero y la init hace early-return',
            'skip': legacy_skip,
        },
    }
    dest = RESOURCES / 'assets/millida/compat-map.json'
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(json.dumps(out, ensure_ascii=False, indent=1), encoding='utf-8')
    print(f'>> OK: {dest}')


if __name__ == '__main__':
    main()

#!/usr/bin/env python3
"""make_corrected_catalog.py — genera variants.json (mismo formato que el catálogo
CDN del autor) con los jars social-free de FabiClient generados por
make_fabiclient_version.py (cada jar con su .meta.json al lado).

Cubre las tres familias del catálogo: fabric+quilt (1.15.2–1.21.11), forge
(1.7.10–1.21.11) y neoforge (1.20.4–1.21.11). La serie 26.x queda excluida.

Uso:
  python3 make_corrected_catalog.py [--catalog <variants.json>]
                                    [--jars-dir <dir con *.jar + *.meta.json>]
                                    [--out <variants.json de salida>]
                                    [--version 0.3.40]
"""
import argparse
import json
import re
import sys
from pathlib import Path

PARKED_26 = ('26.1', '26.2', '26.3')


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--catalog', default='variants.json')
    ap.add_argument('--jars-dir', default=None)
    ap.add_argument('--out', default='variants.json')
    ap.add_argument('--version', default='0.3.41')
    args = ap.parse_args()
    jars_dir = Path(args.jars_dir) if args.jars_dir else Path(__file__).resolve().parent / 'build/versions/jars'
    ver = args.version

    cat = json.loads(Path(args.catalog).read_text(encoding='utf-8'))
    out, skipped = [], []
    for v in cat['variants']:
        loader = v['loaders'][0]
        m = re.match(r'^(?:fabianclient-mod|fabiclient-mod|fabiclient|millida-mod)-([a-z]+)-(.+)-[\d.]+\.jar$', v['artifact'])
        if not m:
            skipped.append(v['id'])
            continue
        ld, mc = m.group(1), m.group(2)
        if loader == 'fabric':
            loaders = ['fabric', 'quilt'] if 'quilt' in v['loaders'] else ['fabric']
        else:
            loaders = [loader]
        if mc.startswith(PARKED_26):
            skipped.append(v['id'] + ' (26.x aparcada)')
            continue
        jar = jars_dir / f'fabiclient-mod-{ld}-{mc}-{ver}.jar'
        meta_p = jars_dir / f'fabiclient-mod-{ld}-{mc}-{ver}.meta.json'
        if not jar.exists() or not meta_p.exists():
            skipped.append(f"{v['id']} (sin build)")
            continue
        meta = json.loads(meta_p.read_text(encoding='utf-8'))
        if not meta.get('ok'):
            skipped.append(f"{v['id']} (verificación fallida)")
            continue
        entry = {
            'id': v['id'],
            'loaders': loaders,
            'minecraft': v['minecraft'],
            'generation': v.get('generation', 'mid'),
            'artifact': jar.name,
            'javaMajor': v['javaMajor'],
            'sha256': meta['sha256'],
            'size': meta['size'],
            'stubs': meta['stubs'],
        }
        jdep = meta.get('depends', {}).get('java')
        if jdep:
            entry['javaDep'] = jdep
        out.append(entry)
    catalog = {
        'formatVersion': 1,
        'modId': 'fabiclient',
        'version': ver,
        'comment': ('FabiClient (fork social-free de Millida): variante por versión y '
                    'loader, de 1.7.10 a 1.21.11. Rango de versiones cerrado a la '
                    'izquierda y abierto a la derecha, igual que el catálogo original. '
                    'javaMajor es el Java que necesita la versión del juego; javaDep (en '
                    'fabric) lo que exige el mod. Cada jar se construye desde el origin '
                    'de su versión (bytecode nativo por era y mixins propios) con las '
                    'clases sociales/salas/hosting/telemetría eliminadas y stubs inertes '
                    'por las referencias restantes.'),
        'variants': out,
    }
    Path(args.out).write_text(json.dumps(catalog, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(f"catálogo: {len(out)} variantes → {args.out}")
    for v in out:
        print(f"  {v['id']:18} javaDep={v.get('javaDep', '-'):<7} stubs={v['stubs']:<4} {v['artifact']}")
    if skipped:
        print('excluidas:', ', '.join(skipped))
    return 0 if out else 1


if __name__ == '__main__':
    sys.exit(main())

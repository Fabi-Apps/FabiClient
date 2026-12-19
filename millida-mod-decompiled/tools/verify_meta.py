#!/usr/bin/env python3
"""verify_meta.py — verifica los .meta.json producidos por make_fabiclient_version.py.

Uso: python3 verify_meta.py <dir-jars>
Sale 0 si todos los meta ok=1, 1 si falta alguno o hay verificación fallida.
"""
import glob
import json
import sys

d = sys.argv[1] if len(sys.argv) > 1 else '.'
metas = glob.glob(d + '/*.meta.json')
if not metas:
    raise SystemExit('ERROR: sin .meta.json en ' + d)
bad = 0
for m in sorted(metas):
    meta = json.load(open(m))
    if not meta.get('ok'):
        print('FALLIDA', m, json.dumps(meta))
        bad += 1
        continue
    dep = meta.get('depends', {}).get('java', 'según MC/loader')
    print('OK', meta.get('loader'), meta.get('mc'), 'java=' + dep,
          'majors=' + json.dumps(meta.get('majors')), 'stubs=' + str(meta.get('stubs')))
sys.exit(1 if bad else 0)

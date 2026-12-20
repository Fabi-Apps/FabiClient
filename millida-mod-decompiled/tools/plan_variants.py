#!/usr/bin/env python3
"""plan_variants.py — lista los ids de las variantes del catálogo a construir
(fabric+quilt, forge y neoforge, 1.7.10 → 1.21.11; serie 26.x excluida).

Uso: python3 plan_variants.py <variants.json>
Salida: JSON array de ids por stdout (para fromJSON en Actions).
"""
import json
import re
import sys

cat = json.load(open(sys.argv[1]))
ids = []
# El catálogo del CDN usa `fabiclient-<loader>-<mc>-<mod>.jar`; se sigue
# reconociendo el nombre legado `millida-mod-...` por si el CDN aún lo sirve.
pat = re.compile(r'^(?:fabiclient|millida-mod)-([a-z]+)-(.+)-[\d.]+\.jar$')
for v in cat['variants']:
    m = pat.match(v['artifact'])
    if not m or m.group(2).startswith('26.'):
        continue
    if v['id'] not in ids:
        ids.append(v['id'])
print(json.dumps(ids))

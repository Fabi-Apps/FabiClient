#!/usr/bin/env python3
"""
make_mojmap_sources.py — reescribe las fuentes del mod de nombres intermediary
a nombres reales de Mojang (era 26.x, juego unobfuscated) usando el mapa
compuesto por make_mojmap_map.py.

Salida: build/mojmap/sources-mapped/<misma ruta relativa>
Reporte de tokens sin mapa: build/mojmap/unmapped.txt

Uso: python3 make_mojmap_sources.py [directorio_del_proyecto]
"""
import json
import re
import sys
from pathlib import Path

BASE = Path(sys.argv[1] if len(sys.argv) > 1 else Path(__file__).resolve().parent)
SRC = BASE / 'src/main/java'
OUT = BASE / 'build/mojmap/sources-mapped'
MAPS = BASE / 'build/mojmap/maps.json'

SEQ_RE = re.compile(r'\bclass_\d+(?:\.\s*class_\d+)+\b')
CLASS_RE = re.compile(r'\bclass_\d+\b')
# variables locales del decompilador: "class_1011 class_10112" (el segundo es
# el primero + dígitos). Esos identificadores NO son clases del juego.
VAR_PAIR = re.compile(r'\b(class_\d+) (class_\d+)\b')
# referencias ya calificadas: import net.minecraft.class_X, targets de mixin...
PREFIXED = re.compile(r'\bnet\.minecraft\.(class_\d+(?:\$class_\d+)*)\b')
METHOD_RE = re.compile(r'\bmethod_\d+\b')
FIELD_RE = re.compile(r'\bfield_\d+\b')


def main() -> None:
    maps = json.loads(MAPS.read_text(encoding='utf-8'))
    classes, methods, fields = maps['classes'], maps['methods'], maps['fields']

    def class_name(interp: str) -> str | None:
        # el tiny guarda las clases con prefijo completo (net/minecraft/class_310)
        full = interp if interp.startswith('net/minecraft/') else 'net/minecraft/' + interp
        named = classes.get(full)
        return named.replace('/', '.').replace('$', '.') if named else None

    unmapped: dict[str, int] = {}

    def sub_seq(m: re.Match) -> str:
        key = re.sub(r'\.\s*', '$', m.group(0))
        named = class_name(key)
        if named is None:
            unmapped[key] = unmapped.get(key, 0) + 1
            return m.group(0)
        return named

    def sub_class(m: re.Match) -> str:
        if m.group(0) in local_vars:
            return m.group(0)
        named = class_name(m.group(0))
        if named is None:
            unmapped[m.group(0)] = unmapped.get(m.group(0), 0) + 1
            return m.group(0)
        return named

    def sub_method(m: re.Match) -> str:
        named = methods.get(m.group(0))
        if named is None:
            unmapped[m.group(0)] = unmapped.get(m.group(0), 0) + 1
            return m.group(0)
        return named

    def sub_field(m: re.Match) -> str:
        named = fields.get(m.group(0))
        if named is None:
            unmapped[m.group(0)] = unmapped.get(m.group(0), 0) + 1
            return m.group(0)
        return named

    n_files = 0
    for f in SRC.rglob('*.java'):
        text = f.read_text(encoding='utf-8', errors='replace')
        # variables locales del decompilador: se quedan tal cual
        local_vars = set()
        for pair in VAR_PAIR.finditer(text):
            a, b = pair.group(1), pair.group(2)
            if b != a and b.startswith(a) and b[len(a):].isdigit():
                local_vars.add(b)
        text = PREFIXED.sub(lambda m: m.group(1), text)
        text = SEQ_RE.sub(sub_seq, text)
        text = CLASS_RE.sub(sub_class, text)
        text = METHOD_RE.sub(sub_method, text)
        text = FIELD_RE.sub(sub_field, text)
        dest = OUT / f.relative_to(SRC)
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_text(text, encoding='utf-8')
        n_files += 1

    report = sorted(unmapped.items(), key=lambda kv: -kv[1])
    (OUT.parent / 'unmapped.txt').write_text(
        '\n'.join(f'{c}\t{tok}' for tok, c in report) or '(sin tokens sin mapa)', encoding='utf-8')
    print(f'fuentes reescritas: {n_files}')
    print(f'tokens sin mapa: {len(report)} (los {sum(c for _, c in report[:10])} primeros usos: '
          f'{", ".join(t for t, _ in report[:10])})')
    print(f'>> OK: {OUT}')


if __name__ == '__main__':
    main()

#!/usr/bin/env bash
#
# build-all-versions.sh — Orquesta el build multi-versión (1.15.2–1.21.11)
# para Fabric y Quilt, y 1.7.10–1.13.2 inerte para Legacy Fabric.
#
# Dos modos:
#   origin    (por defecto) — jar POR VERSIÓN desde el origin de esa versión del
#             catálogo CDN (make_fabiclient_version.py): bytecode nativo por era
#             (Java 8 en 1.15.2/1.16.5, 17 en 1.17-1.20.4, 21 en 1.20.6+),
#             mixins propios de cada versión, dependencia java correcta.
#             Corrige el crash "necesita java 21" en versiones con Java 8/17.
#   universal — reempaqueta el jar universal compilado contra 1.21.11
#             (make_version_jar.py), con VersionGate + compat-map.json en runtime.
#             Requiere Java 21 en todas las versiones: NO sirve para 1.15-1.20.4.
#
# Uso:
#   bash build-all-versions.sh [--mode origin|universal]
#                              [--loader all|fabric|quilt|legacyfabric]
#                              [--version <mc>]
#                              [--universal <jar>] [--catalog <variants.json>]
#                              [--out <dir>] [--skip-manifest]
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOADER="all"
VERSION_FILTER=""
UNIVERSAL_JAR=""
OUT_DIR="$SCRIPT_DIR/build/jars-all"
SKIP_MANIFEST=0
MODE="origin"
CATALOG="${CATALOG:-}"

while [ $# -gt 0 ]; do
  case "$1" in
    --mode)
      MODE="${2:?falta valor para --mode}"
      shift 2
      ;;
    --catalog)
      CATALOG="${2:?falta valor para --catalog}"
      shift 2
      ;;
    --loader)
      LOADER="${2:?falta valor para --loader}"
      shift 2
      ;;
    --version)
      VERSION_FILTER="${2:?falta valor para --version}"
      shift 2
      ;;
    --universal)
      UNIVERSAL_JAR="${2:?falta valor para --universal}"
      shift 2
      ;;
    --out)
      OUT_DIR="${2:?falta valor para --out}"
      shift 2
      ;;
    --skip-manifest)
      SKIP_MANIFEST=1
      shift
      ;;
    *)
      echo "ERROR: opción desconocida: $1" >&2
      exit 1
      ;;
  esac
done

if [ "$MODE" = "origin" ]; then
  # Jar nativo por variante desde el catálogo del CDN: fabric+quilt (1.15.2–1.21.11),
  # forge (1.7.10–1.21.11) y neoforge (1.20.4–1.21.11); serie 26.x excluida.
  echo ">> modo origin: jar por variante con bytecode nativo (make_fabiclient_version.py)" >&2
  if [ -n "$VERSION_FILTER" ]; then
    exec python3 "$SCRIPT_DIR/make_fabiclient_version.py" --variant "$VERSION_FILTER" \
      ${CATALOG:+--catalog "$CATALOG"} --out "$OUT_DIR"
  fi
  # todas las variantes del catálogo (1.7.10 → 1.21.11, 3 loaders)
  for id in $(python3 - "$CATALOG" <<'PY'
import json, sys, re
cat = sys.argv[1] if len(sys.argv) > 1 and sys.argv[1] else 'variants.json'
ids = []
for v in json.load(open(cat))['variants']:
    m = re.match(r'^(?:fabianclient-mod|fabiclient-mod|fabiclient|millida-mod)-([a-z]+)-(.+)-[\d.]+\.jar$', v['artifact'])
    if not m:
        continue
    if m.group(2).startswith('26.'):
        continue  # serie 26.x aparcada
    if v['id'] not in ids:
        ids.append(v['id'])
print(' '.join(ids))
PY
  ); do
    echo "== origin: $id =="
    python3 "$SCRIPT_DIR/make_fabiclient_version.py" --variant "$id" ${CATALOG:+--catalog "$CATALOG"} --out "$OUT_DIR"
  done
  exit 0
fi

# Autodetección de JDK si javac no está en el PATH
if ! command -v javac >/dev/null 2>&1; then
  for cand in \
    "${JAVA_HOME:-}" \
    /usr/lib/jvm/java-21-* \
    /usr/lib/jvm/temurin-21-* \
    "$SCRIPT_DIR/jdk"; do
    if [ -n "$cand" ] && [ -x "$cand/bin/javac" ]; then
      export JAVA_HOME="$cand"
      export PATH="$cand/bin:$PATH"
      break
    fi
  done
fi

if [ -z "$UNIVERSAL_JAR" ]; then
  if [ -d "$SCRIPT_DIR/build/jars" ]; then
    UNIVERSAL_JAR="$(find "$SCRIPT_DIR/build/jars" -maxdepth 1 -name '*.jar' | sort | head -n1 || true)"
  fi
  if [ -z "$UNIVERSAL_JAR" ]; then
    echo ">> no hay jar universal; compilando target 1.21.11 con build-mod.sh" >&2
    bash "$SCRIPT_DIR/build-mod.sh"
    UNIVERSAL_JAR="$(find "$SCRIPT_DIR/build/jars" -maxdepth 1 -name '*.jar' | sort | head -n1)"
  fi
fi

if [ -z "$UNIVERSAL_JAR" ] || [ ! -f "$UNIVERSAL_JAR" ]; then
  echo "ERROR: no se pudo localizar el jar universal 1.21.11" >&2
  exit 1
fi

echo ">> jar universal: $UNIVERSAL_JAR" >&2
mkdir -p "$OUT_DIR"

CMD=(python3 "$SCRIPT_DIR/make_version_jar.py" build --universal "$UNIVERSAL_JAR" --out "$OUT_DIR" --loader "$LOADER")
if [ -n "$VERSION_FILTER" ]; then
  CMD+=(--version "$VERSION_FILTER")
fi
"${CMD[@]}"

if [ "$SKIP_MANIFEST" -eq 0 ] && [ "$LOADER" = "all" ] && [ -z "$VERSION_FILTER" ]; then
  python3 "$SCRIPT_DIR/make_version_jar.py" manifest \
    --jars-dir "$OUT_DIR" \
    --out "$OUT_DIR/variants.json"
fi

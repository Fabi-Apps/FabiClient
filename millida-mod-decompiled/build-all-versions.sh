#!/usr/bin/env bash
#
# build-all-versions.sh — Orquesta el build multi-versión (1.7.10–1.21.11)
# para Legacy Fabric, Fabric y Quilt.
#
# Estrategia:
#   - 1.21.11 (Fabric) es el target compilado desde fuentes locales via build-mod.sh
#     (o reutilizado con --universal <jar> en CI).
#   - El resto de versiones (7 Legacy Fabric 1.7.10–1.13.2, 21 Fabric 1.14.4–1.21.10,
#     22 Quilt 1.14.4–1.21.11) se empaquetan desde ese jar universal con
#     make_version_jar.py, apoyándose en VersionGate + compat-map.json en runtime.
#
# Uso:
#   bash build-all-versions.sh [--loader all|legacyfabric|fabric|quilt]
#                              [--version <mc>]
#                              [--universal <jar>]
#                              [--out <dir>]
#                              [--skip-manifest]
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOADER="all"
VERSION_FILTER=""
UNIVERSAL_JAR=""
OUT_DIR="$SCRIPT_DIR/build/jars-all"
SKIP_MANIFEST=0

while [ $# -gt 0 ]; do
  case "$1" in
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

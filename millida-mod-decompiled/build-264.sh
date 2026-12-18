#!/usr/bin/env bash
#
# build-264.sh — Compila el mod para la serie 26.x (juego unobfuscated).
#
# A partir de la serie 26.x Minecraft ya no se ofusca y Fabric retiró los
# nombres intermediary. Este pipeline toma las mismas fuentes, las reescribe
# a nombres reales de Mojang (make_mojmap_map.py + make_mojmap_sources.py),
# remapea igualmente el jar del mod original y el GeckoLib anidado, y compila
# contra el client 26.4 + Fabric API 26.4.
#
# Requisitos: JDK 25 (el client 26.4 es bytecode 69), curl, unzip, python3.
#
# Uso: ./build-264.sh [versión]   (por defecto 26.4)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MC_VERSION="${1:-26.4}"
OUT_DIR="$SCRIPT_DIR/build-$MC_VERSION"
CACHE_DIR="$OUT_DIR/deps"
SRC_MAPPED="$SCRIPT_DIR/build/mojmap/sources-mapped"
JAVA_HOME_264="${JAVA_HOME_264:-}"

if [ -n "$JAVA_HOME_264" ]; then
  export JAVA_HOME="$JAVA_HOME_264"
fi
JAVAC="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
JAR="${JAVA_HOME:+$JAVA_HOME/bin/}jar"
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"
MAVEN_FABRIC="https://maven.fabricmc.net"

FABRIC_LOADER_VERSION="0.20.1"
TINY_REMAPPER_VERSION="0.15.0"
SPONGE_MIXIN_VERSION="0.17.5+mixin.0.8.7"
ASM_VERSION="9.9"
JCEF_API_VERSION="jcef-17e805a+cef-152.0.6+g708dc14+chromium-152.0.7977.83"
JNA_VERSION="5.19.1"
ANNOTATIONS_VERSION="26.0.2"

mkdir -p "$CACHE_DIR"
fetch() { local url="$1" dest="$2"; if [ ! -f "$dest" ]; then echo ">> descargando $url"; curl -fsSL --retry 3 -o "$dest" "$url"; fi; }

# --- client 26.4 + librerías -------------------------------------------------
fetch "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json" "$CACHE_DIR/manifest.json"
VERSION_URL="$(python3 -c "
import json
d = json.load(open('$CACHE_DIR/manifest.json'))
for v in d['versions']:
    if v['id'] == '$MC_VERSION':
        print(v['url']); break
")"
fetch "$VERSION_URL" "$CACHE_DIR/mc-$MC_VERSION.json"
CLIENT_URL="$(python3 -c "
import json
print(json.load(open('$CACHE_DIR/mc-$MC_VERSION.json'))['downloads']['client']['url'])
")"
fetch "$CLIENT_URL" "$CACHE_DIR/client-$MC_VERSION.jar"

python3 - "$MC_VERSION" "$CACHE_DIR" <<'PYEOF'
import json, os, sys, urllib.request
version, cache = sys.argv[1], sys.argv[2]
meta = json.load(open(os.path.join(cache, f'mc-{version}.json')))
out = os.path.join(cache, 'libs')
os.makedirs(out, exist_ok=True)
paths = []
for lib in meta['libraries']:
    artifact = lib.get('downloads', {}).get('artifact')
    if not artifact:
        continue
    path = os.path.join(out, artifact['path'])
    if not os.path.exists(path):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        urllib.request.urlretrieve(artifact['url'], path)
    paths.append(path)
open(os.path.join(cache, 'libs.list'), 'w').write('\n'.join(paths))
print(f'>> {len(paths)} librerías de Mojang descargadas')
PYEOF

# --- Fabric API de la serie 26.x ---------------------------------------------
fetch "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml" "$CACHE_DIR/fabric-api-meta.xml"
FABRIC_API_VERSION="$(sed -n "s/.*<version>\(.*\)+$MC_VERSION<\/version>.*/\1/p" "$CACHE_DIR/fabric-api-meta.xml" | sort -V | tail -n1)+$MC_VERSION"
echo ">> Fabric API: $FABRIC_API_VERSION"
fetch "$MAVEN_FABRIC/net/fabricmc/fabric-api/fabric-api/$FABRIC_API_VERSION/fabric-api-$FABRIC_API_VERSION.jar" "$CACHE_DIR/fabric-api.jar"
mkdir -p "$CACHE_DIR/fabric-api-jars"
if [ -z "$(ls -A "$CACHE_DIR/fabric-api-jars" 2>/dev/null)" ]; then
  unzip -o -q -j "$CACHE_DIR/fabric-api.jar" 'META-INF/jars/*' -d "$CACHE_DIR/fabric-api-jars"
fi

fetch "$MAVEN_FABRIC/net/fabricmc/fabric-loader/$FABRIC_LOADER_VERSION/fabric-loader-$FABRIC_LOADER_VERSION.jar" "$CACHE_DIR/fabric-loader.jar"
fetch "$MAVEN_FABRIC/net/fabricmc/sponge-mixin/$SPONGE_MIXIN_VERSION/sponge-mixin-$SPONGE_MIXIN_VERSION.jar" "$CACHE_DIR/sponge-mixin.jar"
fetch "$MAVEN_FABRIC/net/fabricmc/tiny-remapper/$TINY_REMAPPER_VERSION/tiny-remapper-$TINY_REMAPPER_VERSION-fat.jar" "$CACHE_DIR/tiny-remapper.jar"
for a in asm asm-tree asm-commons asm-util asm-analysis; do
  fetch "https://repo1.maven.org/maven2/org/ow2/asm/$a/$ASM_VERSION/$a-$ASM_VERSION.jar" "$CACHE_DIR/$a.jar"
done
fetch "https://repo1.maven.org/maven2/me/friwi/jcef-api/$JCEF_API_VERSION/jcef-api-$JCEF_API_VERSION.jar" "$CACHE_DIR/jcef-api.jar"
fetch "https://repo1.maven.org/maven2/net/java/dev/jna/jna/$JNA_VERSION/jna-$JNA_VERSION.jar" "$CACHE_DIR/jna.jar"
fetch "https://repo1.maven.org/maven2/org/jetbrains/annotations/$ANNOTATIONS_VERSION/annotations-$ANNOTATIONS_VERSION.jar" "$CACHE_DIR/jetbrains-annotations.jar"

# --- Remapear origin (ya filtrado de sociales) y GeckoLib a nombres reales ---
MAP_TINY="$SCRIPT_DIR/build/mojmap/intermediary-to-named.tiny"
ORIGIN_FILTERED="$SCRIPT_DIR/build/origin-social-free-1.21.11.jar"
ORIGIN_NAMED="$OUT_DIR/origin-named.jar"
if [ ! -f "$ORIGIN_FILTERED" ]; then
  ORIGIN_FILTERED="$SCRIPT_DIR/build/origin-social-free.jar"
fi
echo ">> remapeando jar original a nombres reales"
"$JAVA" -jar "$CACHE_DIR/tiny-remapper.jar" "$ORIGIN_FILTERED" "$ORIGIN_NAMED" "$MAP_TINY" intermediary named

GECKO_NAMED="$OUT_DIR/geckolib-named.jar"
echo ">> remapeando GeckoLib a nombres reales"
"$JAVA" -jar "$CACHE_DIR/tiny-remapper.jar" \
  "$SCRIPT_DIR/src/main/resources/META-INF/jars/geckolib-G1BvHQDL.jar" "$GECKO_NAMED" \
  "$MAP_TINY" intermediary named

# --- Compilar ----------------------------------------------------------------
CLASSES_DIR="$OUT_DIR/classes"
rm -rf "$CLASSES_DIR" "$OUT_DIR/jars"
mkdir -p "$CLASSES_DIR"

CLASSPATH="$CACHE_DIR/client-$MC_VERSION.jar"
CLASSPATH="$CLASSPATH:$(tr '\n' ':' < "$CACHE_DIR/libs.list" | sed 's/:$//')"
CLASSPATH="$CLASSPATH:$CACHE_DIR/fabric-loader.jar"
CLASSPATH="$CLASSPATH:$(find "$CACHE_DIR/fabric-api-jars" -name '*.jar' | tr '\n' ':' | sed 's/:$//')"
CLASSPATH="$CLASSPATH:$CACHE_DIR/sponge-mixin.jar"
for a in asm asm-tree asm-commons asm-util asm-analysis; do
  CLASSPATH="$CLASSPATH:$CACHE_DIR/$a.jar"
done
CLASSPATH="$CLASSPATH:$CACHE_DIR/jcef-api.jar"
CLASSPATH="$CLASSPATH:$CACHE_DIR/jna.jar"
CLASSPATH="$CLASSPATH:$GECKO_NAMED"
CLASSPATH="$CLASSPATH:$ORIGIN_NAMED"
CLASSPATH="$CLASSPATH:$CACHE_DIR/jetbrains-annotations.jar"

echo ">> compilando fuentes (nombres reales de Mojang)"
find "$SRC_MAPPED" -name '*.java' > "$OUT_DIR/sources.txt"
if ! "$JAVAC" -encoding UTF-8 --release 21 -proc:none -nowarn -Xmaxerrs 20000 \
  -cp "$CLASSPATH" -d "$CLASSES_DIR" \
  @"$OUT_DIR/sources.txt" 2> "$OUT_DIR/javac-errors.txt"; then
  N=$(grep -c 'error:' "$OUT_DIR/javac-errors.txt" || true)
  echo "AVISO: $N errores de compilación (ver $OUT_DIR/javac-errors.txt)" >&2
  exit 1
fi

# --- Empaquetar --------------------------------------------------------------
MOD_VERSION="$(python3 -c "
import json
print(json.load(open('$SCRIPT_DIR/src/main/resources/fabric.mod.json'))['version'])
")"
JAR_NAME="fabiclient-$MC_VERSION-sin-social-$MOD_VERSION.jar"
mkdir -p "$OUT_DIR/jars"

# clases compiladas + recursos (geckolib anidado = versión remapeada)
cp -r "$CLASSES_DIR/." "$OUT_DIR/pack/" 2>/dev/null || { mkdir -p "$OUT_DIR/pack"; cp -r "$CLASSES_DIR/." "$OUT_DIR/pack/"; }
cp -r "$SCRIPT_DIR/src/main/resources/." "$OUT_DIR/pack/"
mkdir -p "$OUT_DIR/pack/META-INF/jars"
cp "$GECKO_NAMED" "$OUT_DIR/pack/META-INF/jars/geckolib-G1BvHQDL.jar"

# fusionar clases no-sociales del original (ya remapeadas y ya filtradas)
python3 - "$ORIGIN_NAMED" "$OUT_DIR/pack" <<'PYEOF'
import sys, zipfile
origin, pack = sys.argv[1], sys.argv[2]
n = 0
with zipfile.ZipFile(origin) as z:
    for info in z.infolist():
        if info.filename.endswith('.class'):
            import os
            dest = os.path.join(pack, info.filename)
            os.makedirs(os.path.dirname(dest), exist_ok=True)
            open(dest, 'wb').write(z.read(info.filename))
            n += 1
print(f'>> {n} clases del original (remapeadas, sin sociales) fusionadas')
PYEOF

"$JAR" --create --file "$OUT_DIR/jars/$JAR_NAME" --manifest /dev/null -C "$OUT_DIR/pack" .
echo ">> OK: $OUT_DIR/jars/$JAR_NAME"

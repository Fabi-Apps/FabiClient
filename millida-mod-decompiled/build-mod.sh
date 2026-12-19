#!/usr/bin/env bash
#
# build-mod.sh — Compila millida-mod-decompiled/src/main en un jar de Fabric.
#
# El código decompilado usa nombres intermediary de Fabric (net.minecraft.class_XXXX)
# directamente, sin refmap. Por eso el build:
#   1. Descarga el client.jar vanilla de Minecraft (nombre "official"/obfuscado)
#   2. Lo remapea obfuscated -> intermediary con tiny-remapper
#   3. Compila con javac (classpath: MC intermediary + librerías de Mojang +
#      Fabric Loader + Fabric API + GeckoLib (jar anidado del repo) + sponge-mixin
#      + ASM + jcef-api (org.cef) + JNA)
#   4. Empaqueta clases + recursos en un jar
#
# Requisitos: JDK 21, curl, unzip. Sin Gradle ni Loom.
#
# Uso: ./build-mod.sh [directorio_salida]
#      MC_VERSION=26.4 ./build-mod.sh          (otra versión de Minecraft)
#      ./build-mod.sh --matrix "1.21.11 26.4"  (un jar por versión)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [ "${1:-}" = "--matrix" ]; then
  for v in ${2:?}; do
    echo "== matriz: $v =="
    MC_VERSION="$v" bash "$SCRIPT_DIR/build-mod.sh" "$SCRIPT_DIR/build-$v"
  done
  exit 0
fi
SRC_DIR="$SCRIPT_DIR/src/main"
OUT_DIR="${1:-$SCRIPT_DIR/build}"
CACHE_DIR="$OUT_DIR/deps"

# --- Versiones del toolchain -----------------------------------------------
MC_VERSION="${MC_VERSION:-1.21.11}"
FABRIC_LOADER_VERSION="0.20.1"
FABRIC_API_VERSION="${FABRIC_API_VERSION:-}"
TINY_REMAPPER_VERSION="0.15.0"
SPONGE_MIXIN_VERSION="0.17.5+mixin.0.8.7"
ASM_VERSION="9.9"
JCEF_API_VERSION="jcef-17e805a+cef-152.0.6+g708dc14+chromium-152.0.7977.83"
JNA_VERSION="5.19.1"
ANNOTATIONS_VERSION="26.0.2"
# Compilar con Java 21: el código usa records, switch expressions y pattern matching.
# El metadata por versión se ajusta en make_version_jar.py (_java_requirement_for_mc).
JAVA_RELEASE="21"

MAVEN_FABRIC="https://maven.fabricmc.net"
MAVEN_CENTRAL="https://repo1.maven.org/maven2"

# Herramientas del JDK (JAVA_HOME permite apuntar a un JDK concreto)
JAVA_BIN="${JAVA_HOME:-}/bin"
command -v javac >/dev/null 2>&1 && JAVA_BIN=""
if [ -n "$JAVA_BIN" ] && [ ! -x "$JAVA_BIN/javac" ]; then
  echo "ERROR: javac no está en el PATH ni en \$JAVA_HOME/bin. Instala un JDK $JAVA_RELEASE." >&2
  exit 1
fi
JAVAC="${JAVA_BIN:+$JAVA_BIN/}javac"
JAR="${JAVA_BIN:+$JAVA_BIN/}jar"
JAVA="${JAVA_BIN:+$JAVA_BIN/}java"

mkdir -p "$CACHE_DIR"

fetch() { # fetch <url> <dest>
  local url="$1" dest="$2"
  if [ ! -f "$dest" ]; then
    echo ">> descargando $url"
    curl -fsSL --retry 3 -o "$dest" "$url"
  fi
}

# Fabric API publicada para la versión elegida (si no hay, se usa la de 1.21.11
# SOLO para compilar; en runtime el loader aporta la API del usuario).
if [ -z "$FABRIC_API_VERSION" ]; then
  FABRIC_API_META="$CACHE_DIR/fabric-api-meta.xml"
  fetch "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml" "$FABRIC_API_META"
  FABRIC_API_BASE="$(sed -n "s/.*<version>\(.*\)+$MC_VERSION<\/version>.*/\1/p" "$FABRIC_API_META" | sort -V | tail -n1)"
  if [ -n "$FABRIC_API_BASE" ]; then
    FABRIC_API_VERSION="$FABRIC_API_BASE+$MC_VERSION"
  else
    FABRIC_API_VERSION="0.141.7+1.21.11"
    echo "AVISO: no hay Fabric API publicada para $MC_VERSION; se usa la de 1.21.11 solo para compilar" >&2
  fi
fi
echo ">> Fabric API: $FABRIC_API_VERSION"

# --- 1. Minecraft vanilla (client.jar) --------------------------------------
MC_META="$CACHE_DIR/mc-$MC_VERSION.json"
fetch "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json" "$CACHE_DIR/manifest.json"
VERSION_URL="$(python3 -c "
import json
d = json.load(open('$CACHE_DIR/manifest.json'))
for v in d['versions']:
    if v['id'] == '$MC_VERSION':
        print(v['url']); break
")"
fetch "$VERSION_URL" "$MC_META"
CLIENT_URL="$(python3 -c "
import json
print(json.load(open('$MC_META'))['downloads']['client']['url'])
")"
fetch "$CLIENT_URL" "$CACHE_DIR/client-$MC_VERSION.jar"

# --- 2. Mappings intermediary (obfuscated -> intermediary) -------------------
fetch "$MAVEN_FABRIC/net/fabricmc/intermediary/$MC_VERSION/intermediary-$MC_VERSION-v2.jar" \
      "$CACHE_DIR/intermediary-$MC_VERSION-v2.jar"
INTERMEDIARY_TINY="$CACHE_DIR/intermediary-$MC_VERSION.tiny"
if [ ! -f "$INTERMEDIARY_TINY" ]; then
  unzip -o -q -j "$CACHE_DIR/intermediary-$MC_VERSION-v2.jar" 'mappings/mappings.tiny' -d "$CACHE_DIR/tmp-mapping"
  mv "$CACHE_DIR/tmp-mapping/mappings.tiny" "$INTERMEDIARY_TINY"
  rm -rf "$CACHE_DIR/tmp-mapping"
fi

# --- 3. Remap obfuscated -> intermediary ------------------------------------
fetch "$MAVEN_FABRIC/net/fabricmc/tiny-remapper/$TINY_REMAPPER_VERSION/tiny-remapper-$TINY_REMAPPER_VERSION-fat.jar" \
      "$CACHE_DIR/tiny-remapper.jar"
MC_INTERMEDIARY_RAW="$CACHE_DIR/minecraft-$MC_VERSION-intermediary-raw.jar"
MC_INTERMEDIARY="$CACHE_DIR/minecraft-$MC_VERSION-intermediary.jar"
if [ ! -f "$MC_INTERMEDIARY" ]; then
  echo ">> remapeando client.jar a intermediary"
  "$JAVA" -jar "$CACHE_DIR/tiny-remapper.jar" \
    "$CACHE_DIR/client-$MC_VERSION.jar" "$MC_INTERMEDIARY_RAW" \
    "$INTERMEDIARY_TINY" official intermediary

  # Interface injection: GeckoLib 5 expone GeoRenderState sobre los render
  # states de Minecraft en runtime (mixin). Para compilar, parcheamos el jar
  # remapeado añadiendo la interfaz a class_10042 (EntityRenderState).
  fetch "$MAVEN_CENTRAL/org/ow2/asm/asm/$ASM_VERSION/asm-$ASM_VERSION.jar" "$CACHE_DIR/asm.jar"
  WORK_JAR="$CACHE_DIR/minecraft-$MC_VERSION-intermediary.work.jar"
  cp "$MC_INTERMEDIARY_RAW" "$WORK_JAR"
  echo ">> compilando herramienta AddInterface"
  "$JAVAC" -cp "$CACHE_DIR/asm.jar" -d "$CACHE_DIR/tools-classes" \
    "$SCRIPT_DIR/tools/AddInterface.java"
  for CLS in $(if grep -q "net/minecraft/class_10042" "$INTERMEDIARY_TINY"; then echo class_10042; fi
               if grep -q "net/minecraft/class_10017" "$INTERMEDIARY_TINY"; then echo class_10017; fi); do
    "$JAVA" -cp "$CACHE_DIR/asm.jar:$CACHE_DIR/tools-classes" AddInterface \
      "$WORK_JAR" "$WORK_JAR.tmp" \
      "net/minecraft/$CLS" software/bernie/geckolib/renderer/base/GeoRenderState
    mv "$WORK_JAR.tmp" "$WORK_JAR"
  done
  echo ">> compilando herramienta MakePublic"
  "$JAVAC" -cp "$CACHE_DIR/asm.jar" -d "$CACHE_DIR/tools-classes" \
    "$SCRIPT_DIR/tools/MakePublic.java"
  if grep -q "net/minecraft/class_7172" "$INTERMEDIARY_TINY"; then
    "$JAVA" -cp "$CACHE_DIR/asm.jar:$CACHE_DIR/tools-classes" MakePublic \
      "$WORK_JAR" "$WORK_JAR.tmp" 'net/minecraft/class_7172$class_7178'
    mv "$WORK_JAR.tmp" "$MC_INTERMEDIARY"
  else
    mv "$WORK_JAR" "$MC_INTERMEDIARY"
  fi
  rm -f "$WORK_JAR"
fi

# --- 4. Librerías de Mojang (del version json) ------------------------------
python3 - <<PYEOF
import json, os, urllib.request, sys

meta = json.load(open("$MC_META"))
out = "$CACHE_DIR/libs"
os.makedirs(out, exist_ok=True)
paths = []
for lib in meta["libraries"]:
    # Reglas de SO: para compilar sirven todas; las descargamos todas.
    artifact = lib.get("downloads", {}).get("artifact")
    if not artifact:
        continue
    path = os.path.join(out, artifact["path"])
    if not os.path.exists(path):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        urllib.request.urlretrieve(artifact["url"], path)
    paths.append(path)
with open("$CACHE_DIR/libs.list", "w") as f:
    f.write("\n".join(paths))
print(f">> {len(paths)} librerías de Mojang descargadas")
PYEOF

# --- 5. Fabric / herramientas -----------------------------------------------
fetch "$MAVEN_FABRIC/net/fabricmc/fabric-loader/$FABRIC_LOADER_VERSION/fabric-loader-$FABRIC_LOADER_VERSION.jar" \
      "$CACHE_DIR/fabric-loader.jar"
fetch "$MAVEN_FABRIC/net/fabricmc/fabric-api/fabric-api/$FABRIC_API_VERSION/fabric-api-$FABRIC_API_VERSION.jar" \
      "$CACHE_DIR/fabric-api.jar"

# Fabric API es un jar gordo con los módulos anidados: los extraemos para el classpath
FABRIC_API_JARS="$CACHE_DIR/fabric-api-jars-$MC_VERSION"
mkdir -p "$FABRIC_API_JARS"
if [ -z "$(ls -A "$FABRIC_API_JARS" 2>/dev/null)" ]; then
  unzip -o -q -j "$CACHE_DIR/fabric-api.jar" 'META-INF/jars/*' -d "$FABRIC_API_JARS"
fi

fetch "$MAVEN_FABRIC/net/fabricmc/sponge-mixin/$SPONGE_MIXIN_VERSION/sponge-mixin-$SPONGE_MIXIN_VERSION.jar" \
      "$CACHE_DIR/sponge-mixin.jar"
for a in asm asm-tree asm-commons asm-util asm-analysis; do
  fetch "$MAVEN_CENTRAL/org/ow2/asm/$a/$ASM_VERSION/$a-$ASM_VERSION.jar" "$CACHE_DIR/$a.jar"
done
fetch "$MAVEN_CENTRAL/me/friwi/jcef-api/$JCEF_API_VERSION/jcef-api-$JCEF_API_VERSION.jar" "$CACHE_DIR/jcef-api.jar"
fetch "$MAVEN_CENTRAL/net/java/dev/jna/jna/$JNA_VERSION/jna-$JNA_VERSION.jar" "$CACHE_DIR/jna.jar"
fetch "$MAVEN_CENTRAL/org/jetbrains/annotations/$ANNOTATIONS_VERSION/annotations-$ANNOTATIONS_VERSION.jar" "$CACHE_DIR/jetbrains-annotations.jar"

# MixinExtras va anidado dentro del jar de Fabric Loader
if [ ! -f "$CACHE_DIR/mixinextras.jar" ]; then
  MIXINEXTRAS_ENTRY="$(unzip -l "$CACHE_DIR/fabric-loader.jar" | grep -oE "META-INF/jars/mixinextras-fabric-[0-9.]+\.jar" | head -n1)"
  if [ -n "$MIXINEXTRAS_ENTRY" ]; then
    mkdir -p "$CACHE_DIR/tmp-me"
    unzip -o -q -j "$CACHE_DIR/fabric-loader.jar" "$MIXINEXTRAS_ENTRY" -d "$CACHE_DIR/tmp-me"
    mv "$CACHE_DIR/tmp-me/$(basename "$MIXINEXTRAS_ENTRY")" "$CACHE_DIR/mixinextras.jar"
    rm -rf "$CACHE_DIR/tmp-me"
  fi
fi

# --- 6. Classpath ------------------------------------------------------------
CLASSPATH="$MC_INTERMEDIARY"
CLASSPATH="$CLASSPATH:$(tr '\n' ':' < "$CACHE_DIR/libs.list" | sed 's/:$//')"
CLASSPATH="$CLASSPATH:$CACHE_DIR/fabric-loader.jar"
CLASSPATH="$CLASSPATH:$(find "$FABRIC_API_JARS" -name '*.jar' | tr '\n' ':' | sed 's/:$//')"
CLASSPATH="$CLASSPATH:$CACHE_DIR/sponge-mixin.jar"
for a in asm asm-tree asm-commons asm-util asm-analysis; do
  CLASSPATH="$CLASSPATH:$CACHE_DIR/$a.jar"
done
CLASSPATH="$CLASSPATH:$CACHE_DIR/jcef-api.jar"
CLASSPATH="$CLASSPATH:$CACHE_DIR/jna.jar"
# GeckoLib va anidado dentro de los recursos del mod
CLASSPATH="$CLASSPATH:$SCRIPT_DIR/src/main/resources/META-INF/jars/geckolib-G1BvHQDL.jar"
CLASSPATH="$CLASSPATH:$CACHE_DIR/jetbrains-annotations.jar"
[ -f "$CACHE_DIR/mixinextras.jar" ] && CLASSPATH="$CLASSPATH:$CACHE_DIR/mixinextras.jar"

# --- 6b. Stubs de compilación (MCEF) — se compilan pero NO se empaquetan -------
STUBS_CLASSES="$CACHE_DIR/stubs-classes"
if [ -d "$SCRIPT_DIR/stubs/java" ]; then
  mkdir -p "$STUBS_CLASSES"
  find "$SCRIPT_DIR/stubs/java" -name '*.java' > "$OUT_DIR/stub-sources.txt"
  "$JAVAC" -encoding UTF-8 --release "$JAVA_RELEASE" -proc:none -nowarn \
    -cp "$MC_INTERMEDIARY:$CACHE_DIR/jcef-api.jar" \
    -d "$STUBS_CLASSES" \
    @"$OUT_DIR/stub-sources.txt"
  CLASSPATH="$CLASSPATH:$STUBS_CLASSES"
fi

# --- 6c. Jar original filtrado (clases nunca decompiladas, sin sociales) ------
# El decompile no incluye todas las clases del mod original (WorldProbe, Sight,
# VoicePhrases, etc.). Se usan las del jar original, EXCLUYENDO los paquetes
# sociales (duo/friends/hosting/irc/party/pass/social y UI de salas): el mismo
# filtro sirve para compilar y para el jar final.
ORIGIN_JAR="$SCRIPT_DIR/origin/millida-mod-fabric-$MC_VERSION-0.3.35.jar"
if [ ! -f "$ORIGIN_JAR" ]; then
  ORIGIN_FALLBACK="$SCRIPT_DIR/origin/millida-mod-fabric-1.21.11-0.3.35.jar"
  if [ -f "$ORIGIN_FALLBACK" ]; then
    ORIGIN_JAR="$ORIGIN_FALLBACK"
    echo "AVISO: no hay jar original para $MC_VERSION; se usa el de 1.21.11 para compilar (clases intermediary)" >&2
  fi
fi
SOCIAL_FREE_JAR="$SCRIPT_DIR/build/origin-social-free-$MC_VERSION.jar"
if [ -f "$ORIGIN_JAR" ]; then
  echo ">> generando jar del original sin clases sociales ($MC_VERSION)"
  ORIGIN_JAR="$ORIGIN_JAR" SOCIAL_FREE_OUT="$SOCIAL_FREE_JAR" python3 "$SCRIPT_DIR/make_social_free_jar.py"
  CLASSPATH="$CLASSPATH:$SOCIAL_FREE_JAR"
else
  echo "AVISO: no hay jar original en origin/; solo compilarán las fuentes locales" >&2
fi

# --- 7. Compilar --------------------------------------------------------------
CLASSES_DIR="$OUT_DIR/classes"
rm -rf "$CLASSES_DIR" "$OUT_DIR/jars"
mkdir -p "$CLASSES_DIR"

echo ">> compilando fuentes java"
find "$SRC_DIR/java" -name '*.java' > "$OUT_DIR/sources.txt"
"$JAVAC" -encoding UTF-8 --release "$JAVA_RELEASE" -proc:none \
  -cp "$CLASSPATH" \
  -d "$CLASSES_DIR" \
  @$OUT_DIR/sources.txt

# --- 8. Empaquetar -------------------------------------------------------------
# Fusiona: clases compiladas (purgadas) + recursos del repo + clases no-sociales
# del jar original. Las clases compiladas tienen prioridad sobre las del original.
mkdir -p "$OUT_DIR/jars"
JAR_NAME="fabiclient-$MC_VERSION-sin-social-$(python3 -c "
import json
print(json.load(open('$SRC_DIR/resources/fabric.mod.json'))['version'])
").jar"
echo ">> empaquetando jar fusionado sin clases sociales"
if [ -f "$ORIGIN_JAR" ]; then
  ORIGIN_JAR="$ORIGIN_JAR" SOCIAL_FREE_OUT="$SOCIAL_FREE_JAR" python3 "$SCRIPT_DIR/make_social_free_jar.py" --final "$OUT_DIR/jars/$JAR_NAME"
else
  cp -r "$SRC_DIR/resources/." "$CLASSES_DIR/"
  "$JAR" --create --file "$OUT_DIR/jars/$JAR_NAME" --manifest /dev/null -C "$CLASSES_DIR" .
fi

echo ">> OK: $OUT_DIR/jars/$JAR_NAME"

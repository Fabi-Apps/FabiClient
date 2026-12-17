#!/usr/bin/env node
/**
 * Copia los artefactos de `tauri build` (y sus .sig) desde el directorio de
 * bundles de un target a una carpeta de staging nombrada con la plataforma.
 *
 * Se ejecuta en cada job de build del workflow: el job final de publicación
 * descarga todas las carpetas `upload-<plataforma>` y las sube juntas al
 * mismo GitHub Release y a Supabase.
 *
 * - Los espacios se cambian por '-' para que las URLs sean estables.
 * - En macOS, `*.app.tar.gz` no lleva arquitectura en el nombre original y el
 *   `.dmg` puede no llevarla según el target: se añade `aarch64`/`x64` para
 *   que las dos arquitecturas no colisionen en el Release.
 */

import { copyFileSync, existsSync, mkdirSync, readdirSync, statSync } from "node:fs";
import { basename, dirname, join, resolve } from "node:path";

function arg(name) {
  const hit = process.argv.find((a) => a.startsWith(`--${name}=`));
  if (hit) return hit.slice(name.length + 3);
  const i = process.argv.indexOf(`--${name}`);
  return i >= 0 ? process.argv[i + 1] : undefined;
}

const PLATFORMS = new Map([
  ["windows-x86_64", ""],
  ["linux-x86_64", ""],
  ["darwin-aarch64", "aarch64"],
  ["darwin-x86_64", "x64"],
]);

const bundleArg = arg("bundle");
const outArg = arg("out");
const platform = arg("platform");

if (!bundleArg || !outArg || !platform) {
  console.error("uso: node scripts/stage-artifacts.mjs --bundle <dir> --out <dir> --platform <clave>");
  process.exit(1);
}
if (!PLATFORMS.has(platform)) {
  console.error(`plataforma desconocida: ${platform} (${[...PLATFORMS.keys()].join(", ")})`);
  process.exit(1);
}

const bundle = resolve(bundleArg);
const out = resolve(outArg);
const archLabel = PLATFORMS.get(platform);

if (!existsSync(bundle)) {
  console.error(`no existe el directorio de bundles: ${bundle}`);
  process.exit(1);
}

const ARTIFACT = /(-setup\.exe|\.msi|\.dmg|\.app\.tar\.gz|\.appimage|\.deb|\.rpm)$/i;

function* walk(dir) {
  for (const entry of readdirSync(dir)) {
    const full = join(dir, entry);
    if (statSync(full).isDirectory()) yield* walk(full);
    else yield full;
  }
}

function stagedName(file) {
  let name = basename(file).replace(/\s+/g, "-");
  if (archLabel) {
    if (name.endsWith(".app.tar.gz")) {
      if (!/_(aarch64|x64)\.app\.tar\.gz$/i.test(name)) {
        name = name.replace(/\.app\.tar\.gz$/i, `_${archLabel}.app.tar.gz`);
      }
    } else if (name.endsWith(".dmg")) {
      if (!/_(aarch64|x64)\.dmg$/i.test(name)) {
        name = name.replace(/\.dmg$/i, `_${archLabel}.dmg`);
      }
    }
  }
  return name;
}

mkdirSync(out, { recursive: true });

let copied = 0;
const seen = new Set();

for (const file of walk(bundle)) {
  if (!ARTIFACT.test(file)) continue;
  // `*.app` es un directorio (no pasa el filtro de archivos), pero por si acaso
  // el target produce un tar.gz del updater dentro de un subdirectorio.
  if (file.endsWith(".sig")) continue;

  const name = stagedName(file);
  if (seen.has(name)) {
    console.error(`colisión de nombres al preparar ${platform}: ${name}`);
    process.exit(1);
  }
  seen.add(name);

  copyFileSync(file, join(out, name));
  copied++;
  console.log(`  ${basename(file)} -> ${platform}/${name}`);

  const sig = `${file}.sig`;
  if (existsSync(sig)) {
    copyFileSync(sig, join(out, `${name}.sig`));
    console.log(`  ${basename(sig)} -> ${platform}/${name}.sig`);
  }
}

if (copied === 0) {
  console.error(`no se encontraron artefactos en ${bundle}`);
  process.exit(1);
}
console.log(`${platform}: ${copied} artefacto(s) preparado(s) en ${out}`);
void dirname;

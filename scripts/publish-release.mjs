#!/usr/bin/env node
/**
 * Publica una release de FabiClient en la infraestructura de fabiapps.us.ci.
 *
 * FASE 5 — actualizador propio (minisign).
 *
 * Qué hace:
 *   1. Lee la versión de src-tauri/tauri.conf.json.
 *   2. Busca los artefactos de `tauri build` (NSIS/MSI/AppImage/deb/rpm/app.tar.gz)
 *      y su .sig (la firma se genera sola si al compilar definiste
 *      TAURI_SIGNING_PRIVATE_KEY y TAURI_SIGNING_PRIVATE_KEY_PASSWORD).
 *   3. Sube cada artefacto al bucket "releases" de Supabase:
 *        releases/<version>/<plataforma>/<archivo>
 *   4. Publica la fila en la tabla `releases` (canal stable/beta) con el objeto
 *      `platforms` en formato latest.json de Tauri.
 *
 * Uso (desde la raíz del repo FabiClient):
 *   SUPABASE_SERVICE_ROLE_KEY=eyJ... node scripts/publish-release.mjs --notes "Nueva versión"
 *
 * Opciones:
 *   --notes "texto"      notas de la release (se muestran en el actualizador)
 *   --channel stable|beta canal (default stable)
 *   --force              permite sobrescribir la fila si ya existe
 *
 * Requisitos:
 *   - `npx tauri build` ya ejecutado con TAURI_SIGNING_PRIVATE_KEY y
 *     TAURI_SIGNING_PRIVATE_KEY_PASSWORD (si no, no habrá .sig y este script
 *     se detiene).
 *   - SUPABASE_SERVICE_ROLE_KEY: Supabase -> Settings -> API keys -> service_role.
 *     NUNCA la subas al repo ni la pegues en el chat.
 */

import { createHash } from "node:crypto";
import { readFileSync, readdirSync, statSync, existsSync } from "node:fs";
import { join, relative, sep } from "node:path";

const REPO = process.cwd();
const CONF_PATH = join(REPO, "src-tauri", "tauri.conf.json");
const BUNDLE_DIR = join(REPO, "src-tauri", "target", "release", "bundle");
const DEFAULT_SUPABASE_URL = "https://cuvkwappqpobbnpaskhk.supabase.co";
const DEFAULT_CDN = "https://cdn.fabiapps.us.ci";

const SUPABASE_URL = (process.env.SUPABASE_URL || DEFAULT_SUPABASE_URL).replace(/\/$/, "");
const CDN = (process.env.FABI_CDN_BASE || DEFAULT_CDN).replace(/\/$/, "");
const SERVICE_KEY = process.env.SUPABASE_SERVICE_ROLE_KEY;

const args = process.argv.slice(2);
function argOf(name) {
  const i = args.indexOf(name);
  return i >= 0 && args[i + 1] && !args[i + 1].startsWith("--") ? args[i + 1] : undefined;
}
const hasFlag = (name) => args.includes(name);

const channel = (argOf("--channel") || "stable").toLowerCase();
if (!["stable", "beta"].includes(channel)) {
  console.error(`canal inválido: ${channel} (stable|beta)`);
  process.exit(1);
}
if (!SERVICE_KEY) {
  console.error("Falta SUPABASE_SERVICE_ROLE_KEY en el entorno. Consíguela en Supabase -> Settings -> API keys (service_role). Nunca la commitees.");
  process.exit(1);
}

// --- versión ---
const conf = JSON.parse(readFileSync(CONF_PATH, "utf8"));
const version = (conf.version || "").trim();
if (!version) {
  console.error("src-tauri/tauri.conf.json no tiene version");
  process.exit(1);
}

// --- detección de plataforma por nombre de archivo ---
function platformKeyFor(file) {
  const name = file.toLowerCase();
  const arm = name.includes("aarch64") || name.includes("arm64");
  if (name.endsWith(".app.tar.gz")) return arm ? "darwin-aarch64" : "darwin-x86_64";
  if (name.endsWith(".appimage")) return arm ? "linux-aarch64" : "linux-x86_64";
  if (name.endsWith(".deb")) return (arm ? "linux-aarch64" : "linux-x86_64") + "-deb";
  if (name.endsWith(".rpm")) return (arm ? "linux-aarch64" : "linux-x86_64") + "-rpm";
  if (name.endsWith(".msi") || name.endsWith("-setup.exe") || name.endsWith(".exe")) {
    return arm ? "windows-aarch64" : "windows-x86_64";
  }
  return null;
}

// --- búsqueda recursiva de artefactos ---
function* walk(dir) {
  if (!existsSync(dir)) return;
  for (const entry of readdirSync(dir)) {
    const full = join(dir, entry);
    const st = statSync(full);
    if (st.isDirectory()) yield* walk(full);
    else yield full;
  }
}

const artifacts = [];
for (const file of walk(BUNDLE_DIR)) {
  const name = file.toLowerCase();
  const isArtifact =
    name.endsWith("-setup.exe") || name.endsWith(".msi") || name.endsWith(".app.tar.gz") ||
    name.endsWith(".appimage") || name.endsWith(".deb") || name.endsWith(".rpm");
  if (!isArtifact) continue;
  // los update artifacts de tauri v2 para app.tar.gz añaden un .sig junto al archivo
  if (existsSync(file + ".sig")) artifacts.push(file);
  else artifacts.push(file); // se valida abajo
}

if (artifacts.length === 0) {
  console.error(`No hay artefactos en ${relative(REPO, BUNDLE_DIR)}. Ejecuta antes:\n  npx tauri build`);
  process.exit(1);
}

const platforms = {};
const uploaded = [];
let failed = false;

for (const file of [...new Set(artifacts)]) {
  const platform = platformKeyFor(file);
  if (!platform) {
    console.warn(`# ${relative(REPO, file)}: no reconozco la plataforma, lo salto`);
    continue;
  }
  if (platforms[platform]) {
    console.warn(`# ${relative(REPO, file)}: ya hay un artefacto para ${platform}, lo salto`);
    continue;
  }
  const sigPath = file + ".sig";
  if (!existsSync(sigPath)) {
    console.error(`FALTA ${relative(REPO, sigPath)}. Compila con TAURI_SIGNING_PRIVATE_KEY y TAURI_SIGNING_PRIVATE_KEY_PASSWORD definidos (npx tauri build).`);
    failed = true;
    continue;
  }

  const bytes = readFileSync(file);
  const sha256 = createHash("sha256").update(bytes).digest("hex");
  const signature = readFileSync(sigPath, "utf8").trim();
  // el campo signature del manifiesto es el CONTENIDO COMPLETO del .sig en base64
  const signatureB64 = Buffer.from(signature, "utf8").toString("base64");

  const objectPath = `${version}/${platform}/${file.split(sep).pop()}`;
  const url = `${SUPABASE_URL}/storage/v1/object/releases/${objectPath}`;
  const res = await fetch(url, {
    method: "POST",
    headers: {
      authorization: `Bearer ${SERVICE_KEY}`,
      "x-upsert": "true",
      "content-type": "application/octet-stream",
    },
    body: bytes,
  });
  if (!res.ok) {
    console.error(`subida falló (${res.status}): ${relative(REPO, file)} -> ${await res.text()}`);
    failed = true;
    continue;
  }
  uploaded.push({ platform, objectPath });

  platforms[platform] = {
    signature: signatureB64,
    url: `${CDN}/releases/${objectPath}`,
    sha256,
  };
  console.log(`subido ${relative(REPO, file)} -> releases/${objectPath} (${(bytes.length / 1048576).toFixed(1)} MB, sha256 ${sha256.slice(0, 16)}...)`);
}

if (failed || Object.keys(platforms).length === 0) {
  console.error("No se pudo subir ningún artefacto; no se publica la release.");
  process.exit(1);
}

// --- fila en releases ---
const row = {
  channel,
  version,
  notes: argOf("--notes") || `FabiClient ${version}`,
  platforms,
};
const restUrl = `${SUPABASE_URL}/rest/v1/releases?on_conflict=channel,version`;
const upsert = await fetch(restUrl, {
  method: "POST",
  headers: {
    authorization: `Bearer ${SERVICE_KEY}`,
    apikey: SERVICE_KEY,
    "content-type": "application/json",
    prefer: "resolution=merge-duplicates,return=representation",
  },
  body: JSON.stringify(row),
});
if (!upsert.ok) {
  console.error(`publicación falló (${upsert.status}): ${await upsert.text()}`);
  process.exit(1);
}

console.log("");
console.log(`Release ${channel} ${version} publicada.`);
console.log(`  Manifiesto:  ${CDN}/v2/latest.json${channel === "beta" ? " (beta: /v2/beta.json)" : ""}`);
console.log(`  Verificar:   curl -s "${CDN.replace("cdn", "api")}/v2/${channel === "beta" ? "beta" : "latest"}.json" | jq`);
console.log("  El launcher la verá en su próxima comprobación (2 min de caché como máximo).");
console.log("");
console.log("NOTA: si re-publicas la MISMA versión con bytes distintos, la caché de");
console.log("storage puede servir el archivo viejo hasta 1 hora. Prefiere publicar una");
console.log("versión nueva (semver) o cambia el nombre del archivo.");

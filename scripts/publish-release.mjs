#!/usr/bin/env node
/**
 * Publica una release de FabiClient en la infraestructura de fabiapps.us.ci.
 *
 * FASE 5 — actualizador propio (minisign).
 *
 * Qué hace:
 *   1. Lee la versión de src-tauri/tauri.conf.json.
 *   2. Busca los artefactos de `tauri build` (NSIS/MSI/AppImage/deb/rpm/
 *      app.tar.gz/dmg) y su .sig. Los .sig son obligatorios para los
 *      artefactos del updater (setup.exe/msi, AppImage, app.tar.gz).
 *   3. Sube cada artefacto al bucket "releases" de Supabase:
 *        releases/<version>/<plataforma>/<archivo>
 *   4. Fusiona `platforms` con la fila existente de la misma versión (para no
 *      pisar otras plataformas si se publica por partes) y hace upsert en la
 *      tabla `releases` (canal stable/beta) con el objeto `platforms` en
 *      formato latest.json de Tauri:
 *        windows-x86_64, linux-x86_64 (+ -deb / -rpm),
 *        darwin-aarch64 / darwin-x86_64 (+ `dmg` y `dmg_sha256`).
 *
 * Uso (desde la raíz del repo FabiClient):
 *   SUPABASE_SERVICE_ROLE_KEY=eyJ... node scripts/publish-release.mjs --notes "Nueva versión"
 *
 * Opciones:
 *   --notes "texto"         notas de la release (se muestran en el actualizador)
 *   --channel stable|beta   canal (default stable)
 *   --artifacts-dir <dir>   carpeta a escanear (default src-tauri/target/release/bundle)
 *
 * Requisitos:
 *   - `tauri build` ya ejecutado con TAURI_SIGNING_PRIVATE_KEY (y su
 *     contraseña si la clave la tiene). En CI se usa el job `publish` con los
 *     artefactos descargados de los jobs de build.
 *   - SUPABASE_SERVICE_ROLE_KEY: Supabase -> Settings -> API keys -> service_role.
 *     NUNCA la subas al repo ni la pegues en el chat.
 */

import { createHash } from "node:crypto";
import { readFileSync, readdirSync, statSync, existsSync } from "node:fs";
import { join, relative, resolve } from "node:path";

const REPO = process.cwd();
const CONF_PATH = join(REPO, "src-tauri", "tauri.conf.json");
const BUNDLE_DIR = join(REPO, "src-tauri", "target", "release", "bundle");
const GITHUB_REPO = process.env.GITHUB_REPOSITORY || "Fabi-Apps/FabiClient";
const DEFAULT_SUPABASE_URL = "https://cuvkwappqpobbnpaskhk.supabase.co";
const DEFAULT_CDN = "https://cdn.fabiapps.us.ci";

const SUPABASE_URL = (process.env.SUPABASE_URL || DEFAULT_SUPABASE_URL).replace(/\/$/, "");
const CDN = (process.env.FABI_CDN_BASE || DEFAULT_CDN).replace(/\/$/, "");
const SERVICE_KEY = process.env.SUPABASE_SERVICE_ROLE_KEY;

const args = process.argv.slice(2);
function argOf(name) {
  const hit = args.find((a) => a.startsWith(`${name}=`));
  if (hit) return hit.slice(name.length + 1);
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

const artifactsDir = argOf("--artifacts-dir")
  ? resolve(REPO, argOf("--artifacts-dir"))
  : BUNDLE_DIR;

// --- detección de plataforma ---
const KNOWN_PLATFORMS = ["windows-x86_64", "linux-x86_64", "darwin-aarch64", "darwin-x86_64"];

function basePlatformFor(relPath, file) {
  const path = relPath.replace(/\\/g, "/").toLowerCase();
  const name = file.toLowerCase();

  // 1. Carpeta de staging o target triple (lo más fiable).
  for (const key of KNOWN_PLATFORMS) {
    if (path.includes(key)) return key;
  }
  if (path.includes("x86_64-apple-darwin") || path.includes("darwin-x86_64")) return "darwin-x86_64";
  if (path.includes("aarch64-apple-darwin") || path.includes("darwin-aarch64")) return "darwin-aarch64";
  if (path.includes("x86_64-pc-windows-msvc") || path.includes("windows-x86_64")) return "windows-x86_64";
  if (path.includes("x86_64-unknown-linux-gnu") || path.includes("linux-x86_64")) return "linux-x86_64";

  // 2. Extensión: Windows y Linux x64 son inequívocos.
  if (name.endsWith("-setup.exe") || name.endsWith(".msi")) return "windows-x86_64";
  if (name.endsWith(".appimage") || name.endsWith(".deb") || name.endsWith(".rpm")) return "linux-x86_64";

  // 3. macOS: por nombre (dmg con arch) o por la máquina que publica.
  if (name.endsWith(".dmg") || name.endsWith(".app.tar.gz")) {
    if (name.includes("aarch64") || name.includes("arm64")) return "darwin-aarch64";
    if (name.includes("x86_64") || name.includes("x64")) return "darwin-x86_64";
    if (process.platform === "darwin") return process.arch === "arm64" ? "darwin-aarch64" : "darwin-x86_64";
  }
  return null;
}

/** Devuelve { platform, kind, isUpdater } o null si no es un artefacto. */
function classify(relPath, file) {
  const name = file.toLowerCase();
  let kind = null;
  let platform = basePlatformFor(relPath, file);
  let isUpdater = false;

  if (name.endsWith(".app.tar.gz")) {
    kind = "updater";
    isUpdater = true;
  } else if (name.endsWith(".appimage")) {
    kind = "updater";
    isUpdater = true;
  } else if (name.endsWith("-setup.exe") || name.endsWith(".msi")) {
    kind = "updater";
    isUpdater = true;
  } else if (name.endsWith(".dmg")) {
    kind = "dmg";
  } else if (name.endsWith(".deb")) {
    kind = "deb";
    platform = platform ? `${platform}-deb` : null;
  } else if (name.endsWith(".rpm")) {
    kind = "rpm";
    platform = platform ? `${platform}-rpm` : null;
  } else {
    return null;
  }

  if (!platform) return null;
  return { platform, kind, isUpdater };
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

const platformFilter = argOf("--platform")?.trim().toLowerCase();

const artifacts = [];
const skipped = [];
for (const file of walk(artifactsDir)) {
  const name = file.toLowerCase();
  if (name.endsWith(".sig") || name.endsWith(".sha256") || name.endsWith(".txt") || name.endsWith(".md") || name.endsWith(".json")) {
    continue;
  }
  const info = classify(relative(artifactsDir, file), file);
  if (!info) {
    skipped.push(relative(REPO, file));
    continue;
  }
  if (platformFilter && info.platform !== platformFilter && !info.platform.startsWith(`${platformFilter}-`)) {
    continue;
  }
  artifacts.push({ file, ...info });
}

if (artifacts.length === 0) {
  console.error(`No hay artefactos en ${relative(REPO, artifactsDir)}. Ejecuta antes:\n  npx tauri build`);
  process.exit(1);
}
for (const file of skipped) console.warn(`# ${file}: no reconozco la plataforma o el tipo, lo salto`);

const platforms = {};
const uploaded = [];
let failed = false;

const sha256Of = (bytes) => createHash("sha256").update(bytes).digest("hex");
const cdnUrlFor = (objectPath) =>
  `${CDN}/releases/${objectPath.split("/").map((part) => encodeURIComponent(part)).join("/")}`;

/**
 * Comprueba si el asset ya quedó publicado en el GitHub Release por el paso
 * anterior del workflow. En ese caso el CDN puede servirlo mediante la
 * redirección de app/releases/[...path]/route.ts aunque Supabase Storage
 * rechace el archivo por tamaño.
 */
async function githubAssetPublished(fileName) {
  const url = `https://github.com/${GITHUB_REPO}/releases/download/v${encodeURIComponent(version)}/${encodeURIComponent(fileName)}`;
  let detail = "sin respuesta";
  for (let attempt = 0; attempt < 2; attempt++) {
    try {
      const res = await fetch(url, {
        method: "HEAD",
        redirect: "follow",
        cache: "no-store",
        headers: { "accept-encoding": "identity", "user-agent": "FabiClient-publish" },
        signal: AbortSignal.timeout(20_000),
      });
      if (res.ok) return { ok: true, url };
      detail = `HTTP ${res.status}`;
      if (res.status === 404 || res.status === 410) break;
    } catch (err) {
      detail = err?.message || String(err);
    }
  }
  return { ok: false, url, detail };
}

for (const { file, platform, kind, isUpdater } of artifacts) {
  const sigPath = `${file}.sig`;
  const hasSig = existsSync(sigPath);
  if (isUpdater && !hasSig) {
    console.error(`FALTA ${relative(REPO, sigPath)}. Compila con TAURI_SIGNING_PRIVATE_KEY definido (tauri build).`);
    failed = true;
    continue;
  }

  const bytes = readFileSync(file);
  const sha256 = sha256Of(bytes);
  const fileName = file.split(/[\\/]/).pop();
  const objectPath = `${version}/${platform}/${fileName}`;
  const uploadUrl = `${SUPABASE_URL}/storage/v1/object/releases/${objectPath.split("/").map((p) => encodeURIComponent(p)).join("/")}`;
  const res = await fetch(uploadUrl, {
    method: "POST",
    headers: {
      authorization: `Bearer ${SERVICE_KEY}`,
      "x-upsert": "true",
      "content-type": "application/octet-stream",
    },
    body: bytes,
  });
  let viaGithub = false;
  if (!res.ok) {
    const detail = await res.text();
    const fallback = await githubAssetPublished(fileName);
    if (!fallback.ok) {
      console.error(`subida falló (${res.status}): ${relative(REPO, file)} -> ${detail} (GitHub Release: ${fallback.detail})`);
      failed = true;
      continue;
    }
    viaGithub = true;
    console.warn(
      `Supabase rechazó ${relative(REPO, file)} (${res.status}); el asset ya está en GitHub Release y el CDN lo servirá desde allí (${fallback.detail || "OK"})`,
    );
  }
  uploaded.push({ platform, objectPath, source: viaGithub ? "github-release" : "supabase" });
  if (!viaGithub) {
    console.log(`subido ${relative(REPO, file)} -> releases/${objectPath} (${(bytes.length / 1048576).toFixed(1)} MB, sha256 ${sha256.slice(0, 16)}...)`);
  } else {
    console.log(
      `publicado ${relative(REPO, file)} -> releases/${objectPath} (${(bytes.length / 1048576).toFixed(1)} MB, sha256 ${sha256.slice(0, 16)}..., origen GitHub Release)`,
    );
  }

  const entry = platforms[platform] ?? (platforms[platform] = {});
  const url = cdnUrlFor(objectPath);
  const signature = hasSig ? readFileSync(sigPath, "utf8").trim() : undefined;

  if (kind === "dmg") {
    entry.dmg = url;
    entry.dmg_sha256 = sha256;
  } else if (isUpdater) {
    entry.url = url;
    if (signature) entry.signature = signature;
    entry.sha256 = sha256;
  } else {
    // deb / rpm: no son artefactos del updater, solo descargas directas.
    entry.url = url;
    if (signature) entry.signature = signature;
    entry.sha256 = sha256;
  }
}

if (failed || Object.keys(platforms).length === 0) {
  console.error("No se pudo subir algún artefacto; no se publica la release.");
  process.exit(1);
}

// --- validaciones del manifiesto ---
for (const [key, entry] of Object.entries(platforms)) {
  if (key.startsWith("darwin-")) {
    if (!entry.url || !entry.signature) {
      console.error(`La plataforma ${key} no tiene artefacto de updater (.app.tar.gz + .sig); no se publica.`);
      process.exit(1);
    }
  } else if (!key.includes("-deb") && !key.includes("-rpm")) {
    if (!entry.url || !entry.signature) {
      console.error(`La plataforma ${key} no tiene url/firma de updater; no se publica.`);
      process.exit(1);
    }
  }
}

// --- fusionar con la fila existente ---
async function existingPlatforms() {
  const url = `${SUPABASE_URL}/rest/v1/releases?select=platforms&channel=eq.${encodeURIComponent(channel)}&version=eq.${encodeURIComponent(version)}&limit=1`;
  const res = await fetch(url, {
    headers: { authorization: `Bearer ${SERVICE_KEY}`, apikey: SERVICE_KEY },
  });
  if (!res.ok) {
    throw new Error(`no se pudo leer la fila existente (${res.status}): ${await res.text()}`);
  }
  const rows = await res.json();
  const current = Array.isArray(rows) && rows[0]?.platforms && typeof rows[0].platforms === "object" ? rows[0].platforms : {};
  return current;
}

let merged = platforms;
if (!hasFlag("--replace-platforms")) {
  try {
    const current = await existingPlatforms();
    merged = { ...current };
    for (const [key, value] of Object.entries(platforms)) {
      merged[key] = { ...(current[key] || {}), ...value };
    }
  } catch (err) {
    console.warn(`# ${err.message}; se publica solo con las plataformas de esta ejecución`);
  }
}

// --- fila en releases ---
const row = {
  channel,
  version,
  notes: argOf("--notes") || `FabiClient ${version}`,
  platforms: merged,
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
console.log(`Release ${channel} ${version} publicada con plataformas: ${Object.keys(merged).join(", ")}`);
console.log(`  Manifiesto:  ${CDN}/v2/latest.json${channel === "beta" ? " (beta: /v2/beta.json)" : ""}`);
console.log(`  Verificar:   curl -s "${CDN.replace("cdn", "api")}/v2/${channel === "beta" ? "beta" : "latest"}.json"`);
console.log("  El launcher la verá en su próxima comprobación (2 min de caché como máximo).");
console.log("");
console.log("NOTA: si re-publicas la MISMA versión con bytes distintos, la caché de");
console.log("storage puede servir el archivo viejo hasta 1 hora. Prefiere publicar una");
console.log("versión nueva (semver) o cambia el nombre del archivo.");

// FabiClient Mod (paquete com.fabianclient): el mod propio del launcher, publicado
// como catálogo de variantes en el CDN (mismo formato que el mod de Millida):
//   https://cdn.fabiapps.us.ci/mod/variants.json
//   https://cdn.fabiapps.us.ci/mod/fabianclient-mod-<variante>-<versión>.jar
// El catálogo dice, por variante, los cargadores compatibles, el rango de Minecraft,
// el archivo y su sha256. Aquí: leer el catálogo (con copia en disco), elegir la
// variante que encaja con la instancia, descargar el jar, instalarlo en mods/,
// estado y borrado. Los jars son normales (Fabric/Quilt, Forge o NeoForge): se
// colocan en mods/ y la instancia arranca como cualquier otra.
use crate::engine::*;
use serde_json::Value;
use std::path::PathBuf;
use std::time::{Duration, SystemTime, UNIX_EPOCH};

const CDN_MANIFEST_URL: &str = "https://cdn.fabiapps.us.ci/mod/variants.json";
const CDN_MOD_BASE: &str = "https://cdn.fabiapps.us.ci/mod";
/// El catálogo y los jars también viven en el release fijo de GitHub: si el CDN
/// propio no responde (por ejemplo, antes de desplegar la web) se usa el mismo
/// contenido publicado por Actions.
const GITHUB_MANIFEST_URL: &str = "https://github.com/Fabi-Apps/FabiClient/releases/download/mod-latest/variants.json";
const GITHUB_MOD_BASE: &str = "https://github.com/Fabi-Apps/FabiClient/releases/download/mod-latest";
/// El catálogo se republica en cada build del mod: una copia de 30 minutos evita
/// pedirlo en cada apertura. Al instalar o actualizar manualmente se fuerza una
/// consulta fresca (sin caché local ni del CDN).
const MANIFEST_TTL: Duration = Duration::from_secs(30 * 60);
/// Inicio del nombre del archivo del mod en `mods/`: por él se busca el FabiClient instalado.
const FILE_PREFIX: &str = "fabianclient-mod-";
const FILE_PREFIXES: [&str; 2] = [FILE_PREFIX, "fabiclient-mod-"];

fn strip_mod_prefix(name: &str) -> Option<&str> {
    FILE_PREFIXES.iter().find_map(|p| name.strip_prefix(p))
}

/// Qué hay instalado en `mods/` y qué variante ofrece el catálogo para esta instancia.
#[derive(Clone, serde::Serialize, Default)]
pub struct FabiStatus {
    /// Jar instalado en la instancia; vacío cuando no hay ninguno.
    pub file: String,
    pub enabled: bool,
    /// Versión del mod instalado y versión de Minecraft de ese jar.
    pub client: String,
    pub mc: String,
    pub size: u64,
    /// Variante disponible en el catálogo para esta instancia.
    pub version: String,
    pub artifact: String,
    pub url: String,
    pub manifest_url: String,
    pub sha256: String,
    pub variant: String,
    pub loader: String,
    pub game_version: String,
    /// La versión del catálogo es más nueva que la instalada.
    pub update: bool,
    /// Por qué no hay variante para esta instancia (vacío cuando sí la hay).
    pub reason: String,
}

#[derive(Debug)]
struct Available {
    version: String,
    artifact: String,
    url: String,
    sha256: String,
    variant: String,
}

/// Rangos del catálogo: cerrados por la izquierda y abiertos por la derecha, así
/// que una versión justo en el límite superior pertenece a la variante siguiente.
fn version_key(version: &str) -> Vec<u32> {
    version
        .split(|c: char| !c.is_ascii_digit())
        .filter(|part| !part.is_empty())
        .filter_map(|part| part.parse::<u32>().ok())
        .collect()
}

fn cmp_semver(a: &str, b: &str) -> std::cmp::Ordering {
    let ka = version_key(a);
    let kb = version_key(b);
    let len = ka.len().max(kb.len());
    for i in 0..len {
        let va = ka.get(i).copied().unwrap_or(0);
        let vb = kb.get(i).copied().unwrap_or(0);
        match va.cmp(&vb) {
            std::cmp::Ordering::Equal => continue,
            ord => return ord,
        }
    }
    std::cmp::Ordering::Equal
}

fn is_newer_version(candidate: &str, installed: &str) -> bool {
    cmp_semver(candidate, installed) == std::cmp::Ordering::Greater
}

fn version_at_least(version: &str, bound: &str) -> bool {
    cmp_semver(version, bound) != std::cmp::Ordering::Less
}

fn version_below(version: &str, bound: &str) -> bool {
    cmp_semver(version, bound) == std::cmp::Ordering::Less
}

/// Un snapshot, un pre-release o un candidato («1.21.9-rc1», «26.2-snapshot-7»):
/// el catálogo solo promete versiones finales, y el loader consideraría esa
/// versión menor que el release.
fn is_prerelease(game_version: &str) -> bool {
    game_version.chars().any(|c| c.is_ascii_alphabetic())
}

fn variant_fits(variant: &Value, game_version: &str, loader: &str) -> bool {
    let loaders = variant["loaders"].as_array().cloned().unwrap_or_default();
    if !loaders.iter().any(|l| {
        l.as_str() == Some(loader)
            || (loader == "legacyfabric" && l.as_str() == Some("legacy-fabric"))
    }) {
        return false;
    }
    let from = variant["minecraft"]["from"].as_str().unwrap_or("");
    if !from.is_empty() && !version_at_least(game_version, from) {
        return false;
    }
    match variant["minecraft"]["to"].as_str() {
        Some(to) if !to.is_empty() => version_below(game_version, to),
        _ => true,
    }
}

fn select_variant<'a>(manifest: &'a Value, loader: &str, game_version: &str) -> Option<&'a Value> {
    manifest["variants"]
        .as_array()?
        .iter()
        .find(|v| variant_fits(v, game_version, loader))
}

/// Solo se descarga un nombre que el catálogo puede publicar: sin rutas ni
/// segmentos que se escapen de la carpeta del CDN.
fn artifact_allowed(name: &str) -> bool {
    strip_mod_prefix(name).is_some_and(|rest| rest.len() > 4)
        && name.ends_with(".jar")
        && !name.contains('/')
        && !name.contains('\\')
        && !name.contains("..")
}

fn valid_sha256(sum: &str) -> bool {
    sum.len() == 64 && sum.bytes().all(|b| b.is_ascii_hexdigit())
}

/// La base solo puede ser nuestro CDN o el release fijo del repositorio: un
/// catálogo cambiado no puede apuntar la descarga a otro host.
fn mod_base_allowed(base: &str) -> bool {
    let b = base.trim_end_matches('/');
    b == CDN_MOD_BASE
        || b == GITHUB_MOD_BASE
        || (b.starts_with(&format!("{}/", CDN_MOD_BASE)) && !b.contains(".."))
        || (b.starts_with(&format!("{}/", GITHUB_MOD_BASE)) && !b.contains(".."))
}

fn jar_url(base: &str, artifact: &str) -> Result<String, String> {
    if !artifact_allowed(artifact) {
        return Err("El catálogo de FabiClient Mod trae un nombre de archivo no válido".into());
    }
    let base = if mod_base_allowed(base) { base.trim_end_matches('/') } else { CDN_MOD_BASE };
    Ok(format!("{}/{}", base, artifact))
}

async fn manifest(force_refresh: bool) -> Result<Value, String> {
    let root = game_root_ready()?;
    let cache_dir = root.join("loader-cache");
    let cdn_cache = cache_dir.join("fabi-mod-variants.json");
    let gh_cache = cache_dir.join("fabi-mod-variants-github.json");
    let cdn = if force_refresh {
        let nonce = SystemTime::now().duration_since(UNIX_EPOCH).map(|d| d.as_millis()).unwrap_or(0);
        // El parámetro hace una URL distinta para el CDN y evita su copia en caché.
        let url = format!("{CDN_MANIFEST_URL}?t={nonce}");
        get_json_cached(&url, &cdn_cache).await
    } else {
        get_json_fresh(CDN_MANIFEST_URL, &cdn_cache, MANIFEST_TTL).await
    };
    match cdn {
        Ok(v) => Ok(v),
        Err(e) => {
            let gh = if force_refresh {
                get_json_cached(GITHUB_MANIFEST_URL, &gh_cache).await
            } else {
                get_json_fresh(GITHUB_MANIFEST_URL, &gh_cache, MANIFEST_TTL).await
            };
            gh.map_err(|e2| format!("No se pudo leer el catálogo de FabiClient Mod: {} / {}", e, e2))
        }
    }
}

/// La variante que corresponde a la instancia, con la URL ya construida y el
/// sha256 que la descarga debe cumplir.
fn available_for(manifest: &Value, loader: &str, game_version: &str) -> Result<Available, String> {
    if is_prerelease(game_version) {
        return Err(format!(
            "FabiClient Mod no está disponible para la versión preliminar {} de Minecraft",
            game_version
        ));
    }
    let Some(variant) = select_variant(manifest, loader, game_version) else {
        return Err(format!("No hay FabiClient Mod para {} en Minecraft {}", loader, game_version));
    };
    let version = variant["version"]
        .as_str()
        .filter(|s| !s.trim().is_empty())
        .or_else(|| manifest["version"].as_str())
        .unwrap_or("")
        .trim()
        .to_string();
    let artifact = variant["artifact"].as_str().unwrap_or("").trim().to_string();
    if !artifact_allowed(&artifact) {
        return Err("El catálogo de FabiClient Mod trae un nombre de archivo no válido".into());
    }
    let sha256 = variant["sha256"].as_str().unwrap_or("").trim().to_ascii_lowercase();
    if !valid_sha256(&sha256) {
        return Err("El catálogo de FabiClient Mod no trae un sha256 válido".into());
    }
    let base = manifest["baseUrl"].as_str().unwrap_or(CDN_MOD_BASE);
    Ok(Available {
        version,
        url: jar_url(base, &artifact)?,
        artifact,
        sha256,
        variant: variant["id"].as_str().unwrap_or("").to_string(),
    })
}

fn mods_dir_of(profile: &str) -> PathBuf {
    profile_dir(profile).join("mods")
}

/// `fabianclient-mod-0.3.19+1.21.11.jar` (formato antiguo) y
/// `fabianclient-mod-fabric-1.21.11-0.3.35.jar` (formato del catálogo) ->
/// (versión del mod, versión de Minecraft).
fn parse_installed(name: &str) -> Option<(String, String)> {
    let rest = strip_mod_prefix(name)?.strip_suffix(".jar")?;
    if let Some((client, mc)) = rest.split_once('+') {
        let (client, mc) = (client.trim(), mc.trim());
        if client.is_empty() || mc.is_empty() || client.contains('/') || mc.contains('/') {
            return None;
        }
        return Some((client.to_string(), mc.strip_prefix("mc").unwrap_or(mc).to_string()));
    }
    let (variant, version) = rest.rsplit_once('-')?;
    let (_loader, mc) = variant.rsplit_once('-')?;
    let (version, mc) = (version.trim(), mc.trim());
    if version.is_empty()
        || mc.is_empty()
        || version.contains('/')
        || mc.contains('/')
        || version.contains('+')
        || mc.contains('-')
    {
        return None;
    }
    if !version.starts_with(|c: char| c.is_ascii_digit()) || !mc.starts_with(|c: char| c.is_ascii_digit()) {
        return None;
    }
    Some((version.to_string(), mc.to_string()))
}

/// Nuestros jars en `mods/`, incluidos los antiguos y los apagados con `.disabled`.
fn fabi_files(profile: &str) -> Vec<PathBuf> {
    let dir = mods_dir_of(profile);
    let mut out = vec![];
    if let Ok(rd) = std::fs::read_dir(&dir) {
        for e in rd.flatten() {
            let raw = e.file_name().to_string_lossy().to_string();
            let plain = raw.strip_suffix(".disabled").unwrap_or(&raw);
            if strip_mod_prefix(plain).is_some() && parse_installed(plain).is_some() {
                out.push(dir.join(&raw));
            }
        }
    }
    out.sort();
    out
}

/// El jar instalado: se prefiere el activo y, si hay varios, el de mayor versión
/// numérica (evita que «1.9.0» gane a «1.10.1» por orden alfabético).
fn installed_jar(profile: &str) -> Option<(PathBuf, String, String, String)> {
    let mut best: Option<(bool, PathBuf, String, String, String)> = None;
    for path in fabi_files(profile) {
        let raw = path.file_name().map(|n| n.to_string_lossy().to_string()).unwrap_or_default();
        let enabled = !raw.ends_with(".disabled");
        let plain = raw.strip_suffix(".disabled").unwrap_or(&raw);
        let Some((client, mc)) = parse_installed(plain) else { continue };
        let replace = match &best {
            None => true,
            Some((b_en, _, _, b_client, _)) => {
                (enabled && !*b_en)
                    || (enabled == *b_en && cmp_semver(&client, b_client) == std::cmp::Ordering::Greater)
            }
        };
        if replace {
            best = Some((enabled, path, raw, client, mc));
        }
    }
    best.map(|(_, path, raw, client, mc)| (path, raw, client, mc))
}

fn profile_of(profile: &str) -> Result<Profile, String> {
    load_profiles().into_iter().find(|p| p.name == profile).ok_or_else(|| "Instancia no encontrada".into())
}

pub async fn fabi_status(profile: &str) -> Result<FabiStatus, String> {
    let p = profile_of(profile)?;
    let loader = p.loader_id();
    let mut st = FabiStatus {
        manifest_url: CDN_MANIFEST_URL.into(),
        loader: loader.clone(),
        game_version: p.version.clone(),
        ..Default::default()
    };
    if let Some((path, raw, client, mc)) = installed_jar(profile) {
        st.file = raw.strip_suffix(".disabled").unwrap_or(&raw).to_string();
        st.enabled = !raw.ends_with(".disabled");
        st.client = client;
        st.mc = mc;
        st.size = std::fs::metadata(&path).map(|m| m.len()).unwrap_or(0);
    }
    if loader == "vanilla" {
        st.reason = "FabiClient Mod necesita una instancia Fabric, Quilt, Forge o NeoForge".into();
        return Ok(st);
    }
    let manifest = match manifest(false).await {
        Ok(m) => m,
        Err(e) => {
            st.reason = e;
            return Ok(st);
        }
    };
    match available_for(&manifest, &loader, &p.version) {
        Ok(a) => {
            st.version = a.version.clone();
            st.artifact = a.artifact;
            st.url = a.url;
            st.sha256 = a.sha256;
            st.variant = a.variant;
            st.update = !st.client.is_empty() && is_newer_version(&a.version, &st.client);
        }
        Err(reason) => st.reason = reason,
    }
    Ok(st)
}

pub async fn fabi_install(app: tauri::AppHandle, profile: String, client_version: Option<String>) -> Result<FabiStatus, String> {
    assert_not_running(&profile, "instalar FabiClient Mod")?;
    let p = profile_of(&profile)?;
    let loader = p.loader_id();
    if loader == "vanilla" {
        return Err("FabiClient Mod necesita una instancia Fabric, Quilt, Forge o NeoForge".into());
    }
    let job = Job::start(job_key_content("fabi", &profile, "mod", "fabi-client"), "FabiClient Mod")?;
    let res = fabi_install_job(&app, &job, &profile, &loader, &p.version, client_version.as_deref()).await;
    job.finish(&app, res)
}

async fn fabi_install_job(
    app: &tauri::AppHandle,
    job: &Job,
    profile: &str,
    loader: &str,
    mc: &str,
    client_version: Option<&str>,
) -> Result<FabiStatus, String> {
    job.emit(app, 10.0, "Buscando la variante de FabiClient Mod…");
    // Acción manual: consulta el catálogo recién publicado aunque la copia local
    // tenga menos de 30 minutos.
    let manifest = manifest(true).await?;
    let available = available_for(&manifest, loader, mc)?;
    if let Some(want) = client_version.map(str::trim).filter(|v| !v.is_empty()) {
        if want != available.version {
            return Err(format!(
                "No hay FabiClient Mod {} para Minecraft {} (disponible: {})",
                want, mc, available.version
            ));
        }
    }
    let size = manifest["variants"]
        .as_array()
        .and_then(|variants| variants.iter().find(|v| v["artifact"].as_str() == Some(available.artifact.as_str())))
        .and_then(|v| v["size"].as_u64())
        .filter(|s| *s > 0);
    let dest = mods_dir_of(profile).join(&available.artifact);
    if let Some(dir) = dest.parent() {
        std::fs::create_dir_all(dir).map_err(|e| format!("No se pudo crear la carpeta mods/: {}", e))?;
    }
    job.emit(app, 30.0, "Descargando FabiClient Mod…");
    // La descarga ocupa casi todo el tiempo: barra del 30 al 95 por ciento.
    let meter = super::pack_install::Meter::new();
    let report = |done: u64, total: Option<u64>| {
        let Some(total) = total.filter(|t| *t > 0) else { return };
        let pct = (30.0 + 65.0 * (done as f64 / total as f64) as f32).min(95.0);
        if let Some(eta) = meter.tick(done, total.saturating_sub(done)) {
            job.emit_eta(app, pct, &format!("Descargando FabiClient Mod… {}", super::catalog_pack::fmt_bytes(done, total)), eta);
        }
    };
    let fallback = format!("{}/{}", GITHUB_MOD_BASE, available.artifact);
    let mut urls = vec![available.url.as_str()];
    if available.url != fallback {
        urls.push(fallback.as_str());
    }
    let mut last_error = String::new();
    let mut downloaded = false;
    for url in urls {
        match download_checked_progress(
            url,
            &dest,
            Some(Sum::Sha256(&available.sha256)),
            size,
            Some(job.cancel_flag()),
            &report,
        )
        .await
        {
            Ok(()) => {
                downloaded = true;
                break;
            }
            Err(e) => last_error = e,
        }
    }
    if !downloaded {
        return Err(format!("No se pudo descargar FabiClient Mod: {}", last_error));
    }
    // Las versiones anteriores del mod se quitan tras cargar la nueva con éxito:
    // una instalación fallida no debe dejar la instancia sin mod.
    for old in fabi_files(profile) {
        if old != dest {
            let _ = std::fs::remove_file(&old);
        }
    }
    job.emit(app, 100.0, "Instalado");
    let size = std::fs::metadata(&dest).map(|m| m.len()).unwrap_or_else(|_| size.unwrap_or(0));
    Ok(FabiStatus {
        file: available.artifact.clone(),
        enabled: true,
        client: available.version.clone(),
        mc: mc.to_string(),
        size,
        version: available.version,
        artifact: available.artifact,
        url: available.url,
        manifest_url: CDN_MANIFEST_URL.into(),
        sha256: available.sha256,
        variant: available.variant,
        loader: loader.to_string(),
        game_version: mc.to_string(),
        update: false,
        reason: String::new(),
    })
}

pub fn fabi_remove(profile: &str) -> Result<(), String> {
    assert_not_running(profile, "eliminar FabiClient Mod")?;
    let files = fabi_files(profile);
    if files.is_empty() {
        return Ok(());
    }
    for f in &files {
        std::fs::remove_file(f).map_err(|e| io_fail("FabiClient Mod", f, &e))?;
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    const TEST_SHA: &str = "a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3";

    fn manifest_fixture() -> Value {
        serde_json::json!({
            "formatVersion": 1,
            "modId": "fabianclient",
            "version": "0.3.35",
            "baseUrl": CDN_MOD_BASE,
            "variants": [
                {
                    "id": "fabric-1.21.11",
                    "loaders": ["fabric", "quilt"],
                    "minecraft": { "from": "1.21.11", "to": "26.1" },
                    "artifact": "fabianclient-mod-fabric-1.21.11-0.3.35.jar",
                    "sha256": TEST_SHA,
                    "size": 100
                },
                {
                    "id": "legacyfabric-1.8.9",
                    "loaders": ["fabric", "legacy-fabric"],
                    "minecraft": { "from": "1.7.10", "to": "1.14" },
                    "artifact": "fabianclient-mod-legacyfabric-1.8.9-0.3.35.jar",
                    "sha256": TEST_SHA,
                    "size": 150
                },
                {
                    "id": "forge-1.8.9",
                    "loaders": ["forge"],
                    "minecraft": { "from": "1.8", "to": "1.9" },
                    "artifact": "fabianclient-mod-forge-1.8.9-0.3.35.jar",
                    "sha256": TEST_SHA,
                    "size": 200
                },
                {
                    "id": "fabric-26.3",
                    "loaders": ["fabric", "quilt"],
                    "minecraft": { "from": "26.3", "to": "26.4" },
                    "artifact": "fabianclient-mod-fabric-26.3-0.3.35.jar",
                    "sha256": TEST_SHA,
                    "size": 300
                }
            ]
        })
    }

    /// Los dos formatos de nombre que puede haber en mods/.
    #[test]
    fn installed_names_parse_old_and_catalog_formats() {
        assert_eq!(
            parse_installed("fabianclient-mod-0.3.19+1.21.11.jar").unwrap(),
            ("0.3.19".into(), "1.21.11".into())
        );
        assert_eq!(
            parse_installed("fabianclient-mod-0.1.0+mc1.8.9.jar").unwrap(),
            ("0.1.0".into(), "1.8.9".into())
        );
        assert_eq!(
            parse_installed("fabianclient-mod-fabric-1.21.11-0.3.35.jar").unwrap(),
            ("0.3.35".into(), "1.21.11".into())
        );
        assert_eq!(
            parse_installed("fabianclient-mod-forge-1.8.9-0.3.35.jar").unwrap(),
            ("0.3.35".into(), "1.8.9".into())
        );
        assert!(parse_installed("fabi-client-mod-0.3.19+1.21.11.jar").is_none());
        assert!(parse_installed("fabianclient-mod-launcher-1.6.3-app-linux-x64.zip").is_none());
        assert!(parse_installed("fabianclient-server.jar").is_none());
    }

    /// La variante se elige por cargador y rango de Minecraft, no por nombre de archivo.
    #[test]
    fn variants_match_loader_and_version_range() {
        let m = manifest_fixture();
        let id = |loader: &str, mc: &str| select_variant(&m, loader, mc).map(|v| v["id"].as_str().unwrap().to_string());
        assert_eq!(id("fabric", "1.21.11").as_deref(), Some("fabric-1.21.11"));
        assert_eq!(id("quilt", "1.21.11").as_deref(), Some("fabric-1.21.11"));
        assert_eq!(id("forge", "1.8.8").as_deref(), Some("forge-1.8.9"));
        assert_eq!(id("forge", "1.8.9").as_deref(), Some("forge-1.8.9"));
        assert_eq!(id("fabric", "26.3").as_deref(), Some("fabric-26.3"));
        assert_eq!(id("fabric", "26.4"), None, "el límite superior es abierto");
        assert_eq!(id("fabric", "1.21.10"), None, "por debajo del rango no hay variante");
        assert_eq!(id("forge", "1.9"), None, "el límite superior es abierto");
        assert_eq!(id("legacyfabric", "1.8.9").as_deref(), Some("legacyfabric-1.8.9"));
        assert_eq!(id("legacyfabric", "1.14"), None, "Legacy Fabric termina antes de 1.14");
        assert_eq!(id("vanilla", "1.21.11"), None);
    }

    /// El estado disponible sale del catálogo, con versión, URL y sha256.
    #[test]
    fn available_variant_comes_from_the_manifest() {
        let a = available_for(&manifest_fixture(), "fabric", "1.21.11").unwrap();
        assert_eq!(a.version, "0.3.35");
        assert_eq!(a.variant, "fabric-1.21.11");
        assert_eq!(a.artifact, "fabianclient-mod-fabric-1.21.11-0.3.35.jar");
        assert_eq!(a.url, "https://cdn.fabiapps.us.ci/mod/fabianclient-mod-fabric-1.21.11-0.3.35.jar");
        assert_eq!(a.sha256, TEST_SHA);
        let err = available_for(&manifest_fixture(), "fabric", "1.21.11-rc1").unwrap_err();
        assert!(err.contains("preliminar"));
        let err = available_for(&manifest_fixture(), "fabric", "1.8.8").unwrap_err();
        assert!(err.contains("No hay FabiClient Mod"));
    }

    /// Nada fuera de nuestros dos hosts puede servir el jar, y el nombre no puede
    /// salirse de la carpeta del CDN.
    #[test]
    fn downloads_are_limited_to_the_catalog_and_our_hosts() {
        let good = "fabianclient-mod-fabric-1.21.11-0.3.35.jar";
        assert!(artifact_allowed(good));
        assert!(artifact_allowed("fabiclient-mod-fabric-1.21.11-0.3.41.jar"));
        assert!(parse_installed("fabiclient-mod-fabric-1.21.11-0.3.41.jar").is_some());
        for bad in [
            "fabianclient-mod-x/../y.jar",
            "fabianclient-mod-x\\y.jar",
            "other-mod-x.jar",
            "fabianclient-mod-.jar",
        ] {
            assert!(!artifact_allowed(bad), "{bad}");
        }
        assert_eq!(
            jar_url(CDN_MOD_BASE, good).unwrap(),
            "https://cdn.fabiapps.us.ci/mod/fabianclient-mod-fabric-1.21.11-0.3.35.jar"
        );
        assert_eq!(
            jar_url(GITHUB_MOD_BASE, good).unwrap(),
            "https://github.com/Fabi-Apps/FabiClient/releases/download/mod-latest/fabianclient-mod-fabric-1.21.11-0.3.35.jar"
        );
        assert_eq!(
            jar_url("https://evil.example/mod", good).unwrap(),
            "https://cdn.fabiapps.us.ci/mod/fabianclient-mod-fabric-1.21.11-0.3.35.jar",
            "una base desconocida no cambia el host"
        );
        assert!(jar_url(CDN_MOD_BASE, "../evil.jar").is_err());
    }
}

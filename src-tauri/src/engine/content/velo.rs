// FabiClient Mod (paquete com.fabianclient): el mod de Fabric propio del launcher,
// compilado por GitHub Actions del repo fabianfamr/FabiClient y publicado como asset
// de release (archivo de la forma `fabianclient-mod-0.1.0+1.21.11.jar`). Es un mod
// Fabric normal: el jar se coloca en `mods/` de la instancia y la instancia arranca
// como cualquier otra Fabric — no hay que tocar el flujo de arranque. El jar NO va
// embebido en el launcher: se descarga en caliente desde los releases de GitHub.
// Aquí: lista de releases (GitHub API, con caché en disco), instalación en la
// instancia, estado y borrado. Las URLs de los archivos no se fijan, como con
// Horizon: los releases se actualizan, así que nombre y tamaño vienen de la
// respuesta de la API y la integridad la garantizan el tamaño y, cuando GitHub lo
// entrega, el sha256 del asset.
use crate::engine::*;
use std::path::PathBuf;
use std::time::Duration;

const RELEASES_URL: &str = "https://api.github.com/repos/fabianfamr/FabiClient/releases?per_page=30";
/// Los releases salen poco, pero la actualización del mod la espera el jugador antes que la lista de loaders.
const RELEASES_TTL: Duration = Duration::from_secs(3600);
/// Inicio del nombre del archivo del mod en `mods/`: por él se busca el FabiClient instalado.
const FILE_PREFIX: &str = "fabianclient-mod-";
/// El release solo se puede descargar desde la página de releases de GitHub: el redirect al
/// almacén lo permite la política de redirecciones, pero la URL empieza estrictamente aquí.
const DOWNLOAD_HOST: &str = "https://github.com/fabianfamr/FabiClient/releases/download/";

/// Один jar клиента в релизе.
#[derive(Clone, serde::Serialize)]
pub struct VeloJar {
    /// Версия Minecraft, под которую собран jar: «26.2», «1.21.11».
    pub mc: String,
    /// Версия самого Velo Client: «1.6.3».
    pub client: String,
    pub url: String,
    pub size: u64,
    /// sha256 актива, когда GitHub его отдаёт в ответе API.
    #[serde(skip_serializing_if = "Option::is_none")]
    pub sha256: Option<String>,
    /// Имя файла, под которым jar лежит в `mods/`.
    pub file: String,
}

/// Один релиз Velo Client: у каждой версии — набор jar под разные версии Minecraft.
#[derive(Clone, serde::Serialize)]
pub struct VeloRelease {
    pub tag: String,
    pub name: String,
    pub prerelease: bool,
    pub published: String,
    pub jars: Vec<VeloJar>,
}

/// Что лежит в `mods/` сборки прямо сейчас и есть ли обновление.
#[derive(Clone, serde::Serialize)]
pub struct VeloStatus {
    pub file: String,
    pub enabled: bool,
    pub client: String,
    pub mc: String,
    pub size: u64,
    /// В свежем релизе для этого Minecraft лежит jar другой версии.
    pub update: bool,
}

/// `fabianclient-mod-0.1.0+1.21.11.jar` -> («0.1.0», «1.21.11»): versión del mod y versión de Minecraft.
fn parse_jar_name(name: &str) -> Option<(String, String)> {
    let rest = name.strip_prefix(FILE_PREFIX)?.strip_suffix(".jar")?;
    let (client, mc) = rest.split_once('+')?;
    let (client, mc) = (client.trim(), mc.trim());
    if client.is_empty() || mc.is_empty() || client.contains('/') || mc.contains('/') {
        return None;
    }
    Some((client.to_string(), mc.strip_prefix("mc").unwrap_or(mc).to_string()))
}

fn asset_digest_sha256(a: &serde_json::Value) -> Option<String> {
    a["digest"]
        .as_str()
        .and_then(|d| d.strip_prefix("sha256:"))
        .filter(|s| s.len() == 64 && s.bytes().all(|b| b.is_ascii_hexdigit()))
        .map(String::from)
}

fn release_from_json(r: &serde_json::Value) -> Option<VeloRelease> {
    let tag = r["tag_name"].as_str()?.to_string();
    let jars = r["assets"]
        .as_array()?
        .iter()
        .filter_map(|a| {
            let name = a["name"].as_str()?;
            let (client, mc) = parse_jar_name(name)?;
            let url = a["browser_download_url"].as_str()?;
            if !url.starts_with(DOWNLOAD_HOST) {
                return None;
            }
            Some(VeloJar {
                mc,
                client,
                url: url.to_string(),
                size: a["size"].as_u64().unwrap_or(0),
                sha256: asset_digest_sha256(a),
                file: name.to_string(),
            })
        })
        .collect();
    Some(VeloRelease {
        tag,
        name: r["name"].as_str().unwrap_or("").to_string(),
        prerelease: r["prerelease"].as_bool().unwrap_or(false),
        published: r["published_at"].as_str().unwrap_or("").to_string(),
        jars,
    })
}

/// Список релизов. GitHub отдаёт их новыми вперёд; порядок сохраняем.
pub async fn velo_releases() -> Result<Vec<VeloRelease>, String> {
    let cache = game_root_ready()?.join("loader-cache").join("fabi-mod-releases.json");
    let raw = get_json_fresh(RELEASES_URL, &cache, RELEASES_TTL).await?;
    let list = raw.as_array().ok_or("GitHub no devolvió una lista de releases")?;
    Ok(list.iter().filter_map(release_from_json).collect())
}

fn mods_dir_of(profile: &str) -> PathBuf {
    profile_dir(profile).join("mods")
}

/// Свои jar-файлы в `mods/`: установленный клиент и все его старые версии
/// (включая выключенные через «.disabled»).
fn velo_files(profile: &str) -> Vec<PathBuf> {
    let dir = mods_dir_of(profile);
    let mut out = vec![];
    if let Ok(rd) = std::fs::read_dir(&dir) {
        for e in rd.flatten() {
            let raw = e.file_name().to_string_lossy().to_string();
            let plain = raw.strip_suffix(".disabled").unwrap_or(&raw);
            if plain.starts_with(FILE_PREFIX) && parse_jar_name(plain).is_some() {
                out.push(dir.join(&raw));
            }
        }
    }
    out.sort();
    out
}

/// Сравнение с новым релизом: свежее — только если у релиза для того же
/// Minecraft версия клиента больше установленной. Если GitHub не отвечает,
/// состояние всё равно показывается, только без метки обновления.
async fn with_update(status: Option<VeloStatus>) -> Option<VeloStatus> {
    let mut st = status?;
    if let Ok(list) = velo_releases().await {
        let newer = list.iter().filter(|r| !r.prerelease).any(|r| {
            r.jars.iter().any(|j| j.mc == st.mc && num_key(&j.client) > num_key(&st.client))
        });
        st.update = newer;
    }
    Some(st)
}

/// Установленный клиент, если он есть. Несколько своих jar — берём включённый,
/// иначе последний по алфавиту (у Velo в сборке должен быть один).
pub async fn velo_status(profile: &str) -> Result<Option<VeloStatus>, String> {
    let files = velo_files(profile);
    let picked = files
        .iter()
        .find(|p| !p.to_string_lossy().ends_with(".disabled"))
        .or(files.last());
    let Some(path) = picked else { return Ok(None) };
    let raw = path.file_name().map(|n| n.to_string_lossy().to_string()).unwrap_or_default();
    let plain = raw.strip_suffix(".disabled").unwrap_or(&raw);
    let Some((client, mc)) = parse_jar_name(plain) else { return Ok(None) };
    let size = std::fs::metadata(path).map(|m| m.len()).unwrap_or(0);
    let st = VeloStatus {
        file: plain.to_string(),
        enabled: !raw.ends_with(".disabled"),
        client,
        mc,
        size,
        update: false,
    };
    Ok(with_update(Some(st)).await)
}

/// Velo собран на Fabric: на Forge и NeoForge jar не заработает, а «ваниль»
/// модов вовсе не грузит. Quilt и Legacy Fabric понимают Fabric-моды.
fn check_loader(profile: &str) -> Result<String, String> {
    let p = load_profiles().into_iter().find(|p| p.name == profile).ok_or("Instancia no encontrada")?;
    let loader = p.loader_id();
    if !matches!(loader.as_str(), "fabric" | "quilt" | "legacyfabric") {
        return Err("FabiClient Mod funciona en Fabric — cambia la instancia a Fabric en sus ajustes".into());
    }
    Ok(p.version)
}

/// Последний (самый новый) релиз с jar под эту версию Minecraft. Пререлизы
/// берутся, только если стабильного jar под игру нет вовсе: клиент нужен
/// рабочий, а не самый свежий.
fn fitting_jar<'a>(r: &'a VeloRelease, mc: &str) -> Option<&'a VeloJar> {
    r.jars.iter().find(|j| j.mc == mc)
}

fn pick_jar(list: &[VeloRelease], mc: &str, client: Option<&str>) -> Result<VeloJar, String> {
    let mut jars: Vec<VeloJar> = list.iter().filter(|r| !r.prerelease).filter_map(|r| fitting_jar(r, mc)).cloned().collect();
    if jars.is_empty() {
        jars = list.iter().filter_map(|r| fitting_jar(r, mc)).cloned().collect();
    }
    if let Some(want) = client {
        let exact = jars.iter().find(|j| j.client == want);
        return exact.cloned().ok_or_else(|| format!("No hay ninguna versión {} de FabiClient Mod para Minecraft {}", want, mc));
    }
    jars.first().cloned().ok_or_else(|| {
        let mut uniq: Vec<&str> = list.iter().flat_map(|r| r.jars.iter().map(|j| j.mc.as_str())).collect();
        uniq.sort();
        uniq.dedup();
        format!("FabiClient Mod aún no salió para Minecraft {} (hay para: {})", mc, uniq.join(", "))
    })
}

pub async fn velo_install(app: tauri::AppHandle, profile: String, client_version: Option<String>) -> Result<VeloStatus, String> {
    assert_not_running(&profile, "instalar FabiClient Mod")?;
    let mc = check_loader(&profile)?;
    let job = Job::start(job_key_content("velo", &profile, "mod", "velo-client"), "FabiClient Mod")?;
    let res = velo_install_job(&app, &job, &profile, &mc, client_version.as_deref()).await;
    job.finish(&app, res)
}

async fn velo_install_job(
    app: &tauri::AppHandle,
    job: &Job,
    profile: &str,
    mc: &str,
    client_version: Option<&str>,
) -> Result<VeloStatus, String> {
    job.emit(app, 10.0, "Mirando los releases de FabiClient Mod…");
    let list = velo_releases().await?;
    let jar = pick_jar(&list, mc, client_version)?;
    let dest = mods_dir_of(profile).join(&jar.file);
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
    let sha = jar.sha256.clone();
    download_checked_progress(
        &jar.url,
        &dest,
        sha.as_deref().map(Sum::Sha256),
        Some(jar.size).filter(|s| *s > 0),
        Some(job.cancel_flag()),
        &report,
    )
    .await
    .map_err(|e| format!("No se pudo descargar FabiClient Mod: {}", e))?;
    // Las versiones anteriores del mod se quitan tras cargar la nueva con éxito:
    // una instalación fallida no debe dejar la instancia sin mod.
    for old in velo_files(profile) {
        if old != dest {
            let _ = std::fs::remove_file(&old);
        }
    }
    job.emit(app, 100.0, "Instalado");
    Ok(VeloStatus {
        file: jar.file,
        enabled: true,
        client: jar.client,
        mc: jar.mc,
        size: jar.size,
        update: false,
    })
}

pub fn velo_remove(profile: &str) -> Result<(), String> {
    assert_not_running(profile, "eliminar FabiClient Mod")?;
    let files = velo_files(profile);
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

    /// Nombres de archivo del release: qué se lee y qué no.
    #[test]
    fn jar_names_parse() {
        let (client, mc) = parse_jar_name("fabianclient-mod-0.1.0+1.21.11.jar").unwrap();
        assert_eq!((client.as_str(), mc.as_str()), ("0.1.0", "1.21.11"));
        assert!(parse_jar_name("fabianclient-mod-launcher-1.6.3-app-linux-x64.zip").is_none());
        assert!(parse_jar_name("fabianclient-server.jar").is_none());
        assert!(parse_jar_name("fabianclient-mod-0.1.0.jar").is_none(), "sin «+mc» no es un nombre de nuestro formato");
    }

    /// De la respuesta de GitHub solo se toman los jars del mod desde su dirección de descarga.
    #[test]
    fn release_json_keeps_only_client_jars() {
        let r = serde_json::json!({
            "tag_name": "mod-latest",
            "name": "FabiClient Mod (última compilación)",
            "prerelease": false,
            "published_at": "2026-12-01T10:00:00Z",
            "assets": [
                { "name": "fabianclient-mod-0.1.0+1.21.11.jar", "browser_download_url": "https://github.com/fabianfamr/FabiClient/releases/download/mod-latest/fabianclient-mod-0.1.0+1.21.11.jar", "size": 37587, "digest": "sha256:a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3" },
                { "name": "fabi-client-mod-0.1.0+1.21.11.jar", "browser_download_url": "https://github.com/fabianfamr/FabiClient/releases/download/mod-latest/fabi-client-mod-0.1.0+1.21.11.jar", "size": 485687122 },
                { "name": "fabianclient-mod-0.1.0+1.21.11.jar", "browser_download_url": "https://evil.example/fabianclient-mod-0.1.0+1.21.11.jar", "size": 1 }
            ]
        });
        let rel = release_from_json(&r).unwrap();
        assert_eq!(rel.jars.len(), 1, "dirección ajena y otro mod filtrados");
        assert_eq!(rel.jars[0].mc, "1.21.11");
        assert_eq!(rel.jars[0].size, 37587);
        assert_eq!(
            rel.jars[0].sha256.as_deref(),
            Some("a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3"),
            "el sha256 del asset llega al jar cuando GitHub lo entrega"
        );
        let no_digest = release_from_json(&serde_json::json!({
            "tag_name": "mod-latest",
            "assets": [
                { "name": "fabianclient-mod-0.1.0+1.21.11.jar", "browser_download_url": "https://github.com/fabianfamr/FabiClient/releases/download/mod-latest/fabianclient-mod-0.1.0+1.21.11.jar", "size": 37587 }
            ]
        }))
        .unwrap();
        assert_eq!(no_digest.jars[0].sha256, None, "sin digest se descarga con verificación de tamaño");
    }

    /// El prerelease solo se toma cuando no hay jar estable para el juego.
    #[test]
    fn prerelease_is_used_only_without_a_stable_jar() {
        let mk = |tag: &str, pre: bool, mc: &str, client: &str| VeloRelease {
            tag: tag.into(),
            name: tag.into(),
            prerelease: pre,
            published: String::new(),
            jars: vec![VeloJar { mc: mc.into(), client: client.into(), url: String::new(), size: 1, sha256: None, file: format!("fabianclient-mod-{}+{}.jar", client, mc) }],
        };
        let list = vec![mk("fmod-v2.0.0-b1", true, "1.21.11", "2.0.0-b1"), mk("fmod-v1.6.3", false, "1.21.11", "1.6.3")];
        assert_eq!(pick_jar(&list, "1.21.11", None).unwrap().client, "1.6.3");
        let list: Vec<VeloRelease> = vec![mk("fmod-v2.0.0-b1", true, "1.21.11", "2.0.0-b1")];
        assert_eq!(pick_jar(&list, "1.21.11", None).unwrap().client, "2.0.0-b1");
        assert!(pick_jar(&list, "1.8.9", None).is_err(), "no hay jar para otra versión del juego — error, no un jar ajeno");
        assert_eq!(pick_jar(&list, "1.21.11", Some("2.0.0-b1")).unwrap().client, "2.0.0-b1", "la versión también se puede elegir a mano");
    }
}

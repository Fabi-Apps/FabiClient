// Velo Client (github.com/velo345/velo-client): клиент Minecraft, распространяемый готовым jar
// под каждую версию игры в релизах GitHub (файл вида `velo-client-1.6.3+26.2.jar`). Это обычный
// Fabric-мод: jar кладётся в `mods/` сборки, и сборка запускается как любая другая Fabric —
// конвейер запуска менять не нужно. Здесь: список релизов (GitHub API, с кэшем на диске),
// установка в сборку, состояние и удаление. Адреса файлов не пинуются, как у Horizon: релизы
// обновляются, поэтому имена и размеры приходят из ответа API, а целостность держат размер
// и, когда GitHub его отдаёт, sha256 актива.
use crate::engine::*;
use std::path::PathBuf;
use std::time::Duration;

const RELEASES_URL: &str = "https://api.github.com/repos/velo345/velo-client/releases?per_page=30";
/// Релизы выходят редко, но обновление клиента игрок ждёт быстрее, чем список загрузчиков.
const RELEASES_TTL: Duration = Duration::from_secs(3600);
/// Начало имени файла клиента в `mods/`: по нему ищут установленный Velo.
const FILE_PREFIX: &str = "velo-client-";
/// Скачивать релиз можно только со страницы релизов GitHub: redirect на хранилище
/// разрешён политикой перенаправлений, но адрес начинаем строго отсюда.
const DOWNLOAD_HOST: &str = "https://github.com/velo345/velo-client/releases/download/";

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

/// `velo-client-1.6.3+26.2.jar` -> («1.6.3», «26.2»). Прежний формат «+mc1.8.9»
/// тоже читается: приставку «mc» у версии игры убираем.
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
    let cache = game_root_ready()?.join("loader-cache").join("velo-releases.json");
    let raw = get_json_fresh(RELEASES_URL, &cache, RELEASES_TTL).await?;
    let list = raw.as_array().ok_or("GitHub вернул не список релизов")?;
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
    let p = load_profiles().into_iter().find(|p| p.name == profile).ok_or("Сборка не найдена")?;
    let loader = p.loader_id();
    if !matches!(loader.as_str(), "fabric" | "quilt" | "legacyfabric") {
        return Err("Velo Client работает на Fabric — переключи сборку на Fabric в её параметрах".into());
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
        return exact.cloned().ok_or_else(|| format!("В релизах Velo нет версии {} под Minecraft {}", want, mc));
    }
    jars.first().cloned().ok_or_else(|| {
        let mut uniq: Vec<&str> = list.iter().flat_map(|r| r.jars.iter().map(|j| j.mc.as_str())).collect();
        uniq.sort();
        uniq.dedup();
        format!("Velo Client пока не вышел под Minecraft {} (есть под: {})", mc, uniq.join(", "))
    })
}

pub async fn velo_install(app: tauri::AppHandle, profile: String, client_version: Option<String>) -> Result<VeloStatus, String> {
    assert_not_running(&profile, "установить Velo Client")?;
    let mc = check_loader(&profile)?;
    let job = Job::start(job_key_content("velo", &profile, "mod", "velo-client"), "Velo Client")?;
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
    job.emit(app, 10.0, "Смотрим релизы Velo…");
    let list = velo_releases().await?;
    let jar = pick_jar(&list, mc, client_version)?;
    let dest = mods_dir_of(profile).join(&jar.file);
    job.emit(app, 30.0, "Скачиваем Velo Client…");
    // Скачивание занимает почти всё время: полоса от 30 до 95 процентов.
    let meter = super::pack_install::Meter::new();
    let report = |done: u64, total: Option<u64>| {
        let Some(total) = total.filter(|t| *t > 0) else { return };
        let pct = (30.0 + 65.0 * (done as f64 / total as f64) as f32).min(95.0);
        if let Some(eta) = meter.tick(done, total.saturating_sub(done)) {
            job.emit_eta(app, pct, &format!("Скачиваем Velo Client… {}", super::catalog_pack::fmt_bytes(done, total)), eta);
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
    .map_err(|e| format!("Не удалось скачать Velo Client: {}", e))?;
    // Прежние версии клиента уходят после успешной загрузки новой: сорванная
    // установка не должна оставить сборку без клиента.
    for old in velo_files(profile) {
        if old != dest {
            let _ = std::fs::remove_file(&old);
        }
    }
    job.emit(app, 100.0, "Установлено");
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
    assert_not_running(profile, "удалить Velo Client")?;
    let files = velo_files(profile);
    if files.is_empty() {
        return Ok(());
    }
    for f in &files {
        std::fs::remove_file(f).map_err(|e| io_fail("Velo Client", f, &e))?;
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    /// Имена файлов релиза: что читается, что нет.
    #[test]
    fn jar_names_parse() {
        let (client, mc) = parse_jar_name("velo-client-1.6.3+26.2.jar").unwrap();
        assert_eq!((client.as_str(), mc.as_str()), ("1.6.3", "26.2"));
        let (client, mc) = parse_jar_name("velo-client-1.2.0+mc1.8.9.jar").unwrap();
        assert_eq!((client.as_str(), mc.as_str()), ("1.2.0", "1.8.9"));
        assert!(parse_jar_name("velo-client-launcher-1.6.3-app-linux-x64.zip").is_none());
        assert!(parse_jar_name("velo-server.jar").is_none());
        assert!(parse_jar_name("velo-client-1.6.3.jar").is_none(), "без «+mc» имя не нашего формата");
    }

    /// Из ответа GitHub берутся только jar клиента с его адреса скачивания.
    #[test]
    fn release_json_keeps_only_client_jars() {
        let r = serde_json::json!({
            "tag_name": "v1.6.3",
            "name": "Velo Client 1.6.3",
            "prerelease": false,
            "published_at": "2026-12-01T10:00:00Z",
            "assets": [
                { "name": "velo-client-1.6.3+26.2.jar", "browser_download_url": "https://github.com/velo345/velo-client/releases/download/v1.6.3/velo-client-1.6.3+26.2.jar", "size": 20897282, "digest": "sha256:a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3" },
                { "name": "velo-server.jar", "browser_download_url": "https://github.com/velo345/velo-client/releases/download/v1.6.3/velo-server.jar", "size": 485687122 },
                { "name": "velo-client-1.6.3+26.2.jar", "browser_download_url": "https://evil.example/velo-client-1.6.3+26.2.jar", "size": 1 }
            ]
        });
        let rel = release_from_json(&r).unwrap();
        assert_eq!(rel.jars.len(), 1, "чужой адрес и velo-server отсеяны");
        assert_eq!(rel.jars[0].mc, "26.2");
        assert_eq!(rel.jars[0].size, 20897282);
        assert_eq!(
            rel.jars[0].sha256.as_deref(),
            Some("a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3"),
            "sha256 актива доезжает до jar, когда GitHub его отдаёт"
        );
        let no_digest = release_from_json(&serde_json::json!({
            "tag_name": "v1.6.3",
            "assets": [
                { "name": "velo-client-1.6.3+26.2.jar", "browser_download_url": "https://github.com/velo345/velo-client/releases/download/v1.6.3/velo-client-1.6.3+26.2.jar", "size": 20897282 }
            ]
        }))
        .unwrap();
        assert_eq!(no_digest.jars[0].sha256, None, "без digest качается с проверкой размера");
    }

    /// Пререлиз берётся только когда стабильного jar под игру нет.
    #[test]
    fn prerelease_is_used_only_without_a_stable_jar() {
        let mk = |tag: &str, pre: bool, mc: &str, client: &str| VeloRelease {
            tag: tag.into(),
            name: tag.into(),
            prerelease: pre,
            published: String::new(),
            jars: vec![VeloJar { mc: mc.into(), client: client.into(), url: String::new(), size: 1, sha256: None, file: format!("velo-client-{}+{}.jar", client, mc) }],
        };
        let list = vec![mk("v2.0.0-b1", true, "26.2", "2.0.0-b1"), mk("v1.6.3", false, "26.2", "1.6.3")];
        assert_eq!(pick_jar(&list, "26.2", None).unwrap().client, "1.6.3");
        let list: Vec<VeloRelease> = vec![mk("v2.0.0-b1", true, "26.2", "2.0.0-b1")];
        assert_eq!(pick_jar(&list, "26.2", None).unwrap().client, "2.0.0-b1");
        assert!(pick_jar(&list, "1.8.9", None).is_err(), "под другую игру jar нет — ошибка, а не чужой jar");
        assert_eq!(pick_jar(&list, "26.2", Some("2.0.0-b1")).unwrap().client, "2.0.0-b1", "версию можно выбрать и руками");
    }
}

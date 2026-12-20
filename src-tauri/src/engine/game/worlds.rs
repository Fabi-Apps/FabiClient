// List of worlds in a modpack and deleting one world when the player asks. Only files in the saves/ folder of this modpack.
use crate::engine::*;
use std::path::PathBuf;
use tauri::AppHandle;

#[derive(serde::Serialize)]
pub struct WorldEntry { pub name: String, pub folder: String, pub last_played: u64 }

pub fn list_worlds(profile: &str) -> Vec<WorldEntry> {
    let saves = profile_dir(profile).join("saves");
    let mut out = vec![];
    if let Ok(rd) = std::fs::read_dir(&saves) {
        for e in rd.flatten() {
            if !e.path().is_dir() { continue }
            let folder = e.file_name().to_string_lossy().to_string();
            let lp = e.path().join("level.dat").metadata().ok()
                .and_then(|m| m.modified().ok())
                .and_then(|t| t.duration_since(std::time::UNIX_EPOCH).ok())
                .map(|d| d.as_secs()).unwrap_or(0);
            out.push(WorldEntry { name: folder.clone(), folder, last_played: lp });
        }
    }
    out.sort_by_key(|w| std::cmp::Reverse(w.last_played));
    out
}

/// The folder name comes over IPC, so the path is built via safe_child only.
pub fn delete_world(profile: &str, folder: &str) -> Result<(), String> {
    let name = safe_file_name(folder)?;
    let dir = safe_child(&profile_dir(profile).join("saves"), &name)?;
    if !dir.is_dir() { return Err("Мир не найден".into()); }
    // Deletes the world the player picked. The path is built with safe_child, it cannot leave saves/.
    std::fs::remove_dir_all(&dir).map_err(|e| format!("Мир занят другой программой: {}", e))?;
    manifest_remove(profile, "world", &name);
    Ok(())
}

#[derive(serde::Serialize, serde::Deserialize, Clone)]
pub struct ServerEntry {
    pub name: String,
    pub ip: String,
    #[serde(default, skip_serializing_if = "Option::is_none")]
    pub icon: Option<String>,
}

/// Lista de servidores guardados por el launcher. El nombre nuevo; el legado `millida-servers.json`
/// se sigue leyendo una vez: instalaciones anteriores conservan sus servidores.
pub(crate) fn servers_file(profile: &str) -> PathBuf { profile_dir(profile).join("fabiclient-servers.json") }
pub(crate) fn legacy_servers_file(profile: &str) -> PathBuf { profile_dir(profile).join("millida-servers.json") }

fn norm_server_ip(ip: &str) -> String {
    let s = ip.trim().to_ascii_lowercase();
    s.strip_suffix(":25565").unwrap_or(&s).to_string()
}

fn read_json_servers(profile: &str) -> Vec<ServerEntry> {
    let bytes = match std::fs::read(servers_file(profile)) {
        Ok(b) => Some(b),
        Err(e) if e.kind() == std::io::ErrorKind::NotFound => std::fs::read(legacy_servers_file(profile)).ok(),
        Err(_) => None,
    };
    bytes.and_then(|b| serde_json::from_slice(&b).ok()).unwrap_or_default()
}

fn read_dat_servers(profile: &str) -> Vec<ServerRecord> {
    let path = profile_dir(profile).join("servers.dat");
    let _guard = SERVER_FILE_LOCK.lock().unwrap_or_else(|e| e.into_inner());
    load_server_file(&path).ok().flatten().unwrap_or_default()
}

pub fn list_servers(profile: &str) -> Vec<ServerEntry> {
    let dat = read_dat_servers(profile);
    let json = read_json_servers(profile);
    let mut out: Vec<ServerEntry> = Vec::with_capacity(dat.len() + json.len());
    let mut seen = std::collections::HashSet::new();

    for rec in dat {
        let key = norm_server_ip(&rec.ip);
        if key.is_empty() || !seen.insert(key) { continue; }
        let icon = rec.icon();
        out.push(ServerEntry { name: rec.name, ip: rec.ip, icon });
    }
    for s in json {
        let key = norm_server_ip(&s.ip);
        if key.is_empty() || !seen.insert(key) { continue; }
        out.push(s);
    }
    out
}

/// Edita la lista JSON bajo el mismo candado que el resto de escritores: una lista ilegible no se
/// pisa con una vacía, el error llega a la interfaz y el archivo se reescribe de forma atómica.
fn edit_servers(path: &std::path::Path, edit: impl FnOnce(&mut Vec<ServerEntry>)) -> Result<Vec<ServerEntry>, String> {
    let _guard = SERVER_FILE_LOCK.lock().unwrap_or_else(|e| e.into_inner());
    let mut list = match std::fs::read(path) {
        Ok(data) => serde_json::from_slice(&data).map_err(|e| e.to_string())?,
        Err(e) if e.kind() == std::io::ErrorKind::NotFound => Vec::new(),
        Err(e) => return Err(e.to_string()),
    };
    edit(&mut list);
    write_json_atomic(path, &list)?;
    Ok(list)
}

#[cfg(test)]
#[test]
fn unreadable_local_servers_are_never_replaced_with_an_empty_list() {
    let path = std::env::temp_dir().join(format!("fabiclient-invalid-servers-{}.json", std::process::id()));
    std::fs::write(&path, b"[{").unwrap();
    assert!(edit_servers(&path, |list| list.clear()).is_err());
    assert_eq!(std::fs::read(&path).unwrap(), b"[{");
    std::fs::remove_file(path).unwrap();
}

/// Dedup by name as well as by address: a hosting server keeps its name while
/// its address follows the entry it is routed through (PL, MSK, direct), and
/// matching on the address alone left one duplicate per route in the list.
pub fn add_server(profile: &str, name: String, ip: String) -> Result<Vec<ServerEntry>, String> {
    edit_servers(&servers_file(profile), |all| {
        let same_name = !name.trim().is_empty();
        let key = norm_server_ip(&ip);
        all.retain(|s| norm_server_ip(&s.ip) != key && !(same_name && s.name == name));
        all.insert(0, ServerEntry { name: name.clone(), ip: ip.clone(), icon: None });
    })?;
    let _ = pin_server_dat(profile, &name, &ip, false);
    Ok(list_servers(profile))
}

pub fn edit_server(profile: &str, old_ip: String, name: String, ip: String) -> Vec<ServerEntry> {
    let old_key = norm_server_ip(&old_ip);
    let new_key = norm_server_ip(&ip);
    if new_key.is_empty() { return list_servers(profile); }

    let mut json = read_json_servers(profile);
    let mut found_json = false;
    for s in &mut json {
        if norm_server_ip(&s.ip) == old_key {
            s.name = name.clone();
            s.ip = ip.clone();
            found_json = true;
            break;
        }
    }
    if !found_json {
        json.insert(0, ServerEntry { name: name.clone(), ip: ip.clone(), icon: None });
    }
    write_json_quiet(&servers_file(profile), &json);

    let dat_path = profile_dir(profile).join("servers.dat");
    {
        let _guard = SERVER_FILE_LOCK.lock().unwrap_or_else(|e| e.into_inner());
        if let Ok(Some(mut dat)) = load_server_file(&dat_path) {
            let mut found_dat = false;
            for rec in &mut dat {
                if norm_server_ip(&rec.ip) == old_key {
                    rec.name = name.clone();
                    rec.ip = ip.clone();
                    found_dat = true;
                    break;
                }
            }
            if !found_dat && !dat.is_empty() {
                dat.insert(0, ServerRecord::new(&name, &ip));
            }
            if !dat.is_empty() {
                if let Some(par) = dat_path.parent() { std::fs::create_dir_all(par).ok(); }
                if let Ok(bytes) = write_servers(&dat) {
                    let _ = write_bytes_atomic(&dat_path, &bytes);
                }
            }
        }
    }

    list_servers(profile)
}

pub fn remove_server(profile: &str, ip: &str) -> Result<Vec<ServerEntry>, String> {
    let key = norm_server_ip(ip);
    edit_servers(&servers_file(profile), |all| all.retain(|s| norm_server_ip(&s.ip) != key))?;

    let dat_path = profile_dir(profile).join("servers.dat");
    {
        let _guard = SERVER_FILE_LOCK.lock().unwrap_or_else(|e| e.into_inner());
        if let Ok(Some(mut dat)) = load_server_file(&dat_path) {
            let before = dat.len();
            dat.retain(|s| norm_server_ip(&s.ip) != key);
            if dat.len() != before {
                if let Ok(bytes) = write_servers(&dat) {
                    let _ = write_bytes_atomic(&dat_path, &bytes);
                }
            }
        }
    }

    Ok(list_servers(profile))
}

pub fn reorder_servers(profile: &str, ips: Vec<String>) -> Vec<ServerEntry> {
    let order: std::collections::HashMap<String, usize> = ips
        .into_iter()
        .map(|ip| norm_server_ip(&ip))
        .filter(|k| !k.is_empty())
        .enumerate()
        .fold(std::collections::HashMap::new(), |mut map, (i, k)| {
            map.entry(k).or_insert(i);
            map
        });
    if order.is_empty() {
        return list_servers(profile);
    }

    let mut json = read_json_servers(profile);
    if !json.is_empty() {
        json.sort_by_key(|s| order.get(&norm_server_ip(&s.ip)).copied().unwrap_or(usize::MAX));
        write_json_quiet(&servers_file(profile), &json);
    }

    let dat_path = profile_dir(profile).join("servers.dat");
    {
        let _guard = SERVER_FILE_LOCK.lock().unwrap_or_else(|e| e.into_inner());
        let mut dat = load_server_file(&dat_path).ok().flatten().unwrap_or_default();
        if !dat.is_empty() {
            let mut seen: std::collections::HashSet<String> = dat
                .iter()
                .map(|r| norm_server_ip(&r.ip))
                .filter(|k| !k.is_empty())
                .collect();
            for s in &json {
                let key = norm_server_ip(&s.ip);
                if !key.is_empty() && seen.insert(key) {
                    dat.push(ServerRecord::new(&s.name, &s.ip));
                }
            }
            dat.sort_by_key(|r| order.get(&norm_server_ip(&r.ip)).copied().unwrap_or(usize::MAX));
            if let Some(par) = dat_path.parent() { std::fs::create_dir_all(par).ok(); }
            if let Ok(bytes) = write_servers(&dat) {
                let _ = write_bytes_atomic(&dat_path, &bytes);
            }
        }
    }

    list_servers(profile)
}

/// Pins a server to the first slot of the in-game servers.dat list, keeping the
/// player's other entries and creating the file when missing. `auto_add` marks
/// the pin as ours-with-a-deadline: it expires when the offer ends (serversdat.rs).
pub fn pin_server_dat(profile: &str, name: &str, ip: &str, auto_add: bool) -> Result<(), String> {
    if ip.trim().is_empty() { return Ok(()); }
    let path = profile_dir(profile).join("servers.dat");
    let _guard = SERVER_FILE_LOCK.lock().unwrap_or_else(|e| e.into_inner());
    let mut list = load_server_file(&path)?.unwrap_or_default();
    pin_record(&mut list, name, ip, auto_add)?;
    if let Some(par) = path.parent() { std::fs::create_dir_all(par).ok(); }
    write_bytes_atomic(&path, &write_servers(&list)?)
}

/// Removes servers.dat entries the launcher itself pinned (paid auto-add that
/// expired). Edited and manual entries stay; an unreadable file is untouched.
pub fn unpin_server_dat(profile: &str, ips: &[String]) -> Result<(), String> {
    if ips.is_empty() { return Ok(()); }
    let path = profile_dir(profile).join("servers.dat");
    let _guard = SERVER_FILE_LOCK.lock().unwrap_or_else(|e| e.into_inner());
    let Some(mut list) = load_server_file(&path)? else { return Ok(()) };
    if list.is_empty() { return Ok(()); }
    let before = list.len();
    expire_records(&mut list, ips);
    if list.len() == before { return Ok(()); }
    write_bytes_atomic(&path, &write_servers(&list)?)
}

/// Quick Play (MC 1.20+): launch straight into a world or server.
pub async fn quick_play(
    app: AppHandle,
    profile: String,
    nick: String,
    ram_mb: u32,
    world: Option<String>,
    server: Option<String>,
    auth: Option<AuthArgs>,
) -> Result<String, String> {
    let p = load_profiles().into_iter().find(|x| x.name == profile)
        .ok_or("Сборка не найдена")?;
    // both go onto the game's command line (`--quickPlaySingleplayer`,
    // `--server`): a newline or other control character there would split
    // one argument into several once the line goes through an argfile
    let world = world.map(|w| w.trim().to_string()).filter(|w| !w.is_empty());
    let server = server.map(|s| s.trim().to_string()).filter(|s| !s.is_empty());
    if world.as_deref().is_some_and(|w| !cmdline_text_ok(w, 128)) {
        return Err("Некорректное имя мира".into());
    }
    if server.as_deref().is_some_and(|s| !cmdline_text_ok(s, 255) || s.starts_with('-')) {
        return Err("Некорректный адрес сервера".into());
    }
    let quick = QuickTarget { world, server };
    install_and_launch_into(app, p.version.clone(), nick, p.fabric, ram_mb, profile, super::pipeline::AuthSource::Account(auth), quick).await
}

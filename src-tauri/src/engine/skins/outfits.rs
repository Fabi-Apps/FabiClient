// Saved wardrobe outfits (looks) per account, stored atomically in the launcher data folder
// next to the local skin library so tray exits or webview storage resets never drop saved looks.
use crate::engine::*;
use serde_json::Value;
use std::collections::BTreeMap;
use std::path::PathBuf;
use std::sync::Mutex;

const MAX_OUTFITS: usize = 12;
const MAX_ACCOUNTS: usize = 32;
const MAX_KEY_LEN: usize = 96;
const MAX_FILE_BYTES: usize = 4 * 1024 * 1024;

static LOCK: Mutex<()> = Mutex::new(());

fn file() -> PathBuf {
    data_dir().join("textures").join("outfits.json")
}

fn account_key(account_id: &str) -> String {
    let clean: String = account_id
        .trim()
        .chars()
        .filter(|c| c.is_ascii_alphanumeric() || matches!(c, '-' | '_' | ':' | '.'))
        .take(MAX_KEY_LEN)
        .collect();
    if clean.is_empty() { "guest".into() } else { clean }
}

fn read_map_at(path: &std::path::Path) -> BTreeMap<String, Value> {
    std::fs::read(path)
        .ok()
        .and_then(|b| serde_json::from_slice::<BTreeMap<String, Value>>(&b).ok())
        .unwrap_or_default()
}

fn load_outfits_at(path: &std::path::Path, account_id: &str) -> Result<Value, String> {
    let key = account_key(account_id);
    // Return Value::Null when the account has never been saved on disk so callers
    // can distinguish "no disk record yet" from "user deleted all looks ([])".
    Ok(read_map_at(path).remove(&key).filter(|v| v.is_array()).unwrap_or(Value::Null))
}

fn save_outfits_at(path: &std::path::Path, account_id: &str, outfits: Value) -> Result<(), String> {
    let Value::Array(mut items) = outfits else {
        return Err("Los looks deben enviarse como lista".into());
    };
    if items.len() > MAX_OUTFITS {
        items.truncate(MAX_OUTFITS);
    }
    let key = account_key(account_id);
    let mut map = read_map_at(path);
    if map.len() >= MAX_ACCOUNTS && !map.contains_key(&key) {
        return Err("Se alcanzó el límite de cuentas con looks guardados".into());
    }
    map.insert(key, Value::Array(items));
    let encoded = serde_json::to_vec(&map).map_err(|e| e.to_string())?;
    if encoded.len() > MAX_FILE_BYTES {
        return Err("Los looks guardados ocupan demasiado espacio".into());
    }
    write_json_atomic(path, &map)
}

pub fn load_outfits(account_id: &str) -> Result<Value, String> {
    let _g = LOCK.lock().unwrap_or_else(|e| e.into_inner());
    load_outfits_at(&file(), account_id)
}

pub fn save_outfits(account_id: &str, outfits: Value) -> Result<(), String> {
    let _g = LOCK.lock().unwrap_or_else(|e| e.into_inner());
    save_outfits_at(&file(), account_id, outfits)
}

#[cfg(test)]
mod tests {
    use super::*;
    use serde_json::json;

    fn temp_file(name: &str) -> PathBuf {
        let dir = std::env::temp_dir().join(format!("fabiclient-outfits-test-{}-{}", std::process::id(), name));
        let _ = std::fs::remove_dir_all(&dir);
        std::fs::create_dir_all(&dir).unwrap();
        dir.join("outfits.json")
    }

    #[test]
    fn absent_account_returns_null_and_empty_save_persists_array() {
        let path = temp_file("empty");
        assert_eq!(load_outfits_at(&path, "acc-1").unwrap(), Value::Null);

        let look = json!({
            "id": "o1",
            "name": "Mira 1",
            "skin": { "url": "https://cdn.example/s.png", "slim": false },
            "cape": "none",
            "cosmetics": [{ "id": "HAT", "slot": "HEAD" }]
        });
        save_outfits_at(&path, "acc-1", json!([look])).unwrap();
        assert_eq!(load_outfits_at(&path, "acc-1").unwrap(), json!([look]));
        assert_eq!(load_outfits_at(&path, "acc-2").unwrap(), Value::Null);

        save_outfits_at(&path, "acc-1", json!([])).unwrap();
        assert_eq!(load_outfits_at(&path, "acc-1").unwrap(), json!([]));
        let _ = std::fs::remove_dir_all(path.parent().unwrap());
    }

    #[test]
    fn truncates_to_max_and_rejects_non_array() {
        let path = temp_file("limits");
        assert!(save_outfits_at(&path, "acc-1", json!({ "not": "array" })).is_err());

        let many: Vec<Value> = (0..(MAX_OUTFITS + 4)).map(|i| json!({ "id": format!("o{i}") })).collect();
        save_outfits_at(&path, "acc-1", Value::Array(many)).unwrap();
        let saved = load_outfits_at(&path, "acc-1").unwrap();
        assert_eq!(saved.as_array().unwrap().len(), MAX_OUTFITS);
        let _ = std::fs::remove_dir_all(path.parent().unwrap());
    }
}

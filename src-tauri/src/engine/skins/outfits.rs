// Saved wardrobe outfits (looks) per account, stored atomically in the launcher data folder
// next to the local skin library so tray exits or webview storage resets never drop saved looks.
use crate::engine::*;
use serde_json::Value;
use std::collections::BTreeMap;
use std::path::PathBuf;
use std::sync::Mutex;

const MAX_OUTFITS: usize = 12;
const MAX_ACCOUNTS: usize = 32;
const MAX_KEY_LEN: usize = 64;
const MAX_FILE_BYTES: usize = 512 * 1024;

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

fn read_map() -> BTreeMap<String, Value> {
    std::fs::read(file())
        .ok()
        .and_then(|b| serde_json::from_slice::<BTreeMap<String, Value>>(&b).ok())
        .unwrap_or_default()
}

pub fn load_outfits(account_id: &str) -> Result<Value, String> {
    let _g = LOCK.lock().unwrap_or_else(|e| e.into_inner());
    let key = account_key(account_id);
    Ok(read_map().remove(&key).filter(|v| v.is_array()).unwrap_or_else(|| Value::Array(vec![])))
}

pub fn save_outfits(account_id: &str, outfits: Value) -> Result<(), String> {
    let Value::Array(mut items) = outfits else {
        return Err("Los looks deben enviarse como lista".into());
    };
    if items.len() > MAX_OUTFITS {
        items.truncate(MAX_OUTFITS);
    }
    let key = account_key(account_id);
    let _g = LOCK.lock().unwrap_or_else(|e| e.into_inner());
    let mut map = read_map();
    if map.len() >= MAX_ACCOUNTS && !map.contains_key(&key) {
        return Err("Se alcanzó el límite de cuentas con looks guardados".into());
    }
    map.insert(key, Value::Array(items));
    let encoded = serde_json::to_vec(&map).map_err(|e| e.to_string())?;
    if encoded.len() > MAX_FILE_BYTES {
        return Err("Los looks guardados ocupan demasiado espacio".into());
    }
    write_json_atomic(&file(), &map)
}

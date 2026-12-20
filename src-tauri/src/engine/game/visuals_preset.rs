// Conjunto de visuales para el mod de FabiClient: el launcher deja `config/fabiclient-preset.json` en la
// carpeta de la build, el mod lo lee una vez al iniciar, aplica el conjunto en el primer fotograma dentro
// de un mundo y borra el archivo. El jugador elige el conjunto en la tarjeta del lobby o en ajustes;
// deshacerlo se hace dentro del juego.
use crate::engine::*;
use std::path::Path;

/// Los conjuntos que el mod conoce. Cualquier otra cosa que llegue por IPC se rechaza.
pub const VISUALS_PRESETS: [&str; 3] = ["pvp189", "crystals", "anarchy"];

pub(crate) const VISUALS_PRESET_FILE: &str = "fabiclient-preset.json";

pub fn write_visuals_preset(profile: &str, preset: &str) -> Result<(), String> {
    let dir = profile_dir(profile);
    // Una build que aún no está en el disco no recibe carpeta nuestra: el archivo quedaría en una carpeta vacía.
    if !dir.is_dir() {
        return Err("Сборка не найдена".into());
    }
    write_preset_in(&dir, preset)
}

fn write_preset_in(dir: &Path, preset: &str) -> Result<(), String> {
    if !VISUALS_PRESETS.contains(&preset) {
        return Err("Неизвестный набор визуалов".into());
    }
    let body = serde_json::to_vec(&serde_json::json!({ "preset": preset })).map_err(|e| e.to_string())?;
    write_bytes_atomic(&dir.join("config").join(VISUALS_PRESET_FILE), &body)
}

#[cfg(test)]
mod tests {
    use super::*;

    fn temp(name: &str) -> std::path::PathBuf {
        let d = std::env::temp_dir().join(format!("fabiclient-visuals-{}-{}", name, std::process::id()));
        let _ = std::fs::remove_dir_all(&d);
        std::fs::create_dir_all(&d).unwrap();
        d
    }

    #[test]
    fn writes_the_agreed_format_into_config() {
        let d = temp("ok");
        for p in VISUALS_PRESETS {
            write_preset_in(&d, p).unwrap();
            let raw = std::fs::read_to_string(d.join("config").join(VISUALS_PRESET_FILE)).unwrap();
            let v: serde_json::Value = serde_json::from_str(&raw).unwrap();
            assert_eq!(v, serde_json::json!({ "preset": p }), "the mod reads exactly {{\"preset\": \"{p}\"}}");
        }
        let _ = std::fs::remove_dir_all(&d);
    }

    #[test]
    fn refuses_values_outside_the_list() {
        let d = temp("bad");
        for p in ["", "PVP189", "pvp189 ", "../x", "crystals\"}", "anarchy,crystals"] {
            assert!(write_preset_in(&d, p).is_err(), "{p:?} must be refused");
        }
        assert!(!d.join("config").join(VISUALS_PRESET_FILE).exists(), "a refused value leaves no file");
        let _ = std::fs::remove_dir_all(&d);
    }
}

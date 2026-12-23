use base64::{engine::general_purpose, Engine as _};
use std::path::PathBuf;
use tokio::fs;

pub async fn sync_pack_icon(path: PathBuf) -> Result<String, String> {
    // Lectura asíncrona del archivo sin bloquear el hilo principal
    let bytes = fs::read(path).await
        .map_err(|e| e.to_string())?;
    
    // Conversión directa a Base64 sin spawn_blocking
    let encoded = general_purpose::STANDARD.encode(bytes);
    
    Ok(format!("data:image/png;base64,{}", encoded))
}

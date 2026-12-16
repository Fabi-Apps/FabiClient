# Integración del launcher FabiClient con el mod (fabianclient-mod)

Este documento define el **contrato** entre el launcher FabiClient (app Tauri) y el mod
Fabric `fabianclient` (paquete `com.fabianclient`). El mod es cliente y no añade mixins:
todo lo que necesita del launcher son **dos archivos de datos y, opcionalmente, un token**.

## 1. Archivos que el launcher escribe antes de arrancar la partida

Directorio base: `<gamedir>/fabianclient/` (el mod lo crea si falta; el launcher debe
crearlos **antes** de lanzar Minecraft para que el arranque ya tenga sesión).

### `fabianclient/fabianclient-bridge.properties`

```properties
launcher=fabiclient
launcher_version=1.2.3
api_base=https://api.tu-dominio.fabiclient   # opcional: base para refresco HTTP del catálogo
token=...                                   # opcional si el token va por entorno
```

El mod lo lee una vez al arrancar (`LauncherBridge.discover`).

### `fabianclient/cosmetics.json` — catálogo de cosméticos

```json
{
  "version": 1,
  "items": [
    { "id": "cape_neon",    "name": "Capa Neón",    "type": "CAPE", "rarity": "epic",      "texture": "https://cdn.tu-dominio/capes/cape_neon.png" },
    { "id": "hat_chef",     "name": "Gorro Chef",   "type": "HAT",  "rarity": "rare",      "texture": "hats/hat_chef.png" },
    { "id": "back_rocket",  "name": "Cohete",       "type": "BACK", "rarity": "legendary", "texture": "back/back_rocket.png" }
  ]
}
```

Reglas:

- `type` ∈ `CAPE | HAT | BACK` (también acepta `HEAD`, `BACKPACK`).
- `rarity` ∈ `common | rare | epic | legendary` (otro valor cuenta como `common`).
- `texture` puede ser:
  - una **URL** `http(s)://...` — el mod la descarga y la cachea en `fabianclient/cache/<id>.png`;
  - una **ruta relativa** dentro de `<gamedir>/fabianclient/cosmetics/` (p. ej. `hats/hat_chef.png`
    → `fabianclient/cosmetics/hats/hat_chef.png`);
  - `demo/...` → texturas de demostración empaquetadas en el propio mod (solo útiles en dev).
- El launcher puede reescribir este archivo **mientras el juego está abierto**: el mod
  detecta el cambio por fecha de modificación cada 5 s y recarga el catálogo.
- El equipamiento que el jugador eligió se guarda en `config/fabianclient.json`
  (`"equipped": {"CAPE": "cape_neon", ...}`); si un ítem desaparece del catálogo, se
  ignora hasta que vuelva.

## 2. Token de sesión (opcional)

Orden de búsqueda (`LauncherBridge`): `token=` del bridge → variable de entorno
`FABIANCLIENT_TOKEN` → propiedad del sistema `fabianclient.token`.

El token hoy solo se usa si el launcher declara `api_base` y activas el refresco HTTP
(`config/fabianclient.json`: `"httpCatalog": true`): petición
`GET {api_base}/v2/catalog/items` con cabecera `Authorization: Bearer <token>`.
Sin `api_base`, el catálogo vive solo en el archivo (recomendado para empezar).

## 3. Puesta en marcha del mod

- Copiar `fabianclient-mod-0.1.0.jar` a `<gamedir>/mods/` (o dejarlo al launcher con su
  gestión de mods). Requiere Fabric Loader ≥ 0.16, Minecraft 1.21.11 y Fabric API.
- Tecla **K** abre el Vestidor (categoría "FabiClient"). Desde el vestidor se equipa o
  quita cada cosmético; el render dibuja capa/placa de sombrero/mochila sobre el jugador.

## 4. Snippet de referencia (Rust, lado Tauri)

```rust
use std::{fs, path::PathBuf};

fn preparar_bridge(game_dir: &PathBuf, token: &str, version: &str, catalogo_json: &str) -> std::io::Result<()> {
    let base = game_dir.join("fabianclient");
    fs::create_dir_all(base.join("cosmetics"))?;
    fs::create_dir_all(base.join("cache"))?;

    fs::write(
        base.join("fabianclient-bridge.properties"),
        format!("launcher=fabiclient\nlauncher_version={version}\n"),
    )?;

    fs::write(base.join("cosmetics.json"), catalogo_json)?;

    // el token se pasa por entorno al proceso de Minecraft
    // (al construir el Command del juego):
    //   .env("FABIANCLIENT_TOKEN", token)
    Ok(())
}
```

## 5. Qué NO hace el mod (por diseño)

- **Sin friends/party/duo/voz-en-canales-sociales**: toda la pila social de Millida se
  quitó del código fuente migrado y no existe en el mod nuevo.
- Sin telemetría a servidores de terceros: el mod no envía nada; solo descarga texturas
  y (opcionalmente) lee el catálogo HTTP que el propio launcher declara.
- Sin mixins: se apoya solo en Fabric API (registro de render layer, keybind, tick).

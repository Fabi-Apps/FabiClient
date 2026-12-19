# FabiClient Mod en el launcher (catálogo CDN)

Cómo está integrado FabiClient Mod en el launcher: catálogo de variantes en
`https://cdn.fabiapps.us.ci/mod/variants.json`, jars en el mismo CDN
(`https://cdn.fabiapps.us.ci/mod/<artifact>`) y respaldo en el release fijo
`mod-latest` de `Fabi-Apps/FabiClient`.

## 1. Qué es FabiClient Mod

Mod distribuido por FabiClient y reconstruido a partir del mod original de
Millida. Conserva el paquete y el mod id heredados `millida` por compatibilidad;
la identidad visible (nombre, autores, descripción, contacto, iconos e idiomas)
se rebrandeó como FabiClient. El
catálogo publica variantes para **Fabric/Quilt, Forge y NeoForge** con sus
rangos de Minecraft; el launcher elige la que encaja con la instancia y coloca
el jar en `mods/` sin tocar el flujo de arranque. Cobertura publicada:
1.8.8–26.4 según los artefactos disponibles (Fabric desde 1.15.2; Forge desde
1.8.8/1.8.9; NeoForge desde 1.20.4).

## 2. Motor (Rust)

**Archivo**: `src-tauri/src/engine/content/fabi.rs`, registrado en
`engine/content/mod.rs`. La webview no ve rutas ni descarga nada por su cuenta.

| Función | Qué hace |
| --- | --- |
| `fabi_status(profile)` | Lee `mods/` de la build (formatos antiguos `fabianclient-mod-<ver>+<mc>.jar` y de catálogo `fabianclient-mod-<variante>-<ver>.jar`, también `.disabled`) y consulta `variants.json` (caché de 30 min en `loader-cache/fabi-mod-variants.json`, con respaldo en el release `mod-latest`). Devuelve versión instalada, variante disponible, URL del jar, sha256, `update` y `reason` si no hay variante. |
| `fabi_install(app, profile, client_version)` | Exige un cargador no vanilla (Fabric/Quilt, Forge o NeoForge) y que la build no esté corriendo. Consulta el catálogo fresco (ignora la caché local y la del CDN, por ser una acción manual), elige la variante que cubre cargador y versión de Minecraft, descarga con `download_checked_progress` (sha256 y tamaño del manifiesto, progreso en la cola de instalaciones, cancelable; si falla el CDN intenta el release `mod-latest`) y solo tras el éxito borra los jars anteriores. |
| `fabi_remove(profile)` | Borra los jars de FabiClient Mod de la build (con la build apagada). |

**Validación**: solo se aceptan nombres `fabianclient-mod-*.jar` sin rutas y
bases en `https://cdn.fabiapps.us.ci/mod` o
`https://github.com/Fabi-Apps/FabiClient/releases/download/mod-latest`; el
sha256 del manifiesto debe ser válido y la descarga lo verifica junto al tamaño.

**Comandos IPC** (`src-tauri/src/commands/content.rs`, registrados en
`generate_handler!` de `lib.rs`): `fabi_status`, `fabi_install` (pasa antes por
`refuse_author_locked`), `fabi_remove`.

**Tests**: `fabi.rs` incluye tests unitarios de nombres instalados, selección de
variante por cargador y rango de Minecraft, URL/sha256 del manifiesto y límites
de descarga.

## 3. Frontend

- **`src/ipc/commands.ts`**: tipo `FabiStatus` y wrappers
  `fabiStatus`/`fabiInstall`/`fabiRemove`.
- **`src/components/FabiCard.tsx`**: tarjeta en la pestaña Contenido de la
  página de build (`bpg-row`): estado, versión, aviso de actualización, botón
  primario Instalar al activar sin jar, interruptor para activar/desactivar y
  motivo cuando no hay variante. No tiene acción de eliminar.
- **`src/modals/InstancePage.tsx`**: monta `FabiCard` (sin la tarjeta de
  Millida) en instancias con cargador no vanilla, fuera de builds gestionadas
  por el servidor o bloqueadas; oculta los jars `fabianclient-mod-*` de la
  lista normal (`src/lib/fabiModGuard.ts`) y bloquea su borrado.
- **`src/i18n/locales/*.json`**: las cadenas nuevas están traducidas en los 20
  idiomas públicos.

## 4. Límites y notas

- El CDN `cdn.fabiapps.us.ci/mod/<archivo>` (ruta `app/mod/[...path]/route.ts`
  de la web) solo reenvía `variants.json` y `fabianclient-mod-*.jar` del release
  `mod-latest` de GitHub, con soporte de `Range`; `proxy.ts` permite el prefijo
  `/mod/` en los hosts de API/CDN.
- La integridad de los jars reconstruidos de FabiClient se garantiza mediante
  sha256 y tamaño exacto sobre HTTPS y hosts fijados. No se usa la firma minisign
  del CDN de origen de Millida: corresponde a los artefactos originales, no a los
  jars reconstruidos con el rebranding.
- Si el catálogo no responde, la tarjeta muestra el estado instalado y el motivo
  en el tooltip, sin ofrecer instalación.

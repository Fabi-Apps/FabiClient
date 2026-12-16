# Integración de Velo Client en FabiClient

Cómo quedó integrado [Velo Client](https://github.com/velo345/velo-client) (cliente Fabric para
Minecraft, distribuido como jar por versión de juego en sus releases de GitHub) en este launcher,
y qué se arregló para que el build vuelva a pasar.

## 1. Errores de build (los que rompían `tauri build`)

Tras eliminar todo lo social, quedaron pantallas muertas que `tsc --noEmit` seguía revisando:

- **Eliminadas** `src/screens/Messages.tsx` y `src/screens/Friends.tsx`: nadie las importaba
  (las pantallas enrutadas son solo las de `src/screens/registry.ts`), y referenciaban
  `setScreen('friends')` / `from === 'chat'`, que ya no existen en `ScreenId`. Esto quita los
  errores `TS2367` (Messages.tsx:70) y `TS2345` (Messages.tsx:194).
- **`src/screens/Plus.tsx`**: se quitó la tarjeta de referidos «За друзей» y su botón
  `setScreen('friends')` (error TS2345 en la línea 635), junto con las constantes
  `REFERRAL`/`REFERRAL_NOTE` y el import `useUi` que quedaban sin uso.

Además se actualizaron tests que quedaron viejos tras la eliminación de social:

- `src/screens/registry.test.ts` esperaba el orden de 14 pantallas (con `rubies` y `friends`);
  ahora refleja las 8 de `PRELOAD_ORDER`.
- `src/components/lobby/promo.test.ts` probaba la API anterior de promo (telegram, invite,
  collection); reescrito contra la API actual de `promo.ts`.
- `src/lib/lobby.test.ts` / `src/components/daily/chestOpenHost.test.ts`: mocks y aserciones
  desactualizados respecto a los módulos actuales (`loadLocalLook`, host de cofres dentro del
  tile del lobby).
- `src/i18n/coverage.test.ts`: se añadieron las cadenas que faltaban en los 20 idiomas públicos
  (rebranding FabiClient + las nuevas de Velo).

Resultado: `tsc --noEmit` + `vite build` pasan, y la suite de tests queda en **4143 pass / 0 fail**.

## 2. Qué es «Velo Client» aquí

Un jar Fabric por versión de Minecraft (`velo-client-1.6.3+26.2.jar`) que se publica en
`github.com/velo345/velo-client/releases`. No cambia el cono de lanzamiento: el jar se mete en
`mods/` de la build y la build arranca como cualquier otra Fabric. Versiones con jar hoy:
1.21.1, 1.21.4, 1.21.10, 1.21.11, 26.1, 26.2, 26.3 y la legacy 1.8.9.

## 3. Motor (Rust)

**Nuevo archivo**: `src-tauri/src/engine/content/velo.rs`, registrado en
`engine/content/mod.rs`. Sigue las mismas reglas del resto del core: la webview no ve rutas ni
descarga nada por su cuenta.

| Función | Qué hace |
| --- | --- |
| `velo_releases()` | Lista de releases desde la API de GitHub, con caché en disco de 1 h (`loader-cache/velo-releases.json`, vía `get_json_fresh`). De cada release quedan solo los jar del cliente (`velo-client-*+*.jar`) servidos desde la página de releases de GitHub; `velo-server.jar`, instaladores y URLs de otros hosts se descartan. |
| `velo_status(profile)` | Lee `mods/` de la build, reconoce el jar instalado (incluido el formato legacy `+mc1.8.9` y el sufijo `.disabled`) y marca `update: true` si un release estable más nuevo trae jar para la misma versión de Minecraft. Si GitHub no responde, el estado se muestra igual, sin la marca. |
| `velo_install(app, profile, client_version)` | Exige Fabric/Quilt/Legacy Fabric y que la build no esté corriendo, elige el release (estable salvo que no exista; versión concreta si el jugador la pidió), descarga con `download_checked_progress` (progreso en la cola de instalaciones habitual, cancelable, con sha256 cuando GitHub lo publica y verificación de tamaño) y solo después de una descarga exitosa borra los jar de Velo anteriores. |
| `velo_remove(profile)` | Borra los jar de Velo de la build (con la build apagada). |

**Comandos IPC** (`src-tauri/src/commands/content.rs`, registrados en `generate_handler!` de
`lib.rs`): `velo_releases`, `velo_status`, `velo_install` (pasa antes por
`refuse_author_locked`, como la instalación de mods), `velo_remove`.

**Tests**: `velo.rs` trae tests unitarios de parseo de nombres, filtrado de assets y elección de
release. La lógica pura se verificó además con un crate independiente y datos reales de la API
(`scripts/velo_logic_check/` del entorno de trabajo): 5/5 tests con cargo real.

## 4. Frontend

- **`src/ipc/commands.ts`**: tipos `VeloJar`/`VeloRelease`/`VeloStatus` y wrappers
  `veloReleases/veloStatus/veloInstall/veloRemove`.
- **`src/components/VeloCard.tsx`** (nuevo): tarjeta en la pestaña «Контент» de la página de
  build, con el mismo diseño que la fila de «Косметика Millida» (`bpg-row`): estado, botón
  «Установить» (o «Обновить» cuando `update: true`), «Удалить», y toast de resultado/ error.
  Aparece solo en builds Fabric/Quilt/Legacy Fabric, fuera de builds guardadas por el servidor o
  con mods bloqueados por el autor, y se oculta mientras se busca o filtra.
- **`src/modals/InstancePage.tsx`**: monta `VeloCard` junto a `MillidaModCard` (arriba de la
  lista de mods y en el estado vacío).
- **`src/i18n/locales/*.json`**: las 29 cadenas nuevas (tarjeta, mensajes del core y las que
  faltaban del rebranding) traducidas en los 20 idiomas públicos.

## 5. Límites y notas

- El jar de Velo pesa entre ~3 MB (1.8.9) y ~55 MB por versión: la descarga usa la misma
  cola de progreso/cancelación que las instalaciones de mods.
- No hay verificación de firma del jar: la integridad queda en sha256 (cuando GitHub lo
  publica en el activo) + tamaño exacto del activo, sobre HTTPS y con host de descarga fijado.
- El cliente es de Velo (GPL-3.0 según su repo); FabiClient no lo redistribuye: lo descarga del
  release oficial del autor en tiempo de instalación.

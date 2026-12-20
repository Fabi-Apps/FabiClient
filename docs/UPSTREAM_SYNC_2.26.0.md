# Sincronización con el commit 2.26.0 de Millida

**Upstream:** [`millida/launcher@210a940`](https://github.com/millida/launcher/commit/210a940860c21e2726278de67befa8a66233bf82) («Release 2.26.0», 26 archivos, +207/−85)
**Destino:** `Fabi-Apps/FabiClient` (fork, versión subida a **2.34.3**)
**Base:** rama `upstream-sync-2.25.0` (el commit upstream va justo después del 2.25.0 ya adaptado)
**Estado:** adaptación aplicada en esta rama; sin subidas remotas.

> Regla de adaptación (la misma de la ronda 2.25.0): los **identificadores legacy** (`millida-mod:` como prefijo de trabajo, el texto ruso como clave i18n, dominios del backend) se conservan porque son parte del contrato con el backend y el catálogo. El **branding visible** del mod de cosméticos sigue siendo «Millida» (es el mismo mod, servido del CDN propio `cdn.fabiapps.us.ci`).

---

## 1. Qué trae el commit upstream

Cambio interno: la **espera del jar en el lanzamiento** deja de ser un número plano de segundos y pasa a guiarse por la **velocidad real de descarga**, con progreso visible en pantalla. Además, la discriminación entre el jar de cosméticos y un mod de catálogo dentro de los trabajos `millida-mod:*`, y el filtrado en telemetría de los rechazos «solo desde la página del autor». Nada nuevo para el jugador salvo el texto de progreso.

---

## 2. Áreas del commit y decisiones de adaptación

| Área del commit | Archivo upstream | Destino en FabiClient | Decisión |
|---|---|---|---|
| Espera del jar guiada por velocidad (`LAUNCH_CEIL` 180 s, `LAUNCH_CEIL_FIRST` 300 s, `STALL_GIVE_UP` 20 s, `SPEED_AFTER` 8 s, `WaitView`, `keep_waiting`, `launch_wait`) | `content/millida_mod.rs` | mismo archivo | **Aplicado** completo. Este fork había simplificado la espera a 12 s planos (`LAUNCH_WAIT`) y había quitado `launch_wait`/`LAUNCH_WAIT_FIRST`; ahora recupera la variante «primera instalación espera más» con los techos nuevos |
| Medidor de progreso por artefacto (`JarMeter`, `progress_of`, `download_checked_progress` con callback) | `content/millida_mod.rs` | mismo archivo | **Aplicado**. `download_checked_progress` ya existía en este fork (`core/http.rs`, firma idéntica: `cancel: Option<&Halt>`, `on: &Progress`), así que la llamada encaja sin tocar `http.rs` |
| Texto de espera con porcentaje (`wait_text`: «Мод Millida · {0}%» / «Мод Millida · подключаемся») en vez de cuenta atrás | `content/millida_mod.rs` + 20 locales | mismos archivos | **Aplicado** (clave rusa como fuente, traducciones de upstream en los 20 idiomas; la clave vieja de cuenta atrás se quitó de los 20) |
| Fin del presupuesto extra por descarga ya activa (`LAUNCH_WAIT_ACTIVE` y el `budget` de `install_job`) | `content/millida_mod.rs` | mismo archivo | **Aplicado**: el medidor cubre ese caso (las descargas de fondo y las del lanzamiento comparten `progress_of`), así que el extra es redundante. `fetch_running` queda `#[allow(dead_code)]` porque upstream lo mantiene vivo vía `prefetch_for_new_builds`, que este fork no tiene |
| `fetch_patiently` reporta bytes del jar entre reintentos | `content/millida_mod.rs` | mismo archivo | **Aplicado** (mismo bucle `PATIENT_ROUNDS`, ahora con callback) |
| Jar obsoleto del mismo nombre NO se borra antes de instalar: si la descarga falla, la buildsigue con el que tenía (`keep_installed`) | `content/millida_mod.rs` (`ensure_millida_mod_with`) | mismo archivo | **Aplicado**. `place_jar` de este fork es idéntico al upstream (copia a `.part` + `rename`, sobreescribe), así que el jar nuevo cae encima sin borrado previo |
| `installTarget`: `millida-mod:<build>:<slug>` es mod de catálogo (profile = primera parte), `millida-mod:<build>` sigue siendo el jar | `lib/errorReport.ts` + `errorReport.test.ts` | mismos archivos | **Aplicado** (+ 2 tests nuevos) |
| `installWhere`: el mod de catálogo cuenta como `content_install`, el jar como `millida_mod_install` | `state/installs.ts` | mismo archivo | **Aplicado** (`key.split(':').length <= 2`) |
| `trackInstallFailure` exportado + filtro de rechazos «autor solo desde su página» (`isAuthorOnly`) | `state/installs.ts` + `components/catalog/authorPage.ts` | `installs.ts` | **Aplicado con desvío**: este fork no tiene `authorPage.ts` (sin páginas de autor), así que el patrón `AUTHOR_ONLY` y el helper viven en `installs.ts` con el mismo regex y comentario. Si el backend propio nunca emite ese texto, el filtro es un no-op inofensivo |
| Versión | `package.json`, `tauri.conf.json` → 2.26.0 upstream | mismos archivos | **FabiClient 2.34.2 → 2.34.3** (numeración propia del fork; `Cargo.toml` se queda en `2.0.0`, igual que en bumpers anteriores) |

---

## 3. Notas de comportamiento

* **El lanzamiento ya no se rinde a los 12 s**: espera hasta 180 s (300 s si la build no tenía jar nuestro) mientras los bytes lleguen a una velocidad que termine a tiempo, o mientras un byte se mueva al menos cada 20 s. Una línea muerta entrega el control al juego con el jar anterior y la descarga sigue en segundo plano (`FETCH_LATER`).
* **El texto en pantalla** pasa de «запустим с ним через N с» (cuenta atrás) a «Мод Millida · N%» con el porcentaje real medido; sin total conocido, «Мод Millida · подключаемся».
* **Jar con contenido distinto bajo el mismo nombre** (re-publicación): ya no se borra antes de bajar el nuevo; si la descarga falla, la build arranca con el que tenía en vez de quedarse sin mod.
* La telemetría de fallos de instalación deja de contar los rechazos «автор раздаёт только со своей страницы» como fallos.

---

## 4. Verificación hecha en esta rama

* `tsc --noEmit` del frontend: sin errores.
* `bun test` de los módulos tocados (`errorReport`): verde (los 2 tests nuevos incluidos).
* Los 20 JSON de locales re-parseados: válidos, con la clave vieja ausente y las dos nuevas presentes.
* Balance estructural del archivo Rust tocado (llaves/paréntesis con máquina de estados sobre strings y comentarios): sin desviaciones.
* Compilación y `cargo test` de Rust: pendientes de un entorno con `cargo` (no disponible en el sandbox de trabajo).

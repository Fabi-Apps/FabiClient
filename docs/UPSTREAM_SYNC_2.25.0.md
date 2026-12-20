# Plan de sincronización con el commit 2.25.0 de Millida

**Upstream:** [`millida/launcher@1583c30`](https://github.com/millida/launcher/commit/1583c300f8a4b80c19f60c9bcdef07fdea38a772) («Release 2.25.0», 107 archivos, +3222/−559)
**Destino:** `Fabi-Apps/FabiClient` (fork en versión 2.34.2 con rebranding parcial)
**Estado:** adaptación aplicada en esta rama; los ítems «Pendiente» quedan planificados aquí.

> Regla de adaptación usada: los **identificadores legacy** (`millida.rs`, `millida_api`, `MILLIDA_MS_CLIENT_ID`, `millida-settings.json`, `net.millida.launcher`, ids `millida:` del catálogo, dominios del backend) se conservan porque son parte del contrato con el backend original. Los **nombres nuevos** (archivos de servicio en carpetas de perfil, marcadores NBT, sufijo de traslado) se renombran a `fabiclient-` **con lectura compat del nombre legado**, para no romper instalaciones existentes.

---

## 1. Resumen del commit upstream y decisiones de adaptación

FabiClient partió de una base anterior de Millida y añadió su propio mod (`fabi.rs`, `fabi_bridge.rs`, CDN propio `cdn.fabiapps.us.ci`). Esto cambia el destino de varias piezas del commit:

| Área del commit | Archivo upstream | Destino en FabiClient | Decisión |
|---|---|---|---|
| Espera de red al arrancar sin internet | `accounts/millida.rs` | mismo archivo | **Aplicado** (adaptado a la estructura sin `api_hosts::alternates` de este fork) |
| Fijar variante del mod antes de refrescar catálogo | `content/millida_mod.rs` | `millida_mod.rs` + `fabi.rs` | **Aplicado** a `millida_mod.rs`; `fabi.rs` **no lo necesita** (ya instala desde una única instantánea del manifiesto) |
| Preferencia de archivos nativos sobre puenteados | `content/versions.rs` | mismo archivo | **Aplicado** (con `fits_build(..., &[])` como comprobación nativa) |
| Pistas DNS por sistema (`DNS_HINT`, `name_not_found`) | `core/http.rs` | mismo archivo | **Aplicado** (dominio propio ya cubierto por `fabiapps.us.ci`) |
| Certificados nativos + DoH desacoplado | `core/doh.rs` | mismo archivo | **Aplicado** + sonda de alcance corregida: `api.millida.net` → `api.fabiapps.us.ci` |
| Rechazo de traslados de carpeta anidados | `core/paths.rs` | mismo archivo | **Aplicado** (sufijo nuevo `.fabiclient-moving`, legado reconocido) |
| `MissingMinecraft` + classTweaker de otro namespace | `game/crashcause.rs` | mismo archivo | **Aplicado** |
| Reparar el cliente en vez de los mods | `game/crashfix.rs`, `game/launch.rs` | mismos archivos | **Aplicado** (`named_by_loader` no existe en esta base; no aplica) |
| Veredicto OOM solo con palabras propias de la JVM | `game/launch.rs` | mismo archivo | **Aplicado** |
| Cuarentena del mod restaurada tras crash de lista de servidores | `game/launch.rs`, `pipeline/mod.rs` | mismos archivos | **Aplicado** |
| Visuales (`write_visuals_preset`) | `game/visuals_preset.rs` + frontend | nuevo módulo + frontend | **Aplicado** (archivo del mod: `config/fabiclient-preset.json`); el interruptor general `VISUALS_PRESET_ON` queda en `false`, igual que upstream, hasta que el mod soporte la lectura |
| Fijación de servidores con marca propia + expiración | `game/serversdat.rs`, `game/worlds.rs` | mismos archivos | **Aplicado** (marcadores NBT `fabiclientPinName/AutoName/PinAddress`, con el legado `millida*` reconocido) |
| Lista de servidores protegida de escrituras corruptas | `game/worlds.rs` | mismo archivo | **Aplicado** + renombrado a `fabiclient-servers.json` con lectura del legado |
| Servidores fijados conservados en actualizaciones | `game/pack_keep.rs` | mismo archivo | **Aplicado** |
| ASM modular de Legacy Fabric | `game/pipeline/plan.rs` | mismo archivo | **Aplicado** (+ test propio) |
| Drippy fuera del hilo principal en macOS | `game/early_window.rs` | mismo archivo | **Aplicado** |
| Carpeta de clips informa fallos del abridor | `rewind/mod.rs`, `core/external.rs` | mismos archivos | **Aplicado** |
| `dead_address` estable en CI | `core/api_hosts.rs` | **no existe en este fork** | No aplica |
| Botón «Volver» de cuenta Millida | `state/accounts.ts`, `AccountMenu.tsx` | mismos archivos | **Aplicado** (adaptado a la condición extra de lista vacía de este fork) |
| Conmutador de chat de voz | `lib/voiceMods.ts`, `components/VoiceChatRow.tsx`, `InstancePage.tsx` | nuevos + mismo modal | **Aplicado** (componente portado de upstream) |
| Ventana de visuales | `lib/visualsPreset.ts`, `components/VisualsPicker.tsx`, `styles/pixel/visuals.css` | nuevos | **Aplicado** |
| Rangos Maven legibles + rango roto de Forge | `lib/modProblemsPlan.ts` | mismo archivo | **Aplicado** (+ tests) |
| Modo ligero durante partida | `deviceTier.ts`, `liteMode.ts`, `festiveSnow.ts` | mismos archivos | **Aplicado** |
| Tejidos de partículas acotados al fotograma | `cosmeticParticles.ts` | mismo archivo | **Aplicado** (+ test) |
| Tipos `caseOnly`/`caseCode` de tienda | `gameProfile.ts` | mismo archivo | **Aplicado** (solo interfaz; la lógica de tienda upstream usa un servicio que este fork no consume) |
| Lista de tipos de arreglo del núcleo | `crashFixKinds.ts` + `milliDoctor.ts` | nuevos + mismo archivo | **Aplicado** (verificado contra los brazos de `apply_step` de este fork) |
| Copia de log con informe de fallo | `crashSupport.ts` | mismo archivo | Pendiente (la ventana de crash de este fork difiere; se portará junto con `CrashModal`) |
| Texto del sospechoso hoja | `crashCulprit.ts` | **no existe en este fork** | No aplica; equivalente pendiente en `crashWhy.ts` |
| Fondos de tienda, rubíes→fragmentos, tareas TG | `sheetTones.ts`, `taskRules.ts`, `rubies.ts`, `inviteGifts.ts`, `referrals.ts`, `demo.ts` | servicio de tienda propio distinto | Pendiente de decisión de producto (ver §4) |
| Música: alternativa blob y Web Audio | `state/music.ts` | mismo archivo, contexto distinto (sin `MUSIC_SRC`/`audioHub` compartidos) | Pendiente (ver §4) |
| Logo de la pantalla de acceso | `Login.tsx`, `brand-lockup.css`, `BrandLogo` | marca propia de FabiClient | No aplica tal cual; decidir logo propio |
| Estilos de rejilla (1160 px, paneles de tienda, etc.) | `lobby.css`, `rail.css`, `retention.css`, `milli.css`, `milli-pack.css`, `shop2.css`, `streak.css`, `shop-tasks.css`, `05-media.css` | mismos archivos | **Aplicado** el mínimo necesario para los visuales (`lobby.css`, `12-pixel.css`); el resto en §4 |
| Localizaciones | 20 archivos `src/i18n/locales/*.json` | mismos archivos | **Aplicado** (claves nuevas + renombrado de la clave del modpack del servidor en los 20 idiomas) |

---

## 2. Tareas 1a–1d solicitadas

### 1a — `SocialStubs.java` (constructor `NoSuchMethodError`) — **Aplicado**

El archivo real tenía tres defectos, dos de ellos distintos de lo descrito en el análisis original:

1. El constructor del stub llamaba al `<init>` del super con la **firma del propio constructor del stub** (`sigOf(args)`): cuando la firma del super no coincidía, el enlace moría con `NoSuchMethodError`.
2. La ruta «super desconocido» emitía `Object.<init>()V` **sin apilar el receptor** (`ALOAD 0`): el bytecode no verificaba (`VerifyError`).
3. El `findSuperCtor` propuesto usaba `m.desc.argTypes()`, que no existe en ASM (el `desc` de `MethodNode` es un `String`).

Corrección aplicada:

* `findSuperCtor(superName, args)` real, con la API de ASM: `Object`/super ausente → `()V`; `java/lang/Enum` → `(Ljava/lang/String;I)V` (los stubs de enum conservan esa firma); super de `origin.jar` → el `<init>` con la **misma aridad**, si no el primero disponible, si no `()V`.
* `emitDefaultBody` apila siempre el receptor y emite los valores por defecto **de la firma encontrada**, no de la del stub.

### 1b — Renombrar `millida-*` → `fabiclient-*` bajo carpetas de perfil — **Aplicado**

Alcance según la tabla indicada (`profiles/**` y `src/lib/**`), con compatibilidad de lectura del nombre legado:

| Punto | Antes | Ahora |
|---|---|---|
| `profiles/export.rs` (2 sitios) | omite `millida-*` | omite `fabiclient-*` y también el legado `millida-*` |
| `profiles/export.rs` | `AUTHOR_META_FILE = "millida.json"` | `"fabiclient.json"` + `AUTHOR_META_FILE_LEGACY` leído en `read_author_meta` |
| `profiles/templates.rs` | `starts_with("millida:")` | `fabiclient:` **o** `millida:` (los ids del backend siguen llegando como `millida:`) |
| `profiles/files.rs` | segmento `millida-` | `fabiclient-` o `millida-` (tests actualizados) |
| `game/worlds.rs` | `millida-servers.json` | `fabiclient-servers.json`, con lectura del legado |
| `game/pack_keep.rs` | conservaba `millida-servers.json` | conserva ambos nombres |
| `game/serversdat.rs` | marcadores `millidaPinName/AutoName/PinAddress` | escribe `fabiclient*`, reconoce ambos (test de compatibilidad incluido) |
| `core/paths.rs` | `.millida-moving` | `.fabiclient-moving`, legado reconocido |
| `src/lib` | `millidaCatalog.ts`(+2), `millidaModGuard.ts`(+1) | `fabiclient_millidaCatalog.ts`, `fabiclient_millidaModGuard.ts` con todos los importers actualizados |

**Pendiente** (fuera del alcance de la tabla, con la misma estrategia de compatibilidad): `millida-settings.json` (8 referencias), `millida-local-meta.json`, `millida-deps-miss.json`, `millida-patch-scan.json`, carpeta `millida/` del mod (quarantine, local, launch-state) y `servers.dat.millida-recovered`. No se renombran: esquema de deep links `millida://` (registro del sistema) y `VAULT_SALT` (cambia el cifrado de secretos guardados).

### 1c — `sync_fabi_bridge` — **Verificado y mejorado**

* La llamada ya existía e integrada: `pipeline/mod.rs:801` → `sync_fabi_bridge(&profile)` **antes** de `start_game` (línea 828+). Requisitos: `fabianclient-mod-*.jar` en `mods/` y PNG en `<instancia>/fabianclient/cosmetics/` (`fabi_bridge.rs` sale temprano sin el jar; no requiere cuenta Millida).
* Añadido un aviso visible por IPC (`emit_main(&app, "cosmetics-sync", &profile)`) justo después de la sincronización.

### 1d — `ARCHITECTURE.md` y `ARCHITECTURE.es.md` — **Aplicado**

* «upstream Millida integration» / «del Millida Launcher upstream» / «mod Millida upstream» → «upstream launcher» / «launcher upstream» / «mod upstream» en ambos idiomas.
* Se conservan deliberadamente (identificadores legacy con nota explicativa en el propio documento): `millida.rs`, `millida_api`, `MILLIDA_MS_CLIENT_ID`, `millida-settings.json`, `net.millida.launcher`.

---

## 3. Cuenta Millida («no cuenta Millida activa»)

Comportamiento **por diseño** de este fork, confirmado en el código:

* `state/accounts.ts` → `getMillidaAccount()` devuelve `null` siempre; las filas de tipo `millida`/`tg` se descartan al hidratar (`dropLegacyFabi`).
* `lib/api.ts` → `hasMillidaAccount()` constante `false`; el comentario del upstream lo dice textualmente: ninguna llamada puede tratar una sesión Fabi heredada como cuenta iniciada.
* Por eso `millidaSkinsActive()` es falso y `applyCosmetics()` no envía a `/cosmetics/wardrobe`; la ruta local+Supabase (`syncLookToStore`, `/cosmetics/worn|owned|equipped`, `/launcher/wardrobe`) no necesita sesión Millida.
* Para que el mod muestre cosméticos **dentro del juego** no hace falta cuenta: hace falta el jar `fabianclient-mod-*.jar` en `mods/` y los PNG en `<instancia>/fabiclient/cosmetics/`… (carpeta efectiva que escribe `fabi_bridge.rs`), y que el arranque pase por `sync_fabi_bridge` (garantizado en `pipeline/mod.rs`).
* El nuevo botón «Salir de la cuenta Millida» del menú de cuentas (commit upstream) cubre el caso raro de una sesión heredada viva sin fila borrable: `needsMillidaExit(list, hasMillidaSession())`.

---

## 4. Trabajo pendiente planificado (orden sugerido)

1. **Renombrado de archivos de servicio restantes** (§1b pendiente) con lectura del nombre legado: `millida-settings.json` → `fabiclient-settings.json`, `millida-local-meta.json`, `millida-deps-miss.json`, `millida-patch-scan.json`, carpeta `millida/` del mod y `servers.dat.millida-recovered`.
2. **Tienda/moneda** (`rubies.ts`, `inviteGifts.ts`, `taskRules.ts`, `sheetTones.ts`, `demo.ts`): el commit introduce `shards` y recompensas-objeto del servicio upstream. Decidir si el servicio de FabiClient adopta ese contrato antes de portarlo.
3. **Música** (`state/music.ts`): el fallback blob + Web Audio depende de `MUSIC_SRC` (`lib/festiveMusic`) y `sharedAudio` (`lib/audioHub`), que en este fork no están cableados igual. Portar junto con la pista de temporada de este fork.
4. **Ventana de crash** (`crashSupport.ts::copyLaunchLogLink`, texto del culpable hoja): alinearlo cuando `crashWhy.ts`/`CrashModal.tsx` se sincronicen con upstream.
5. **Estilos de rejilla** (1160 px, «Para modders», chat sin scroll lateral, panel de compra): aplicar los parches CSS de upstream sobre este fork (son parches independientes y de bajo riesgo).
6. **Marca**: pantalla de acceso con `BrandLogo` propio (upstream usó `millida-logo.svg`); decidir el logo de FabiClient y añadir `brand-lockup.css` adaptado.
7. **Activar visuales** (`VISUALS_PRESET_ON = false` en `lib/visualsPreset.ts`): encenderlo cuando el mod FabiClient publique soporte de lectura de `config/fabiclient-preset.json`.
8. **CI**: `cargo test` (los tests nuevos de Rust: servidores, traslados, visuales, crash) y la suite `bun test` completa en un runner con dependencias.

---

## 5. Verificación hecha en esta rama

* `tsc --noEmit` del frontend: sin errores.
* `bun test` de los módulos tocados (`crashFixKinds`, `accountsCore`, `modProblemsPlan`, `cosmeticParticles`, `fabiclient_millidaCatalog`, `fabiclient_millidaModGuard`): 106/107 en verde; el único fallo (`convertFileSrc` en el mock cruzado de `ipc/commands`) **ya existe en HEAD** sin estos cambios (verificado en un worktree limpio).
* Balance estructural de los 25 archivos Rust modificados (parser con máquina de estados sobre strings/comentarios): sin desviaciones frente a HEAD.
* Compilación completa de Rust: pendiente de un entorno con `cargo` (no disponible en el sandbox de trabajo).

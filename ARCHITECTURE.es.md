# Arquitectura de FabiClient

[English version: ARCHITECTURE.md](ARCHITECTURE.md)

Documento para quienes planean modificar el código. FabiClient es un fork independiente derivado del Millida Launcher upstream; aquí se describe el estado actual del repositorio FabiClient: capas, límites entre ellas, reglas de seguridad, proceso de inicio del juego y pasos para añadir un comando IPC.

## Tres capas

```
src/**                     React 19 + TypeScript, webview. Solo presentación y entrada.
   |  invoke(cmd, args)  ^  eventos de ventana
   v                     |
src-tauri/src/lib.rs       registro de ~135 comandos IPC, plugins e inicio de la aplicación
src-tauri/src/commands/**  wrappers finos: analizan argumentos y llaman al motor
   |
   v
src-tauri/src/engine/**    motor: red, archivos, instalación, inicio y cuentas
src-tauri/src/secrets.rs   almacén de tokens (no se expone a la webview)
```

Regla de separación: la webview no conoce secretos ni accede directamente a las rutas del sistema de archivos. Todo lo que necesite disco, procesos o tokens es una tarea de un comando del núcleo. El frontend trabaja con nombres de perfiles, identificadores de cuenta y claves de tareas.

Archivos de nivel superior del núcleo:

- [src-tauri/src/main.rs](src-tauri/src/main.rs): punto de entrada, llama a `run()`.
- [src-tauri/src/lib.rs](src-tauri/src/lib.rs): composición de la aplicación Tauri: plugins (single-instance, deep-link, updater, process, clipboard), hook de pánico, restricción del ámbito del protocolo `asset:` (`allow_assets`), bandeja del sistema y registro de comandos en `generate_handler!`.
- [src-tauri/src/tray.rs](src-tauri/src/tray.rs): icono de la bandeja y visualización de la ventana.
- [src-tauri/src/discord.rs](src-tauri/src/discord.rs): Rich Presence mediante IPC local de Discord; los errores no son fatales y se reintentan como máximo una vez cada 30 segundos.
- [src-tauri/src/secrets.rs](src-tauri/src/secrets.rs): almacenamiento local de secretos.

## Mapa del motor

### core — [src-tauri/src/engine/core](src-tauri/src/engine/core)

| Módulo | Función |
| --- | --- |
| [http.rs](src-tauri/src/engine/core/http.rs) | Único `reqwest::Client` (se crea una sola vez, con las raíces TLS del sistema y webpki como alternativa), reintentos, descargas con verificación de sha1/sha256/sha512 y tamaño, y reanudación de descargas |
| [jobs.rs](src-tauri/src/engine/core/jobs.rs) | Registro de instalaciones en curso por clave: cancelación, progreso y prevención de instalaciones duplicadas |
| [paths.rs](src-tauri/src/engine/core/paths.rs) | `data_dir()` y `game_root()`, traslado de la carpeta del juego, escritura atómica de JSON, tamaño y limpieza de caché, detección de Flatpak |
| [archive.rs](src-tauri/src/engine/core/archive.rs) | Extracción ZIP mediante rutas verificadas |
| [safepath.rs](src-tauri/src/engine/core/safepath.rs) | `safe_join`, `safe_child`, `safe_file_name`: único punto de validación de rutas no confiables |
| [crash.rs](src-tauri/src/engine/core/crash.rs) | Hook de pánico y registro de cierres inesperados del propio launcher |
| [dedup.rs](src-tauri/src/engine/core/dedup.rs) | Almacén compartido de archivos entre instancias: `objects/<xx>/<sha1>`, enlaces duros en lugar de copias, instalación sin volver a descargar archivos conocidos y recolección de basura |
| [proc.rs](src-tauri/src/engine/core/proc.rs) | Inicio de procesos secundarios sin ventana de consola emergente en Windows |
| [selfupdate.rs](src-tauri/src/engine/core/selfupdate.rs) | Canal de actualización alternativo: análisis propio del manifiesto y verificación de firma minisign con la misma clave que el plugin |
| [selfheal.rs](src-tauri/src/engine/core/selfheal.rs) | Si la webview no indica que está lista, instala una versión más reciente si existe; si no, en Windows reinicia la ventana con un perfil limpio de WebView2 y luego sin GPU (`webview_health.rs`); finalmente solicita un archivo de diagnóstico |

### game — [src-tauri/src/engine/game](src-tauri/src/engine/game)

`mcmeta.rs`: manifiesto de versiones de Mojang y análisis de `version.json`.
`install.rs`: descarga del cliente, bibliotecas y recursos (en paralelo y con comprobación de hashes), instalación de Fabric, Quilt, Forge y NeoForge, y creación del classpath.
`java.rs`: selección de la versión principal de Java, descarga de Eclipse Temurin mediante la API de Adoptium, comprobación de integridad del JRE (`jvm.cfg`), ruta propia a Java y JDK de la extensión SDK dentro de Flatpak.
`launch.rs`: creación de argumentos, inicio de JVM, lectura de registros, seguimiento de juegos activos, detención y detección de fallos.
`worlds.rs`, `serversdat.rs`: mundos, lista de servidores del juego y Quick Play.
`nbt.rs`: NBT con round-trip completo; se usa para leer y reescribir `level.dat`.
`worldmgr.rs`: gestor de mundos: ficha obtenida de `level.dat` (modo, dificultad, versión, semilla, icono y tamaño), renombrado, copia, exportación e importación ZIP, y restauración de una copia de seguridad como mundo separado.
`tuning.rs`: selección automática de memoria y perfil GC según el equipo y la cantidad de mods (`GC_FLAGS` es la fuente común del modo automático y «FPS Boost»).
`crashfix.rs`: convierte el análisis de un fallo en acciones: desactivar el mod indicado por el cargador, aumentar memoria o instalar la versión correcta de Java; `apply_crash_fix` ejecuta exactamente una acción.
`ping.rs`: ping de servidor mediante el protocolo de Minecraft.
`playtime.rs`: estadísticas de tiempo de juego.

### content — [src-tauri/src/engine/content](src-tauri/src/engine/content)

`modrinth.rs`: búsqueda e instalación de proyectos; el tipo de contenido determina la carpeta (`mods`, `resourcepacks`, `shaderpacks`, `datapacks`, `saves`).
`curseforge.rs`: lo mismo para CurseForge; las solicitudes pasan por el proxy del backend (la clave API permanece en el servidor); si no está disponible, se usa un espejo público.
`localmeta.rs`, `scan.rs`: reconocimiento de los archivos que ya hay en la carpeta: primero se busca el sha1 en Modrinth y después se identifican los restantes mediante la huella de CurseForge (`fingerprint.rs`, MurmurHash2 sin bytes de espacio en blanco; CurseForge no busca archivos únicamente por hash). También se analizan metadatos; los JAR aportan relaciones del mod (`mod_id`, `provides`, `requires`, `breaks`), por lo que también se conocen las dependencias de archivos que no están en los catálogos.
`deps.rs`: resolver común de dependencias para ambos catálogos: `dep_plan` prepara una vista previa de la instalación (dependencias que se añadirán, opcionales y conflictos); `install_required` instala transitivamente las dependencias obligatorias; `audit_deps` revisa una instancia existente. Instalación y vista previa utilizan el mismo código y no pueden divergir.
`updates.rs`: comprobación y aplicación de actualizaciones de contenido.

### profiles — [src-tauri/src/engine/profiles](src-tauri/src/engine/profiles)

`store.rs`: `profiles.json`, creación, renombrado, duplicación y eliminación.
`mods.rs`, `groups.rs`, `covers.rs`: contenido de la instancia, grupos y portadas.
`imports.rs`: detección de instalaciones de otros launchers (Prism, MultiMC, ATLauncher, GDLauncher, CurseForge, Modrinth App y `.minecraft` estándar) e importación de instancias.
`packfile.rs`: importación de archivos de instancia (`.mrpack`, archivos de CurseForge).
`export.rs`: exportación de una instancia a `.mrpack`.
`backups.rs`: copia de seguridad de mundos en ZIP.
`screenshots.rs`: galería de capturas: lista con tamaños y fechas, eliminación, guardado mediante diálogo y publicación mediante `/launcher/screenshots`.
`share.rs`: descripción de instancia (`PackManifest`: solo archivos de Modrinth/CurseForge con sus hashes), publicación mediante código corto, vista previa e instalación de una instancia compartida. Las direcciones de archivos solo se aceptan desde hosts de catálogos; `install_manifest` es la única ruta de instalación, tanto desde código como desde la nube.
`logs.rs`, `sharelog.rs`: lectura y carga de registros.

### accounts — [src-tauri/src/engine/accounts](src-tauri/src/engine/accounts)

`microsoft.rs`: flujo de dispositivo de Microsoft y secuencia Xbox Live → XSTS → Minecraft Services → perfil. El `client_id` se obtiene de `option_env!("MILLIDA_MS_CLIENT_ID")` (nombre de variable heredado que se conserva por compatibilidad); si no existe, se utiliza un valor de respaldo integrado.
`millida.rs`: módulo de nombre heredado que hace de proxy a la API de FabiClient en `api.fabiapps.us.ci/v2` (`millida_api` también es un nombre IPC heredado); se verifican la ruta y el método, y el núcleo añade el token de cuenta de FabiClient.
`session.rs`: vincula la sesión al identificador de cuenta: claves del almacén `acc:<id>` (token de Minecraft) y `msr:<id>` (token de actualización), actualización e invalidación. `session_presence` es el único dato de los secretos que conoce el frontend: si existen o no.

### skins — [src-tauri/src/engine/skins](src-tauri/src/engine/skins)

`mojang.rs`: perfil, carga de skins y cambio de capa mediante Minecraft Services.
`library.rs`: biblioteca local de skins y capas.
`authlib.rs`: instalación de authlib-injector para iniciar sesión en un servidor Yggdrasil propio.
`csl.rs`: CustomSkinLoader para instancias con mods. Se instala una sola vez y únicamente en una instancia que no tenga su propio mod de skins; una copia desactivada o eliminada no se instala de nuevo. El selector está en los ajustes de la instancia.
`heads.rs`: renderizado y caché de avatares de cabeza.

### FPS Boost — [src-tauri/src/engine/game/fpsboost.rs](src-tauri/src/engine/game/fpsboost.rs)

Modo por instancia: instala mods de rendimiento para el cargador correspondiente (Sodium/Embeddium, entre otros), activa un perfil GC para la JVM y reduce los ajustes gráficos más exigentes en `options.txt`. Todo lo que modifica se registra en `millida-settings.json` (nombre de archivo heredado, `fpsBoostMods`, `fpsBoostVideo`), así que al desactivarlo solo quita sus propios mods y restaura exactamente los valores anteriores.

### cloud — [src-tauri/src/engine/cloud.rs](src-tauri/src/engine/cloud.rs)

El motor de sincronización en la nube (`cloud.rs`) se hereda de la integración upstream de Millida. Este repositorio no documenta ni configura un servicio de sincronización en la nube de FabiClient, por lo que la carga y restauración de perfiles no está disponible como función compatible de FabiClient; no dependas del servicio upstream. `cloud_pull` es un comando heredado del motor, no una garantía de que exista un endpoint de FabiClient.

### media — [src-tauri/src/engine/media](src-tauri/src/engine/media)

Música, sonidos de interfaz y fondos: descarga, conversión a Ogg (WKWebView no lo reproduce en macOS) y selección de archivos por parte del usuario.

## Frontend

- No hay router. La pantalla se cambia mediante la clase `on` de `<section class="screen">`; la pantalla activa se guarda en `useUi().screen` ([src/state/ui.ts](src/state/ui.ts), `ScreenId`). Los componentes de pantalla se cargan de forma diferida y se precargan después del inicio: [src/screens/registry.ts](src/screens/registry.ts).
- El estado usa zustand, con un store por área: cuentas, perfiles, mods, instalaciones, amigos, juego, fondos, servidores e interfaz ([src/state](src/state)).
- CSS en archivos normales, sin preprocesadores ni bibliotecas de interfaz; se importan en [src/main.tsx](src/main.tsx) estrictamente en el orden `01-base` → `05-media`. No se debe cambiar: la cascada depende de ese orden.
- [src/ipc/tauri.ts](src/ipc/tauri.ts): puente a Tauri. La API se importa de los paquetes y no de `window.__TAURI__`; la variable global está desactivada (`withGlobalTauri: false`) para que un XSS no obtenga acceso a IPC. `hasTauri()` distingue la aplicación del navegador; sin el núcleo, las pantallas muestran marcadores de posición.
- [src/ipc/commands.ts](src/ipc/commands.ts): wrappers tipados de `invoke`, uno por comando.
- [src/ipc/events.ts](src/ipc/events.ts): suscripciones a eventos del núcleo: `launch-progress`, `launch-warning`, `install-progress`, `game-exit`, `game-log`, `host-console`, `tray-exit`, entre otros.
- [src/lib](src/lib): utilidades: `api.ts` (HTTP al backend), `secure.ts` (indica si hay sesiones, sin sus valores), `launch.ts`, `install.ts`, `updater.ts`, `markdown.tsx`, `mine3d.ts` (carga diferida del motor de vista previa 3D de skins desde `src/vendor/mine3d`) y `skinBody.ts` (renderizado fuera de pantalla de tarjetas).
- `localStorage` contiene solo ajustes del usuario con el prefijo `m-` (tema, color de énfasis, fondos, sonido, memoria por instancia y lista de cuentas sin tokens). Las claves y los formatos son compatibles con versiones anteriores; no deben renombrarse sin una migración.

## Llamadas

La voz y la pantalla se transmiten directamente entre launchers mediante WebRTC. El servidor solo sabe quién habla con quién: retransmite sobres de señalización, mantiene la lista de participantes de las salas de voz y concede accesos horarios al relay (`friends/calls` y `friends/rooms` en trade-api). No hay servidor multimedia propio: las llamadas grupales forman una malla, cada participante envía voz a los demás. Esto es viable para la voz del grupo (hasta diez personas: nueve flujos Opus ≈ 360 kbit/s salientes), pero la pantalla se envía por separado a cada espectador y no se comprime por debajo de una tasa de bits legible. Por eso el límite de ancho de banda se divide entre espectadores, la pantalla solo está disponible con un máximo de cinco participantes y se desactiva por completo cuando la conexión usa un relay.

- [src/state/call.ts](src/state/call.ts): estado de la llamada y secuencia de acciones: llamar, responder, entrar a voz grupal, desconectar, silenciar, bloquear el sonido y compartir pantalla. En llamadas directas, el rol (quien llama o responde) determina quién inicia la renegociación; en grupos se usa el orden de los identificadores. Ninguno cambia al reconstruir la conexión tras una interrupción.
- [src/lib/call/session.ts](src/lib/call/session.ts): llamada como conjunto de conexiones. Una llamada directa es un caso particular con un solo interlocutor: ambos modos comparten el mismo código para que el silencio y la pantalla se comporten igual.
- Grupos: la sala siempre está abierta; se entra, no se llama. El servidor calcula la lista de participantes y la distribuye en el sobre `roster`; el launcher envía una señal cada 15 segundos para que un reinicio de la API no pierda la lista.
- [src/lib/call/peer.ts](src/lib/call/peer.ts): `RTCPeerConnection`, pistas, canal de estado (silencio y pantalla se transmiten por este canal, no por el servidor) y calidad de conexión.
- [src/lib/call/signal.ts](src/lib/call/signal.ts): recepción de sobres. La solicitud permanece en el servidor hasta que se produce un evento, así la llamada suena inmediatamente y el launcher inactivo no consulta la API continuamente.
- [src/lib/call/mic-worklet.ts](src/lib/call/mic-worklet.ts): reducción de ruido. La calcula `micGateStep`, que también se inserta como texto en el código fuente del procesador: una sola implementación, comprobable con una prueba normal ([gate.test.ts](src/lib/call/gate.test.ts)). El procesador se conecta mediante `blob:`; un archivo propio exigiría ampliar `script-src`, fijado por una prueba del núcleo. Por la misma razón no se usa reducción de ruido en WebAssembly: requiere `wasm-unsafe-eval`.
- Compartir pantalla usa `getDisplayMedia` y el selector integrado del motor. El WKWebView de macOS no lo ofrece, así que allí no aparece el botón. La pista se envía con `degradationPreference: maintain-resolution` y `scaleResolutionDownBy: 1`: si falta ancho de banda, el códec reduce los fotogramas, no la resolución; de lo contrario, la imagen reducida se ampliaría en el receptor y dejaría de ser legible.
- El procesamiento del micrófono por el motor (nivel automático y cancelación de eco) es una opción, no una constante: el nivel automático controla el volumen por sí solo y lo reduce durante una conversación larga; la ganancia del launcher se ajusta con el control deslizante. El nivel automático está desactivado de forma predeterminada.

## Seguridad como principio arquitectónico

1. **Los secretos solo están en Rust.** [secrets.rs](src-tauri/src/secrets.rs) es una caja fuerte propia: `secrets.bin` se cifra con AES-256-GCM (nonce nuevo por escritura; el nombre de la clave se utiliza como AAD); `device.key` contiene 32 bytes aleatorios, protegidos con DPAPI en Windows y permisos 0600 en Unix. La clave de cifrado se deriva con HKDF-SHA256 a partir de `device.key` y del identificador de la máquina. Los archivos copiados a otro equipo no sirven. No se usa intencionadamente el almacén de claves del sistema: el hash del binario cambia en cada actualización automática y Keychain en macOS empezaría a pedir la contraseña continuamente.
2. **La webview no ve los tokens.** El frontend trabaja con el identificador de cuenta: `ms_profile`, `ms_set_cape`, `ms_upload_skin` y `launch_game` reciben `accountId`, y el núcleo obtiene el token de la caja fuerte. Lo único que el frontend conoce es `session_status`: si existe una sesión o no ([src/lib/secure.ts](src/lib/secure.ts)). Al iniciarse se eliminan los tokens de versiones antiguas que estuvieran en `localStorage`.
3. **Rutas procedentes de datos externos.** Todo lo que procede de mrpack, manifiestos de CurseForge e IPC pasa por `safe_join` / `safe_child` / `safe_file_name` ([safepath.rs](src-tauri/src/engine/core/safepath.rs)): se rechazan rutas absolutas (`PathBuf::join` sustituye silenciosamente la base), el recorrido mediante `..`, los caracteres de control, los nombres reservados de Windows y los nombres que terminan en punto o espacio. La comprobación usa la ruta canonicalizada, no una subcadena.
4. **Se verifica lo descargado.** `download_checked` compara sha1/sha256/sha512 y el tamaño antes de colocar el archivo: el cliente y las bibliotecas del juego se verifican con los hashes del manifiesto de Mojang; el JRE, con el sha256 de la respuesta de Adoptium; los archivos de Modrinth y CurseForge, con los hashes de sus API; las actualizaciones del launcher, con una firma minisign.
5. **La webview tiene permisos mínimos.** [src-tauri/capabilities/default.json](src-tauri/capabilities/default.json) permite solo eventos, gestión de su propia ventana, actualizador, deep links, escritura en el portapapeles y reinicio del proceso. No da acceso al sistema de archivos ni al shell. Los enlaces y las carpetas se abren mediante comandos del núcleo, no desde la webview.
6. **CSP y ámbito del protocolo asset.** En [tauri.conf.json](src-tauri/tauri.conf.json), `script-src` solo permite `'self'`, `object-src` es `'none'` y `frame-src` contiene únicamente dos reproductores (`www.youtube-nocookie.com` y `w.soundcloud.com`: música mediante enlace y tráileres). La lista de hosts externos en `connect-src` está cerrada (un dominio nuevo debe añadirse a ambos bloques, `csp` y `devCsp`). El ámbito `asset:` está vacío en la configuración y se limita en tiempo de ejecución a la carpeta de datos y la carpeta del juego (`allow_assets` en [lib.rs](src-tauri/src/lib.rs)).

## Proceso de inicio del juego

El punto de entrada es `install_and_launch_into` ([launch.rs](src-tauri/src/engine/game/launch.rs)), invocado por los comandos `launch_game` / `launch_profile` / `quick_play`. Recorre [pipeline/mod.rs](src-tauri/src/engine/game/pipeline/mod.rs): **Planificación** (funciones puras en `pipeline/plan.rs`: requisitos de la versión, `version.json` final, classpath y comando Java completo); **Preparación** (grafo de tareas `pipeline/graph.rs`: sesión de cuenta, Java, cliente, bibliotecas, nativos, recursos, metadatos del cargador y comprobaciones de red se ejecutan en paralelo; los instaladores de Forge/NeoForge esperan a Java, cliente y bibliotecas; se instalan las dependencias de mods que falten antes de arrancar); **Inicio** (`start_game`) y **Supervisión** (`watch_game`). El lobby puede preparar la instancia anticipadamente (`pipeline/warm.rs`), de modo que el botón «Jugar» no tenga que tocar archivos. Los comandos Java de 20 instancias de referencia están fijados con pruebas snapshot ([launch_snap.rs](src-tauri/src/engine/game/launch_snap.rs), `src-tauri/tests/data/launch`).

1. **Perfil.** De `profiles.json` se obtienen la versión del juego y el cargador y su versión; de `millida-settings.json` (nombre de archivo heredado) en la carpeta de la instancia se obtienen los argumentos de JVM, el tamaño de ventana y Java seleccionada. Los ajustes se leen antes de instalar para que una ruta propia a Java impida descargar un JRE, en vez de cancelar la descarga después.
2. **Versión y cargador.** `prepare_version` (`install.rs`) descarga el manifiesto, `version.json`, cliente, bibliotecas y recursos (en paralelo y con comprobación de hashes); después instala el cargador: Fabric y Quilt desde sus meta-API, Forge y NeoForge mediante el instalador oficial de Maven. El resultado es el `version.json` final, la clase principal y el classpath en el orden de `version.json`.
3. **Java.** `ensure_java` obtiene la versión principal de `version.json`, busca un JRE ya descargado, comprueba su integridad y, si hace falta, descarga Temurin.
4. **Argumentos.** `plan::jvm_args` aplica las sustituciones de Mojang sobre `build_args_on` (rutas, recursos, nativos y sesión). Añade `-Xmx`, una mitigación de Log4Shell (`-Dlog4j2.formatMsgNoLookups=true` y, para 1.7–1.11.2, una configuración alternativa del logger), los argumentos de JVM personalizados, el perfil GC de FPS Boost (`fpsboost.rs`; si el usuario especifica un indicador, prevalece sobre el añadido por el launcher), el tamaño de ventana y Quick Play.
5. **Sesión.** Para una cuenta Microsoft con licencia se añaden token, uuid y xuid. El mod dentro del juego con marca FabiClient deriva del mod Millida upstream; la integración heredada con su servicio de skins no es un servicio compatible de FabiClient, salvo que se configure explícitamente un endpoint de FabiClient. En instancias con mods se instala CustomSkinLoader si es necesario, pero solo si nunca se instaló antes y no existe otro mod de skins. Si no se puede instalar el agente, el inicio continúa sin conexión y muestra una advertencia en vez de fingir que está en línea.
6. **Proceso.** La JVM se inicia en la carpeta de la instancia, sin ventana de consola en Windows. stdout y stderr se leen en `logs/launcher-latest.log` y se transmiten a la interfaz. Una salida inmediata se considera un fallo de inicio, no una sesión. Los juegos iniciados se registran en `RUNNING` (perfil → pid); una parada solicitada marca el pid para que un código de salida distinto de cero no se interprete como fallo.

Durante todo el proceso se emite `launch-progress`; las advertencias se envían mediante `launch-warning`.

## Cómo añadir un comando IPC

Ejemplo: comando `list_backups`.

1. **La lógica va en el motor.** Implementa la función en el módulo adecuado de `engine/**`; devuelve `Result<T, String>` (los errores se muestran al usuario: escribe mensajes claros y útiles). Todo dato externo debe pasar por `safe_*`. Exporta la función desde el `mod.rs` del módulo.
2. **El wrapper va en `commands/**`.** Elige el archivo por área: `profiles`, `content`, `launch`, `accounts`, `hosting`, `system`.

   ```rust
   #[tauri::command]
   pub fn list_backups(profile: String) -> Vec<String> {
       engine::list_backups(&profile)
   }
   ```

   Las operaciones largas deben ser `async` y ejecutar el trabajo bloqueante en `tauri::async_runtime::spawn_blocking`; de lo contrario, la ventana se congelará. Informa del progreso mediante `app.emit(...)` y el registro de tareas de `jobs.rs`, no con un valor de retorno al finalizar.
3. **Registro.** Añade `commands::<módulo>::<nombre>` a `tauri::generate_handler![...]` en [lib.rs](src-tauri/src/lib.rs). Sin eso, `invoke` devolverá un error de comando desconocido.
4. **Wrapper del frontend.** En [src/ipc/commands.ts](src/ipc/commands.ts):

   ```ts
   export const listBackups = (profile: string) =>
     invoke<string[]>('list_backups', { profile })
   ```

   Los nombres de argumentos son camelCase en JavaScript; el núcleo los recibe tal cual (`snake_case` de Rust se asigna automáticamente). Describe los tipos de estructuras con una interfaz cercana, no con `any`.
5. **Eventos, si los hay.** Para un evento nuevo, añade una suscripción en [src/ipc/events.ts](src/ipc/events.ts) siguiendo los ejemplos existentes: devuelve `null` fuera de Tauri para que el modo navegador no falle.
6. **Comprobaciones.** Ejecuta `bun run typecheck`, luego `cargo clippy --all-targets -- -D warnings` y `cargo test` desde `src-tauri`.

Además: si la webview solo necesita pasar algo a la API de FabiClient (`api.fabiapps.us.ci`), usa el comando IPC existente `millida_api` (identificador heredado) en lugar de crear otro proxy. Nunca devuelvas el valor de un token al frontend; devuelve únicamente si está presente.

## Pruebas

- **Rust.** Las pruebas unitarias están junto al código, en `#[cfg(test)] mod tests`: `core/safepath.rs`, `core/http.rs`, `core/jobs.rs`, `core/paths.rs`, `core/selfupdate.rs`, `game/install.rs`, `game/java.rs`, `game/launch.rs`, `game/serversdat.rs`, `content/curseforge.rs`, `content/localmeta.rs`, `profiles/store.rs`, `profiles/imports.rs`, `accounts/session.rs`, `skins/library.rs`, `skins/heads.rs` y `secrets.rs`.

  ```bash
  cd src-tauri
  cargo test
  cargo test -- --ignored   # pruebas que necesitan la red
  ```

- **Frontend.** `bun test` (por ejemplo, [src/state/msLogin.test.ts](src/state/msLogin.test.ts)).
- **Comprobaciones estáticas.** `bun run typecheck` (`tsc`, strict e incremental) y `cargo clippy --all-targets -- -D warnings`. No se usa formateador.
- **Gate de compilación.** Después de compilar, `bun run build:web` ejecuta [scripts/check-frontend-gate.mjs](scripts/check-frontend-gate.mjs): el bundle debe conservar la llamada `frontend_ready`; de lo contrario, el núcleo consideraría que la webview no está activa y reinstalaría el launcher en cada inicio (`core/selfheal.rs`).

## Datos en disco

- Los datos del launcher siguen en `data_dir()/net.millida.launcher`, identificador de aplicación heredado que se conserva por compatibilidad: `profiles.json`, `secrets.bin`, `device.key`, `game-root.txt` y los JRE descargados en `java/`. En Windows es `%APPDATA%`, en macOS `~/Library/Application Support` y en Linux `~/.local/share`.
- Los archivos del juego están en `game_root()`, de forma predeterminada `<datos>/minecraft`: `versions`, `libraries`, `assets`, `natives`, `runtime` y `profiles/<nombre de instancia>`. Se puede mover la carpeta con `set_game_dir`; la ruta queda registrada en `game-root.txt`. Si el disco no está disponible, el núcleo informa del error en lugar de aparentar que no hay instancias.

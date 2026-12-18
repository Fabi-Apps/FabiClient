# Cómo contribuir al desarrollo

[English version: CONTRIBUTING.md](CONTRIBUTING.md)

FabiClient es un launcher de Minecraft de escritorio basado en Tauri 2 (Rust) y React 19. Su código deriva del Millida Launcher upstream; FabiClient es un proyecto independiente. El núcleo (`src-tauri`) instala e inicia el juego y gestiona archivos y secretos; el frontend (`src`) es la interfaz de los comandos IPC del núcleo.

Gracias por querer ayudar. A continuación encontrarás lo necesario para preparar el proyecto, adaptar los cambios al estilo del código existente y crear un pull request que se pueda revisar rápidamente.

## Herramientas necesarias

- [Bun](https://bun.sh): gestor de paquetes y ejecutor de pruebas del proyecto. No se usan `npm`, `yarn` ni `pnpm`; el repositorio incluye `bun.lock`.
- [Rust](https://rustup.rs) del canal estable, con el componente `clippy`. CI usa la versión estable actual, por lo que no se ha fijado una versión específica.
- Dependencias del sistema para Tauri 2, según la plataforma:

**Windows**

- Visual Studio Build Tools con la carga de trabajo «Desarrollo para el escritorio con C++» (se necesita el enlazador MSVC).
- WebView2 Runtime. Ya está incluido en Windows 11; en Windows 10 se instala por separado.

**macOS**

- Xcode Command Line Tools: `xcode-select --install`.

**Linux (Debian/Ubuntu)**

```bash
sudo apt-get install -y \
  libwebkit2gtk-4.1-dev \
  libappindicator3-dev \
  librsvg2-dev \
  patchelf \
  libxdo-dev \
  libssl-dev \
  build-essential \
  file \
  wget
```

Es la misma lista que instala CI ([.github/workflows/ci.yml](.github/workflows/ci.yml)). En otras distribuciones los nombres de los paquetes pueden variar; consulta la [documentación de Tauri](https://tauri.app/start/prerequisites/).

## Preparar el proyecto

```bash
bun install
bun run tauri dev
```

La primera compilación de Rust tarda varios minutos; después solo se vuelven a compilar los crates modificados.

Si tus cambios solo afectan al diseño y la lógica de las pantallas, puedes ejecutar el frontend por separado para iterar más rápido:

```bash
bun run dev      # http://127.0.0.1:5173, sin núcleo
```

En el navegador, sin Tauri, las secciones que necesitan el núcleo muestran el mensaje «Disponible en la aplicación». Las solicitudes a `api.fabiapps.us.ci` podrían estar bloqueadas por CORS; dentro de la aplicación pasan por el comando IPC Rust `millida_api` (un identificador heredado). Para probar cambios que afecten a la instalación, el inicio del juego, las rutas o los secretos, utiliza `bun run tauri dev`.

El inicio de sesión con licencia de Microsoft requiere una aplicación Azure propia: `client_id` se integra durante la compilación desde `MILLIDA_MS_CLIENT_ID` (nombre de variable heredado que se conserva por compatibilidad). Sin ella, el launcher compila y funciona, pero informa correctamente que el inicio de sesión no está configurado.

## Comprobaciones antes de abrir un pull request

```bash
bun run typecheck                                  # tsc, strict, incremental
bun test                                           # pruebas del frontend

cd src-tauri
cargo clippy --all-targets -- -D warnings          # obligatorio
cargo test
```

`-D warnings` no es opcional: CI ejecuta `cargo clippy --all-targets --all-features -- -D warnings` y cualquier advertencia hace fallar la comprobación. El proyecto no usa formateador (ni Prettier ni `cargo fmt` obligatorio); la calidad del código depende de Clippy, por lo que no se podrá integrar un cambio que genere advertencias.

También es útil ejecutar `bun run build:web`: CI compila la interfaz y la comprueba con un gate, así que cualquier error de compilación se detectará de todos modos.

## Estilo de código

No hay una configuración común de formateador; toma como referencia el código cercano. Estas son las convenciones que se siguen actualmente:

**TypeScript y React (`src/`)**

- Sangría de 2 espacios, sin punto y coma al final de las líneas y comillas simples.
- Las líneas suelen rondar los 100 caracteres; la mitad tiene menos de 30, y las que superan 100 suelen ser literales largos o atributos JSX.
- `camelCase` para variables y funciones, `PascalCase` para componentes y tipos, `UPPER_SNAKE_CASE` para constantes de módulo. Archivos: `camelCase.ts`; componentes y pantallas: `PascalCase.tsx`.
- TypeScript usa `strict`, además de `noUnusedLocals`, `noUnusedParameters` y `verbatimModuleSyntax`; los tipos se importan con `import type { … }`.
- El estado se organiza en stores de zustand por módulo (`src/state/*.ts`); los wrappers IPC están en `src/ipc/commands.ts` y las funciones auxiliares puras en `src/lib/`.
- CSS en archivos normales dentro de `src/styles/`; no se debe cambiar el orden de importación `01…04`, porque determina la cascada.

**Rust (`src-tauri/`)**

- Formato estándar de rustfmt: sangría de 4 espacios y líneas de unas 100 columnas. No es obligatorio ejecutar `cargo fmt`, pero el código debe parecer formateado con él.
- `snake_case` para funciones y módulos, `CamelCase` para tipos y `SCREAMING_SNAKE_CASE` para constantes.
- El motor está dividido en submódulos (`engine/core`, `engine/game`, `engine/content`, `engine/skins`, `engine/profiles`); los comandos IPC están en `commands/`. Añade cada función junto a las relacionadas, no a un módulo genérico.
- Las pruebas unitarias se sitúan en `#[cfg(test)] mod tests` **al final del archivo**: Clippy con `-D warnings` se queja de `items_after_test_module` si se añade código después del módulo de pruebas.

**Comentarios**

El código debe explicarse por sí mismo: nombres claros, funciones pequeñas y tipos explícitos en lugar de explicaciones. Añade comentarios para explicar un «por qué» poco obvio, no para repetir «qué» hace el código: una solución alternativa a un error de plataforma, un requisito de protocolo de Minecraft o de una API externa, o un orden de operaciones poco intuitivo. Por ejemplo, por qué el vault no usa Keychain, por qué `reqwest` se compila con rustls o por qué se importan los archivos CSS en ese orden: sin una nota, esos motivos serían difíciles de reconstruir.

Escribe esos comentarios en inglés para que el código sea legible para todas las personas que visiten el repositorio. La interfaz, la documentación y los debates están en ruso; esto solo afecta a los comentarios del código.

## Commits

En el historial se usan dos formatos, ambos válidos:

- Conventional Commits con ámbito: `feat(profiles): …`, `fix(java): …`, `ci: …`, `docs: …`, `chore: …`, `security: …`.
- Una frase que describa el resultado para el usuario, por ejemplo, «Avatares: el núcleo obtiene la cabeza y la guarda en disco» o «La actualización ya no recurre al canal de respaldo».

El encabezado se escribe en ruso (también hay encabezados en inglés), en una sola línea, sin punto final y describiendo «qué cambió», no «qué toqué».

El cuerpo del commit es necesario cuando el motivo no resulta obvio por el encabezado. El formato habitual es un párrafo sobre el problema y la causa, una lista de cambios y una línea con las comprobaciones; por ejemplo: `typecheck, bun test (8), clippy -D warnings, cargo test (64) — todo correcto`.

Un commit debe contener un solo cambio. Separa las modificaciones del README y de la documentación del código: los pushes que solo tocan documentación no activan el workflow de publicación.

## Pull request

Trabajamos desde `main`. La descripción del PR debe incluir:

- **Qué y por qué**: qué problema resuelve el cambio; enlaza el issue si existe.
- **Cómo se probó**: comandos ejecutados y pruebas manuales realizadas, incluido el sistema operativo, la versión de Minecraft y el cargador, y el escenario reproducido.
- **Captura de pantalla o grabación breve**: obligatoria para cualquier cambio de interfaz. Si afecta a un tema, incluye las variantes clara y oscura.

Indica por separado si el cambio altera el formato de datos del usuario: claves de `localStorage`, `profiles.json` o la estructura de archivos del juego. Estos cambios pueden romper launchers instalados y requieren una migración y una mención explícita en la descripción.

## Dónde escribir

- **Error**: crea un issue con la plantilla [«Bug»](.github/ISSUE_TEMPLATE/bug_report.yml).
- **Idea o sugerencia**: crea un issue con la plantilla [«Feature request»](.github/ISSUE_TEMPLATE/feature_request.yml). Describe la tarea y cómo la resuelves actualmente; diseñaremos una solución en conjunto.
- **Vulnerabilidad**: no la publiques en un issue. Consulta el proceso en [SECURITY.es.md](SECURITY.es.md).

En nuestras interacciones seguimos el [Código de conducta](CODE_OF_CONDUCT.es.md).

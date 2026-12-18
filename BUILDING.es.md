# Compilar FabiClient Launcher desde el código fuente

[English version: BUILDING.md](BUILDING.md)

## 1. Instala las herramientas

<details open>
<summary><b>Windows 10/11</b></summary>

En PowerShell:

```powershell
winget install --id Git.Git -e
winget install --id Oven-sh.Bun -e
winget install --id Rustlang.Rustup -e
winget install --id Microsoft.VisualStudio.2022.BuildTools -e --override "--quiet --wait --add Microsoft.VisualStudio.Workload.VCTools --includeRecommended"
```

Al terminar, cierra y vuelve a abrir PowerShell para que encuentre `bun` y `cargo`.

Windows 11 y la mayoría de las versiones compatibles de Windows 10 incluyen WebView2. Si el equipo de desarrollo no lo tiene, [instala Microsoft Runtime](https://developer.microsoft.com/microsoft-edge/webview2/).
</details>

<details>
<summary><b>macOS</b></summary>

```bash
xcode-select --install
curl -fsSL https://bun.sh/install | bash
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh
```
</details>

<details>
<summary><b>Linux (Debian, Ubuntu, Mint)</b></summary>

```bash
sudo apt-get install -y git curl libwebkit2gtk-4.1-dev libappindicator3-dev librsvg2-dev patchelf libxdo-dev libssl-dev build-essential file wget
curl -fsSL https://bun.sh/install | bash
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh
```

Para otras distribuciones, consulta los paquetes necesarios en los [prerrequisitos de Tauri](https://tauri.app/start/prerequisites/#linux).
</details>

## 2. Clona y compila

```bash
git clone https://github.com/Fabi-Apps/FabiClient.git
cd FabiClient
bun install
bun run tauri build
```

Para compilar una versión publicada, cambia a su etiqueta antes de compilar. Encontrarás las etiquetas actuales en la página de [Releases de FabiClient](https://github.com/Fabi-Apps/FabiClient/releases):

```bash
git checkout <etiqueta-de-versión>
```

El workflow público de versiones es [.github/workflows/release.yml](.github/workflows/release.yml). Compila en GitHub Actions y publica los archivos en el repositorio de FabiClient.

## 3. Encuentra el resultado

| Sistema | Salida |
| --- | --- |
| Windows | `src-tauri/target/release/bundle/nsis/` (`FabiClient Launcher_<versión>_x64-setup.exe`) |
| macOS | `src-tauri/target/release/bundle/dmg/` y `bundle/macos/FabiClient Launcher.app` |
| Linux | `src-tauri/target/release/bundle/` (`deb/`, `rpm/`, `appimage/`) |

Para ejecutarlo directamente desde el código fuente, sin instalarlo: `bun run tauri dev`.

## Compilaciones locales y publicadas

Una compilación local utiliza la versión de [`src-tauri/tauri.conf.json`](src-tauri/tauri.conf.json). Las versiones publicadas las genera el workflow de compilación y están disponibles en [GitHub Releases](https://github.com/Fabi-Apps/FabiClient/releases). Los paquetes de actualización utilizan archivos de firma de FabiApps; una compilación local no dispone de la clave de firma de publicación.

El workflow actual no firma con Authenticode el instalador de Windows. La compilación de macOS lleva firma ad hoc y Apple no la ha notarizado. No atribuyas a estos archivos firmas ni respaldo del proyecto upstream Millida.

Para evitar que una actualización sustituya tu compilación local, establece en `src-tauri/tauri.conf.json` una `version` superior a la versión publicada antes de compilar. Los endpoints y la clave pública del actualizador están configurados en ese archivo.

## Comprobar las descargas publicadas

Descarga únicamente desde [FabiClient Releases](https://github.com/Fabi-Apps/FabiClient/releases). El workflow de publicación y las etiquetas del código fuente son públicos. Actualmente el proyecto no publica un informe de VirusTotal independiente, una firma Authenticode ni una atestación de procedencia de compilación de GitHub para los instaladores del launcher. Los archivos de firma de las actualizaciones no equivalen a una firma Authenticode de Windows.

## Si falla la compilación

| Error | Qué hacer |
| --- | --- |
| `linker 'link.exe' not found` | Faltan Build Tools con C++; ejecuta el comando de Windows del paso 1 |
| `bun` o `cargo` «no se reconoce como comando» | Reinicia el terminal después de instalar |
| `webkit2gtk-4.1 not found` | Faltan los paquetes Linux del paso 1 |
| AppImage falla en `linuxdeploy` | Compila solo el paquete DEB: `bun run tauri build --bundles deb` |
| Otro problema | [Abre un issue en FabiClient](https://github.com/Fabi-Apps/FabiClient/issues) e incluye la salida del comando |

Para contribuir, consulta [CONTRIBUTING.es.md](CONTRIBUTING.es.md). El código deriva de Millida Launcher upstream bajo GPL-3.0-only; las marcas de FabiClient y las de Millida son independientes. Consulta [TRADEMARK.es.md](TRADEMARK.es.md) para el aviso de marcas upstream.

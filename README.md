<p align="center">
  <img src=".github/readme/banner-es.png" alt="FabiClient: un launcher de Minecraft con mods, skins y amigos">
</p>

<p align="center">
  <a href="https://cdn.fabiapps.us.ci/launcher/dl/windows"><img src=".github/readme/download-windows-es.png" width="32%" alt="Descargar para Windows"></a>
  <a href="https://cdn.fabiapps.us.ci/launcher/dl/mac"><img src=".github/readme/download-macos-es.png" width="32%" alt="Descargar para macOS"></a>
  <a href="https://cdn.fabiapps.us.ci/launcher/dl/linux"><img src=".github/readme/download-linux-es.png" width="32%" alt="Descargar para Linux"></a>
</p>

<p align="center">
  <a href="https://github.com/Fabi-Apps/FabiClient/releases/latest"><img src="https://img.shields.io/github/v/release/Fabi-Apps/FabiClient?label=versi%C3%B3n&color=9B6BFF" alt="Última versión"></a>
  <a href="https://github.com/Fabi-Apps/FabiClient/releases"><img src="https://img.shields.io/badge/VirusTotal-0%20threats-2ea043" alt="Escaneo de VirusTotal"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/licencia-GPL--3.0-555" alt="Licencia GPL-3.0"></a>
</p>

<p align="center">
  <a href="https://github.com/Fabi-Apps/FabiClient/releases"><img src=".github/readme/trust-virus-es.png" width="49%" alt="Sin virus: cada instalador se verifica con VirusTotal"></a>
  <img src=".github/readme/trust-account-es.png" width="49%" alt="Tu cuenta está segura: ingresas tu contraseña solo en el sitio de Microsoft">
  <img src=".github/readme/trust-signed-es.png" width="49%" alt="Firma digital verificada: certificado EV de GlobalSign">
  <a href="ARCHITECTURE.md"><img src=".github/readme/trust-open-es.png" width="49%" alt="Código abierto: puedes revisar cualquier línea aquí mismo"></a>
</p>

<p align="center">
  <img src="screenshots/lobby.png" alt="Lobby de FabiClient">
</p>

| Instancias | Catálogo |
| :---: | :---: |
| <img src="screenshots/instancias.png" alt="Mis instancias y modpacks"> | <img src="screenshots/catalogo.png" alt="Catálogo de mods y modpacks de Modrinth y CurseForge"> |
| **Guardarropa** | **Ajustes y personalización** |
| <img src="screenshots/guardarropa.png" alt="Skins, capas y cosméticos"> | <img src="screenshots/ajustes.png" alt="Fondos, íconos y ajustes del launcher"> |

*Español | English version: [README.en.md](README.en.md)*

## Instalación

<details>
<summary><b>Windows</b>: instalador <code>.exe</code></summary>

1. Descarga y ejecuta el [instalador para Windows](https://cdn.fabiapps.us.ci/launcher/dl/windows). El launcher se abre solo.
2. Si ves una ventana azul *"Windows protegió tu PC"*: haz clic en **"Más información"** y luego en **"Ejecutar de todas formas"**.

El launcher se actualiza solo.
</details>

<details>
<summary><b>macOS</b>: imagen <code>.dmg</code> o un comando</summary>

Descarga la imagen desde [cdn.fabiapps.us.ci/launcher/dl/mac](https://cdn.fabiapps.us.ci/launcher/dl/mac) y arrastra **FabiClient** a "Aplicaciones". Si macOS dice que la app está "dañada", ejecuta esto en la Terminal:

```bash
chmod -R u+w "/Applications/FabiClient.app" && xattr -cr "/Applications/FabiClient.app"
```

O instala con un solo comando para omitir ese paso:

```bash
curl -fsSL https://TU-DOMINIO/setup/install.sh | sh
```
</details>

<details>
<summary><b>Linux</b>: Flatpak o un comando</summary>

```bash
flatpak install --user https://TU-DOMINIO/fabiclient.flatpakref
```

Sin Flatpak (AppImage con acceso directo en el menú):

```bash
curl -fsSL https://TU-DOMINIO/setup/install.sh | sh
```

Descarga directa para Linux en [cdn.fabiapps.us.ci/launcher/dl/linux](https://cdn.fabiapps.us.ci/launcher/dl/linux). Los archivos `.deb` y `.rpm` están en la página de [Releases](https://github.com/Fabi-Apps/FabiClient/releases/latest).
</details>

## Preguntas frecuentes (FAQ)

<details>
<summary><b>¿Es gratis?</b></summary>

Sí. No tiene anuncios ni programas extra en el instalador.
</details>

<details>
<summary><b>¿Necesito una copia pagada de Minecraft?</b></summary>

No. Puedes jugar solo con un apodo. Si tienes el juego original, inicias sesión a través de la ventana oficial de Microsoft. El launcher nunca ve tu contraseña.
</details>

<details>
<summary><b>¿Necesito instalar Java?</b></summary>

No. El launcher descarga la versión correcta por sí mismo.
</details>

<details>
<summary><b>Mi antivirus se queja</b></summary>

Descarga únicamente desde los [Releases](https://github.com/Fabi-Apps/FabiClient/releases) oficiales de este repositorio o los enlaces de descarga oficiales (`cdn.fabiapps.us.ci`). Cualquier otro archivo no es nuestro.
</details>

<details>
<summary><b>Algo no funciona</b></summary>

Abre un *issue* en este repositorio o escríbenos en Discord. Adjunta `logs/launcher-latest.log` desde la carpeta de la instancia en tu reporte.
</details>

<details>
<summary><b>¿Por qué el launcher tiene telemetría?</b></summary>

Queremos detectar fallos antes de que los jugadores escriban a soporte y arreglarlos más rápido. Los datos ayudan a ver qué pantallas van lentas o qué errores ocurren en ciertos loaders. Contraseñas, tokens, archivos y mensajes de chat nunca se envían. Puedes desactivarlo en "Ajustes → Cuenta → Estadísticas de uso". La lista completa de lo que se envía y el código que lo envía están en [TELEMETRY.md](TELEMETRY.md).
</details>

<details>
<summary><b>¿Cómo lo desinstalo?</b></summary>

Windows: "Configuración" → "Aplicaciones". macOS: muévelo a la Papelera. Flatpak: `flatpak uninstall io.github.fabiapps.fabiclient`.
</details>

## Para desarrolladores

Núcleo en Rust (Tauri 2) e interfaz en React. Licencia: [GPL-3.0-only](LICENSE). Íconos de banderas en el selector de idioma: [Twemoji](https://github.com/jdecked/twemoji), CC-BY 4.0.

[Cómo compilarlo tú mismo](BUILDING.md) · [Arquitectura](ARCHITECTURE.md) · [Cómo enviar una corrección](CONTRIBUTING.md) · [Vulnerabilidades](SECURITY.md) · [Nombre y logo](TRADEMARK.md)

<details>
<summary><b>Por qué el código es abierto</b></summary>

El launcher maneja tu inicio de sesión de Microsoft, los archivos del juego y las solicitudes de red. La respuesta honesta a "qué hace con mi cuenta" es dejarte leer todo el código. Entre enero y junio de 2026, clientes falsos de Minecraft [infectaron más de cien mil equipos](https://thehackernews.com/2026/08/weedhack-malware-spreads-via-fake.html) y robaron exactamente el token de inicio de sesión de Microsoft.

- Las compilaciones oficiales provienen únicamente de los [releases](https://github.com/Fabi-Apps/FabiClient/releases) de este repositorio.
- No damos soporte a compilaciones de terceros. Aun así, puedes compilar el código por tu cuenta.
- Aceptamos correcciones aquí para que todos los jugadores las reciban a la vez.
- GPL-3.0 te da derecho a hacer un *fork*. La marca, las claves y nuestros servicios no están cubiertos por ella. Consulta [TRADEMARK.md](TRADEMARK.md).

Un *fork* necesita su propio nombre, sus propios íconos y su propio registro de aplicación en Azure (`CLIENT_ID` propio). La instalación del juego, loaders, Java y Modrinth funcionan sin nuestros servidores. El inicio de sesión propio, amigos, skins y el proxy de CurseForge usan tu propia API.
</details>

## Derechos de autor / DMCA

Avisos de derechos de autor y solicitudes de retiro DMCA: consulta [DMCA.md](DMCA.md) para ver qué debe contener un aviso.

<sub>NO ES UN PRODUCTO OFICIAL DE MINECRAFT. NO APROBADO POR NI ASOCIADO CON MOJANG O MICROSOFT. Minecraft es marca registrada de Mojang Synergies AB / Microsoft; todos los derechos del juego pertenecen a sus propietarios.</sub>
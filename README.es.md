# FabiClient Launcher

[English version: README.md](README.md) | Español

FabiClient es un launcher de Minecraft para Windows, macOS y Linux. Se desarrolla públicamente en el [repositorio Fabi-Apps/FabiClient](https://github.com/Fabi-Apps/FabiClient) y sus compilaciones se publican en la página de [Releases](https://github.com/Fabi-Apps/FabiClient/releases).

## Instalación

Descarga el archivo correspondiente a tu sistema operativo desde la [última versión de FabiClient](https://github.com/Fabi-Apps/FabiClient/releases/latest). Utiliza únicamente las versiones publicadas en este repositorio.

<details>
<summary><b>Windows</b> — instalador</summary>

Descarga y ejecuta `FabiClient-v<versión>-instalador-windows.exe` desde la versión publicada (por ejemplo, `FabiClient-v2.23.7-instalador-windows.exe`). Este instalador no está firmado con Authenticode; Windows puede mostrar una advertencia de editor desconocido.

</details>

<details>
<summary><b>macOS</b> — imagen de disco</summary>

Elige la imagen según el procesador: `FabiClient-Launcher_<versión>_x64.dmg` para Intel o `FabiClient-Launcher_<versión>_aarch64.dmg` para Apple silicon. La compilación de macOS tiene firma ad hoc, pero Apple no la ha notarizado; Gatekeeper podría impedir que se abra. No hay instrucciones específicas de FabiClient para omitir Gatekeeper.

</details>

<details>
<summary><b>Linux</b> — AppImage, DEB o RPM</summary>

Elige uno de los archivos de la versión publicada: `AppImage`, paquete `.deb` o `.rpm`. Actualmente no se publica una versión Flatpak de FabiClient.

</details>

El actualizador verifica las versiones con la clave de firma de FabiApps. Consulta [CODE_SIGNING.es.md](CODE_SIGNING.es.md) para saber qué se firma y qué no. Actualmente este repositorio no enlaza un informe de VirusTotal ni una página de descargas específica para el launcher FabiClient; utiliza la página de Releases anterior y no atribuyas a FabiClient enlaces de descarga ni afirmaciones de seguridad de proyectos upstream.

## Preguntas frecuentes

<details>
<summary><b>¿Es gratis?</b></summary>

Sí. Las versiones de FabiClient se distribuyen sin anuncios ni software adicional en el instalador.
</details>

<details>
<summary><b>¿Necesito una cuenta de Minecraft de pago?</b></summary>

Para jugar en línea con licencia se necesita una cuenta Microsoft con una licencia de Minecraft. El launcher también admite perfiles sin conexión; estos no permiten acceder a los servicios en línea de Microsoft ni a Realms.
</details>

<details>
<summary><b>¿Tengo que instalar Java?</b></summary>

No. El launcher puede descargar el entorno de ejecución Java necesario.
</details>

<details>
<summary><b>Algo no funciona</b></summary>

Abre un issue en el [repositorio de FabiClient](https://github.com/Fabi-Apps/FabiClient/issues). Adjunta `logs/launcher-latest.log` de la carpeta de la instancia, pero elimina cualquier dato privado antes de publicarlo.
</details>

## Para desarrolladores

FabiClient usa un núcleo Rust (Tauri 2) y una interfaz React. El código fuente está bajo la licencia [GPL-3.0-only](LICENSE). Los componentes de terceros y sus licencias correspondientes están enumerados en [THIRD-PARTY.es.md](THIRD-PARTY.es.md).

[Compilar desde el código fuente](BUILDING.es.md) · [Arquitectura](ARCHITECTURE.es.md) · [Contribuir](CONTRIBUTING.es.md) · [Seguridad](SECURITY.es.md) · [Aviso de marcas upstream](TRADEMARK.es.md)

FabiClient es un fork independiente derivado del código fuente de Millida Launcher. Agradecemos al equipo de Millida y al [proyecto Millida Launcher](https://github.com/millida/launcher/) por su trabajo upstream y por el código fuente del que se originó este proyecto. Este agradecimiento no implica afiliación ni respaldo por parte de Millida. Los nombres, las marcas y los recursos originales de Millida siguen perteneciendo al proyecto upstream; consulta [TRADEMARK.es.md](TRADEMARK.es.md). El proyecto y los servicios de FabiClient son independientes.

## Derechos de autor y DMCA

FabiClient no ha publicado un contacto DMCA propio. La dirección upstream [dmca@millida.net](mailto:dmca@millida.net) se aplica a reclamaciones sobre obras propiedad de Millida; no es un contacto de soporte de FabiClient. Consulta [DMCA.es.md](DMCA.es.md) para ver ese contexto upstream limitado.

<sub>NO ES UN PRODUCTO OFICIAL DE MINECRAFT. NO ESTÁ APROBADO NI ASOCIADO CON MOJANG O MICROSOFT. Minecraft es una marca comercial de Mojang Synergies AB / Microsoft; todos los derechos del juego pertenecen a sus titulares.</sub>

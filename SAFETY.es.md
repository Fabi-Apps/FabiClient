# De dónde procede FabiClient y cómo verificarlo

[English version: SAFETY.md](SAFETY.md)

## Resumen

```
código fuente de FabiClient ──► GitHub Actions ──► FabiClient Releases ──► compilaciones y actualizador
```

1. El código de FabiClient es público en [Fabi-Apps/FabiClient](https://github.com/Fabi-Apps/FabiClient). Es un fork independiente derivado del Millida Launcher upstream; los servicios, las firmas y las marcas del proyecto original no son servicios ni avales de FabiClient.
2. El [workflow de publicación](.github/workflows/release.yml), que es público, compila las versiones publicadas del launcher con GitHub Actions a partir de este repositorio.
3. Descarga las compilaciones de las plataformas desde [FabiClient Releases](https://github.com/Fabi-Apps/FabiClient/releases). El workflow no publica actualmente atestaciones de procedencia de compilación de GitHub, y este repositorio no enlaza un informe independiente de VirusTotal.
4. El actualizador obtiene los manifiestos de versiones de la API/CDN de FabiClient (`api.fabiapps.us.ci` y `cdn.fabiapps.us.ci`) y verifica los artefactos de actualización con la clave minisign de FabiApps configurada en [tauri.conf.json](src-tauri/tauri.conf.json). Esto es distinto de la firma de plataforma: el instalador actual de Windows no lleva firma Authenticode y las compilaciones de macOS tienen firma ad hoc, pero Apple no las ha notarizado.

## Descargar y verificar

Descarga únicamente desde la página de [FabiClient Releases](https://github.com/Fabi-Apps/FabiClient/releases). El código fuente y el workflow de publicación son públicos; puedes revisar el código usado para compilar el launcher o [compilarlo tú](BUILDING.es.md).

El workflow actual no firma con Authenticode el instalador de Windows ni notariza las compilaciones de macOS, y no publica una atestación de procedencia de GitHub ni un archivo `SHA256SUMS`. Este repositorio no enlaza un informe de VirusTotal de FabiClient. No atribuyas a FabiClient enlaces de descarga, firmas o análisis antivirus de proyectos upstream.

## Qué descarga el launcher y de dónde procede

| Qué | Origen | Verificación o estado |
| --- | --- | --- |
| FabiClient y sus actualizaciones | [FabiClient Releases](https://github.com/Fabi-Apps/FabiClient/releases); manifiestos de versión de la API/CDN de FabiClient | El actualizador verifica la firma con la clave de FabiApps ([selfupdate.rs](src-tauri/src/engine/core/selfupdate.rs)); el instalador de Windows no tiene firma Authenticode |
| Minecraft, Java, Fabric/Forge/NeoForge/Quilt | Fuentes oficiales de Mojang, Adoptium/Azul y los cargadores | Hashes de sus manifiestos o respuestas de API |
| FabiClient Mod | `cdn.fabiapps.us.ci/mod`, con respaldo en la versión `mod-latest` de [Fabi-Apps/FabiClient](https://github.com/Fabi-Apps/FabiClient/releases) | SHA-256 y tamaño exacto del archivo indicados en el manifiesto de variantes ([fabi.rs](src-tauri/src/engine/content/fabi.rs)) |
| Contenido de Modrinth | Modrinth y su CDN | Hashes de archivos de Modrinth |
| Contenido de CurseForge | Ruta de catálogo configurada; algunas integraciones de proxy heredadas no tienen un servicio FabiClient documentado | No presupongas que FabiClient opera los servicios upstream de Millida; consulta la nota de disponibilidad siguiente |
| Otras integraciones dependientes del upstream | El proyecto original tenía integraciones de paquetes de catálogo, sincronización en la nube, servicio de skins y relay de voz | No hay un servicio equivalente de FabiClient documentado para estas integraciones; considéralas no disponibles/no compatibles en FabiClient salvo que una versión de FabiClient indique expresamente lo contrario |

Minecraft, Mojang/Microsoft y el contenido de catálogos y mods de terceros no pertenecen a FabiClient. El launcher los obtiene de sus proveedores; consulta las condiciones y políticas de esos proveedores.

## Seguridad de la cuenta y los archivos

| Preocupación | Qué ocurre | Dónde comprobarlo |
| --- | --- | --- |
| El launcher ve la contraseña de Microsoft | El inicio de sesión usa el flujo de dispositivo de Microsoft; la contraseña se introduce en el sitio de Microsoft, no en el launcher | [microsoft.rs](src-tauri/src/engine/accounts/microsoft.rs) |
| Un token de juego de Microsoft se envía a FabiClient | El token de juego de Microsoft se usa con Microsoft/Mojang y el propio juego para jugar con licencia. Los tokens de cuenta de FabiClient son credenciales distintas para las solicitudes a la API de FabiClient. | [microsoft.rs](src-tauri/src/engine/accounts/microsoft.rs), [session.rs](src-tauri/src/engine/accounts/session.rs) |
| Una página dentro del launcher puede leer tokens | La webview trabaja con identificadores de cuenta; el núcleo Rust conserva los tokens en almacenamiento local cifrado y los elimina de las respuestas | [secrets.rs](src-tauri/src/secrets.rs), [session.rs](src-tauri/src/engine/accounts/session.rs) |
| La webview puede explorar archivos o ejecutar comandos de shell | Las capabilities de la webview están restringidas; las operaciones con archivos pasan por comandos del núcleo | [default.json](src-tauri/capabilities/default.json) |
| Se instala un artefacto de actualización modificado | El actualizador comprueba la firma de FabiApps antes de instalar | [selfupdate.rs](src-tauri/src/engine/core/selfupdate.rs), clave pública en [tauri.conf.json](src-tauri/tauri.conf.json) |

Los tokens de cuenta se guardan localmente en archivos cifrados ([secrets.rs](src-tauri/src/secrets.rs)). El cifrado no protege un equipo ya comprometido.

## Funciones derivadas del upstream

FabiClient deriva del código fuente de Millida Launcher bajo GPL-3.0-only, pero es un proyecto independiente. Millida es titular de sus marcas y recursos originales; consulta [TRADEMARK.es.md](TRADEMARK.es.md). No debe suponerse que una función o servicio del proyecto upstream esté disponible, sea operado o tenga soporte de FabiClient. En particular, no se documenta un equivalente de FabiClient para las integraciones heredadas de nube, servicio original de skins, relay de voz o instalación de paquetes precompilados del catálogo.

Consulta [SECURITY.es.md](SECURITY.es.md) para conocer el estado de divulgación de vulnerabilidades. FabiClient no ha publicado un canal privado para informar de ellas.

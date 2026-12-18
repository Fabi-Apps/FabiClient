# Información sobre la firma de publicaciones de FabiClient

[English version: CODE_SIGNING.md](CODE_SIGNING.md)

Cómo se firman los archivos de FabiClient y las actualizaciones automáticas.

## Estado actual

- **Compilaciones publicadas.** El [workflow de publicación](.github/workflows/release.yml), que es público, compila los archivos de este repositorio y los publica en [FabiClient Releases](https://github.com/Fabi-Apps/FabiClient/releases). Las publicaciones pueden incluir archivos `.sig` para los artefactos del actualizador Tauri.
- **Actualizaciones automáticas.** El actualizador verifica las firmas con la clave pública minisign de FabiApps configurada en [tauri.conf.json](src-tauri/tauri.conf.json). La clave privada se entrega a GitHub Actions mediante un secreto; no está en este repositorio.
- **Authenticode de Windows.** El workflow actual no firma con Authenticode el instalador de Windows. Por ello, Windows podría mostrar el editor como desconocido.
- **macOS.** Las compilaciones usan firma ad hoc (`signingIdentity: "-"` en `tauri.conf.json`); el workflow no las notariza con Apple.
- **Atestación y antivirus.** El workflow del launcher no publica una atestación de procedencia de compilación de GitHub, y este repositorio no enlaza un informe de VirusTotal de FabiClient. No dependas de firmas, análisis o servicios de descarga upstream para los archivos de FabiClient.

## Responsables de las versiones

El workflow de publicación se ejecuta al subir una etiqueta `v*` o manualmente. Las personas mantenedoras autorizadas del repositorio controlan esas acciones y el secreto de firma de GitHub Actions. Las contribuciones externas se envían mediante pull requests a [Fabi-Apps/FabiClient](https://github.com/Fabi-Apps/FabiClient).

FabiClient no tiene un sitio web independiente con una política de firma; el workflow y la configuración de Tauri enlazados arriba son la implementación publicada.

## Qué se firma

Las firmas del actualizador Tauri cubren los artefactos de actualización generados durante la compilación. No equivalen a firmas Authenticode de Windows ni a Developer ID o notarización de Apple. El proyecto no afirma que todas las descargas estén firmadas por esas autoridades de plataforma.

## Referencias de seguridad

Seguridad de la cuenta y los archivos: [SAFETY.es.md](SAFETY.es.md). Para informar de una vulnerabilidad, consulta el estado de divulgación en [SECURITY.es.md](SECURITY.es.md).

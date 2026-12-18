# Seguridad

[English version: SECURITY.md](SECURITY.md)

Gracias por informar de un problema de seguridad en FabiClient. El launcher inicia el juego, se conecta a la red, descomprime archivos de catálogos externos y guarda tokens de cuenta; un fallo en estas áreas podría poner en riesgo una cuenta o archivos.

## Estado de la divulgación privada

FabiClient no ha publicado un correo ni un programa para informar privadamente de vulnerabilidades. No publiques detalles de explotación, credenciales u otra información sensible en un issue, pull request, discusión o chat público. No envíes informes a proyectos que no sean FabiClient. Hasta que FabiClient publique un método de contacto privado, no existe una vía privada verificada para informar de problemas de seguridad de este proyecto.

## Qué incluir en un informe

Si se publica una vía privada para informar, incluye:

- la versión de FabiClient y el sistema operativo;
- pasos para reproducir el problema o una prueba de concepto mínima;
- el impacto práctico: qué puede hacer o consultar un atacante;
- registros o archivos pertinentes, después de quitar los secretos. Nunca envíes tokens ni el contenido de `secrets.bin` o `device.key`.

## Alcance

Este documento se refiere al código fuente y las compilaciones del launcher FabiClient publicados en [Fabi-Apps/FabiClient](https://github.com/Fabi-Apps/FabiClient), incluidos:

- procesamiento de contenido de catálogos externos (Modrinth, CurseForge, modpacks, archivos comprimidos, mundos y paquetes de recursos);
- gestión de rutas al extraer e importar, incluidos los enlaces simbólicos y las escrituras fuera del directorio de datos;
- almacenamiento local de credenciales y separación entre el núcleo Rust y la webview;
- verificación de firmas de actualización y gestión de artefactos;
- inicio del juego, argumentos JVM, selección de Java y `servers.dat`;
- enlaces profundos, integración con la bandeja, acceso al portapapeles y apertura de enlaces y carpetas externas;
- configuración de seguridad, como CSP, capabilities de Tauri y permisos de archivos.

## Fuera de alcance

- Sitios, API, CDN y otros servicios en línea operados por FabiClient. Aquí no se publica autorización para realizar pruebas de seguridad ni un programa de recompensas; no escanees ni pruebes esos servicios sin autorización escrita por separado.
- Vulnerabilidades de servicios y catálogos de terceros (Modrinth, CurseForge, Microsoft, `mc-heads.net`): notifícalas a sus respectivos propietarios.
- Ingeniería social, phishing, acceso físico al dispositivo de otra persona o ataques contra empleados.
- Resultados de escáneres automáticos o linters sin impacto de seguridad demostrado.
- Escenarios que requieren que el atacante ya tenga privilegios de administrador o acceso a la cuenta del usuario en el equipo.
- Protecciones que nunca se hayan prometido; por ejemplo, FabiClient no puede impedir que una persona modifique sus propios archivos del juego.

## Versiones compatibles

Las correcciones de seguridad, cuando se publiquen, se incluirán en las versiones de FabiClient. Utiliza la más reciente de la página de [Releases de FabiClient](https://github.com/Fabi-Apps/FabiClient/releases).

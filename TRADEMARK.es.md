# Marcas comerciales e identidad de Millida

[English version: TRADEMARK.md](TRADEMARK.md)

**Aviso upstream:** Esta política heredada describe únicamente los nombres, las marcas y los recursos de marca originales de Millida. FabiClient es un fork independiente; no es propietario de las marcas de Millida, no habla en nombre de Millida ni implica su respaldo. El nombre y los servicios de FabiClient son independientes.

El código fuente de Millida Launcher se distribuye bajo la licencia **GPL-3.0-only** (archivo [LICENSE](LICENSE)). Esta licencia **no se aplica a la marca**: los derechos de autor y los derechos de marca son distintos; GPL solo concede derechos sobre el código.

## Qué no cubre GPL

Los siguientes materiales siguen siendo propiedad de Millida; no se conceden con la licencia del código:

- los nombres **«Millida»**, «Millida Launcher», «Millida Skins», «Millida Trade» y cualquier signo denominativo o gráfico que pueda confundirse con ellos;
- el logotipo (`public/millida-logo.svg`, `public/favicon.svg`) y los iconos de la aplicación en `src-tauri/icons/`;
- la capa distintiva `public/capes/millida.png`;
- las portadas, banners, imágenes de fondo y otros materiales gráficos de `public/bg/`, `public/hero-*.png` y ubicaciones similares;
- los nombres de dominio y el diseño de los sitios web de Millida.

Estos archivos están en el repositorio únicamente para que las compilaciones oficiales puedan generarse desde el código fuente tal cual. Su presencia en el árbol del proyecto no concede permiso para usarlos en productos derivados.

## Requisitos para los forks

Si haces un fork del proyecto y distribuyes tus propias compilaciones, puedes utilizar y modificar el código conforme a GPL-3.0. Sin embargo, debes:

1. **Cambiar el nombre.** El producto no puede llamarse «Millida», «Millida Launcher» ni algo parecido. Esto incluye el nombre de la aplicación, el identificador del paquete (`identifier` en `src-tauri/tauri.conf.json`), el nombre del ejecutable, el título de la ventana y las entradas del menú o del inicio automático.
2. **Cambiar la identidad visual.** Elimina o sustituye por elementos propios el logotipo, los iconos, el favicon, la capa distintiva y las imágenes de marca de la lista anterior.
3. **No afirmar afiliación.** No afirmes ni sugieras que tu compilación fue publicada, aprobada o respaldada por Millida, ni que es «oficial». Es válido decir «fork del proyecto Millida Launcher»: es una afirmación factual sobre el origen del código y no nos oponemos. En cambio, no se permite usar «Millida Launcher Pro» ni el logotipo de Millida en una página promocional.
4. **Usar tus propias claves y endpoints.** Las variables de compilación y las direcciones de los servicios de Millida nos pertenecen y están destinadas a las compilaciones oficiales:
   - `MILLIDA_MS_CLIENT_ID`: ID de cliente de la aplicación Microsoft Entra ID (Azure). Registra **tu propia** aplicación en Azure y configura su ID. No puedes usar el nuestro: está vinculado a nuestra organización, y utilizarlo para iniciar sesión desde un producto ajeno se consideraría un uso indebido.
   - `MILLIDA_DISCORD_APP_ID`: crea tu propia aplicación en Discord Developer Portal o desactiva Rich Presence.
   - `MILLIDA_API` y las direcciones relacionadas de API, CDN, proxy de CurseForge, skins, capas y actualizaciones: crea tus propios servicios o desactiva las funciones que los utilizan.

   Podemos bloquear sin previo aviso las solicitudes a la infraestructura de Millida que procedan de compilaciones no oficiales.

5. **Conservar los avisos de licencia.** Deben permanecer en tu fork los archivos `LICENSE`, `NOTICE`, `THIRD-PARTY.md` y este archivo (el texto de `TRADEMARK.md` describe nuestras marcas, no las tuyas; si quieres, añade una sección propia).

## Qué puedes hacer sin permiso adicional

- Mencionar Millida en textos como «basado en Millida Launcher», «compatible con Millida», comparaciones, reseñas, debates e informes de errores.
- Enlazar al repositorio y al sitio oficiales.
- Compilar el código sin modificar para uso personal, incluso con la marca original (sin distribuirlo).
- Distribuir parches y diferencias del proyecto.

## Si tienes dudas, pregunta

No queremos obstaculizar los forks; estas reglas tienen un único objetivo: que los usuarios sepan qué compilación están ejecutando y a quién deben acudir si algo falla. Si tu caso no está descrito arriba, escríbenos y lo hablaremos.

Notificaciones de derechos de autor y DMCA: [dmca@millida.net](mailto:dmca@millida.net); consulta [DMCA.es.md](DMCA.es.md).

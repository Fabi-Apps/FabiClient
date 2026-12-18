# Pipeline del mod FabiClient (Actions → CDN → launcher)

Cómo se compila, se publica y se descarga FabiClient Mod. El jar **no va
embebido en el launcher**: se descarga en caliente desde el CDN propio
(`cdn.fabiapps.us.ci/mod/...`), respaldado por el release fijo `mod-latest` de
`Fabi-Apps/FabiClient`.

## 1. Compilación (GitHub Actions)

Workflow: [`.github/workflows/build-fabianclient-mod.yml`](../.github/workflows/build-fabianclient-mod.yml)

- Descarga `https://cdn.millida.net/mod/variants.json` y selecciona las
  variantes cuyo rango de Minecraft se cruza con **1.8.8–26.4** (Fabric/Quilt,
  Forge y NeoForge; p. ej. `fabric-1.21.11`, `forge-1.8.9`, `neoforge-26.3`).
- Descarga cada jar base desde `https://cdn.millida.net/mod/<artifact>`, verifica
  su sha256 y aplica el rebranding de FabiClient:
  - Fabric: nombre, autores, descripción y contacto en `fabric.mod.json`;
  - Forge legacy: `mcmod.info` y `pack.mcmeta`;
  - Forge/NeoForge modernos: `META-INF/mods.toml` o
    `META-INF/neoforge.mods.toml` y `pack.mcmeta`;
  - superpone `icon.png`, `menu_logo.png`, `lang/*.json` e `i18n/*.json` de
    `millida-mod-decompiled/src/main/resources`.
- Empaqueta cada variante como
  `fabianclient-mod-<variante>-<versión>.jar` (por ejemplo
  `fabianclient-mod-fabric-1.21.11-0.3.35.jar`) y genera `variants.json` con
  `baseUrl: "https://cdn.fabiapps.us.ci/mod"`, los rangos `minecraft.from/to`,
  `loaders`, `javaMajor`, tamaño y sha256 de cada jar reconstruido.
- Sube el artefacto a la pestaña **Actions** y publica `mod-jars/*.jar` y
  `mod-jars/variants.json` como assets del release fijo **`mod-latest`** (se
  borra y recrea en cada build).

Disparadores:

| Disparador | Qué hace |
| --- | --- |
| `workflow_dispatch` | compila y actualiza `mod-latest` |
| push del tag `fmod-v*` | compila, actualiza `mod-latest` y adjunta los archivos al release de versión |

URLs estables (última compilación):

```
https://github.com/Fabi-Apps/FabiClient/releases/download/mod-latest/variants.json
https://github.com/Fabi-Apps/FabiClient/releases/download/mod-latest/fabianclient-mod-<variante>-<versión>.jar
```

Y a través del CDN de la web (`cdn.fabiapps.us.ci`, que reenvía esos nombres al
release `mod-latest`):

```
https://cdn.fabiapps.us.ci/mod/variants.json
https://cdn.fabiapps.us.ci/mod/fabianclient-mod-<variante>-<versión>.jar
```

## 2. Descarga por el launcher

El launcher (`src-tauri/src/engine/content/velo.rs`):

1. Lee `https://cdn.fabiapps.us.ci/mod/variants.json` (caché en disco de 1 h,
   archivo `loader-cache/fabi-mod-variants.json`); si el CDN falla, usa el mismo
   `variants.json` del release `mod-latest` de GitHub.
2. Busca la variante cuyo `loaders` incluye el cargador de la instancia
   (Fabric/Quilt, Forge o NeoForge) y cuyo rango `minecraft.from` (incluido) /
   `minecraft.to` (excluido) cubre la versión de Minecraft. Las versiones
   preliminares (snapshot/pre-release) no se ofrecen.
3. Construye la URL del jar solo sobre `https://cdn.fabiapps.us.ci/mod/` o el
   `mod-latest` de GitHub y valida nombre de artefacto, sha256 (64 hex) y tamaño.
4. Lo descarga a `mods/` con `download_checked_progress` (progreso en la cola de
   instalaciones, cancelable, sha256 + tamaño) y, solo tras el éxito, borra las
   versiones anteriores del mod.
5. La tarjeta «FabiClient Mod» de la pestaña Contenido muestra estado,
   actualización disponible, motivo si no hay variante, y un botón **Скачать**
   que abre el enlace directo al jar en el CDN.

## 3. Notas

- El launcher nunca lleva el jar dentro de sus recursos ni de su binario:
  si el mod cambia, basta con re-ejecutar el workflow; el launcher lo detecta
  al leer `variants.json` y ofrece «Обновить».
- La cobertura real depende de los artefactos publicados por Millida: Fabric
  comienza en 1.15.2, Forge cubre 1.8.8/1.8.9 en adelante y NeoForge desde
  1.20.4. No hay jar Fabric/Legacy Fabric para 1.8.x; el rango 1.8.8–26.4 se
  cubre con las variantes disponibles (los huecos sin build no se inventan).
- El jar se descarga solo desde los hosts permitidos tras verificar sha256 y
  tamaño; no se usa la firma minisign de Millida porque el jar se reconstruye.

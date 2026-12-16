# Pipeline del mod FabiClient (Actions → releases → launcher)

Cómo se compila, se publica y se descarga el mod de FabiClient. El jar **no va
embebido en el launcher**: se descarga en caliente desde los releases de este
mismo repositorio.

## 1. Compilación (GitHub Actions)

Workflow: [`.github/workflows/build-fabianclient-mod.yml`](../.github/workflows/build-fabianclient-mod.yml)

- Compila `fabianclient-mod/` (paquete `com.fabianclient`, Minecraft 1.21.11,
  Fabric, Java 21, Gradle 9.7.1).
- Renombra el jar al formato que el launcher sabe leer:
  `fabianclient-mod-<versión>+1.21.11.jar` (por ejemplo
  `fabianclient-mod-0.1.0+1.21.11.jar`).
- Sube el artefacto a la pestaña **Actions** (para descargarlo a mano hace falta
  sesión de GitHub: los artefactos de Actions siempre exigen autenticación).
- Publica el jar como **asset del release fijo `mod-latest`** (borra y recrea
  ese release en cada build). Los assets de releases SÍ son públicos.

Disparadores:

| Disparador | Qué hace |
| --- | --- |
| `workflow_dispatch` (botón "Run workflow") | compila y actualiza `mod-latest` |
| push del tag `fmod-v0.1.0` | compila, actualiza `mod-latest` y crea el release de versión `fmod-v0.1.0` |

Para publicar una versión nueva del mod:

```bash
# 1) subir mod_version en fabianclient-mod/gradle.properties
# 2) commit y tag
git tag fmod-v0.2.0 && git push origin fmod-v0.2.0
```

## 2. Descarga por el launcher

El launcher (`src-tauri/src/engine/content/velo.rs`) hace, por instancia Fabric:

1. Consulta `https://api.github.com/repos/fabianfamr/FabiClient/releases?per_page=30`
   (caché en disco de 1 h, archivo `loader-cache/fabi-mod-releases.json`).
2. De cada release toma solo los assets cuyo nombre empieza por
   `fabianclient-mod-` y termina en `<cliente>+<mc>.jar`, y cuya URL de descarga
   pertenece a `https://github.com/fabianfamr/FabiClient/releases/download/`.
3. Elige el jar estable para la versión de Minecraft de la instancia
   (un prerelease solo si no hay estable para esa versión).
4. Lo descarga a `mods/` verificando tamaño y, si GitHub lo entrega, sha256;
   después borra las versiones anteriores del mod.
5. La tarjeta «FabiClient Mod» de la pestaña Contenido muestra estado y
   actualización disponible.

URL estable (sin token, siempre la última compilación):

```
https://github.com/fabianfamr/FabiClient/releases/latest/download/fabianclient-mod-<versión>+1.21.11.jar
```

## 3. Notas

- El launcher nunca lleva el jar dentro de sus recursos ni de su binario:
  si el mod cambia, basta con re-ejecutar el workflow; el launcher lo
  detecta vía la API de releases y ofrece «Actualizar».
- El workflow de `fabi-client-mod` (fork de Velo, `build-client-mod.yml`,
  tags `mod-v*`) sigue existiendo y es independiente de este.
- Si GitHub API no responde, el estado de la tarjeta se muestra igual, solo
  sin la marca de actualización.

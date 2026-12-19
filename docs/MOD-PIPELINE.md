# FabiClient Mod pipeline (Actions → CDN → launcher)

This document describes the intended source build and the launcher's download contract. The mod JAR is not embedded in the launcher; published variants are served from `cdn.fabiapps.us.ci/mod/` and mirrored by the `mod-latest` GitHub release.

## Current publication status

The workflow is `.github/workflows/build-fabianclient-mod.yml`. It currently **fails closed**: it verifies the checked-in source tree and refuses to publish unless a valid local build project can be compiled. It must not download or rebrand prebuilt JARs from Millida or another upstream CDN.

A local Fabric Loom build was attempted, but the decompiled source is not currently a valid, complete build project. Loom reports:

```text
Javadoc provided by mod (fabric-content-registries-v0) must be have an intermediary source namespace
```

Earlier source compilation attempts also exposed invalid decompiler output. Therefore, the current workflow does not claim that a source-built release exists or that every Minecraft version from 1.7 through 26.4 is supported. Do not refresh `mod-latest` or `variants.json` with artifacts until the source build and each published variant have been verified.

Existing CDN/release assets may be leftovers from previous publication runs that repackaged upstream JARs. They are historical artifacts, not proof that the current checked-in source compiled into those JARs.

## Intended source-build requirements

Before re-enabling publication:

1. Restore or create a complete, reproducible build for the local source tree (including mappings, loader/API dependencies, resources, and version-specific adapters).
2. Build each supported loader/version from source; never copy an upstream JAR into the output and call it a FabiClient build.
3. Inspect each output's mod metadata and declare only the exact Minecraft range and loader it actually supports.
4. Generate `variants.json` from successful build outputs, recording artifact name, exact range/loaders, Java requirement, byte size, and SHA-256.
5. Test download and installation of each published artifact before updating `mod-latest` and the CDN manifest.

Legacy Fabric is a separate loader/API from modern Fabric. Its existence alone does not establish that FabiClient Mod has a compatible build. Do not advertise Legacy Fabric or any version range without a locally built JAR and verified metadata/hash for it.

## Launcher download contract

The launcher implementation is in `src-tauri/src/engine/content/fabi.rs`:

1. It reads `https://cdn.fabiapps.us.ci/mod/variants.json`, with the GitHub `mod-latest` manifest as a fallback, and caches valid metadata locally.
2. It selects a variant only when its loader and declared Minecraft range match the instance. Prerelease game versions are not inferred from a release range.
3. It accepts artifacts only from the FabiClient CDN or the fixed FabiClient GitHub release, validates the artifact name, SHA-256 and size, then downloads into the instance's `mods/` directory.
4. A failed or unsupported variant is not replaced with a guessed JAR. Existing local user mods are not treated as published FabiClient variants.

The expected URL shape, once a source-built release is published, is:

```text
https://cdn.fabiapps.us.ci/mod/variants.json
https://cdn.fabiapps.us.ci/mod/fabiclient-mod-<variant>-<version>.jar
```

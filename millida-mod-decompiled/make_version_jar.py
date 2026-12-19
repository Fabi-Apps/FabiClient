#!/usr/bin/env python3
"""
make_version_jar.py — Reempaqueta el jar universal 1.21.11 en artefactos
por versión y cargador (Legacy Fabric 1.7.10–1.13.2, Fabric 1.14.4–1.21.11 y
Quilt 1.14.4–1.21.11), además de generar el catálogo variants.json compatible
con fabi.rs del launcher.

Modos de uso:
  python3 make_version_jar.py --build --universal <jar> --out <dir> --loader <legacyfabric|fabric|quilt|all> [--version <mc>]
  python3 make_version_jar.py --manifest --jars-dir <dir> --out <variants.json> [--base-url <url>]
  python3 make_version_jar.py --list [--loader <legacyfabric|fabric|quilt|all>]

Convención de nombres (requerida por src-tauri/src/engine/content/fabi.rs):
  fabianclient-mod-<loader>-<mc>-<mod_version>.jar
  donde <loader> no contiene guiones: legacyfabric | fabric | quilt
"""
from __future__ import annotations

import argparse
import datetime
import hashlib
import json
import sys
import zipfile
from pathlib import Path
from typing import Any

BASE_DIR = Path(__file__).resolve().parent
FABRIC_MOD_JSON = BASE_DIR / "src/main/resources/fabric.mod.json"
DEFAULT_BASE_URL = "https://cdn.fabiapps.us.ci/mod"

# Rangos cerrados por la izquierda [from, to) para cubrir todas las versiones
# finales desde 1.7 hasta 1.21.11 sin huecos.
LEGACY_VERSIONS: list[tuple[str, str, str]] = [
    ("1.7.10", "1.7", "1.8"),
    ("1.8.9", "1.8", "1.9"),
    ("1.9.4", "1.9", "1.10"),
    ("1.10.2", "1.10", "1.11"),
    ("1.11.2", "1.11", "1.12"),
    ("1.12.2", "1.12", "1.13"),
    ("1.13.2", "1.13", "1.14"),
]

MODERN_VERSIONS: list[tuple[str, str, str]] = [
    ("1.14.4", "1.14", "1.15"),
    ("1.15.2", "1.15", "1.16"),
    ("1.16.5", "1.16", "1.17"),
    ("1.17.1", "1.17", "1.18"),
    ("1.18.2", "1.18", "1.19"),
    ("1.19.2", "1.19", "1.19.3"),
    ("1.19.4", "1.19.3", "1.20"),
    ("1.20.1", "1.20", "1.20.2"),
    ("1.20.2", "1.20.2", "1.20.3"),
    ("1.20.4", "1.20.3", "1.20.5"),
    ("1.20.6", "1.20.5", "1.21"),
    ("1.21.1", "1.21", "1.21.2"),
    ("1.21.2", "1.21.2", "1.21.3"),
    ("1.21.3", "1.21.3", "1.21.4"),
    ("1.21.4", "1.21.4", "1.21.5"),
    ("1.21.5", "1.21.5", "1.21.6"),
    ("1.21.6", "1.21.6", "1.21.7"),
    ("1.21.7", "1.21.7", "1.21.8"),
    ("1.21.8", "1.21.8", "1.21.9"),
    ("1.21.9", "1.21.9", "1.21.10"),
    ("1.21.10", "1.21.10", "1.21.11"),
    ("1.21.11", "1.21.11", "1.21.12"),
]


def build_matrix(loader_filter: str = "all", version_filter: str | None = None) -> list[dict[str, Any]]:
    """Devuelve la matriz ordenada de variantes (7 Legacy Fabric + 22 Fabric + 22 Quilt = 51)."""
    entries: list[dict[str, Any]] = []

    if loader_filter in ("all", "legacyfabric"):
        for mc, mc_from, mc_to in LEGACY_VERSIONS:
            entries.append({
                "id": f"legacyfabric-{mc}",
                "loader_key": "legacyfabric",
                "loaders": ["legacyfabric", "fabric", "legacy-fabric"],
                "mc": mc,
                "from": mc_from,
                "to": mc_to,
                "mode": "compat-legacy",
            })

    if loader_filter in ("all", "fabric"):
        for mc, mc_from, mc_to in MODERN_VERSIONS:
            entries.append({
                "id": f"fabric-{mc}",
                "loader_key": "fabric",
                "loaders": ["fabric"],
                "mc": mc,
                "from": mc_from,
                "to": mc_to,
                "mode": "source" if mc == "1.21.11" else "compat",
            })

    if loader_filter in ("all", "quilt"):
        for mc, mc_from, mc_to in MODERN_VERSIONS:
            entries.append({
                "id": f"quilt-{mc}",
                "loader_key": "quilt",
                "loaders": ["quilt"],
                "mc": mc,
                "from": mc_from,
                "to": mc_to,
                "mode": "compat-quilt",
            })

    if version_filter:
        entries = [e for e in entries if e["mc"] == version_filter]
    return entries


def read_mod_version(universal_jar: Path | None = None) -> str:
    if universal_jar and universal_jar.is_file():
        with zipfile.ZipFile(universal_jar) as z:
            if "fabric.mod.json" in z.namelist():
                fmj = json.loads(z.read("fabric.mod.json").decode("utf-8"))
                ver = str(fmj.get("version") or "").strip()
                if ver:
                    return ver
    fmj = json.loads(FABRIC_MOD_JSON.read_text(encoding="utf-8"))
    return str(fmj.get("version") or "0.0.0").strip()


def artifact_name(entry: dict[str, Any], mod_version: str) -> str:
    # fabi.rs exige prefijo "fabianclient-mod-" y un único "-" entre loader y mc.
    return f"fabianclient-mod-{entry['loader_key']}-{entry['mc']}-{mod_version}.jar"


def _java_requirement_for_mc(mc_version: str) -> str:
    """Devuelve la dependencia Java apropiada para una versión de Minecraft."""
    # 1.7.10–1.16.5: Java 8
    # 1.17–1.17.1: Java 16
    # 1.18–1.20.4: Java 17
    # 1.20.5+: Java 21
    major_minor = mc_version.split(".")[:2]
    if len(major_minor) < 2:
        return ">=8"
    major = int(major_minor[0])
    minor = int(major_minor[1])
    if major == 1:
        if minor <= 16:
            return ">=8"
        elif minor == 17:
            return ">=16"
        elif minor <= 20:
            # 1.18–1.20.4
            if minor == 20:
                # 1.20.x - check patch
                parts = mc_version.split(".")
                if len(parts) >= 3:
                    patch = int(parts[2])
                    if patch >= 5:
                        return ">=21"
                return ">=17"
            return ">=17"
        else:
            # 1.21+
            return ">=21"
    return ">=8"


def build_fabric_mod_json(base_fmj: dict[str, Any], entry: dict[str, Any]) -> dict[str, Any]:
    fmj = json.loads(json.dumps(base_fmj))
    depends = dict(fmj.get("depends") or {})
    depends["minecraft"] = f">={entry['from']} <{entry['to']}"
    depends["java"] = _java_requirement_for_mc(entry["mc"])

    if entry["loader_key"] == "legacyfabric":
        # Legacy Fabric no publica fabric-api estándar; el mod queda inerte pre-1.14
        # gracias a GameVersion.isPreIntermediary() / VersionGate.
        depends.pop("fabric-api", None)
        depends.setdefault("fabricloader", ">=0.15.0")
    else:
        depends.setdefault("fabricloader", ">=0.15.0")
        depends.setdefault("fabric-api", "*")

    fmj["depends"] = depends
    custom = dict(fmj.get("custom") or {})
    custom["fabiclientTarget"] = entry["mc"]
    custom["fabiclientLoader"] = entry["loader_key"]
    custom["fabiclientMode"] = entry["mode"]
    fmj["custom"] = custom
    return fmj


def build_quilt_mod_json(base_fmj: dict[str, Any], entry: dict[str, Any]) -> dict[str, Any]:
    contact = dict(base_fmj.get("contact") or {})
    authors = {str(a): "Author" for a in (base_fmj.get("authors") or ["FabiClient"])}
    entrypoints = base_fmj.get("entrypoints") or {}
    mc_range = f">={entry['from']} <{entry['to']}"
    java_req = _java_requirement_for_mc(entry["mc"])

    qmj: dict[str, Any] = {
        "schema_version": 1,
        "quilt_loader": {
            "group": "net.millida",
            "id": str(base_fmj.get("id") or "fabiclient"),
            "version": str(base_fmj.get("version") or "0.0.0"),
            "metadata": {
                "name": str(base_fmj.get("name") or "FabiClient"),
                "description": str(base_fmj.get("description") or ""),
                "contributors": authors,
                "contact": contact,
                "icon": str(base_fmj.get("icon") or "assets/millida/icon.png"),
                "license": str(base_fmj.get("license") or "All rights reserved"),
            },
            "intermediate_mappings": "net.fabricmc:intermediary",
            "entrypoints": entrypoints,
            "depends": [
                {"id": "quilt_loader", "versions": ">=0.20.0"},
                {"id": "minecraft", "versions": mc_range},
                {"id": "java", "versions": java_req},
            ],
            "jars": [j["file"] for j in (base_fmj.get("jars") or []) if isinstance(j, dict) and j.get("file")],
        },
        "mixin": list(base_fmj.get("mixins") or []),
        "minecraft": {"environment": str(base_fmj.get("environment") or "client")},
    }
    return qmj


def repack_jar(universal_jar: Path, out_path: Path, entry: dict[str, Any]) -> None:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(universal_jar, "r") as zin:
        base_fmj = json.loads(zin.read("fabric.mod.json").decode("utf-8"))
        new_fmj = build_fabric_mod_json(base_fmj, entry)
        fmj_bytes = (json.dumps(new_fmj, ensure_ascii=False, indent=2) + "\n").encode("utf-8")
        qmj_bytes = None
        if entry["loader_key"] == "quilt":
            qmj_bytes = (json.dumps(build_quilt_mod_json(base_fmj, entry), ensure_ascii=False, indent=2) + "\n").encode("utf-8")

        with zipfile.ZipFile(out_path, "w", compression=zipfile.ZIP_DEFLATED) as zout:
            wrote_fmj = False
            wrote_qmj = False
            for info in zin.infolist():
                if info.filename == "fabric.mod.json":
                    zout.writestr(info, fmj_bytes)
                    wrote_fmj = True
                elif info.filename == "quilt.mod.json":
                    if qmj_bytes is not None:
                        zout.writestr(info, qmj_bytes)
                        wrote_qmj = True
                else:
                    zout.writestr(info, zin.read(info.filename))
            if not wrote_fmj:
                zout.writestr("fabric.mod.json", fmj_bytes)
            if qmj_bytes is not None and not wrote_qmj:
                zout.writestr("quilt.mod.json", qmj_bytes)


def cmd_build(args: argparse.Namespace) -> int:
    universal_jar = Path(args.universal).resolve()
    if not universal_jar.is_file():
        print(f"ERROR: no existe el jar universal: {universal_jar}", file=sys.stderr)
        return 1

    out_dir = Path(args.out).resolve()
    out_dir.mkdir(parents=True, exist_ok=True)
    mod_version = read_mod_version(universal_jar)
    entries = build_matrix(args.loader, args.version)
    if not entries:
        print(f"ERROR: sin variantes para loader={args.loader} version={args.version}", file=sys.stderr)
        return 1

    for entry in entries:
        name = artifact_name(entry, mod_version)
        dest = out_dir / name
        repack_jar(universal_jar, dest, entry)
        size_mb = dest.stat().st_size / 1_000_000
        print(f">> [{entry['mode']}] {name} ({size_mb:.1f} MB) [{entry['from']}, {entry['to']})", file=sys.stderr)

    print(f">> OK: {len(entries)} jar(s) generados en {out_dir}", file=sys.stderr)
    return 0


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def cmd_manifest(args: argparse.Namespace) -> int:
    jars_dir = Path(args.jars_dir).resolve()
    out_path = Path(args.out).resolve()
    mod_version = args.mod_version or read_mod_version()
    entries = build_matrix("all", None)

    variants: list[dict[str, Any]] = []
    missing: list[str] = []
    for entry in entries:
        name = artifact_name(entry, mod_version)
        jar_path = jars_dir / name
        if not jar_path.is_file():
            missing.append(name)
            continue
        variants.append({
            "id": entry["id"],
            "loaders": entry["loaders"],
            "minecraft": {
                "from": entry["from"],
                "to": entry["to"],
            },
            "artifact": name,
            "sha256": sha256_file(jar_path),
            "size": jar_path.stat().st_size,
        })

    if missing and not args.allow_missing:
        print(f"ERROR: faltan {len(missing)} jars esperados: {missing[:10]}", file=sys.stderr)
        return 1
    if not variants:
        print("ERROR: no se encontró ningún jar de la matriz en", jars_dir, file=sys.stderr)
        return 1

    manifest = {
        "formatVersion": 1,
        "modId": "fabianclient",
        "comment": "Compilación multi-versión de FabiClient Mod (Legacy Fabric 1.7.10–1.13.2, Fabric 1.14.4–1.21.11 y Quilt 1.14.4–1.21.11) generada por GitHub Actions.",
        "version": mod_version,
        "baseUrl": args.base_url.rstrip("/"),
        "publishedAt": datetime.datetime.now(datetime.timezone.utc).isoformat().replace("+00:00", "Z"),
        "variants": variants,
    }
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f">> OK: {out_path} ({len(variants)} variantes)", file=sys.stderr)
    return 0


def cmd_list(args: argparse.Namespace) -> int:
    entries = build_matrix(args.loader, args.version)
    print(json.dumps(entries, ensure_ascii=False, indent=2))
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description="Empaquetador multi-versión para FabiClient Mod")
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_build = sub.add_parser("build", help="Genera jars reempaquetados para la matriz")
    p_build.add_argument("--universal", required=True, help="Ruta al jar universal 1.21.11")
    p_build.add_argument("--out", required=True, help="Directorio de salida")
    p_build.add_argument("--loader", default="all", choices=["all", "legacyfabric", "fabric", "quilt"])
    p_build.add_argument("--version", default=None, help="Filtrar una versión MC concreta (opcional)")
    p_build.set_defaults(func=cmd_build)

    p_manifest = sub.add_parser("manifest", help="Genera variants.json con todos los jars encontrados")
    p_manifest.add_argument("--jars-dir", required=True, help="Directorio que contiene los jars")
    p_manifest.add_argument("--out", required=True, help="Ruta de salida de variants.json")
    p_manifest.add_argument("--base-url", default=DEFAULT_BASE_URL)
    p_manifest.add_argument("--mod-version", default=None)
    p_manifest.add_argument("--allow-missing", action="store_true")
    p_manifest.set_defaults(func=cmd_manifest)

    p_list = sub.add_parser("list", help="Lista la matriz en JSON")
    p_list.add_argument("--loader", default="all", choices=["all", "legacyfabric", "fabric", "quilt"])
    p_list.add_argument("--version", default=None)
    p_list.set_defaults(func=cmd_list)

    args = parser.parse_args()
    return args.func(args)


if __name__ == "__main__":
    raise SystemExit(main())

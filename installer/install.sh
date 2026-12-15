#!/bin/sh
set -eu

base="https://launcher-storage.millida.net/setup"

fail() {
	echo "$1" >&2
	exit 1
}

os=$(uname -s 2>/dev/null || echo unknown)
arch=$(uname -m 2>/dev/null || echo unknown)

case "$os" in
Linux)
	case "$arch" in
	x86_64 | amd64) name="fabiclient-setup-linux-x86_64" ;;
	aarch64 | arm64) name="fabiclient-setup-linux-aarch64" ;;
	*) fail "FabiClient está compilado para x86_64 y ARM64, pero este equipo es $arch." ;;
	esac
	;;
Darwin)
	case "$arch" in
	arm64 | aarch64) name="fabiclient-setup-darwin-aarch64" ;;
	x86_64) name="fabiclient-setup-darwin-x86_64" ;;
	*) fail "Procesador de Mac desconocido: $arch." ;;
	esac
	;;
*)
	fail "Este sistema no es compatible: $os." ;;
esac

if command -v curl >/dev/null 2>&1; then
	fetch() { curl -fsSL --proto '=https' --tlsv1.2 -o "$2" "$1"; }
elif command -v wget >/dev/null 2>&1; then
	fetch() { wget -q --https-only -O "$2" "$1"; }
else
	fail "Se requiere curl o wget, pero ninguno está instalado."
fi

if command -v sha256sum >/dev/null 2>&1; then
	digest() { sha256sum "$1" | cut -d' ' -f1; }
elif command -v shasum >/dev/null 2>&1; then
	digest() { shasum -a 256 "$1" | cut -d' ' -f1; }
else
	fail "Se requiere sha256sum o shasum, pero ninguno está instalado."
fi

work=$(mktemp -d 2>/dev/null || mktemp -d -t fabiclient-setup)
trap 'rm -rf "$work"' EXIT INT TERM HUP

echo "Descargando el instalador de FabiClient..."
fetch "$base/$name" "$work/setup" || fail "No se pudo descargar el instalador. Verifica tu conexión a internet."
fetch "$base/$name.sha256" "$work/setup.sha256" || fail "No se pudo descargar la suma de verificación del instalador."

expected=$(cut -d' ' -f1 <"$work/setup.sha256")
actual=$(digest "$work/setup")
[ -n "$expected" ] || fail "La suma de verificación del instalador está vacía."
[ "$expected" = "$actual" ] || fail "El instalador se descargó dañado. Ejecuta la instalación nuevamente."

chmod +x "$work/setup"
"$work/setup"

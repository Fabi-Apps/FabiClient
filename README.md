# FabiClient Launcher

[English | Spanish version: README.es.md](README.es.md)

FabiClient is a desktop Minecraft launcher for Windows, macOS and Linux. It is developed in the public [Fabi-Apps/FabiClient repository](https://github.com/Fabi-Apps/FabiClient) and published builds are available on its [Releases page](https://github.com/Fabi-Apps/FabiClient/releases).

## Install

Download the asset for your operating system from the [latest FabiClient release](https://github.com/Fabi-Apps/FabiClient/releases/latest). Use only releases published by this repository.

<details>
<summary><b>Windows</b> — installer</summary>

Download and run `FabiClient-v<version>-instalador-windows.exe` from the release (for example, `FabiClient-v2.23.7-instalador-windows.exe`). This installer is not Authenticode-signed; Windows may show an unknown-publisher warning.

</details>

<details>
<summary><b>macOS</b> — disk image</summary>

Choose the disk image for your processor: `FabiClient-Launcher_<version>_x64.dmg` for Intel or `FabiClient-Launcher_<version>_aarch64.dmg` for Apple silicon. The macOS build is ad-hoc signed, not notarized by Apple; Gatekeeper may prevent it from opening. No FabiClient-specific Gatekeeper bypass instructions are published.

</details>

<details>
<summary><b>Linux</b> — AppImage, DEB or RPM</summary>

Choose an asset from the release: an `AppImage`, `.deb` or `.rpm` package. There is no FabiClient Flatpak package currently published.

</details>

The updater verifies release updates with the FabiApps signing key. See [CODE_SIGNING.md](CODE_SIGNING.md) for what is and is not signed. No FabiClient VirusTotal report or dedicated launcher download page is linked from this repository; use the Releases page above and do not treat any upstream project's download links or security claims as applying to FabiClient.

## FAQ

<details>
<summary><b>Is it free?</b></summary>

Yes. FabiClient releases are distributed without ads or additional installer software.
</details>

<details>
<summary><b>Do I need a paid Minecraft account?</b></summary>

A Microsoft account with a Minecraft license is required for licensed online play. The launcher also supports offline profiles; those do not provide access to Microsoft online services or Realms.
</details>

<details>
<summary><b>Do I need to install Java?</b></summary>

No. The launcher can download the required Java runtime.
</details>

<details>
<summary><b>Something does not work</b></summary>

Open an issue in the [FabiClient repository](https://github.com/Fabi-Apps/FabiClient/issues). Attach `logs/launcher-latest.log` from the instance folder, but remove any private information before posting.
</details>

## For developers

FabiClient uses a Rust core (Tauri 2) and a React interface. The source is licensed under [GPL-3.0-only](LICENSE). Third-party components and their separate licenses are listed in [THIRD-PARTY.md](THIRD-PARTY.md).

[Build from source](BUILDING.md) · [Architecture](ARCHITECTURE.md) · [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md) · [Upstream trademark notice](TRADEMARK.md)

FabiClient is an independent fork derived from the Millida Launcher source. We thank the Millida team and the [Millida Launcher project](https://github.com/millida/launcher/) for their upstream work and the source on which this project originated. This acknowledgement does not imply affiliation with or endorsement by Millida. Millida names, marks and original assets remain upstream property; see [TRADEMARK.md](TRADEMARK.md). FabiClient's project and services are separate.

## Copyright and DMCA

FabiClient has not published a separate DMCA contact. The upstream address [dmca@millida.net](mailto:dmca@millida.net) applies to claims concerning works owned by Millida; it is not FabiClient support. See [DMCA.md](DMCA.md) for that limited upstream context.

<sub>NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT. Minecraft is a trademark of Mojang Synergies AB / Microsoft; all rights to the game belong to their owners.</sub>

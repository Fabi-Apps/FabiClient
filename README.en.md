<p align="center">
  <img src=".github/readme/banner-en.png" alt="FabiClient: a Minecraft launcher with mods, skins and friends">
</p>

<p align="center">
  <a href="https://cdn.fabiapps.us.ci/launcher/dl/windows"><img src=".github/readme/download-windows-en.png" width="32%" alt="Download for Windows"></a>
  <a href="https://cdn.fabiapps.us.ci/launcher/dl/mac"><img src=".github/readme/download-macos-en.png" width="32%" alt="Download for macOS"></a>
  <a href="https://cdn.fabiapps.us.ci/launcher/dl/linux"><img src=".github/readme/download-linux-en.png" width="32%" alt="Download for Linux"></a>
</p>

<p align="center">
  <a href="https://github.com/Fabi-Apps/FabiClient/releases/latest"><img src="https://img.shields.io/github/v/release/Fabi-Apps/FabiClient?label=version&color=9B6BFF" alt="Latest version"></a>
  <a href="https://github.com/Fabi-Apps/FabiClient/releases"><img src="https://img.shields.io/badge/VirusTotal-0%20threats-2ea043" alt="VirusTotal scan"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-555" alt="License GPL-3.0"></a>
</p>

<p align="center">
  <a href="https://github.com/Fabi-Apps/FabiClient/releases"><img src=".github/readme/trust-virus-en.png" width="49%" alt="No viruses: every installer is checked by VirusTotal"></a>
  <img src=".github/readme/trust-account-en.png" width="49%" alt="Your account is safe: password entered only on Microsoft's site">
  <img src=".github/readme/trust-signed-en.png" width="49%" alt="Digitally signed: GlobalSign EV certificate">
  <a href="ARCHITECTURE.md"><img src=".github/readme/trust-open-en.png" width="49%" alt="Open source: you can check any line right here"></a>
</p>

<p align="center">
  <img src="screenshots/lobby.png" alt="FabiClient lobby">
</p>

| Instances | Catalog |
| :---: | :---: |
| <img src="screenshots/instancias.png" alt="My instances and modpacks"> | <img src="screenshots/catalogo.png" alt="Catalog of Modrinth and CurseForge mods and modpacks"> |
| **Wardrobe** | **Settings and customization** |
| <img src="screenshots/guardarropa.png" alt="Skins, capes and cosmetics"> | <img src="screenshots/ajustes.png" alt="Backgrounds, icons and launcher settings"> |

*English | Versión en español: [README.es.md](README.es.md)*

## Install

<details>
<summary><b>Windows</b>: <code>.exe</code> installer</summary>

1. Download and run the [Windows installer](https://cdn.fabiapps.us.ci/launcher/dl/windows). The launcher opens by itself.
2. If you see a blue window *"Windows protected your PC"*: click **"More info"**, then **"Run anyway"**.

The launcher updates itself.
</details>

<details>
<summary><b>macOS</b>: <code>.dmg</code> image or one command</summary>

Download the image from [cdn.fabiapps.us.ci/launcher/dl/mac](https://cdn.fabiapps.us.ci/launcher/dl/mac) and drag **FabiClient** to "Applications". If macOS says the app is "damaged", run this in Terminal:

```bash
chmod -R u+w "/Applications/FabiClient.app" && xattr -cr "/Applications/FabiClient.app"
```

Or install with one command and skip that step:

```bash
curl -fsSL https://YOUR-DOMAIN/setup/install.sh | sh
```
</details>

<details>
<summary><b>Linux</b>: Flatpak or one command</summary>

```bash
flatpak install --user https://YOUR-DOMAIN/fabiclient.flatpakref
```

Without Flatpak (AppImage with a menu shortcut):

```bash
curl -fsSL https://YOUR-DOMAIN/setup/install.sh | sh
```

Direct Linux download at [cdn.fabiapps.us.ci/launcher/dl/linux](https://cdn.fabiapps.us.ci/launcher/dl/linux). `.deb` and `.rpm` files are on the [Releases](https://github.com/Fabi-Apps/FabiClient/releases/latest) page.
</details>

## FAQ

<details>
<summary><b>Is it free?</b></summary>

Yes. There are no ads and no extra software in the installer.
</details>

<details>
<summary><b>Do I need a paid copy of Minecraft?</b></summary>

No. You can play with just a nickname. If you own the game, you sign in through the official Microsoft window. The launcher never sees your password.
</details>

<details>
<summary><b>Do I need to install Java?</b></summary>

No. The launcher downloads the right version itself.
</details>

<details>
<summary><b>My antivirus complains</b></summary>

Download only from the official [Releases](https://github.com/Fabi-Apps/FabiClient/releases) page of this repository or the official download links (`cdn.fabiapps.us.ci`). Anything else is not ours.
</details>

<details>
<summary><b>Something does not work</b></summary>

Open an *issue* in this repository or message us on Discord. Attach `logs/launcher-latest.log` from the instance folder to your report.
</details>

<details>
<summary><b>Why does the launcher have telemetry?</b></summary>

We want to detect crashes before players write to support and fix them faster. The data helps identify slow screens or errors occurring on specific loaders. Passwords, tokens, files and chat messages are never sent. You can turn it off in "Settings → Account → Usage statistics". The full list of what is sent and the code that sends it: [TELEMETRY.md](TELEMETRY.md).
</details>

<details>
<summary><b>How do I uninstall it?</b></summary>

Windows: "Settings" → "Apps". macOS: move it to the Trash. Flatpak: `flatpak uninstall io.github.fabiapps.fabiclient`.
</details>

## For developers

Rust core (Tauri 2) and a React interface. License: [GPL-3.0-only](LICENSE). Flag icons in the language picker: [Twemoji](https://github.com/jdecked/twemoji), CC-BY 4.0.

[How to build it yourself](BUILDING.md) · [Architecture](ARCHITECTURE.md) · [How to send a fix](CONTRIBUTING.md) · [Vulnerabilities](SECURITY.md) · [Name and logo](TRADEMARK.md)

<details>
<summary><b>Why the code is open</b></summary>

The launcher handles your Microsoft sign-in, the game files and network requests. The honest answer to "what does it do with my account" is to let you read all of the code. From January to June 2026, fake Minecraft clients [infected more than a hundred thousand machines](https://thehackernews.com/2026/08/weedhack-malware-spreads-via-fake.html) and stole exactly the Microsoft sign-in token.

- Official builds come only from the [releases](https://github.com/Fabi-Apps/FabiClient/releases) of this repository.
- We do not support third-party builds. You can still build the code for yourself.
- We accept fixes here, so every player gets them at once.
- GPL-3.0 gives you the right to fork. The brand, the keys and our services are not covered by it. See [TRADEMARK.md](TRADEMARK.md).

A fork needs its own name, its own icons and its own app registration in Azure (your own `CLIENT_ID`). Game installation, loaders, Java and Modrinth work without our servers. Custom sign-in, friends, skins and the CurseForge proxy use your own API.
</details>

## Copyright / DMCA

Copyright and DMCA takedown notices: see [DMCA.md](DMCA.md) for what a notice must contain.

<sub>NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT. Minecraft is a trademark of Mojang Synergies AB / Microsoft; all rights to the game belong to their owners.</sub>
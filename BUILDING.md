# Build FabiClient Launcher from source

Spanish version: [BUILDING.es.md](BUILDING.es.md)

## 1. Install the tools

<details open>
<summary><b>Windows 10/11</b></summary>

In PowerShell:

```powershell
winget install --id Git.Git -e
winget install --id Oven-sh.Bun -e
winget install --id Rustlang.Rustup -e
winget install --id Microsoft.VisualStudio.2022.BuildTools -e --override "--quiet --wait --add Microsoft.VisualStudio.Workload.VCTools --includeRecommended"
```

After installing, close and reopen PowerShell so it can find `bun` and `cargo`.

Windows 11 and most supported Windows 10 versions include WebView2. For a development machine without it, [install the Microsoft Runtime](https://developer.microsoft.com/microsoft-edge/webview2/).
</details>

<details>
<summary><b>macOS</b></summary>

```bash
xcode-select --install
curl -fsSL https://bun.sh/install | bash
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh
```
</details>

<details>
<summary><b>Linux (Debian, Ubuntu, Mint)</b></summary>

```bash
sudo apt-get install -y git curl libwebkit2gtk-4.1-dev libappindicator3-dev librsvg2-dev patchelf libxdo-dev libssl-dev build-essential file wget
curl -fsSL https://bun.sh/install | bash
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh
```

For other distributions, see the package names in the [Tauri prerequisites](https://tauri.app/start/prerequisites/#linux).
</details>

## 2. Clone and build

```bash
git clone https://github.com/Fabi-Apps/FabiClient.git
cd FabiClient
bun install
bun run tauri build
```

To build a published version, switch to its tag before building. Find current tags on the [FabiClient Releases page](https://github.com/Fabi-Apps/FabiClient/releases):

```bash
git checkout <release-tag>
```

The public release workflow is [.github/workflows/release.yml](.github/workflows/release.yml). It builds on GitHub Actions and publishes assets to the FabiClient repository.

## 3. Find the build output

| System | Output |
| --- | --- |
| Windows | `src-tauri/target/release/bundle/nsis/` (`FabiClient Launcher_<version>_x64-setup.exe`) |
| macOS | `src-tauri/target/release/bundle/dmg/` and `bundle/macos/FabiClient Launcher.app` |
| Linux | `src-tauri/target/release/bundle/` (`deb/`, `rpm/`, `appimage/`) |

To run it from source without installing: `bun run tauri dev`.

## Local and published builds

A local build uses the version in [`src-tauri/tauri.conf.json`](src-tauri/tauri.conf.json). Published builds are made by the release workflow and are available from the [GitHub Releases page](https://github.com/Fabi-Apps/FabiClient/releases). Update bundles use FabiApps signing artifacts; a local build will not have the release signing key.

The Windows installer is not Authenticode-signed by the current workflow. The macOS build is ad-hoc signed and is not notarized by Apple. Do not treat either as carrying the upstream Millida project's signatures or endorsements.

To keep a local build from being replaced by a release update, set its `version` in `src-tauri/tauri.conf.json` higher than the published version before building. The updater endpoints and public key are configured in that file.

## Check the published downloads

Download only from [FabiClient Releases](https://github.com/Fabi-Apps/FabiClient/releases). The release workflow and source tags are public. The project does not currently publish a separate VirusTotal report, Authenticode signature, or GitHub build-provenance attestation for the launcher installers. Update-signature artifacts are distinct from Windows Authenticode signatures.

## If the build fails

| Error | What to do |
| --- | --- |
| `linker 'link.exe' not found` | The C++ Build Tools are missing. Use the Windows command from step 1 |
| `bun` or `cargo` "is not recognized as a command" | Restart the terminal after installation |
| `webkit2gtk-4.1 not found` | The Linux packages from step 1 are missing |
| AppImage fails on `linuxdeploy` | Build only the DEB bundle: `bun run tauri build --bundles deb` |
| Something else | [Open an issue in FabiClient](https://github.com/Fabi-Apps/FabiClient/issues) and include the command output |

Want to contribute a fix? See [CONTRIBUTING.md](CONTRIBUTING.md). The code is derived from the upstream Millida Launcher under GPL-3.0-only; FabiClient's marks and Millida's marks are separate. See [TRADEMARK.md](TRADEMARK.md) for the upstream trademark notice.

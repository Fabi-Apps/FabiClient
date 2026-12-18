# Where FabiClient comes from and how to verify it

Spanish version: [SAFETY.es.md](SAFETY.es.md)

## In short

```
FabiClient source ──► GitHub Actions ──► FabiClient Releases ──► platform builds and updater
```

1. FabiClient source is public in [Fabi-Apps/FabiClient](https://github.com/Fabi-Apps/FabiClient). It is an independent fork derived from the upstream Millida Launcher; the upstream project's services, signatures and marks are not FabiClient services or endorsements.
2. The public [release workflow](.github/workflows/release.yml) builds published launcher releases on GitHub Actions from this repository.
3. Get published platform builds from [FabiClient Releases](https://github.com/Fabi-Apps/FabiClient/releases). The release workflow does not currently publish GitHub build-provenance attestations, and this repository does not link an independent VirusTotal report.
4. The updater obtains version manifests from the FabiClient API/CDN (`api.fabiapps.us.ci` and `cdn.fabiapps.us.ci`) and verifies update artifacts using the FabiApps minisign key configured in [tauri.conf.json](src-tauri/tauri.conf.json). This is separate from platform-code signing: the current Windows installer is not Authenticode-signed, and macOS builds are ad-hoc signed but not notarized by Apple.

## Verify and download

Download only from the [FabiClient Releases page](https://github.com/Fabi-Apps/FabiClient/releases). The repository source and release workflow are public, so you can inspect the code used to build the launcher or [build it yourself](BUILDING.md).

The current workflow does not Authenticode-sign the Windows installer or notarize macOS builds, and does not publish a GitHub provenance attestation or `SHA256SUMS` file. This repository does not link a FabiClient VirusTotal report. Do not treat upstream download links, signatures or scan results as belonging to FabiClient.

## What the launcher downloads and where it comes from

| What | Source | Verification or status |
| --- | --- | --- |
| FabiClient launcher and updates | [FabiClient Releases](https://github.com/Fabi-Apps/FabiClient/releases); version manifests from the FabiClient API/CDN | Updater signature checked with the FabiApps key ([selfupdate.rs](src-tauri/src/engine/core/selfupdate.rs)); no Authenticode signature on the Windows installer |
| Minecraft, Java, Fabric/Forge/NeoForge/Quilt | Official Mojang, Adoptium/Azul and loader sources | Hashes from their manifests or API responses |
| FabiClient Mod | `cdn.fabiapps.us.ci/mod`, with a fallback to the `mod-latest` release in [Fabi-Apps/FabiClient](https://github.com/Fabi-Apps/FabiClient/releases) | SHA-256 and exact file size from the variants manifest ([velo.rs](src-tauri/src/engine/content/velo.rs)) |
| Modrinth content | Modrinth and its CDN | Modrinth file hashes |
| CurseForge content | The configured catalog path; some legacy proxy integrations do not have a documented FabiClient service | Do not assume that upstream Millida services are operated by FabiClient; see the availability note below |
| Other upstream-dependent integrations | The original project had catalog-pack, cloud-sync, skin-service and voice-relay integrations | No equivalent FabiClient service is documented for these integrations; treat them as unavailable/unsupported in FabiClient unless a FabiClient release explicitly documents otherwise |

Minecraft, Mojang/Microsoft and third-party mod/catalog content is not owned by FabiClient. The launcher obtains it from the relevant providers; consult those providers' terms and policies.

## Account and file safety

| Concern | What happens | Where to check |
| --- | --- | --- |
| The launcher sees a Microsoft password | Sign-in uses Microsoft's device flow; the password is entered on Microsoft's site, not in the launcher | [microsoft.rs](src-tauri/src/engine/accounts/microsoft.rs) |
| A Microsoft game token is sent to FabiClient | The Microsoft game token is used with Microsoft/Mojang and by the game for licensed play. FabiClient account tokens are a separate credential for FabiClient API requests. | [microsoft.rs](src-tauri/src/engine/accounts/microsoft.rs), [session.rs](src-tauri/src/engine/accounts/session.rs) |
| A web page inside the launcher can read tokens | The webview works with account IDs; the Rust core keeps tokens in encrypted local storage and strips them from responses | [secrets.rs](src-tauri/src/secrets.rs), [session.rs](src-tauri/src/engine/accounts/session.rs) |
| The webview can browse files or run shell commands | Webview capabilities are restricted; filesystem operations go through core commands | [default.json](src-tauri/capabilities/default.json) |
| A modified updater artifact is installed | The updater checks the FabiApps signature before installing | [selfupdate.rs](src-tauri/src/engine/core/selfupdate.rs), public key in [tauri.conf.json](src-tauri/tauri.conf.json) |

Account tokens are stored locally in encrypted files ([secrets.rs](src-tauri/src/secrets.rs)). Encryption does not protect a computer that is already compromised.

## Upstream-derived features

FabiClient is derived from the Millida Launcher source under GPL-3.0-only, but it is a separate project. Millida owns its original marks and assets; see [TRADEMARK.md](TRADEMARK.md). A feature or service in the upstream project should not be assumed to be available, operated, or supported by FabiClient. In particular, no FabiClient equivalent is documented for the inherited cloud, original skin-service, voice-relay or prebuilt catalog-pack integrations.

For vulnerability-disclosure status, see [SECURITY.md](SECURITY.md). FabiClient has not published a private reporting channel.

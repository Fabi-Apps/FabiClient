// Where the installer gets the version list, and which URLs it counts as its own.
// Every URL from the manifest is checked against a host allow-list. Other hosts are rejected.
// The file itself is checked once more by signature in install.rs.
use url::{Host, Url};

/// Same key as the updater plugin in tauri.conf.json: the stub must not become a
/// second, weaker way to run code that the launcher itself would refuse.
// Public part of the signing key in base64 (minisign), the same as in tauri.conf.json. The private part is not here.
pub const PUBKEY: &str = "dW50cnVzdGVkIGNvbW1lbnQ6IG1pbmlzaWduIHB1YmxpYyBrZXk6IDNFNkY5RkY4QUREOUE4NzQKUldSMHFObXQrSjl2UHV4QlVxWldscTA5cGQ3b2JXcHZwdklRYjVVRWV4Rm9hVDl1Z2pUZDNoWkwK";

/// FabiApps firma con su propia clave (la misma de tauri.conf.json): el stub no
/// es una segunda forma mas debil de ejecutar codigo que el propio launcher
/// rechazaria.
/// GitHub solo cuenta para el repositorio publico de releases Fabi-Apps/FabiClient.
// Allow-list: host plus the required start of the path. The installer downloads nothing else.
const ALLOWED: &[(&str, &str)] = &[
    ("api.fabiapps.us.ci", "/"),
    ("cdn.fabiapps.us.ci", "/"),
    ("github.com", "/Fabi-Apps/FabiClient/releases/download/"),
    ("github.com", "/Fabi-Apps/FabiClient/releases/latest/download/"),
    ("release-assets.githubusercontent.com", "/github-production-release-asset"),
    ("objects.githubusercontent.com", "/github-production-release-asset"),
];

/// install.json is the first-install manifest and can be pinned to an older
/// build by hand; latest.json is the auto-update one and only serves as a
/// fallback, so a missing install.json never blocks new installs. Both live
/// under v2/ in api.fabiapps.us.ci.
///
/// The query is there for the edge in front of the CDN: a bare manifest URL it
/// serves from its own copy. A URL with a query goes to the origin.
///
/// The first source is the same list served by the CDN domain: two hosts, the
/// same bytes, checked with the same key.
pub const GITHUB_MANIFEST_URL: &str = "https://cdn.fabiapps.us.ci/v2/latest.json";

pub const MANIFEST_URLS: &[&str] = &[
    GITHUB_MANIFEST_URL,
    "https://api.fabiapps.us.ci/v2/install.json?from=setup",
    "https://api.fabiapps.us.ci/v2/latest.json?from=setup",
];

/// The keys of latest.json, which the release pipeline fills per target. A stub
/// built for a target with no key would install someone else's build.
#[cfg(all(windows, target_arch = "x86_64"))]
pub const PLATFORM_KEY: &str = "windows-x86_64";
#[cfg(all(target_os = "linux", target_arch = "x86_64"))]
pub const PLATFORM_KEY: &str = "linux-x86_64";
#[cfg(all(target_os = "linux", target_arch = "aarch64"))]
pub const PLATFORM_KEY: &str = "linux-aarch64";
#[cfg(all(target_os = "macos", target_arch = "aarch64"))]
pub const PLATFORM_KEY: &str = "darwin-aarch64";
#[cfg(all(target_os = "macos", target_arch = "x86_64"))]
pub const PLATFORM_KEY: &str = "darwin-x86_64";

#[cfg(not(any(
    all(windows, target_arch = "x86_64"),
    all(target_os = "linux", any(target_arch = "x86_64", target_arch = "aarch64")),
    all(target_os = "macos", any(target_arch = "aarch64", target_arch = "x86_64"))
)))]
compile_error!("el launcher no se compila para esta plataforma — no hay nada que instalar");

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Build {
    pub version: String,
    pub url: String,
    pub signature: String,
    /// The same bytes elsewhere (our CDN when `url` is on GitHub).
    pub mirror: Option<String>,
}

pub fn check_url(raw: &str) -> Result<Url, String> {
    let parsed = Url::parse(raw.trim()).map_err(|_| format!("dirección no válida: {}", raw))?;
    if parsed.scheme() != "https" {
        return Err(format!("la dirección no usa https: {}", raw));
    }
    if !parsed.username().is_empty() || parsed.password().is_some() {
        return Err(format!("la dirección contiene usuario o contraseña: {}", raw));
    }
    if parsed.port().is_some() {
        return Err(format!("dirección con puerto no estándar: {}", raw));
    }
    let Some(Host::Domain(host)) = parsed.host() else {
        return Err(format!("la dirección no pertenece a nuestros servidores: {}", raw));
    };
    let host = host.to_ascii_lowercase();
    let allowed = ALLOWED
        .iter()
        .any(|(name, prefix)| *name == host && parsed.path().starts_with(prefix));
    if !allowed {
        return Err(format!("la dirección no pertenece a nuestros servidores: {}", raw));
    }
    Ok(parsed)
}

pub fn parse(doc: &str) -> Result<Build, String> {
    let value: serde_json::Value =
        serde_json::from_str(doc).map_err(|e| format!("no se pudo analizar la lista de compilaciones: {}", e))?;
    let version = value["version"].as_str().unwrap_or("").trim().trim_start_matches('v').to_string();
    if version.is_empty() {
        return Err("falta la versión en la lista de compilaciones".into());
    }
    let entry = &value["platforms"][PLATFORM_KEY];
    let url = entry["url"].as_str().unwrap_or("").trim().to_string();
    let signature = entry["signature"].as_str().unwrap_or("").trim().to_string();
    if url.is_empty() || signature.is_empty() {
        return Err(format!("no hay compilación disponible para {} en la lista", PLATFORM_KEY));
    }
    check_url(&url)?;
    let mirror = entry["mirror"].as_str().map(str::trim).filter(|m| check_url(m).is_ok()).map(str::to_string);
    Ok(Build { version, url, signature, mirror })
}

#[cfg(test)]
mod tests {
    use super::*;

    /// The stub must never install a build meant for another platform: the
    /// manifest is one document with an entry per key.
    #[test]
    fn parse_ignores_other_platforms() {
        let other = if PLATFORM_KEY == "linux-x86_64" { "windows-x86_64" } else { "linux-x86_64" };
        let doc = format!(
            r#"{{"version":"1.0.9","platforms":{{"{}":{{"url":"https://launcher-storage.millida.net/a","signature":"c2ln"}}}}}}"#,
            other
        );
        assert!(
            parse(&doc).is_err(),
            "una compilación de otra plataforma debe rechazarse, si no el instalador descargaría un archivo no ejecutable"
        );
    }

    /// The root manifests are not served for new installs: the stub reads only
    /// the channel of its own key.
    #[test]
    fn manifests_come_from_the_v2_channel() {
        // A release asset on GitHub is written by the release pipeline with the
        // current key.
        for url in MANIFEST_URLS.iter().filter(|u| **u != GITHUB_MANIFEST_URL) {
            assert!(
                url.contains("/v2/"),
                "la fuente {} está fuera del canal v2 — está firmada con otra clave",
                url
            );
        }
    }

    /// The key is baked into the stub and never updated. Drift from
    /// tauri.conf.json and the stub installs nothing, with no way to ship a fix.
    #[test]
    fn pubkey_matches_launcher_config() {
        let config = include_str!("../../src-tauri/tauri.conf.json");
        let value: serde_json::Value = serde_json::from_str(config).expect("tauri.conf.json debe poder leerse");
        let launcher = value["plugins"]["updater"]["pubkey"].as_str().expect("falta la clave en la configuración del launcher");
        assert_eq!(
            launcher, PUBKEY,
            "la clave del instalador no coincide con la clave de actualización automática — el instalador dejará de funcionar"
        );
    }

    fn doc(url: &str) -> String {
        format!(
            r#"{{"version":"1.0.9","platforms":{{"{}":{{"url":"{}","signature":"c2ln"}}}}}}"#,
            PLATFORM_KEY, url
        )
    }

    #[test]
    fn url_verdicts() {
        let cases: &[(&str, bool)] = &[
            ("https://api.fabiapps.us.ci/2.23.3/windows-x86_64/a-setup.exe", true),
            ("https://cdn.fabiapps.us.ci/releases/2.23.3/a-setup.exe", true),
            ("https://cdn.fabiapps.us.ci.evil.example/a-setup.exe", false),
            ("https://api.fabiapps.us.ci:8443/a.exe", false),
            ("https://API.FABIAPPS.US.CI/a.exe", true),
            ("http://api.fabiapps.us.ci/a.exe", false),
            ("https://evil.example/a.exe", false),
            ("https://api.fabiapps.us.ci.evil.example/a.exe", false),
            ("https://user:pass@api.fabiapps.us.ci/a.exe", false),
            ("https://127.0.0.1/a.exe", false),
            ("https://[::1]/a.exe", false),
            ("https://github.com/Fabi-Apps/FabiClient/releases/download/v2.23.6/a-setup.exe", true),
            ("https://github.com/Fabi-Apps/FabiClient/releases/latest/download/latest.json", true),
            ("https://github.com/someone/launcher/releases/latest/download/latest.json", false),
            ("https://github.com/someone/launcher/releases/download/v1/a-setup.exe", false),
            ("https://github.com/fabianfamr/launcher/releases/download/v2.0.203/a-setup.exe", false),
            ("https://github.com/Fabi-Apps/FabiClient/raw/main/a.exe", false),
            ("https://release-assets.githubusercontent.com/github-production-release-asset/1/x?sig=1", true),
            ("https://objects.githubusercontent.com/github-production-release-asset-2e65be/1/x", true),
            ("https://objects.githubusercontent.com/other/x.exe", false),
            ("https://raw.githubusercontent.com/fabianfamr/launcher/main/a.exe", false),
            ("file:///C:/a.exe", false),
            ("no es dirección", false),
        ];
        for (raw, expected) in cases {
            assert_eq!(
                check_url(raw).is_ok(),
                *expected,
                "la dirección {} debió ser {}, de lo contrario el instalador ejecutaría archivos fuera de nuestros servidores",
                raw,
                if *expected { "aceptada" } else { "rechazada" }
            );
        }
    }

    #[test]
    fn parse_takes_own_platform_build() {
        let b = parse(&doc("https://api.fabiapps.us.ci/1.0.9/x/a-setup.exe"))
            .expect("el manifiesto debe analizarse correctamente");
        assert_eq!(b.version, "1.0.9", "la versión se toma del manifiesto");
        assert_eq!(b.signature, "c2ln", "la firma se toma del manifiesto");
    }

    #[test]
    fn parse_keeps_cdn_mirror_of_github_build() {
        let doc = format!(
            r#"{{"version":"2.0.203","platforms":{{"{}":{{"url":"https://github.com/Fabi-Apps/FabiClient/releases/download/v2.0.203/a-setup.exe","mirror":"https://cdn.fabiapps.us.ci/2.0.203/x/a-setup.exe","signature":"c2ln"}}}}}}"#,
            PLATFORM_KEY
        );
        let b = parse(&doc).expect("el manifiesto de GitHub debe analizarse correctamente");
        assert_eq!(b.mirror.as_deref(), Some("https://cdn.fabiapps.us.ci/2.0.203/x/a-setup.exe"));
        let evil = doc.replace("https://cdn.fabiapps.us.ci/2.0.203/x/a-setup.exe", "https://evil.example/a.exe");
        assert_eq!(parse(&evil).expect("un espejo externo no rompe la dirección principal").mirror, None, "el espejo de un host ajeno se descarta");
    }

    #[test]
    fn parse_rejects_foreign_host() {
        assert!(
            parse(&doc("https://evil.example/a.exe")).is_err(),
            "un manifiesto con una dirección ajena debe rechazarse por completo, no solo al descargar"
        );
    }

    #[test]
    fn parse_rejects_missing_pieces() {
        let cases = [
            format!(r#"{{"platforms":{{"{}":{{"url":"https://millida.net/launcher/a","signature":"c2ln"}}}}}}"#, PLATFORM_KEY),
            r#"{"version":"1.0.9","platforms":{"solaris-sparc":{"url":"https://millida.net/launcher/a","signature":"c2ln"}}}"#.to_string(),
            format!(r#"{{"version":"1.0.9","platforms":{{"{}":{{"url":"https://millida.net/launcher/a"}}}}}}"#, PLATFORM_KEY),
            "no es json".to_string(),
        ];
        for case in cases {
            assert!(parse(&case).is_err(), "un manifiesto incompleto debe rechazarse: {}", case);
        }
    }
}

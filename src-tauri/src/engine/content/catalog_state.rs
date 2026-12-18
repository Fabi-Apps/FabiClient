// Single catalog state file (`.fabiclient/catalog-state.json`): the filters the
// player left on screen plus the per-section verification of the catalog API
// (`/catalog/sections`, `/catalog/listing` and `/catalog/facets`).
use crate::engine::*;
use serde::{Deserialize, Serialize};
use serde_json::Value;
use std::path::Path;
use std::sync::Mutex;
use std::time::Instant;

pub const CATALOG_STATE_FILE: &str = "catalog-state.json";
pub const CATALOG_STATE_FORMAT: u32 = 1;
pub const CATALOG_API_BASE: &str = "https://api.fabiapps.us.ci/v2";

const LISTING_SAMPLE: u32 = 5;
const DEFAULT_SECTIONS: [&str; 9] = [
    "all",
    "mods",
    "modpacks",
    "texture-packs",
    "shaders",
    "data-packs",
    "maps",
    "plugins",
    "server-packs",
];

static CATALOG_STATE_LOCK: Mutex<()> = Mutex::new(());

fn lock() -> std::sync::MutexGuard<'static, ()> {
    CATALOG_STATE_LOCK.lock().unwrap_or_else(|e| e.into_inner())
}

fn catalog_format() -> u32 {
    CATALOG_STATE_FORMAT
}

fn now_iso() -> String {
    chrono::Utc::now().to_rfc3339_opts(chrono::SecondsFormat::Millis, true)
}

/// Filters of one catalog store (`site` = Resources, `server` = hosting panel).
#[derive(Clone, Debug, Default, Serialize, Deserialize, PartialEq, Eq)]
#[serde(rename_all = "camelCase")]
pub struct CatalogFilters {
    #[serde(default)]
    pub section: Option<String>,
    #[serde(default)]
    pub version: Option<String>,
    #[serde(default)]
    pub loader: Option<String>,
    #[serde(default)]
    pub category: Option<String>,
    #[serde(default)]
    pub q: String,
    #[serde(default)]
    pub sort: Option<String>,
    #[serde(default)]
    pub access: Option<String>,
    #[serde(rename = "use", default)]
    pub use_filter: Option<String>,
    #[serde(default)]
    pub price: Option<String>,
    #[serde(default)]
    pub side: Option<String>,
}

fn clean_text(value: Option<String>, max: usize) -> Option<String> {
    let raw = value?;
    let mut out = String::new();
    for ch in raw.trim().chars() {
        if ch.is_control() {
            continue;
        }
        if out.chars().count() >= max {
            break;
        }
        out.push(ch);
    }
    let out = out.trim().to_string();
    if out.is_empty() {
        None
    } else {
        Some(out)
    }
}

fn valid_slug(slug: &str) -> bool {
    !slug.is_empty()
        && slug.len() <= 32
        && slug
            .bytes()
            .all(|b| b.is_ascii_lowercase() || b.is_ascii_digit() || b == b'-')
}

fn clean_slug(value: Option<String>) -> Option<String> {
    let slug = clean_text(value, 32)?.to_ascii_lowercase();
    if valid_slug(&slug) {
        Some(slug)
    } else {
        None
    }
}

fn one_of(value: Option<String>, allowed: &[&str]) -> Option<String> {
    let value = value?.trim().to_ascii_lowercase();
    allowed.contains(&value.as_str()).then_some(value)
}

impl CatalogFilters {
    pub fn cleaned(self) -> Self {
        Self {
            section: clean_slug(self.section),
            version: clean_text(self.version, 64),
            loader: clean_text(self.loader, 64),
            category: clean_text(self.category, 64),
            q: clean_text(Some(self.q), 160).unwrap_or_default(),
            sort: one_of(self.sort, &["relevance", "recommended", "popular", "follows", "new", "updated"]),
            access: one_of(self.access, &["all", "premium", "free", "ru"]),
            use_filter: clean_text(self.use_filter, 64),
            price: one_of(self.price, &["free", "paid"]),
            side: one_of(self.side, &["client"]),
        }
    }
}

#[derive(Clone, Debug, Default, Serialize, Deserialize, PartialEq, Eq)]
#[serde(rename_all = "camelCase")]
pub struct CatalogUiState {
    #[serde(default)]
    pub site: CatalogFilters,
    #[serde(default)]
    pub server: CatalogFilters,
}

impl CatalogUiState {
    pub fn cleaned(self) -> Self {
        Self {
            site: self.site.cleaned(),
            server: self.server.cleaned(),
        }
    }
}

#[derive(Clone, Debug, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct FirstCatalogItem {
    pub slug: String,
    pub title: String,
    #[serde(default)]
    pub section: Option<String>,
}

#[derive(Clone, Debug, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct ListingCheck {
    pub ok: bool,
    pub duration_ms: u64,
    pub error: Option<String>,
    pub total: Option<u64>,
    pub page: Option<u64>,
    pub per_page: Option<u64>,
    pub first_items: Vec<FirstCatalogItem>,
}

#[derive(Clone, Debug, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct FacetsCheck {
    pub ok: bool,
    pub duration_ms: u64,
    pub error: Option<String>,
    pub versions: Option<u64>,
    pub loaders: Option<u64>,
    pub categories: Option<u64>,
    pub uses: Option<u64>,
}

#[derive(Clone, Debug, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct SectionCheck {
    pub section: String,
    pub reported_items: Option<u64>,
    pub total: Option<u64>,
    pub success_rate: f64,
    pub requests: u32,
    pub succeeded: u32,
    pub failed: u32,
    pub errors: Vec<String>,
    pub first_items: Vec<FirstCatalogItem>,
    pub listing: ListingCheck,
    pub facets: FacetsCheck,
}

#[derive(Clone, Debug, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct SectionsCheck {
    pub ok: bool,
    pub duration_ms: u64,
    pub error: Option<String>,
    pub count: u32,
}

#[derive(Clone, Debug, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct CatalogVerification {
    pub ok: bool,
    pub api_base: String,
    pub started_at: String,
    pub finished_at: String,
    pub duration_ms: u64,
    pub requests: u32,
    pub succeeded: u32,
    pub failed: u32,
    pub success_rate: f64,
    pub errors: Vec<String>,
    pub sections_check: SectionsCheck,
    pub sections: Vec<SectionCheck>,
}

#[derive(Clone, Debug, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct CatalogStateFile {
    #[serde(default = "catalog_format")]
    pub format_version: u32,
    #[serde(default)]
    pub updated_at: String,
    #[serde(default)]
    pub state_updated_at: Option<String>,
    #[serde(default)]
    pub state: CatalogUiState,
    #[serde(default)]
    pub verification: Option<CatalogVerification>,
}

impl Default for CatalogStateFile {
    fn default() -> Self {
        Self {
            format_version: CATALOG_STATE_FORMAT,
            updated_at: String::new(),
            state_updated_at: None,
            state: CatalogUiState::default(),
            verification: None,
        }
    }
}

pub fn catalog_state_path() -> std::path::PathBuf {
    data_dir().join(CATALOG_STATE_FILE)
}

fn read_state_at(path: &Path) -> CatalogStateFile {
    let Ok(raw) = std::fs::read_to_string(path) else {
        return CatalogStateFile::default();
    };
    serde_json::from_str::<CatalogStateFile>(&raw)
        .map(|mut file| {
            file.format_version = CATALOG_STATE_FORMAT;
            file.state = file.state.cleaned();
            file
        })
        .unwrap_or_default()
}

fn save_state_at(path: &Path, state: CatalogUiState) -> Result<CatalogStateFile, String> {
    let mut file = read_state_at(path);
    file.format_version = CATALOG_STATE_FORMAT;
    file.state = state.cleaned();
    let now = now_iso();
    file.updated_at = now.clone();
    file.state_updated_at = Some(now);
    write_json_atomic(path, &file)?;
    Ok(file)
}

fn store_verification_at(
    path: &Path,
    verification: CatalogVerification,
    finished_at: &str,
) -> Result<CatalogStateFile, String> {
    let mut file = read_state_at(path);
    file.format_version = CATALOG_STATE_FORMAT;
    file.updated_at = finished_at.to_string();
    file.verification = Some(verification);
    write_json_atomic(path, &file)?;
    Ok(file)
}

pub fn catalog_state() -> CatalogStateFile {
    let _g = lock();
    read_state_at(&catalog_state_path())
}

pub fn catalog_state_save(state: CatalogUiState) -> Result<CatalogStateFile, String> {
    let _g = lock();
    save_state_at(&catalog_state_path(), state)
}

fn rate(succeeded: u32, total: u32) -> f64 {
    if total == 0 {
        0.0
    } else {
        ((succeeded as f64 * 1000.0) / total as f64).round() / 10.0
    }
}

async fn fetch_catalog(path: &str) -> Result<Value, String> {
    millida_api_auth(path.to_string(), "GET".to_string(), None).await
}

fn parse_sections(value: &Value) -> Result<Vec<(String, Option<u64>)>, String> {
    let items = value
        .as_array()
        .ok_or_else(|| "respuesta de /catalog/sections no es una lista".to_string())?;
    let mut out: Vec<(String, Option<u64>)> = Vec::new();
    for item in items {
        let Some(slug) = item
            .get("section")
            .and_then(Value::as_str)
            .map(str::trim)
            .filter(|s| valid_slug(s))
        else {
            continue;
        };
        if out.iter().any(|(known, _)| known == slug) {
            continue;
        }
        let reported = item.get("items").and_then(Value::as_u64);
        out.push((slug.to_string(), reported));
    }
    if out.is_empty() {
        return Err("respuesta de /catalog/sections vacía o sin secciones válidas".into());
    }
    Ok(out)
}

struct ListingParsed {
    total: Option<u64>,
    page: Option<u64>,
    per_page: Option<u64>,
    first_items: Vec<FirstCatalogItem>,
}

fn parse_listing(value: &Value) -> Result<ListingParsed, String> {
    let obj = value
        .as_object()
        .ok_or_else(|| "respuesta de /catalog/listing no es un objeto".to_string())?;
    let items = obj
        .get("items")
        .and_then(Value::as_array)
        .ok_or_else(|| "respuesta de /catalog/listing sin lista de elementos".to_string())?;
    let mut first_items = Vec::new();
    for item in items.iter().take(LISTING_SAMPLE as usize) {
        let Some(slug) = item
            .get("slug")
            .and_then(Value::as_str)
            .map(str::trim)
            .filter(|s| !s.is_empty())
        else {
            continue;
        };
        let title = item.get("title").and_then(Value::as_str).unwrap_or(slug);
        let section = item.get("section").and_then(Value::as_str).map(str::to_string);
        first_items.push(FirstCatalogItem {
            slug: slug.to_string(),
            title: title.to_string(),
            section,
        });
    }
    Ok(ListingParsed {
        total: obj.get("total").and_then(Value::as_u64),
        page: obj.get("page").and_then(Value::as_u64),
        per_page: obj.get("perPage").and_then(Value::as_u64),
        first_items,
    })
}

struct FacetsParsed {
    versions: Option<u64>,
    loaders: Option<u64>,
    categories: Option<u64>,
    uses: Option<u64>,
}

fn parse_facets(value: &Value) -> Result<FacetsParsed, String> {
    let obj = value
        .as_object()
        .ok_or_else(|| "respuesta de /catalog/facets no es un objeto".to_string())?;
    let count = |key: &str| {
        obj.get(key)
            .and_then(Value::as_array)
            .map(|list| list.len() as u64)
    };
    let parsed = FacetsParsed {
        versions: count("versions"),
        loaders: count("loaders"),
        categories: count("categories"),
        uses: count("uses"),
    };
    if parsed.versions.is_none()
        && parsed.loaders.is_none()
        && parsed.categories.is_none()
        && parsed.uses.is_none()
    {
        return Err("respuesta de /catalog/facets sin listas reconocibles".into());
    }
    Ok(parsed)
}

async fn verify_catalog() -> CatalogVerification {
    let started = Instant::now();
    let started_at = now_iso();
    let mut requests = 0u32;
    let mut succeeded = 0u32;
    let mut failed = 0u32;
    let mut errors: Vec<String> = Vec::new();

    let sections_started = Instant::now();
    requests += 1;
    let sections_result = fetch_catalog("/catalog/sections").await;
    let sections_duration = sections_started.elapsed().as_millis() as u64;
    let sections_check;
    let mut listed: Vec<(String, Option<u64>)> = Vec::new();
    match sections_result {
        Ok(value) => match parse_sections(&value) {
            Ok(items) => {
                succeeded += 1;
                sections_check = SectionsCheck {
                    ok: true,
                    duration_ms: sections_duration,
                    error: None,
                    count: items.len() as u32,
                };
                listed = items;
            }
            Err(err) => {
                failed += 1;
                errors.push(format!("/catalog/sections: {err}"));
                sections_check = SectionsCheck {
                    ok: false,
                    duration_ms: sections_duration,
                    error: Some(err),
                    count: 0,
                };
            }
        },
        Err(err) => {
            failed += 1;
            errors.push(format!("/catalog/sections: {err}"));
            sections_check = SectionsCheck {
                ok: false,
                duration_ms: sections_duration,
                error: Some(err),
                count: 0,
            };
        }
    }

    // `all` is a catalog section too (it is not listed by /catalog/sections).
    let mut targets: Vec<(String, Option<u64>)> = Vec::new();
    if listed.iter().any(|(slug, _)| slug == "all") {
        targets.extend(listed.iter().cloned());
    } else {
        targets.push(("all".to_string(), None));
        targets.extend(listed.iter().cloned());
    }
    if targets.len() == 1 && targets[0].0 == "all" && !sections_check.ok {
        targets.clear();
        for slug in DEFAULT_SECTIONS {
            targets.push((slug.to_string(), None));
        }
    }

    let mut sections = Vec::with_capacity(targets.len());
    for (slug, reported_items) in targets {
        let mut section_errors = Vec::new();

        let listing_path = format!("/catalog/listing?section={slug}&page=1&perPage={LISTING_SAMPLE}");
        let listing_started = Instant::now();
        requests += 1;
        let listing = match fetch_catalog(&listing_path).await {
            Ok(value) => match parse_listing(&value) {
                Ok(parsed) => {
                    succeeded += 1;
                    ListingCheck {
                        ok: true,
                        duration_ms: listing_started.elapsed().as_millis() as u64,
                        error: None,
                        total: parsed.total,
                        page: parsed.page,
                        per_page: parsed.per_page,
                        first_items: parsed.first_items,
                    }
                }
                Err(err) => {
                    failed += 1;
                    section_errors.push(format!("{listing_path}: {err}"));
                    ListingCheck {
                        ok: false,
                        duration_ms: listing_started.elapsed().as_millis() as u64,
                        error: Some(err),
                        total: None,
                        page: None,
                        per_page: None,
                        first_items: Vec::new(),
                    }
                }
            },
            Err(err) => {
                failed += 1;
                section_errors.push(format!("{listing_path}: {err}"));
                ListingCheck {
                    ok: false,
                    duration_ms: listing_started.elapsed().as_millis() as u64,
                    error: Some(err),
                    total: None,
                    page: None,
                    per_page: None,
                    first_items: Vec::new(),
                }
            }
        };

        let facets_path = format!("/catalog/facets?section={slug}");
        let facets_started = Instant::now();
        requests += 1;
        let facets = match fetch_catalog(&facets_path).await {
            Ok(value) => match parse_facets(&value) {
                Ok(parsed) => {
                    succeeded += 1;
                    FacetsCheck {
                        ok: true,
                        duration_ms: facets_started.elapsed().as_millis() as u64,
                        error: None,
                        versions: parsed.versions,
                        loaders: parsed.loaders,
                        categories: parsed.categories,
                        uses: parsed.uses,
                    }
                }
                Err(err) => {
                    failed += 1;
                    section_errors.push(format!("{facets_path}: {err}"));
                    FacetsCheck {
                        ok: false,
                        duration_ms: facets_started.elapsed().as_millis() as u64,
                        error: Some(err),
                        versions: None,
                        loaders: None,
                        categories: None,
                        uses: None,
                    }
                }
            },
            Err(err) => {
                failed += 1;
                section_errors.push(format!("{facets_path}: {err}"));
                FacetsCheck {
                    ok: false,
                    duration_ms: facets_started.elapsed().as_millis() as u64,
                    error: Some(err),
                    versions: None,
                    loaders: None,
                    categories: None,
                    uses: None,
                }
            }
        };

        let section_succeeded = u32::from(listing.ok) + u32::from(facets.ok);
        let section_failed = 2 - section_succeeded;
        errors.extend(section_errors.iter().cloned());
        sections.push(SectionCheck {
            section: slug,
            reported_items,
            total: listing.total,
            success_rate: rate(section_succeeded, 2),
            requests: 2,
            succeeded: section_succeeded,
            failed: section_failed,
            errors: section_errors,
            first_items: listing.first_items.clone(),
            listing,
            facets,
        });
    }

    CatalogVerification {
        ok: failed == 0 && succeeded > 0,
        api_base: CATALOG_API_BASE.to_string(),
        started_at,
        finished_at: now_iso(),
        duration_ms: started.elapsed().as_millis() as u64,
        requests,
        succeeded,
        failed,
        success_rate: rate(succeeded, requests),
        errors,
        sections_check,
        sections,
    }
}

pub async fn catalog_state_verify() -> Result<CatalogStateFile, String> {
    let verification = verify_catalog().await;
    let finished_at = verification.finished_at.clone();
    let _g = lock();
    store_verification_at(&catalog_state_path(), verification, &finished_at)
}

#[cfg(test)]
mod tests {
    use super::*;
    use serde_json::json;

    #[test]
    fn success_rate_is_percent_with_one_decimal() {
        assert_eq!(rate(0, 0), 0.0);
        assert_eq!(rate(3, 3), 100.0);
        assert_eq!(rate(2, 3), 66.7);
        assert_eq!(rate(1, 2), 50.0);
    }

    #[test]
    fn filters_are_cleaned_and_use_key_roundtrips() {
        let dirty = CatalogFilters {
            section: Some(" MODS ".into()),
            version: Some(" 1.21.11 ".into()),
            loader: None,
            category: Some("performance".into()),
            q: "  sodium ".into(),
            sort: Some("popular".into()),
            access: Some("free".into()),
            use_filter: Some("hud".into()),
            price: Some("free".into()),
            side: Some("client".into()),
        };
        let clean = dirty.cleaned();
        assert_eq!(clean.section.as_deref(), Some("mods"));
        assert_eq!(clean.version.as_deref(), Some("1.21.11"));
        assert_eq!(clean.q, "sodium");
        assert_eq!(clean.use_filter.as_deref(), Some("hud"));

        let json = serde_json::to_value(&clean).unwrap();
        assert_eq!(json["use"], "hud");
        assert!(json.get("use_filter").is_none());
        let back: CatalogFilters = serde_json::from_value(json).unwrap();
        assert_eq!(back, clean);

        let rejected = CatalogFilters {
            section: Some("bad slug!".into()),
            sort: Some("unknown".into()),
            access: Some("gold".into()),
            price: Some("gratis".into()),
            side: Some("server".into()),
            ..Default::default()
        }
        .cleaned();
        assert!(rejected.section.is_none());
        assert!(rejected.sort.is_none());
        assert!(rejected.access.is_none());
        assert!(rejected.price.is_none());
        assert!(rejected.side.is_none());
    }

    #[test]
    fn sections_parser_requires_valid_non_empty_list() {
        let list = json!([
            { "section": "mods", "items": 9160 },
            { "section": "mods", "items": 1 },
            { "section": "BAD!", "items": 9 },
            { "section": "maps", "items": 3636 }
        ]);
        let parsed = parse_sections(&list).unwrap();
        assert_eq!(parsed, vec![("mods".to_string(), Some(9160)), ("maps".to_string(), Some(3636))]);

        assert!(parse_sections(&json!([])).is_err());
        assert!(parse_sections(&json!({ "section": "mods" })).is_err());
        assert!(parse_sections(&json!([{ "section": "BAD!" }])).is_err());
    }

    #[test]
    fn listing_and_facets_parsers_keep_totals_and_first_items() {
        let listing = json!({
            "section": "mods",
            "total": 9160,
            "page": 1,
            "perPage": 5,
            "items": [
                { "slug": "sodium", "title": "Sodium", "section": "mods" },
                { "slug": "lithium", "title": "Lithium", "section": "mods" },
                { "slug": "iris", "title": "Iris", "section": "mods" },
                { "slug": "ferrite-core", "title": "FerriteCore", "section": "mods" },
                { "slug": "starlight", "title": "Starlight", "section": "mods" },
                { "slug": "sixth", "title": "Sixth", "section": "mods" }
            ]
        });
        let parsed = parse_listing(&listing).unwrap();
        assert_eq!(parsed.total, Some(9160));
        assert_eq!(parsed.page, Some(1));
        assert_eq!(parsed.per_page, Some(5));
        assert_eq!(parsed.first_items.len(), 5);
        assert_eq!(parsed.first_items[0].slug, "sodium");
        assert_eq!(parsed.first_items[0].title, "Sodium");
        assert_eq!(parsed.first_items[0].section.as_deref(), Some("mods"));
        assert!(parse_listing(&json!({ "total": 1 })).is_err());

        let facets = json!({
            "section": "mods",
            "versions": [{ "value": "1.21.11" }, { "value": "1.21.10" }],
            "loaders": [{ "value": "fabric" }],
            "categories": [],
            "uses": [{ "value": "hud" }]
        });
        let parsed = parse_facets(&facets).unwrap();
        assert_eq!(parsed.versions, Some(2));
        assert_eq!(parsed.loaders, Some(1));
        assert_eq!(parsed.categories, Some(0));
        assert_eq!(parsed.uses, Some(1));
        assert!(parse_facets(&json!({})).is_err());
        assert!(parse_facets(&json!([])).is_err());
    }

    #[test]
    fn state_file_roundtrips_and_keeps_saved_state_when_verifying() {
        let path = std::env::temp_dir().join(format!(
            "fabiclient-catalog-state-{}-{}.json",
            std::process::id(),
            std::time::SystemTime::now()
                .duration_since(std::time::UNIX_EPOCH)
                .map(|d| d.as_nanos())
                .unwrap_or(0)
        ));
        let state = CatalogUiState {
            site: CatalogFilters {
                section: Some("mods".into()),
                version: Some("1.21.11".into()),
                loader: Some("fabric".into()),
                q: "sodium".into(),
                sort: Some("relevance".into()),
                access: Some("free".into()),
                price: Some("free".into()),
                side: Some("client".into()),
                ..Default::default()
            },
            server: CatalogFilters::default(),
        };
        let saved = save_state_at(&path, state.clone()).unwrap();
        assert_eq!(saved.state, state);
        assert!(saved.state_updated_at.is_some());
        assert!(saved.verification.is_none());

        let verification = CatalogVerification {
            ok: true,
            api_base: CATALOG_API_BASE.into(),
            started_at: "2026-12-17T10:00:00.000Z".into(),
            finished_at: "2026-12-17T10:00:01.000Z".into(),
            duration_ms: 1000,
            requests: 3,
            succeeded: 3,
            failed: 0,
            success_rate: 100.0,
            errors: Vec::new(),
            sections_check: SectionsCheck {
                ok: true,
                duration_ms: 100,
                error: None,
                count: 1,
            },
            sections: Vec::new(),
        };
        let stored =
            store_verification_at(&path, verification, "2026-12-17T10:00:01.000Z").unwrap();
        assert_eq!(stored.state, state);
        assert_eq!(stored.state_updated_at, saved.state_updated_at);
        assert!(stored.verification.is_some());

        let reread = read_state_at(&path);
        assert_eq!(reread.state, state);
        assert_eq!(reread.format_version, CATALOG_STATE_FORMAT);
        assert_eq!(
            reread.verification.as_ref().map(|v| v.success_rate),
            Some(100.0)
        );
        let _ = std::fs::remove_file(&path);
    }

    #[tokio::test]
    #[ignore = "live network: checks the real catalog API sections, listing and facets"]
    async fn live_catalog_verification_smoke() {
        let file = catalog_state_verify()
            .await
            .expect("catalog_state_verify must write the single state file");
        let verification = file.verification.expect("verification must be stored");
        assert!(catalog_state_path().exists(), "catalog-state.json was not created");
        assert!(
            verification.sections_check.ok,
            "sections check failed: {}",
            verification.sections_check.error.clone().unwrap_or_default()
        );
        assert_eq!(verification.sections.len(), DEFAULT_SECTIONS.len());
        for expected in DEFAULT_SECTIONS {
            assert!(
                verification.sections.iter().any(|s| s.section == expected),
                "missing section {expected} in verification"
            );
        }
        assert!(verification.ok, "catalog verification failed: {:?}", verification.errors);
        assert!(verification.success_rate > 0.0);
        println!(
            "{} verified {} sections, {} requests, {}%, total mods {}",
            catalog_state_path().display(),
            verification.sections.len(),
            verification.requests,
            verification.success_rate,
            verification
                .sections
                .iter()
                .find(|s| s.section == "mods")
                .and_then(|s| s.total)
                .unwrap_or_default()
        );
    }
}

/*
 * Catalog UI state + single verification file (`.fabiclient/catalog-state.json`).
 *
 * The core owns the file: saved filters for both catalog stores (`site` = Resources,
 * `server` = hosting panel) and the per-section check of `/catalog/sections`,
 * `/catalog/listing` and `/catalog/facets`. This module hydrates the stores from
 * that file, mirrors changes back with a short debounce and asks the core for a
 * fresh verification when the stored one is missing or old.
 */
import {
  catalogState as readCatalogState,
  catalogStateSave,
  catalogStateVerify,
  type CatalogFiltersState,
  type CatalogStateFile,
  type CatalogUiState,
} from '../../ipc/commands'
import { hasTauri } from '../../ipc/tauri'
import { ALL_CATEGORIES, useMods } from '../../state/mods'
import { SITE_SECTIONS, SERVER_SECTIONS, sectionBySlug } from './site'
import type { SiteSection, SiteSlug } from './site'
import { useServerSite, useSite } from './siteStore'
import type { SiteAccess, SiteSort, SiteState } from './siteStore'
import type { CatalogSortId, PriceFilter, SideFilter } from './sections'

const SORTS: CatalogSortId[] = ['relevance', 'recommended', 'popular', 'follows', 'new', 'updated']
const ACCESS: SiteAccess[] = ['all', 'premium', 'free', 'ru']
const SAVE_DEBOUNCE_MS = 600
const VERIFY_TTL_MS = 6 * 60 * 60 * 1000

let initPromise: Promise<void> | null = null
let restoredOnce = false

function cleanText(value: unknown, max: number): string | null {
  if (typeof value !== 'string') return null
  const text = Array.from(value.trim().replace(/[\u0000-\u001f\u007f]/g, ''))
    .slice(0, max)
    .join('')
    .trim()
  return text || null
}

/** True once after the saved filters were put back, so SiteCatalog keeps them on first mount. */
export function consumeCatalogRestored(): boolean {
  const once = restoredOnce
  restoredOnce = false
  return once
}

function snapshot(state: SiteState): CatalogFiltersState {
  return {
    section: state.section,
    version: state.version,
    loader: state.loader,
    category: state.category,
    q: state.q,
    sort: state.sort,
    access: state.access,
    use: state.use,
    price: state.price,
    side: state.side,
  }
}

function currentState(): CatalogUiState {
  return {
    site: snapshot(useSite.getState()),
    server: snapshot(useServerSite.getState()),
  }
}

function filterPatch(raw: CatalogFiltersState | undefined, sections: SiteSection[]): Partial<SiteState> {
  if (!raw) return {}
  const patch: Partial<SiteState> = {}
  const allowed = sections.map((s) => s.slug)
  if (raw.section && allowed.includes(raw.section as SiteSlug)) patch.section = raw.section as SiteSlug
  patch.version = cleanText(raw.version, 64)
  patch.loader = cleanText(raw.loader, 64)
  patch.category = cleanText(raw.category, 64)
  patch.q = cleanText(raw.q, 160) ?? ''
  if (raw.sort && (SORTS as string[]).includes(raw.sort)) patch.sort = raw.sort as SiteSort
  if (raw.access && (ACCESS as string[]).includes(raw.access)) patch.access = raw.access as SiteAccess
  patch.use = cleanText(raw.use, 64)
  patch.price = raw.price === 'free' || raw.price === 'paid' ? (raw.price as PriceFilter) : null
  patch.side = raw.side === 'client' ? (raw.side as SideFilter) : null
  return patch
}

function restoreFile(file: CatalogStateFile): void {
  if (!file.stateUpdatedAt || !file.state || typeof file.state !== 'object') return
  const site = filterPatch(file.state.site, SITE_SECTIONS)
  const server = filterPatch(file.state.server, SERVER_SECTIONS)
  useSite.setState(site)
  useServerSite.setState(server)
  if (site.section) {
    const sec = sectionBySlug(site.section)
    if (sec && SITE_SECTIONS.some((s) => s.slug === site.section)) {
      useMods.getState().set({ modTab: sec.kind, fCats: [], fCat: ALL_CATEGORIES, count: '' })
      void useMods.getState().refreshInstalled()
    }
  }
  restoredOnce = true
}

function needsVerification(file: CatalogStateFile): boolean {
  const finished = file.verification?.finishedAt
  if (!finished || !file.verification?.ok) return true
  const at = Date.parse(finished)
  if (!Number.isFinite(at)) return true
  return Date.now() - at > VERIFY_TTL_MS
}

let saveTimer: ReturnType<typeof setTimeout> | null = null
let lastSaved = ''
let saving = false
let saveDirty = false
let subscribed = false

function scheduleSave(delay: number): void {
  if (saveTimer) clearTimeout(saveTimer)
  saveTimer = setTimeout(() => {
    saveTimer = null
    void flushCatalogSave()
  }, delay)
}

function queueSave(): void {
  const next = currentState()
  const json = JSON.stringify(next)
  if (json === lastSaved) return
  saveDirty = true
  scheduleSave(SAVE_DEBOUNCE_MS)
}

async function flushCatalogSave(): Promise<void> {
  if (saving) {
    scheduleSave(SAVE_DEBOUNCE_MS)
    return
  }
  if (!saveDirty) return
  const next = currentState()
  const json = JSON.stringify(next)
  if (json === lastSaved) {
    saveDirty = false
    return
  }
  saving = true
  saveDirty = false
  try {
    await catalogStateSave(next)
    lastSaved = json
  } catch {
    // Offline or core unavailable: keep the state marked dirty for the next change/pagehide.
    saveDirty = true
  } finally {
    saving = false
    if (saveDirty) scheduleSave(SAVE_DEBOUNCE_MS)
  }
}

function flushNow(): void {
  if (saveTimer) {
    clearTimeout(saveTimer)
    saveTimer = null
  }
  void flushCatalogSave()
}

async function runInit(): Promise<void> {
  if (!hasTauri() || subscribed) return
  const file = await readCatalogState().catch(() => null)
  if (file) restoreFile(file)
  lastSaved = JSON.stringify(currentState())

  if (!subscribed) {
    subscribed = true
    const changed = (state: SiteState, prev: SiteState) =>
      JSON.stringify(snapshot(state)) !== JSON.stringify(snapshot(prev))
    useSite.subscribe((state, prev) => {
      if (changed(state, prev)) queueSave()
    })
    useServerSite.subscribe((state, prev) => {
      if (changed(state, prev)) queueSave()
    })
    window.addEventListener('pagehide', flushNow)
    document.addEventListener('visibilitychange', () => {
      if (document.visibilityState === 'hidden') flushNow()
    })
  }

  if (!file || needsVerification(file)) {
    void catalogStateVerify().catch(() => {})
  }
}

export function initCatalogState(): Promise<void> {
  if (!initPromise) {
    initPromise = runInit().catch(() => {})
  }
  return initPromise
}

import { splitVariantCode, variantCode, variantTitles } from './variantNames'
import { idbGet, idbSet } from './idbCache'
import { api, hasMillidaAccount } from './api'
import type { Quote } from './money'
import { siteUrl } from './siteUrl'
import { getAccount, lookOwner, useAccounts } from '../state/accounts'
import { wornPlayerKey } from './wornKey'
import { forgetWorn, noteTexture, noteWorn } from './lookHint'
import { getLocale } from '../i18n'
import { mcTextures } from '../ipc/commands'
import { hasTauri } from '../ipc/tauri'

export type SkinSource = 'millida' | 'mojang'

export interface GameProfile {
  uuid: string
  uuidDashed: string
  name: string
  model: string
  skinUrl: string | null
  capeUrl: string | null
  accountNick?: string | null
  publicSlug?: string | null
  nameConflict?: boolean
}

/// «Лицензия» без аккаунта Microsoft означает, что скин не берётся ниоткуда, и
/// в игре остаётся Стив. Настройку могла записать прошлая версия или совет
/// поддержки, поэтому выбор проверяется при каждом чтении, а не только при клике.
export function skinSource(): SkinSource {
  const a = getAccount()
  const licensed = !!a && a.kind === 'microsoft'
  const stored = localStorage.getItem('m-skin-source')
  if (stored === 'millida') return stored
  if (stored === 'mojang') return licensed ? stored : 'millida'
  return licensed ? 'mojang' : 'millida'
}

export function setSkinSource(v: SkinSource) {
  localStorage.setItem('m-skin-source', v)
}

export type SkinTarget = 'both' | 'license' | 'millida'

export function skinTarget(): SkinTarget {
  const stored = localStorage.getItem('m-skin-target')
  return stored === 'license' || stored === 'millida' ? stored : 'both'
}

export function setSkinTarget(v: SkinTarget) {
  localStorage.setItem('m-skin-target', v)
}

export function millidaSkinsActive(): boolean {
  return skinSource() === 'millida' && hasMillidaAccount()
}

export function gameProfile(): Promise<GameProfile> {
  return api<GameProfile>('/launcher/game-profile')
}

export interface AppliedTexture {
  skinUrl: string | null
  capeUrl: string | null
  model: string
}

const TEXTURE_ATTEMPTS = 3

/**
 * Версия образа: растёт при любой смене скина, плаща или вещей. Лобби по ней
 * грузит свежую картинку мимо кэша — адрес скина на аккаунте бывает тем же,
 * и в лобби оставался старый скин (владелец 23.09.2026).
 */
export const LOOK_EVENT = 'm-look-changed'
export let lookVersion = 0
/** Растёт только при смене скина или плаща: смена одних вещей картинку скина мимо кэша не качает. */
export let textureVersion = 0
export function bumpLook(texture = false): void {
  lookVersion = Date.now()
  if (texture) textureVersion = lookVersion
  window.dispatchEvent(new Event(LOOK_EVENT))
}
const who = () => lookOwner()

const LOCAL_WORN_PREFIX = 'm-local-worn:'
const LOCAL_LOOK_PREFIX = 'm-local-look:'

export function hasLocalWorn(owner: string = who()): boolean {
  try {
    return localStorage.getItem(LOCAL_WORN_PREFIX + (owner || 'default')) !== null
  } catch {
    return false
  }
}

export function loadLocalWorn(owner: string = who()): WornCosmetic[] {
  try {
    const raw = localStorage.getItem(LOCAL_WORN_PREFIX + (owner || 'default'))
    if (!raw) return []
    const parsed = JSON.parse(raw)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

export function saveLocalWorn(owner: string, items: WornCosmetic[]): void {
  try {
    localStorage.setItem(LOCAL_WORN_PREFIX + (owner || 'default'), JSON.stringify(items))
  } catch {}
}

export interface LocalLookPatch {
  skinUrl?: string | null
  capeUrl?: string | null
  model?: string
}

export function loadLocalLook(owner: string = who()): LocalLookPatch | null {
  try {
    const raw = localStorage.getItem(LOCAL_LOOK_PREFIX + (owner || 'default'))
    if (!raw) return null
    const parsed = JSON.parse(raw)
    return parsed && typeof parsed === 'object' ? (parsed as LocalLookPatch) : null
  } catch {
    return null
  }
}

export function saveLocalLook(owner: string, patch: LocalLookPatch): LocalLookPatch {
  const cur = loadLocalLook(owner) ?? {}
  const next: LocalLookPatch = { ...cur, ...patch }
  try {
    localStorage.setItem(LOCAL_LOOK_PREFIX + (owner || 'default'), JSON.stringify(next))
  } catch {}
  return next
}

/** Скин или плащ применён: лобби надевает ответ сразу (lib/lookHint), не перечитывая гардероб. */
const texturePut = (p: Promise<AppliedTexture>): Promise<AppliedTexture> =>
  p.then((r) => {
    const owner = who()
    const saved = saveLocalLook(owner, { skinUrl: r.skinUrl, capeUrl: r.capeUrl, model: r.model })
    noteTexture(r, owner)
    bumpLook(true)
    void syncLookToStore(saved)
    return r
  })

/// A rejected upload is the user's skin lost, so anything that is not a verdict
/// on the request itself (auth, validation) is worth another try.
const worthRetry = (e: unknown) => !/unauthorized|http 4\d\d/i.test(String(e))

export async function uploadTexture(
  type: 'skin' | 'cape',
  pngBase64: string | null,
  slim = false,
  name?: string,
): Promise<AppliedTexture> {
  let last: unknown
  for (let attempt = 1; attempt <= TEXTURE_ATTEMPTS; attempt++) {
    try {
      return await texturePut(
        api<AppliedTexture>('/launcher/game-texture', {
          method: 'POST',
          body: JSON.stringify({ type, pngBase64, slim, name }),
        }),
      )
    } catch (e) {
      last = e
      if (!worthRetry(e) || attempt === TEXTURE_ATTEMPTS) break
      await new Promise((r) => setTimeout(r, 800 * attempt))
    }
  }
  throw last
}

export interface WardrobeItem {
  id: string
  kind: 'skin' | 'cape'
  name: string
  url: string
  model: string
  source: string
  createdAt: string
}

export interface Wardrobe {
  items: WardrobeItem[]
  active: AppliedTexture
}

export function loadWardrobe(): Promise<Wardrobe> {
  return api<Wardrobe>('/launcher/wardrobe')
}

export function addToWardrobe(input: {
  kind: 'skin' | 'cape'
  name: string
  pngBase64: string
  slim?: boolean
  source?: string
}): Promise<WardrobeItem> {
  return api<WardrobeItem>('/launcher/wardrobe', { method: 'POST', body: JSON.stringify(input) })
}

export function applyWardrobeItem(id: string): Promise<AppliedTexture> {
  return texturePut(api<AppliedTexture>('/launcher/wardrobe/' + encodeURIComponent(id) + '/apply', { method: 'POST' }))
}

export function removeWardrobeItem(id: string): Promise<unknown> {
  return api('/launcher/wardrobe/' + encodeURIComponent(id), { method: 'DELETE' })
}

export interface RewardItem {
  code: string
  title: string
  task: string
  hint: string
  unit: 'count' | 'seconds'
  goal: number
  progress: number
  done: boolean
  claimed: boolean
  capeUrl: string | null
}

export function loadRewards(): Promise<{ items: RewardItem[] }> {
  return api<{ items: RewardItem[] }>('/launcher/rewards')
}

export function claimReward(code: string): Promise<RewardItem> {
  return api<RewardItem>('/launcher/rewards/' + encodeURIComponent(code) + '/claim', { method: 'POST' })
}

/// Каталог плащей Millida. Свои плащи грузить больше нельзя — плащ можно только
/// получить: либо он есть на лицензии Mojang, либо открыт в каталоге Millida.
/// Закрытые плащи каталог тоже отдаёт (unlocked=false) — их видно затемнёнными
/// вместе с условием, иначе непонятно, ради чего играть.
export interface CapeCatalogItem {
  id: string
  name: string
  url: string
  rarity?: string
  /// Текст условия: «Наиграть 10 часов», «Купить любой хостинг».
  requirement?: string
  requirementCode?: string
  unlocked?: boolean
  /// 0..100 — насколько условие выполнено.
  progress?: number
  progressCurrent?: number
  progressTarget?: number
  progressUnit?: string
}

export function loadCapeCatalog(): Promise<CapeCatalogItem[]> {
  return api<CapeCatalogItem[]>('/launcher/wardrobe/capes/catalog')
}

export interface MojangCape {
  id: string
  name: string
  url: string
}

/// Открыт без входа: плащи Mojang видны и тем, у кого ещё нет аккаунта Millida.
export function loadMojangCapes(): Promise<{ items: MojangCape[] }> {
  return api<{ items: MojangCape[] }>('/launcher/wardrobe/capes/mojang')
}

/// Плащ каталога надевается по идентификатору карточки: PNG подставляет сервер,
/// клиент его не отправляет вовсе — плащ выдаёт сервер, а не файл на диске.
export function applyCatalogCape(id: string): Promise<AppliedTexture> {
  // Как и прочие смены текстуры: лобби надевает ответ сразу, а не держит старый плащ из подсказки.
  return texturePut(api<AppliedTexture>('/launcher/wardrobe/capes/' + encodeURIComponent(id) + '/apply', { method: 'POST' }))
}

/// Вещь мода: то, что игрок носит в самой игре, а не в профиле. Картинку рисует
/// пайплайн мода, поэтому лаунчер показывает готовый PNG, а не крутит модель.
export interface CosmeticItem {
  id: string
  name: string
  slot: string
  /// Идентификатор геометрии: по нему берётся модель для показа на фигуре.
  model?: string
  /// Адрес картинки вещи — той самой, что рисует мод.
  texture?: string
  /// Карта свечения: неоновые вещи рисуют цвет ею, а не основной картинкой —
  /// без неё на фигуре они выходят чёрными.
  emissive?: string
  access: string
  channel?: string
  /// Вещь на обкатке: её видно только команде.
  staffOnly?: boolean
  /// Цена в рубинах. Пусто у бесплатных и у тех, что открывает подписка.
  priceRubies?: number
  preview?: string
  /// Имя клипа, который показывает вещь: у многих их несколько.
  animation?: string
  /// Цвета вещи. У половины каталога их несколько, и первый не всегда тот,
  /// который человек считает основным: у ангельских крыльев это чёрные.
  /// v3.1: служба дописывает к расцветке её код, имя, ранг и цену.
  variants?: { name: string; color?: string; texture?: string; emissive?: string; preview?: string; code?: string; title?: string; rarity?: string; price?: number }[]
  /// Ранг вещи (у вещи-расцветки — ранг расцветки).
  rarity?: string
  /// Метки подборок каталога: `TREND` — эмоции из трендов (чип гардероба и раздел магазина).
  tags?: string[]
  priceRise?: { at: string; pct: number }
  /// Вещь отдаёт только календарь сезона: цены нет, вместо неё — день клетки.
  calendar?: { tier: string; day: number }
  /// Solo desde cajas (servicio): sin precio; en vez de «Comprar» — «Abrir caja».
  caseOnly?: boolean
  /// Código de la caja de la que cae la cosa «solo desde cajas».
  caseCode?: string
  /// v3.1: код исходной вещи у вещи-расцветки («ANGEL_WINGS» у «ANGEL_WINGS~red»).
  baseId?: string
  /// v3.1: цвет своей расцветки и базовой — превью перекрашивается из второго в первый.
  tint?: string
  tintFrom?: string
  hides?: unknown
  masks?: Record<string, string>
  side?: string
  /// Когда вещь вышла: по нему сортируется «Новое».
  releasedAt?: string
  /// Покупки за 30 дней (служба, PR #289): по ним сортируется «Популярное»; нет поля — порядок службы.
  sales30d?: number
}

/**
 * v3.1: каждая расцветка — отдельная вещь (решение владельца 24.09.2026, 19:37).
 * Каталог разворачивается здесь, в одном месте: гардероб видит отдельные
 * карточки со своим именем, рангом и ценой, без переключателя тона. Служба и
 * мод по-прежнему знают пару (вещь, расцветка) — обратно её собирают
 * applyCosmetics / loadWornCosmetics / loadCosmeticOwned.
 */
const variantNames = new Map<string, string[]>()

export function expandCatalog(items: CosmeticItem[]): CosmeticItem[] {
  const out: CosmeticItem[] = []
  for (const item of items) {
    const list = (item.variants ?? []).filter((v) => v && v.name)
    if (list.length < 2) {
      out.push(item)
      continue
    }
    variantNames.set(item.id, list.map((v) => v.name))
    const titles = variantTitles(item.name, list.map((v) => v.name))
    list.forEach((v, i) => {
      out.push({
        ...item,
        id: v.code || variantCode(item.id, v.name),
        name: v.title || titles[i] || item.name,
        variants: [v],
        rarity: v.rarity || item.rarity,
        priceRubies: v.price === undefined ? item.priceRubies : v.price > 0 ? v.price : undefined,
        baseId: item.id,
        // Hue tinting cannot turn a black or multi-coloured base into another palette, so an own render always wins.
        ...(v.preview ? { preview: v.preview } : i > 0 && v.color ? { tint: v.color, tintFrom: list[0]!.color } : {}),
      })
    })
  }
  return out
}

/** Карточка → пара для службы: код вещи и расцветка. */
function toServer(w: WornCosmetic): WornCosmetic {
  const { code, variant } = splitVariantCode(w.id)
  return variant ? { ...w, id: code, variant } : w
}

/** Пара службы → карточка: у вещи с расцветками — «КОД~имя» (без расцветки — базовая). */
function fromServer(w: WornCosmetic): WornCosmetic {
  const names = variantNames.get(w.id)
  if (!names) return w
  const name = w.variant && names.includes(w.variant) ? w.variant : names[0]!
  return { ...w, id: variantCode(w.id, name), variant: name }
}

export interface WornCosmetic {
  id: string
  slot: string
  variant?: string
}

/**
 * Каталог — 1,5 МБ и 3–12 секунд ответа. Его просили лобби, обе сцены
 * магазина, снимки наборов и гардероб — каждый своим запросом, впятером
 * одновременно; прокси разработки и прод на этом отвечали 502, и экраны
 * оставались пустыми («ничего не грузится», 06.10.2026). Теперь запрос один
 * на всех, неудача не запоминается и повторяется один раз.
 *
 * Сам разбор 1,5 МБ тоже стоит дорого: 13.10.2026 он давал кадр в 378 мс
 * (медиана) при входе в лобби у 5 247 установок, потому что каталог
 * перечитывался каждые 10 минут — с диска, из сети и снова на диск. Теперь
 * разобранный каталог живёт в памяти до закрытия лаунчера, из сети обновляется
 * не чаще раза в час и не в первые секунды экрана, а свежая копия с диска
 * сети не просит вовсе. Новая вещь, которой в копии нет, — повод обновить
 * сразу: `refreshCosmeticCatalog`.
 */
const CATALOG_FRESH_MS = 60 * 60_000
/** Обновление после показа экрана: разбор ответа не должен попасть в первые кадры лобби. */
const CATALOG_REFRESH_DELAY_MS = 8000

type Catalog = { items: CosmeticItem[] }
let catalogAsk: { at: number; locale: string; p: Promise<Catalog> } | null = null
let catalogRefresh: { locale: string; p: Promise<Catalog> } | null = null
let catalogRefreshTimer: ReturnType<typeof setTimeout> | null = null

/** Item names come in the interface language, so every language keeps its own copy. */
export const catalogStoreKey = (locale: string): string => 'cosmetics-catalog-v1:' + locale
export const catalogPath = (locale: string): string => '/cosmetics/catalog?lang=' + encodeURIComponent(locale)

async function fetchCatalogRaw(locale: string): Promise<Catalog> {
  const once = () => api<Catalog>(catalogPath(locale))
  const r = await once().catch(() => new Promise<void>((ok) => setTimeout(ok, 1500)).then(once))
  if (r && Array.isArray(r.items) && r.items.length) void idbSet(catalogStoreKey(locale), r)
  return r
}

const expanded = (r: Catalog) => ({ ...r, items: expandCatalog(r.items || []) })

/** Свежий каталог из сети подменяет ответ для следующих запросов; параллельные просьбы ждут один запрос. */
export function refreshCosmeticCatalog(): Promise<Catalog> {
  const locale = getLocale()
  if (catalogRefresh && catalogRefresh.locale === locale) return catalogRefresh.p
  const p = fetchCatalogRaw(locale).then((r) => {
    const fresh = expanded(r)
    if (fresh.items.length && getLocale() === locale) catalogAsk = { at: Date.now(), locale, p: Promise.resolve(fresh) }
    return fresh
  })
  catalogRefresh = { locale, p }
  const done = () => {
    if (catalogRefresh?.p === p) catalogRefresh = null
  }
  p.then(done, done)
  return p
}

function refreshCatalogLater() {
  if (catalogRefreshTimer || catalogRefresh) return
  catalogRefreshTimer = setTimeout(() => {
    catalogRefreshTimer = null
    void refreshCosmeticCatalog().catch(() => {})
  }, CATALOG_REFRESH_DELAY_MS)
}

/**
 * Только dev: демо (?preview) собирает каталог заново — dev-сервер подмешивает
 * в него свои эмоции из docs/emotes, и копия с прошлого запуска прятала бы
 * новые и правленые. Модуль демо сюда не тянем: он велик для этого файла.
 */
function previewCatalog(): boolean {
  try {
    return !('__TAURI_INTERNALS__' in window) && new URLSearchParams(location.search).has('preview')
  } catch {
    return false
  }
}

/**
 * Каталог с прошлого запуска отдаётся сразу из IndexedDB: вещи надеваются без
 * 3-12 секунд ожидания 1,5 МБ. Свежая копия сети не просит, старая — догоняется
 * в фоне после показа экрана.
 */
async function fetchCatalog(locale: string): Promise<{ at: number; value: Catalog }> {
  const cached = import.meta.env.DEV && previewCatalog() ? null : await idbGet<Catalog>(catalogStoreKey(locale))
  if (cached && Array.isArray(cached.value.items) && cached.value.items.length) {
    return { at: cached.at, value: expanded(cached.value) }
  }
  return { at: Date.now(), value: expanded(await fetchCatalogRaw(locale)) }
}

export function loadCosmeticCatalog(): Promise<Catalog> {
  const locale = getLocale()
  if (catalogAsk && catalogAsk.locale === locale) {
    if (Date.now() - catalogAsk.at >= CATALOG_FRESH_MS) refreshCatalogLater()
    return catalogAsk.p
  }
  const mine: { at: number; locale: string; p: Promise<Catalog> } = { at: Date.now(), locale, p: Promise.resolve({ items: [] }) }
  mine.p = fetchCatalog(locale).then((r) => {
    // Возраст копии с диска — её собственный, а не этого запуска.
    if (catalogAsk === mine) mine.at = r.at
    if (Date.now() - r.at >= CATALOG_FRESH_MS) refreshCatalogLater()
    return r.value
  })
  catalogAsk = mine
  mine.p.catch(() => {
    if (catalogAsk === mine) catalogAsk = null
  })
  return mine.p
}

const unknownAfterRefresh = new Set<string>()

/**
 * Каталог, который знает эти вещи. Копия живёт час, а новую вещь человек может
 * купить и надеть сразу: вещь, которой в копии нет, — повод сходить в сеть сейчас.
 * Вещь, которой нет и в свежем каталоге, запоминается: иначе снятая с продажи
 * вещь гоняла бы 1,5 МБ при каждом входе в лобби.
 */
export async function catalogKnowing(ids: readonly string[]): Promise<Catalog> {
  const cat = await loadCosmeticCatalog()
  const knows = (c: Catalog, id: string) => (c.items || []).some((i) => i.id === id || i.baseId === id)
  const missing = ids.filter((id) => id && !unknownAfterRefresh.has(id) && !knows(cat, id))
  if (!missing.length) return cat
  const fresh = await refreshCosmeticCatalog().catch(() => null)
  if (!fresh || !fresh.items.length) return cat
  for (const id of missing) if (!knows(fresh, id)) unknownAfterRefresh.add(id)
  return fresh
}

/// На что у игрока есть право. Бесплатное сюда не попадает — оно и так у всех.
/// v3.1: коды вещей-расцветок. Старая служба не шлёт variants — тогда своя вещь
/// своя во всех расцветках (так было до v3).
export async function loadCosmeticOwned(): Promise<{ items: string[] }> {
  const localAll = async () => {
    const cat = await loadCosmeticCatalog().catch(() => ({ items: [] }))
    return { items: (cat.items || []).map((i) => i.id) }
  }
  if (!hasMillidaAccount()) return localAll()
  try {
    const r = await api<{ items: string[]; variants?: Record<string, string[]> }>('/cosmetics/owned')
    const items: string[] = []
    for (const code of r.items || []) {
      const names = variantNames.get(code)
      if (!names) {
        items.push(code)
        continue
      }
      const mine = r.variants ? r.variants[code] || [] : names
      for (const name of mine) items.push(variantCode(code, name))
    }
    return { items }
  } catch {
    return localAll()
  }
}

/// Qué lleva puesto el jugador y su skin. La copia local es instantánea y el
/// servidor (Supabase) sincroniza en segundo plano bajo la clave única wornKey.
export interface WornSkin {
  skinUrl?: string | null
  capeUrl?: string | null
  model?: string
}

interface WornStoreAnswer {
  key?: string
  nick?: string
  items?: unknown
  skin?: unknown
  outfits?: unknown
  skinUrl?: string | null
  capeUrl?: string | null
  model?: string | null
  updatedAt?: string | null
}

const MAX_STORED_SKIN_BYTES = 512 * 1024
const MAX_STORED_OUTFITS = 12
const MAX_OUTFIT_NAME = 24
const wornPushes = new Map<string, Promise<unknown>>()
const remoteOutfitsCache = new Map<string, unknown[]>()

export function wornKey(account = getAccount()): string {
  return wornPlayerKey(account)
}

function cleanSkinUrl(value: unknown): string | null | undefined {
  if (value === null) return null
  if (typeof value !== 'string') return undefined
  const trimmed = value.trim()
  if (!trimmed || new TextEncoder().encode(trimmed).byteLength > MAX_STORED_SKIN_BYTES) return undefined
  // Las URLs blob: mueren al cerrar la ventana; no se guardan en la clave única.
  if (/^blob:/i.test(trimmed)) return undefined
  if (/^(https?:\/\/|data:image\/)/i.test(trimmed)) return trimmed
  return undefined
}

function cleanModel(value: unknown): string | undefined {
  if (value === 'slim' || value === 'classic') return value
  return undefined
}

function cleanStoredSkin(answer: WornStoreAnswer): WornSkin | null {
  const src =
    answer.skin && typeof answer.skin === 'object' ? (answer.skin as Record<string, unknown>) : (answer as Record<string, unknown>)
  const skinUrl = cleanSkinUrl(src.skinUrl !== undefined ? src.skinUrl : src.url)
  const capeUrl = cleanSkinUrl(src.capeUrl)
  const model = cleanModel(src.model)
  if (skinUrl === undefined && capeUrl === undefined && model === undefined) return null
  const out: WornSkin = {}
  if (skinUrl !== undefined) out.skinUrl = skinUrl
  if (capeUrl !== undefined) out.capeUrl = capeUrl
  if (model !== undefined) out.model = model
  return out
}

function sanitizeSkinForStore(raw: LocalLookPatch | null | undefined): WornSkin | null {
  if (!raw) return null
  const skinUrl = cleanSkinUrl(raw.skinUrl)
  const capeUrl = cleanSkinUrl(raw.capeUrl)
  const model = cleanModel(raw.model)
  if (skinUrl === undefined && capeUrl === undefined && model === undefined) return null
  const out: WornSkin = { model: model ?? 'classic' }
  if (skinUrl !== undefined) out.skinUrl = skinUrl
  if (capeUrl !== undefined) out.capeUrl = capeUrl
  return out
}

function applyPulledSkin(owner: string, skin: WornSkin | null, beforeJson: string): void {
  if (!skin || lookOwner() !== owner) return
  if (JSON.stringify(loadLocalLook(owner)) !== beforeJson) return
  const cur = loadLocalLook(owner) ?? {}
  const next: LocalLookPatch = { ...cur, ...skin }
  if (JSON.stringify(next) === beforeJson) return
  const saved = saveLocalLook(owner, skin)
  noteTexture(
    {
      skinUrl: saved.skinUrl ?? null,
      capeUrl: saved.capeUrl ?? null,
      model: saved.model ?? 'classic',
    },
    owner,
  )
  bumpLook(true)
}

function cleanServerItems(raw: unknown): WornCosmetic[] {
  if (!Array.isArray(raw)) return []
  const out: WornCosmetic[] = []
  for (const entry of raw) {
    if (!entry || typeof entry !== 'object') continue
    const w = entry as Record<string, unknown>
    if (typeof w.id !== 'string' || !w.id || typeof w.slot !== 'string' || !w.slot) continue
    const variant = typeof w.variant === 'string' && w.variant ? w.variant : undefined
    out.push(variant ? { id: w.id, slot: w.slot, variant } : { id: w.id, slot: w.slot })
  }
  return out
}

function wornFromServerStored(items: WornCosmetic[]): WornCosmetic[] {
  return items.map((w) => {
    // Каталог мог ещё не развернуть карточку с расцветкой: код «КОД~имя»
    // собирается из baseId и имени расцветки, как это делает fromServer.
    if (w.variant && !variantNames.get(w.id)) return { ...w, id: variantCode(w.id, w.variant), variant: w.variant }
    return fromServer(w)
  })
}

function cleanStoredOutfits(raw: unknown): unknown[] | null {
  if (!Array.isArray(raw)) return null
  const out: unknown[] = []
  for (const entry of raw) {
    if (!entry || typeof entry !== 'object') continue
    const { id, name, skin, cape, cosmetics } = entry as Record<string, unknown>
    if (typeof id !== 'string' || !id || typeof name !== 'string' || !skin || typeof skin !== 'object') continue
    const s = skin as Record<string, unknown>
    const url = cleanSkinUrl(s.url)
    if (!url) continue
    const cleanSkin: Record<string, unknown> = { url, slim: s.slim === true }
    if (typeof s.wardrobeId === 'string' && s.wardrobeId) cleanSkin.wardrobeId = s.wardrobeId
    if (typeof s.myFile === 'string' && s.myFile) cleanSkin.myFile = s.myFile
    const cleanCosmetics = Array.isArray(cosmetics)
      ? cosmetics
          .filter((c): c is Record<string, unknown> => !!c && typeof c === 'object' && typeof (c as Record<string, unknown>).id === 'string' && typeof (c as Record<string, unknown>).slot === 'string')
          .map((c) => {
            const base: Record<string, string> = { id: c.id as string, slot: c.slot as string }
            if (typeof c.variant === 'string' && c.variant) base.variant = c.variant
            return base
          })
      : []
    out.push({
      id,
      name: name.slice(0, MAX_OUTFIT_NAME),
      skin: cleanSkin,
      cape: typeof cape === 'string' && cape ? cape : 'none',
      cosmetics: cleanCosmetics,
    })
    if (out.length >= MAX_STORED_OUTFITS) break
  }
  return out
}

function readLocalStoredOutfits(accountId: string): unknown[] | null {
  try {
    const raw = JSON.parse(localStorage.getItem('m-outfits:' + (accountId || 'guest')) || 'null')
    return cleanStoredOutfits(raw)
  } catch {
    return null
  }
}

function resolveAccountById(accountId?: string) {
  if (!accountId) return getAccount()
  return useAccounts.getState().list.find((a) => a.id === accountId) || getAccount()
}

function applyPulledOutfits(accountId: string, outfits: unknown[] | null): void {
  if (!outfits || !outfits.length || !accountId) return
  try {
    // Do not overwrite unsynced local changes (e.g. a recent save/rename/delete
    // whose remote POST has not landed yet).
    if (localStorage.getItem('m-outfits-dirty:' + accountId) === '1') return
    const storageKey = 'm-outfits:' + accountId
    const prev = localStorage.getItem(storageKey)
    const next = JSON.stringify(outfits)
    if (prev === next) return
    localStorage.setItem(storageKey, next)
    if (hasTauri()) {
      void import('../ipc/commands')
        .then(({ saveOutfitsCore }) => saveOutfitsCore(accountId, outfits))
        .catch(() => {})
    }
    if (typeof window !== 'undefined') {
      window.dispatchEvent(new CustomEvent('m-outfits-changed', { detail: { accountId } }))
    }
  } catch {}
}

async function pullWornFromStore(
  key: string,
): Promise<{ found: boolean; items: WornCosmetic[]; skin: WornSkin | null; outfits: unknown[] | null }> {
  if (!key) return { found: false, items: [], skin: null, outfits: null }
  const answer = await api<WornStoreAnswer>('/cosmetics/worn?key=' + encodeURIComponent(key))
  if (!answer || !answer.updatedAt) return { found: false, items: [], skin: null, outfits: null }
  const outfits = cleanStoredOutfits(answer.outfits)
  if (outfits !== null) remoteOutfitsCache.set(key, outfits)
  return {
    found: true,
    items: wornFromServerStored(cleanServerItems(answer.items)),
    skin: cleanStoredSkin(answer),
    outfits,
  }
}

function refreshWornFromStore(owner: string, key: string): void {
  const beforeWorn = JSON.stringify(loadLocalWorn(owner))
  const beforeLook = JSON.stringify(loadLocalLook(owner))
  const activeId = getAccount()?.id || ''
  void pullWornFromStore(key)
    .then(({ found, items, skin, outfits }) => {
      if (!found || lookOwner() !== owner) return
      if (JSON.stringify(loadLocalWorn(owner)) === beforeWorn && JSON.stringify(items) !== beforeWorn) {
        saveLocalWorn(owner, items)
        noteWorn(items, owner)
        bumpLook()
      }
      applyPulledSkin(owner, skin, beforeLook)
      if (outfits && outfits.length && activeId) {
        applyPulledOutfits(activeId, outfits)
      }
    })
    .catch(() => {})
}

function pushWornToStore(
  key: string,
  nick: string,
  items: WornCosmetic[],
  skin?: LocalLookPatch | null,
  outfits?: unknown,
): Promise<void> {
  if (!key) return Promise.resolve()
  const sent = items.map(toServer)
  const payload: Record<string, unknown> = { key, nick, items: sent }
  const cleanSkin = sanitizeSkinForStore(skin)
  if (cleanSkin) payload.skin = cleanSkin
  const cleanOutfits =
    outfits !== undefined
      ? cleanStoredOutfits(outfits)
      : (readLocalStoredOutfits(getAccount()?.id || '') ?? remoteOutfitsCache.get(key) ?? null)
  if (cleanOutfits !== null) {
    remoteOutfitsCache.set(key, cleanOutfits)
    payload.outfits = cleanOutfits
  }
  const p = api<WornStoreAnswer>('/cosmetics/worn', {
    method: 'POST',
    body: JSON.stringify(payload),
  }).then(() => undefined)
  wornPushes.set(key, p)
  const done = () => {
    if (wornPushes.get(key) === p) wornPushes.delete(key)
  }
  p.then(done, done)
  return p
}

/// Sincroniza la skin actual (y los cosméticos y looks guardados) bajo la clave única del vestidor.
export function syncLookToStore(look?: LocalLookPatch | null): Promise<void> {
  const owner = who()
  const key = wornKey()
  if (!key) return Promise.resolve()
  const nick = getAccount()?.nick || ''
  const items = loadLocalWorn(owner)
  const currentLook = look !== undefined ? look : loadLocalLook(owner)
  return pushWornToStore(key, nick, items, currentLook).catch(() => {})
}

/// Guarda los looks del armario en Supabase (/cosmetics/worn) preservando skin y cosméticos actuales.
export function syncOutfitsToStore(accountId: string, outfits: unknown): Promise<boolean> {
  const acc = resolveAccountById(accountId)
  const key = wornKey(acc)
  if (!key) return Promise.resolve(false)
  const active = getAccount()
  const owner = acc && active && acc.id === active.id ? who() : ''
  const nick = acc?.nick || ''
  const items = owner ? loadLocalWorn(owner) : []
  const currentLook = owner ? loadLocalLook(owner) : null
  return pushWornToStore(key, nick, items, currentLook, outfits).then(
    () => true,
    () => false,
  )
}

/// Recupera los looks guardados en Supabase (/cosmetics/worn) para la cuenta indicada.
export async function pullOutfitsFromStore(accountId: string): Promise<{ found: boolean; outfits: unknown[] | null }> {
  const acc = resolveAccountById(accountId)
  const key = wornKey(acc)
  if (!key) return { found: false, outfits: null }
  const { found, outfits } = await pullWornFromStore(key)
  return { found, outfits }
}

/// Recupera la skin guardada en Supabase (/cosmetics/worn) para cualquier cuenta de la lista.
export async function pullAccountSkinFromStore(account: {
  kind?: string | null
  nick?: string | null
  uuid?: string | null
  id?: string | null
}): Promise<LocalLookPatch | null> {
  const key = wornPlayerKey(account)
  if (!key) return null
  const { found, skin } = await pullWornFromStore(key)
  if (!found || !skin?.skinUrl) return null
  return {
    skinUrl: skin.skinUrl,
    capeUrl: skin.capeUrl ?? null,
    model: skin.model || 'classic',
  }
}

const offlineLicenseChecked = new Set<string>()
const offlineLicenseInFlight = new Map<string, Promise<boolean>>()

/**
 * Cuando se inicia sesión con una cuenta offline sin skin registrada en Supabase:
 * 1) Primero consulta Supabase (/cosmetics/worn). Si ya tiene skin guardada, la aplica y respeta.
 * 2) Si NO tiene skin en Supabase, consulta Mojang/Microsoft (licencia) para ese nick.
 * 3) Si existe skin con licencia, la guarda en Supabase (y localmente para el launcher/juego)
 *    en lugar de usar Steve o la copia local previa.
 */
export function ensureOfflineLicensedSkin(
  nick?: string,
  accountId?: string,
  force = false,
): Promise<boolean> {
  const acc = resolveAccountById(accountId)
  if (!acc || acc.kind !== 'offline') return Promise.resolve(false)
  const targetNick = (nick || acc.nick || '').trim()
  if (!targetNick) return Promise.resolve(false)
  const key = wornKey(acc)
  if (!key) return Promise.resolve(false)
  const dedupeKey = `${key}|${targetNick.toLowerCase()}`
  if (!force && offlineLicenseChecked.has(dedupeKey)) return Promise.resolve(false)
  const existing = offlineLicenseInFlight.get(dedupeKey)
  if (existing) return existing

  const job = (async (): Promise<boolean> => {
    const owner = acc.id === getAccount()?.id ? who() : ''
    let existingItems: WornCosmetic[] = owner ? loadLocalWorn(owner) : []
    try {
      const pulled = await pullWornFromStore(key)
      if (pulled.found) {
        if (pulled.items.length) existingItems = pulled.items
        if (pulled.skin?.skinUrl) {
          if (owner) {
            const beforeLook = JSON.stringify(loadLocalLook(owner))
            applyPulledSkin(owner, pulled.skin, beforeLook)
          }
          offlineLicenseChecked.add(dedupeKey)
          return false
        }
      }
    } catch {
      // Si no se puede consultar Supabase, no sobreescribir a ciegas.
      return false
    }

    if (!hasTauri()) return false
    offlineLicenseChecked.add(dedupeKey)

    try {
      const tex = await mcTextures(targetNick)
      const skinUrl = cleanSkinUrl(tex?.skin)
      if (!skinUrl) return false
      const capeUrl = cleanSkinUrl(tex?.cape) ?? null
      const model = tex?.slim ? 'slim' : 'classic'
      const lookPatch: LocalLookPatch = { skinUrl, capeUrl, model }

      if (owner) {
        saveLocalLook(owner, lookPatch)
        noteTexture({ skinUrl, capeUrl, model }, owner)
        bumpLook(true)
      }
      await pushWornToStore(key, targetNick, existingItems, lookPatch).catch(() => {})
      void import('./localLook')
        .then((m) => m.syncLocalLook(skinUrl, capeUrl, !!tex?.slim))
        .catch(() => {})
      return true
    } catch {
      return false
    }
  })()

  offlineLicenseInFlight.set(dedupeKey, job)
  job.finally(() => {
    if (offlineLicenseInFlight.get(dedupeKey) === job) offlineLicenseInFlight.delete(dedupeKey)
  })
  return job
}

export async function loadWornCosmetics(uuid: string): Promise<WornCosmetic[]> {
  const owner = who()
  if (hasLocalWorn(owner)) {
    const local = loadLocalWorn(owner)
    const key = wornKey()
    if (key && !wornPushes.has(key)) refreshWornFromStore(owner, key)
    return local
  }
  const key = wornKey()
  if (key) {
    const beforeLook = JSON.stringify(loadLocalLook(owner))
    try {
      const pulled = await pullWornFromStore(key)
      if (pulled.found) {
        saveLocalWorn(owner, pulled.items)
        noteWorn(pulled.items, owner)
        applyPulledSkin(owner, pulled.skin, beforeLook)
        const activeId = getAccount()?.id || ''
        if (pulled.outfits && pulled.outfits.length && activeId) {
          applyPulledOutfits(activeId, pulled.outfits)
        }
        bumpLook()
        if (!pulled.skin?.skinUrl && getAccount()?.kind === 'offline') {
          void ensureOfflineLicensedSkin(getAccount()?.nick, activeId)
        }
        return pulled.items
      } else if (getAccount()?.kind === 'offline') {
        void ensureOfflineLicensedSkin(getAccount()?.nick, getAccount()?.id)
      }
    } catch {}
  }
  if (!hasMillidaAccount()) return loadLocalWorn(owner)
  try {
    const answer = await api<{ players: Record<string, WornCosmetic[]> }>('/cosmetics/equipped', {
      method: 'POST',
      body: JSON.stringify({ players: [uuid] }),
    })
    const foundKey = Object.keys(answer.players || {}).find((k) => k.replace(/-/g, '') === uuid.replace(/-/g, ''))
    return foundKey ? answer.players[foundKey].map(fromServer) : []
  } catch {
    return loadLocalWorn(owner)
  }
}

/// Гардероб целиком: сохраняет локально, отправляет в Supabase по уникальной
/// клавише игрока (для всех типов аккаунтов, включая скин y looks) и дублирует в Millida.
export async function applyCosmetics(items: WornCosmetic[]): Promise<{ ok: boolean; applied: number }> {
  const owner = who()
  saveLocalWorn(owner, items)
  noteWorn(items, owner)
  bumpLook()
  const key = wornKey()
  const nick = getAccount()?.nick || ''
  const currentLook = loadLocalLook(owner)
  const mirror = key ? pushWornToStore(key, nick, items, currentLook).catch(() => {}) : Promise.resolve()
  if (!hasMillidaAccount()) {
    await mirror
    return { ok: true, applied: items.length }
  }
  try {
    const [r] = await Promise.all([
      api<{ ok: boolean; applied: number }>('/cosmetics/wardrobe', {
        method: 'POST',
        body: JSON.stringify({ items: items.map(toServer) }),
      }),
      mirror,
    ])
    noteWorn(items, owner)
    return { ok: true, applied: Math.max(r.applied || 0, items.length) }
  } catch {
    await mirror
    return { ok: true, applied: items.length }
  }
}

/// Подписка PLUS: состояние, оформление и отмена.
export interface PlusStatus {
  active: boolean
  paidUntil: string | null
  canceled: boolean
  priceKopecks: number
  items: number
  /** Уровень оплаченной подписки (магазин v2). */
  tier?: 'PLUS' | 'DIAMOND' | null
  checkout?: 'gateway' | 'dollar-wallet'
  checkoutOptions?: ('gateway' | 'dollar-wallet' | 'stripe')[]
  autoRenew?: boolean
  quote?: Quote
  terms?: PlusTerm[]
  months?: PlusTermMonths
}

export type PlusTermMonths = 1 | 3 | 12

export interface PlusTerm {
  tier: PlusTier
  months: PlusTermMonths
  priceKopecks: number
  discountPct: number
  available: boolean
  availableFrom: string | null
}

const isPlusTerm = (x: unknown): x is PlusTerm => {
  const v = x as Partial<PlusTerm> | null
  return (
    !!v &&
    (v.tier === 'PLUS' || v.tier === 'DIAMOND') &&
    (v.months === 1 || v.months === 3 || v.months === 12) &&
    typeof v.priceKopecks === 'number' &&
    v.priceKopecks > 0 &&
    typeof v.discountPct === 'number' &&
    typeof v.available === 'boolean' &&
    (v.availableFrom === null || typeof v.availableFrom === 'string')
  )
}

/** Terms of one tier, shortest first; empty when the service sent none or none longer than a month. */
export function plusTermsOf(status: PlusStatus | null | undefined, tier: PlusTier): PlusTerm[] {
  const terms: unknown = status?.terms
  if (!Array.isArray(terms)) return []
  const own = terms.filter(isPlusTerm).filter((x) => x.tier === tier).sort((a, b) => a.months - b.months)
  return own.some((x) => x.months > 1) && own.some((x) => x.months === 1) ? own : []
}

const LOCAL_PLUS: PlusStatus = {
  active: true,
  paidUntil: null,
  canceled: false,
  priceKopecks: 0,
  items: 0,
  tier: 'DIAMOND',
}

export async function loadPlus(): Promise<PlusStatus> {
  if (!hasMillidaAccount()) return LOCAL_PLUS
  return api<PlusStatus>('/launcher/plus').catch(() => LOCAL_PLUS)
}

export type PlusTier = 'PLUS' | 'DIAMOND'

const PLUS_CHECKOUT_PATH = /^\/checkout\/subscription\/[A-Za-z0-9_.%-]+$/

/// PLUS is paid on the site checkout: it offers only the methods that renew the subscription by themselves.
export async function startPlusCheckout(tier: PlusTier = 'PLUS', months: PlusTermMonths = 1): Promise<{ url: string }> {
  const res = await api<{ checkoutPath?: unknown }>('/launcher/plus/checkout', {
    method: 'POST',
    body: JSON.stringify(months > 1 ? { tier, months } : { tier }),
  })
  const path = res?.checkoutPath
  if (typeof path !== 'string' || !PLUS_CHECKOUT_PATH.test(path)) throw new Error('plus checkout: unexpected answer')
  return { url: siteUrl(path) }
}

/// Геометрия вещи: отдаётся только вошедшему и под потолок на сутки, поэтому
/// просим её лишь для того, что игрок надел, а не для всего каталога.
export interface CosmeticModelFile {
  geometry: unknown
  geometrySlim?: unknown
  animations?: unknown
}

export function loadCosmeticModel(modelId: string): Promise<CosmeticModelFile> {
  return api<CosmeticModelFile>('/cosmetics/models/' + encodeURIComponent(modelId))
}

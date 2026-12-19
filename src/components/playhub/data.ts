import { MODRINTH_API, api, mirrorAsset, sharedFetch } from '../../lib/api'
import type { PremiumPack } from '../../lib/premium'
import { hasTauri } from '../../ipc/tauri'
import { millidaPacks } from '../../ipc/commands'
import type { MillidaPack } from '../../ipc/commands'
import { ANARCHY, ONEBLOCK_PACK, OWN_SERVER_ADDR, OWN_SERVER_MODE } from '../../lib/ownServer'
import { getLocale, t } from '../../i18n'
import { marketPacks } from '../../lib/paidPacks'

let packsCache: { key: string; p: Promise<MillidaPack[]> } | null = null
export function loadCatalogPacks(): Promise<MillidaPack[]> {
  const key = getLocale()
  if (packsCache?.key !== key) {
    const mine = {
      key,
      p: (hasTauri() ? millidaPacks() : api<MillidaPack[]>('/catalog/packs'))
        .then((l) => (Array.isArray(l) ? l : []))
        .catch((e) => {
          console.error('[playhub] packs', e)
          if (packsCache === mine) packsCache = null
          return [] as MillidaPack[]
        }),
    }
    packsCache = mine
  }
  return packsCache.p.then(marketPacks)
}

/**
 * Полка «Minecraft»: версии без сборки, каждая — одна сборка «Minecraft X»
 * на Fabric + FPS-моды. Состав — 10 версий по запускам лаунчера за 30 дней
 * (замер аналитика 23.09.2026, 93 % всех запусков), порядок — от новой к
 * старой (приказ владельца 23.09.2026, 18:32).
 */
export const VERSION_SHELF: string[] = ['26.3', '26.2', '26.1.2', '1.21.11', '1.21.4', '1.21.1', '1.20.1', '1.19.2', '1.16.5', '1.12.2']

export function playVersions(): string[] {
  return VERSION_SHELF
}

/**
 * «Все» у полки Minecraft: все релизы из списка Mojang, который лаунчер уже
 * держит в кэше (state/mcVersions). Без кэша (браузер) — только полка.
 */
export function allVersions(): string[] {
  let list: string[] = []
  try {
    const raw = JSON.parse(localStorage.getItem('m-mc-releases') || '[]') as unknown
    if (Array.isArray(raw)) list = raw.filter((v): v is string => typeof v === 'string' && /^\d+\.\d+(\.\d+)?$/.test(v))
  } catch {}
  const rest = list.filter((v) => !VERSION_SHELF.includes(v))
  return [...VERSION_SHELF, ...rest]
}

/** Фон карточки версии без своего арта: обои лаунчера по кругу. */
export const versionArt = (i: number) => '/bg/bg' + ((i % 4) + 1) + '.jpg'

/**
 * Обложка версии — официальный key art её обновления Mojang (приказ
 * владельца 23.09.2026, 18:41: «как в EasyLauncher/TLauncher»). Файлы —
 * public/versions/<версия>.webp 640×360 для карточки и @2x 1280×720 для
 * героя, пересжаты из оригиналов minecraft.wiki (страницы обновлений,
 * «Key Art»); оригиналы — Работа/Проекты/millida/cache/2026-09/version-key-art.
 * Официальный лаунчер Mojang показывает ту же картинку в «Новостях патча»
 * (launchercontent.mojang.com/v2/javaPatchNotes.json), но там квадраты 540 px.
 */
export const VERSION_ART: Record<string, { update: string; src: string }> = {
  '26.3': { update: 'Wilderness Bound', src: 'https://minecraft.wiki/images/Wilderness_Bound_Key_Art.png' },
  '26.2': { update: 'Chaos Cubed', src: 'https://minecraft.wiki/images/Chaos_Cubed_Key_Art.png' },
  '26.1.2': { update: 'Tiny Takeover', src: 'https://minecraft.wiki/images/Tiny_Takeover_Key_Art.png' },
  '1.21.11': { update: 'Mounts of Mayhem', src: 'https://minecraft.wiki/images/Mounts_of_Mayhem_Key_Art.png' },
  '1.21.4': { update: 'The Garden Awakens', src: 'https://minecraft.wiki/images/The_Garden_Awakens_Key_Art.png' },
  '1.21.1': { update: 'Tricky Trials', src: 'https://minecraft.wiki/images/Tricky_Trials_Key_Art.png' },
  '1.20.1': { update: 'Trails & Tales', src: 'https://minecraft.wiki/images/Trails_%26_Tales_key_art.png' },
  '1.19.2': { update: 'The Wild Update', src: 'https://minecraft.wiki/images/Wild_key_art.png' },
  '1.16.5': { update: 'Nether Update', src: 'https://minecraft.wiki/images/NetherUpdateArtwork.png' },
  '1.12.2': { update: 'World of Color', src: 'https://minecraft.wiki/images/World_of_Color_Update.png' },
}

/** Картинка версии: свой арт обновления или обои лаунчера. `big` — для героя. */
export function versionCover(version: string, i: number, big?: boolean): string {
  return VERSION_ART[version] ? '/versions/' + version + (big ? '@2x' : '') + '.webp' : versionArt(i)
}

export const OWN_SERVER: {
  name: string
  ip: string
  mode: string
  versions: string[]
  licensed: boolean
} = {
  name: 'OneBlock',
  ip: OWN_SERVER_ADDR,
  mode: OWN_SERVER_MODE,
  versions: [],
  licensed: false,
}

export { ONEBLOCK_PACK }
export const ONEBLOCK_BANNER = 'https://cdn.millida.net/t/catalog/launcher-packs/oneblock-metalabs/2026-09-27/oneblock-banner.jpg'

/** Block art for catalog items without logo: /block-icons/BlockNMillida.png */
export const blockArt = (n: number) => '/block-icons/Block' + n + 'Millida.png'

const EXCLUSIVE = new Set<string>([ONEBLOCK_PACK, OWN_SERVER.mode, ANARCHY.mode])
export const isExclusive = (key: string | null | undefined): boolean => !!key && EXCLUSIVE.has(key)

/** Free packs the editors pin in «Сборки» right after Arcania, in this order. */
const PINNED_PACKS = ['chaoszproject']
export const isPinnedPack = (slug: string | null | undefined): boolean => !!slug && PINNED_PACKS.includes(slug)
export const pinnedPacks = <T extends { slug?: string | null }>(packs: T[]): T[] =>
  PINNED_PACKS.flatMap((slug) => packs.filter((p) => p.slug === slug).slice(0, 1))

/** Paid packs for the slots after Arcania: a release with its own premium card first, the rest rotated from `rot`. */
export const exclusiveOrder = <T extends { premiumCard?: boolean | null }>(packs: T[], rot: number): T[] => {
  const featured = packs.filter((p) => p.premiumCard)
  const rest = packs.filter((p) => !p.premiumCard)
  const at = rest.length ? rot % rest.length : 0
  return [...featured, ...rest.slice(at), ...rest.slice(0, at)]
}

/**
 * Catalogue packs that are a server we run with a partner: the feed tags them
 * like OneBlock and shows a short line instead of the loader and version.
 */
const OWN_SERVER_PACKS = new Map<string, () => string>([
  ['prisonrpg', () => t('Прокопайся до ранга SSS+')],
  ['pixelmon-metalabs', () => t('Лови покемонов с друзьями')],
])
export const isOwnServerPack = (slug: string | null | undefined): boolean => !!slug && OWN_SERVER_PACKS.has(slug)
export const ownServerTagline = (slug: string | null | undefined): string | undefined =>
  slug ? OWN_SERVER_PACKS.get(slug)?.() : undefined

export type HubPack = PremiumPack & {
  premium: boolean
  origin: 'millida' | 'modrinth'
  /** Modrinth: запускается на сервере (server_side не unsupported). */
  serverOk?: boolean
  preview?: boolean
}

interface MrHit {
  project_id: string
  slug: string
  title: string
  description: string
  author: string
  categories: string[]
  versions: string[]
  downloads: number
  icon_url?: string | null
  featured_gallery?: string | null
  gallery?: string[]
  server_side?: string
}

const MR_LOADERS: Record<string, string> = { fabric: 'Fabric', forge: 'Forge', neoforge: 'NeoForge', quilt: 'Quilt' }

let mrCache: Promise<HubPack[]> | null = null
/**
 * Топ сборок Modrinth по скачиваниям — тот же поиск, что у экрана каталога,
 * но только под живые версии (1.19+ и 26.x): старые 1.12-сборки с десятками
 * миллионов скачиваний иначе заняли бы всю полку.
 */
const MR_FRESH = ['26.3', '26.2', '26.1.2', '1.21.11', '1.21.4', '1.21.1', '1.20.1', '1.19.2']
export function loadModrinthPacks(): Promise<HubPack[]> {
  if (!mrCache)
    mrCache = sharedFetch(
      MODRINTH_API +
        '/v2/search?limit=24&offset=0&index=downloads&facets=' +
        encodeURIComponent(JSON.stringify([['project_type:modpack'], MR_FRESH.map((v) => 'versions:' + v)])),
    )
      .then((r) => (r.ok ? r.json() : Promise.reject(r.status)))
      .then((r: { hits?: MrHit[] }) =>
        (r.hits || []).map((h): HubPack => {
          const loader = h.categories.find((c) => c in MR_LOADERS)
          return {
            id: 'mr:' + h.slug,
            slug: h.slug,
            title: h.title,
            tagline: h.description || null,
            coverUrl: mirrorAsset(h.featured_gallery || (h.gallery && h.gallery[0]) || h.icon_url) || null,
            mcVersion: h.versions.length ? h.versions[h.versions.length - 1]! : null,
            loader: loader ? MR_LOADERS[loader]! : null,
            downloads: h.downloads,
            author: h.author || null,
            premium: false,
            origin: 'modrinth',
            serverOk: h.server_side !== 'unsupported',
          }
        }),
      )
      .catch((e) => {
        console.error('[playhub] modrinth', e)
        mrCache = null
        return []
      })
  return mrCache
}

/** Сборка, которую хостинг Millida ставит на сервер целиком (GET /hosting/packs). */
export interface HostingPack {
  key: string
  name: string
  core: string
  version: string
  minRamMb: number
  paidOnly: boolean
  requireKey: boolean
  launcherSlug?: string | null
}

let hpCache: Promise<HostingPack[]> | null = null
export function loadHostingPacks(): Promise<HostingPack[]> {
  if (!hpCache)
    hpCache = api<HostingPack[]>('/hosting/packs')
      .then((l) => (Array.isArray(l) ? l : []))
      .catch(() => {
        hpCache = null
        return []
      })
  return hpCache
}

const norm = (s: string) =>
  s
    .toLowerCase()
    .replace(/\s+v?\d[\d.]*.*$/, '')
    .replace(/-\d+$/, '')
    .replace(/[^a-z0-9]/g, '')
const initials = (s: string) =>
  s
    .toLowerCase()
    .split(/[^a-z0-9]+/)
    .filter(Boolean)
    .map((w) => w[0])
    .join('')

/**
 * Серверная версия нашей сборки на хостинге. Каталог и хостинг заводят
 * сборки независимо, общего поля нет — сверяем ключ со слагом без номера
 * («lost-souls-2» → «lost-souls»), с названием и с аббревиатурой
 * («dotg» → «Dominion over the Gods»).
 *
 * Хостинг сам называет свою карточку каталога (`launcherSlug`) — тогда
 * сверяем только её: без этого «arcania-2» и «Arcania 2.0» после срезания
 * номера совпадали с серверной Arcania 1.4 на 1.20.1, и страница 2.0
 * продавала сервер чужой версии.
 */
export function hostingPackFor(p: { slug?: string | null; title: string }, list: HostingPack[]): HostingPack | null {
  const own = (p.slug || '').toLowerCase()
  if (own) {
    const bound = list.find((h) => h.launcherSlug?.toLowerCase() === own)
    if (bound) return bound
  }
  const slug = norm(p.slug || '')
  const title = norm(p.title)
  return (
    list.find((h) => {
      if (h.launcherSlug) return false
      const k = norm(h.key)
      const n = norm(h.name)
      return (slug && (k === slug || n === slug || initials(h.name) === slug)) || k === title || n === title
    }) || null
  )
}

/** Мод Modrinth для карточки «Мод дня». */
export interface HubMod {
  slug: string
  title: string
  icon: string | null
  cover: string | null
  downloads: number
  loaders: string[]
}

let modsCache: Promise<HubMod[]> | null = null
/**
 * Топ модов Modrinth по скачиваниям под живые версии — из него «Сегодня»
 * берёт мод дня. Тот же поиск, что у каталога, только 40 первых.
 */
export function loadTopMods(): Promise<HubMod[]> {
  if (!modsCache)
    modsCache = sharedFetch(
      MODRINTH_API +
        '/v2/search?limit=100&offset=0&index=downloads&facets=' +
        encodeURIComponent(JSON.stringify([['project_type:mod'], MR_FRESH.map((v) => 'versions:' + v)])),
    )
      .then((r) => (r.ok ? r.json() : Promise.reject(r.status)))
      .then((r: { hits?: MrHit[] }) =>
        (r.hits || [])
          // Библиотеки (API, Placeholder, Config) — не «мод дня»: сами по себе
          // игроку ничего не дают. Без обложки тоже не показываем.
          .filter((h) => !h.categories.includes('library') && !/\b(api|lib|library|config)\b/i.test(h.title))
          .filter((h) => h.featured_gallery || (h.gallery && h.gallery[0]))
          .map(
          (h): HubMod => ({
            slug: h.slug,
            title: h.title,
            icon: mirrorAsset(h.icon_url) || null,
            cover: mirrorAsset(h.featured_gallery || (h.gallery && h.gallery[0])) || null,
            downloads: h.downloads,
            loaders: h.categories.filter((c) => c in MR_LOADERS).map((c) => MR_LOADERS[c]!),
          }),
        ),
      )
      .catch((e) => {
        console.error('[playhub] mods', e)
        modsCache = null
        return []
      })
  return modsCache
}


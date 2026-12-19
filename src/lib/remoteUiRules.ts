// Pure rules of the website-screen bridge (src/lib/remoteUiBridge.ts): which API paths a screen may call
// and which links it may open. No imports, so the rules are unit-tested on their own.
export const REMOTE_UI_SITE = 'https://millida.net'

export interface RemoteJoinServer {
  address: string
  name: string
  version?: string
  licensed?: boolean
  slug?: string
  logo?: string | null
  banner?: string | null
}

export interface RemoteUiBridge {
  v: 1
  locale: string
  siteOrigin: string
  /** Where the screen starts (a server's page opened from the library); older site bundles ignore it. */
  startPath?: string
  api<T = unknown>(path: string, init?: { method?: string; body?: unknown }): Promise<T>
  navigate(path: string): void
  install(
    item: { section: string; slug: string; name?: string; source?: 'millida' | 'modrinth' | 'curseforge'; pid?: string; cfid?: number },
    target?: { kind: 'build' | 'server'; id?: string },
  ): Promise<void>
  /** The rating screen also sends the server's card (slug, pictures, license) so the lobby can show it. */
  join(server: RemoteJoinServer): Promise<void>
  openExternal(url: string): void
  toast(message: string, kind?: 'info' | 'success' | 'error'): void
  /** The player's builds for the catalog's «For: build» picker: names, versions, loaders and the catalog slug of a build installed from it. */
  profiles?(): Promise<{ list: { name: string; version: string; loader: string | null; slug?: string | null }[]; selected: string | null }>
}

// Website screens may only reach these API sections; everything else (wallet, account, chats) stays closed.
const API_ALLOW = [/^\/catalog\//, /^\/rating\//, /^\/forum\/articles\/[\w-]+\/(?:review|like)$/]
// Paid packs: the showcase and a pack's access card (read), checkout links for a subscription or a one-time buy (create).
const API_PREMIUM_READ = [/^\/launcher\/premium(?:\/[\w-]+)?$/]
const API_PREMIUM_POST = [/^\/launcher\/premium\/subscribe$/, /^\/launcher\/premium\/[\w-]+\/buy$/]
// Read-only: public audience counters of the rating head, the day's exchange rate of the price list,
// the material's article and reviews, the Modrinth and CurseForge search proxies, the pack launch check.
const API_READ = [/^\/presence\/active$/, /^\/launcher\/stats$/, /^\/pricing\?lang=[a-z]{2}$/, /^\/forum\/articles\/[\w-]+(?:\/reviews)?$/, /^\/launcher\/mr\/v2\/search\?/, /^\/launcher\/cf\/v1\/mods\/search\?/, /^\/launcher\/pack-health\?/]
const METHODS = new Set(['GET', 'POST', 'PUT', 'PATCH', 'DELETE'])

export class RemoteApiError extends Error {
  constructor(public status: number, public body: unknown, message?: string) {
    super(message ?? 'http ' + status)
  }
}

export function remoteApiError(e: unknown): RemoteApiError {
  const text = String((e as { message?: unknown } | null)?.message ?? e ?? '')
  const status = Number(/\b([1-5]\d\d)\b/.exec(text)?.[1] ?? 0)
  let body: unknown = null
  const json = text.indexOf('{')
  if (json >= 0) {
    try {
      body = JSON.parse(text.slice(json))
    } catch {
      body = null
    }
  }
  const msg = (body as { message?: unknown } | null)?.message
  return new RemoteApiError(status, body, typeof msg === 'string' ? msg : text || undefined)
}

export function remoteApiAllowed(path: string, method: string): boolean {
  if (!METHODS.has(method) || path.includes('..')) return false
  if (method === 'GET' && (API_READ.some((re) => re.test(path)) || API_PREMIUM_READ.some((re) => re.test(path)))) return true
  if (method === 'POST' && API_PREMIUM_POST.some((re) => re.test(path))) return true
  return API_ALLOW.some((re) => re.test(path))
}

export function sitePath(path: string): string | null {
  if (!path.startsWith('/') || path.startsWith('//')) return null
  return REMOTE_UI_SITE + path
}


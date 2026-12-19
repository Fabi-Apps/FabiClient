import { useCallback, useEffect, useMemo, useRef, useState, type ReactNode } from 'react'
import { getVersion } from '@tauri-apps/api/app'
import { ModalX } from '../components/ModalX'
import { Icon } from '../components/Icon'
import { openExt } from '../lib/api'
import { hasTauri } from '../ipc/tauri'
import { closeModal, useUi } from '../state/ui'
import '../styles/pixel/changelog.css'

type Category = 'all' | 'launcher' | 'mod'

interface ReleaseEntry {
  id: number
  tag: string
  name: string
  body: string
  htmlUrl: string
  publishedAt: string
  prerelease: boolean
  category: 'launcher' | 'mod'
}

interface CacheShape {
  at: number
  items: ReleaseEntry[]
}

const RELEASES_URL = 'https://api.github.com/repos/Fabi-Apps/FabiClient/releases?per_page=30'
const REPO_RELEASES_PAGE = 'https://github.com/Fabi-Apps/FabiClient/releases'
const CACHE_KEY = 'fabi-changelog-cache'
const CACHE_TTL_MS = 5 * 60 * 1000
const MOD_VERSION = '0.3.39'
const DEFAULT_LAUNCHER_VERSION = '2.34.2'

function classifyRelease(tag: string, name: string): 'launcher' | 'mod' {
  if (/^mod[-_]/i.test(tag) || /\bmod\b/i.test(tag) || /fabiclient\s+mod/i.test(name)) {
    return 'mod'
  }
  return 'launcher'
}

function readCache(): CacheShape | null {
  try {
    const raw = localStorage.getItem(CACHE_KEY)
    if (!raw) return null
    const parsed = JSON.parse(raw) as Partial<CacheShape>
    if (!Array.isArray(parsed.items) || typeof parsed.at !== 'number') return null
    const valid = parsed.items.filter(
      (r): r is ReleaseEntry =>
        !!r &&
        typeof r.id === 'number' &&
        typeof r.tag === 'string' &&
        typeof r.name === 'string' &&
        typeof r.body === 'string' &&
        typeof r.htmlUrl === 'string' &&
        typeof r.publishedAt === 'string' &&
        (r.category === 'launcher' || r.category === 'mod'),
    )
    return { at: parsed.at, items: valid }
  } catch {
    return null
  }
}

function writeCache(items: ReleaseEntry[]) {
  try {
    const payload: CacheShape = { at: Date.now(), items }
    localStorage.setItem(CACHE_KEY, JSON.stringify(payload))
  } catch {
    // Ignore storage quota errors
  }
}

function formatDate(iso: string): string {
  if (!iso) return ''
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return ''
  return new Intl.DateTimeFormat('es', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(d)
}

function safeHttpsUrl(url: string): string | null {
  try {
    const u = new URL(url)
    return u.protocol === 'https:' || u.protocol === 'http:' ? u.toString() : null
  } catch {
    return null
  }
}

const INLINE_TOKEN_RE = /(\[[^\]]+\]\([^)]+\)|\*\*[^*]+\*\*|`[^`]+`)/g

function renderInline(text: string, keyPrefix: string): ReactNode[] {
  const parts: ReactNode[] = []
  let last = 0
  let match: RegExpExecArray | null
  let idx = 0
  INLINE_TOKEN_RE.lastIndex = 0
  while ((match = INLINE_TOKEN_RE.exec(text)) !== null) {
    if (match.index > last) {
      parts.push(text.slice(last, match.index))
    }
    const token = match[0]
    if (token.startsWith('[')) {
      const m = /^\[([^\]]+)\]\(([^)]+)\)$/.exec(token)
      const href = m ? safeHttpsUrl(m[2].trim()) : null
      if (m && href) {
        parts.push(
          <a
            key={`${keyPrefix}-a-${idx++}`}
            href={href}
            onClick={(e) => {
              e.preventDefault()
              openExt(href)
            }}
          >
            {m[1]}
          </a>,
        )
      } else {
        parts.push(token)
      }
    } else if (token.startsWith('**') && token.endsWith('**')) {
      parts.push(<strong key={`${keyPrefix}-b-${idx++}`}>{token.slice(2, -2)}</strong>)
    } else if (token.startsWith('`') && token.endsWith('`')) {
      parts.push(<code key={`${keyPrefix}-c-${idx++}`}>{token.slice(1, -1)}</code>)
    } else {
      parts.push(token)
    }
    last = match.index + token.length
  }
  if (last < text.length) {
    parts.push(text.slice(last))
  }
  return parts
}

function renderNotes(body: string, keyPrefix: string): ReactNode {
  const lines = body.replace(/\r\n/g, '\n').split('\n')
  const nodes: ReactNode[] = []
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i].trim()
    if (!line) continue
    const heading = /^#{1,3}\s+(.*)$/.exec(line)
    if (heading) {
      nodes.push(
        <h4 className="cl-notes-h" key={`${keyPrefix}-h-${i}`}>
          {renderInline(heading[1], `${keyPrefix}-h-${i}`)}
        </h4>,
      )
      continue
    }
    const bullet = /^[-*•]\s+(.*)$/.exec(line)
    if (bullet) {
      nodes.push(
        <div className="cl-notes-li" key={`${keyPrefix}-li-${i}`}>
          <span className="cl-notes-dot" aria-hidden="true" />
          <span>{renderInline(bullet[1], `${keyPrefix}-li-${i}`)}</span>
        </div>,
      )
      continue
    }
    nodes.push(
      <p className="cl-notes-p" key={`${keyPrefix}-p-${i}`}>
        {renderInline(line, `${keyPrefix}-p-${i}`)}
      </p>,
    )
  }
  if (!nodes.length) {
    return <p className="cl-notes-p">Sin notas publicadas para esta versión.</p>
  }
  return nodes
}

export function ChangelogModal() {
  const modal = useUi((s) => s.modals.wnModal)
  const [tab, setTab] = useState<Category>('all')
  const [items, setItems] = useState<ReleaseEntry[]>(() => readCache()?.items ?? [])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [staleWarn, setStaleWarn] = useState(false)
  const [launcherVer, setLauncherVer] = useState(DEFAULT_LAUNCHER_VERSION)
  const cacheAtRef = useRef<number>(readCache()?.at ?? 0)
  const inFlightRef = useRef(false)

  useEffect(() => {
    if (!hasTauri()) return
    let alive = true
    void getVersion()
      .then((v) => {
        if (alive && v) setLauncherVer(v)
      })
      .catch(() => {})
    return () => {
      alive = false
    }
  }, [])

  const fetchReleases = useCallback(async (force = false) => {
    if (inFlightRef.current) return
    const hasData = cacheAtRef.current > 0
    if (!force && hasData && Date.now() - cacheAtRef.current < CACHE_TTL_MS) return

    inFlightRef.current = true
    setLoading(true)
    setError(null)
    setStaleWarn(false)
    try {
      const res = await fetch(RELEASES_URL, {
        headers: { Accept: 'application/vnd.github+json' },
      })
      if (!res.ok) {
        throw new Error(`GitHub respondió con HTTP ${res.status}`)
      }
      const raw = (await res.json()) as unknown
      if (!Array.isArray(raw)) {
        throw new Error('Respuesta inesperada de GitHub')
      }
      const mapped: ReleaseEntry[] = []
      for (const entry of raw) {
        if (!entry || typeof entry !== 'object') continue
        const r = entry as Record<string, unknown>
        if (r.draft === true) continue
        const id = typeof r.id === 'number' ? r.id : 0
        const tag = typeof r.tag_name === 'string' ? r.tag_name : ''
        const name = typeof r.name === 'string' && r.name.trim() ? r.name.trim() : tag
        const body = typeof r.body === 'string' ? r.body : ''
        const htmlUrl = typeof r.html_url === 'string' ? safeHttpsUrl(r.html_url) ?? REPO_RELEASES_PAGE : REPO_RELEASES_PAGE
        const publishedAt =
          typeof r.published_at === 'string'
            ? r.published_at
            : typeof r.created_at === 'string'
              ? r.created_at
              : ''
        if (!id || !tag) continue
        mapped.push({
          id,
          tag,
          name,
          body,
          htmlUrl,
          publishedAt,
          prerelease: r.prerelease === true,
          category: classifyRelease(tag, name),
        })
      }
      mapped.sort((a, b) => Date.parse(b.publishedAt || '0') - Date.parse(a.publishedAt || '0'))
      setItems(mapped)
      writeCache(mapped)
      cacheAtRef.current = Date.now()
    } catch (e) {
      const msg = e instanceof Error ? e.message : 'No se pudo cargar el changelog'
      if (cacheAtRef.current > 0) {
        setStaleWarn(true)
      } else {
        setError(msg)
      }
    } finally {
      setLoading(false)
      inFlightRef.current = false
    }
  }, [])

  useEffect(() => {
    if (modal.open) {
      void fetchReleases(false)
    }
  }, [modal.open, fetchReleases])

  const counts = useMemo(() => {
    let launcher = 0
    let mod = 0
    for (const r of items) {
      if (r.category === 'mod') mod++
      else launcher++
    }
    return { all: items.length, launcher, mod }
  }, [items])

  const visible = useMemo(() => {
    if (tab === 'all') return items
    return items.filter((r) => r.category === tab)
  }, [items, tab])

  const close = () => closeModal('wnModal')

  return (
    <div
      className={'modal-bg' + (modal.open ? ' open' : '') + (modal.vis ? ' vis' : '')}
      id="wnModal"
      onClick={(e) => {
        if (e.target === e.currentTarget) close()
      }}
    >
      <div className="modal cl-modal" role="dialog" aria-modal="true" aria-labelledby="clTitle">
        <ModalX onClick={close} track="changelog_close" />

        <div className="cl-head">
          <div className="cl-head-titles">
            <h3 id="clTitle">Changelog</h3>
            <div className="cl-head-sub">
              <span className="cl-ver-tag launcher">Launcher v{launcherVer}</span>
              <span className="cl-ver-tag mod">Mod v{MOD_VERSION}</span>
            </div>
          </div>
        </div>

        <div className="cl-bar">
          <div className="cl-tabs" role="tablist" aria-label="Filtrar changelog">
            <button
              type="button"
              role="tab"
              aria-selected={tab === 'all'}
              className={'cl-tab' + (tab === 'all' ? ' on' : '')}
              onClick={() => setTab('all')}
            >
              Todos <b>{counts.all}</b>
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={tab === 'launcher'}
              className={'cl-tab' + (tab === 'launcher' ? ' on' : '')}
              onClick={() => setTab('launcher')}
            >
              Launcher <b>{counts.launcher}</b>
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={tab === 'mod'}
              className={'cl-tab' + (tab === 'mod' ? ' on' : '')}
              onClick={() => setTab('mod')}
            >
              Mod <b>{counts.mod}</b>
            </button>
          </div>

          <div className="cl-bar-acts">
            <button
              type="button"
              className="btn sm secondary"
              disabled={loading}
              onClick={() => void fetchReleases(true)}
            >
              <Icon id="i-restart" className={'icon' + (loading ? ' cl-spin' : '')} />{' '}
              {loading ? 'Actualizando…' : 'Actualizar'}
            </button>
          </div>
        </div>

        <div className="cl-body">
          {staleWarn && (
            <div className="cl-warn">
              No se pudo conectar con GitHub. Mostrando la última copia guardada.
            </div>
          )}

          {loading && !items.length ? (
            <div className="cl-empty">
              <b>Cargando versiones…</b>
              <span>Consultando las publicaciones reales en GitHub.</span>
            </div>
          ) : error && !items.length ? (
            <div className="cl-empty">
              <b>No se pudo cargar el changelog</b>
              <span>{error}</span>
              <button
                type="button"
                className="btn sm secondary"
                onClick={() => void fetchReleases(true)}
              >
                <Icon id="i-restart" /> Reintentar
              </button>
            </div>
          ) : !visible.length ? (
            <div className="cl-empty">
              <b>Sin versiones en esta categoría</b>
              <span>
                {tab === 'mod'
                  ? 'Todavía no hay publicaciones del Mod en GitHub.'
                  : tab === 'launcher'
                    ? 'Todavía no hay publicaciones del Launcher en GitHub.'
                    : 'Todavía no hay publicaciones registradas en GitHub.'}
              </span>
            </div>
          ) : (
            visible.map((r) => (
              <article className="cl-card" key={r.id}>
                <div className="cl-card-head">
                  <div className="cl-card-title">
                    <span className={'cl-badge ' + r.category}>
                      {r.category === 'mod' ? 'Mod' : 'Launcher'}
                    </span>
                    <b>{r.name}</b>
                  </div>
                  <span className="cl-date">{formatDate(r.publishedAt)}</span>
                </div>
                <div className="cl-notes">{renderNotes(r.body, `r-${r.id}`)}</div>
                <div className="cl-card-foot">
                  <span>{r.tag}{r.prerelease ? ' · pre-release' : ''}</span>
                  <button
                    type="button"
                    className="cl-ext"
                    onClick={() => openExt(r.htmlUrl)}
                  >
                    Ver en GitHub <Icon id="i-ext" />
                  </button>
                </div>
              </article>
            ))
          )}
        </div>
      </div>
    </div>
  )
}

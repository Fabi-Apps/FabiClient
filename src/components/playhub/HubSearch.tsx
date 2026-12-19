import { useEffect, useMemo, useRef, useState } from 'react'
import { Icon } from '../Icon'
import { usePlayStats } from '../../state/playStats'
import type { LobbyMode } from '../../state/lobbyMode'
import type { HubPack } from './data'
import { hoursText } from './Hours'
import { track } from '../../lib/telemetry'
import { useT } from '../../i18n'

/** Search for packs or enter a server address directly; no catalogue lookup is used. */

const looksLikeAddr = (q: string) => /^[a-z0-9-]+(\.[a-z0-9-]+)+(:\d{2,5})?$/i.test(q.trim())

/** A direct address can be launched without any catalogue lookup. */
export const addrMode = (addr: string, name?: string): LobbyMode => ({
  kind: 'server',
  slug: addr,
  name: name || addr,
  ip: addr,
  logo: null,
  banner: null,
  versions: [],
  licensed: false,
})

const has = (hay: string, q: string) => hay.toLowerCase().includes(q)
const NO_PACKS: HubPack[] = []

export function HubSearch({
  packs = NO_PACKS,
  placeholder,
  onServer,
  onPack,
}: {
  packs?: HubPack[]
  placeholder?: string
  onServer: (m: LobbyMode) => void
  onPack?: (p: HubPack) => void
}) {
  const t = useT()
  const [q, setQ] = useState('')
  const [open, setOpen] = useState(false)
  const box = useRef<HTMLDivElement>(null)
  const query = q.trim().toLowerCase()
  const foundPacks = useMemo(
    () => (query.length < 2 ? [] : packs.filter((p) => has(p.title, query)).slice(0, 4)),
    [query, packs],
  )
  const addr = looksLikeAddr(q) ? q.trim() : ''
  const show = open && query.length >= 2
  const nothing = show && !foundPacks.length && !addr

  useEffect(() => {
    if (!open) return
    const off = (e: PointerEvent) => {
      if (!box.current?.contains(e.target as Node)) setOpen(false)
    }
    document.addEventListener('pointerdown', off)
    return () => document.removeEventListener('pointerdown', off)
  }, [open])

  // Search telemetry records aggregate result counts, never the entered text.
  useEffect(() => {
    if (!show) return
    const timer = window.setTimeout(() => track('catalog_search', { section: 'hub', len: query.length, results: foundPacks.length + Number(!!addr), addr: addr ? 1 : 0 }), 800)
    return () => window.clearTimeout(timer)
  }, [query, foundPacks.length, addr, show])

  const pick = (fn: () => void) => {
    setOpen(false)
    setQ('')
    fn()
  }

  return (
    <div className="hs" ref={box}>
      <label className="input hs-field">
        <Icon id="i-search" />
        <input
          value={q}
          placeholder={placeholder ?? t('??????, ?????? ??? ?????')}
          maxLength={80}
          onChange={(e) => {
            setQ(e.target.value)
            setOpen(true)
          }}
          onFocus={() => setOpen(true)}
          onKeyDown={(e) => {
            if (e.key === 'Escape') setOpen(false)
            if (e.key === 'Enter' && addr) pick(() => onServer(addrMode(addr)))
          }}
        />
        {q ? (
          <button type="button" className="hs-clear" aria-label={t('????????')} data-track="search_clear" onClick={() => setQ('')}>
            <Icon id="i-x" />
          </button>
        ) : null}
        {addr ? (
          <button type="button" className="btn md primary hs-go" data-sound="open" data-track="join_address" data-kind="address" data-src="server_search" onClick={() => pick(() => onServer(addrMode(addr)))}>
            <Icon id="i-play" /> {t('?????')}
          </button>
        ) : null}
      </label>
      {show ? (
        <div className="ph-card hs-pop" role="listbox" data-section="hub_search" data-src="server_search">
          {addr ? (
            <button className="hs-row" role="option" aria-selected={false} data-track="join_address" data-kind="address" onClick={() => pick(() => onServer(addrMode(addr)))}>
              <span className="hs-ic"><Icon id="i-server" /></span>
              <b>{t('????? ?? {addr}', { addr })}</b>
            </button>
          ) : null}
          {foundPacks.map((p, i) => (
            <button
              key={p.id}
              className="hs-row"
              role="option"
              aria-selected={false}
              data-track="pack"
              data-kind={p.premium ? 'premium' : 'pack'}
              data-id={p.slug || p.id}
              data-pos={i}
              onClick={() => pick(() => onPack?.(p))}
            >
              <span className="hs-ic">{p.coverUrl ? <img src={p.coverUrl} alt="" draggable={false} /> : <Icon id="i-box2" />}</span>
              <b>{p.title}</b>
              <span className="hs-kind">{t('??????')}</span>
            </button>
          ))}
          {nothing ? <span className="hs-none"><Icon id="i-search" /> {t('?????? ?? ?????')}</span> : null}
        </div>
      ) : null}
    </div>
  )
}

export function MyServers({
  skip,
  title,
  limit = 6,
  onPlay,
}: {
  skip?: string
  title?: string
  /** Сколько показать; больше одного ряда — сетка переносится. */
  limit?: number
  onPlay: (m: LobbyMode) => void
}) {
  const t = useT()
  const list = usePlayStats((s) => s.stats.servers)
  // Сервер из «Продолжить» здесь не повторяем.
  const recent = useMemo(
    () => [...list].filter((s) => s.key !== skip).sort((a, b) => b.last - a.last).slice(0, limit),
    [list, skip, limit],
  )
  if (!recent.length) return null
  return (
    <section className="ph-shelf ms">
      <div className="ph-shelf-head">
        <h2>{title ?? t('Мои серверы')}</h2>
      </div>
      <div className={'ms-row' + (limit > 6 ? ' all' : '')} data-section="my_servers" data-src="my_servers">
        {recent.map((s, i) => (
          <button
            key={s.key}
            className="ph-card ms-chip"
            data-sound="open"
            data-track="server"
            data-kind="server"
            data-id={s.key}
            data-pos={i}
            onClick={() => onPlay(addrMode(s.key, s.label || undefined))}>
            <span className="ms-ic">
              <Icon id="i-server" />
            </span>
            <span className="ms-text">
              <b>{s.label || s.key}</b>
              {s.seconds >= 60 ? <span>{hoursText(s.seconds)}</span> : null}
            </span>
            <Icon id="i-play" />
          </button>
        ))}
      </div>
    </section>
  )
}

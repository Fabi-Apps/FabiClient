import { useEffect, useState } from 'react'
import { track } from '../../lib/telemetry'
import { useUi } from '../../state/ui'
import '../../styles/pixel/hubtile.css'
import { pluralForm, useT } from '../../i18n'

import { useProfiles } from '../../state/profiles'
import { listServers, worldDetails } from '../../ipc/commands'
import { hasTauri } from '../../ipc/tauri'

export type HubTileKind = 'server' | 'wardrobe' | 'worlds'

const ART: Record<HubTileKind, string> = {
  server: '/lobby/duo@2x.webp',
  wardrobe: '/lobby/capes@2x.png',
  worlds: '/lobby/invite-hero@2x.webp',
}

const SKIN_SEEN_KEY = 'm-skin-seen'
const skinSeen = () => {
  try {
    return localStorage.getItem(SKIN_SEEN_KEY) === '1'
  } catch {
    return true
  }
}

function normIp(ip: string): string {
  return ip.trim().toLowerCase().replace(/:25565$/, '')
}

function go(kind: HubTileKind, _src = 'lobby_tile') {
  if (kind === 'wardrobe') {
    try {
      localStorage.setItem(SKIN_SEEN_KEY, '1')
    } catch {}
    useUi.getState().setScreen('skins')
    return
  }
  if (kind === 'worlds') {
    useUi.getState().setScreen('worlds')
    return
  }
  track('servers_open', {})
  useUi.getState().setScreen('servers')
}

export interface HubTileDaily {
  title: string
  sub: string
  ribbon: string | null
  hot: boolean
  onClick: () => void
  art?: string
}

interface PreviewEntry {
  key: string
  name: string
}

const PREVIEW_MAX = 3

export function HubTile({ kind, className, daily }: { kind: HubTileKind; className?: string; daily?: HubTileDaily }) {
  const t = useT()
  const profiles = useProfiles((s) => s.profiles)
  const onLobby = useUi((s) => s.screen === 'play')
  const [saved, setSaved] = useState<PreviewEntry[]>([])
  const [tick, setTick] = useState(0)

  useEffect(() => {
    if (kind !== 'server' && kind !== 'worlds') return
    const event = kind === 'worlds' ? 'm-worlds-changed' : 'm-servers-changed'
    const bump = () => setTick((n) => n + 1)
    window.addEventListener(event, bump)
    return () => window.removeEventListener(event, bump)
  }, [kind])

  useEffect(() => {
    if (kind !== 'server' && kind !== 'worlds') return
    let alive = true
    const loadSaved = async () => {
      if (!hasTauri() || !profiles.length) {
        if (alive) setSaved([])
        return
      }
      if (kind === 'worlds') {
        const collected: { key: string; name: string; lastPlayed: number }[] = []
        for (const p of profiles) {
          try {
            const list = await worldDetails(p.name)
            if (!Array.isArray(list)) continue
            for (const w of list) {
              if (!w.folder) continue
              collected.push({
                key: `${p.name}::${w.folder}`,
                name: (w.name || '').trim() || w.folder,
                lastPlayed: w.lastPlayed || 0,
              })
            }
          } catch {}
        }
        collected.sort((a, b) => b.lastPlayed - a.lastPlayed)
        if (alive) setSaved(collected.map(({ key, name }) => ({ key, name })))
        return
      }
      const seen = new Set<string>()
      const next: PreviewEntry[] = []
      for (const p of profiles) {
        try {
          const list = await listServers(p.name)
          if (!Array.isArray(list)) continue
          for (const s of list) {
            if (!s.ip) continue
            const key = normIp(s.ip)
            if (!key || seen.has(key)) continue
            seen.add(key)
            next.push({ key: s.ip.trim(), name: (s.name || '').trim() || s.ip.trim() })
          }
        } catch {}
      }
      if (alive) setSaved(next)
    }
    void loadSaved()
    return () => {
      alive = false
    }
  }, [kind, profiles, onLobby, tick])

  const skin = kind === 'wardrobe'
  const isWorlds = kind === 'worlds' && !daily
  const isServer = kind === 'server' && !daily
  const hasPreviewKind = isServer || isWorlds
  const skinNew = skin && !skinSeen()
  const hot = !!daily?.hot || skinNew
  const title = daily ? daily.title : skin ? t('Мой скин') : isWorlds ? 'Mis mundos' : t('Мои серверы')
  const count = saved.length
  const sub = daily
    ? daily.sub
    : skin
      ? skinNew
        ? t('Загрузи свой')
        : null
      : isWorlds
        ? count > 0
          ? `${count} ${count === 1 ? 'mundo' : 'mundos'}`
          : null
        : count > 0
          ? pluralForm(count, t('{n} сервер'), t('{n} сервера'), t('{n} серверов')).replace('{n}', String(count))
          : null
  const ribbon = daily?.ribbon ?? null
  const preview = hasPreviewKind ? saved.slice(0, PREVIEW_MAX) : []
  const extra = hasPreviewKind ? Math.max(0, count - PREVIEW_MAX) : 0
  return (
    <button
      type="button"
      className={
        'ht ht-' +
        kind +
        (hot ? ' is-gift' : '') +
        (sub ? ' has-sub' : '') +
        (preview.length ? ' has-servers' : '') +
        (className ? ' ' + className : '')
      }
      data-sound="nav"
      data-track={'tile_' + (daily ? 'daily' : kind)}
      data-section="lobby_tiles"
      onClick={() => (daily ? daily.onClick() : go(kind, 'lobby_tile'))}
      aria-label={title + (sub ? ': ' + sub : '')}
    >
      <span className="ht-frame" aria-hidden="true">
        <span className="ht-plate">
          <span className="ht-rays" />
          <span className="ht-edge-t" />
        </span>
      </span>
      {isServer ? <span className="px-run-ring ht-run" aria-hidden="true" /> : null}
      <span className="ht-artbox" aria-hidden="true">
        <img className="ht-art" src={daily?.art || ART[kind]} alt="" draggable={false} />
      </span>
      <span className="ht-band">
        <span className="ht-band-head">
          <b className="ht-title">{title}</b>
          {sub ? <span className="ht-sub">{sub}</span> : null}
        </span>
        {preview.length ? (
          <span className="ht-srv-list" aria-hidden="true">
            {preview.map((s) => (
              <span className="ht-srv-item" key={s.key}>
                <span className="ht-srv-dot" />
                <span className="ht-srv-name">{s.name}</span>
              </span>
            ))}
            {extra > 0 ? <span className="ht-srv-more">+{extra}</span> : null}
          </span>
        ) : null}
        {ribbon ? <span className="ht-ribbon">{ribbon}</span> : null}
      </span>
      {hot ? (
        <span className="ht-gift" aria-hidden="true">
          !
        </span>
      ) : null}
    </button>
  )
}

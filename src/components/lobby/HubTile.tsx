import { useEffect, useState } from 'react'
import { track } from '../../lib/telemetry'
import { useUi } from '../../state/ui'
import '../../styles/pixel/hubtile.css'
import { useT } from '../../i18n'

import { useProfiles } from '../../state/profiles'
import { listServers } from '../../ipc/commands'
import { hasTauri } from '../../ipc/tauri'
import { usePlayStats } from '../../state/playStats'

export type HubTileKind = 'server' | 'wardrobe'

const ART: Record<HubTileKind, string> = {
  server: '/lobby/duo@2x.webp',
  wardrobe: '/lobby/capes@2x.png',
}

const SKIN_SEEN_KEY = 'm-skin-seen'
const skinSeen = () => {
  try {
    return localStorage.getItem(SKIN_SEEN_KEY) === '1'
  } catch {
    return true
  }
}

function go(kind: HubTileKind, _src = 'lobby_tile') {
  if (kind === 'wardrobe') {
    try {
      localStorage.setItem(SKIN_SEEN_KEY, '1')
    } catch {}
    useUi.getState().setScreen('skins')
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

export function HubTile({ kind, className, daily }: { kind: HubTileKind; className?: string; daily?: HubTileDaily }) {
  const t = useT()
  const profiles = useProfiles((s) => s.profiles)
  const recentStats = usePlayStats((s) => s.stats.servers)
  const [servers, setServers] = useState(0)

  useEffect(() => {
    if (kind !== 'server') return
    let alive = true
    const countSaved = async () => {
      const set = new Set<string>()
      // 1. servers.dat en perfiles
      if (hasTauri() && profiles.length) {
        for (const p of profiles) {
          try {
            const list = await listServers(p.name)
            if (Array.isArray(list)) {
              for (const s of list) {
                if (s.ip) set.add(s.ip.toLowerCase().trim())
              }
            }
          } catch {}
        }
      }
      // 2. localStorage
      try {
        const raw = localStorage.getItem('m-saved-servers')
        if (raw) {
          const parsed = JSON.parse(raw)
          if (Array.isArray(parsed)) {
            for (const s of parsed) {
              if (s.ip) set.add(s.ip.toLowerCase().trim())
            }
          }
        }
      } catch {}
      // 3. playStats
      for (const stat of recentStats) {
        if (stat.key) set.add(stat.key.toLowerCase().trim())
      }
      if (alive) {
        setServers(set.size)
      }
    }
    void countSaved()
    return () => {
      alive = false
    }
  }, [kind, profiles, recentStats])

  const skin = kind === 'wardrobe'
  const skinNew = skin && !skinSeen()
  const hot = !!daily?.hot || skinNew
  const title = daily ? daily.title : skin ? t('Мой скин') : t('Мои серверы')
  const sub = daily
    ? daily.sub
    : skin
      ? skinNew
        ? t('Загрузи свой')
        : null
      : servers > 0
        ? t('{n} сервер', { n: servers })
        : null
  const ribbon = daily?.ribbon ?? null
  return (
    <button
      type="button"
      className={'ht ht-' + kind + (hot ? ' is-gift' : '') + (sub ? ' has-sub' : '') + (className ? ' ' + className : '')}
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
      {kind === 'server' && !daily ? <span className="px-run-ring ht-run" aria-hidden="true" /> : null}
      <span className="ht-artbox" aria-hidden="true">
        <img className="ht-art" src={daily?.art || ART[kind]} alt="" draggable={false} />
      </span>
      <span className="ht-band">
        <b className="ht-title">{title}</b>
        {sub ? <span className="ht-sub">{sub}</span> : null}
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

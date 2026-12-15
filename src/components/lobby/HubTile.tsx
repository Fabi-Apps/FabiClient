import { useEffect, useState } from 'react'
import { hasMillidaAccount } from '../../lib/api'
import { myServerCount, openHosting } from '../../state/hostingEntry'
import { track } from '../../lib/telemetry'
import { useUi } from '../../state/ui'
import '../../styles/pixel/hubtile.css'
import { useT } from '../../i18n'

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

function go(kind: HubTileKind, src = 'lobby_tile') {
  if (kind === 'wardrobe') {
    try {
      localStorage.setItem(SKIN_SEEN_KEY, '1')
    } catch {}
    useUi.getState().setScreen('skins')
    return
  }
  track('hosting_open', {})
  openHosting(src)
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
  const [servers, setServers] = useState(0)
  useEffect(() => {
    if (kind !== 'server') return
    let alive = true
    myServerCount()
      .then((n) => {
        if (!alive) return
        if (n === null) n = hasMillidaAccount() ? null : 0
        if (n === null) return
        setServers(n)
      })
      .catch(() => {})
    return () => {
      alive = false
    }
  }, [kind])

  const skin = kind === 'wardrobe'
  const skinNew = skin && !skinSeen()
  const hot = !!daily?.hot || skinNew
  const title = daily ? daily.title : skin ? t('Мой скин') : t('Мой сервер')
  const sub = daily
    ? daily.sub
    : skin
      ? skinNew
        ? t('Загрузи свой')
        : null
      : servers
        ? t('Мои серверы')
        : t('Свой сервер')
  const ribbon = daily?.ribbon ?? null
  return (
    <button
      type="button"
      className={'ht ht-' + kind + (hot ? ' is-gift' : '') + (className ? ' ' + className : '')}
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

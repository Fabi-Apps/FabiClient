import { setScreen } from '../../state/ui'
import { useT } from '../../i18n'
import '../../styles/pixel/hubtile.css'
import '../../styles/pixel/servers-tile.css'

/** Entry point to the launcher's local/manual server list, independent of the retired ranking. */
export function ServersTile(_props: { on: boolean }) {
  const t = useT()
  return (
    <button
      type="button"
      className="ht ht-servers"
      data-sound="nav"
      data-track="tile_servers"
      data-section="lobby_tiles"
      onClick={() => setScreen('servers')}
      aria-label={t('Серверы')}
    >
      <span className="ht-frame" aria-hidden="true">
        <span className="ht-plate">
          <span className="ht-rays" />
          <span className="ht-edge-t" />
        </span>
      </span>
      <span className="px-run-ring ht-run" aria-hidden="true" />
      <span className="ht-artbox" aria-hidden="true">
        <img className="ht-art" src="/lobby/servers@2x.png" alt="" draggable={false} />
      </span>
      <span className="ht-band">
        <b className="ht-title">{t('Серверы')}</b>
      </span>
    </button>
  )
}

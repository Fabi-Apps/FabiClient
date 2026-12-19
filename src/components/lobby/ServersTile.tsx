import { openModal } from '../../state/ui'
import '../../styles/pixel/hubtile.css'
import '../../styles/pixel/servers-tile.css'

/** Lobby tile that opens the real Changelog modal (Todos, Launcher, Mod). */
export function ServersTile(_props: { on: boolean }) {
  return (
    <button
      type="button"
      className="ht ht-servers"
      data-sound="nav"
      data-track="tile_changelog"
      data-section="lobby_tiles"
      onClick={() => openModal('wnModal')}
      aria-label="Changelog"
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
        <b className="ht-title">Changelog</b>
      </span>
    </button>
  )
}

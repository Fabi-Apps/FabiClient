import { Icon } from '../Icon'
import type { LobbyMode } from '../../state/lobbyMode'
import { openSettings } from '../../state/ui'
import { useT } from '../../i18n'

export function LobbyChips(_props: { on: boolean; mode?: LobbyMode | null }) {
  const t = useT()

  return (
    <div className="lobby-chips">
      <button className="lchip" data-sound="open" data-track="clips_open" onClick={() => openSettings('clips')}>
        <Icon id="i-camera" />
        <b>{t('Клипы')}</b>
      </button>
    </div>
  )
}

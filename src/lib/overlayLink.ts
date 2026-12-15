import { hasTauri, tauri } from '../ipc/tauri'
import type { OverlayCard } from '../ipc/commands'
import { setScreen } from '../state/ui'
import { restoreLauncher } from './window'

function handle(card: OverlayCard) {
  restoreLauncher()
  if (card.open === 'daily') {
    setScreen('skins')
    return
  }
  setScreen('play')
}

export function initOverlayLink() {
  if (!hasTauri()) return
  const T = tauri()
  if (!T) return
  void T.event.listen<OverlayCard>('overlay-open', (e) => handle(e.payload)).catch(() => {})
}

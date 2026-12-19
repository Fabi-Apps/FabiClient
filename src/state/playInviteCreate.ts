import { showToast } from './ui'
import { t } from '../i18n'
import { deliverPendingInvite, inviteServer, loadMyServers, queueInvites, sendServerInvite, usePlayInvite } from './playInvite'
import type { InviteTarget } from './playInvite'

/**
 * "Create server and invite" by one button (29.11.2026): hosting is no longer available.
 */
export async function createAndInvite(targets: InviteTarget[]): Promise<void> {
  if (!targets.length) return
  const list = await loadMyServers(15_000)
  const s = inviteServer(list)
  if (s) {
    for (const x of targets) await sendServerInvite(x, s)
    return
  }
  queueInvites(targets)
  if (list.length) {
    // Сервер есть, но ещё не запущен: подождём адрес здесь.
    watchForServer()
    showToast(t('Сервер запускается — позовём, как будет готов'))
    return
  }
  // Without a server - hosting is no longer available; show toast.
  showToast(t('Хостинг серверов временно недоступен'))
}

/** Плита "Играть с друзьями" для новичков без сервера — хостинг больше не доступен. */
export function quickFreeServer(src: string): Promise<void> {
  showToast(t('Хостинг серверов временно недоступен'))
  return Promise.resolve()
}

let watching = 0

/** Пока ждём адрес нового сервера, спрашиваем список раз в 4 с, не дольше трёх минут. */
function watchForServer() {
  if (watching) return
  const until = Date.now() + 3 * 60_000
  watching = window.setInterval(() => {
    if (Date.now() > until || !usePlayInvite.getState().pending.length) {
      window.clearInterval(watching)
      watching = 0
      return
    }
    void loadMyServers(0).then((l) => deliverPendingInvite(l))
  }, 4000)
}


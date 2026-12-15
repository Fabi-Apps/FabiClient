import { HubSearch, MyServers } from './HubSearch'
import { FriendServers } from './FriendServers'
import type { LobbyMode } from '../../state/lobbyMode'
import { useT } from '../../i18n'

/**
 * Вкладка «Мои серверы» хаба: поиск сервера по имени или адресу,
 * сохранённые и недавние серверы для быстрого входа.
 */
export function ServersPane({ on, onPlay, part }: { on: boolean; onPlay: (m: LobbyMode) => void; part?: 'own' | 'find' }) {
  const t = useT()

  return (
    <>
      <section className="ph-shelf">
        <div className="ph-shelf-head">
          <h2>{part === 'own' ? t('Мои серверы') : t('Зайти на сервер')}</h2>
        </div>
        <HubSearch placeholder={t('Имя или адрес сервера')} onServer={onPlay} />
      </section>

      <MyServers title={t('Мои серверы')} limit={12} onPlay={onPlay} />
      <FriendServers on={on} onPlay={onPlay} />
    </>
  )
}

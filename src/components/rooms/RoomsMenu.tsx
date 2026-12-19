import { useState } from 'react'
import { Icon } from '../Icon'
import { useRooms, type Room } from '../../lib/rooms'
import { RoomsBrowser } from './RoomsBrowser'
import { RoomManage } from './RoomManage'
import { useT } from '../../i18n'
import '../../styles/pixel/party-invite.css'
import '../../styles/pixel/rooms.css'
import '../../styles/pixel/rooms-v4.css'

/**
 * Комнаты как в Goose Goose Duck: список живых серверов, поиск и фильтр, клик по строке — сразу в игре.
 */
export function RoomsMenu({ close }: { close: () => void }) {
  const t = useT()
  const { rooms, failed, reload } = useRooms(true)
  const [manage, setManage] = useState<Room | null>(null)

  /** «Назад» слева сверху: на шаг выше, из списка — закрыть окно. */
  const goBack = () => {
    if (manage) setManage(null)
    else close()
  }

  return (
    <div className="prm-back" onPointerDown={close}>
      <div className="prm-win rooms-win" role="dialog" aria-modal="true" aria-label={t('Комнаты')} data-section="rooms" onPointerDown={(e) => e.stopPropagation()}>
        <section className="prm-main rooms-main">
          <div className="rooms-head">
            <button className="btn secondary rooms-back" data-track="rooms_back" onClick={goBack}>
              <Icon id="i-chev-l" />
              {t('Назад')}
            </button>
            <h2 className="prm-h">{manage ? manage.name : t('Комнаты')}</h2>
          </div>

          {manage ? (
            <RoomManage
              room={manage}
              back={() => setManage(null)}
              closed={() => {
                setManage(null)
                reload()
              }}
            />
          ) : (
            <RoomsBrowser onManage={setManage} rooms={rooms} failed={failed} reload={reload} close={close} />
          )}
        </section>
      </div>
    </div>
  )
}

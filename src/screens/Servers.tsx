import { Icon } from '../components/Icon'
import { useT } from '../i18n'
import { setScreen } from '../state/ui'

/** The public rating catalogue has been removed; keep this route pointed at local/manual servers. */
export function Servers({ on }: { on: boolean }) {
  const t = useT()
  return (
    <section className={'screen' + (on ? ' on' : '')} id="s-servers">
      <div className="page-head">
        <h1>{t('Серверы')}</h1>
      </div>
      <div className="cat-empty">
        <button className="btn md primary" data-sound="nav" onClick={() => setScreen('hosting')}>
          <Icon id="i-server" /> {t('Мои серверы')}
        </button>
      </div>
    </section>
  )
}

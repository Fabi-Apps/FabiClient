import { useCallback, useEffect, useRef, useState } from 'react'
import { toggleContent, fabiInstall, fabiStatus, type FabiStatus } from '../ipc/commands'
import { apiErrorText } from '../lib/apiError'
import { Icon } from './Icon'
import { showToast } from '../state/ui'
import { useT } from '../i18n'

const LOADER_TITLE: Record<string, string> = {
  fabric: 'Fabric',
  quilt: 'Quilt',
  forge: 'Forge',
  neoforge: 'NeoForge',
  legacyfabric: 'Legacy Fabric',
  vanilla: 'Vanilla',
}

/*
 * Fila de FabiClient Mod en la página de la instancia (pestaña «Contenido»).
 * Usa exactamente la misma estructura de 5 columnas que el resto de mods:
 * checkbox vacío, icono, nombre + descripción, versión + origen (con acción
 * compacta .bpg-verup cuando hay actualización o botón primario para instalar),
 * interruptor (.tgl). No tiene papelera: el mod solo se puede desactivar.
 */

export function FabiCard({ profile, onChanged }: { profile: string; onChanged?: () => void }) {
  const t = useT()
  const [status, setStatus] = useState<FabiStatus | null>(null)
  const [loaded, setLoaded] = useState(false)
  const [busy, setBusy] = useState(false)
  const [wantOn, setWantOn] = useState(false)
  const seq = useRef(0)

  const refresh = useCallback(async () => {
    const mine = ++seq.current
    try {
      const st = await fabiStatus(profile)
      if (mine === seq.current) setStatus(st)
    } catch {
      // La instancia desapareció — la fila no se muestra.
      if (mine === seq.current) setStatus(null)
    }
    if (mine === seq.current) setLoaded(true)
  }, [profile])

  useEffect(() => {
    setWantOn(false)
    void refresh()
  }, [refresh])

  if (!loaded || !status) return null

  const installed = !!status.file
  const available = !!status.url
  const active = installed ? status.enabled : available && wantOn
  const update = installed && available && status.update

  const act = async (run: () => Promise<unknown>, done?: string, fail?: string) => {
    setBusy(true)
    try {
      await run()
      onChanged?.()
      if (done) showToast(done, 'ok')
    } catch (e) {
      showToast(apiErrorText(e, fail || t('Не удалось выполнить действие')), 'error')
    }
    await refresh()
    setBusy(false)
  }

  const install = () => act(() => fabiInstall(profile), t('FabiClient Mod установлен'), t('Не удалось установить FabiClient Mod'))
  const toggle = () => {
    if (busy) return
    if (!installed) {
      if (available) setWantOn((v) => !v)
      return
    }
    void act(() => toggleContent(profile, 'mod', status.file, !status.enabled))
  }

  const loader = LOADER_TITLE[status.loader] ?? status.loader
  const description = t('Скины, плащи, косметика и эмоции прямо в игре')
  const note = !installed
    ? available
      ? description
      : t('Нет сборки FabiClient Mod для {loader} {mc}', { loader: loader || status.loader, mc: status.game_version })
    : update
      ? t('Установлена {version}, вышла новее', { version: status.client })
      : description

  return (
    <div
      className={'bpg-row' + (active ? '' : ' off')}
      data-fabi={installed ? (update ? 'update' : active ? 'on' : 'off') : 'none'}
    >
      <div className="bpg-row-main">
        <span aria-hidden="true" />
        <span className="bpg-art">
          <img src="/fabiclient-mod-icon.png" alt="" draggable={false} />
        </span>
        <span className="bpg-body">
          <span className="bpg-title">
            <b>FabiClient Mod</b>
            {active ? null : <span className="bpg-tag">{t('выключен')}</span>}
          </span>
          <span className="bpg-sub" title={status.reason || status.url || note}>
            {note}
          </span>
        </span>
        <span className="bpg-ver">
          {!installed && available && wantOn ? (
            <button
              className="btn sm primary"
              data-track="fabi_install"
              disabled={busy}
              onClick={install}
            >
              <Icon id="i-brush" />
              {busy ? t('Ставим…') : t('Установить')}
            </button>
          ) : (
            <>
              <b title={status.client || status.file || 'FabiClient Mod'}>{status.client || '—'}</b>
              {available && update ? (
                <button
                  className="bpg-verup"
                  data-track="fabi_update"
                  disabled={busy}
                  title={t('Обновить')}
                  onClick={install}
                >
                  <Icon id="i-arrow-up" />
                  <span>{busy ? t('Ставим…') : t('до {version}', { version: status.version })}</span>
                </button>
              ) : (
                <small>FabiClient</small>
              )}
            </>
          )}
        </span>
        <span className="bpg-acts">
          {installed || available ? (
            <span
              className={'tgl' + (active ? ' on' : '') + (busy ? ' busy' : '')}
              data-track="fabi_toggle"
              role="switch"
              aria-checked={active}
              aria-label={
                active
                  ? t('Выключить {name}', { name: 'FabiClient Mod' })
                  : t('Включить {name}', { name: 'FabiClient Mod' })
              }
              tabIndex={0}
              onClick={toggle}
              onKeyDown={(e) => {
                if (e.key !== ' ' && e.key !== 'Enter') return
                e.preventDefault()
                e.stopPropagation()
                toggle()
              }}
            />
          ) : null}
        </span>
      </div>
    </div>
  )
}

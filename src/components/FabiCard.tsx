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
 * hueco de checkbox, icono, nombre + descripción, versión + origen (con acción
 * compacta .bpg-verup solo cuando hay actualización), interruptor (.tgl).
 * No tiene papelera: el mod se instala al activarlo y solo se puede desactivar.
 */

export function FabiCard({ profile, onChanged }: { profile: string; onChanged?: () => void }) {
  const t = useT()
  const [status, setStatus] = useState<FabiStatus | null>(null)
  const [loaded, setLoaded] = useState(false)
  const [busy, setBusy] = useState<'install' | 'toggle' | null>(null)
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
    void refresh()
  }, [refresh])

  if (!loaded || !status) return null

  const installed = !!status.file
  const available = !!status.url
  const active = installed && status.enabled
  const update = installed && available && status.update
  const installing = busy === 'install'

  const act = async (kind: 'install' | 'toggle', run: () => Promise<unknown>, done?: string, fail?: string) => {
    setBusy(kind)
    try {
      await run()
      onChanged?.()
      if (done) showToast(done, 'ok')
    } catch (e) {
      showToast(apiErrorText(e, fail || t('Не удалось выполнить действие')), 'error')
    } finally {
      await refresh()
      setBusy(null)
    }
  }

  const install = () =>
    act('install', () => fabiInstall(profile), t('FabiClient Mod установлен'), t('Не удалось установить FabiClient Mod'))
  const toggle = () => {
    if (busy) return
    if (!installed) {
      if (available) void install()
      return
    }
    void act('toggle', () => toggleContent(profile, 'mod', status.file, !status.enabled))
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
          <span className="bpg-sub" title={status.reason || note}>
            {note}
          </span>
        </span>
        <span className="bpg-ver">
          <b title={status.client || status.file || 'FabiClient Mod'}>{status.client || '—'}</b>
          {installing ? (
            <small>{t('Ставим…')}</small>
          ) : available && update ? (
            <button
              className="bpg-verup"
              data-track="fabi_update"
              disabled={!!busy}
              title={t('Обновить {name} до {version}', { name: 'FabiClient Mod', version: status.version })}
              onClick={install}
            >
              <Icon id="i-arrow-up" />
              <span>{t('до {version}', { version: status.version })}</span>
            </button>
          ) : (
            <small>FabiClient</small>
          )}
        </span>
        <span className="bpg-acts">
          {installed || available ? (
            <span
              className={'tgl' + (active ? ' on' : '') + (busy ? ' busy' : '')}
              data-track={installed ? 'fabi_toggle' : 'fabi_install'}
              role="switch"
              aria-checked={active}
              aria-disabled={!!busy || undefined}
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

import { useCallback, useEffect, useRef, useState } from 'react'
import { toggleContent, veloInstall, veloRemove, veloStatus, type VeloStatus } from '../ipc/commands'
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
 * compacta .bpg-verup cuando hay actualización o instalación disponible),
 * interruptor (.tgl) y papelera (.bpg-del).
 */

export function VeloCard({ profile, onChanged }: { profile: string; onChanged?: () => void }) {
  const t = useT()
  const [status, setStatus] = useState<VeloStatus | null>(null)
  const [loaded, setLoaded] = useState(false)
  const [busy, setBusy] = useState(false)
  const seq = useRef(0)

  const refresh = useCallback(async () => {
    const mine = ++seq.current
    try {
      const st = await veloStatus(profile)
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
  const enabled = installed && status.enabled
  const available = !!status.url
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

  const install = () => act(() => veloInstall(profile), t('Velo Client установлен'), t('Не удалось установить Velo Client'))
  const remove = () => act(() => veloRemove(profile), t('Velo Client удалён'), t('Не удалось удалить Velo Client'))
  const toggle = () => {
    if (busy) return
    if (!installed) {
      if (available) void install()
      return
    }
    void act(() => toggleContent(profile, 'mod', status.file, !status.enabled))
  }

  const loader = LOADER_TITLE[status.loader] ?? status.loader
  const note = !installed
    ? available
      ? t('от {author}', { author: 'FabiClient' })
      : t('Нет сборки FabiClient Mod для {loader} {mc}', { loader: loader || status.loader, mc: status.game_version })
    : update
      ? t('Установлена {version}, вышла новее', { version: status.client })
      : t('от {author}', { author: 'FabiClient' })

  return (
    <div
      className={'bpg-row' + (enabled ? '' : ' off')}
      data-velo={installed ? (update ? 'update' : enabled ? 'on' : 'off') : 'none'}
    >
      <div className="bpg-row-main">
        <span aria-hidden="true" />
        <span className="bpg-art">
          <Icon id="i-cape" />
        </span>
        <span className="bpg-body">
          <span className="bpg-title">
            <b>FabiClient Mod</b>
            {installed && !enabled ? <span className="bpg-tag">{t('выключен')}</span> : null}
          </span>
          <span className="bpg-sub" title={status.reason || status.url || note}>
            {note}
          </span>
        </span>
        <span className="bpg-ver">
          <b title={status.client || status.file || 'FabiClient Mod'}>{status.client || '—'}</b>
          {available && update ? (
            <button
              className="bpg-verup"
              data-track="velo_update"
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
        </span>
        <span className="bpg-acts">
          {installed || available ? (
            <span
              className={'tgl' + (enabled ? ' on' : '') + (busy ? ' busy' : '')}
              data-track={installed ? 'velo_toggle' : 'velo_install'}
              role="switch"
              aria-checked={enabled}
              aria-label={
                !installed
                  ? t('Установить') + ' FabiClient Mod'
                  : enabled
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
          {installed ? (
            <button
              className="icon-btn del bpg-del"
              data-track="velo_remove"
              disabled={busy}
              aria-label={t('Удалить')}
              title={t('Удалить')}
              onClick={remove}
            >
              <Icon id="i-trash" />
            </button>
          ) : null}
        </span>
      </div>
    </div>
  )
}

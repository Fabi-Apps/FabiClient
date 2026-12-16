import { useCallback, useEffect, useRef, useState } from 'react'
import { veloInstall, veloRemove, veloStatus, type VeloStatus } from '../ipc/commands'
import { apiErrorText } from '../lib/apiError'
import { Icon } from './Icon'
import { showToast } from '../state/ui'
import { t, useT } from '../i18n'

/*
 * Tarjeta de FabiClient Mod en la página de la instancia (pestaña «Contenido»): el mod
 * de Fabric propio, descargado en caliente desde los releases de GitHub del repo
 * fabianfamr/FabiClient (compilado por Actions). Solo se muestra en instancias
 * Fabric-like: el jar está compilado para Fabric, en Forge y NeoForge no funcionaría.
 * Se instala como un mod normal — el archivo va a mods/ de la instancia, la
 * actualización reemplaza la versión anterior. En instancias de servidor (donde el
 * servidor manda los mods) no hay tarjeta: ahí no se puede cambiar el contenido.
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
      // GitHub недоступен или сборка исчезла — карточка просто не показывается.
      if (mine === seq.current) setStatus(null)
    }
    if (mine === seq.current) setLoaded(true)
  }, [profile])

  useEffect(() => {
    void refresh()
  }, [refresh])

  if (!loaded) return null

  const installed = !!status
  const fresh = installed && !status.update

  const act = async (run: () => Promise<unknown>, done: string, fail: string) => {
    setBusy(true)
    try {
      await run()
      onChanged?.()
      showToast(done, 'ok')
    } catch (e) {
      showToast(apiErrorText(e, fail), 'error')
    }
    await refresh()
    setBusy(false)
  }

  const install = () => act(() => veloInstall(profile), t('Velo Client установлен'), t('Не удалось установить Velo Client'))
  const remove = () => act(() => veloRemove(profile), t('Velo Client удалён'), t('Не удалось удалить Velo Client'))

  const note = !installed
    ? t('FPS, HUD, PvP-инструменты и косметика Velo — Fabric-клиент одним файлом')
    : status.update
      ? t('Установлена {version}, вышла новее', { version: status.client })
      : t('Установлена {version} для Minecraft {mc}', { version: status.client, mc: status.mc })

  return (
    <div className="bpg-row" data-velo={installed ? (fresh ? 'on' : 'update') : 'none'}>
      <div className="bpg-row-main">
        <span aria-hidden="true" />
        <span className="bpg-art">
          <Icon id="i-flame" />
        </span>
        <span className="bpg-body">
          <span className="bpg-title">
            <b>FabiClient Mod</b>
            {status?.update ? <span className="bpg-tag">{t('есть обновление')}</span> : null}
          </span>
          <span className="bpg-sub" title={note}>
            {note}
          </span>
        </span>
        <span className="bpg-ver">
          {!installed || status.update ? (
            <button className="btn sm primary" data-track={installed ? 'velo_update' : 'velo_install'} disabled={busy} onClick={install}>
              <Icon id="i-download" />
              {busy ? t('Ставим…') : installed ? t('Обновить') : t('Установить')}
            </button>
          ) : (
            <>
              <b>{status.client}</b>
              <small>Fabi</small>
            </>
          )}
        </span>
        <span className="bpg-acts">
          {installed ? (
            <button className="btn sm secondary" data-track="velo_remove" disabled={busy} onClick={remove}>
              {t('Удалить')}
            </button>
          ) : null}
        </span>
      </div>
    </div>
  )
}

import { useCallback, useEffect, useRef, useState } from 'react'
import { openUrl, veloInstall, veloRemove, veloStatus, type VeloStatus } from '../ipc/commands'
import { apiErrorText } from '../lib/apiError'
import { Icon } from './Icon'
import { showToast } from '../state/ui'
import { t, useT } from '../i18n'

const LOADER_TITLE: Record<string, string> = {
  fabric: 'Fabric',
  quilt: 'Quilt',
  forge: 'Forge',
  neoforge: 'NeoForge',
  legacyfabric: 'Legacy Fabric',
  vanilla: 'Vanilla',
}

/*
 * Tarjeta de FabiClient Mod en la página de la instancia (pestaña «Contenido»): el
 * mod propio, publicado como catálogo de variantes en el CDN
 * (cdn.fabiapps.us.ci/mod/variants.json y jars en cdn.fabiapps.us.ci/mod/…).
 * El catálogo dice qué variante toca a cada cargador (Fabric/Quilt, Forge o
 * NeoForge) y su rango de Minecraft; el jar se descarga en caliente desde ese CDN
 * (con el release mod-latest de GitHub como respaldo) y se verifica sha256 y
 * tamaño. Se instala como un mod normal — el archivo va a mods/ de la instancia,
 * la actualización reemplaza la versión anterior — y ofrece un enlace directo al
 * jar. En instancias de servidor (donde el servidor manda los mods) no hay
 * tarjeta: ahí no se puede cambiar el contenido.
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
      // La instancia desapareció — la tarjeta no se muestra.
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
  const update = installed && available && status.update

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

  const loader = LOADER_TITLE[status.loader] ?? status.loader
  const note = !installed
    ? available
      ? t('Косметика и гардероб FabiClient в игре — мод для Fabric, Quilt, Forge и NeoForge одним файлом')
      : t('Нет сборки FabiClient Mod для {loader} {mc}', { loader: loader || status.loader, mc: status.game_version })
    : update
      ? t('Установлена {version}, вышла новее', { version: status.client })
      : t('Установлена {version} для Minecraft {mc}', { version: status.client, mc: status.mc })

  return (
    <div className="bpg-row" data-velo={installed ? (update ? 'update' : 'on') : 'none'}>
      <div className="bpg-row-main">
        <span aria-hidden="true" />
        <span className="bpg-art">
          <Icon id="i-cape" />
        </span>
        <span className="bpg-body">
          <span className="bpg-title">
            <b>FabiClient Mod</b>
            {update ? <span className="bpg-tag">{t('есть обновление')}</span> : null}
          </span>
          <span className="bpg-sub" title={status.reason || status.url || note}>
            {note}
          </span>
        </span>
        <span className="bpg-ver">
          {available && (!installed || update) ? (
            <button className="btn sm primary" data-track={installed ? 'velo_update' : 'velo_install'} disabled={busy} onClick={install}>
              <Icon id="i-download" />
              {busy ? t('Ставим…') : installed ? t('Обновить') : t('Установить')}
            </button>
          ) : installed ? (
            <>
              <b>{status.client}</b>
              <small>FabiClient</small>
            </>
          ) : null}
        </span>
        <span className="bpg-acts">
          {available ? (
            <button className="btn sm secondary" data-track="velo_download" title={status.url} onClick={() => void openUrl(status.url)}>
              <Icon id="i-ext" />
              {t('Скачать')}
            </button>
          ) : null}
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

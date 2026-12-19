import { Icon } from '../Icon'
import { Slider } from '../Slider'
import { Row } from '../SetKit'
import { radioOn, useMusic } from '../../state/music'
import { MUSIC_PLATFORMS } from '../../lib/musicLinks'
import { hasTauri } from '../../ipc/tauri'
import { openUrl } from '../../ipc/commands'
import { useT } from '../../i18n'

const openExternal = (url: string) => {
  if (hasTauri()) void openUrl(url)
  else window.open(url, '_blank', 'noopener,noreferrer')
}

export function MusicPlayer() {
  const t = useT()
  const level = useMusic((s) => s.level)
  const setVolume = useMusic((s) => s.setVolume)
  const tracks = useMusic((s) => s.tracks)
  const index = useMusic((s) => s.index)
  const on = useMusic((s) => radioOn(s))
  const own = useMusic((s) => s.own)
  const { prev, next, play, removeOwn, addOwn, openFolder } = useMusic.getState()
  const cur = tracks[index]
  const single = tracks.length < 2

  return (
    <>
      <Row title={t('Музыкальные платформы')} hint={t('Открой любимый сервис во внешнем приложении или браузере')} keys="музыка youtube music youtube spotify soundcloud apple music">
        <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'flex-end', gap: 8, width: 'min(70vw, 640px)' }}>
          {MUSIC_PLATFORMS.map((platform) => (
            <button key={platform.id} className="btn sm secondary" onClick={() => openExternal(platform.url)}>
              <Icon id="i-ext" />
              {platform.name}
            </button>
          ))}
        </div>
      </Row>

      <Row
        title={t('Своя музыка')}
        hint={own.length ? t('Локальных треков: {n}', { n: own.length }) : t('Добавь аудиофайлы с компьютера — они останутся локально')}
        keys="музыка треки файлы локальные"
      >
        <button className="btn sm primary" data-track="music_add" onClick={() => void addOwn()}>
          <Icon id="i-plus" />
          {t('Добавить треки')}
        </button>
        <button className="btn sm secondary" aria-label={t('Открыть папку с музыкой')} data-track="music_folder" onClick={openFolder}>
          <Icon id="i-folder" />
        </button>
      </Row>

      {own.map((track) => {
        const playing = cur?.src === track.src && on
        return (
          <Row key={track.src} title={track.title} hint={playing ? t('Играет') : undefined} keys={'музыка ' + track.title}>
            <button className="btn sm ghost" aria-label={t('Играть {title}', { title: track.title })} onClick={() => play(tracks.indexOf(track))}>
              <Icon id={playing ? 'i-music' : 'i-play'} />
            </button>
            <button className="btn sm ghost" aria-label={t('Убрать {title}', { title: track.title })} onClick={() => void removeOwn(track.file || '')}>
              <Icon id="i-x" />
            </button>
          </Row>
        )
      })}

      <Row title={t('Громкость локальной музыки')} hint={cur ? cur.title : undefined} keys="музыка громкость локальная сезонная">
        {tracks.length > 0 ? (
          <>
            <button className="btn sm ghost" aria-label={t('Предыдущий трек')} disabled={single} onClick={prev}>
              <Icon id="i-chev-l" />
            </button>
            <button className="btn sm ghost" aria-label={t('Следующий трек')} disabled={single} onClick={next}>
              <Icon id="i-chev-r" />
            </button>
          </>
        ) : null}
        <div className="s2-slider">
          <Slider value={level} min={0} max={100} onChange={setVolume} />
          <span className="s2-val">{level + '%'}</span>
        </div>
      </Row>
    </>
  )
}

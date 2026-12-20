import { Suspense, lazy, useEffect, useRef, useState } from 'react'
import { MilliRunner } from '../components/ogonek/MilliRunner'
import { Icon } from '../components/Icon'
import { tx, useLocale, useMarketOffers, useT } from '../i18n'
import { BuildIcon } from '../components/playhub/BuildIcon'
import { Installs } from '../components/Installs'
import { RunningGames } from '../components/lobby/RunningGames'
import { LobbyFigure } from '../components/lobby/LobbyFigure'
import { EmoteBubble } from '../components/lobby/EmoteBubble'
import { SkinCta } from '../components/lobby/SkinCta'
import { Recommend } from '../components/lobby/Recommend'
import { AnarchyArt } from '../components/playhub/AnarchyTile'
import { targetsAnarchy, anarchyServer } from '../lib/ownServer'
import { VISUALS_PRESET_ON, chosenPreset, openVisualsPicker, presetTitle, setVisualsTarget, useVisuals, visualsTarget } from '../lib/visualsPreset'
import { PxIcon } from '../components/PxIcon'
import { loaderTitle } from '../lib/versionBuild'
import { PixelField } from '../components/lobby/PixelField'
import { LobbyAmbience } from '../components/lobby/LobbyAmbience'
import { festiveActive, useFestive } from '../lib/festiveStore'
import { HubTile } from '../components/lobby/HubTile'
import { ServersTile } from '../components/lobby/ServersTile'
import { useHeroWallpaper } from '../components/HeroWallpaper'
import { LOADER_NAME, fmtPlaytime } from '../lib/format'
import { VIDEOS } from '../lib/wallpaper'
import { hasTauri } from '../ipc/tauri'
import { useProfiles } from '../state/profiles'
import { useLobby } from '../state/lobbyMode'
import type { LobbyMode } from '../state/lobbyMode'
import { playMode } from '../lib/lobbyPlay'
import { usePackUpdateHint } from '../lib/packUpdateHint'
import { usePremiumBuild } from '../lib/premiumBuild'
import { useWallpaper } from '../state/wallpaper'
import { convertFileSrc, pickWallpaper } from '../ipc/commands'
import { setScreen, showToast, useUi } from '../state/ui'
import { cancelPrelaunch, launchInProgress } from '../lib/launch'
import { scheduleLaunchWarm } from '../lib/launchWarm'
import { playButtonState } from '../lib/launchView'
import { playHoursLabel, playTier } from '../lib/playTiers'
import { isDayZero } from '../lib/retention'
import { LobbyChips } from '../components/lobby/LobbyChips'
import { usePromo } from '../state/promo'
import { ANARCHY, anarchyMode } from '../lib/ownServer'
import { useModUpdates } from '../state/modUpdates'
import { usePlayStats } from '../state/playStats'
import { stopRunningGame, useGame } from '../state/game'
import '../styles/pixel/play.css'
import '../styles/pixel/lobby.css'
import '../styles/pixel/retention.css'
import { liveInterval } from '../lib/liveInterval'
import { activateOnKey } from '../lib/a11yActions'

const REEL = [
  '/versions/26.3.webp',
  '/versions/1.20.1.webp',
  '/versions/1.21.11.webp',
  '/versions/26.2.webp',
  '/versions/1.21.4.webp',
  '/versions/1.16.5.webp',
  '/versions/1.12.2.webp',
]

function ModeReel() {
  const [i, setI] = useState(0)
  useEffect(() => {
    if (matchMedia('(prefers-reduced-motion: reduce)').matches) return
    return liveInterval(() => setI((n) => (n + 1) % REEL.length), 2600)
  }, [])
  return <img key={i} className="lobby-mode-reel" src={REEL[i]} alt="" />
}

const WinterNight = lazy(() => import('../components/festive/FestiveLayer').then((m) => ({ default: m.WinterNight })))

function LobbyBackdrop({ on }: { on: boolean }) {
  const festive = useFestive((s) => festiveActive(s) !== null)
  if (!festive) return <PixelField on={on} />
  return (
    <Suspense fallback={<PixelField on={on} />}>
      <WinterNight on={on} />
    </Suspense>
  )
}

function useDockLift() {
  const side = useRef<HTMLDivElement>(null)
  const who = useRef<HTMLDivElement>(null)
  useEffect(() => {
    const s = side.current
    const w = who.current
    const top = s?.querySelector<HTMLElement>('.lobby-side-top')
    if (!s || !w || !top || typeof ResizeObserver === 'undefined') return
    const sync = () => w.style.setProperty('--dock-lift', top.offsetTop + 'px')
    const ro = new ResizeObserver(sync)
    ro.observe(s)
    sync()
    return () => ro.disconnect()
  }, [])
  return { side, who }
}

export function Play({ on }: { on: boolean }) {
  const dock = useDockLift()
  const t = useT()
  const profiles = useProfiles((s) => s.profiles)
  const picked = useLobby((s) => s.picked)
  const loadLobby = useLobby((s) => s.load)
  const locale = useLocale()
  const wp = useWallpaper()
  const hero = useHeroWallpaper(false)
  const updates = useModUpdates()
  const playStats = usePlayStats((s) => s.stats)
  const statsLoaded = usePlayStats((s) => s.loaded)
  const anarchyLobby = usePromo((s) => s.promo.lobby === ANARCHY.mode)
  const anarchyPromo = useMarketOffers('partners') && anarchyLobby
  const running = useGame((s) => s.list)
  const gameStopping = useGame((s) => s.stopping)
  const prelaunch = useUi((s) => s.prelaunch)
  const hoursOf = (name: string) => playStats.builds.find((b) => b.key === name) || null

  useEffect(() => {
    if (on && profiles.length && profiles.length !== updates.scannedCount && !updates.scanning)
      void updates.scan()
  }, [on, profiles.length])

  useEffect(() => {
    if (on) void loadLobby()
  }, [on, locale])

  useEffect(() => {
    if (on) void usePlayStats.getState().refresh()
  }, [on])

  useEffect(() => {
    if (!wp.popOpen) return
    const onDoc = (e: MouseEvent) => {
      const target = e.target as HTMLElement
      if (target.closest('#wpPop')) return
      wp.setPopOpen(false)
    }
    document.addEventListener('click', onDoc)
    return () => document.removeEventListener('click', onDoc)
  }, [wp.popOpen])

  const tier = playTier(playStats.total_seconds)
  const dayZero = isDayZero({ ...playStats, loaded: statsLoaded }, running.length > 0 || prelaunch.open)
  const chosen: LobbyMode | null =
    picked && (picked.kind !== 'build' || profiles.some((p) => p.name === picked.name)) ? picked : null
  const mode: LobbyMode | null =
    chosen ?? (dayZero ? (anarchyPromo ? anarchyMode() : { kind: 'version', version: '1.21.11' }) : null)
  const sel = mode && mode.kind === 'build' ? profiles.find((p) => p.name === mode.name) || null : null
  const warmTarget = on && sel ? sel.name : null
  useEffect(() => scheduleLaunchWarm(warmTarget, launchInProgress), [warmTarget])
  const packUpdate = usePackUpdateHint(mode, profiles, on)
  const premiumBuild = usePremiumBuild(sel ? sel.name : null, on)
  const cardKind = mode ? (premiumBuild ? 'premium' : mode.kind) : null
  const btn = playButtonState({ modeKind: mode ? mode.kind : null, selected: sel ? sel.name : null, running, prelaunch })
  const selHours = sel ? hoursOf(sel.name) : null

  const modeId =
    mode?.kind === 'build'
      ? mode.name
      : mode?.kind === 'version'
        ? mode.version
        : mode?.kind === 'premium'
          ? mode.slug || mode.id
          : mode?.kind === 'server'
            ? mode.slug
            : undefined

  const modeArt =
    mode?.kind === 'build' && premiumBuild ? (
      premiumBuild.cover ? <img src={premiumBuild.cover} alt="" /> : null
    ) : mode?.kind === 'build' ? (
      <span className="lobby-mode-cover lobby-mode-bi">
        <BuildIcon icon={sel?.icon} name={sel?.name || mode.name} size={104} />
      </span>
    ) : mode?.kind === 'version' ? (
      <img
        src={'/versions/' + mode.version + '.webp'}
        alt=""
        onError={(e) => {
          // Sin portada propia (1.8.9, adonde lleva «Para PvP»): la portada de su línea de la pantalla de versiones.
          const img = e.currentTarget
          const line = '/version-covers/' + mode.version.split('.').slice(0, mode.version.startsWith('1.') ? 2 : 1).join('') + '.jpg'
          if (img.getAttribute('src') !== line) img.src = line
          else img.style.display = 'none'
        }}
      />
    ) : mode?.kind === 'premium' ? (
      mode.cover ? <img src={mode.cover} alt="" /> : null
    ) : mode?.kind === 'server' ? (
      targetsAnarchy(mode) ? (
        <AnarchyArt />
      ) : mode.banner || mode.logo ? <img src={(mode.banner || mode.logo) as string} alt="" /> : null
    ) : (
      <ModeReel />
    )
  const modeTitle =
    mode?.kind === 'build' ? mode.name : mode?.kind === 'version' ? 'Minecraft ' + mode.version : mode?.kind === 'premium' ? mode.title : mode?.kind === 'server' ? mode.name : t('Ещё не выбрано')
  // El conjunto de visuales del mod va con la build que arrancará «Jugar»: propia, build de versión o
  // build de la versión de la anarquía (lib/anarchy.ts crea «Minecraft <versión>» y entra con ella).
  const vTarget = visualsTarget(targetsAnarchy(mode) ? { kind: 'version', version: anarchyServer().version } : mode, profiles)
  const vChosen = useVisuals((s) => chosenPreset(s, vTarget?.profile))
  useEffect(() => setVisualsTarget(vTarget), [vTarget?.profile, vTarget?.mc])
  const modeMeta =
    mode?.kind === 'build' && sel ? (
      <>
        {LOADER_NAME(sel) + ' · ' + sel.version}
        {selHours && selHours.seconds >= 3600 ? (
          <span className="hero-num">
            <Icon id="i-clock" />
            <b>{fmtPlaytime(selHours.seconds)}</b>
          </span>
        ) : null}
      </>
    ) : mode?.kind === 'version' ? (
      loaderTitle(mode.version)
    ) : mode?.kind === 'premium' ? (
      mode.meta
    ) : null
  const modeTag =
    mode?.kind === 'premium' || premiumBuild ? (
      <>
        <Icon id="i-crown" />
        {t('Премиум')}
      </>
    ) : mode?.kind === 'server' ? (
      <>
        <Icon id="i-server" />
        {t('Сервер')}
      </>
    ) : null

  const addWallpaper = () => {
    if (!hasTauri()) {
      showToast(t('Загрузка своего фона доступна в приложении'), 'error')
      return
    }
    void pickWallpaper()
      .then((w) => {
        if (w) wp.addCustom({ kind: w.kind, path: w.path, name: w.name })
      })
      .catch((e) => {
        console.error('[wallpaper]', e)
        showToast(t('Не удалось загрузить фон'), 'error')
      })
  }

  return (
    <section className={'screen lobby' + (on ? ' on' : '')} id="s-play">
      <div className="hero-live-wrap lobby-wrap">
        <div
          className="hero-live"
          id="heroLive"
          ref={hero.wrapRef}
          onMouseMove={hero.onMouseMove}
          onMouseLeave={hero.onMouseLeave}
        >
          <LobbyBackdrop on={on} />
          <LobbyAmbience on={on} />
        </div>
        <LobbyFigure />
        <EmoteBubble />
        <Recommend on={on} />
        <div className="lobby-left">
          <nav className="lobby-nav" aria-label={t('Разделы')}>
            <HubTile kind="wardrobe" />
            <HubTile kind="worlds" />
            <HubTile kind="server" />
            <ServersTile on={!!on} />
          </nav>
        </div>
        <div className="lobby-who" ref={dock.who}>
          <SkinCta />
          <LobbyChips on={on} mode={mode} />
        </div>

        <div className={'lobby-side' + (dayZero ? ' day0' : '')} ref={dock.side}>
          <Installs inLobby />
          <RunningGames />
          <div className="lobby-side-top">
            <span />
            <span className="lobby-tools" />
          </div>
          {btn.kind === 'installing' ? <MilliRunner pct={btn.pct} /> : null}
          <div className="lobby-row">
            <button
              className="lobby-mode"
              data-sound="open"
              data-track="today"
              data-section="today"
              data-src="today"
              data-kind={mode?.kind}
              data-id={modeId}
              data-private={mode?.kind === 'build' ? '' : undefined}
              onClick={() => setScreen('playhub')}
            >
              <span className={'lobby-mode-card' + (cardKind ? ' kind-' + cardKind : ' empty')}>
                <span className="lobby-mode-art">
                  {mode ? modeArt : null}
                  <span className={'lobby-mode-reelbox' + (mode ? ' under' : '')}>
                    <ModeReel />
                  </span>
                  {modeTag ? <span className="mode-tile-tag">{modeTag}</span> : null}
                </span>
                <span className="lobby-mode-body">
                  <span className="lobby-mode-lab">{dayZero && !chosen ? t('Начни отсюда') : t('Сегодня играем')}</span>
                  <b>{modeTitle}</b>
                  {modeMeta ? <span className="meta">{modeMeta}</span> : null}
                  <span className="lobby-mode-change">
                    {t('Сменить сборку')}
                    <Icon id="i-chev-r" />
                  </span>
                  {/* Segundo enlace de la placa (dueño 15.12.2026): conjunto de visuales del mod según el estilo de juego.
                      La placa es un botón, así que el enlace es un span con rol de botón y su propio clic. */}
                  {VISUALS_PRESET_ON && vTarget ? (
                    <span
                      className={'lobby-mode-pvp' + (vChosen ? ' on' : '')}
                      role="button"
                      tabIndex={0}
                      data-track="visuals_open"
                      data-id={vChosen || undefined}
                      data-sound="open"
                      onClick={(e) => {
                        e.stopPropagation()
                        openVisualsPicker(vTarget)
                      }}
                      onKeyDown={(e) => {
                        if (e.key !== 'Enter' && e.key !== ' ') return
                        e.preventDefault()
                        e.stopPropagation()
                        openVisualsPicker(vTarget)
                      }}
                    >
                      <PxIcon name="swords" size={12} />
                      {vChosen ? presetTitle(vChosen) : t('Под PvP')}
                      <Icon id="i-chev-r" />
                    </span>
                  ) : null}
                  {packUpdate ? (
                    <span className="meta" id="lobbyPackUpdate">
                      <span className="hero-num">
                        <Icon id="i-download" />
                        {t('Доступно обновление сборки')}
                      </span>
                    </span>
                  ) : null}
                </span>
              </span>
            </button>
            <div className="play-col">
              {btn.kind === 'stop' ? (
                <button
                  className="btn lg stop"
                  id="playBtn"
                  data-track="stop_game"
                  data-kind={mode?.kind}
                  data-id={modeId}
                  data-private={mode?.kind === 'build' ? '' : undefined}
                  disabled={gameStopping}
                  onClick={() => stopRunningGame(btn.profile)}
                >
                  <span className="lbl">
                    <Icon id="i-power" />
                    <span id="playLbl">{gameStopping ? t('Останавливаем…') : t('Остановить')}</span>
                  </span>
                </button>
              ) : (
                <button
                  className={'btn lg primary' + (btn.kind === 'installing' ? ' loading' : '')}
                  id="playBtn"
                  data-track="play"
                  data-src="lobby_play"
                  data-kind={mode?.kind}
                  data-id={modeId}
                  data-private={mode?.kind === 'build' ? '' : undefined}
                  data-sound={mode ? undefined : 'open'}
                  onClick={() => {
                    if (btn.kind === 'installing') {
                      cancelPrelaunch()
                      return
                    }
                    if (!mode) {
                      setScreen('playhub')
                      return
                    }
                    if (!chosen) useLobby.getState().pick(mode)
                    void playMode(mode, profiles)
                  }}
                >
                  <span className="fill" style={btn.kind === 'installing' ? { width: btn.pct + '%' } : undefined}></span>
                  <span className="lbl">
                    {btn.kind === 'installing' ? null : <Icon id="i-play" flat />}
                    <span id="playLbl">
                      {btn.kind === 'installing' ? (
                        <>
                          <span className="play-stage">{tx(btn.stage)}</span>
                          <span className="play-pct">
                            <span className="spin" aria-hidden="true"></span>
                            {btn.pct + '%' + (btn.count ? ' · ' + btn.count : '')}
                          </span>
                        </>
                      ) : (
                        <>
                          {t('Играть')}
                          <span className="play-hours">
                            {tier.reached > 0 ? (
                              <span className="play-tier" aria-label={t('Ступень {n}', { n: tier.reached })}>
                                <Icon id="i-trophy" />
                                {tier.reached}
                              </span>
                            ) : null}
                            <b>{playHoursLabel(playStats.total_seconds)}</b>
                            {tier.next ? (
                              <span className="play-hours-bar" aria-hidden="true">
                                <span style={{ width: Math.round(tier.progress * 100) + '%' }} />
                              </span>
                            ) : null}
                          </span>
                        </>
                      )}
                    </span>
                  </span>
                </button>
              )}
            </div>
            {btn.kind === 'installing' ? (
              <button className="play-cancel" aria-label={t('Отменить запуск')} data-track="cancel_launch" onClick={cancelPrelaunch}>
                <Icon id="i-x" />
              </button>
            ) : null}
          </div>
        </div>
        <div className={'wp-pop' + (wp.popOpen ? ' open' : '')} id="wpPop">
          <div className="cap">{t('Живые обои')}</div>
          <div className="wp-grid" id="wpGrid">
            <div
              className={'wp-item wp-item-pixels' + (wp.wpCur === 'pixels' ? ' on' : '')}
              role="button"
              tabIndex={0}
              data-id="pixels"
              onClick={() => wp.pick('pixels', t('Сцена'))}
              onKeyDown={activateOnKey(() => wp.pick('pixels', t('Сцена')))}
            >
              <span className="wp-item-ph" aria-hidden="true">
                <Icon id="i-grid" />
              </span>
              <span>{t('Сцена')}</span>
            </div>
            {VIDEOS.map((v) => (
              <div
                key={v.id}
                className={'wp-item' + (v.id === wp.wpCur ? ' on' : '')}
                role="button"
                tabIndex={0}
                data-id={v.id}
                onClick={() => wp.pick(v.id, v.name)}
                onKeyDown={activateOnKey(() => wp.pick(v.id, v.name))}
              >
                <img
                  src={v.poster}
                  alt=""
                  style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', objectFit: 'cover' }}
                />
                <span>{v.name}</span>
              </div>
            ))}
          </div>
          {wp.gallery.length ? <div className="cap">{t('Мои фоны')}</div> : null}
          <div className="wp-grid">
            {wp.gallery.map((c) => (
              <div
                key={c.path}
                className={'wp-item' + (wp.wpCur === 'custom' && wp.custom && wp.custom.path === c.path ? ' on' : '')}
                role="button"
                tabIndex={0}
                onClick={() => wp.setCustom(c)}
                onKeyDown={activateOnKey(() => wp.setCustom(c))}
              >
                {c.kind === 'video' ? (
                  <span className="wp-item-ph">
                    <Icon id="i-play" flat />
                  </span>
                ) : (
                  <img
                    src={convertFileSrc(c.path)}
                    alt=""
                    style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', objectFit: 'cover' }}
                  />
                )}
                <span>{c.name || t('Свой фон')}</span>
                <button
                  className="wp-item-del"
                  aria-label={t('Удалить фон')}
                  onClick={(e) => {
                    e.stopPropagation()
                    wp.removeCustom(c.path)
                  }}
                >
                  <Icon id="i-trash" />
                </button>
              </div>
            ))}
            <div
              className="wp-item wp-item-add"
              role="button"
              tabIndex={0}
              onClick={addWallpaper}
              onKeyDown={activateOnKey(addWallpaper)}
            >
              <span className="wp-item-ph">
                <Icon id="i-upload" />
              </span>
              <span>{t('Загрузить')}</span>
            </div>
          </div>
          <div className="wp-row">
            <span className="lab">{t('Анимация')}</span>
            <span
              className={'tgl' + (wp.wpAnimOn ? ' on' : '')}
              id="wpAnim"
              role="switch"
              aria-checked={wp.wpAnimOn}
              aria-label={t('Анимация')}
              tabIndex={0}
              onClick={(e) => {
                e.stopPropagation()
                wp.toggleAnim()
              }}
              onKeyDown={(e) => {
                if (e.key !== ' ' && e.key !== 'Enter') return
                e.preventDefault()
                e.stopPropagation()
                wp.toggleAnim()
              }}
            ></span>
          </div>
        </div>
      </div>
    </section>
  )
}

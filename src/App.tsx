import { Suspense, lazy, useEffect } from 'react'
import { bisectTakesCrash } from './state/bisect'
import { SvgSprite } from './components/SvgSprite'
import { Titlebar } from './components/Titlebar'
import { HubTopTabs, Sidebar } from './components/Sidebar'
import { useLayout } from './state/layout'
import type { ScreenId } from './state/ui'
import { LaunchToast, Toast } from './components/Toast'
// Screens are mounted only while open, and their chunks are prewarmed after boot
// so switching tabs stays instant.
import {
  Builds,
  ClassicHome,
  Hosting,
  Mods,
  PlayHub,
  Play,
  Servers,
  Settings,
  Skins,
  preloadScreens,
} from './screens/registry'
// Раскладка «Классика» — выбор в настройках, у остальных её код не нужен.
const ClassicSidebar = lazy(() => import('./components/ClassicSidebar').then((m) => ({ default: m.ClassicSidebar })))
const InstancePage = lazy(() => import('./modals/InstancePage').then((m) => ({ default: m.InstancePage })))
// Kept out of the startup bundle: most sessions never open them, and each is mounted
// on its first opening and stays mounted so the closing transition still plays.
const ProjectModal = lazy(() => import('./modals/Project').then((m) => ({ default: m.ProjectModal })))
const NewBuildModal = lazy(() => import('./modals/NewBuild').then((m) => ({ default: m.NewBuildModal })))
const OnboardingModal = lazy(() => import('./modals/Onboarding').then((m) => ({ default: m.OnboardingModal })))
import { gameStepPending, hasGameAccount, useFirstRun } from './state/firstRun'
import { UpdateBanner } from './components/UpdateBanner'
import {
  AccountAddModal,
  AccountManagerModal,
  BuildPicker,
  CommandPalette,
  ConfirmModal,
  CrashModal,
  BisectWizard,
  ImageLightbox,
  DepPlanModal,
  ServerModsModal,
  ImportModal,
  Login,
  MigrateBuildModal,
  LiveLog,
  ModpackVersionsOverlay,
  MoveBuildsModal,
  PackCodeHost,
  PackKeyHost,
  PixelTip,
  PlayhubBar,
  ScreenshotsOverlay,
  ServerDetail,
  Tour,
  LagCard,
  LobbyKeeper,
  McNewsModal,
  WallpaperLibrary,
} from './components/hosts'
import { Installs } from './components/Installs'
import { PackDrop } from './components/PackDrop'
import { initInstalls, useInstalls } from './state/installs'
import { syncNativeTexts } from './lib/nativeTexts'
import { discordClear, loadProfileSettings } from './ipc/commands'
import { initDesktopToasts } from './lib/desktopToast'
import { effectiveNick, getAccount, getMillidaAccount, hydrateAccountsFromCore, isGameAccountKind, restoreAccounts, useAccounts } from './state/accounts'
import { startAccountsBridge } from './state/accountsBridge'
import { markMillidaEver, millidaEver, useOnboarding } from './state/onboarding'
import { useEverTrue } from './lib/everTrue'
import { initAccent } from './lib/accent'
import { initDensity } from './lib/density'
import { refreshGameNick } from './state/gameNick'
import { warmHeads } from './lib/heads'
import { Guard } from './components/Guard'
import { useUi, closeModal, setScreen as gotoScreen, showToast } from './state/ui'
import { openBuildSettings } from './state/instance'
import { modalToClose, openLayers } from './lib/escClose'
import { installModalFocus } from './lib/modalFocus'
import { useWallpaper } from './state/wallpaper'
import { loadLiveRating } from './state/servers'
import { refreshPlayStats, rememberServerName, serverNameFor, watchPlaytimeWhileRunning } from './state/playStats'
import { claimJoin, watchJoinClaims } from './lib/joinClaim'
import { findProfile, refreshProfiles } from './state/profiles'
import { gameCrashData } from './lib/crashEvent'
import { initMusic, startMusicAfterLogin, stopMusicNow } from './state/music'
import { initSounds } from './lib/sound'
import { initUiTracking } from './lib/uiTrack'
import { initWindowResume, windowReopened } from './lib/windowResume'
import { initCli } from './lib/cli'
import { initSessionKick } from './lib/sessionKick'
import { initA11y } from './lib/a11y'
import { initOverlayLink } from './lib/overlayLink'
import { initAutostart } from './lib/autostart'
import { useMods } from './state/mods'
import { refreshMsAccounts } from './state/msLogin'
import { enterApp, noAccountReason, showLogin } from './lib/session'
import { initSecrets, refreshSessionState, type SessionCheck } from './lib/secure'
import { listenEarlyWindow, listenGameCrash, listenGameExit, listenGameServer, listenGameStuck, listenGameWindow, listenLaunchWarning, listenOwnModOff, listenDepSteps, listenModProblems, listenPackAccessLost, listenTrayExit } from './ipc/events'
import { useCrash } from './state/crash'
import { fixMark, forgetCrash, rememberCrash } from './lib/repair'
import { tryAutoHeal } from './lib/autoHeal'
import { exitToastWithFps } from './lib/gfxFpsToast'
import { sendCompatSignal } from './lib/compatSignal'
import { syncRunningGame, useGame } from './state/game'
import { watchArcania2 } from './lib/arcaniaRelease'
import { startLiveLog } from './components/liveLogStore'
import { hideBoot } from './lib/boot'
import { frontendReady } from './ipc/commands'
import { initTelemetry, track, trackAppExit } from './lib/telemetry'
import { screenPainted } from './lib/screenOpen'
import { reportWebviewFailure, setLauncherIdleMemory, watchHeap, watchWebviewContext } from './lib/webviewHealth'
import { onRenderGate, renderLive } from './lib/renderGate'
import { currentDeviceTier } from './lib/deviceTier'
import { liteOn } from './lib/liteMode'
import { flushPrefs, hydratePrefs } from './lib/prefs'
const checkOfflineEntry = () => import('./lib/offlineEntry').then((m) => m.checkOfflineEntry())

/// The window may be unloaded and rebuilt while the game runs (lib/window.ts): the
/// start time has to outlive the page for the exit's duration and «calm» check.
/** Ядро не ответило о сессии: столько раз переспросить на старте (сессии нет — один раз); паузы перед первым и следующими. */
const START_RECHECKS = 5
const START_FIRST_RECHECK_MS = 1500
const START_RECHECK_MS = 10_000

const GAME_START_KEY = 'm-game-started-at'
const readGameStart = (): number => {
  try {
    const v = Number(localStorage.getItem(GAME_START_KEY) || 0)
    return v > 0 && Date.now() - v < 86_400_000 ? v : 0
  } catch {
    return 0
  }
}
const storeGameStart = (at: number) => {
  try {
    if (at) localStorage.setItem(GAME_START_KEY, String(at))
    else localStorage.removeItem(GAME_START_KEY)
  } catch {}
}
let gameStartedAt = readGameStart()
/** Когда запускали в последний раз. Не обнуляется выходом: событие выхода приходит и раньше события вылета. */
let lastGameStartAt = gameStartedAt
import { flushNativeCrashes, installErrorHandlers, reportGameCrash } from './lib/crash'
// The updater (~30 KB with its Tauri plugins) is its own chunk: the check never holds the first frame (updater.ts).
// `updater` is filled once the chunk arrives (at boot, before any window close), so the exit handlers stay synchronous.
let updater: typeof import('./lib/updater') | null = null
const loadUpdater = () => import('./lib/updater').then((m) => (updater = m))
const updateReady = () => !!updater && updater.updateReady()
const installUpdateOnExit = () => (updater ? updater.installUpdateOnExit() : Promise.resolve(false))
import { BootUpdate } from './components/BootUpdate'
import { Welcome } from './components/Welcome'
import { useSlidingSegs } from './lib/slidingSegs'
import { adoptRunningGame, discordPresence, heartbeat, gameWindowNever, gameWindowShown, launchInProgress, ramMbFor, reconcileGameSession, setGameSession, updateSessionServer } from './lib/launch'
import { hideLauncherToTray, initTray, restoreLauncher, restoreOnGameExit, trayCloseEnabled } from './lib/window'
import { SESSION_EXPIRED_EVENT, hasMillidaAccount } from './lib/api'
import { hasTauri, tauri } from './ipc/tauri'
import type { UnlistenFn } from './ipc/tauri'
import { syncLocaleFromPrefs, t, useT } from './i18n'

/** Пока грузится кусок экрана — серые строки, а не пустое окно под шапкой. */
/// Sits inside the screens' Suspense boundary, so it mounts only once the new screen's code has
/// loaded and its content is committed; the next frame after that is "the screen is open".
function ScreenOpenProbe({ screen }: { screen: ScreenId }) {
  useEffect(() => {
    const frame = requestAnimationFrame(() =>
      setTimeout(() => {
        const opened = screenPainted(screen)
        if (opened) track('perf', { what: 'screen_open', screen: opened.screen, from: opened.from, ms: opened.ms, visit: opened.visit })
      }, 0),
    )
    return () => cancelAnimationFrame(frame)
  }, [screen])
  return null
}

function ScreenSkeleton() {
  return (
    <div aria-hidden="true" style={{ display: 'grid', gap: 12, padding: '24px 28px' }}>
      {[0, 1, 2, 3, 4].map((i) => (
        <span key={i} className="skel skel-line" style={{ width: 280 + ((i * 61) % 240) + 'px', maxWidth: '100%', height: 18 }} />
      ))}
    </div>
  )
}

export function App() {
  // Subscribes the shell to language changes; long-lived effects below read the global t, not a captured one.
  useT()
  useSlidingSegs()
  const classic = useLayout((st) => st.layout === 'classic')
  // Subscribe field by field: subscribing to the whole store re-rendered the active
  // screen on every toast, animation frame and install progress event.
  const logged = useUi((s) => s.logged)
  const screen = useUi((s) => s.screen)
  const navPending = useUi((s) => s.navPending)
  const setScreen = useUi((s) => s.setScreen)
  const instanceMounted = useUi((s) => s.modals.bsModal.open || s.modals.bsModal.vis)
  const projectMounted = useEverTrue(useUi((s) => s.modals.pjModal.open || s.modals.pjModal.vis))
  const newBuildMounted = useEverTrue(useUi((s) => s.modals.nbModal.open || s.modals.nbModal.vis))
  const onboardingMounted = useEverTrue(useOnboarding((s) => s.open))

  useEffect(() => {
    // Until this lands, the native watchdog treats the window as blank and
    // restarts it with a clean profile, then without the GPU.
    void frontendReady().then((mode) => {
      // Rare: the module stays out of the start bundle.
      if (mode?.emergency) void import('./lib/emergencyMode').then((m) => m.enterEmergencyMode())
    })
    installErrorHandlers()
    void initAccent()
    void initDensity()
    initTray()
    initMusic()
    initSounds()
    initUiTracking(
      () => useUi.getState().screen,
      (cb) => useUi.subscribe((st, prev) => cb(st.screen, prev.screen)),
    )
    watchWebviewContext(
      () => useUi.getState().screen,
      (cb) => useUi.subscribe((st, prev) => void (st.screen !== prev.screen && cb(st.screen))),
    )
    void initDesktopToasts()
    void initAutostart()
    initWindowResume()
    initCli()
    initSessionKick()
    initA11y()
    initOverlayLink()
    initInstalls()
    syncNativeTexts()
    const stopArcania2 = watchArcania2(() => void import('./components/arcania/ArcaniaCard').then((m) => m.warmArcaniaCover()))
    preloadScreens(
      () => useUi.getState().screen,
      () => currentDeviceTier() === 'low' || liteOn(),
    )
    void loadUpdater().then((m) => {
      m.setUpdateBusyProbe(() => launchInProgress() || Object.values(useInstalls.getState().tasks).some((x) => x.state === 'run'))
      void m.bootUpdate()
    })
    const updPoll = setInterval(() => updater?.pollUpdate(), 1_800_000)
    const msPoll = setInterval(() => {
      void refreshMsAccounts()
    }, 1_800_000)
    const onVisible = () => {
      if (document.hidden) {
        void flushPrefs()
        setLauncherIdleMemory(true)
        return
      }
      setLauncherIdleMemory(false)
    }
    document.addEventListener('visibilitychange', onVisible)
    let idleMemory = 0
    const offIdleMemory = onRenderGate(() => {
      window.clearTimeout(idleMemory)
      if (renderLive()) {
        if (!document.hidden) setLauncherIdleMemory(false)
        return
      }
      idleMemory = window.setTimeout(() => {
        if (!renderLive()) setLauncherIdleMemory(true)
      }, 30_000)
    })
    const onLeave = () => void flushPrefs()
    window.addEventListener('pagehide', onLeave)
    const safety = setTimeout(hideBoot, 4000)
    const webMode = !hasTauri()
    const wantLogin = webMode && new URLSearchParams(location.search).get('login') === '1'
    let entered = false
    const decide = (check: SessionCheck, rechecks: number) => {
      if (webMode && !wantLogin) {
        if (!getAccount()) {
          useAccounts.getState().add({ id: 'fabi-local', nick: 'Fabi', kind: 'offline' })
        }
        try {
          localStorage.setItem('m-onb-done', '1')
        } catch {}
        enterApp(entered)
        entered = true
        return
      }
      const acc = getAccount()
      const millida = getMillidaAccount()
      const gameAcc = acc && isGameAccountKind(acc.kind) ? acc : null
      if (millida) markMillidaEver()
      if (!webMode && millida && !gameAcc && check === 'failed') {
        if (!entered) {
          entered = true
          enterApp()
        }
        if (rechecks < START_RECHECKS) window.setTimeout(() => void refreshSessionState().then((c) => decide(c, rechecks + 1)), rechecks ? START_RECHECK_MS : START_FIRST_RECHECK_MS)
        return
      }
      if (!webMode && millida && !gameAcc && !hasMillidaAccount() && rechecks === 0) {
        window.setTimeout(() => void refreshSessionState().then((c) => decide(c, 1)), START_FIRST_RECHECK_MS)
        return
      }
      if (millida && !gameAcc && !hasMillidaAccount() && !webMode) {
        showLogin('start-no-session')
        showToast(t('Сессия истекла — войди заново'), 'error')
        void checkOfflineEntry()
      } else if (!millida && !gameAcc && !webMode) {
        showLogin(noAccountReason(millidaEver()))
        void checkOfflineEntry()
      } else if (acc && gameStepPending() && !hasGameAccount()) {
        useUi.getState().setLogged(false)
        useFirstRun.setState({ open: true })
      } else if (acc) {
        enterApp(entered)
        entered = true
      } else showLogin(noAccountReason(millidaEver()))
    }
    void Promise.all([
      initSecrets(),
      hydratePrefs(),
      hydrateAccountsFromCore(),
      import('./components/catalog/catalogState')
        .then((m) => m.initCatalogState())
        .catch(() => {}),
    ]).then(([check, , fromCore]) => {
      clearTimeout(safety)
      syncLocaleFromPrefs()
      if (restoreAccounts() || fromCore) void refreshSessionState()
      decide(check, 0)
      void refreshProfiles()
      loadLiveRating()
      warmHeads(useAccounts.getState().list.filter((x) => !x.avatar).map((x) => x.nick))
      void import('./components/catalog/siteStore').then((m) => m.warmCatalog()).catch(() => {})
      void refreshGameNick()
      void refreshMsAccounts()
      void flushNativeCrashes()
      hideBoot()
      void windowReopened()
        .then((again) => initTelemetry(performance.now(), again))
        .then(reportWebviewFailure)
      watchHeap()
    })
    return () => {
      stopArcania2()
      clearInterval(updPoll)
      clearInterval(msPoll)
      document.removeEventListener('visibilitychange', onVisible)
      offIdleMemory()
      window.clearTimeout(idleMemory)
      window.removeEventListener('pagehide', onLeave)
    }
  }, [])

  useEffect(() => {
    const T = tauri()
    const w = hasTauri() && T && T.window ? T.window.getCurrentWindow() : null
    if (!w || !w.onCloseRequested) return
    let unlisten: UnlistenFn | null = null
    let leaving = false
    void w
      .onCloseRequested(async (e) => {
        if (leaving) return
        // The cross goes to the tray even with an update waiting: the update lands on «Выход»
        // from the tray or on the next start, never by closing the window someone meant to keep.
        if (trayCloseEnabled()) {
          e.preventDefault()
          hideLauncherToTray()
          return
        }
        if (updateReady()) {
          leaving = true
          e.preventDefault()
          await installUpdateOnExit()
        }
      })
      .then((u) => {
        unlisten = u
      })
      .catch(() => {})
    return () => {
      if (unlisten) unlisten()
    }
  }, [])

  // The core allows ~1.5s here before it exits on its own.
  useEffect(() => {
    let unlisten: UnlistenFn | null = null
    void listenTrayExit(() => {
      trackAppExit()
      stopMusicNow()
      void flushPrefs()
      if (updateReady()) void installUpdateOnExit()
    }).then((u) => {
      unlisten = u
    })
    return () => {
      if (unlisten) unlisten()
    }
  }, [])

  useEffect(() => {
    const onExpired = () => {
      // Чистим состояние и при logged=false: фоновые опросы (присутствие,
      // телеметрия, синк) идут и до входа в оболочку, и без очистки аккаунт
      // остаётся наполовину залогиненным до перезапуска.
      const wasLogged = useUi.getState().logged
      // Настоящий отказ: ядро уже стёрло токены на 401 продления. Строку аккаунта не трогаем —
      // новый вход займёт её же, а лаунчер не «забывает» аккаунт.
      showLogin('expired')
      if (wasLogged) showToast(t('Сессия истекла — войди заново'), 'error')
    }
    window.addEventListener(SESSION_EXPIRED_EVENT, onExpired)
    return () => window.removeEventListener(SESSION_EXPIRED_EVENT, onExpired)
  }, [])

  useEffect(() => {
    let unlisten: UnlistenFn | null = null
    let unlistenOwnMod: UnlistenFn | null = null
    void listenLaunchWarning((msg) => showToast(msg, 'error')).then((u) => {
      unlisten = u
    })
    void listenOwnModOff((n) =>
      showToast(n.message, 'error', undefined, { label: t('Вернуть мод'), run: () => openBuildSettings(n.profile, 'content') }),
    ).then((u) => {
      unlistenOwnMod = u
    })
    return () => {
      if (unlisten) unlisten()
      if (unlistenOwnMod) unlistenOwnMod()
    }
  }, [])

  useEffect(() => startAccountsBridge(), [])

  useEffect(() => {
    let unlisten: UnlistenFn | null = null
    // The window lives in its own chunk: it is shown to a handful of builds, never at startup.
    let unlistenProblems: UnlistenFn | null = null
    let unlistenDeps: UnlistenFn | null = null
    void listenEarlyWindow((n) => void import('./lib/earlyWindow').then((m) => m.explainEarlyWindow(n))).then((u) => {
      unlisten = u
    })
    // Same chunking: shown only to builds the loader would refuse.
    void listenModProblems((n) => void import('./lib/modProblems').then((m) => m.explainModProblems(n))).then((u) => {
      unlistenProblems = u
    })
    // Что этап deps сделал с каждой зависимостью: по этому видно, помогает ли он (content_install, stage=deps).
    void listenDepSteps((steps) => {
      for (const s of steps) track('content_install', { stage: 'deps', id: s.id, result: s.result, source: s.source }, { durationMs: s.ms, ok: s.result === 'installed' || s.result === 'refitted' })
    }).then((u) => {
      unlistenDeps = u
    })
    return () => {
      if (unlisten) unlisten()
      if (unlistenDeps) unlistenDeps()
      if (unlistenProblems) unlistenProblems()
    }
  }, [])

  useEffect(() => {
    void reconcileGameSession()
    void syncRunningGame().then(adoptRunningGame)
    void heartbeat('lobby')
    let unlisten: (() => void) | null = null
    const onGameStarted = () => {
      gameStartedAt = Date.now()
      lastGameStartAt = gameStartedAt
      storeGameStart(gameStartedAt)
      void discordPresence('playing')
    }
    window.addEventListener('millida-game-started', onGameStarted)

    // Пока идёт игра, счёт часов перечитывается сам: ядро пишет его раз в
    // минуту, а до сих пор интерфейс спрашивал только при выходе, и под
    // запущенной сборкой время не появлялось вовсе.
    watchPlaytimeWhileRunning(() => useGame.getState().list.length > 0)
    void import('./lib/lagHelp').then((m) => m.startLagHelp())
    void import('./lib/worldAutoBackupToast').then((m) => m.watchWorldAutoBackups())
    startLiveLog()
    let offHostWatch = () => {}
    const stopJoinClaims = watchJoinClaims()
    void listenGameWindow(gameWindowShown)
    void listenGameStuck((profile) => void import('./lib/gameStuck').then((m) => m.gameStuck(profile)))
    void listenGameExit((profile) => {
      gameWindowNever(profile)
      // Отыграл спокойно 3+ минуты — план вылета, случившегося до этого запуска, больше не нужен,
      // а починка перед ним засчитывается.
      const calm = !!gameStartedAt && Date.now() - gameStartedAt > 180_000
      const fixed = fixMark(profile, calm)
      track('game_exit', fixed ? { fix: fixed } : {}, { durationMs: gameStartedAt ? Date.now() - gameStartedAt : undefined })
      if (calm) {
        forgetCrash(profile, gameStartedAt)
        void sendCompatSignal(profile, null)
      }
      useGame.getState().removeRunning(profile)
      // A second copy may still be alive — only the last exit puts the launcher back into lobby.
      if (useGame.getState().list.length) {
        void refreshPlayStats()
        showToast(t('Игра «{name}» закрыта', { name: profile }))
        return
      }
      gameStartedAt = 0
      storeGameStart(0)
      setGameSession(null)
      void discordClear()
        .then(() => void discordPresence('lobby'))
        .catch(() => void discordPresence('lobby'))
      void heartbeat('lobby')
      void refreshPlayStats()
      if (restoreOnGameExit()) restoreLauncher()
      void exitToastWithFps(profile)
    }).then((u) => {
      unlisten = u
    })
    let unServer: UnlistenFn | null = null
    void listenGameServer((addr) => {
      if (addr) void claimJoin(addr)
      const name = addr ? serverNameFor(addr) : ''
      if (addr && name) rememberServerName(addr, name)
      updateSessionServer(addr || null, name || null)
      void refreshPlayStats()
    }).then((u) => {
      unServer = u
    })
    let unCrash: UnlistenFn | null = null
    void listenGameCrash((info) => {
      // Слаг сборки в событии — чтобы «здоровье сборки» знало, чья это
      // ошибка, а не угадывало по последнему запуску на устройстве; mc и
      // загрузчик — чтобы не склеивать их с запусками задним числом.
      const crashed = info && info.profile ? info.profile : ''
      if (crashed) gameWindowNever(crashed)
      const prof = crashed ? findProfile(crashed) : null
      void (crashed ? loadProfileSettings(crashed).catch(() => null) : Promise.resolve(null)).then((s) => {
        const fixed = crashed ? fixMark(crashed, true) : undefined
        track('game_crash', { ...gameCrashData(info, prof, s, crashed ? [[crashed, '<build>'], [effectiveNick(), '<nick>']] : []), ...(fixed ? { fix: fixed } : {}) }, {
          ok: false,
        })
      })
      // Отказ загрузчика на старте с точным планом чиним сами и запускаем снова; окно — для остального.
      // Вылет на проверке поиска виновника — ответ мастеру, а не окно вылета и не авто-починка.
      if (bisectTakesCrash(info?.profile ?? '')) return
      // Игру закрыли снаружи (окно, диспетчер задач): ошибки нет, экран вылета не нужен; событие уже ушло в статистику.
      if (info?.kind === 'closed_outside') return
      if (!tryAutoHeal(info, lastGameStartAt)) useCrash.getState().show(info)
      if (info && info.profile) {
        rememberCrash(info)
        void sendCompatSignal(info.profile, info)
      }
      if (info && info.profile) {
        void reportGameCrash(info, {
          profile: findProfile(info.profile),
          ramRequestedMb: ramMbFor(info.profile),
          nick: effectiveNick(),
        })
      }
    }).then((u) => {
      unCrash = u
    })
    let unPackAccess: UnlistenFn | null = null
    void listenPackAccessLost((info) => {
      showToast(info.message, 'error')
      if (info.removed) void refreshProfiles()
    }).then((u) => {
      unPackAccess = u
    })
    return () => {
      window.removeEventListener('millida-game-started', onGameStarted)
      if (unlisten) unlisten()
      stopJoinClaims()
      offHostWatch()
      if (unServer) unServer()
      if (unCrash) unCrash()
      if (unPackAccess) unPackAccess()
    }
  }, [])

  useEffect(() => {
    if (logged) startMusicAfterLogin()
  }, [logged])

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key !== 'Escape' || e.defaultPrevented) return
      const id = modalToClose(openLayers())
      if (id) closeModal(id)
      useWallpaper.getState().setPopOpen(false)
    }
    document.addEventListener('keydown', onKey)
    const offFocus = installModalFocus()
    return () => {
      document.removeEventListener('keydown', onKey)
      offFocus()
    }
  }, [])

  return (
    <>
      <SvgSprite />
      <BootUpdate />
      <Welcome />
      <div className="window" id="win">
        <Titlebar />
        <UpdateBanner />

        <Login on={!logged} />

        <div className="app" id="scr-app" style={{ display: logged ? 'flex' : 'none' }}>
          {(() => {
            const onNav = (s: ScreenId) => {
              if (s === 'hosting') track('hosting_open', {})
              if (s === 'servers') track('rating_open', {})
              if (s === 'mods') useMods.getState().scopeTo(null)
              setScreen(s)
              const c = document.querySelector('.content')
              if (c) c.scrollTop = 0
            }
            return classic ? (
              <Suspense fallback={null}>
                <ClassicSidebar onNav={onNav} />
              </Suspense>
            ) : (
              <Sidebar onNav={onNav} />
            )
          })()}
          <main className={'content' + (navPending ? ' nav-pending' : '')}>
            {/* Классика: шапки с вкладками нет — переключатель «Мои сборки / Каталог» над экраном. */}
            {classic && screen === 'playhub' ? (
              <div className="cl-hubbar">
                <HubTopTabs libLabel={t('Мои сборки')} />
                <span className="cl-hubbar-act">
                  <PlayhubBar />
                </span>
              </div>
            ) : null}
            {/* Navigation runs in a transition, so the fallback only ever shows on
                the very first render. */}
            <Suspense fallback={<ScreenSkeleton />}>
              <ScreenOpenProbe screen={screen} />
              {screen === 'play' && (
                <Guard what="Лобби">
                  {classic ? <ClassicHome on /> : <Play on />}
                </Guard>
              )}
              {screen === 'builds' && (
                <Guard what="Сборки">
                  <Builds on />
                </Guard>
              )}
              {screen === 'servers' && (
                <Guard what="Серверы">
                  <Servers on />
                </Guard>
              )}
              {screen === 'mods' && (
                <Guard what="Каталог">
                  <Mods on />
                </Guard>
              )}
              {screen === 'skins' && (
                <Guard what="Экран скинов">
                  <Skins on />
                </Guard>
              )}
              {screen === 'hosting' && (
                <Guard what="Mis servidores">
                  <Hosting on />
                </Guard>
              )}
              {screen === 'playhub' && (
                <Guard what="Библиотека">
                  <PlayHub on />
                </Guard>
              )}
              {screen === 'settings' && (
                <Guard what="Настройки">
                  <Settings on />
                </Guard>
              )}
            </Suspense>
          </main>
        </div>

        {instanceMounted && (
          <Suspense fallback={null}>
            <InstancePage />
          </Suspense>
        )}
        {/* 3D-персонаж лобби переживает уход с главной: возврат без пересборки сцены. */}
        <LobbyKeeper />
        <ImportModal />
        <MoveBuildsModal />
        {projectMounted && (
          <Suspense fallback={null}>
            <ProjectModal />
          </Suspense>
        )}
        {newBuildMounted && (
          <Suspense fallback={null}>
            <NewBuildModal />
          </Suspense>
        )}
        <AccountAddModal />
        <AccountManagerModal />
        <ScreenshotsOverlay />
        <ModpackVersionsOverlay />
        <MigrateBuildModal />
        <BuildPicker />
        <PackKeyHost />
        <DepPlanModal />
        <ServerModsModal />
        <PackCodeHost />
        <CrashModal />
        <BisectWizard />
        <LagCard />
        <LiveLog />
        <ServerDetail />
        {/* Mounted last: it asks on top of any other modal, and DOM order breaks
            ties between equal z-index values. */}
        <McNewsModal />
        <WallpaperLibrary />
        <CommandPalette />
        <ConfirmModal />
        <ImageLightbox />
        {onboardingMounted && (
          <Suspense fallback={null}>
            <OnboardingModal />
          </Suspense>
        )}
        <Tour />
        <Installs />
        <PackDrop />
        <LaunchToast />
        <Toast />
        <PixelTip />
      </div>
    </>
  )
}

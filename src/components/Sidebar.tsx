import { useEffect, useRef, useState } from 'react'
import { Icon } from './Icon'
import { AccountMenu } from './AccountMenu'
import { AccountHead } from './AccountHead'
import { accKindLabel } from '../lib/format'
import { getAccount, isMillidaKind, useAccounts } from '../state/accounts'
import { useGameNick } from '../state/gameNick'
import { radioOn, useMusic } from '../state/music'
import { GearPx } from './GearPx'
import { playSound, setSoundMode, soundMode, soundVolume } from '../lib/sound'
import { writePref } from '../lib/prefs'
import { Slider } from './Slider'
import { PlayhubBar } from './hosts'
import { PxIcon } from './PxIcon'
import { openCatalogHome, useHubTab } from './playhub/hubTab'
import { SKINS_IMPORT_EVENT, SKINS_TAKE_OFF_EVENT, SKINS_UPLOAD_EVENT, useTopBar } from '../state/topbar'
import { useUi } from '../state/ui'
import type { ScreenId } from '../state/ui'
import { preloadScreen } from '../screens/registry'
import { useT } from '../i18n'
import { activateOnKey } from '../lib/a11yActions'

function QuickSound() {
  const t = useT()
  const music = useMusic((s) => radioOn(s))
  const musicLevel = useMusic((s) => s.level)
  const setMusicLevel = useMusic((s) => s.setVolume)
  const toggleMusic = useMusic((s) => s.toggleRadio)
  const [sfxLevel, setSfxLevel] = useState(soundVolume)
  const [ui, setUi] = useState(() => soundMode() === 'all')
  useEffect(() => {
    const sync = () => {
      setUi(soundMode() === 'all')
      setSfxLevel(soundVolume())
    }
    window.addEventListener('focus', sync)
    return () => window.removeEventListener('focus', sync)
  }, [])
  return (
    <span className="lb-vol-pop lb-quick-pop" role="group" aria-label={t('Звук')}>
      <span className="lb-vol-card lb-quick-card">
        <span className="lb-quick-row">
          <button
            className={'lb-quick-tg' + (ui ? '' : ' off')}
            aria-pressed={ui}
            aria-label={ui ? t('Выключить звуки') : t('Включить звуки')}
            data-track={ui ? 'sound_off' : 'sound_on'}
            data-notip
            data-nosound
            onClick={() => {
              const next = !ui
              setSoundMode(next ? 'all' : 'notify')
              setUi(next)
              if (next) playSound('click')
            }}
          >
            <Icon id={ui ? 'i-volume' : 'i-mute'} />
          </button>
          <Slider
            value={sfxLevel}
            min={0}
            max={100}
            width={130}
            onChange={(v) => {
              setSfxLevel(v)
              writePref('m-sound-vol', String(v))
              playSound('click')
            }}
          />
          <b>{sfxLevel + '%'}</b>
        </span>
        <span className="lb-quick-row">
          <button
            className={'lb-quick-tg' + (music ? '' : ' off')}
            aria-pressed={music}
            aria-label={music ? t('Выключить музыку') : t('Включить музыку')}
            data-track={music ? 'music_off' : 'music_on'}
            data-notip
            onClick={() => toggleMusic()}
          >
            <Icon id={music ? 'i-music' : 'i-music-off'} />
          </button>
          <Slider value={musicLevel} min={0} max={100} width={130} onChange={setMusicLevel} />
          <b>{musicLevel + '%'}</b>
        </span>
      </span>
    </span>
  )
}

export function HubTopTabs({ libLabel }: { libLabel?: string }) {
  const t = useT()
  const all = useHubTab((s) => s.all)
  const setAll = useHubTab((s) => s.setAll)
  const go = (v: boolean) => {
    if (v === all) return
    if (v) openCatalogHome()
    else setAll(v)
    const c = document.querySelector('.content')
    if (c) c.scrollTop = 0
  }
  return (
    <div className="tb-tabs" role="tablist" aria-label={t('Во что играем')}>
      <button role="tab" aria-selected={!all} className={'btn md tb-tab ' + (!all ? 'primary on' : 'secondary')} data-sound="nav" data-track="hub_tab_library" onClick={() => go(false)}>
        <img className="tb-tab-block" src="/block-icons/Block52Millida.png" alt="" width={26} height={26} draggable={false} /> {libLabel ?? t('Библиотека')}
      </button>
      <button role="tab" aria-selected={all} className={'btn md tb-tab ' + (all ? 'primary on' : 'secondary')} data-sound="nav" data-track="hub_tab_resources" onClick={() => go(true)}>
        <PxIcon name="book" size={30} /> {t('Каталог')}
      </button>
    </div>
  )
}

export function Sidebar({ onNav }: { onNav: (s: ScreenId) => void }) {
  const t = useT()
  const screen = useUi((s) => s.screen)
  const topBack = useTopBar((s) => s.back)
  const topBare = useTopBar((s) => s.bare)
  const skinsWorn = useTopBar((s) => s.skinsWorn)
  useAccounts()
  const acc = getAccount()
  const gameName = useGameNick((s) => s.name)
  const inGameNick = acc && isMillidaKind(acc.kind) && gameName ? gameName : acc ? acc.nick : ''
  const chipRef = useRef<HTMLDivElement>(null)
  const [menuOpen, setMenuOpen] = useState(false)
  useEffect(() => {
    if (!menuOpen) return
    const onDoc = (e: MouseEvent) => {
      const target = e.target as HTMLElement
      if (target.closest('#accMenu') || target.closest('.account')) return
      setMenuOpen(false)
    }
    document.addEventListener('click', onDoc)
    return () => document.removeEventListener('click', onDoc)
  }, [menuOpen])

  const lobby = screen === 'play'

  if (lobby) {
    return (
      <header className="topbar is-lobby">
        <div className="lb-btns">
          <div
            className="lb-btn lb-acc account"
            role="button"
            tabIndex={0}
            aria-label={t('Аккаунты')}
            aria-expanded={menuOpen}
            data-track="nav_accounts"
            data-private
            ref={chipRef}
            onClick={() => setMenuOpen((v) => !v)}
            onKeyDown={activateOnKey(() => setMenuOpen((v) => !v))}
          >
            <span className="ava">
              <AccountHead
                account={acc}
                nick={inGameNick || 'MHF_Steve'}
                kind={acc ? acc.kind : undefined}
                src={acc && acc.avatar}
                size={56}
                style={{ width: '100%', height: '100%', objectFit: 'cover', display: 'block' }}
              />
            </span>
            <span className="lb-acc-txt">
              <span className="acc-nick-row">
                <span className="acc-nick">{inGameNick || t('Гость')}</span>
              </span>
              <i>{acc ? accKindLabel(acc.kind) : t('Войти')}</i>
            </span>
            <Icon id="i-chev-d" />
          </div>
          <span className="lb-vol lb-quick">
            <button
              className="lb-btn"
              aria-label={t('Настройки')}
              data-notip
              data-track="nav_settings"
              data-screen="settings"
              onMouseEnter={() => preloadScreen('settings')}
              onClick={() => onNav('settings')}
            >
              <GearPx size={26} />
            </button>
            <QuickSound />
          </span>
        </div>
        <AccountMenu open={menuOpen} onClose={() => setMenuOpen(false)} chipRef={chipRef} />
      </header>
    )
  }

  return (
    <header className="topbar">
      <span className="tb-back-wrap">
        <button
          className="tb-back"
          data-screen="play"
          data-sound="nav"
          data-track={topBack ? 'nav_back' : 'nav_play'}
          onClick={() => (topBack ? topBack() : onNav('play'))}
        >
          <Icon id="i-chev-l" />
          {topBack ? t('Назад') : t('Лобби')}
        </button>
      </span>
      {screen === 'playhub' && !topBare ? <HubTopTabs /> : null}
      <div className="tb-right">
        {screen === 'playhub' && !topBare ? <PlayhubBar /> : null}
        {screen === 'skins' ? (
          <span className="ph-bar">
            <button
              className="btn md secondary"
              data-track="skin_take_off_all"
              disabled={!skinsWorn}
              onClick={() => window.dispatchEvent(new Event(SKINS_TAKE_OFF_EVENT))}
            >
              <Icon id="i-x" /> {t('Снять всё')}
            </button>
            <button className="btn md secondary" data-sound="open" data-track="skin_import" onClick={() => window.dispatchEvent(new Event(SKINS_IMPORT_EVENT))}>
              <Icon id="i-download" /> {t('Импорт')}
            </button>
            <button className="btn md primary" data-sound="open" data-track="skin_upload" onClick={() => window.dispatchEvent(new Event(SKINS_UPLOAD_EVENT))}>
              <Icon id="i-upload" /> {t('Загрузить скин')}
            </button>
          </span>
        ) : null}
        <span className="tb-slot" id="tbSlot" />
      </div>
    </header>
  )
}

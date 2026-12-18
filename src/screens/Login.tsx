import { useEffect, useState } from 'react'
import { LoginMilli } from '../components/ogonek/LoginMilli'
import { Icon } from '../components/Icon'
import { PxIcon } from '../components/PxIcon'
import { LicenceBuyLink, type GameAccountKind } from '../components/AccountChoice'
import { KindPanel } from '../modals/AccountAdd'
import { LangPicker } from '../components/LangPicker'
import { tx, useT } from '../i18n'
import { finishFirstRun, useFirstRun } from '../state/firstRun'
import { isGameAccountKind, isOfflineNick, useAccounts } from '../state/accounts'
import { refreshGameNick } from '../state/gameNick'
import { openExt } from '../lib/api'
import { PixelField } from '../components/lobby/PixelField'
import { showToast, useUi } from '../state/ui'
import { enterApp } from '../lib/session'
import {
  cancelMsLogin,
  copyMsCode,
  copyMsVerifyLink,
  openMsFixPage,
  openMsVerifyPage,
  startMsLogin,
  useMsLogin,
} from '../state/msLogin'
import '../styles/pixel/login.css'
import { useLoginWhy } from '../state/loginWhy'

const SAFETY_URL = 'https://fabiapps.us.ci/'

function GameAccountStep() {
  const t = useT()
  const [kind, setKind] = useState<GameAccountKind | null>(null)
  const added = useAccounts((s) => s.list.some((a) => isGameAccountKind(a.kind)))

  useEffect(() => {
    void refreshGameNick()
  }, [])

  useEffect(() => {
    if (added) finishFirstRun()
  }, [added])

  return (
    <div className="login-form lg2-card">
      <LangPicker className="lg2-lang" />
      <div className="login-logo">
        <img src="/fabiclient-logo.png" alt="FabiClient" width={56} height={56} />
      </div>
      <h1>{t('Игровой аккаунт')}</h1>
      <p className="sub">{t('Как будешь играть?')}</p>
      {kind ? (
        <KindPanel kind={kind} onBack={() => setKind(null)} onDone={() => undefined} onSafety={() => openExt(SAFETY_URL)} />
      ) : (
        <>
          <button className="btn lg primary lg2-main" data-track="first_run_licence" onClick={() => setKind('microsoft')}>
            <PxIcon name="mc-grass" size={24} />
            {t('Лицензия')}
          </button>
          <button className="btn md secondary lg2-guest lg2-offline" data-track="first_run_offline" onClick={() => setKind('offline')}>
            <b>{t('Офлайн')}</b>
            <span>{t('нет Realms и нет лицензионных серверов')}</span>
          </button>
          <LicenceBuyLink className="lg2-buy" track="first_run" />
        </>
      )}
    </div>
  )
}

export function Login({ on }: { on: boolean }) {
  const t = useT()
  const ms = useMsLogin()
  const step = useFirstRun((s) => s.open)
  const why = useLoginWhy((s) => s.why)
  const list = useAccounts((s) => s.list)
  const active = useAccounts((s) => s.active)
  const offline = list.filter((a) => a.kind === 'offline')
  const savedNick = (offline.find((a) => a.id === active) || offline[offline.length - 1])?.nick ?? ''
  const [typed, setTyped] = useState<string | null>(null)
  const nick = typed ?? savedNick

  useEffect(() => {
    if (ms.done > 0) finishFirstRun()
  }, [ms.done])

  const playOffline = () => {
    const v = nick.trim()
    if (!isOfflineNick(v)) {
      showToast(t('Ник: латиница, цифры и _, от 3 до 16 символов'), 'error')
      return
    }
    useAccounts.getState().add({ nick: v, kind: 'offline' })
    finishFirstRun()
    enterApp()
    showToast(t('Аккаунт создан: {nick}', { nick: v }))
  }

  return (
    <div id="scr-login" className={'lg2' + (on ? ' on' : '')}>
      {/* Сцена лобби фоном (правка владельца 23.09.2026: экраны входа были
          в старом UI со старыми персонажами). */}
      <PixelField on={on} />
      <div className="login-wrap lg2-wrap">
        {step ? (
          <GameAccountStep />
        ) : (
        <div className="login-form lg2-card">
          <LangPicker className="lg2-lang" />
          <div className="login-logo">
            <img src="/fabiclient-logo.png" alt="FabiClient" width={56} height={56} />
          </div>
          <h1>FabiClient</h1>
          <p className="sub">{why === 'hosting' ? t('Свой сервер') : why === 'party' ? t('Играть с людьми — после входа') : t('Как будешь играть?')}</p>

          <div className="lg2-down" style={{ marginTop: 0 }}>
            <b>{t('Офлайн')}</b>
            <span style={{ fontSize: 12, color: 'var(--m-fg-subtle)' }}>{t('нет Realms и нет лицензионных серверов')}</span>
            <div className="input">
              <input
                aria-label={t('Ник в игре (латиница, 3–16)')}
                placeholder={t('Ник в игре (латиница, 3–16)')}
                maxLength={16}
                autoCapitalize="none"
                autoCorrect="off"
                spellCheck={false}
                value={nick}
                onChange={(e) => setTyped(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') playOffline()
                }}
              />
            </div>
            <button className="btn md primary" data-track="login_offline" onClick={playOffline}>
              {t('Играть')}
            </button>
          </div>

          <div className="or">{t('или')}</div>

          {ms.userCode ? (
            <div className="login-code-box">
              <button
                className="login-code"
                aria-label={t('Скопировать код')}
                data-notip
                onClick={() => void copyMsCode()}
              >
                <span>{ms.userCode}</span>
                <Icon id="i-copy" />
              </button>
              <div className="login-code-actions">
                <button className="btn sm secondary" onClick={openMsVerifyPage}>
                  {t('Открыть страницу')}
                </button>
                <button className="btn sm ghost" onClick={copyMsVerifyLink}>
                  {t('Копировать ссылку')}
                </button>
                <button className="btn sm ghost" onClick={cancelMsLogin}>
                  {t('Отмена')}
                </button>
              </div>
              {ms.hint ? <div className="login-reg">{tx(ms.hint)}</div> : null}
            </div>
          ) : (
            <>
              <button
                className="btn lg primary lg2-main"
                id="msLogin"
                data-track="login_microsoft"
                disabled={ms.busy}
                onClick={() => void startMsLogin()}
              >
                <Icon id="i-mo-shield" />
                {ms.busy ? t('Ждём подтверждения…') : t('Войти через Microsoft')}
              </button>
              {ms.hint ? <div className="login-reg">{tx(ms.hint)}</div> : null}
              {ms.busy ? (
                <div className="login-code-actions" style={{ marginTop: 10 }}>
                  <button className="btn sm ghost" onClick={cancelMsLogin}>
                    {t('Отмена')}
                  </button>
                </div>
              ) : null}
              {ms.fixUrl && !ms.busy ? (
                <button className="btn sm secondary" style={{ marginTop: 10, width: '100%' }} onClick={openMsFixPage}>
                  {t(ms.fixLabel)}
                </button>
              ) : null}
            </>
          )}

          {why ? (
            <button
              className="btn md secondary"
              style={{ marginTop: 12, width: '100%' }}
              data-track="login_hosting_back"
              onClick={() => {
                useLoginWhy.setState({ why: null })
                useUi.getState().setLogged(true)
              }}
            >
              {t('Назад')}
            </button>
          ) : null}

          <div className="trust">
            <Icon id="i-shield" />
            <span>FabiClient · Minecraft</span>
          </div>
        </div>
        )}
        <div className="login-art lg2-art">
          {/* Персонаж с копьём заменён большим Милли (владелец 06.12, третий круг). */}
          <LoginMilli />
          <span className="lg2-shadow" aria-hidden="true" />
        </div>
      </div>
    </div>
  )
}

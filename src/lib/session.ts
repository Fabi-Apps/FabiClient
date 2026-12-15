import { api, forgetSharedGets, hasMillidaAccount } from './api'
import { MILLIDA_USER_KEY, useAccounts } from '../state/accounts'
import { syncAuth } from '../state/auth'
import { refreshPlayStats } from '../state/playStats'
import { refreshProfiles } from '../state/profiles'
import { refreshGameNick } from '../state/gameNick'
import { showToast, useUi } from '../state/ui'
import { hasTauri } from '../ipc/tauri'
import { millidaLogout } from '../ipc/commands'
import { refreshSessionState } from './secure'
import { playSound } from './sound'
import { maybeStartOnboarding } from '../state/onboarding'
import { noteAppRun } from '../state/navHint'
import { usePrivacy } from './privacy'
import { track } from './telemetry'
import { errorText } from './errorReport'
import { t } from '../i18n'
import { useLoginWhy } from '../state/loginWhy'

export interface MillidaProfile {
  nickname?: string
  avatarUrl?: string
}

export let MILLIDA_PROFILE: MillidaProfile | null = null

export async function loadMillidaProfile(): Promise<MillidaProfile | null> {
  if (!hasMillidaAccount()) return null
  try {
    const me = await api<MillidaProfile>('/users/me')
    MILLIDA_PROFILE = me
    const { list, save } = useAccounts.getState()
    const i = list.findIndex((x) => x.kind === 'millida' || x.kind === 'tg')
    if (i >= 0 && me.nickname) {
      const l = list.slice()
      l[i] = { ...l[i], nick: me.nickname }
      save(l)
    }
    return me
  } catch {
    return null
  }
}

export function enterApp(again = false) {
  if (!again) playSound('login')
  forgetSharedGets()
  useUi.getState().setLogged(true)
  syncAuth()
  void refreshProfiles()
  void loadMillidaProfile()
  void refreshPlayStats()
  void refreshGameNick()
  if (!again) void maybeStartOnboarding()
  if (useLoginWhy.getState().why === 'party') useLoginWhy.setState({ why: null })
  if (useLoginWhy.getState().why === 'hosting') {
    useLoginWhy.setState({ why: null })
    void import('../state/hostingEntry').then((m) => m.resumeHosting('login_hosting'))
  }
  if (!again) noteAppRun()
}

function forgetSessionView() {
  forgetSharedGets()
  MILLIDA_PROFILE = null
  localStorage.removeItem(MILLIDA_USER_KEY)
  usePrivacy.setState({ loaded: false, error: '', saving: null })
}

const SIGN_OUT_RECHECK_MS = 3000
const SIGN_OUT_RECHECKS = 5

function recheckSignOut(left: number) {
  void refreshSessionState().then((check) => {
    if (check === 'failed' && left > 0) setTimeout(() => recheckSignOut(left - 1), SIGN_OUT_RECHECK_MS)
  })
}

function dropMillidaSession() {
  forgetSessionView()
  if (!hasTauri()) return
  void millidaLogout().then(
    () => refreshSessionState(),
    (e: unknown) => {
      showToast(t(errorText(e)), 'error')
      recheckSignOut(SIGN_OUT_RECHECKS)
    },
  )
}

export type LoginReason = 'button' | 'fresh' | 'start-no-session' | 'start-no-account' | 'expired' | 'back-online' | 'hosting' | 'party'

export const noAccountReason = (everSignedIn: boolean): LoginReason => (everSignedIn ? 'start-no-account' : 'fresh')

const UNTRACKED_REASONS: LoginReason[] = ['button', 'fresh', 'hosting', 'party']

export function showLogin(reason: LoginReason = 'button') {
  useLoginWhy.setState({ why: reason === 'hosting' || reason === 'party' ? reason : null })
  if (!UNTRACKED_REASONS.includes(reason)) track('error', { where: 'session_lost', code: reason }, { ok: false })
  if (reason === 'expired') {
    forgetSessionView()
    void refreshSessionState()
  }
  useUi.getState().setLogged(false)
  syncAuth()
}

export function signOut() {
  dropMillidaSession()
  const acc = useAccounts.getState()
  acc.list
    .filter((a) => a.kind === 'millida' || a.kind === 'tg')
    .forEach((a) => acc.remove(a.id))
  showLogin()
  track('error', { where: 'session_lost', code: 'user' }, { ok: false })
  void refreshGameNick()
}

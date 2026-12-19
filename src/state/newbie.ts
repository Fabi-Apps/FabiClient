import { create } from 'zustand'
import { noteBareSkin, useBareSkin } from './bareSkin'
import { readPref, writePref } from '../lib/prefs'
import { partyWithOthers, usePartyStore } from './party'
import { useFriends } from './friends'
import { gameSession } from '../lib/launch'

/**
 * Путь новичка: Fabi/Millida account service is removed, so the server-backed
 * quests are disabled and the local state stays empty.
 */
export type NewbieId = 'skin' | 'friend' | 'server' | 'claim'
export const NEWBIE_IDS: readonly NewbieId[] = ['skin', 'friend', 'server', 'claim']

export interface NewbieStep {
  id: NewbieId
  shards: number
  /** Условие выполнено (служба видит скин и друзей сама, «сервер» — по нашему отчёту). */
  done: boolean
  claimed: boolean
}

interface NewbieAnswer {
  eligible: boolean
  steps: NewbieStep[]
}

interface NewbieState {
  /** Ответ службы; null — ручки нет или ещё не отвечает. */
  server: NewbieAnswer | null
  busy: NewbieId | ''
  hidden: boolean
  serverSeen: boolean
}

const HIDE_KEY = 'm-newbie-hide'
const SERVER_KEY = 'm-newbie-server'

export const useNewbie = create<NewbieState>(() => ({
  server: null,
  busy: '',
  hidden: readPref(HIDE_KEY, '') === '1',
  serverSeen: readPref(SERVER_KEY, '') === '1',
}))

export { noteBareSkin, useBareSkin }

export async function loadNewbie(force = false): Promise<void> {
  void force
}

/** Что игрок сделал на нашей стороне: служба получает отчёт только про сервер. */
export function localDone(id: NewbieId, s: NewbieState, bare: boolean | null, friends: number): boolean {
  if (id === 'skin') return bare === false
  if (id === 'friend') return friends > 0
  if (id === 'server') return s.serverSeen
  return false
}

export function hideNewbie() {
  writePref(HIDE_KEY, '1')
  useNewbie.setState({ hidden: true })
}

/** Пока игра идёт на сервере с другом (или пати в игре), шаг «сервер с другом» выполнен. */
export function checkServerWithFriend(): void {
  const s = useNewbie.getState()
  if (s.serverSeen) return
  const sess = gameSession()
  if (!sess) return
  const withParty = partyWithOthers(usePartyStore.getState().party)
  const addr = (sess.server || '').toLowerCase()
  const withFriend = !!addr && useFriends.getState().friends.some((f) => f.playing && (f.serverIp || '').toLowerCase() === addr)
  if (!withParty && !withFriend) return
  writePref(SERVER_KEY, '1')
  useNewbie.setState({ serverSeen: true })
  void loadNewbie(true)
}

let watching = false

/** Следит за запуском игры и присутствием друзей, пока карточка в лобби. */
export function startNewbieWatch(): void {
  if (watching || typeof window === 'undefined') return
  watching = true
  window.addEventListener('mc-started', checkServerWithFriend)
  useFriends.subscribe(checkServerWithFriend)
  usePartyStore.subscribe(checkServerWithFriend)
}

export const SHARDS_CHANGED_EVENT = 'm-shards-changed'

export async function claimNewbie(id: NewbieId): Promise<boolean> {
  void id
  return false
}

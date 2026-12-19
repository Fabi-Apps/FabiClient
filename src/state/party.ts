import { create } from 'zustand'
import { apiErrorText } from '../lib/apiError'
import { copyText } from '../lib/clipboard'
import {
  normalizePartyCode,
  seatFor,
  voiceOnlyRefusal,
  type AgeBracket,
  type Party,
  type PartyHave,
  type PartyInvite,
  type PartyRoom,
  type PartyTarget,
} from '../lib/party'
import { showToast } from './ui'
import { t } from '../i18n'

export interface PartySafety {
  ageBracket: AgeBracket | null
  newAccount: boolean
}

export interface PartyHere {
  key: string
  rooms: number
  people: number
  roomId: string | null
  members: { userId: string; nickname: string; avatarUrl: string | null }[]
}

/** Yes or no, and the sha512 of every own jar of the author the player approved. */
export interface PackConfirmAnswer {
  ok: boolean
  jars: string[]
}

export interface PackConfirmAsk {
  code: string
  title: string
  resolve: (answer: PackConfirmAnswer) => void
}

export interface ReportAsk {
  userId: string
  nick: string
  context: ReportContext
  refId?: string
}

interface PartyState {
  me: string
  party: Party | null
  invites: PartyInvite[]
  safety: PartySafety
  loaded: boolean
  inviteOpen: boolean
  /** Открыт список комнат («Найти пати»). */
  roomsOpen: boolean
  /** Сколько человек сейчас ждут в открытых комнатах (общий счётчик, без фильтров). */
  seeking: number
  /** Открытые комнаты на выбранную цель, видимые мне: строка над «Играть». */
  here: PartyHere | null
  lfgOpen: boolean
  packAsk: PackConfirmAsk | null
  reportAsk: ReportAsk | null
  set: (patch: Partial<PartyState>) => void
}

export const usePartyStore = create<PartyState>((set) => ({
  me: '',
  party: null,
  invites: [],
  safety: { ageBracket: null, newAccount: false },
  loaded: false,
  inviteOpen: false,
  roomsOpen: false,
  seeking: 0,
  here: null,
  lfgOpen: false,
  packAsk: null,
  reportAsk: null,
  set: (patch) => set(patch as PartyState),
}))

const st = () => usePartyStore.getState()

export async function loadParty(): Promise<void> {
  // Fabi account party API is removed: no request is made.
}

async function partyCall(path: string, body?: unknown): Promise<Party | null> {
  void path
  void body
  // Fabi account party API is removed: no request is made.
  return null
}

/** Each action reports its own failure in words and returns null; success is returned, never assumed. */
async function attempt<T>(run: () => Promise<T>, fallback: string): Promise<T | null> {
  try {
    return await run()
  } catch (e) {
    showToast(apiErrorText(e, fallback), 'error')
    return null
  }
}

/**
 * Отказ службы, который касается только голоса пати («голосовой чат работает только
 * в публичной игре»). Это примечание, а не запрет: 17.11.2026 он обрывал запуск сборки
 * в пати. Игроку говорим как есть, а игра запускается.
 */
export const VOICE_ONLY = Symbol('party-voice-only')

/** Как `attempt`, но отказ про голос не останавливает запуск: вместо null приходит VOICE_ONLY. */
async function attemptGo<T>(run: () => Promise<T>, fallback: string): Promise<T | typeof VOICE_ONLY | null> {
  try {
    return await run()
  } catch (e) {
    if (voiceOnlyRefusal(e)) {
      showToast(apiErrorText(e, fallback))
      return VOICE_ONLY
    }
    showToast(apiErrorText(e, fallback), 'error')
    return null
  }
}

export const isLeader = (p: Party | null, me: string): boolean => !!p && !!me && p.leaderId === me

export const partyWithOthers = (p: Party | null): boolean => !!p && p.members.length > 1

export const createParty = () => attempt(() => partyCall(''), t('Не удалось собрать пати'))

/** Игрок сам вышел из пати: исчезнувшая пати после этого — не исключение. */
let ownLeave = false

export function takeOwnLeave(): boolean {
  const was = ownLeave
  ownLeave = false
  return was
}

export async function leaveParty(): Promise<void> {
  ownLeave = true
  try {
    await partyCall('/leave')
  } catch (e) {
    await loadParty().catch(() => {})
    if (st().party) {
      ownLeave = false
      showToast(apiErrorText(e, t('Не удалось выйти из пати')), 'error')
      return
    }
  }
  st().set({ party: null })
}

export const kickFromParty = (userId: string) => attempt(() => partyCall('/kick', { userId }), t('Не удалось исключить'))

export const promoteInParty = (userId: string) =>
  attempt(() => partyCall('/promote', { userId }), t('Не удалось передать лидерство'))

export const setPartyCapacity = (capacity: number) =>
  attempt(() => partyCall('/capacity', { capacity }), t('Не удалось изменить размер пати'))

export const setPartyTarget = (target: PartyTarget) =>
  attemptGo(() => partyCall('/target', { target }), t('Не удалось выбрать режим для пати'))

export const setPartyReady = (ready: boolean, have: PartyHave | null) =>
  attempt(() => partyCall('/ready', have ? { ready, have } : { ready }), t('Не удалось отметить готовность'))

export const sendPartyChat = (text: string) => attempt(() => partyCall('/chat', { text }), t('Сообщение не ушло'))

export const proposeToParty = (target: PartyTarget) =>
  attempt(() => partyCall('/propose', { target }), t('Не удалось предложить'))

export const answerPartyProposal = (id: string, yes: boolean) =>
  attempt(() => partyCall('/propose/answer', { id, yes }), t('Не удалось ответить'))

/** Открытые комнаты моей возрастной группы; своя в список не входит. */
export async function loadRooms(): Promise<PartyRoom[]> {
  usePartyStore.setState({ seeking: 0 })
  return []
}

/** Собрать комнату: объявить, куда идём, и открыть её для всех или только для своих. */
export const openRoom = (target: PartyTarget, open: boolean) =>
  attempt(() => partyCall('/room', { target, open }), t('Не удалось собрать комнату'))

export const closeRoom = () => attempt(() => partyCall('/room/close'), t('Не удалось закрыть комнату'))

export const joinRoom = (id: string) =>
  attempt(() => partyCall('/rooms/' + encodeURIComponent(id) + '/join'), t('Не удалось войти в комнату'))

export const startPartyLaunch = (addr: string | null) =>
  attemptGo(() => partyCall('/launch', addr ? { addr } : {}), t('Не удалось запустить пати'))

/** Полная пати у лидера раздвигается на одно место перед приглашением. */
async function makeSeat(): Promise<boolean> {
  const { party, me } = st()
  const seat = seatFor(party, me)
  if (seat === 'free') return true
  if (seat === 'full' || !party) {
    showToast(t('Пати заполнена'), 'error')
    return false
  }
  return (await setPartyCapacity(party.capacity + 1)) !== null
}

export async function inviteToParty(userId: string): Promise<boolean> {
  void userId
  if (!st().party && !(await createParty())) return false
  if (!(await makeSeat())) return false
  return false
}

export async function partyInviteCode(): Promise<{ code: string; url: string; expiresAt: number } | null> {
  if (!st().party && !(await createParty())) return null
  if (!(await makeSeat())) return null
  return null
}

export const joinPartyByCode = (raw: string) =>
  attempt(() => partyCall('/join', { code: normalizePartyCode(raw) }), t('Не удалось войти в пати'))

export async function acceptPartyInvite(id: string): Promise<Party | null> {
  const party = await attempt(() => partyCall('/invites/' + encodeURIComponent(id) + '/accept'), t('Не удалось войти в пати'))
  st().set({ invites: st().invites.filter((i) => i.id !== id) })
  return party
}

export async function declinePartyInvite(id: string): Promise<void> {
  void id
  // Fabi account party API is removed.
}

export async function setAgeBracket(ageBracket: AgeBracket): Promise<boolean> {
  void ageBracket
  return false
}

export type ReportReason = 'spam' | 'abuse' | 'cheating' | 'inappropriate' | 'scam' | 'other'
export type ReportContext = 'lfg' | 'party' | 'voice' | 'invite'

export async function reportPlayer(
  userId: string,
  reason: ReportReason,
  context: ReportContext,
  opts: { refId?: string; block?: boolean } = {},
): Promise<boolean> {
  void userId
  void reason
  void context
  void opts
  return false
}

/** Server-side party survives restarts: the launcher restores it on start and follows pushes after. */
export function initParty(onChange: () => void): () => void {
  void onChange
  return () => {}
}

/** Только счётчик «ищут» для бейджа в лобби: лёгкая ручка с кэшем на сервере, без списка комнат. */
export async function loadSeeking(): Promise<number> {
  usePartyStore.setState({ seeking: 0 })
  return 0
}

/** Размер пати для телеметрии: 0, если играем не в пати. */
export const partySizeNow = (): number => {
  const p = usePartyStore.getState().party
  return p && p.members.length > 1 ? p.members.length : 0
}

/** Счётчик «ищут» и комнаты на цель («Сегодня играем») одним лёгким запросом. */
export async function loadHere(key: string): Promise<void> {
  void key
  usePartyStore.setState({ seeking: 0, here: null })
}

/** «Найти компанию»: сесть в открытую комнату на цель или открыть свою и ждать. */
export async function quickParty(target: PartyTarget): Promise<{ party: Party | null; joined: boolean } | null> {
  void target
  return null
}

/** Ссылка-приглашение в пати: копируется в буфер. */
export async function copyPartyLink(): Promise<boolean> {
  const r = await partyInviteCode()
  if (!r) return false
  if (await copyText(r.url)) {
    showToast(t('Ссылка скопирована'))
    return true
  }
  showToast(t('Не удалось скопировать'), 'error')
  return false
}

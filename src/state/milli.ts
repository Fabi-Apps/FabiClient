import { create } from 'zustand'
import {
  MILLI_PLANS,
  milliError,
  milliGreeting,
  milliLimits,
  setMilliAccountTierSource,
} from '../lib/milli'
import type { MilliError, MilliGreeting, MilliGreetingChip, MilliMessage, MilliPack, MilliPlans, MilliProgressEvent, MilliSendAction, MilliSessionHead, MilliStatus } from '../lib/milli'
import { setBenchProgress, useBench } from './milliBench'
import type { BenchStage } from './milliBench'
import type { AiPreset } from '../lib/aiBuilder'
import type { MilliMode } from '../components/milli/milliMascot'

/*
 * Чат с Милли: Fabi/Millida account backend is removed, so sending, history,
 * session loading and status requests are disabled; the panel shows the auth
 * error and only public plans/greeting still load.
 */

export type MilliView = 'chat' | 'history'

interface MilliState {
  open: boolean
  view: MilliView
  status: MilliStatus | null
  /** Тарифы из публичного `/catalog/milli/limits` — цифры в предложении PLUS. */
  plans: MilliPlans
  sessionId: string | null
  messages: MilliMessage[]
  pending: boolean
  error: MilliError | null
  /** Текст запроса, который упал: «Повторить» шлёт его снова. */
  failedText: string
  failedAction: MilliSendAction | null
  failedId: string
  history: MilliSessionHead[] | null
  historyFailed: boolean
  /** Версия и загрузчик из «Новой сборки» — дописываются к первому сообщению. */
  preset: AiPreset | null
  mood: MilliMode
  /** Растёт при каждом открытии извне: поле ввода берёт фокус. */
  focusSeq: number
  /** «Улучшенная сборка» (PLUS) — выбор игрока, помнится между запусками. */
  enhanced: boolean
  /** Отменённый запрос: поле ввода забирает текст обратно, когда растёт seq. */
  restore: { text: string; seq: number }
}

const ENHANCED_KEY = 'milli-enhanced'

function readEnhanced(): boolean {
  try {
    return localStorage.getItem(ENHANCED_KEY) === '1'
  } catch {
    return false
  }
}

export const useMilli = create<MilliState>(() => ({
  open: false,
  view: 'chat',
  status: null,
  plans: MILLI_PLANS,
  sessionId: null,
  messages: [],
  pending: false,
  error: null,
  failedText: '',
  failedAction: null,
  failedId: '',
  history: null,
  historyFailed: false,
  preset: null,
  mood: 'idle',
  focusSeq: 0,
  enhanced: readEnhanced(),
  restore: { text: '', seq: 0 },
}))

const set = useMilli.setState
const get = useMilli.getState

export function setMilliEnhanced(v: boolean) {
  try {
    if (v) localStorage.setItem(ENHANCED_KEY, '1')
    else localStorage.removeItem(ENHANCED_KEY)
  } catch {}
  set({ enhanced: v })
}

let plansLoaded = false

/** Тарифы без входа: один раз за запуск, упал — спросим при следующем открытии. */
export async function refreshMilliPlans(force = false): Promise<void> {
  if (plansLoaded && !force) return
  plansLoaded = true
  try {
    set({ plans: await milliLimits() })
  } catch {
    plansLoaded = false
  }
}

// Подписка — из state/daily лениво: статический импорт тянул аккаунты (localStorage) при
// загрузке модуля, и тесты Милли падали без браузера.
let plusSeen: unknown = undefined
if (typeof localStorage !== 'undefined')
  void import('./daily')
    .then(({ useDaily }) => {
      setMilliAccountTierSource(() => {
        const p = useDaily.getState().plus
        if (!p) return null
        if (!p.active) return 'free'
        return p.tier === 'DIAMOND' ? 'diamond' : 'plus'
      })
      useDaily.subscribe((st) => {
        if (st.plus === plusSeen) return
        plusSeen = st.plus
        void refreshMilliStatus()
      })
    })
    .catch(() => {})

export async function refreshMilliStatus(): Promise<MilliStatus | null> {
  // Fabi/Millida account status API is removed.
  return null
}

/** `src` — откуда открыли; клики и так считает data-track, здесь только для чтения кода. */
export function openMilli(opts: { text?: string; preset?: AiPreset | null; src?: string } = {}) {
  set((s) => ({
    open: true,
    view: 'chat',
    focusSeq: s.focusSeq + 1,
    ...(opts.preset !== undefined ? { preset: opts.preset && (opts.preset.mcVersion || opts.preset.loader) ? opts.preset : null } : {}),
  }))
  void refreshMilliStatus()
  void refreshMilliPlans()
  const text = opts.text?.trim()
  if (text) void sendMilli(text)
}

export function closeMilli() {
  set({ open: false })
}

export function newMilliChat() {
  turnSeq++
  pendingLocal = null
  stopProgress()
  useBench.getState().setHead(null)
  set((s) => ({ view: 'chat', sessionId: null, messages: [], error: null, failedText: '', failedAction: null, pending: false, mood: 'idle', focusSeq: s.focusSeq + 1 }))
}

export async function showMilliHistory() {
  // Fabi/Millida account history API is removed.
  set({ view: 'history', historyFailed: false, history: [] })
}

/** Голова сессии: полный пакет из сообщений или отдельным запросом (у старых сообщений — stub). */
export function sessionHead(messages: MilliMessage[], head?: string): MilliPack | null {
  const full = messages.filter((m) => m.pack && !m.pack.stub).map((m) => m.pack!)
  if (head) return full.find((p) => p.buildId === head) ?? null
  return full[full.length - 1] ?? null
}

export async function openMilliSession(id: string) {
  // Fabi/Millida account session API is removed.
  void id
  useBench.getState().setHead(null)
  set({ view: 'chat', pending: false, error: milliError('http 401'), messages: [], sessionId: null, mood: 'idle' })
}

/** Приветствие пустого чата (без модели); null — сервер не умеет или сбой, тогда запасной текст. */
export function loadMilliGreeting(): Promise<MilliGreeting | null> {
  return milliGreeting().catch(() => null)
}

/** Кнопка приветствия: «Улучшить «…»» сначала открывает тот разговор, потом пишет Милли. */
export async function pickMilliGreeting(chip: MilliGreetingChip) {
  const text = chip.text || chip.label
  if (chip.sessionId) {
    await openMilliSession(chip.sessionId)
    const st = get()
    if (st.sessionId !== chip.sessionId || st.error) return
  }
  await sendMilli(text)
}

/** Номер текущего хода: отмена его сдвигает, и опоздавший ответ отбрасывается. */
let turnSeq = 0
let pendingLocal: { id: string; text: string } | null = null
/** The key of a turn that failed after reaching the server: «Повторить» reuses it, so a lost answer is not paid twice. */
let failedTurn: { text: string; sessionId: string | null; requestId: string } | null = null

/** Запомненный размер сборки (ставит MilliSizePick, ключ общий с FE-tabs). */
export const MILLI_SIZE_KEY = 'm-milli-size'

export interface SendMilliOpts {
  /** Размер из чипа «Сколько модов взять?» — главнее запомненного. */
  size?: number
  action?: MilliSendAction
  requestId?: string
}

export async function sendMilli(raw: string, opts: SendMilliOpts = {}) {
  const text = raw.trim()
  const st = get()
  if (!text || st.pending) return
  // Fabi/Millida account is required for Milli chat: no server request is made.
  set({ error: milliError('http 401'), failedText: text, failedAction: opts.action ?? null })
}

/**
 * «Стоп» во время сборки: вопрос уходит из ленты обратно в поле ввода, ответ,
 * если всё же придёт, отбрасывается. Серверный запрос отмены отключён вместе с
 * аккаунтом Fabi/Millida.
 */
export function cancelMilli() {
  if (!get().pending) return
  turnSeq++
  const back = pendingLocal
  pendingLocal = null
  stopProgress()
  set((s) => ({
    pending: false,
    mood: 'idle',
    messages: back ? s.messages.filter((m) => m.id !== back.id) : s.messages,
    restore: back ? { text: back.text, seq: s.restore.seq + 1 } : s.restore,
    focusSeq: s.focusSeq + 1,
  }))
}

export function retryMilli() {
  const { failedText, failedAction, failedId } = get()
  if (!failedText) return
  set((s) => ({ messages: s.messages.filter((m) => m.id !== failedId), failedId: '' }))
  const same = failedTurn && failedTurn.text === failedText && failedTurn.sessionId === get().sessionId ? failedTurn.requestId : undefined
  void sendMilli(failedText, { ...(failedAction ? { action: failedAction } : {}), ...(same ? { requestId: same } : {}) })
}

/** The player paid for more requests, so the message the limit stopped goes out without retyping. */
export async function afterMilliCredits(): Promise<void> {
  // Fabi/Millida account status API is removed.
}

// ─── Прогресс хода: long-poll /progress ──────────────────────────────────────

/** События → этапы: последнее состояние каждого ключа, в порядке появления. */
export function mergeStages(stages: BenchStage[], events: MilliProgressEvent[]): BenchStage[] {
  const out = [...stages]
  for (const e of events) {
    if (e.key === 'done') continue
    const st: BenchStage = { key: e.key, labelRu: e.labelRu, done: e.done, total: e.total, at: e.seq,
      ...(e.sample?.length ? { sample: e.sample.slice(0, 12) } : {}),
      ...(typeof e.found === 'number' ? { found: e.found } : {}),
      ...(typeof e.checked === 'number' ? { checked: e.checked } : {}),
    }
    const i = out.findIndex((x) => x.key === e.key)
    if (i >= 0) out[i] = st
    else out.push(st)
  }
  return out
}

function stopProgress() {
  setBenchProgress([])
}

/** «Дополнить»/«Изменить» у плана: поле ввода берёт текст и фокус (тот же канал, что «Стоп»). */
export function prefillMilli(text: string) {
  set((s) => ({ restore: { text, seq: s.restore.seq + 1 } }))
}

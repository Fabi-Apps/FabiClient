import { create } from 'zustand'
import type { ChestOpenResult, DailyClaim, PendingChest } from '../lib/rubies'
import type { PlusStatus, PlusTermMonths, PlusTier } from '../lib/gameProfile'
import { passCols, readyCells, seasonal, type ClaimTarget, type DailyView } from '../components/daily/track'
import { isTier } from '../components/daily/chestDrops'
import { t } from '../i18n'

/**
 * Ежедневный сундук в лобби. Fabi/Millida account service is removed, so the
 * server-backed daily track, chests, fire restore and PLUS checkout are disabled;
 * the store keeps its shape and pure helpers for the UI.
 */
interface DailyState {
  status: DailyView | null
  /** Ответ службы на «Забрать» — окно показывает его анимацией. */
  reveal: DailyClaim | null
  loading: boolean
  failed: boolean
  busy: 'claim' | 'plus' | 'chest' | 'restore' | 'pass' | ''
  /** Что забирается сейчас: клетка или «всё открытое». */
  target: ClaimTarget | null
  modal: boolean
  /** Подписка: цена в копейках и срок — цена стоит рядом с кнопкой, отмена не прячется. */
  plus: PlusStatus | null
  /** Подписка только что открылась: сколько вещей пришло (праздник поверх окна). */
  plusJoy: number | null
  /**
   * Карточка PLUS внутри лаунчера: цена, что даёт, «Оформить». Закрытая
   * клетка PLUS и «Оформить PLUS» открывают её, а не сразу оплату.
   */
  plusCard: boolean
  /** Ссылка последней неоплаченной подписки: повторное «Оформить» в 15 минут открывает её же. */
  pay: SavedPay | null

  load: () => Promise<void>
  /** Забрать клетку сезона или всё открытое; без цели — первую открытую. */
  claim: (target?: ClaimTarget) => Promise<void>
  /** Вернуть сгоревший огонёк календаря за рубины. */
  restore: () => Promise<boolean>
  /** Открыть строку PLUS сезона за рубины; нехватка - тот же поток «Пополнить», что в магазине. */
  buyPass: () => Promise<boolean>
  startPlus: (tier?: PlusTier, months?: PlusTermMonths) => Promise<void>
  setPlusCard: (open: boolean) => void
  /**
   * Неоткрытые сундуки службы (GET /rubies/chests): за часы игры, промокод,
   * рентген. Старая служба не кладёт их в ответ бонуса, поэтому «Мои сундуки»
   * собирают оба списка (chestList).
   */
  pending: PendingChest[]
  /** Открыть один сундук для окна открытия: ответ или понятная причина отказа. */
  openOne: (id: string) => Promise<ChestOpenAnswer>
  setModal: (open: boolean) => void
  clearReveal: () => void
  endPlusJoy: () => void
}

type SavedPay = { url: string; at: number; tier?: PlusTier; months?: PlusTermMonths }

export type ChestOpenAnswer =
  | { ok: ChestOpenResult }
  | {
      /** Текст для игрока. */
      error: string
      /** Служба не знает этого сундука или ручки: нужна новая служба, повтор не поможет. */
      outdated?: boolean
    }

/** Все неоткрытые: из бонуса и из службы, без повторов, в порядке выдачи. */
export function chestList(s: { status: DailyView | null; pending: PendingChest[] }): PendingChest[] {
  const seen = new Set<string>()
  const out: PendingChest[] = []
  for (const c of [...(s.status?.chests || []), ...s.pending]) {
    if (!c || seen.has(c.id) || !isTier(c.tier)) continue
    seen.add(c.id)
    out.push(c)
  }
  return out
}

export const useDaily = create<DailyState>((set) => ({
  status: null,
  reveal: null,
  loading: false,
  failed: false,
  busy: '',
  target: null,
  modal: false,
  plus: null,
  plusJoy: null,
  plusCard: false,
  pay: null,
  pending: [],

  load: async () => {
    set({ status: null, loading: false, failed: false, pending: [], plus: null })
  },

  claim: async () => {},

  restore: async () => false,

  buyPass: async () => false,

  startPlus: async () => {},

  setPlusCard: (open) => set({ plusCard: open }),

  openOne: async (id) => {
    void id
    return { error: t('Сундук не открылся, попробуй ещё раз') }
  },

  setModal: (open) => set(open ? { modal: true } : { modal: false, reveal: null, target: null }),
  clearReveal: () => set({ reveal: null }),
  endPlusJoy: () => set({ plusJoy: null }),
}))

/** Есть ли что забрать прямо сейчас (хоть одна открытая клетка). */
export const dailyReady = (s: DailyView | null): boolean =>
  !!s && (seasonal(s) ? readyCells(passCols(s, !!s.plus)).length > 0 : !s.claimedToday)

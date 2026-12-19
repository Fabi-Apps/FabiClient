import { create } from 'zustand'

interface State {
  /** userId друга → его серия дней (только у кого она есть и кто не скрыл активность). */
  byId: Record<string, number>
  at: number
  load: () => Promise<void>
}

/** Огоньки друзей — часть удалённого аккаунта Fabi/Millida: ручка не запрашивается. */
export const useFriendStreaks = create<State>((set) => ({
  byId: {},
  at: 0,
  load: async () => {
    set({ byId: {} })
  },
}))

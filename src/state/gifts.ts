import { create } from 'zustand'
import type { GiftHistory, ReceivedGift } from '../lib/gifts'

interface GiftsState {
  history: GiftHistory | null
  failed: boolean
  opening: string | null
  load: () => Promise<void>
  markOpened: (gift: ReceivedGift) => void
  showGift: (id: string) => void
  hideGift: () => void
}

export const useGifts = create<GiftsState>((set, get) => ({
  history: null,
  failed: false,
  opening: null,
  load: async () => {
    // Fabi account gifts are removed: no history request is made.
    set({ history: null, failed: false })
  },
  markOpened: (gift) => {
    const history = get().history
    if (!history) return
    const received = history.received.map((g) => (g.id === gift.id ? { ...gift, opened: true } : g))
    set({ history: { ...history, received, unopened: received.filter((g) => !g.opened).length } })
  },
  showGift: (id) => set({ opening: id }),
  hideGift: () => set({ opening: null }),
}))

export const showGift = (id: string) => useGifts.getState().showGift(id)

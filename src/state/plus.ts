import { create } from 'zustand'
import type { ShopTier } from '../lib/rubies'

interface PlusState {
  /** Уровень подписки: гардероб и магазин пишут цены «С PLUS» и скидку по нему. */
  tier: ShopTier
  setTier: (tier: ShopTier) => void
  active: boolean
  diamond: boolean
  setActive: (active: boolean) => void
  load: () => Promise<void>
}

let seq = 0

export const usePlus = create<PlusState>((set) => ({
  tier: null,
  setTier: (tier) => set({ tier, active: tier !== null, diamond: tier === 'DIAMOND' }),
  active: false,
  diamond: false,
  setActive: (active) => {
    seq++
    set((s) => ({ active, tier: active ? s.tier ?? 'PLUS' : null, diamond: active ? s.diamond : false }))
  },
  // Fabi/Plus subscription is account-bound and removed; no status request is made.
  load: async () => {},
}))

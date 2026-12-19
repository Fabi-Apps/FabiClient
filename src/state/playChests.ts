import { useEffect } from 'react'
import { create } from 'zustand'
import { liveInterval } from '../lib/liveInterval'
import type { PlayChests } from '../lib/rubies'
import { t } from '../i18n'

/**
 * Сундуки за игру (06.10.2026, служба 47ea1c7d8): Fabi account backend is
 * removed, so no chests are loaded or claimed; local UI falls back to empty.
 */
interface PlayChestsState {
  view: PlayChests | null
  /** Когда пришёл ответ: «через N мин» считается от него. */
  at: number
  busy: boolean
  load: () => Promise<void>
  claim: () => Promise<void>
}

export const usePlayChests = create<PlayChestsState>(() => ({
  view: null,
  at: 0,
  busy: false,
  load: async () => {},
  claim: async () => {},
}))

const PLAY_CHESTS_REFRESH_MS = 60_000

export function usePlayChestsLive(on: boolean): void {
  useEffect(() => {
    if (!on) return
    const load = () => void usePlayChests.getState().load()
    return liveInterval(load, PLAY_CHESTS_REFRESH_MS)
  }, [on])
}

/** «34 мин» / «1 ч 05 мин» до следующего сундука. */
export function playLeftText(seconds: number): string {
  const m = Math.max(1, Math.ceil(seconds / 60))
  if (m < 60) return t('{m} мин', { m })
  return t('{h} ч {m} мин', { h: Math.floor(m / 60), m: String(m % 60).padStart(2, '0') })
}

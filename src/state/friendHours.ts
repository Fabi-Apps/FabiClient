import { create } from 'zustand'

/**
 * Часы в игре у друзей. Fabi/Millida account friends are removed, so no
 * profile requests are made and the map stays empty.
 */
interface HoursState {
  sec: Record<string, number | null>
}

export const useFriendHours = create<HoursState>(() => ({ sec: {} }))

/** Просит часы для тех, о ком ещё не спрашивали. Повторный вызов бесплатен. */
export function loadFriendHours(ids: (string | undefined)[]): void {
  void ids
}

/** Секунды друга или null, пока ответа нет. */
export const hoursOf = (sec: Record<string, number | null>, userId: string): number | null =>
  sec[userId] ?? null

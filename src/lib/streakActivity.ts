/**
 * Активность серии дней — часть удалённого аккаунта Fabi/Millida: отчёты
 * `/rubies/daily/active` больше не отправляются, таймеры не запускаются.
 */
export const STREAK_RETRY_BASE_MS = 30_000
export const STREAK_RETRY_CAP_MS = 30 * 60_000

export function initStreakActivity(): () => void {
  return () => {}
}

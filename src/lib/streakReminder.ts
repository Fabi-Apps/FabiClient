/**
 * Напоминание о серии дней привязано к удалённому аккаунту Fabi/Millida:
 * уведомления не проверяются и не показываются. Локальный тумблер сохранён
 * для совместимости настроек.
 */
const ON_KEY = 'm-streak-remind'

export function streakRemindOn(): boolean {
  try {
    return localStorage.getItem(ON_KEY) !== '0'
  } catch {
    return true
  }
}

export function setStreakRemind(on: boolean) {
  try {
    localStorage.setItem(ON_KEY, on ? '1' : '0')
  } catch {
    /* без хранилища тумблер живёт до перезапуска */
  }
}

export function initStreakReminder(): () => void {
  return () => {}
}

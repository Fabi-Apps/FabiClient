/** Stable local identifier used only for the hosting anti-abuse fingerprint and user-requested diagnostics. */
export function installId(): string {
  const key = 'm-install-id'
  try {
    const cur = localStorage.getItem(key)
    if (cur) return cur
    const next = typeof crypto !== 'undefined' && crypto.randomUUID
      ? crypto.randomUUID()
      : 'i' + Math.random().toString(36).slice(2) + Date.now().toString(36)
    localStorage.setItem(key, next)
    return next
  } catch {
    return typeof crypto !== 'undefined' && crypto.randomUUID
      ? crypto.randomUUID()
      : 'i' + Math.random().toString(36).slice(2) + Date.now().toString(36)
  }
}

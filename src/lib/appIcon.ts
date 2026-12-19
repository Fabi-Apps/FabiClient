import { hasTauri } from '../ipc/tauri'
import { setAppIcon } from '../ipc/commands'
import { readPref, writePref } from './prefs'
import { effectiveIcon, isIconId } from './appIconRules'
import type { AppIconId } from './appIconRules'

export { APP_ICONS, effectiveIcon, iconUnlocked, isIconId } from './appIconRules'
export type { AppIconDef, AppIconId, IconAccess } from './appIconRules'

export function chosenIcon(): AppIconId {
  const v = readPref('m-app-icon', 'default')
  return isIconId(v) ? v : 'default'
}

export async function applyAppIcon(id: AppIconId): Promise<void> {
  if (!hasTauri()) return
  await setAppIcon(id).catch(() => {})
}

export const APP_ICON_EVENT = 'm-app-icon-change'

export function pickAppIcon(id: AppIconId) {
  writePref('m-app-icon', id)
  if (typeof window !== 'undefined') window.dispatchEvent(new CustomEvent(APP_ICON_EVENT, { detail: id }))
  return applyAppIcon(id)
}

/// На каждом старте: macOS возвращает Dock к иконке бандла после перезапуска,
/// а Windows — к иконке из .exe. Fabi/Plus perks and account progress are gone,
/// so only the default/free icon can be unlocked.
export async function syncAppIcon(): Promise<void> {
  const chosen = chosenIcon()
  if (chosen === 'default' || !hasTauri()) return
  await applyAppIcon(
    effectiveIcon(chosen, {
      plus: false,
      diamond: false,
      perks: [],
      hours: 0,
      points: 0,
    }),
  )
}

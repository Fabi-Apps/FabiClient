import { hasTauri } from '../ipc/tauri'
import { setAppIcon } from '../ipc/commands'
import { readPref, writePref } from './prefs'
import { isIconId } from './appIconRules'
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

/// Al iniciar: vuelve a aplicar el icono elegido a la ventana, barra de tareas/Dock y bandeja del sistema.
export async function syncAppIcon(): Promise<void> {
  const chosen = chosenIcon()
  if (chosen === 'default' || !hasTauri()) return
  await applyAppIcon(chosen)
}

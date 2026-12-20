import { readPref, writePref } from '../lib/prefs'
import type { PrefKey } from '../lib/prefs'

export type NotifyKind = 'update' | 'mods' | 'install'
export type NotifyLevel = 'sound' | 'silent' | 'off'

const KEYS: Record<NotifyKind, PrefKey> = {
  update: 'm-notify-update',
  mods: 'm-notify-mods',
  install: 'm-notify-install',
}

const DEFAULTS: Record<NotifyKind, NotifyLevel> = {
  update: 'sound',
  mods: 'silent',
  install: 'sound',
}

export function parseLevel(kind: NotifyKind, raw: string | null): NotifyLevel {
  return raw === 'sound' || raw === 'silent' || raw === 'off' ? raw : DEFAULTS[kind]
}

export function notifyLevel(kind: NotifyKind): NotifyLevel {
  return parseLevel(kind, readPref(KEYS[kind], DEFAULTS[kind]))
}

export function setNotifyLevel(kind: NotifyKind, level: NotifyLevel) {
  writePref(KEYS[kind], level)
}

export const notifyShown = (kind: NotifyKind) => notifyLevel(kind) !== 'off'
export const notifyAudible = (kind: NotifyKind) => notifyLevel(kind) === 'sound'

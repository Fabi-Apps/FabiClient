// Diagnostics text for support: version, system, hardware, modpacks, Java, recent errors. Built locally and goes nowhere by itself: the player copies the text and attaches it to the request.
import {
  appVersion,
  cacheSize,
  deviceSpecs,
  gameDir,
  isFlatpak,
  listJavaRuntimes,
  listProfiles,
  readCrashes,
  skinDiagnose,
} from '../ipc/commands'
import type { CrashEntry, DeviceSpecs, JavaRuntime, Profile, SkinDiag } from '../ipc/commands'
import { hasTauri } from '../ipc/tauri'
import { detectGpu } from './gpu'
import { recentIssues } from './crash'
import { installId } from './deviceId'
import { soundMode, soundVolume } from './sound'
import { skinSource } from './gameProfile'
import { hasTray, launchWindowMode, restoreOnGameExit, trayCloseEnabled } from './window'
import { statsShared } from '../state/playStats'
import { getAccount, getMillidaAccount, useAccounts } from '../state/accounts'
import { accKindLabel } from './format'
import { t, tx } from '../i18n'

const MAX_BUILDS = 20
const MAX_ISSUES = 8

async function safe<T>(fn: () => Promise<T>): Promise<T | null> {
  try {
    return await fn()
  } catch {
    return null
  }
}

function accentId(): string {
  try {
    const s = JSON.parse(localStorage.getItem('m-accent') || 'null')
    return s && typeof s.id === 'string' ? s.id : 'green'
  } catch {
    return 'green'
  }
}

function windowModeLabel(): string {
  const m = launchWindowMode()
  return m === 'tray' ? t('в трей') : m === 'minimize' ? t('свернуть') : t('оставить')
}

function yesNo(v: boolean): string {
  return v ? t('да') : t('нет')
}

function clock(at: number): string {
  return new Date(at).toISOString().slice(11, 19)
}

function specsLine(s: DeviceSpecs | null): string {
  if (!s) return t('ОС: {value}', { value: t('{platform} (данные ядра недоступны)', { platform: navigator.platform }) })
  const os = [s.os, s.os_version, s.arch].filter(Boolean).join(' ')
  return t('ОС: {value}', { value: os || t('неизвестно') })
}

function javaLine(list: JavaRuntime[] | null): string {
  if (!list || !list.length) return t('Java: не установлена')
  return t('Java: {value}', {
    value: list
      .map(
        (j) =>
          j.major +
          ' (' +
          t('{mb} МБ', { mb: Math.round(j.size / 1024 / 1024) }) +
          (j.in_use ? t(', используется') : '') +
          ')',
      )
      .join(', '),
  })
}

function buildsBlock(list: Profile[] | null): string[] {
  if (!list) return [t('Сборки: список недоступен')]
  if (!list.length) return [t('Сборки: нет')]
  const shown = list.slice(0, MAX_BUILDS)
  const rows = shown.map((p) => '  - ' + p.name + ' — ' + p.version + ' · ' + (p.loader || (p.fabric ? 'fabric' : 'vanilla')))
  const rest = list.length - shown.length
  return [t('Сборки ({count}):', { count: list.length }), ...rows, ...(rest > 0 ? ['  - ' + t('…ещё {count}', { count: rest })] : [])]
}

function issuesBlock(pending: CrashEntry[] | null): string[] {
  const recent = recentIssues().slice(-MAX_ISSUES).reverse()
  const native = (pending || []).map((c) => c.file + ': ' + c.message)
  if (!recent.length && !native.length) return [t('Ошибки за сессию: нет')]
  const out = [t('Ошибки за сессию ({count}):', { count: recent.length })]
  recent.forEach((i) => out.push('  - ' + clock(i.at) + ' ' + (i.kind === 'crash' ? t('[ядро]') + ' ' : '') + tx(i.text)))
  if (native.length) {
    out.push(t('Незакрытые падения ядра ({count}):', { count: native.length }))
    native.slice(0, MAX_ISSUES).forEach((n) => out.push('  - ' + n))
  }
  return out
}

function skinBlock(d: SkinDiag | null): string[] {
  if (!d) return [t('Скин в игре: проверка недоступна')]
  const out = [t('Скин в игре: {verdict} — {text}', { verdict: d.verdict, text: tx(d.text) })]
  d.builds
    .filter((b) => b.state !== 'ok' && b.state !== 'never_launched')
    .forEach((b) => out.push('  - ' + b.build + ' (' + b.mc + ' · ' + b.loader + '): ' + tx(b.text)))
  return out
}

export async function buildDiagnostics(): Promise<string> {
  const tauri = hasTauri()
  const [ver, specs, javas, dir, cache, profiles, crashes, flatpak] = await Promise.all([
    tauri ? safe(appVersion) : Promise.resolve(null),
    tauri ? safe(deviceSpecs) : Promise.resolve(null),
    tauri ? safe(listJavaRuntimes) : Promise.resolve(null),
    tauri ? safe(gameDir) : Promise.resolve(null),
    tauri ? safe(cacheSize) : Promise.resolve(null),
    tauri ? safe(listProfiles) : Promise.resolve(null),
    tauri ? safe(readCrashes) : Promise.resolve(null),
    tauri ? safe(isFlatpak) : Promise.resolve(null),
  ])

  const { pendingUpdate, updateReady } = await import('./updater')
  const upd = pendingUpdate()
  const accounts = useAccounts.getState().list
  const acc = getAccount()
  const millida = getMillidaAccount()
  const skin = tauri && acc ? await safe(() => skinDiagnose(acc.nick, !!millida, acc.kind)) : null
  const unknown = t('неизвестно')

  const lines: (string | null)[] = [
    t('=== FabiClient · диагностика ==='),
    t('Снято: {value}', { value: new Date().toISOString() }),
    t('Версия: {value}', {
      value: (ver || t('неизвестна')) + (tauri ? '' : ' ' + t('(веб-режим, без ядра)')),
    }),
    upd
      ? t('Обновление: доступна {version}{state}', {
          version: upd.version,
          state: ' ' + (updateReady() ? t('(готова к установке)') : t('(качается)')),
        })
      : t('Обновление: нет'),
    'Install ID: ' + installId(),
    flatpak ? t('Упаковка: flatpak') : null,
    '',
    t('--- Система ---'),
    specsLine(specs),
    'CPU: ' + (specs?.cpu || unknown) + (specs?.cpu_cores ? ' · ' + specs.cpu_cores + 'C/' + specs.cpu_threads + 'T' : ''),
    'RAM: ' + (specs?.ram_mb ? t('{mb} МБ', { mb: specs.ram_mb }) : unknown),
    'GPU: ' + (detectGpu() || unknown),
    t('Экран: {value}', {
      value: (window.screen?.width || 0) + 'x' + (window.screen?.height || 0) + ' @' + (window.devicePixelRatio || 1),
    }),
    t('Окно: {value}', { value: window.innerWidth + 'x' + window.innerHeight }),
    t('Локаль: {value}', {
      value: (navigator.language || '—') + ' · ' + (Intl.DateTimeFormat().resolvedOptions().timeZone || '—'),
    }),
    t('Сеть: {value}', { value: navigator.onLine ? t('онлайн') : t('офлайн') }),
    'WebView: ' + navigator.userAgent,
    '',
    t('--- Игра ---'),
    t('Папка игры: {value}', { value: dir || unknown }),
    t('Кэш: {value}', { value: cache === null ? unknown : t('{mb} МБ', { mb: Math.round(cache / 1024 / 1024) }) }),
    javaLine(javas),
    ...buildsBlock(profiles),
    '',
    t('--- Аккаунты ---'),
    t('Всего: {count}', { count: accounts.length }),
    t('Активный: {value}', { value: acc ? acc.nick + ' · ' + accKindLabel(acc.kind) : t('не выбран') }),
    'Millida: ' + (millida ? t('вход выполнен') : t('не выполнен вход')),
    t('Скины: {value}', { value: skinSource() === 'millida' ? 'Millida' : 'Mojang' }),
    ...skinBlock(skin),
    '',
    t('--- Настройки ---'),
    t('Акцент: {value}', { value: accentId() }),
    t('Звук: {mode} · громкость {volume}%', { mode: soundMode(), volume: soundVolume() }),
    t('При запуске игры: {mode} · возврат после игры: {restore}', {
      mode: windowModeLabel(),
      restore: yesNo(restoreOnGameExit()),
    }),
    t('Трей: {state} · закрывать в трей: {close}', {
      state: hasTray() ? t('доступен') : t('недоступен'),
      close: yesNo(trayCloseEnabled()),
    }),
    t('Статистика друзьям: {value}', { value: yesNo(statsShared()) }),
    '',
    t('--- Диагностика ---'),
    t('Сессия: {seconds} с', { seconds: Math.round(performance.now() / 1000) }),
    ...issuesBlock(crashes),
  ]

  return lines.filter((l): l is string => l !== null).join('\n')
}

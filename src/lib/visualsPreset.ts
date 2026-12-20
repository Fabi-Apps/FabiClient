import { create } from 'zustand'
import { hasTauri } from '../ipc/tauri'
import { writeVisualsPreset } from '../ipc/commands'
import { t } from '../i18n'
import { useLobby } from '../state/lobbyMode'
import type { LobbyMode } from '../state/lobbyMode'

/**
 * Conjunto de visuales del mod FabiClient según el estilo de juego (dueño 15.12.2026): «PvP 1.8.9»,
 * «Cristales», «Anarquía y visuales». La elección se recuerda por build. En el siguiente «Jugar» de
 * esa build el núcleo deja en su carpeta `config/fabiclient-preset.json` = `{"preset":"pvp189"}`;
 * el mod lee el archivo una vez, lo borra y activa el conjunto en el primer fotograma dentro de un
 * mundo; se puede deshacer dentro del juego. Por eso el archivo se escribe una vez por elección y
 * no en cada arranque: cuando el mod lo borra, el launcher no lo devuelve.
 */
export type VisualsPreset = 'pvp189' | 'crystals' | 'anarchy'

/**
 * Mientras esté desactivado (dueño 15.12.2026): el mod solo lee el conjunto con el PR del mod que
 * lo soporte; hasta su beta la elección no haría nada dentro del juego. Activar junto con el
 * lanzamiento del mod: el enlace de la placa, la fila de ajustes y la escritura del archivo antes
 * del arranque aparecen a la vez.
 */
export const VISUALS_PRESET_ON: boolean = false

export const VISUALS_PRESETS: readonly VisualsPreset[] = ['pvp189', 'crystals', 'anarchy']

export const isVisualsPreset = (v: unknown): v is VisualsPreset =>
  typeof v === 'string' && (VISUALS_PRESETS as readonly string[]).includes(v)

export function presetTitle(p: VisualsPreset): string {
  if (p === 'pvp189') return 'PvP 1.8.9'
  if (p === 'crystals') return t('Кристаллы')
  return t('Анархии и визуалы')
}

export function presetCaption(p: VisualsPreset): string {
  if (p === 'pvp189') return t('Метки ударов, CPS, без качки')
  if (p === 'crystals') return t('Счёт тотемов, быстрые кристаллы')
  return t('HUD цели, эффекты убийства')
}

/** Versiones para las que está hecho cada conjunto — subtítulo de la baldosa. Anarquía sirve para cualquiera. */
export function presetRange(p: VisualsPreset): string | null {
  if (p === 'pvp189') return '1.8.9'
  if (p === 'crystals') return '1.19+'
  return null
}

/** Número de versión por partes; «latest» y los números anuales (26.x) son posteriores a cualquier 1.x. Lo ilegible — null. */
function versionParts(mc: string): number[] | null {
  if (mc === 'latest') return [Number.POSITIVE_INFINITY]
  if (!/^\d+(\.\d+)*$/.test(mc)) return null
  return mc.split('.').map(Number)
}

function atLeast(mc: string, min: string): boolean | null {
  const a = versionParts(mc)
  const b = versionParts(min)
  if (!a || !b) return null
  for (let i = 0; i < Math.max(a.length, b.length); i++) {
    const x = a[i] || 0
    const y = b[i] || 0
    if (x !== y) return x > y
  }
  return true
}

/** ¿Encaja el conjunto con la versión del juego? Versión desconocida — no se discute con el jugador. */
export function presetFits(p: VisualsPreset, mc: string | null): boolean {
  if (p === 'anarchy' || !mc) return true
  if (p === 'pvp189') return mc === '1.8.9'
  return atLeast(mc, '1.19') !== false
}

/** Versión a la que proponerse cambiar si el conjunto no encaja; null — encaja. */
export function switchVersionFor(p: VisualsPreset, mc: string | null): string | null {
  if (presetFits(p, mc)) return null
  if (p === 'pvp189') return '1.8.9'
  if (p === 'crystals') return '1.21.11'
  return null
}

/** Build «Minecraft <versión>», que el lobby crea por su cuenta (lib/versionBuild.ts, versionBuildName). */
const versionBuild = (version: string) => 'Minecraft ' + version

export interface VisualsTarget {
  /** Build en cuya carpeta quedará el archivo. */
  profile: string
  /** Versión de Minecraft de esa build; null — desconocida. */
  mc: string | null
}

/**
 * Qué build arrancará el modo lobby, si se sabe antes de «Jugar»: build propia o build de versión.
 * Servidor y build premium eligen build al arrancar — a ellos no se puede atar el conjunto.
 */
export function visualsTarget(mode: LobbyMode | null, profiles: readonly { name: string; version: string }[]): VisualsTarget | null {
  if (!mode) return null
  if (mode.kind === 'build') {
    const p = profiles.find((x) => x.name === mode.name)
    return { profile: mode.name, mc: p ? p.version : null }
  }
  if (mode.kind === 'version') return { profile: versionBuild(mode.version), mc: mode.version }
  return null
}

interface Choice {
  preset: VisualsPreset
  /** El archivo para el mod aún no se escribió: se escribirá en el próximo arranque de la build. */
  pending: boolean
}

type Choices = Record<string, Choice>

const KEY = 'm-visuals-preset'

export function readChoices(raw: string | null): Choices {
  const out: Choices = {}
  try {
    const v = raw ? (JSON.parse(raw) as unknown) : null
    if (!v || typeof v !== 'object') return out
    for (const [name, c] of Object.entries(v as Record<string, unknown>)) {
      const preset = c && typeof c === 'object' ? (c as { preset?: unknown }).preset : null
      if (name && isVisualsPreset(preset)) out[name] = { preset, pending: !!(c as { pending?: unknown }).pending }
    }
  } catch {}
  return out
}

function load(): Choices {
  try {
    return readChoices(localStorage.getItem(KEY))
  } catch {
    return {}
  }
}

function save(all: Choices) {
  try {
    localStorage.setItem(KEY, JSON.stringify(all))
  } catch {}
}

interface Picker {
  target: VisualsTarget
  /** Conjunto que no encaja con la versión: la ventana pregunta «Cambiar / Mantener». */
  offer: VisualsPreset | null
}

interface VisualsState {
  choices: Choices
  /** Ventana de elección abierta. */
  picker: Picker | null
  /** Build que la placa del lobby muestra ahora mismo (la misma que edita la fila de ajustes). */
  target: VisualsTarget | null
}

export const useVisuals = create<VisualsState>(() => ({ choices: load(), picker: null, target: null }))

function setChoices(next: Choices) {
  save(next)
  useVisuals.setState({ choices: next })
}

export const chosenPreset = (s: VisualsState, profile: string | null | undefined): VisualsPreset | null =>
  (profile && s.choices[profile]?.preset) || null

/** La placa del lobby informa de qué build muestra. */
export function setVisualsTarget(target: VisualsTarget | null) {
  const cur = useVisuals.getState().target
  if (cur?.profile === target?.profile && cur?.mc === target?.mc) return
  useVisuals.setState({ target })
}

export function openVisualsPicker(target: VisualsTarget, offer: VisualsPreset | null = null) {
  useVisuals.setState({ picker: { target, offer } })
}

export function closeVisualsPicker() {
  useVisuals.setState({ picker: null })
}

/** Recordar el conjunto en la build: el archivo para el mod se escribirá en su próximo arranque. */
export function setVisualsPreset(profile: string, preset: VisualsPreset) {
  setChoices({ ...useVisuals.getState().choices, [profile]: { preset, pending: true } })
}

export function resetVisualsPreset(profile: string) {
  const next = { ...useVisuals.getState().choices }
  delete next[profile]
  setChoices(next)
}

/**
 * Elegir conjunto (baldosa de la ventana o fila de ajustes). Si no encaja con la versión, la
 * ventana propone cambiar de versión; nada cambia sin respuesta del jugador.
 */
export function pickVisuals(target: VisualsTarget, preset: VisualsPreset) {
  if (switchVersionFor(preset, target.mc)) {
    openVisualsPicker(target, preset)
    return
  }
  setVisualsPreset(target.profile, preset)
  closeVisualsPicker()
}

/** «Cambiar a 1.8.9»: el lobby pasa a la build de esa versión y el conjunto se recuerda en ella. */
export function switchForVisuals(target: VisualsTarget, preset: VisualsPreset) {
  const version = switchVersionFor(preset, target.mc)
  if (version) {
    useLobby.getState().pick({ kind: 'version', version })
    setVisualsPreset(versionBuild(version), preset)
  } else setVisualsPreset(target.profile, preset)
  closeVisualsPicker()
}

/** «Mantener»: la versión queda igual y el conjunto se activa igual — el mod aplicará lo que pueda. */
export function keepVisuals(target: VisualsTarget, preset: VisualsPreset) {
  setVisualsPreset(target.profile, preset)
  closeVisualsPicker()
}

let carried: string | null = null

/**
 * Entrar a un servidor puede terminar en otra build (los mods del servidor crean la suya), y la
 * elección se hizo en la build desde la que se entró (anarquía — «Minecraft 1.21.11»). Mientras
 * dura esa entrada, la elección de esa build llega hasta la que arranque. `null` — la entrada acabó.
 */
export function carryVisualsFrom(profile: string | null) {
  carried = profile
}

/**
 * Antes de arrancar el juego: la elección que el mod aún no recibió queda como archivo en la
 * carpeta de la build. Un error de escritura no para el arranque — la elección queda y se
 * escribirá en el siguiente.
 */
export async function handVisualsPreset(profile: string): Promise<void> {
  const all = useVisuals.getState().choices
  const from = all[profile]?.pending ? profile : carried && all[carried]?.pending ? carried : null
  if (!from || !hasTauri()) return
  const c = all[from]
  try {
    await writeVisualsPreset(profile, c.preset)
  } catch (e) {
    console.warn('[visuals] preset was not written', e)
    return
  }
  const now = useVisuals.getState().choices[from]
  // Mientras se escribía, el jugador pudo elegir otro conjunto: ese se escribirá en el próximo arranque.
  if (now && now.preset === c.preset) setChoices({ ...useVisuals.getState().choices, [from]: { preset: c.preset, pending: false } })
}

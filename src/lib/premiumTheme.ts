import { create } from 'zustand'
import { usePlus } from '../state/plus'
import { computeAccent, paintAccent, saveAccent, withColorFade, type AccentVars } from './accent'
import { hydratePrefs, readPref, writePref, type PrefKey } from './prefs'
import type { ShopTier } from './rubies'
import { loadPlus, type PlusTier } from './gameProfile'
import { hasMillidaAccount } from './api'
import { t } from '../i18n'

export type PremiumTheme =
  | 'off'
  | 'plus'
  | 'diamond'
  | 'shadow-garden'
  | 'atomic'
  | 'rimuru'
  | 'demon-lord'
  | 'sakura'
  | 'cyber'
  | 'crimson'
  | 'emerald'

export interface LauncherThemeDef {
  id: Exclude<PremiumTheme, 'off'>
  name: string
  series?: string
  accent: string
  hover: string
  soft: string
  bg: string
  glow: string
}

export const LAUNCHER_THEMES: readonly LauncherThemeDef[] = [
  {
    id: 'plus',
    name: 'PLUS',
    accent: '#F5BD2C',
    hover: '#FFD45C',
    soft: 'rgba(245,189,44,.15)',
    bg: '#161718',
    glow: '#F5BD2C',
  },
  {
    id: 'diamond',
    name: 'Diamond',
    accent: '#4FB8FF',
    hover: '#7CCBFF',
    soft: 'rgba(79,184,255,.15)',
    bg: '#10161e',
    glow: '#4FB8FF',
  },
  {
    id: 'shadow-garden',
    name: 'Shadow Garden',
    series: 'Eminence in Shadow',
    accent: '#9B5CFF',
    hover: '#B785FF',
    soft: 'rgba(155,92,255,.18)',
    bg: '#090710',
    glow: '#6C2BD9',
  },
  {
    id: 'atomic',
    name: 'I Am Atomic',
    series: 'Eminence in Shadow',
    accent: '#E040FB',
    hover: '#EC78FF',
    soft: 'rgba(224,64,251,.18)',
    bg: '#070513',
    glow: '#5C3BFF',
  },
  {
    id: 'rimuru',
    name: 'Rimuru Tempest',
    series: 'Tensei Shitara Slime',
    accent: '#2ED3FF',
    hover: '#6CE2FF',
    soft: 'rgba(46,211,255,.17)',
    bg: '#07111A',
    glow: '#9EEAFF',
  },
  {
    id: 'demon-lord',
    name: 'Demon Lord',
    series: 'Tensei Shitara Slime',
    accent: '#FFC845',
    hover: '#FFD875',
    soft: 'rgba(255,200,69,.16)',
    bg: '#090E1C',
    glow: '#3FA9FF',
  },
  {
    id: 'sakura',
    name: 'Sakura Night',
    series: 'Especial',
    accent: '#FF7EB6',
    hover: '#FFA1CA',
    soft: 'rgba(255,126,182,.17)',
    bg: '#130A13',
    glow: '#FF4F93',
  },
  {
    id: 'cyber',
    name: 'Cyberpunk',
    series: 'Especial',
    accent: '#00F0C8',
    hover: '#4DFFE0',
    soft: 'rgba(0,240,200,.15)',
    bg: '#081016',
    glow: '#00A8FF',
  },
  {
    id: 'crimson',
    name: 'Carmesí',
    series: 'Especial',
    accent: '#FF4A5A',
    hover: '#FF7582',
    soft: 'rgba(255,74,90,.16)',
    bg: '#14090B',
    glow: '#B81D3A',
  },
  {
    id: 'emerald',
    name: 'Esmeralda',
    series: 'Especial',
    accent: '#2EE58B',
    hover: '#65F0AB',
    soft: 'rgba(46,229,139,.15)',
    bg: '#07130E',
    glow: '#14A364',
  },
]

const THEME_IDS = new Set<string>(['off', ...LAUNCHER_THEMES.map((x) => x.id)])

/** Лишний цвет в палитре «Цвет кнопок» — только у подписчика. */
export const PREMIUM_ACCENTS: { id: string; name: string; c: string; h: string; s: string; tier: PlusTier }[] = [
  { id: 'premium-plus', get name() { return t('Золото PLUS') }, c: '#F5BD2C', h: '#FFD45C', s: 'rgba(245,189,44,.15)', tier: 'PLUS' },
  { id: 'premium-diamond', get name() { return t('Алмаз Diamond') }, c: '#4FB8FF', h: '#7CCBFF', s: 'rgba(79,184,255,.15)', tier: 'DIAMOND' },
]

const KEY: PrefKey = 'm-ptheme'
const PREV_KEY: PrefKey = 'm-ptheme-prev'
const AUTO_KEY: PrefKey = 'm-ptheme-auto'
const CHOICE_KEY: PrefKey = 'm-ptheme-user'
export const PLUS_BOUGHT_EVENT = 'm-plus-bought'

/** En FabiClient todos los temas están abiertos. */
export const allowed = (_t: PremiumTheme, _tier: ShopTier): boolean => true

const read = (k: PrefKey, d = ''): string => {
  try {
    return readPref(k, d) || d
  } catch {
    return d
  }
}

const isTheme = (v: string | null): v is PremiumTheme => !!v && THEME_IDS.has(v)
const isThemeAccent = (json: string) => /"id":"(?:premium|theme)-/.test(json)

function demoParam(name: string): string | null {
  if (!import.meta.env.DEV) return null
  try {
    return new URLSearchParams(location.search).get(name)
  } catch {
    return null
  }
}

function paintAttrs(theme: PremiumTheme) {
  const root = document.documentElement
  if (theme === 'off') delete root.dataset.ptheme
  else root.dataset.ptheme = theme
}

function paintSub(tier: ShopTier) {
  const root = document.documentElement
  if (tier) root.dataset.sub = tier === 'DIAMOND' ? 'diamond' : 'plus'
  else delete root.dataset.sub
}

function rememberAccent() {
  const cur = read('m-accent')
  if (!isThemeAccent(cur)) writePref(PREV_KEY, cur)
}

function restoreAccent() {
  let a: AccentVars | null = null
  try {
    const p = JSON.parse(read(PREV_KEY) || 'null')
    if (p && typeof p.c === 'string' && !isThemeAccent(JSON.stringify(p))) a = p
  } catch {}
  const back = a || computeAccent({ id: 'green', c: '#5EC64D', h: '#70D55F', s: 'rgba(94,198,77,.13)' })
  paintAccent(back, true)
  saveAccent(back)
  writePref(PREV_KEY, '')
}

export function markThemeChoice() {
  writePref(CHOICE_KEY, '1')
}

export function leavePremiumLook() {
  if (usePremiumTheme.getState().theme === 'off') return
  writePref(KEY, 'off')
  usePremiumTheme.setState({ theme: 'off' })
  paintAttrs('off')
}

function settleLook() {
  if (usePremiumTheme.getState().theme !== 'off' && !isThemeAccent(read('m-accent'))) leavePremiumLook()
}

export function applyPremiumAccent(id: string) {
  const p = PREMIUM_ACCENTS.find((a) => a.id === id)
  if (!p) return
  markThemeChoice()
  withColorFade(() => {
    rememberAccent()
    const a = computeAccent({ id: p.id, c: p.c, h: p.h, s: p.s })
    paintAccent(a, true)
    saveAccent(a)
  })
}

function accentForTheme(tId: Exclude<PremiumTheme, 'off'>): AccentVars | null {
  if (tId === 'plus') {
    const p = PREMIUM_ACCENTS[0]
    return computeAccent({ id: p.id, c: p.c, h: p.h, s: p.s })
  }
  if (tId === 'diamond') {
    const p = PREMIUM_ACCENTS[1]
    return computeAccent({ id: p.id, c: p.c, h: p.h, s: p.s })
  }
  const def = LAUNCHER_THEMES.find((x) => x.id === tId)
  if (!def) return null
  return computeAccent({ id: 'theme-' + def.id, c: def.accent, h: def.hover, s: def.soft })
}

interface PremiumState {
  theme: PremiumTheme
  tier: ShopTier
  known: boolean
  wantPlus: PlusTier | null
  setTheme: (t: PremiumTheme) => void
  requestPlus: (t: PlusTier) => void
}

export const usePremiumTheme = create<PremiumState>((set, get) => ({
  theme: (() => {
    const v = read(KEY, 'off')
    return isTheme(v) ? v : 'off'
  })(),
  tier: null,
  known: false,
  wantPlus: null,
  setTheme: (tId) => {
    const s = get()
    if (!allowed(tId, s.tier) || tId === s.theme) return
    withColorFade(() => {
      if (tId === 'off') restoreAccent()
      else {
        rememberAccent()
        const a = accentForTheme(tId)
        if (a) {
          paintAccent(a, true)
          saveAccent(a)
        }
      }
      paintAttrs(tId)
    })
    writePref(KEY, tId)
    set({ theme: tId })
  },
  requestPlus: (tId) => {
    set({ wantPlus: tId })
  },
}))

export function chooseTheme(tId: PremiumTheme) {
  markThemeChoice()
  usePremiumTheme.getState().setTheme(tId)
}

const themeFor = (tier: ShopTier): PremiumTheme => (tier === 'DIAMOND' ? 'diamond' : tier === 'PLUS' ? 'plus' : 'off')

function autoApply(tier: ShopTier, paid = false) {
  if (!tier) return
  if (!paid && (read(AUTO_KEY) === tier || read(CHOICE_KEY) === '1')) return
  writePref(AUTO_KEY, tier)
  writePref(CHOICE_KEY, '')
  usePremiumTheme.getState().setTheme(themeFor(tier))
}

function inferChoice() {
  if (read(CHOICE_KEY)) return
  const theme = usePremiumTheme.getState().theme
  const manualAccent = theme !== 'off' && !isThemeAccent(read('m-accent'))
  const turnedOff = theme === 'off' && !!read(AUTO_KEY)
  if (manualAccent || turnedOff) markThemeChoice()
}

let started = false

export function initPremiumTheme() {
  if (started || typeof document === 'undefined') return
  started = true
  paintAttrs(usePremiumTheme.getState().theme)
  void hydratePrefs().then(() => {
    const v = read(KEY, 'off')
    if (isTheme(v) && v !== usePremiumTheme.getState().theme) {
      usePremiumTheme.setState({ theme: v })
      paintAttrs(v)
    }
    settleLook()
  })

  const demoTheme = demoParam('ptheme')
  const demoPlus = demoParam('plus')
  let demoFirst = false
  if (demoPlus !== null) {
    try {
      demoFirst = sessionStorage.getItem('m-demo-ptheme') !== demoPlus
      if (demoFirst) {
        sessionStorage.setItem('m-demo-ptheme', demoPlus)
        writePref(AUTO_KEY, '')
        writePref(CHOICE_KEY, '')
      }
    } catch {
      demoFirst = true
    }
  }

  let bought = false
  let ended = false
  let undo: { theme: PremiumTheme; accent: string; auto: string } | null = null
  let checking = false
  const restore = (u: NonNullable<typeof undo>, tier: ShopTier) => {
    const st = usePremiumTheme.getState()
    if (!allowed(u.theme, tier)) {
      autoApply(tier)
      return
    }
    withColorFade(() => {
      if (u.theme !== 'off') st.setTheme(u.theme)
      try {
        const a = JSON.parse(u.accent || 'null') as AccentVars | null
        if (a && typeof a.c === 'string') {
          paintAccent(a, true)
          saveAccent(a)
        }
      } catch {}
    })
    writePref(AUTO_KEY, u.auto)
  }
  const confirmEnded = async () => {
    if (checking || !hasMillidaAccount()) return
    checking = true
    const st = await loadPlus().catch(() => null)
    checking = false
    if (!st || st.active) return
    if (usePlus.getState().tier) return
    const s = usePremiumTheme.getState()
    const was = { theme: s.theme, accent: read('m-accent'), auto: read(AUTO_KEY) }
    ended = true
    paintSub(null)
    usePremiumTheme.setState({ tier: null, known: true })
    let changed = true
    if (s.theme !== 'off') s.setTheme('off')
    else if (isThemeAccent(was.accent)) restoreAccent()
    else changed = false
    undo = changed ? was : null
    writePref(AUTO_KEY, '')
  }
  let inferred = false
  const onTier = (tier: ShopTier) => {
    if (!inferred) {
      inferred = true
      inferChoice()
    }
    const s = usePremiumTheme.getState()
    const before = s.known ? s.tier : undefined
    if (!tier) {
      void confirmEnded()
      return
    }
    paintSub(tier)
    usePremiumTheme.setState({ tier, known: true })
    const st = usePremiumTheme.getState()
    if (!allowed(st.theme, tier)) st.setTheme(themeFor(tier))
    if (demoPlus !== null && before === undefined) {
      if (!demoFirst) return
      if (isTheme(demoTheme) && allowed(demoTheme, tier)) st.setTheme(demoTheme)
      else autoApply(tier)
      return
    }
    const upgraded = before === 'PLUS' && tier === 'DIAMOND'
    if (bought || upgraded || (before === null && ended)) {
      const paid = bought || upgraded
      const back = undo
      ended = false
      bought = false
      undo = null
      if (!paid && back) restore(back, tier)
      else autoApply(tier, paid)
    }
  }

  window.addEventListener(PLUS_BOUGHT_EVENT, () => {
    bought = true
  })
  usePlus.subscribe((p, prev) => {
    if (p.tier === prev.tier && usePremiumTheme.getState().known) return
    onTier(p.tier)
  })
}

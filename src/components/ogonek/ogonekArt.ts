import art from './ogonek.json'

/**
 * Огонёк — живой огонёк в чёрном худи FabiClient (ранее в плаще цвета Millida, заменил Милли 06.12.2026).
 * Кадры рисует окно 06: `штаб/…/06-визуалы/компаньон/огонёк/`, сюда их кладёт `to-launcher.py`
 * из той же папки. Свободный Огонёк — везде; в кубе-коробке — только «выглядывает»,
 * «загрузка» и «работает». Общая палитра буквами, кадры строками, все кадры одного размера,
 * масштаб только целый.
 */
type Art = {
  base: number
  pal: Record<string, string>
  states: Record<string, { w: number; h: number; f: string[][]; l?: number[][] }>
}

const ART = art as Art

/**
 * Перекраска зелёного худи в чёрный свитер FabiClient (не задевает огонь, глаза, руки и обувь).
 * Использует точные ключи палитры из `ogonek.json`: I (основной цвет), H/N/L (тени, карман, блики),
 * G/M (контур), J (шнурки). Цвет `#0a0a0e` намеренно не используется (проверка в тесте `stand`).
 */
const PALETTE_OVERRIDES: Partial<Record<string, string>> = {
  I: '#000000',
  H: '#16161c',
  N: '#23232d',
  L: '#2e2e3a',
  G: '#050507',
  M: '#0e0e14',
  J: '#e6e6ee',
}

const PALETTE: Record<string, string> = {
  ...ART.pal,
  ...PALETTE_OVERRIDES,
}

/** Высота свободного Огонька в клетках: по ней считается клетка для всех поз. */
export const OGONEK_H = ART.base

export type OgonekState =
  | 'stand'
  | 'walk'
  | 'wave'
  | 'jump'
  | 'sit'
  | 'sleep'
  | 'joy'
  | 'sad'
  | 'surprise'
  | 'love'
  | 'peek'
  | 'load'
  | 'work'
  | 'cool'
  | 'skate'
  | 'ollie'
  | 'kickflip'
  | 'whirl'
  | 'grind'
  | 'run'
  | 'dance'
  | 'edgePeek'
  | 'edgePull'
  | 'edgeHang'
  | 'edgeJoy'
  | 'edgeHide'

/** Сколько держится кадр (в мс). */
export const FRAME_MS: Record<OgonekState, number> = {
  stand: 180,
  walk: 160,
  wave: 300,
  jump: 200,
  sit: 420,
  sleep: 900,
  joy: 260,
  sad: 600,
  surprise: 600,
  love: 600,
  peek: 420,
  load: 200,
  work: 260,
  cool: 500,
  skate: 150,
  ollie: 115,
  kickflip: 115,
  whirl: 115,
  grind: 115,
  run: 110,
  dance: 220,
  // «Висит на краю» (награда): низ кадра — кромка карточки.
  // Тайминги — по показу, одобренному владельцем 06.12 (показ-край.html).
  edgePeek: 260,
  edgePull: 220,
  edgeHang: 300,
  edgeJoy: 200,
  edgeHide: 200,
}

export interface Frame {
  w: number
  h: number
  paths: { fill: string; d: string }[]
  logo?: { x: number; y: number; w: number; h: number }
}

const cache = new Map<OgonekState, Frame[]>()

function compile(rows: string[], w: number, h: number): Frame {
  const by = new Map<string, string[]>()
  rows.forEach((row, y) => {
    let x = 0
    while (x < row.length) {
      const ch = row[x]!
      const fill = PALETTE[ch]
      if (!fill) {
        x++
        continue
      }
      let e = x
      while (e < row.length && row[e] === ch) e++
      let list = by.get(fill)
      if (!list) {
        list = []
        by.set(fill, list)
      }
      list.push(`M${x} ${y}h${e - x}v1h${x - e}z`)
      x = e
    }
  })
  return { w, h, paths: [...by].map(([fill, d]) => ({ fill, d: d.join('') })) }
}

export function ogonekFrames(state: OgonekState): Frame[] {
  const cached = cache.get(state)
  if (cached) return cached

  // «Прячется» — те же кадры, что «выглядывает», задом наперёд (без повторной компиляции SVG).
  if (state === 'edgeHide') {
    const reversed = [...ogonekFrames('edgePeek')].reverse()
    cache.set(state, reversed)
    return reversed
  }

  const st = ART.states[state] ?? ART.states.stand
  if (!st) return []

  const frames = st.f.map((rows, idx) => {
    const frame = compile(rows, st.w, st.h)
    const box = st.l?.[idx]
    if (box && box.length === 4) {
      frame.logo = { x: box[0]!, y: box[1]!, w: box[2]!, h: box[3]! }
    }
    return frame
  })
  cache.set(state, frames)
  return frames
}

/** Целая клетка под коробку `size` (по высоте свободного Огонька); 0 — коробка меньше, рисовать нечем. */
export function ogonekCell(size: number): number {
  if (OGONEK_H <= 0 || size <= 0) return 0
  return Math.floor(size / OGONEK_H)
}

/** Позы и эмоции Милли → позы Огонька: старые вызовы `<Milli mode>` и `milliEmote()` работают как были. */
const FROM_MILLI = {
  idle: 'stand',
  talk: 'stand',
  think: 'stand',
  happy: 'joy',
  wave: 'wave',
  dance: 'dance',
  hop: 'jump',
  spin: 'jump',
  sleep: 'sleep',
  joy: 'joy',
  starry: 'jump',
  laugh: 'joy',
  proud: 'jump',
  surprise: 'surprise',
  shock: 'surprise',
  ponder: 'stand',
  idea: 'surprise',
  shy: 'love',
  sad: 'sad',
  worry: 'surprise',
  grumpy: 'sad',
  yawn: 'sleep',
  love: 'love',
  fix: 'work',
  search: 'peek',
  save: 'work',
  rewind: 'load',
  paint: 'work',
  disco: 'joy',
  five: 'wave',
  purr: 'love',
  dizzy: 'surprise',
  drag: 'surprise',
  wobble: 'joy',
  flip: 'jump',
  hi: 'wave',
  look: 'peek',
  stretch: 'jump',
  tap: 'joy',
  poke1: 'joy',
  poke2: 'love',
  poke3: 'surprise',
  wake: 'stand',
  wow: 'surprise',
} satisfies Record<string, OgonekState>

export type MilliMode = keyof typeof FROM_MILLI

export function ogonekFromMilli(mode: string | null | undefined): OgonekState {
  if (!mode || !(mode in FROM_MILLI)) return 'stand'
  return FROM_MILLI[mode as MilliMode]
}

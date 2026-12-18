import { memo, useEffect, useState, type CSSProperties } from 'react'
import { liveInterval } from '../../lib/liveInterval'
import { uiClicksEnabled, soundVolume } from '../../lib/sound'
import { reducedMotion } from '../milli/motion/reduced'
import { PxIcon } from '../PxIcon'
import '../../styles/pixel/ogonek.css'
import { FRAME_MS, ogonekCell, ogonekFrames, type OgonekState } from './ogonekArt'
import { surfaceClick } from '../../lib/a11yActions'

export interface OgonekProps {
  state?: OgonekState
  /** Высота коробки в px. Клетка целая по росту свободного Огонька (42 клетки): 42 px → 1, 84 → 2, 126 → 3. Меньше 42 — плоский огонёк-значок. */
  size?: number
  /** Клетка напрямую (1, 2, 3…) — вместо `size`, когда нужен точный масштаб. */
  cell?: number
  className?: string
  style?: CSSProperties
  /** Реплика облачком: до 6 слов, на «ты», печатается по букве. */
  say?: string | null
  /** Облачко справа (по умолчанию) или сверху. */
  sayAt?: 'right' | 'top'
  /** Заходит слева шагом, потом встаёт в `state` (первый вход). */
  enter?: boolean
  onClick?: () => void
}

const ENTER_MS = 1200

/** Подписка на системную настройку «Уменьшить движение». */
function useReducedMotion(): boolean {
  const [still, setStill] = useState(() => reducedMotion())
  useEffect(() => {
    if (typeof window === 'undefined' || !window.matchMedia) return
    const mq = window.matchMedia('(prefers-reduced-motion: reduce)')
    const onChange = () => setStill(mq.matches || reducedMotion())
    mq.addEventListener('change', onChange)
    return () => mq.removeEventListener('change', onChange)
  }, [])
  return still
}

/**
 * Огонёк: кадры позы по кругу.
 * «Уменьшить движение» — первый кадр без смены.
 */
export const Ogonek = memo(function Ogonek({
  state = 'stand',
  size = 68,
  className = '',
  style,
  say,
  sayAt = 'right',
  enter = false,
  onClick,
  cell: cellProp,
}: OgonekProps) {
  const cell = cellProp != null ? Math.max(0, Math.floor(cellProp)) : ogonekCell(size)
  const still = useReducedMotion()
  const [walking, setWalking] = useState(enter && !still)

  useEffect(() => {
    if (!walking) return
    const id = window.setTimeout(() => setWalking(false), ENTER_MS)
    return () => clearTimeout(id)
  }, [walking])

  const pose: OgonekState = walking ? 'walk' : state
  const frames = ogonekFrames(pose)

  // Счётчик принадлежит текущей позе: при смене позы первый рендер сразу показывает кадр 0 без лишнего setState.
  const [tick, setTick] = useState<{ pose: OgonekState; n: number }>({ pose, n: 0 })
  const i = tick.pose === pose ? tick.n : 0

  useEffect(() => {
    if (still || cell < 1 || frames.length < 2) return
    return liveInterval(() => setTick((c) => ({ pose, n: c.pose === pose ? c.n + 1 : 1 })), FRAME_MS[pose])
  }, [pose, still, cell, frames.length])

  const fr = frames.length > 0 ? frames[i % frames.length] : undefined
  const body =
    cell < 1 || !fr ? (
      <PxIcon name="flame" size={size} className="ogk-mini" />
    ) : (
      <svg
        className="ogk-art"
        width={fr.w * cell}
        height={fr.h * cell}
        viewBox={`0 0 ${fr.w} ${fr.h}`}
        shapeRendering="crispEdges"
        aria-hidden
      >
        <g stroke="none">
          {fr.paths.map((p) => (
            <path key={p.fill} fill={p.fill} d={p.d} />
          ))}
        </g>
        {fr.logo ? (
          <>
            <rect x={fr.logo.x} y={fr.logo.y} width={fr.logo.w} height={fr.logo.h} fill="#000000" />
            <image
              className="ogk-chest-logo"
              href="/fabiclient-chest.png"
              x={fr.logo.x}
              y={fr.logo.y}
              width={fr.logo.w}
              height={fr.logo.h}
              preserveAspectRatio="xMidYMid meet"
            />
          </>
        ) : null}
      </svg>
    )

  const clickProps = onClick ? surfaceClick(onClick) : {}
  return (
    <span
      className={'ogk ogk-say-' + sayAt + (walking ? ' ogk-enter' : '') + (className ? ' ' + className : '')}
      style={style}
      data-state={pose}
      {...clickProps}
    >
      {body}
      {say && cell >= 1 && !walking ? <OgonekSay text={say} /> : null}
    </span>
  )
})

/** Сколько букв реплики уже напечатано: по одной за 38 мс, тихий щелчок через букву. */
export function useTyped(text: string): number {
  const still = useReducedMotion()
  const [n, setN] = useState(still || !text ? text.length : 0)

  useEffect(() => {
    if (still || !text) {
      setN(text.length)
      return
    }
    setN(0)
    let k = 0
    const stop = liveInterval(() => {
      k++
      setN(k)
      if (k % 2 === 1 && text[k - 1] !== ' ') tick()
      if (k >= text.length) stop()
    }, 38)
    return stop
  }, [text, still])

  return n
}

/** Облачко реплики: печать по букве, тихий щелчок (только при включённых звуках интерфейса). */
export function OgonekSay({ text, className = '' }: { text: string; className?: string }) {
  const n = useTyped(text)
  return (
    <span className={'ogk-say' + (className ? ' ' + className : '')}>
      <Tail />
      <span className="ogk-bubble" role="status" aria-label={text}>
        <span aria-hidden>
          {text.slice(0, n)}
          <span className="ogk-bubble-rest">{text.slice(n)}</span>
        </span>
      </span>
    </span>
  )
}

/** Хвостик облачка: предкомпилированные пути вместо массива `<rect>` на каждый рендер. */
const TAIL_ROWS = ['...ooo', '..owww', '.owwww', 'owwwww', '.owwww', '..owww', '...ooo']
const TAIL_PATHS = (() => {
  const outline: string[] = []
  const fill: string[] = []
  TAIL_ROWS.forEach((row, y) => {
    for (let x = 0; x < row.length; x++) {
      const c = row[x]
      if (c === 'o') outline.push(`M${x} ${y}h1v1h-1z`)
      else if (c === 'w') fill.push(`M${x} ${y}h1v1h-1z`)
    }
  })
  return { o: outline.join(''), w: fill.join('') }
})()

function Tail() {
  return (
    <svg className="ogk-tail" viewBox="0 0 6 7" shapeRendering="crispEdges" aria-hidden>
      <path d={TAIL_PATHS.o} fill="#1a1a1f" />
      <path d={TAIL_PATHS.w} fill="#fff" />
    </svg>
  )
}

let ctx: AudioContext | null = null
let audioDisabled = false

/** Щелчок печати: 6 мс шума через высокий фильтр, в 10 раз тише кликов интерфейса. */
function tick() {
  if (audioDisabled || !uiClicksEnabled()) return
  try {
    ctx ??= new AudioContext()
    if (ctx.state === 'suspended') {
      void ctx.resume().catch(() => {
        /* браузер ждёт жест пользователя */
      })
      return
    }
    if (ctx.state !== 'running') return
    const len = Math.floor(ctx.sampleRate * 0.006)
    const buf = ctx.createBuffer(1, len, ctx.sampleRate)
    const d = buf.getChannelData(0)
    for (let j = 0; j < len; j++) d[j] = (Math.random() * 2 - 1) * (1 - j / len)
    const src = ctx.createBufferSource()
    src.buffer = buf
    const f = ctx.createBiquadFilter()
    f.type = 'highpass'
    f.frequency.value = 2400
    const g = ctx.createGain()
    g.gain.value = (0.06 * soundVolume()) / 100
    src.connect(f).connect(g).connect(ctx.destination)
    src.start()
  } catch {
    audioDisabled = true
  }
}

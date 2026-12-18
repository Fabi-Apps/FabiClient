import { describe, expect, it } from 'bun:test'
import { MILLI_EMOTIONS, MILLI_ACTS } from '../milli/milliEmotions'
import { FRAME_MS, OGONEK_H, ogonekCell, ogonekFrames, ogonekFromMilli, type OgonekState } from './ogonekArt'

const STATES = Object.keys(FRAME_MS) as OgonekState[]

describe('Огонёк', () => {
  it('у каждой позы есть кадры с рисунком и валидными цветами', () => {
    expect(OGONEK_H).toBeGreaterThan(0)
    for (const s of STATES) {
      const f = ogonekFrames(s)
      // владелец 06.12: анимировано всё — у каждой позы от двух кадров
      expect(f.length, s).toBeGreaterThan(1)
      for (const fr of f) {
        expect(fr.paths.length, s).toBeGreaterThan(0)
        for (const p of fr.paths) {
          expect(p.fill.trim().length, `${s} fill`).toBeGreaterThan(0)
        }
        // «Висит на краю» — только верх тела над кромкой карточки, кадр ниже роста.
        if (!s.startsWith('edge')) {
          expect(fr.h, s).toBeGreaterThanOrEqual(OGONEK_H)
          expect(fr.logo, s).toBeDefined()
          expect(fr.logo!.x, s).toBeGreaterThanOrEqual(0)
          expect(fr.logo!.y, s).toBeGreaterThanOrEqual(0)
          expect(fr.logo!.x + fr.logo!.w, s).toBeLessThanOrEqual(fr.w)
          expect(fr.logo!.y + fr.logo!.h, s).toBeLessThanOrEqual(fr.h)
        }
      }
    }
    // Защита от утечки цвета фона #0a0a0e в обычной стойке.
    for (const fr of ogonekFrames('stand')) {
      expect(fr.paths.some((p) => p.fill === '#0a0a0e')).toBe(false)
    }
  })

  it('edgeHide является точным обратным порядком кадров edgePeek', () => {
    const peek = ogonekFrames('edgePeek')
    const hide = ogonekFrames('edgeHide')
    expect(hide.length).toBe(peek.length)
    expect(hide).toEqual([...peek].reverse())
  })

  it('клетка целая по росту свободного Огонька, меньше роста или <= 0 — 0', () => {
    expect(ogonekCell(0)).toBe(0)
    expect(ogonekCell(-10)).toBe(0)
    expect(ogonekCell(OGONEK_H - 1)).toBe(0)
    expect(ogonekCell(OGONEK_H)).toBe(1)
    expect(ogonekCell(OGONEK_H * 2 + 5)).toBe(2)
    expect(ogonekCell(OGONEK_H * 3)).toBe(3)
  })

  it('каждая поза и эмоция Милли переходит в позу Огонька', () => {
    const modes = ['idle', 'talk', 'think', 'happy', 'wave', 'dance', 'hop', 'spin', 'sleep', ...MILLI_EMOTIONS, ...MILLI_ACTS]
    for (const m of modes) expect(STATES, m).toContain(ogonekFromMilli(m))
    expect(ogonekFromMilli('fix')).toBe('work')
    expect(ogonekFromMilli('sad')).toBe('sad')
    expect(ogonekFromMilli('неизвестно')).toBe('stand')
  })
})

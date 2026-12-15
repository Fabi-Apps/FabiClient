import { RECS_UID_KEY, dayIndex, hashStr } from '../../lib/recsMix'

export type PromoSlide = 'abonent' | 'anarchy' | 'arcania' | 'prisonrpg' | 'host'

export const PROMO_ORDER: PromoSlide[] = ['arcania', 'anarchy']
export const PROMO_ROTATE_MS = 7_000

export { ARCANIA_SLUG } from '../../lib/arcaniaRelease'

export function promoSlides(ready: { arcania: boolean; host?: boolean }): PromoSlide[] {
  const release: PromoSlide[] = [...(ready.host ? (['host'] as const) : [])]
  const order = PROMO_ORDER.filter((s) => (s === 'arcania' ? ready.arcania : true))
  return release.concat(order)
}

export function promoStart(count: number, day: number, salt: number): number {
  if (count <= 0 || !Number.isFinite(day) || !Number.isFinite(salt)) return 0
  return (((Math.floor(day) + Math.floor(salt)) % count) + count) % count
}

export function promoAt(slides: PromoSlide[], start: number, step: number): PromoSlide | null {
  if (!slides.length) return null
  const n = slides.length
  const i = (((Math.floor(start) + Math.floor(Number.isFinite(step) ? step : 0)) % n) + n) % n
  return slides[i] ?? null
}

let seed: { day: number; salt: number } | null = null

export function promoSeed(): { day: number; salt: number } {
  if (seed) return seed
  let uid = 'anon'
  try {
    uid = localStorage.getItem(RECS_UID_KEY) || 'anon'
  } catch {}
  seed = { day: dayIndex(), salt: hashStr(uid) }
  return seed
}

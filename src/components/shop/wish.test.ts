import { describe, expect, test } from 'bun:test'
import { shopCards } from './wish'
import type { ShopDay } from '../../lib/rubies'

describe('shopCards', () => {
  test('витрина дня и ночного рынка — без категорий featured/deal/forYou', () => {
    const card = { item: { code: 'A' } } as never
    const night = { item: { code: 'B' } } as never
    const day = {
      day: { items: [card], refreshAt: '' },
      nightMarket: { endsAt: '', cards: [night] },
    } as unknown as ShopDay
    expect(shopCards(day).map(([, s]) => s)).toEqual(['day', 'night'])
  })
})

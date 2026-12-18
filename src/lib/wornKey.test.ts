import { describe, expect, test } from 'bun:test'
import { wornPlayerKey } from './wornKey'

describe('wornPlayerKey', () => {
  test('offline player keeps the same key across different local account ids', () => {
    const first = wornPlayerKey({ kind: 'offline', nick: 'Fabian767689', id: 'acc-1' })
    const again = wornPlayerKey({ kind: 'offline', nick: 'fabian767689', id: 'acc-2' })
    expect(first).toBe('offline:fabian767689')
    expect(again).toBe(first)
  })

  test('microsoft player with a uuid uses the normalized uuid', () => {
    expect(
      wornPlayerKey({
        kind: 'microsoft',
        nick: 'Fabian767689',
        uuid: '12345678-1234-1234-1234-1234567890AB',
      }),
    ).toBe('uuid:123456781234123412341234567890ab')
  })

  test('microsoft player without a uuid falls back to kind and nick', () => {
    expect(wornPlayerKey({ kind: 'microsoft', nick: 'Fabian767689' })).toBe('microsoft:fabian767689')
  })

  test('nick is sanitized for the storage key', () => {
    expect(wornPlayerKey({ kind: 'offline', nick: ' My Nick ' })).toBe('offline:my-nick')
  })

  test('non-ascii nick falls back to the local id when there is no uuid', () => {
    expect(wornPlayerKey({ kind: 'millida', nick: 'Вася', id: 'Acc_42' })).toBe('id:acc_42')
  })

  test('empty account has no key', () => {
    expect(wornPlayerKey(null)).toBe('')
    expect(wornPlayerKey({})).toBe('')
    expect(wornPlayerKey({ kind: 'offline', nick: '!!' })).toBe('')
  })
})

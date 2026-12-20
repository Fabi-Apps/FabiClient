import { describe, expect, it } from 'bun:test'
import { readFileSync } from 'node:fs'

const source = (path: string) => readFileSync(new URL(path, import.meta.url), 'utf8')

const HOST = '<ChestOpenHost />'

describe('chest opening window', () => {
  it('the host rides the chest tile the lobby button lives in', () => {
    const tile = source('../daily/DailyChest.tsx')
    expect(
      tile.indexOf('<DailyPassModal'),
      'the tile that claims the chest must also mount the pass modal, which hosts the opening window',
    ).toBeGreaterThan(-1)
    const pass = source('./DailyPassModal.tsx')
    expect(
      pass.indexOf(HOST),
      'without a mounted host «Открыть сундук» claims the chest and shows nothing',
    ).toBeGreaterThan(-1)
  })

  it('the lobby button claims through the shared store, whose backend is a stub now', () => {
    const lobby = source('../lobby/PlayChest.tsx')
    const store = source('../../state/playChests.ts')
    expect(lobby, 'the lobby button must claim through the shared store').toContain('usePlayChests.getState().claim()')
    expect(store, 'the Fabi chest backend is removed: claim is a no-op stub, nothing lands in «Мои сундуки»').toContain('claim: async () => {}')
  })

  it('only the last mounted host draws, so the pass and the app never show two windows', () => {
    const host = source('./ChestOpen.tsx')
    expect(host, 'two hosts drawing the same queue would stack two opening windows in the shop').toContain(
      'const chest = last === me ? queue[0] : undefined',
    )
  })
})

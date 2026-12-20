import { expect, mock, test } from 'bun:test'

// La serie de días dependía de la cuenta Fabi/Millida (`/rubies/daily/active`)
// y esa cuenta se retiró: `initStreakActivity` es un stub sin temporizadores ni
// peticiones. Estos tests fijan ese contrato para que no vuelva a hablar al API.

const calls: number[] = []

mock.module('./api', () => ({
  api: () => {
    calls.push(Date.now())
    return Promise.resolve({})
  },
  hasMillidaAccount: () => true,
}))
mock.module('../state/daily', () => ({ useDaily: { getState: () => ({ load: async () => {} }) } }))
mock.module('../state/game', () => ({
  useGame: { getState: () => ({ list: [] }), subscribe: () => () => {} },
}))

const { STREAK_RETRY_BASE_MS, STREAK_RETRY_CAP_MS, initStreakActivity } = await import('./streakActivity')

test('initStreakActivity no habla con el API y devuelve un desmontaje inerte', async () => {
  const stop = initStreakActivity()
  await new Promise((r) => setTimeout(r, 10))
  expect(typeof stop, 'el desmontaje debe seguir existiendo para los que lo guardan').toBe('function')
  expect(stop(), 'desmontar dos veces no debe lanzar').toBeUndefined()
  expect(calls, 'los informes /rubies/daily/active se retiraron con la cuenta Fabi: cero peticiones').toHaveLength(0)
})

test('las constantes de reintentos siguen exportadas por compatibilidad', () => {
  expect(STREAK_RETRY_CAP_MS).toBeGreaterThan(STREAK_RETRY_BASE_MS)
})

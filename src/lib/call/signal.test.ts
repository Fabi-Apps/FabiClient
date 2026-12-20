import { expect, mock, test } from 'bun:test'

// El backend Fabi de llamadas se eliminó: el pump de señales ya no hace peticiones.
// Estos tests fijan el contrato del stub: cero tráfico al servidor, cero fugas.
const store = new Map<string, string>()
Object.defineProperty(globalThis, 'localStorage', {
  value: {
    getItem: (k: string) => store.get(k) ?? null,
    setItem: (k: string, v: string) => void store.set(k, v),
    removeItem: (k: string) => void store.delete(k),
  },
  configurable: true,
})

let live = false
const dataHandlers = new Set<(data: unknown) => void>()
const liveHandlers = new Set<(live: boolean) => void>()
const catchUpHandlers = new Set<() => void>()
let asked = 0

mock.module('../api', () => ({
  hasMillidaAccount: () => true,
  api: (path: string) => {
    asked++
    return Promise.resolve({ cursor: 0, events: [] })
  },
}))

mock.module('../realtime', () => ({
  isRealtimeLive: () => live,
  onRealtimeData: (_topic: string, h: (data: unknown) => void) => {
    dataHandlers.add(h)
    return () => void dataHandlers.delete(h)
  },
  onRealtimeLiveChange: (h: (live: boolean) => void) => {
    liveHandlers.add(h)
    return () => void liveHandlers.delete(h)
  },
  onRealtimeCatchUp: (h: () => void) => {
    catchUpHandlers.add(h)
    return () => void catchUpHandlers.delete(h)
  },
}))

const { startSignalPump, sendSignal, newCallId } = await import('./signal')

const flush = async () => {
  for (let i = 0; i < 5; i++) await new Promise((r) => setTimeout(r, 0))
}

test('the signaling pump is a stub: no mailbox request in any socket state', async () => {
  live = true
  const up = startSignalPump(() => {})
  await flush()
  up.stop()

  live = false
  const down = startSignalPump(() => {})
  await flush()
  down.stop()

  // Eventos del socket y reconexiones no despiertan nada: el backend ya no existe.
  dataHandlers.forEach((h) => h({ t: 'calls', e: { seq: 1, callId: 'c', from: 'u', kind: 'ring', ts: 1, data: {} } }))
  catchUpHandlers.forEach((h) => h())
  liveHandlers.forEach((h) => h(true))
  await flush()
  expect(asked, 'the removed Fabi call backend must not receive a single mailbox request').toBe(0)
})

test('sendSignal resolves without touching the removed Fabi call backend', async () => {
  await expect(sendSignal('c1', 'u1', 'ring', { seconds: 2 })).resolves.toBeUndefined()
  expect(asked, 'signals were part of the removed Fabi account backend: no request goes out').toBe(0)
})

test('newCallId keeps its shape: 24 hex characters, fresh on every call', () => {
  const a = newCallId()
  const b = newCallId()
  expect(a).toMatch(/^[0-9a-f]{24}$/)
  expect(b).toMatch(/^[0-9a-f]{24}$/)
  expect(a, 'two calls in the same tick must never share an id').not.toBe(b)
})

import { expect, mock, test } from 'bun:test'

/*
 * QA: el chat Milli dependía de la cuenta Fabi/Millida y esa cuenta se retiró.
 * El contrato nuevo: `sendMilli` nunca habla con el servidor — deja el error 401
 * y el texto listo para reintentar si el backend vuelve; `cancelMilli` no llama
 * al servidor y `retryMilli` vuelve a dejar el mismo error sin petición.
 */

const realApi = await import('../lib/api')
mock.module('../lib/api', () => ({ ...realApi, hasMillidaAccount: () => true }))

let sends = 0
let cancels = 0
const realMilli = await import('../lib/milli')
mock.module('../lib/milli', () => ({
  ...realMilli,
  milliSend: () => {
    sends++
    return new Promise(() => {})
  },
  milliCancel: async () => {
    cancels++
    return { ok: true, cancelled: 'running' }
  },
  milliProgress: () => new Promise(() => {}),
  milliStatus: async () => null,
}))

const { useMilli, sendMilli, cancelMilli, retryMilli } = await import('./milli')

const flush = async () => {
  for (let i = 0; i < 5; i++) await new Promise((r) => setTimeout(r, 0))
}

test('sendMilli no habla con el servidor: deja el error 401 y el texto para reintentar', async () => {
  useMilli.setState({ sessionId: 'ms_qa', messages: [], pending: false, error: null, failedText: '', failedAction: null })
  const turn = sendMilli('хоррор на 250 модов')
  await flush()
  await turn
  const st = useMilli.getState()
  expect(st.pending, 'sin servidor no hay turno en curso').toBe(false)
  expect(st.failedText, 'el mensaje queda guardado para un reintento manual').toBe('хоррор на 250 модов')
  expect(st.error, 'el error explica que la sesión Fabi ya no existe').not.toBeNull()
  expect(sends, 'el backend Fabi de Milli se retiró: cero peticiones').toBe(0)
})

test('«Стоп» sin turno en curso no llama al servidor y no restaura nada', async () => {
  useMilli.setState({ sessionId: 'ms_qa', messages: [], pending: false, error: null, failedText: '', failedAction: null, restore: { text: '', seq: 3 } })
  cancelMilli()
  await Bun.sleep(5)
  expect(cancels, 'la cancelación servida por el backend Fabi se retiró junto con el chat').toBe(0)
  const st = useMilli.getState()
  expect(st.pending).toBe(false)
  expect(st.restore.seq, 'sin turno no hay texto que devolver al campo').toBe(3)
})

test('retryMilli repite el intento sin servidor: mismo error, cero peticiones', async () => {
  useMilli.setState({ sessionId: 'ms_qa', messages: [], pending: false, error: null, failedText: '', failedAction: null })
  await sendMilli('техно')
  const st = useMilli.getState()
  expect(st.error).not.toBeNull()
  retryMilli()
  await flush()
  const after = useMilli.getState()
  expect(after.error, 'el reintento vuelve a caer en el mismo error: no hay backend').not.toBeNull()
  expect(after.failedText, 'el texto sigue disponible para cuando el backend vuelva').toBe('техно')
  expect(sends, 'ni el envío ni el reintento llegan al servidor retirado').toBe(0)
})

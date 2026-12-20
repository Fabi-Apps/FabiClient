import { expect, mock, test } from 'bun:test'

/*
 * QA: el reenvío de acciones («Aceptar») dependía del backend Fabi de Milli,
 * que se retiró. El contrato nuevo: `sendMilli` guarda la acción junto al texto
 * y ambos quedan listos para reintento manual, pero ninguna petición sale al
 * servidor; `retryMilli` vuelve al mismo error sin hablar con nadie.
 */

const realApi = await import('../lib/api')
mock.module('../lib/api', () => ({ ...realApi, hasMillidaAccount: () => true }))

let sends = 0
const realMilli = await import('../lib/milli')
mock.module('../lib/milli', () => ({
  ...realMilli,
  milliSend: async () => {
    sends++
    return { sessionId: 'ms_qa', user: null, reply: null }
  },
  milliProgress: () => new Promise(() => {}),
  milliStatus: async () => null,
  milliPc: async () => null,
}))

const { useMilli, sendMilli, retryMilli } = await import('./milli')

const flush = async () => {
  for (let i = 0; i < 5; i++) await new Promise((r) => setTimeout(r, 0))
}

test('un «Aceptar» fallido conserva la acción y el texto, y no llega al servidor', async () => {
  useMilli.setState({ sessionId: 'ms_qa', messages: [], pending: false, error: null, failedText: '', failedAction: null })
  await sendMilli('Accept', { action: 'accept' })
  const st = useMilli.getState()
  expect(st.failedAction, 'la acción queda guardada para el reintento manual').toBe('accept')
  expect(st.failedText, 'el texto del turno queda guardado junto a la acción').toBe('Accept')
  expect(st.error, 'el fallo se explica: la sesión Fabi ya no existe').not.toBeNull()
  expect(sends, 'el backend Fabi se retiró: cero peticiones').toBe(0)
})

test('retryMilli repite sin servidor: la acción sobrevive y cero peticiones', async () => {
  useMilli.setState({ sessionId: 'ms_qa', messages: [], pending: false, error: null, failedText: '', failedAction: null })
  await sendMilli('Accept', { action: 'accept' })
  retryMilli()
  await flush()
  const after = useMilli.getState()
  expect(after.error, 'el reintento cae en el mismo error: no hay backend al que llamar').not.toBeNull()
  expect(after.failedAction, 'la acción sigue lista para cuando el backend vuelva').toBe('accept')
  expect(sends, 'ni el turno ni el reintento llegan al servidor retirado').toBe(0)
})

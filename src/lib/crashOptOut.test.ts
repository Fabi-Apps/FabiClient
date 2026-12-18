import { beforeEach, describe, expect, mock, test } from 'bun:test'

// Отчёты об ошибках и паниках ядра очищаются от имени пользователя в путях.
const posted: Array<{ path: string; body: any }> = []
let crashes: Array<{ file: string; message: string; details: string }> = []
let cleared = 0

mock.module('./api', () => ({
  api: async (path: string, init: { body: string }) => {
    posted.push({ path, body: JSON.parse(init.body) })
    return {}
  },
}))
mock.module('../ipc/tauri', () => ({ hasTauri: () => true }))
mock.module('../ipc/commands', () => ({
  appVersion: async () => '1.0.0',
  readCrashes: async () => crashes,
  clearCrashes: async () => void (cleared += 1),
  onCoreFailure: () => {},
  defaultJava: async () => null,
  deviceSpecs: async () => null,
  listJavaRuntimes: async () => [],
  loadProfileSettings: async () => null,
  testJava: async () => '',
  tuneProfile: async () => null,
  autoTuneGlobal: async () => true,
}))

const { reportError, flushNativeCrashes } = await import('./crash')

describe('отчёты об ошибках и очистка путей', () => {
  beforeEach(() => {
    posted.length = 0
    crashes = [{ file: 'panic-1.txt', message: 'boom', details: 'at C:\\Users\\Иван\\AppData\\x.rs' }]
    cleared = 0
  })

  test('уходит отчёт без имени пользователя в путях и паники ядра очищаются', async () => {
    await reportError('window', new Error('fail in /Users/ivan/secret'))
    await flushNativeCrashes()
    expect(posted.length).toBe(2)
    expect(cleared).toBe(1)
    const text = JSON.stringify(posted)
    expect(text).not.toContain('ivan')
    expect(text).not.toContain('Иван')
  })
})

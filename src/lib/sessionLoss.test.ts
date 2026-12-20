import { beforeEach, describe, expect, mock, test } from 'bun:test'

const store = new Map<string, string>()
Object.defineProperty(globalThis, 'localStorage', {
  value: {
    getItem: (k: string) => (store.has(k) ? store.get(k)! : null),
    setItem: (k: string, v: string) => void store.set(k, String(v)),
    removeItem: (k: string) => void store.delete(k),
  },
  configurable: true,
})

// Ядро: проверка сессии и выход — подменяем, чтобы видеть, что лаунчер у него просит.
let statusFails = false
let logouts = 0
let logoutFails = false
let statusCalls = 0
const realTauri = await import('../ipc/tauri')
const realCommands = await import('../ipc/commands')
mock.module('../ipc/tauri', () => ({ ...realTauri, hasTauri: () => true }))
mock.module('../ipc/commands', () => ({
  ...realCommands,
  sessionStatus: async () => {
    statusCalls++
    if (statusFails) throw new Error('ipc timeout')
    return { millida: true, accounts: {} }
  },
  millidaLogout: async () => {
    logouts++
    if (logoutFails) throw new Error('vault busy')
  },
  msSessionForget: async () => {},
}))

const { refreshSessionState, hasMillidaSession } = await import('./secure')
const { isUnauthorized } = await import('./api')
const { showLogin, signOut, noAccountReason } = await import('./session')
const { restoreAccounts, useAccounts } = await import('../state/accounts')
const { useUi } = await import('../state/ui')

describe('session loss', () => {
  beforeEach(() => {
    statusFails = false
    logouts = 0
    logoutFails = false
    statusCalls = 0
    useAccounts.setState({ list: [{ id: 'm1', nick: 'Steve', kind: 'millida' } as never], active: 'm1' })
  })

  test('only the exact "unauthorized" from the core ends the sign-in', () => {
    expect(isUnauthorized('unauthorized')).toBe(true)
    expect(isUnauthorized(new Error('unauthorized'))).toBe(true)
    expect(isUnauthorized('http 403: Unauthorized region')).toBe(false)
    expect(isUnauthorized('http 502: upstream unauthorized')).toBe(false)
  })

  test('a core that does not answer is "unknown", not "signed out"', async () => {
    expect(await refreshSessionState()).toBe('ok')
    expect(hasMillidaSession()).toBe(true)
    statusFails = true
    expect(await refreshSessionState(1)).toBe('failed')
    expect(hasMillidaSession()).toBe(true)
  })

  test('the sign-in screen erases nothing: no core logout, the account row stays', () => {
    showLogin('expired')
    expect(useUi.getState().logged).toBe(false)
    expect(logouts).toBe(0)
    expect(useAccounts.getState().list.map((a) => a.id)).toEqual(['m1'])
  })

  test('signing out on purpose drops the core session; the launcher never rewrites account rows', async () => {
    signOut()
    await Promise.resolve()
    expect(logouts).toBe(1)
    expect(useAccounts.getState().list.map((a) => a.id), 'row cleanup happens on save (legacy Fabi rows are dropped), not on sign-out').toEqual(['m1'])
  })

  test('a sign-out the core refused asks the core again, because the core finishes it on a session check', async () => {
    logoutFails = true
    signOut()
    await new Promise((r) => setTimeout(r, 0))
    expect(logouts).toBe(1)
    expect(statusCalls, 'the refused logout schedules the recheck, which asks the core once').toBe(1)
    expect(useAccounts.getState().list.map((a) => a.id), 'the launcher does not rewrite rows on sign-out anymore').toEqual(['m1'])
  })

  test('the disk copy of the account list carries no avatar, it would not fit the core limit', () => {
    useAccounts.getState().save([{ id: 'o1', nick: 'Steve', kind: 'offline', uuid: 'u1', avatar: 'data:image/png;base64,AAAA', avatarFrom: 'cpu:skin' } as never])
    const copy = JSON.parse(store.get('m-accounts-backup') ?? '[]')
    expect(copy).toEqual([{ id: 'o1', nick: 'Steve', kind: 'offline', uuid: 'u1' }])
  })

  test('a wiped webview account list comes back from the disk copy, and only when it is gone', () => {
    useAccounts.getState().save([{ id: 'o1', nick: 'Steve', kind: 'offline' } as never])
    store.delete('m-accounts')
    useAccounts.setState({ list: [], active: '' })
    expect(restoreAccounts()).toBe(true)
    expect(useAccounts.getState().list.map((a) => a.id)).toEqual(['o1'])
    expect(restoreAccounts()).toBe(false)
  })

  test('a fresh install is not counted as a lost session, a returning player is', () => {
    expect(noAccountReason(false)).toBe('fresh')
    expect(noAccountReason(true)).toBe('start-no-account')
    // «fresh» открывает вход так же, как кнопка, и ничего не стирает
    useUi.setState({ logged: true } as never)
    showLogin('fresh')
    expect(useUi.getState().logged).toBe(false)
    expect(logouts).toBe(0)
  })
})

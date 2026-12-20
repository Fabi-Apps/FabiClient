import { beforeEach, describe, expect, it, mock } from 'bun:test'

const store = new Map<string, string>()
Object.defineProperty(globalThis, 'localStorage', {
  value: {
    getItem: (key: string) => store.get(key) ?? null,
    setItem: (key: string, value: string) => void store.set(key, value),
    removeItem: (key: string) => void store.delete(key),
  },
  configurable: true,
})

const events: CustomEvent[] = []
Object.defineProperty(globalThis, 'window', {
  value: {
    dispatchEvent: (ev: Event) => {
      events.push(ev as CustomEvent)
      return true
    },
  },
  configurable: true,
})

const disk = new Map<string, unknown>()
let diskSaves: Array<{ key: string; list: unknown }> = []
let remotePullResult: { found: boolean; outfits: unknown[] | null } = { found: false, outfits: null }
let remotePullHook: (() => Promise<void>) | null = null
let remoteSyncResult = true
let remoteSyncCalls: Array<{ accountId: string; list: unknown }> = []

mock.module('../ipc/tauri', () => ({
  hasTauri: () => true,
}))

mock.module('../ipc/commands', () => ({
  loadOutfitsCore: async (accountId: string) => (disk.has(accountId) ? disk.get(accountId) : null),
  saveOutfitsCore: async (accountId: string, outfits: unknown) => {
    diskSaves.push({ key: accountId, list: outfits })
    disk.set(accountId, outfits)
  },
}))

mock.module('../lib/gameProfile', () => ({
  pullOutfitsFromStore: async () => {
    if (remotePullHook) await remotePullHook()
    return remotePullResult
  },
  syncOutfitsToStore: async (accountId: string, outfits: unknown) => {
    remoteSyncCalls.push({ accountId, list: outfits })
    return remoteSyncResult
  },
}))

const { addOutfit, flushOutfits, hydrateOutfits, loadOutfits, saveOutfits } = await import('./outfits')

const sampleLook = (url = 'https://cdn.example/skin.png') => ({
  skin: { url, slim: false },
  cape: 'none',
  cosmetics: [{ id: 'HAT', slot: 'HEAD' }],
})

describe('outfits durable persistence', () => {
  beforeEach(() => {
    store.clear()
    disk.clear()
    events.length = 0
    diskSaves = []
    remoteSyncCalls = []
    remotePullResult = { found: false, outfits: null }
    remotePullHook = null
    remoteSyncResult = true
  })

  it('restores looks from disk when localStorage was cleared and notifies onDisk', async () => {
    const saved = addOutfit([], sampleLook(), 'disk-1')
    disk.set('acc-restore', saved)

    const diskHits: unknown[] = []
    const result = await hydrateOutfits('acc-restore', { onDisk: (list) => diskHits.push(list) })
    await flushOutfits()

    expect(result?.map((o) => o.id)).toEqual(['disk-1'])
    expect(loadOutfits('acc-restore').map((o) => o.id)).toEqual(['disk-1'])
    expect(diskHits).toHaveLength(1)
    expect(events.some((e) => e.type === 'm-outfits-changed')).toBe(true)
  })

  it('migrates legacy localStorage looks to disk when no disk record exists yet', async () => {
    const legacy = addOutfit([], sampleLook(), 'legacy-1')
    store.set('m-outfits:acc-legacy', JSON.stringify(legacy))

    const result = await hydrateOutfits('acc-legacy')
    await flushOutfits()

    expect(result?.map((o) => o.id)).toEqual(['legacy-1'])
    expect(disk.get('acc-legacy')).toEqual(legacy)
    expect(diskSaves).toHaveLength(1)
  })

  it('adopts remote looks on fresh account and persists them to localStorage and disk', async () => {
    const remote = addOutfit([], sampleLook('https://cdn.example/remote.png'), 'remote-1')
    remotePullResult = { found: true, outfits: remote }

    const result = await hydrateOutfits('acc-fresh')
    await flushOutfits()

    expect(result?.map((o) => o.id)).toEqual(['remote-1'])
    expect(loadOutfits('acc-fresh').map((o) => o.id)).toEqual(['remote-1'])
    expect((disk.get('acc-fresh') as Array<{ id: string }>).map((o) => o.id)).toEqual(['remote-1'])
  })

  it('does not resurrect deleted looks when unsynced local state is empty', async () => {
    const staleRemote = addOutfit([], sampleLook(), 'old-1')
    remotePullResult = { found: true, outfits: staleRemote }
    remoteSyncResult = false

    saveOutfits('acc-del', [])
    await flushOutfits()
    await new Promise((r) => setTimeout(r, 10))
    expect(store.get('m-outfits-dirty:acc-del')).toBe('1')

    const result = await hydrateOutfits('acc-del')
    await flushOutfits()
    await new Promise((r) => setTimeout(r, 10))

    expect(result).toEqual([])
    expect(loadOutfits('acc-del')).toEqual([])
    expect(disk.get('acc-del')).toEqual([])
    expect(remoteSyncCalls.length).toBeGreaterThanOrEqual(2)
  })

  it('clears dirty flag once remote sync succeeds', async () => {
    remoteSyncResult = true
    saveOutfits('acc-sync', addOutfit([], sampleLook(), 's-1'))
    await flushOutfits()
    await new Promise((r) => setTimeout(r, 10))

    expect(store.get('m-outfits-dirty:acc-sync')).toBeUndefined()
    expect((disk.get('acc-sync') as Array<{ id: string }>).map((o) => o.id)).toEqual(['s-1'])
  })

  it('ignores stale hydrate result if user saved a look while remote pull was in flight', async () => {
    const staleRemote = addOutfit([], sampleLook('https://cdn.example/old.png'), 'old-1')
    remotePullResult = { found: true, outfits: staleRemote }

    let releasePull!: () => void
    remotePullHook = () => new Promise<void>((resolve) => {
      releasePull = resolve
    })

    const hydrating = hydrateOutfits('acc-race')
    await new Promise((r) => setTimeout(r, 10))

    const newer = addOutfit([], sampleLook('https://cdn.example/new.png'), 'new-1')
    saveOutfits('acc-race', newer)
    releasePull()

    const result = await hydrating
    await flushOutfits()

    expect(result).toBeNull()
    expect(loadOutfits('acc-race').map((o) => o.id)).toEqual(['new-1'])
    expect((disk.get('acc-race') as Array<{ id: string }>).map((o) => o.id)).toEqual(['new-1'])
  })
})

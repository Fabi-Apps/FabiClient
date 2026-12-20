import { beforeEach, describe, expect, it } from 'bun:test'
import {
  addOutfit,
  loadOutfits,
  nextOutfitName,
  OUTFITS_LIMIT,
  parseOutfits,
  removeOutfit,
  renameOutfit,
  resolveOutfitSkinUrl,
  sameLook,
  sanitizeOutfitsForRemote,
  saveOutfits,
  splitWearable,
  type Look,
} from './outfits'

const store = new Map<string, string>()
Object.defineProperty(globalThis, 'localStorage', {
  value: {
    getItem: (key: string) => store.get(key) ?? null,
    setItem: (key: string, value: string) => void store.set(key, value),
    removeItem: (key: string) => void store.delete(key),
  },
  configurable: true,
})

const look = (over: Partial<Look> = {}): Look => ({
  skin: { url: 'https://x/skin.png', slim: false, wardrobeId: 'w-1' },
  cape: 'none',
  cosmetics: [{ id: 'HAT', slot: 'HEAD', variant: 'red' }],
  ...over,
})

describe('образы', () => {
  beforeEach(() => store.clear())

  it('новый образ получает имя «Образ N» и копию набора', () => {
    const cur = look()
    const list = addOutfit([], cur, 'a')
    expect(list).toHaveLength(1)
    expect(list[0].name).toBe('Образ 1')
    cur.cosmetics.push({ id: 'WINGS', slot: 'BACK' })
    expect(list[0].cosmetics).toHaveLength(1)
    expect(addOutfit(list, look(), 'b')[1].name).toBe('Образ 2')
  })

  it('номер берётся свободный: после удаления второго не будет двух «Образ 3»', () => {
    let list = addOutfit(addOutfit(addOutfit([], look(), 'a'), look(), 'b'), look(), 'c')
    list = removeOutfit(list, 'b')
    expect(nextOutfitName(list)).toBe('Образ 2')
  })

  it('на лимите новый образ не добавляется', () => {
    let list = addOutfit([], look(), 'x0')
    for (let i = 1; i < OUTFITS_LIMIT + 3; i++) list = addOutfit(list, look(), 'x' + i)
    expect(list).toHaveLength(OUTFITS_LIMIT)
  })

  it('переименование чистит пробелы, пустое имя не принимается', () => {
    const list = addOutfit([], look(), 'a')
    expect(renameOutfit(list, 'a', '  Для   PvP ')[0].name).toBe('Для PvP')
    expect(renameOutfit(list, 'a', '   ')[0].name).toBe('Образ 1')
    expect(renameOutfit(list, 'a', 'я'.repeat(60))[0].name.length).toBe(24)
  })

  it('образы у каждого аккаунта свои и переживают перезапуск', () => {
    saveOutfits('acc-1', addOutfit([], look(), 'a'))
    expect(loadOutfits('acc-1').map((o) => o.id)).toEqual(['a'])
    expect(loadOutfits('acc-2')).toEqual([])
  })

  it('битая запись в памяти не роняет экран', () => {
    store.set('m-outfits:acc-1', '{сломано')
    expect(loadOutfits('acc-1')).toEqual([])
    expect(parseOutfits([null, { id: 1 }, { id: 'a', name: 'А', skin: { url: '' } }])).toEqual([])
    const ok = parseOutfits([{ id: 'a', name: 'А', skin: { url: 'u' }, cosmetics: [{ id: 1 }, { id: 'H', slot: 'HEAD' }] }])
    expect(ok[0].cape).toBe('none')
    expect(ok[0].cosmetics).toEqual([{ id: 'H', slot: 'HEAD', variant: undefined }])
  })

  it('активный образ узнаётся при любом порядке косметики', () => {
    const a = look({ cosmetics: [{ id: 'HAT', slot: 'HEAD' }, { id: 'WINGS', slot: 'BACK' }] })
    const b = look({ cosmetics: [{ id: 'WINGS', slot: 'BACK' }, { id: 'HAT', slot: 'HEAD' }] })
    expect(sameLook(a, b)).toBe(true)
    expect(sameLook(a, { ...b, cape: 'cat:1' })).toBe(false)
    expect(sameLook(a, { ...b, skin: { ...b.skin, slim: true } })).toBe(false)
  })

  it('закрытая косметика отделяется от той, что можно надеть', () => {
    const { wear, skipped } = splitWearable(
      [
        { id: 'FREE', slot: 'HEAD' },
        { id: 'PAID', slot: 'BACK' },
      ],
      (id) => id === 'FREE',
    )
    expect(wear.map((c) => c.id)).toEqual(['FREE'])
    expect(skipped.map((c) => c.id)).toEqual(['PAID'])
  })

  it('при отправке в облако отбрасываются временные blob-ссылки', () => {
    const list = [
      ...addOutfit([], look({ skin: { url: 'blob:http://localhost/123', slim: false } }), 'blob-1'),
      ...addOutfit([], look({ skin: { url: 'https://cdn.example/s.png', slim: true } }), 'ok-1'),
      ...addOutfit([], look({ skin: { url: 'data:image/png;base64,AAAA', slim: false } }), 'ok-2'),
    ]
    const clean = sanitizeOutfitsForRemote(list)
    expect(clean.map((o) => o.id)).toEqual(['ok-1', 'ok-2'])
  })

  it('сохраняет локальный скин по myFile и подставляет его данные с диска', () => {
    const parsed = parseOutfits([
      {
        id: 'local-1',
        name: 'Mira 1',
        skin: { url: '', slim: true, myFile: 'custom-1234.png' },
        cape: 'none',
        cosmetics: [{ id: 'HAT', slot: 'HEAD' }],
      },
    ])
    expect(parsed).toHaveLength(1)
    expect(parsed[0].skin.myFile).toBe('custom-1234.png')
    expect(resolveOutfitSkinUrl(parsed[0], (f) => (f === 'custom-1234.png' ? 'data:image/png;base64,DISK' : undefined))).toBe(
      'data:image/png;base64,DISK',
    )
    expect(resolveOutfitSkinUrl(parsed[0], () => undefined)).toBe('')
  })

  it('sameLook узнаёт образ по myFile или wardrobeId при разном формате url', () => {
    const saved = look({ skin: { url: 'blob:http://localhost/old', slim: false, myFile: 'hero.png' } })
    const current = look({ skin: { url: 'data:image/png;base64,NEW', slim: false, myFile: 'hero.png' } })
    expect(sameLook(saved, current)).toBe(true)
    expect(sameLook(saved, { ...current, skin: { ...current.skin, slim: true } })).toBe(false)

    const wSaved = look({ skin: { url: 'https://cdn.a/1.png', slim: true, wardrobeId: 'w-9' } })
    const wCurrent = look({ skin: { url: 'https://cdn.b/1.png?v=2', slim: true, wardrobeId: 'w-9' } })
    expect(sameLook(wSaved, wCurrent)).toBe(true)
  })
})

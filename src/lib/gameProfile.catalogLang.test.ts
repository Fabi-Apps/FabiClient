import { describe, expect, it, mock } from 'bun:test'

let locale = 'en'
const asked: string[] = []
const stored: string[] = []

mock.module('../state/accounts', () => ({
  getAccount: () => null,
  lookOwner: () => '',
  // gameProfile importa el store completo: stub mínimo sin estado real.
  useAccounts: { getState: () => ({ list: [], active: '' }), setState: () => {}, subscribe: () => () => {} },
}))
// El grafo de gameProfile (api → money/demo → format…) usa casi todos los exports de
// i18n: el mock los cubre todos con valores inertes y solo getLocale es variable.
const i18nMock = {
  useI18n: { getState: () => ({ locale }), setState: () => {}, subscribe: () => () => {} },
  setLocale: async () => {},
  hasChosenLocale: () => false,
  syncLocaleFromPrefs: () => {},
  i18nReady: async () => {},
  getLocale: () => locale,
  getMarket: () => 'global',
  useMarket: () => 'global',
  useMarketOffers: () => false,
  t: (key: string) => key,
  tx: () => '',
  useLocale: () => locale,
  useT: () => (key: string) => key,
  intlTag: () => 'en',
  formatNumber: (value: number) => String(value),
  formatFixed: (value: number) => String(value),
  formatDate: () => '',
  formatRelative: () => '',
  pluralForm: (_n: number, one: string) => one,
}
mock.module('../i18n', () => i18nMock)
mock.module('./idbCache', () => ({
  idbGet: async () => null,
  idbSet: async (key: string) => {
    stored.push(key)
  },
}))
mock.module('./api', () => ({
  hasMillidaAccount: () => false,
  api: async (path: string) => {
    asked.push(path)
    return { items: [{ id: 'HEDGEHOG', name: path.endsWith('lang=de') ? 'Igel' : 'Hedgehog', slot: 'PET', access: 'FREE' }] }
  },
}))

const { loadCosmeticCatalog } = await import('./gameProfile')

describe('the cosmetics catalog is asked in the interface language', () => {
  it('names come in the launcher language, and switching language never reuses the other copy', async () => {
    const en = await loadCosmeticCatalog()
    expect(asked, 'the store must name its language or the API answers in Russian').toEqual(['/cosmetics/catalog?lang=en'])
    expect(en.items[0]?.name).toBe('Hedgehog')

    await loadCosmeticCatalog()
    expect(asked.length, 'the same language is served from memory, not 1.5 MB again').toBe(1)

    locale = 'de'
    const de = await loadCosmeticCatalog()
    expect(asked[asked.length - 1], 'a German launcher must not keep showing the English copy').toBe('/cosmetics/catalog?lang=de')
    expect(de.items[0]?.name).toBe('Igel')
    expect(stored, 'each language keeps its own disk copy, or a restart shows the previous language').toEqual([
      'cosmetics-catalog-v1:en',
      'cosmetics-catalog-v1:de',
    ])
  })
})

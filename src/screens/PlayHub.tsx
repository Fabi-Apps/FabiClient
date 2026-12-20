import { useTopBar } from '../state/topbar'
import { Suspense, lazy, useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react'
import type { ReactNode } from 'react'
import { Icon } from '../components/Icon'
import { noteVisitKind, noteVisitSection } from '../lib/recsSignals'
import { sectionBySlug } from '../components/catalog/site'
import { openItem } from '../components/catalog/itemStore'
import { HubFind } from '../components/playhub/HubFind'
import { setScreen } from '../state/ui'
import { useProfiles } from '../state/profiles'
import { premiumMode, useLobby } from '../state/lobbyMode'
import type { LobbyMode } from '../state/lobbyMode'
import { packFromCatalog } from '../lib/premium'
import { playMode } from '../lib/lobbyPlay'
import type { MillidaPack } from '../ipc/commands'
import { exclusiveOrder, isOwnServerPack, loadCatalogPacks, loadModrinthPacks, ownServerTagline, type HubPack } from '../components/playhub/data'
import { PackTileArt } from '../components/playhub/packArt'
import { PremiumSkinCard } from '../components/arcania/ArcaniaCard'
import { PackPage, prefetchPackPage } from '../components/playhub/PackPage'
import { diskGet, diskSet } from '../lib/diskCache'
import { backfillPackIcons } from '../lib/packIcons'
import { setPackPrefetcher } from '../components/catalog/packPrefetch'
import { MyBuildCard, useMyBuilds } from '../components/playhub/MyBuilds'
import { VersionsView } from '../components/versions/VersionsView'
import { useHubTab } from '../components/playhub/hubTab'
import type { HubSection } from '../components/playhub/hubTab'
import { ALL_CATEGORIES, ANY_LOADER, ANY_VERSION, useMods } from '../state/mods'
import { PlayTogether } from '../components/playhub/PlayTogether'
import { CatalogPane } from './Mods'
import { track } from '../lib/telemetry'
import { ANARCHY, ONEBLOCK_PACK, anarchyMode, modeAction, ownServerMode, targetsOwnServer } from '../lib/ownServer'
import { loadAnarchyOnline } from '../lib/anarchy'
import '../styles/pixel/playhub.css'
import { HostTile } from '../components/playhub/HubHero'
import { useSite } from '../components/catalog/siteStore'
import { useAnarchy } from '../lib/anarchy'
import { openBuildSettings } from '../state/instance'
import { langKey } from '../lib/langKey'
import { t, useLocale, useMarketOffers, useT } from '../i18n'
import { ARCANIA2_SLUG, ARCANIA_SLUG, isArcania2, useArcania2Live, withoutArcaniaLegacy } from '../lib/arcaniaRelease'
import { enterArcania } from '../components/arcania/transition'
import { BEDROCK_PLATFORM, useEdition } from '../state/edition'

/**
 * «Во что играем», версия 6 (владелец 30.09.2026, 15:06 — те же блоки и
 * порядок, что у главной millida.net/katalog): «Мои сборки» обычными
 * карточками с обложкой (нет сборок — полка версий Minecraft) → «Категории»
 * маленькими кнопками → «Рекомендуем» в четыре ряда (хостинг, эксклюзивы,
 * OneBlock, лента) → «Режимы» (пиксельные значки, баннер OneBlock) →
 * «Играть вдвоём» → «Серверы».
 * «Новая сборка» и «Импорт» — в верхней полосе хаба (PlayhubBar).
 * «Продолжить» здесь нет: продолжение — кнопка «Играть» в лобби.
 */

function CardSkel({ n }: { n: number }) {
  return (
    <>
      {Array.from({ length: n }, (_, i) => (
        <span key={i} className="ph-card skel-card" aria-hidden="true">
          <span className="ph-card-art skel"></span>
          <span className="ph-card-body">
            <span className="skel skel-line" style={{ width: '60%' }}></span>
            <span className="skel skel-line" style={{ width: '35%', height: 9 }}></span>
          </span>
        </span>
      ))}
    </>
  )
}

const isArcania = (p: HubPack) => /arcania/i.test(p.slug || p.title)

const BedrockPanel = lazy(() => import('../components/playhub/BedrockPanel').then((m) => ({ default: m.BedrockPanel })))

export function PlayHub({ on }: { on?: boolean }) {
  const t = useT()
  const arc2 = useArcania2Live()
  const partners = useMarketOffers('partners')
  const current = useLobby((s) => s.picked)
  const anarchy = useAnarchy()
  const pick = useLobby((s) => s.pick)
  const premium = useLobby((s) => s.premium)
  const loadLobby = useLobby((s) => s.load)
  const profiles = useProfiles((s) => s.profiles)

  const [anarchyOnline, setAnarchyOnline] = useState<number | null>(null)
  const [packs, setPacks] = useState<MillidaPack[] | null>(null)
  const [mrPacks, setMrPacks] = useState<HubPack[] | null>(null)
  const [allBuilds, setAllBuilds] = useState(false)
  const lobbyLoaded = useLobby((s) => s.loadedFor !== null)
  /** Сборка на своей странице. */
  const [pageId, setPageId] = useState<string | null>(null)
  /** Страница «Все сборки» (полный каталог) поверх хаба. */
  const all = useHubTab((s) => s.all)
  const setAll = useHubTab((s) => s.setAll)
  const section = useHubTab((s) => s.section)
  const edition = useEdition((s) => s.edition)
  const setEdition = useEdition((s) => s.set)
  // Ушли с экрана — следующий заход снова сверху. Layout-эффект: его
  // очистка идёт раньше, чем `Mods` при переходе `setScreen('mods')` успеет
  // выставить вкладку, — обычный useEffect затирал бы её.
  useLayoutEffect(() => () => useHubTab.getState().reset(), [])
  const mine = useMyBuilds(profiles)
  const locale = useLocale()
  /** «Повторить» у блока, которому прод не ответил. */
  const [tick, setTick] = useState(0)
  const retry = () => {
    setPacks(null)
    setMrPacks(null)
    setTick((t) => t + 1)
  }

  // Сборкам из каталога без значка — их родной значок (один раз, в саму сборку).
  useEffect(() => {
    if (profiles.length) void backfillPackIcons(profiles)
  }, [profiles])

  useEffect(() => {
    void loadLobby()
    let alive = true
    // Прошлый ответ с диска — сразу (полки не стоят скелетонами, пока сеть думает),
    // свежий — как придёт. Пустой ответ (сбой) диск не перетирает.
    const swr = <T,>(key: string, load: Promise<T[] | null>, put: (f: (old: T[] | null) => T[] | null) => void) => {
      void diskGet<T[]>('hub:' + key).then((r) => alive && r && r.value.length && put((old) => old ?? r.value))
      void load.then((l) => {
        if (l && l.length) diskSet('hub:' + key, l)
        if (alive) put((old) => (l && l.length) || !old ? l : old)
      })
    }
    swr<MillidaPack>(langKey('packs'), loadCatalogPacks(), setPacks)
    swr<HubPack>('mr-packs', loadModrinthPacks(), setMrPacks)
    void loadAnarchyOnline().then((n) => alive && setAnarchyOnline(n))
    return () => {
      alive = false
    }
  }, [tick, locale])

  const top0 = () => document.getElementById('s-playhub')?.scrollIntoView({ block: 'start' })

  /*
   * Прокрутка при смене страницы сборки (владелец 12.10.2026: «другие сборки открываются
   * не сверху, а снизу»). Область прокрутки одна на все экраны, и без этого новая страница
   * наследовала место, докуда долистали прошлую. Открыли сборку (из хаба, каталога,
   * «Ещё от…») — сверху. Вернулись «Назад» в хаб — туда, где были до неё; в каталог —
   * сверху, а его лента сама вернёт своё место (backTop в SiteCatalog).
   */
  const hubY = useRef(0)
  const shownPage = useRef<string | null>(null)
  const rememberHub = () => {
    if (shownPage.current) return
    const c = document.querySelector('.content')
    hubY.current = c ? c.scrollTop : 0
  }
  useLayoutEffect(() => {
    const was = shownPage.current
    shownPage.current = pageId
    if (was === pageId) return
    const c = document.querySelector('.content')
    if (!c) return
    c.scrollTop = pageId || all ? 0 : hubY.current
  }, [pageId])

  // Подстраница открыта — верхняя «← Лобби» становится «← Назад» (правка
  // владельца 22:38), своих кнопок «Назад» на подстраницах больше нет.
  const setBack = useTopBar((st) => st.setBack)
  const setBare = useTopBar((st) => st.setBare)
  useEffect(() => {
    setBare(false)
    return () => setBare(false)
  }, [on])
  useEffect(() => {
    // «Каталог Millida» — вкладка переключателя, а не подстраница: наверху
    // остаётся «Лобби» (владелец 24.09.2026, 16:52).
    if (on === false || !pageId) {
      setBack(null)
      return
    }
    setBack(() => setPageId(null))
    return () => setBack(null)
  }, [on, pageId])

  /** «Играть» на этом экране — сразу запуск, как и ждёт человек от этой кнопки. */
  const launch = (m: LobbyMode) => {
    const target = targetsOwnServer(m) ? ownMode : m
    pick(target)
    setScreen('play')
    void playMode(target, profiles)
  }

  // Платная сборка каталога и она же в премиуме — одна карточка, Arcania первой.
  const premiumPacks = useMemo<HubPack[]>(() => {
    const seen = new Set<string>()
    const out: HubPack[] = []
    for (const p of premium) {
      seen.add(p.slug || p.id)
      out.push({ ...p, premium: true, origin: 'millida' })
    }
    for (const c of packs || [])
      if (c.accessRequired && !seen.has(c.slug)) out.push({ ...packFromCatalog(c), premium: true, origin: 'millida' })
    const listed = withoutArcaniaLegacy(out, arc2)
    return [...listed.filter(isArcania), ...listed.filter((p) => !isArcania(p))]
  }, [premium, packs, arc2])

  // Наши сборки каталога Millida целиком плюс реальный каталог Modrinth.
  const catalogPacks = useMemo<HubPack[]>(() => {
    const ours = (packs || [])
      .filter((c) => !c.accessRequired)
      .map((c): HubPack => ({ ...packFromCatalog(c), premium: false, origin: 'millida', preview: !!c.preview }))
    return [...ours, ...(mrPacks || [])]
  }, [packs, mrPacks])

  const obPack = catalogPacks.find((p) => p.slug === ONEBLOCK_PACK) || premiumPacks.find((p) => p.slug === ONEBLOCK_PACK) || null
  const ownMode = obPack ? premiumMode(obPack) : ownServerMode()

  // Витрина раздела «Сборки» каталога: Arcania первой, дальше все сборки —
  // платные и бесплатные вперемешку, от самых скачиваемых. Без переключателей
  // «Платные/Сливы» — они режут конверсию (владелец 24.09, 11:28).
  const partnerOf = useMemo(() => {
    const map = new Map<string, { slug: string; name: string }>()
    for (const c of packs || []) {
      if (c.partner?.slug && c.partner?.name) map.set(c.slug, c.partner)
    }
    return map
  }, [packs])

  // Real recommendations feed: Arcania and featured premium packs first, then Millida packs by downloads, then Modrinth.
  const recPacks = useMemo<HubPack[]>(() => {
    const seen = new Set<string>()
    const out: HubPack[] = []
    const push = (p: HubPack) => {
      const k = (p.slug || p.id).toLowerCase()
      if (!k || seen.has(k)) return
      seen.add(k)
      out.push(p)
    }
    const arcList = premiumPacks.filter(isArcania)
    const otherPrem = exclusiveOrder(premiumPacks.filter((p) => !isArcania(p)), 0)
    const free = catalogPacks
      .filter((p) => p.origin === 'millida')
      .sort((a, b) => (b.downloads || 0) - (a.downloads || 0))
    for (const p of arcList) push(p)
    for (const p of otherPrem) push(p)
    for (const p of free) push(p)
    for (const p of catalogPacks) if (p.origin !== 'millida') push(p)
    return out
  }, [premiumPacks, catalogPacks])

  const allPacks = useMemo<HubPack[]>(() => {
    const dl = new Map((packs || []).map((c) => [c.slug, c.downloads] as const))
    const paid = premiumPacks.map((p) => (p.downloads == null && p.slug && dl.has(p.slug) ? { ...p, downloads: dl.get(p.slug) ?? null } : p))
    const rest = [...paid, ...catalogPacks].sort((a, b) => (b.downloads || 0) - (a.downloads || 0))
    const arc = rest.find(isArcania)
    return arc ? [arc, ...rest.filter((p) => p !== arc)] : rest
  }, [premiumPacks, catalogPacks, packs])

  const page: HubPack | null = pageId
    ? premiumPacks.find((p) => p.id === pageId) || catalogPacks.find((p) => p.id === pageId) || null
    : null

  const wrap = (child: ReactNode) => (
    <section className={'screen playhub' + (on ? ' on' : '')} id="s-playhub">
      {child}
    </section>
  )

  const hubTarget = useLobby((s) => s.hubTarget)
  useEffect(() => {
    if (!hubTarget) return
    if (hubTarget.pack) {
      // Со страницы сборки на другую — «Назад» должен вернуть туда же, откуда пришли (каталог).
      if (!hubTarget.stay) setAll(false)
      const p = allPacks.find((x) => x.slug === hubTarget.pack)
      if (!p) return
      rememberHub()
      setPageId(p.id)
    }
    useLobby.setState({ hubTarget: null })
  }, [hubTarget, allPacks])
  useEffect(() => {
    if (section && edition === 'bedrock') setEdition('java')
  }, [section, edition])
  // Вход снаружи к разделу (openHubTab('modes'), openHubTab('builds')) — прокрутка к нему.
  useEffect(() => {
    if (!section || all || pageId || edition === 'bedrock') return
    // «Мой сервер» и «Arcania Labs» теперь карточки «Для тебя».
    const id = section === 'server' || section === 'try' ? 'foryou' : section
    requestAnimationFrame(() => document.getElementById('hub-sec-' + id)?.scrollIntoView({ block: 'start' }))
    useHubTab.setState({ section: null })
  }, [section, all, pageId, edition])

  // Режим из лобби, а режимы ещё грузятся — заглушка, а не мелькание «Каталога».
  if (page)
    return wrap(
      <PackPage
        key={page.id}
        pack={page}
        onBack={() => setPageId(null)}
        onPlay={(build) => launch(page.origin === 'millida' ? premiumMode(page) : { kind: 'build', name: build })}
        onPlayBuild={(build) => launch({ kind: 'build', name: build })}
      />,
    )


  const openPack = (p: HubPack) => {
    const open = () => {
      rememberHub()
      setPageId(p.id)
    }
    if (isArcania2(p.slug || p.id, arc2)) enterArcania(open)
    else open()
  }
  const pickMode = (cat: string, source: 'hub' | 'search' | 'foryou' = 'hub') => {
    track('mode_open', { mode: cat, source })
    if (partners && cat === ANARCHY.mode) {
      launch(anarchyMode())
      return
    }
    if (partners && modeAction(cat) === 'launch') {
      launch(ownMode)
      return
    }
  }

  const obOnline = null
  // «Для тебя»: Arcania — вторая карточка, бесплатные сборки Millida от
  // самых популярных — в ротацию.
  const arcaniaPack = premiumPacks.find((p) => (p.slug || p.id) === (arc2 ? ARCANIA2_SLUG : ARCANIA_SLUG)) || premiumPacks.find(isArcania) || premiumPacks[0] || null
  const lastBuild = (current && current.kind === 'build' ? mine.find((p) => p.name === current.name) : null) || mine[0] || null
  const myOrder = lastBuild ? [lastBuild, ...mine.filter((p) => p !== lastBuild)] : mine
  // Два ряда по шесть; больше — «Ещё N».
  const MY_FOLD = mine.length > 12 ? 11 : 12
  const premiumWait = !lobbyLoaded || packs === null
  const freeOurs = catalogPacks
    .filter((p) => p.origin === 'millida')
    .sort((a, b) => (b.downloads || 0) - (a.downloads || 0))
  // Лента «Рекомендуем» в четыре ряда: сначала сборки Millida, дальше Modrinth.
  const forYouPacks = [...freeOurs, ...catalogPacks.filter((p) => p.origin !== 'millida')]

  // «Сборки»: одна строка самых популярных (6 на 1200, 4 на 900 — лишние
  // прячет CSS), «Все» в шапке — полный каталог. Arcania из «Для тебя»
  // второй раз не ставим.
  /** Раздел каталога целиком — страница раздела, как на millida.net. */
  const openSection = (kind: string, mq = '') => {
    noteVisitKind(kind)
    useMods.getState().set({ modTab: kind, mq, fCats: [], fCat: ALL_CATEGORIES, fVer: ANY_VERSION, fLoader: ANY_LOADER, count: '' })
    useHubTab.setState((st) => ({ seq: st.seq + 1 }))
    setAll(true)
    top0()
  }
  // Свои серверы — такими же плитками, как жанры, и вместо своего жанра (08.10.2026):
  // есть наша Анархия — плитки «Анархия» нет; OneBlock, Тюрьма (PrisonRPG) — так же.
  const head = (id: HubSection, title: string | null, body: ReactNode, more?: ReactNode) => (
    <section key={id} className="hub-sec" id={'hub-sec-' + id}>
      {title ? (
        <div className="ph-shelf-head">
          <h2>{title}</h2>
          {more}
        </div>
      ) : null}
      {body}
    </section>
  )

  // Страница «Все сборки»: полный каталог — поиск, фильтры, моды, карты.
  // Своя сборка каталога (MCSborki, Arcania) — её страница хаба с «Играть».
  // Карточка своей сборки в каталоге греет её страницу (packPrefetch) — открытие без «прыжка».
  setPackPrefetcher((slug) => {
    const p = allPacks.find((x) => x.slug === slug)
    if (!p) return false
    if (p.origin === 'millida') prefetchPackPage(p.slug || slug, p.source === 'premium' ? p.id : null)
    return true
  })
  const openPackSlug = (slug: string): boolean => {
    const p = allPacks.find((x) => x.slug === slug)
    if (p) openPack(p)
    return !!p
  }
  // Переключатель «Во что играем | Каталог Millida» (владелец 24.09.2026,
  // 16:20): во второй вкладке — весь каталог как на millida.net.
  if (all)
    return wrap(
      <>
        <CatalogPane
          onOpenPack={openPackSlug}
        />
      </>,
    )

  const editionSwitch = BEDROCK_PLATFORM ? (
    <div className="segs" role="group" aria-label={t('Издание Minecraft')}>
      {(['java', 'bedrock'] as const).map((e) => (
        <button key={e} className={'seg' + (edition === e ? ' on' : '')} aria-pressed={edition === e} data-sound="nav" data-track={'edition_' + e} onClick={() => setEdition(e)}>
          {e === 'java' ? 'Java' : 'Bedrock'}
        </button>
      ))}
    </div>
  ) : null

  if (edition === 'bedrock')
    return wrap(
      <div className="hub-pane">
        {editionSwitch}
        <Suspense fallback={<CardSkel n={3} />}>
          <BedrockPanel on={!!on} />
        </Suspense>
      </div>,
    )

  return wrap(
    <div className="hub-pane">
      {editionSwitch}
      {/* Первый экран (владелец 30.09.2026), как на millida.net/katalog: поле,
          крупная «Найти». Текст поля — запрос каталога. */}
      {/* 1. Свои сборки обычными карточками с обложкой; нет сборок — полка
          версий Minecraft, как было. */}
      {mine.length
        ? head(
            'builds',
            t('Мои сборки'),
            <div className="hub-grid" data-section="my_builds" data-src="hub_card" data-private>
              {/* Как ряд «Сборки» (08.10.2026): обложка с названием; клик — страница сборки
                  (изменить), при наведении — «Играть» и «Изменить». Последняя — первой. */}
              {myOrder.slice(0, allBuilds ? myOrder.length : MY_FOLD).map((p, i) => (
                <MyBuildCard
                  key={p.name}
                  p={p}
                  pos={i}
                  on={!!current && current.kind === 'build' && current.name === p.name}
                  onPick={() => openBuildSettings(p.name, 'content')}
                  onPlay={() => launch({ kind: 'build', name: p.name })}
                />
              ))}
              {myOrder.length > MY_FOLD ? (
                <button className="ph-card fy-more" data-sound="nav" data-track={allBuilds ? 'builds_less' : 'builds_more'} aria-expanded={allBuilds} onClick={() => setAllBuilds((v) => !v)}>
                  <span className="fy-more-ic">
                    <Icon id={allBuilds ? 'i-chev-u' : 'i-chev-d'} />
                  </span>
                  <b>{allBuilds ? t('Свернуть') : t('Ещё {n}', { n: myOrder.length - MY_FOLD })}</b>
                </button>
              ) : null}
            </div>,
          )
        : head(
            'builds',
            'Minecraft',
            <VersionsView />,
          )}
      <HubFind onSearch={(q) => openSection('modpack', q)} />
      {/* Recomendaciones: packs reales del catálogo (Arcania/premium primero) y Modrinth. */}
      {packs === null && mrPacks === null
        ? head(
            'foryou',
            t('Рекомендации'),
            <div className="hub-grid rec-grid" data-section="for_you">
              <CardSkel n={12} />
            </div>,
          )
        : recPacks.length
          ? head(
              'foryou',
              t('Рекомендации'),
              <div className="hub-grid rec-grid" data-section="for_you" data-src="foryou">
                {recPacks.slice(0, 24).map((p, i) => {
                  const partner = p.slug ? partnerOf.get(p.slug) : undefined
                  if (p.premiumCard) {
                    return (
                      <PremiumSkinCard
                        key={p.id}
                        id={p.slug || p.id}
                        video={p.coverVideo}
                        poster={p.coverUrl}
                        title={p.title}
                        meta={t('Премиум')}
                        pos={i}
                        onClick={() => openPack(p)}
                      />
                    )
                  }
                  const own = isOwnServerPack(p.slug)
                  const prem = !!p.premium && !own
                  const meta = prem
                    ? t('Премиум')
                    : (own && ownServerTagline(p.slug)) || [p.loader, p.mcVersion].filter(Boolean).join(' · ') || p.author || ''
                  return (
                    <button
                      key={p.id}
                      className={'ph-card fy-card' + (prem ? ' is-excl' : own ? ' is-own' : '')}
                      data-sound="open"
                      data-kind={own ? 'own_server' : prem ? 'premium' : 'pack'}
                      data-id={p.slug || p.id}
                      data-pos={i}
                      data-src="foryou"
                      onClick={() => openPack(p)}
                    >
                      <span className="ph-card-art">
                        <PackTileArt slug={p.slug} title={p.title} cover={p.coverUrl} />
                        {prem ? (
                          <span className="ph-card-tag gold">
                            <Icon id="i-crown" /> {partner?.name || t('Премиум')}
                          </span>
                        ) : own ? (
                          <span className="ph-card-tag own">{t('Наш сервер')}</span>
                        ) : null}
                      </span>
                      <span className="ph-card-body">
                        <b>{p.title}</b>
                        {meta ? <span className="ph-card-meta">{meta}</span> : null}
                      </span>
                    </button>
                  )
                })}
              </div>,
            )
          : null}
      {/* Плитки режимов с экрана убраны (24.11.2026): наши серверы — в «Рекомендациях», остальные — строками в «Серверах». Код режимов и страницы входа живут: ModePage, pickMode. */}
      {head(
        'together',
        t('Играть вдвоём'),
        <PlayTogether
          lead={<HostTile />}
          onMore={() => {
            openSection('modpack')
            requestAnimationFrame(() => useSite.getState().patch({ use: 'friends' }))
          }}
          onPack={(slug, title) => {
            if (!openPackSlug(slug)) openSection('modpack', title)
          }}
          onMap={(title) => openSection('world', title)}
          // Клик — страница самой вещи, как в «Рекомендуем»; наша сборка — её страница хаба.
          onItem={(section, card) => {
            if (section === 'modpacks' && openPackSlug(card.slug)) return
            noteVisitSection(section)
            openSection(sectionBySlug(section).kind)
            requestAnimationFrame(() => openItem({ kind: 'card', section, card }))
          }}
        />,
      )}
      {/* «Зайти на сервер» и «Недавние» убраны из библиотеки (17:50). */}
    </div>,
  )
}

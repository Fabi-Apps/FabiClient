import { useEffect, useRef, useState, type ComponentProps, type CSSProperties, type ReactNode } from 'react'
import { useAfterGame } from '../../state/afterGame'
import { openHosting } from '../../state/hostingEntry'
import { Icon } from '../Icon'
import { anarchyOnlineShown } from '../playhub/AnarchyTile'
import { ANARCHY_HERO, LAVA_STRIP, OBSIDIAN_TILE } from '../playhub/anarchyArt'
import { ANARCHY, anarchyMode } from '../../lib/ownServer'
import { loadAnarchyOnline, useAnarchy } from '../../lib/anarchy'
import { usePromo } from '../../state/promo'
import { playMode } from '../../lib/lobbyPlay'
import { useLobby } from '../../state/lobbyMode'
import { useProfiles } from '../../state/profiles'
import { fmtN } from '../../lib/format'
import { trackImpression } from '../../lib/uiTrack'
import { setScreen } from '../../state/ui'
import { loadCatalogPacks } from '../playhub/data'
import { PRISON_SLUG } from '../playhub/featured'
import { PRISON_BANNER, PRISON_CO, type PrisonFace } from '../playhub/PrisonTile'
import { ARCANIA_SLUG, PROMO_ROTATE_MS, promoAt, promoSeed, promoSlides, promoStart } from './promo'
import { useLocale, useT } from '../../i18n'
import '../../styles/pixel/playhub.css'
import { arcaniaLead, isArcania2, useArcania2Live } from '../../lib/arcaniaRelease'
import { ArcaniaCover, ArcaniaFx, ArcaniaName } from '../arcania/ArcaniaCard'
import { enterArcania } from '../arcania/transition'
import { liveInterval } from '../../lib/liveInterval'
import { ABONENT_SLUG } from '../abonent/content'

type PackFace = PrisonFace

export function Recommend({ on }: { on: boolean }) {
  const t = useT()
  const shown = usePromo((s) => s.promo.lobby === ANARCHY.mode)
  const arc2 = useArcania2Live()
  const locale = useLocale()
  const [packs, setPacks] = useState<{ prison: PackFace | null; arcania: PackFace | null; arcaniaSlug: string; abonent: PackFace | null } | undefined>(undefined)
  const [step, setStep] = useState(0)
  const [dir, setDir] = useState<1 | -1>(1)
  const [touch, setTouch] = useState(0)
  const hovered = useRef(false)
  const swipe = useRef<{ x: number; moved: boolean } | null>(null)
  const afterGameOpen = useAfterGame((s) => s.open)
  const slides = packs ? promoSlides({ arcania: !!packs.arcania, host: afterGameOpen }) : null
  const seed = promoSeed()
  const start = slides ? (slides[0] === 'arcania' || slides[0] === 'host' ? 0 : promoStart(slides.length, seed.day, seed.salt)) : 0
  const slide = slides ? promoAt(slides, start, step) : null

  useEffect(() => {
    if (!on || !shown || !slides) return
    return liveInterval(() => {
      if (hovered.current) return
      setDir(1)
      setStep((s) => s + 1)
    }, PROMO_ROTATE_MS)
  }, [on, shown, !!slides, touch])

  useEffect(() => {
    if (!shown) return
    let alive = true
    const face = (p: { title: string; cover: string | null; online?: number | null } | undefined): PackFace | null =>
      p ? { title: p.title, coverUrl: p.cover, online: typeof p.online === 'number' ? p.online : null } : null
    void loadCatalogPacks().then((list) => {
      const arc = list.find((x) => x.slug === arcaniaLead(arc2))
      if (alive) setPacks({ prison: face(list.find((x) => x.slug === PRISON_SLUG)), arcania: face(arc), arcaniaSlug: arc?.slug ?? ARCANIA_SLUG, abonent: face(list.find((x) => x.slug === ABONENT_SLUG)) })
    }).catch(() => {
      if (alive) setPacks({ prison: null, arcania: null, arcaniaSlug: ARCANIA_SLUG, abonent: null })
    })
    return () => {
      alive = false
    }
  }, [shown, arc2, locale])

  useEffect(() => {
    if (!on || !shown || !slide) return
    const id = slide === 'anarchy' ? 'own_server:' + ANARCHY.mode : slide === 'abonent' ? 'pack:' + ABONENT_SLUG : slide === 'prisonrpg' || slide === 'arcania' ? 'pack:' + (slide === 'arcania' ? (packs?.arcaniaSlug ?? ARCANIA_SLUG) : PRISON_SLUG) : 'promo:' + slide
    trackImpression('recommend', [id], 'play')
  }, [on, shown, slide])

  if (!shown || !slide || !slides) return null
  const go = (delta: 1 | -1) => {
    setDir(delta)
    setStep((s) => s + delta)
    setTouch((v) => v + 1)
  }
  const jump = (i: number) => {
    const cur = slides.indexOf(slide)
    if (i === cur) return
    setDir(i > cur ? 1 : -1)
    setStep((s) => s + (i - cur))
    setTouch((v) => v + 1)
  }
  const hover: Hover = {}
  let body: ReactNode
  if (slide === 'prisonrpg' && packs?.prison) body = <PrisonRecommend pack={packs.prison} hover={hover} dots={null} />
  else if (slide === 'arcania' && packs?.arcania) body = <PackPromo slug={packs.arcaniaSlug} pack={packs.arcania} hover={hover} dots={null} />
  else if (slide === 'abonent' && packs?.abonent) body = <PackPromo slug={ABONENT_SLUG} pack={{ ...packs.abonent, title: t('Абонент') + ' ' + t('вышел') }} hover={hover} dots={null} />
  else if (slide === 'host') body = <HostPromo />
  else if (slide === 'anarchy') body = <AnarchyPromo on={on} hover={hover} dots={null} />

  if (!body) return null

  return (
    <div
      className="lrec-wrap"
      onPointerEnter={() => {
        hovered.current = true
      }}
      onPointerLeave={() => {
        hovered.current = false
        swipe.current = null
      }}
      onPointerDown={(e) => {
        swipe.current = { x: e.clientX, moved: false }
      }}
      onPointerUp={(e) => {
        const sw = swipe.current
        if (!sw) return
        const dx = e.clientX - sw.x
        if (Math.abs(dx) > 40) {
          sw.moved = true
          go(dx < 0 ? 1 : -1)
        }
      }}
      onClickCapture={(e) => {
        if (swipe.current?.moved) {
          e.stopPropagation()
          e.preventDefault()
          swipe.current = null
        }
      }}
      onWheel={(e) => {
        if (Math.abs(e.deltaX) > 30 && Math.abs(e.deltaX) > Math.abs(e.deltaY)) go(e.deltaX > 0 ? 1 : -1)
      }}
    >
      <div key={slide + ':' + step} className={'lrec-slide ' + (dir > 0 ? 'from-r' : 'from-l')}>
        {body}
      </div>
      {slides.length > 1 ? (
        <>
          <button className="lrec-arrow l" aria-label={t('Предыдущий')} data-track="recommend_prev" onClick={() => go(-1)}>
            <Icon id="i-chev-r" />
          </button>
          <button className="lrec-arrow r" aria-label={t('Следующий')} data-track="recommend_next" onClick={() => go(1)}>
            <Icon id="i-chev-r" />
          </button>
          <span className="lrec-dots">
            {slides.map((sl, i) => (
              <button key={sl} className={sl === slide ? 'on' : undefined} aria-label={t('Слайд {n}', { n: i + 1 })} onClick={() => jump(i)} />
            ))}
          </span>
        </>
      ) : null}
    </div>
  )
}

type Hover = Pick<ComponentProps<'button'>, 'onPointerEnter' | 'onPointerLeave'>

function AnarchyPromo({ on, hover, dots }: { on: boolean; hover: Hover; dots: ReactNode }) {
  const t = useT()
  const [online, setOnline] = useState<number | null>(null)
  const an = useAnarchy()

  useEffect(() => {
    if (!on) return
    let alive = true
    void loadAnarchyOnline().then((n) => alive && setOnline(n))
    return () => {
      alive = false
    }
  }, [on, an.addr])

  const play = () => {
    const m = anarchyMode()
    useLobby.getState().pick(m)
    void playMode(m, useProfiles.getState().profiles)
  }

  return (
    <button
      className="lobby-rec lobby-an"
      data-sound="open"
      data-track="recommend"
      data-section="recommend"
      data-src="recommend"
      data-kind="own_server"
      data-id={ANARCHY.mode}
      data-pos={0}
      aria-label={t('Играть: {name}', { name: an.fullName })}
      style={{ '--px-img': 'url("' + OBSIDIAN_TILE + '")' } as CSSProperties}
      onClick={play}
      {...hover}
    >
      <img className="lan-hero" src={ANARCHY_HERO} alt="" draggable={false} />
      <span className="an-lava" aria-hidden="true" style={{ '--lava': 'url("' + LAVA_STRIP + '")' } as CSSProperties}>
        <i />
      </span>
      <span className="lan-co">FabiClient</span>
      <span className="lan-title">
        {t('Полная')}
        <br />
        <em>{t('анархия')}</em>
      </span>
      <span className="lan-foot">
        <span className="lan-go">
          <Icon id="i-play" /> {t('Играть')}
        </span>
        {anarchyOnlineShown(online) ? (
          <span className="lan-on">
            <span className="ph-dot" aria-hidden="true"></span>
            {t('{n} играют', { n: fmtN(online) })}
          </span>
        ) : null}
      </span>
      {dots}
    </button>
  )
}

function HostPromo() {
  const t = useT()
  const go = () => {
    useAfterGame.setState({ open: false })
    openHosting('after_game_host')
  }
  return (
    <button
      className="lobby-rec lobby-an lobby-chat is-invite is-host"
      data-sound="open"
      data-track="after_game_host"
      aria-label={t('Позови друга в этот мир')}
      onClick={go}
    >
      <img className="lan-hero inv-hero" src="/lobby/duo@2x.webp" alt="" draggable={false} />
      <span className="lan-title">
        {t('Позови друга в этот мир')}
      </span>
      <span className="lan-foot">
        <span className="lan-go">
          <Icon id="i-server" /> {t('Свой сервер')}
        </span>
      </span>
    </button>
  )
}

function PackPromo({ slug, pack, hover, dots }: { slug: string; pack: PackFace; hover: Hover; dots: ReactNode }) {
  const t = useT()
  const arc = isArcania2(slug, useArcania2Live())
  const open = () => {
    const go = () => {
      useLobby.setState({ hubTarget: { pack: slug } })
      setScreen('playhub')
    }
    if (arc) enterArcania(go)
    else go()
  }
  return (
    <button
      className={'lobby-rec lobby-an lobby-pr lobby-pack' + (arc ? ' arc2-skin lobby-arc' : '')}
      data-sound="open"
      data-track="recommend"
      data-section="recommend"
      data-src="recommend"
      data-kind="pack"
      data-id={slug}
      data-pos={0}
      aria-label={t('Открыть: {name}', { name: pack.title })}
      onClick={open}
      {...hover}
    >
      {arc ? (
        <ArcaniaCover className="lpr-art" />
      ) : pack.coverUrl ? (
        <img className="lpr-art" src={pack.coverUrl} alt="" draggable={false} />
      ) : null}
      <span className="pr-co">{arc ? <ArcaniaName /> : pack.title}</span>
      <span className="lan-foot">
        <span className="lan-go">
          <Icon id="i-arrow-r" /> {t('Открыть')}
        </span>
      </span>
      {dots}
      {arc ? <ArcaniaFx /> : null}
    </button>
  )
}

function PrisonRecommend({ pack, hover, dots }: { pack: PrisonFace; hover: Hover; dots: ReactNode }) {
  const t = useT()
  const open = () => {
    useLobby.setState({ hubTarget: { pack: PRISON_SLUG } })
    setScreen('playhub')
  }
  return (
    <button
      className="lobby-rec lobby-an lobby-pr"
      data-sound="open"
      data-track="recommend"
      data-section="recommend"
      data-src="recommend"
      data-kind="pack"
      data-id={PRISON_SLUG}
      data-pos={0}
      aria-label={t('Открыть: {name}', { name: pack.title })}
      onClick={open}
      {...hover}
    >
      <img className="lpr-art" src={pack.coverUrl || PRISON_BANNER} alt="" draggable={false} />
      <span className="pr-co">{PRISON_CO}</span>
      <span className="lan-foot">
        <span className="lan-go">
          <Icon id="i-play" /> {t('Играть')}
        </span>
        {anarchyOnlineShown(pack.online) ? (
          <span className="lan-on">
            <span className="ph-dot" aria-hidden="true"></span>
            {t('{n} играют', { n: fmtN(pack.online) })}
          </span>
        ) : null}
      </span>
      {dots}
    </button>
  )
}

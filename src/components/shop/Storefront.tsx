import { useEffect } from 'react'
import type { ReactNode } from 'react'
import { trackImpression } from '../../lib/uiTrack'
import { Icon } from '../Icon'
import type { ItemRef, ShopBundle, ShopCard, ShopSource } from '../../lib/rubies'
import { cosmeticSlotName } from '../../lib/cosmeticSlots'
import { gridCols, Head, ItemArt, Price, Timer, toneStyle } from './parts'
import { FreeDaily } from './FreeDaily'
import { RARITY_ORDER } from './rarity'
import { FragBar, RarityFx, RarityPlate } from './rarityUi'
import { isDuoEmote } from '../../lib/duoEmotes'
import '../../styles/pixel/duo.css'
import { useT } from '../../i18n'

/** Мастхэвы первыми: легендарные и эпические в начале ряда, порядок службы внутри редкости. */
export const byRarity = (cards: ShopCard[]): ShopCard[] =>
  cards
    .map((c, i) => ({ c, i }))
    .sort((a, b) => RARITY_ORDER.indexOf(b.c.item.rarity) - RARITY_ORDER.indexOf(a.c.item.rarity) || a.i - b.i)
    .map((x) => x.c)

export interface BuyProps {
  balance: number
  busy: string
  wishlist: string[]
  onBuy: (card: ShopCard, source: ShopSource) => void
  onWish: (code: string, on: boolean) => void
}

/**
 * Сердце «Хочу»: уведомим, когда вещь вернётся (каждая возвращается не реже
 * раза в 60 дней). Живёт на самом предмете — в углу превью; пустое видно при
 * наведении на карточку, отмеченное — всегда (владелец 23.09.2026).
 */
export function WishBtn({ code, wishlist, onWish }: { code: string; wishlist: string[]; onWish: BuyProps['onWish'] }) {
  const t = useT()
  const on = wishlist.includes(code)
  return (
    <button
      className={'sh-wish' + (on ? ' on' : '')}
      aria-pressed={on}
      data-tip={on ? t('Уведомим, когда вернётся') : t('Хочу')}
      aria-label={t('Хочу')}
      data-track={on ? 'wish_off' : 'wish_on'}
      onClick={(e) => {
        e.stopPropagation()
        onWish(code, !on)
      }}
    >
      <Icon id={on ? 'i-heart' : 'i-heart-off'} />
    </button>
  )
}

/**
 * Кнопка покупки: «Куплено» или «Купить». Рубинов не хватает — кнопка
 * спокойная (secondary), а нажатие честно говорит «не хватает N» и ведёт
 * к пакетам. Число на самой кнопке делало ряд карточек пёстрым.
 */
export function BuyBtn({
  card,
  source,
  balance,
  busy,
  onBuy,
  size = 'sm',
  label,
}: {
  card: ShopCard
  source: ShopSource
  balance: number
  busy: string
  onBuy: BuyProps['onBuy']
  size?: 'sm' | 'md'
  label?: string
}) {
  const t = useT()
  if (card.owned)
    return (
      <span className={'sh-owned ' + size}>
        <Icon id="i-check" />
        {t('Куплено')}
      </span>
    )
  return (
    <button
      className={'btn ' + size + (card.price > balance ? ' secondary' : ' primary')}
      disabled={busy === card.item.code}
      data-track="buy"
      onClick={() => onBuy(card, source)}
    >
      {label ?? t('Купить')}
    </button>
  )
}

/** Карточка витрины: одна клетка сетки, одна высота. Название, редкость, цена, кнопка. */
export function ItemCard({ card, source, i = 0, shards, ...p }: { card: ShopCard; source: ShopSource; i?: number; /** Вещь за осколки: цена в осколках, без «Хочу». */ shards?: boolean } & BuyProps) {
  const t = useT()
  const it = card.item
  return (
    <div
      className={'sh-card sh-shine' + (card.owned ? ' is-owned' : '')}
      style={{ ...toneStyle(it), ['--i' as string]: i }}
      data-rar={it.rarity}
      data-kind="offer"
      data-id={it.code}
      data-pos={i}
    >
      <RarityFx />
      {card.discountPct ? <span className="sh-off">−{card.discountPct}%</span> : null}
      {!card.owned && !shards ? <WishBtn code={it.code} wishlist={p.wishlist} onWish={p.onWish} /> : null}
      <ItemArt item={it} />
      <b className="sh-card-name">{it.name}</b>
      <span className="sh-card-meta">
        {card.fragments && !card.owned ? (
          <FragBar have={card.fragments.have} need={card.fragments.need} rarity={it.rarity} />
        ) : (
          <RarityPlate rarity={it.rarity} small />
        )}
        {isDuoEmote(it.code) ? (
          <span className="sh-duo">
            <Icon id="i-users" />
            {t('Вдвоём')}
          </span>
        ) : null}
      </span>
      <span className="sh-card-foot">
        <Price price={card.price} base={card.basePrice} shards={shards} />
        <BuyBtn card={card} source={source} balance={p.balance} busy={p.busy} onBuy={p.onBuy} />
      </span>
    </div>
  )
}

/** Карточка вещи без покупки (набор, «Хочу», PLUS): та же клетка, внизу — отметка. */
export function ShowCard({ item, foot, className = '' }: { item: ItemRef; foot?: ReactNode; className?: string }) {
  return (
    <div className={'sh-card is-show ' + className} style={toneStyle(item)} data-rar={item.rarity}>
      <RarityFx />
      <ItemArt item={item} />
      <b className="sh-card-name">{item.name}</b>
      <span className="sh-card-meta">
        <RarityPlate rarity={item.rarity} small />
      </span>
      {foot ? <span className="sh-card-foot">{foot}</span> : null}
    </div>
  )
}

/**
 * Витрина дня одним блоком (правка владельца 21:45: «слипся — на разделы»):
 * заголовок с одним таймером, ряд «предмет дня 6 + скидка 2», ряд из 8 вещей.
 * Подписи-кикеры («Предмет дня», «Скидка дня») и второй таймер убраны:
 * крупная карточка и плашка «−25%» говорят сами.
 */
export function Showcase({
  items,
  refreshAt,
  onTry,
  onEnd,
  ...p
}: { items: ShopCard[]; refreshAt: string; onTry: () => void; onEnd?: () => void } & BuyProps) {
  const t = useT()
  // Показ витрины дня — для CTR карточек: ряд вещей.
  const shown = byRarity(items).map((c) => c.item.code)
  const shownKey = shown.join(',')
  useEffect(() => {
    trackImpression('storefront', shown, 'rubies')
  }, [shownKey])
  return (
    <div className="card sh-block" data-section="storefront">
      <Head title={t('Витрина дня')}>
        <Timer to={refreshAt} label={t('Новая через')} onEnd={onEnd} />
      </Head>
      <div className="sh-grid sh-hero has-gift">
        <FreeDaily />
      </div>
      <div className="sh-grid sh-row2 is-fit" style={gridCols(items.length)}>
        {byRarity(items).map((c, i) => (
          <ItemCard key={c.item.code} card={c} source="day" i={i} {...p} />
        ))}
      </div>
    </div>
  )
}

/** Наложенные превью вещей набора: сразу видно, что внутри, без значка-заглушки. */
export function Collage({ items }: { items: ItemRef[] }) {
  const shown = items.slice(0, 4)
  return (
    <span className={'sh-collage n' + shown.length}>
      {shown.map((it) => (
        <span key={it.code} className="sh-collage-i" style={toneStyle(it)}>
          {it.preview ? <img src={it.preview} alt="" draggable={false} loading="lazy" /> : null}
        </span>
      ))}
    </span>
  )
}

/** Набор: платишь только за то, чего ещё нет, полная сумма зачёркнута рядом. */
export function BundleCard({
  bundle,
  balance,
  busy,
  onBuy,
  onEnd,
}: {
  bundle: ShopBundle
  balance: number
  busy: string
  onBuy: (b: ShopBundle) => void
  onEnd?: () => void
}) {
  const t = useT()
  const missing = bundle.items.filter((c) => !c.owned).length
  const short = bundle.price - balance
  return (
    <div className="card sh-block sh-bundle" data-section="bundle" data-kind="offer" data-id={bundle.id}>
      <Head title={bundle.title}>
        <Timer to={bundle.leavesAt} label={t('Уйдёт через')} onEnd={onEnd} />
        <span className="sh-head-act">
          <Price price={bundle.price} base={bundle.fullPrice} big />
          {missing === 0 ? (
            <span className="sh-owned md">
              <Icon id="i-check" />
              {t('Всё есть')}
            </span>
          ) : (
            <button
              className={'btn md ' + (short > 0 ? 'secondary' : 'primary')}
              disabled={busy === bundle.id}
              data-track="buy_bundle"
              onClick={() => onBuy(bundle)}
            >
              {missing < bundle.items.length ? t('Докупить {n}', { n: missing }) : t('Купить набор')}
            </button>
          )}
        </span>
      </Head>
      <div className="sh-grid is-fit" style={gridCols(bundle.items.length)}>
        {bundle.items.map((c) => (
          <ShowCard
            key={c.item.code}
            item={c.item}
            className={c.owned ? 'is-owned' : ''}
            foot={
              c.owned ? (
                <span className="sh-owned sm">
                  <Icon id="i-check" />
                  {t('Есть')}
                </span>
              ) : (
                <Price price={c.basePrice} />
              )
            }
          />
        ))}
      </div>
    </div>
  )
}

/** Simplified grid for items - removed personalized ForYou section */
export function SimpleGrid({ items, refreshAt, ...p }: { items: ShopCard[]; refreshAt: string } & BuyProps) {
  const t = useT()
  const shownKey = byRarity(items).map((c) => c.item.code).join(',')
  useEffect(() => {
    trackImpression('shop_grid', shownKey.split(','), 'rubies')
  }, [shownKey])
  return (
    <div className="card sh-block" data-section="shop_grid">
      <Head title={t('Витрина дня')}>
        <Timer to={refreshAt} label={t('Новая через')} />
      </Head>
      <div className="sh-grid is-fit" style={gridCols(items.length)}>
        {byRarity(items).map((c, i) => (
          <ItemCard key={c.item.code} card={c} source="day" i={i} {...p} />
        ))}
      </div>
    </div>
  )
}

import type { CSSProperties, ReactNode } from 'react'
import { Icon } from '../Icon'
import { normRarity, rarityOfPrice, RARITY_TONE } from '../shop/rarity'
import { RarityChip, RarityFx } from '../shop/rarityUi'
import { isDuoEmote } from '../../lib/duoEmotes'
import '../../styles/pixel/duo.css'
import { t, useT } from '../../i18n'

export const rarityTone = (rarity?: string): string | undefined => {
  const r = normRarity(rarity)
  return r ? RARITY_TONE[r] : undefined
}

export interface ItemTileProps {
  art: ReactNode
  name: string
  note?: string
  rarity?: string
  locked?: boolean
  priceRubies?: number
  priceWas?: number
  plus?: boolean
  on?: boolean
  trying?: boolean
  loading?: boolean
  status?: ReactNode
  onClick?: () => void
  onRemove?: () => void
  star?: { on: boolean; toggle: () => void }
  mark?: ReactNode
  tools?: ReactNode
  fragments?: { have: number; need: number }
  action?: boolean
  track?: string
  kind?: string
  itemId?: string
}

function statusOf(p: ItemTileProps): { text: ReactNode; tone: string } | null {
  if (p.status !== undefined) return p.status === null ? null : { text: p.status, tone: p.on ? 'on' : '' }
  if (p.on) return { text: t('Надето'), tone: 'on' }
  if (p.trying) return { text: p.loading ? t('Надеваем…') : t('Примерка'), tone: 'try' }
  if (p.note) return { text: <span className="ch-tile-note">{p.note}</span>, tone: '' }
  return null
}

export function ItemTile(p: ItemTileProps) {
  const t = useT()
  const rarity = normRarity(p.rarity) ?? (p.priceRubies ? rarityOfPrice(p.priceRubies) : undefined)
  const tone = rarity ? RARITY_TONE[rarity] : undefined
  const status = statusOf(p)
  return (
    <div
      className={
        'ch-tile' +
        (p.on ? ' on' : '') +
        (p.trying ? ' trying' : '') +
        (p.action ? ' action' : '')
      }
      style={tone ? ({ '--ch-rarity': tone, '--rar': tone } as CSSProperties) : undefined}
      data-rar={rarity}
      data-private
      data-kind={p.kind}
      data-id={p.itemId}
    >
      {rarity ? <RarityFx /> : null}
      <button className="ch-tile-hit" data-track={p.track || (p.action ? 'tile_action' : 'tile')} onClick={p.onClick}>
        <span className="ch-tile-art">
          {p.art}
          <RarityChip rarity={rarity} />
          {p.loading ? <span className="ch-tile-load" aria-label={t('Надеваем')}></span> : null}
          {isDuoEmote(p.itemId) ? (
            <span className="ch-tile-duo" title={t('Эмоция вдвоём')} aria-label={t('Эмоция вдвоём')}>
              <Icon id="i-users" />
            </span>
          ) : null}
        </span>
        <span className="ch-tile-name">{p.name}</span>
        <span className={'ch-tile-status' + (status ? ' ' + status.tone : '')}>{status ? status.text : null}</span>
      </button>
      {p.mark ? <span className="ch-tile-mark">{p.mark}</span> : null}
      {p.star ? (
        <button
          className={'ch-tile-star' + (p.star.on ? ' on' : '')}
          aria-label={p.star.on ? t('Убрать из избранного') : t('В избранное')}
          data-track={p.star.on ? 'star_off' : 'star_on'}
          onClick={p.star.toggle}
        >
          <Icon id="i-star" />
        </button>
      ) : null}
      {p.tools ? <span className="ch-tile-tools">{p.tools}</span> : null}
      {p.onRemove ? (
        <button className="ch-tile-del" aria-label={t('Удалить')} data-track="remove" onClick={p.onRemove}>
          <Icon id="i-trash" />
        </button>
      ) : null}
    </div>
  )
}

export function ItemGrid({ children }: { children: ReactNode }) {
  return <div className="ch-grid-items">{children}</div>
}

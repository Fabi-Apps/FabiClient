import type { ReactNode } from 'react'
import { Icon } from '../Icon'
import { t, useT } from '../../i18n'
import { plural } from '../../lib/format'

export interface SetPiece {
  id: string
  name: string
  art: ReactNode
  price?: number
  plus?: boolean
  note?: string
  loading?: boolean
  tones?: { name: string; color?: string }[]
  tone?: string
}

const things = (n: number) => plural(n, t('{n} вещь', { n }), t('{n} вещи', { n }), t('{n} вещей', { n }))

export function FittingBar({
  pieces,
  busy,
  onPick,
  onRemove,
  onTone,
  onClear,
  onWear,
}: {
  pieces: SetPiece[]
  total?: number
  rubies?: number | null
  busy: boolean
  canWear?: boolean
  needLogin?: boolean
  onPick: (id: string) => void
  onRemove: (id: string) => void
  onTone: (id: string, tone: string) => void
  onClear: () => void
  onBuy?: () => void
  onTopUp?: () => void
  onWear: () => void
  onPlus?: () => void
  offer?: { price: number; onBuy: () => void }
}) {
  const t = useT()
  if (!pieces.length) return null
  return (
    <div className="ch-fit ch-set" aria-label={t('Примерка')} data-section="fitting">
      <div className="ch-set-head">
        <b>{t('Примерка')}</b>
        <small>{things(pieces.length)}</small>
        <button className="btn sm ghost" disabled={busy} data-track="fitting_clear" onClick={onClear}>
          {t('Сбросить')}
        </button>
      </div>
      <div className="ch-set-list">
        {pieces.map((piece) => (
          <div key={piece.id} className={'ch-set-item' + (piece.loading ? ' is-loading' : '')}>
            <button className="ch-set-art" title={piece.name} aria-label={piece.name} data-track="fitting_piece" data-kind="item" data-id={piece.id} onClick={() => onPick(piece.id)}>
              {piece.art}
            </button>
            <button className="ch-set-off" aria-label={t('Убрать')} title={t('Убрать')} disabled={busy} data-track="fitting_remove" onClick={() => onRemove(piece.id)}>
              <Icon id="i-x" />
            </button>
            <span className="ch-set-price">
              {piece.note ?? t('твоя')}
            </span>
            {(piece.tones?.length ?? 0) > 1 ? (
              <span className="ch-fit-tones">
                {(piece.tones ?? []).map((tone) => (
                  <button
                    key={tone.name}
                    className={'ch-tone' + (piece.tone === tone.name ? ' on' : '')}
                    style={{ background: '#' + (tone.color ?? '888888') }}
                    aria-label={tone.name}
                    data-track="fitting_tone"
                    onClick={() => onTone(piece.id, tone.name)}
                  />
                ))}
              </span>
            ) : null}
          </div>
        ))}
      </div>
      <div className="ch-fit-buy">
        <button className="btn md primary" disabled={busy} data-track="fitting_wear" onClick={onWear}>
          {t('Надеть')}
        </button>
      </div>
    </div>
  )
}

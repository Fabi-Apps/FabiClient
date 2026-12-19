import type { CSSProperties } from 'react'
import { useT } from '../../i18n'
import { PlusMark } from './PlusMark'
import {
  applyPremiumAccent,
  chooseTheme,
  LAUNCHER_THEMES,
  PREMIUM_ACCENTS,
  usePremiumTheme,
} from '../../lib/premiumTheme'

/**
 * Ajustes → Ver → «Tema del launcher»:
 * Estándar · PLUS · Diamond + 8 temas adicionales (Eminence in Shadow,
 * Tensei Shitara Slime Datta Ken y 4 temas especiales).
 */
export function ThemeRow() {
  const t = useT()
  const theme = usePremiumTheme((s) => s.theme)
  const extraThemes = LAUNCHER_THEMES.filter((x) => x.id !== 'plus' && x.id !== 'diamond')

  return (
    <div className="pt-wrap" role="radiogroup" aria-label={t('Тема лаунчера')}>
      <div className="pt-row">
        <button
          type="button"
          role="radio"
          aria-checked={theme === 'off'}
          aria-label={t('Стандартная')}
          className={'pt-opt' + (theme === 'off' ? ' on' : '')}
          data-track="ptheme_off"
          onClick={() => chooseTheme('off')}
        >
          <i className="pt-std" />
          {t('Стандартная')}
        </button>

        <button
          type="button"
          role="radio"
          aria-checked={theme === 'plus'}
          aria-label="PLUS"
          className={'pt-opt' + (theme === 'plus' ? ' on' : '')}
          data-track="ptheme_plus"
          onClick={() => chooseTheme('plus')}
        >
          <PlusMark tier="PLUS" height={18} />
        </button>

        <button
          type="button"
          role="radio"
          aria-checked={theme === 'diamond'}
          aria-label="Diamond"
          className={'pt-opt' + (theme === 'diamond' ? ' on' : '')}
          data-track="ptheme_diamond"
          onClick={() => chooseTheme('diamond')}
        >
          <PlusMark tier="DIAMOND" height={14} />
        </button>
      </div>

      <div className="pt-grid">
        {extraThemes.map((o) => {
          const active = theme === o.id
          return (
            <button
              key={o.id}
              type="button"
              role="radio"
              aria-checked={active}
              aria-label={o.name}
              className={'pt-card' + (active ? ' on' : '')}
              data-track={'ptheme_' + o.id}
              onClick={() => chooseTheme(o.id)}
            >
              <span
                className="pt-swatch"
                style={
                  {
                    '--pt-bg': o.bg,
                    '--pt-accent': o.accent,
                    '--pt-glow': o.glow,
                  } as CSSProperties
                }
                aria-hidden="true"
              >
                <i />
              </span>
              <span className="pt-meta">
                <b>{o.name}</b>
                {o.series ? <small>{o.series}</small> : null}
              </span>
            </button>
          )
        })}
      </div>
    </div>
  )
}

/** Золото и алмаз в палитре «Цвет кнопок». */
export function PremiumSwatches({ current, onPick }: { current: string; onPick: (id: string) => void }) {
  return (
    <>
      {PREMIUM_ACCENTS.map((a) => (
        <button
          key={a.id}
          role="radio"
          aria-checked={current === a.id}
          aria-label={a.name}
          data-tip={a.name}
          className={'s2-sw' + (current === a.id ? ' on' : '')}
          style={{ background: a.c }}
          onClick={() => {
            applyPremiumAccent(a.id)
            onPick(a.id)
          }}
        ></button>
      ))}
    </>
  )
}

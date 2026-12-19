import { showToast } from '../state/ui'
import { t } from '../i18n'

/**
 * Pagos deshabilitados en esta build de FabiClient.
 * La tienda y el premium quedan en modo demo: los botones de compra
 * avisan en vez de abrir un checkout real.
 */
export function openPaymentUrl(url: string | null | undefined): boolean {
  if (!url) return false
  showToast(t('Pagos no disponibles'), 'error')
  return false
}

import { showToast } from '../state/ui'
import { t } from '../i18n'

/**
 * Оплата отключена в этой сборке FabiClient.
 * Магазин и премиум работают в демо-режиме: кнопки покупки
 * показывают уведомление вместо открытия настоящей кассы.
 */
export function openPaymentUrl(url: string | null | undefined): boolean {
  if (!url) return false
  showToast(t('Оплата недоступна'), 'error')
  return false
}

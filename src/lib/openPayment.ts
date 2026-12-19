import { openExt } from './api'
import { showToast } from '../state/ui'
import { t } from '../i18n'

const PAY_DOMAINS = ['antilopay.com', 'enot.io', 'millida.net']

export function isPaymentUrl(url: string | null | undefined): boolean {
  if (!url) return false
  try {
    const u = new URL(url)
    if (u.protocol !== 'https:') return false
    const host = u.hostname.toLowerCase()
    return PAY_DOMAINS.some((d) => host === d || host.endsWith('.' + d))
  } catch {
    return false
  }
}

export function isSbpQrUrl(url: string | null | undefined): boolean {
  if (!url) return false
  try {
    const u = new URL(url)
    return u.protocol === 'https:' && u.hostname.toLowerCase() === 'qr.nspk.ru'
  } catch {
    return false
  }
}

/// Открыть страницу оплаты/управления подпиской; чужой адрес — отказ с тостом.
export function openPaymentUrl(url: string | null | undefined): boolean {
  if (!isPaymentUrl(url)) {
    showToast(t('Ссылка на оплату не прошла проверку'), 'error')
    return false
  }
  openExt(url as string)
  return true
}

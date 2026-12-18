import { classifyError, type ErrorKind } from './errorKind'

/** Legacy names remain no-op so existing UI tracking call sites cannot send usage data. */
export type TelemetryEventType = string

/** Analytics has been removed. */
export function track(_type: TelemetryEventType, _data?: Record<string, string | number | boolean>, _extra?: { durationMs?: number; ok?: boolean }): void {}

/** Keep local error classification for UI decisions; never persist or transmit the error. */
export function trackFailure(
  _where: string,
  err: unknown,
  _extra?: Record<string, string | number | boolean | null | undefined>,
): ErrorKind | null {
  const text = errorText(err)
  const kind = classifyError(text)
  return kind === 'cancelled' || /\bunauthorized\b|\bhttp 401\b|не авторизован/i.test(text) ? null : kind
}

export function trackTimed(_type: TelemetryEventType, _startedAt: number, _data?: Record<string, string | number | boolean>, _ok = true): void {}

function errorText(err: unknown): string {
  if (err instanceof Error) return err.message
  if (typeof err === 'string') return err
  if (err && typeof err === 'object' && typeof (err as { message?: unknown }).message === 'string')
    return (err as { message: string }).message
  try {
    return JSON.stringify(err) ?? String(err)
  } catch {
    return String(err)
  }
}

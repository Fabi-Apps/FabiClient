// Call signals (invite, reply, offer/answer/ice) were part of the removed Fabi
// account backend: no requests are sent and the signaling pump does not poll.
export type CallSignalKind =
  | 'invite'
  | 'accept'
  | 'decline'
  | 'cancel'
  | 'end'
  | 'busy'
  | 'offer'
  | 'answer'
  | 'ice'
  | 'state'
  /// Заводит сервер: состав голосовой комнаты и приглашение в неё.
  | 'roster'
  | 'ring'

export interface CallEvent {
  seq: number
  callId: string
  from: string
  kind: CallSignalKind
  data: Record<string, unknown>
  ts: number
}

export interface CallSignalOptions {
  seconds?: number
  /** Разговор в группе: право на конверт даёт общий голос комнаты, а не дружба. */
  roomId?: string
}

export async function sendSignal(
  callId: string,
  peerId: string,
  kind: CallSignalKind,
  data?: Record<string, unknown>,
  opts?: CallSignalOptions,
): Promise<void> {
  void callId
  void peerId
  void kind
  void data
  void opts
}

interface Pump {
  stop: () => void
}

/** Приём сигналинга отключён вместе с аккаунтом Fabi/Millida. */
export function startSignalPump(onEvent: (e: CallEvent) => void): Pump {
  void onEvent
  return { stop: () => {} }
}

export function newCallId(): string {
  const raw = new Uint8Array(12)
  crypto.getRandomValues(raw)
  return Array.from(raw, (b) => b.toString(16).padStart(2, '0')).join('')
}

import type { Account } from '../state/accounts'
import { useGame } from '../state/game'

/// The control plane keeps a claim for at most a minute, so it is renewed a little earlier.
export const CLAIM_EVERY_MS = 50_000

/// Joining with a claimed nick relied on the removed Fabi/Millida game profile;
/// offline/Microsoft launches no longer send a claim.
export function claimsJoin(acc: Account | null, millidaSession: boolean, profileNick: string): boolean {
  void acc
  void millidaSession
  void profileNick
  return false
}

/// The claim names the server the game connects to; the control plane drops the port
/// and resolves custom domains itself, so only an address that cannot be one is refused.
export function claimHost(raw: string | null | undefined): string {
  const host = String(raw || '').trim().toLowerCase()
  if (!host || host.length > 255 || /\s/.test(host) || !/[a-z0-9]/.test(host)) return ''
  return host
}

let target = ''

/// A claim is good for one login, so each connection needs its own: the launch and every
/// server the game reports re-arm it, and the timer keeps the last one alive for a reconnect.
/// Claims are disabled with the Fabi account: no request is sent.
export async function claimJoin(server?: string | null): Promise<void> {
  if (server !== undefined) target = claimHost(server)
  void target
}

export function watchJoinClaims(): () => void {
  let timer: ReturnType<typeof setInterval> | null = null
  const sync = (running: boolean) => {
    if (running && !timer) {
      timer = setInterval(() => void claimJoin(), CLAIM_EVERY_MS)
    } else if (!running && timer) {
      clearInterval(timer)
      timer = null
      target = ''
    }
  }
  sync(useGame.getState().list.length > 0)
  const unsubscribe = useGame.subscribe((s) => sync(s.list.length > 0))
  return () => {
    unsubscribe()
    sync(false)
  }
}

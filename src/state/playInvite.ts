import { create } from 'zustand'
import { t } from '../i18n'

/**
 * «Позвать играть»: Fabi account hosting/chat backend is removed, so the
 * server list and chat invitations are disabled; local pending targets stay.
 */
export interface MyServer {
  id: string
  name?: string
  address?: string
  status?: string
  version?: string
}

export interface InviteTarget {
  id: string
  nick: string
  /// Группа: приглашение уходит в её переписку.
  room?: boolean
}

interface PlayInviteState {
  servers: MyServer[] | null
  at: number
  pending: (InviteTarget & { at: number })[]
}

export const usePlayInvite = create<PlayInviteState>(() => ({ servers: null, at: 0, pending: [] }))

const PENDING_TTL = 60 * 60_000

/** Хостинг сам грузит список — отдаёт его сюда, чтобы не спрашивать дважды. */
export function noteMyServers(list: MyServer[]) {
  usePlayInvite.setState({ servers: list, at: Date.now() })
  void deliverPendingInvite(list)
}

export async function loadMyServers(maxAgeMs = 60_000): Promise<MyServer[]> {
  const s = usePlayInvite.getState()
  if (s.servers && Date.now() - s.at < maxAgeMs) return s.servers
  return []
}

/** Куда звать: запущенный сервер с адресом, иначе любой с адресом. */
export const inviteServer = (list: MyServer[]): MyServer | null =>
  list.find((x) => x.address && x.status === 'RUNNING') || list.find((x) => x.address) || null

export const serverTitle = (s: MyServer) => s.name || t('Мой сервер')

export async function sendServerInvite(target: InviteTarget, s: MyServer): Promise<boolean> {
  void target
  void s
  return false
}

/** Своего сервера нет — приглашение подождёт; хостинг отключён. */
export function inviteViaNewServer(t: InviteTarget) {
  queueInvites([t])
}

export function queueInvites(targets: InviteTarget[]) {
  const at = Date.now()
  usePlayInvite.setState((s) => ({
    pending: [...s.pending.filter((p) => !targets.some((x) => x.id === p.id)), ...targets.map((x) => ({ ...x, at }))],
  }))
}

export async function invitePlay(t: InviteTarget) {
  const list = await loadMyServers(15_000)
  const s = inviteServer(list)
  if (s) {
    await sendServerInvite(t, s)
    return
  }
  inviteViaNewServer(t)
}

export const cancelPendingInvite = (id?: string) =>
  usePlayInvite.setState((s) => ({ pending: id ? s.pending.filter((p) => p.id !== id) : [] }))

let delivering = false

/** Вызывается с каждым свежим списком серверов (хостинг опрашивает его сам). */
export async function deliverPendingInvite(list: MyServer[]) {
  if (!usePlayInvite.getState().pending.length || delivering) return
  const s = inviteServer(list)
  delivering = true
  try {
    for (const p of usePlayInvite.getState().pending) {
      if (Date.now() - p.at > PENDING_TTL) cancelPendingInvite(p.id)
      else if (s && (await sendServerInvite(p, s))) cancelPendingInvite(p.id)
    }
  } finally {
    delivering = false
  }
}

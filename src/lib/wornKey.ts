/**
 * Clave única y estable del jugador para guardar sus cosméticos y su skin
 * (skinUrl, capeUrl y modelo de brazos) en Supabase.
 *
 * Un jugador offline se identifica por su nick (el UUID offline se deriva de él),
 * así que al cerrar sesión y volver a entrar con el mismo nick recupera lo que
 * tenía puesto y su skin aunque cambie el id local de la cuenta. Las cuentas
 * con UUID (Microsoft/Millida) usan ese UUID. El resultado solo contiene [a-z0-9:_-].
 */
export interface WornAccount {
  kind?: string | null
  nick?: string | null
  uuid?: string | null
  id?: string | null
}

const UUID_RE = /^[0-9a-f]{32}$/

function piece(value: string): string {
  return value
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9_-]+/g, '-')
    .replace(/^-+|-+$/g, '')
    .slice(0, 80)
}

export function wornPlayerKey(account: WornAccount | null | undefined): string {
  if (!account) return ''
  const nick = piece(account.nick || '')
  if (account.kind === 'offline') return nick ? 'offline:' + nick : ''
  const uuid = (account.uuid || '').replace(/-/g, '').toLowerCase()
  if (UUID_RE.test(uuid)) return 'uuid:' + uuid
  if (nick) return (piece(account.kind || '') || 'player') + ':' + nick
  const id = piece(account.id || '')
  return id ? 'id:' + id : ''
}

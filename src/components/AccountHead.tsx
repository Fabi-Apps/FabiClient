import type { CSSProperties } from 'react'
import { Head } from './Head'
import { useAccountFace, type AccountFaceSource } from '../lib/accountFace'

export function AccountHead({
  account,
  nick,
  kind,
  src,
  size = 32,
  className,
  style,
  alt = '',
  title,
  id,
}: {
  account?: AccountFaceSource | null
  nick?: string
  kind?: string
  src?: string | null
  size?: number
  className?: string
  style?: CSSProperties
  alt?: string
  title?: string
  id?: string
}) {
  const skinFace = useAccountFace(account)
  return (
    <Head
      id={id}
      nick={nick ?? account?.nick ?? undefined}
      kind={kind ?? account?.kind ?? undefined}
      src={skinFace || src || null}
      size={size}
      className={className}
      style={style}
      alt={alt}
      title={title}
    />
  )
}

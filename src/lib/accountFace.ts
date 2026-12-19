import { useEffect, useState } from 'react'
import { hasTauri } from '../ipc/tauri'
import { mcTextures } from '../ipc/commands'
import {
  ensureOfflineLicensedSkin,
  loadLocalLook,
  LOOK_EVENT,
  pullAccountSkinFromStore,
  saveLocalLook,
} from './gameProfile'
import { loadImg } from './skinArms'
import { wornPlayerKey } from './wornKey'

export interface AccountFaceSource {
  id?: string | null
  nick?: string | null
  kind?: string | null
  uuid?: string | null
}

const MIN_FACE_SIZE = 8
const MAX_FACE_SIZE = 32
const REMOTE_TTL_MS = 60_000

const faceByUrl = new Map<string, string>()
const faceInflight = new Map<string, Promise<string | null>>()
const remoteSkinCache = new Map<string, { url: string | null; at: number }>()
const remoteSkinInflight = new Map<string, Promise<string | null>>()

function ownerKeyOf(account: AccountFaceSource | null | undefined): string {
  if (!account?.id || !account?.nick) return ''
  return `${account.id}:${account.nick}`
}

function readLocalSkinUrl(account: AccountFaceSource | null | undefined): string | null {
  const owner = ownerKeyOf(account)
  if (!owner) return null
  const url = loadLocalLook(owner)?.skinUrl
  return typeof url === 'string' && url.trim() ? url.trim() : null
}

function cachedFace(url: string | null | undefined): string | null {
  if (!url) return null
  return faceByUrl.get(url) ?? null
}

export function cropSkinFace(skinUrl: string): Promise<string | null> {
  const url = (skinUrl || '').trim()
  if (!url) return Promise.resolve(null)
  const hit = faceByUrl.get(url)
  if (hit) return Promise.resolve(hit)
  const running = faceInflight.get(url)
  if (running) return running

  const task = loadImg(url)
    .then((img) => {
      if (img.naturalWidth < 16 || img.naturalHeight < 16) return null
      const unit = Math.max(1, Math.floor(img.naturalWidth / 64))
      const outSize = Math.min(MAX_FACE_SIZE, Math.max(MIN_FACE_SIZE, 8 * unit))
      const canvas = document.createElement('canvas')
      canvas.width = outSize
      canvas.height = outSize
      const ctx = canvas.getContext('2d')
      if (!ctx) return null
      ctx.imageSmoothingEnabled = false
      ctx.clearRect(0, 0, outSize, outSize)
      // Base head face (8x8 at x=8, y=8 in 64px skin coordinates)
      ctx.drawImage(img, 8 * unit, 8 * unit, 8 * unit, 8 * unit, 0, 0, outSize, outSize)
      // Hat/outer layer (8x8 at x=40, y=8 in 64px skin coordinates)
      if (img.naturalWidth >= 48 * unit && img.naturalHeight >= 16 * unit) {
        ctx.drawImage(img, 40 * unit, 8 * unit, 8 * unit, 8 * unit, 0, 0, outSize, outSize)
      }
      const dataUrl = canvas.toDataURL('image/png')
      faceByUrl.set(url, dataUrl)
      return dataUrl
    })
    .catch(() => null)
    .finally(() => {
      faceInflight.delete(url)
    })

  faceInflight.set(url, task)
  return task
}

function resolveRemoteSkinUrl(account: AccountFaceSource): Promise<string | null> {
  const key = wornPlayerKey(account)
  if (!key) return Promise.resolve(null)
  const now = Date.now()
  const hit = remoteSkinCache.get(key)
  if (hit && now - hit.at < REMOTE_TTL_MS) return Promise.resolve(hit.url)
  const running = remoteSkinInflight.get(key)
  if (running) return running

  const owner = ownerKeyOf(account)
  const task = (async (): Promise<string | null> => {
    // 1. Consultar Supabase (/cosmetics/worn) primero.
    try {
      const stored = await pullAccountSkinFromStore(account)
      if (stored?.skinUrl) {
        if (owner && !loadLocalLook(owner)?.skinUrl) {
          saveLocalLook(owner, stored)
        }
        remoteSkinCache.set(key, { url: stored.skinUrl, at: Date.now() })
        return stored.skinUrl
      }
    } catch {
      // Continuar con fallback de licencia si no responde.
    }

    // 2. Si es offline y no hay skin en Supabase, probar skin con licencia de Mojang/Microsoft.
    if (account.kind === 'offline' && account.nick && hasTauri()) {
      try {
        const tex = await mcTextures(account.nick.trim())
        const url = tex?.skin?.trim() || null
        if (url) {
          remoteSkinCache.set(key, { url, at: Date.now() })
          if (account.id) {
            void ensureOfflineLicensedSkin(account.nick, account.id)
          }
          return url
        }
      } catch {
        // Sin licencia o sin red.
      }
    }

    remoteSkinCache.set(key, { url: null, at: Date.now() })
    return null
  })().finally(() => {
    remoteSkinInflight.delete(key)
  })

  remoteSkinInflight.set(key, task)
  return task
}

/**
 * Devuelve la cara 8x8 (con capa exterior/sombrero) de la skin que lleva la cuenta:
 * primero desde la copia local, luego consultando Supabase (/cosmetics/worn) y,
 * en cuentas offline sin skin registrada, comprobando licencia en Microsoft/Mojang.
 */
export function useAccountFace(account: AccountFaceSource | null | undefined): string | null {
  const id = account?.id ?? ''
  const nick = account?.nick ?? ''
  const kind = account?.kind ?? ''
  const uuid = account?.uuid ?? ''

  const [rev, setRev] = useState(0)
  const [face, setFace] = useState<string | null>(() => cachedFace(readLocalSkinUrl(account)))

  useEffect(() => {
    const onLook = () => {
      if (id || nick) {
        const key = wornPlayerKey({ id, nick, kind, uuid })
        if (key) remoteSkinCache.delete(key)
      }
      setRev((n) => n + 1)
    }
    window.addEventListener(LOOK_EVENT, onLook)
    return () => window.removeEventListener(LOOK_EVENT, onLook)
  }, [id, nick, kind, uuid])

  useEffect(() => {
    if (!nick && !id) {
      setFace(null)
      return
    }
    const acc: AccountFaceSource = { id, nick, kind, uuid }
    let alive = true

    const localUrl = readLocalSkinUrl(acc)
    if (localUrl) {
      const instant = cachedFace(localUrl)
      if (instant) setFace(instant)
      void cropSkinFace(localUrl).then((cropped) => {
        if (alive && cropped) setFace(cropped)
      })
    } else {
      setFace(null)
    }

    void resolveRemoteSkinUrl(acc).then((remoteUrl) => {
      if (!alive || !remoteUrl || remoteUrl === localUrl) return
      const instant = cachedFace(remoteUrl)
      if (instant) {
        setFace(instant)
        return
      }
      void cropSkinFace(remoteUrl).then((cropped) => {
        if (alive && cropped) setFace(cropped)
      })
    })

    return () => {
      alive = false
    }
  }, [id, nick, kind, uuid, rev])

  return face
}

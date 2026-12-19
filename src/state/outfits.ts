/**
 * Образы — сохранённые наборы «скин + руки + плащ + косметика», как в Roblox:
 * одно нажатие надевает всё. Хранятся локально (localStorage y disco Tauri) y se
 * sincronizan en la nube (Supabase a través de /cosmetics/worn) igual que la skin
 * y los cosméticos.
 */

import { hasTauri } from '../ipc/tauri'
import { t } from '../i18n'

export const OUTFITS_LIMIT = 12
export const OUTFIT_NAME_MAX = 24
export const OUTFITS_EVENT = 'm-outfits-changed'

export interface OutfitCosmetic {
  id: string
  slot: string
  variant?: string
}

export interface OutfitSkin {
  /** Адрес текстуры: по нему скин надевается, если карточки уже нет. */
  url: string
  slim: boolean
  /** Вещь гардероба аккаунта — надевается по id, без повторной заливки PNG. */
  wardrobeId?: string
  /** Свой скин с этого компьютера: имя файла в папке скинов. */
  myFile?: string
}

export interface Outfit {
  id: string
  name: string
  skin: OutfitSkin
  /** id плаща из списка экрана или 'none'. */
  cape: string
  cosmetics: OutfitCosmetic[]
}

/** Что надето сейчас — из этого собирается новый образ. */
export type Look = Omit<Outfit, 'id' | 'name'>

const keyOf = (accountId: string) => 'm-outfits:' + (accountId || 'guest')
const ipc = () => import('../ipc/commands')
const remoteStore = () => import('../lib/gameProfile')
const saveQueues = new Map<string, Promise<void>>()
const remoteQueues = new Map<string, Promise<void>>()

const isStr = (v: unknown): v is string => typeof v === 'string'

const emitOutfitsChanged = (accountId: string): void => {
  if (typeof window === 'undefined') return
  window.dispatchEvent(new CustomEvent(OUTFITS_EVENT, { detail: { accountId: accountId || 'guest' } }))
}

/** Разбор записи из памяти. Битая запись или чужая форма — просто пропускаются. */
export function parseOutfits(raw: unknown): Outfit[] {
  if (!Array.isArray(raw)) return []
  const out: Outfit[] = []
  for (const o of raw) {
    if (!o || typeof o !== 'object') continue
    const { id, name, skin, cape, cosmetics } = o as Record<string, unknown>
    if (!isStr(id) || !isStr(name) || !skin || typeof skin !== 'object') continue
    const s = skin as Record<string, unknown>
    if (!isStr(s.url) || !s.url) continue
    out.push({
      id,
      name: name.slice(0, OUTFIT_NAME_MAX),
      skin: {
        url: s.url,
        slim: s.slim === true,
        wardrobeId: isStr(s.wardrobeId) ? s.wardrobeId : undefined,
        myFile: isStr(s.myFile) ? s.myFile : undefined,
      },
      cape: isStr(cape) ? cape : 'none',
      cosmetics: Array.isArray(cosmetics)
        ? cosmetics
            .filter((c): c is OutfitCosmetic => !!c && isStr(c.id) && isStr(c.slot))
            .map((c) => ({ id: c.id, slot: c.slot, variant: isStr(c.variant) ? c.variant : undefined }))
        : [],
    })
    if (out.length >= OUTFITS_LIMIT) break
  }
  return out
}

/** Filtra URLs blob: (mueren al cerrar la ventana) antes de enviar los looks a Supabase. */
export function sanitizeOutfitsForRemote(list: Outfit[]): Outfit[] {
  return list
    .slice(0, OUTFITS_LIMIT)
    .filter((o) => o && typeof o.skin?.url === 'string' && /^(https?:\/\/|data:image\/)/i.test(o.skin.url.trim()))
    .map((o) => ({
      id: o.id,
      name: o.name.slice(0, OUTFIT_NAME_MAX),
      skin: {
        url: o.skin.url.trim(),
        slim: o.skin.slim === true,
        ...(o.skin.wardrobeId ? { wardrobeId: o.skin.wardrobeId } : {}),
        ...(o.skin.myFile ? { myFile: o.skin.myFile } : {}),
      },
      cape: o.cape || 'none',
      cosmetics: o.cosmetics.map((c) => (c.variant ? { id: c.id, slot: c.slot, variant: c.variant } : { id: c.id, slot: c.slot })),
    }))
}

export function loadOutfits(accountId: string): Outfit[] {
  try {
    return parseOutfits(JSON.parse(localStorage.getItem(keyOf(accountId)) || 'null'))
  } catch {
    return []
  }
}

function writeOutfitsLocal(accountId: string, list: Outfit[]): void {
  try {
    localStorage.setItem(keyOf(accountId), JSON.stringify(list))
  } catch {
    // Память может быть закрыта настройками: образы останутся до перезапуска.
  }
}

function queueOutfitsDiskSave(accountId: string, list: Outfit[]): void {
  if (!hasTauri()) return
  const key = accountId || 'guest'
  const snapshot = list.slice(0, OUTFITS_LIMIT)
  const prev = saveQueues.get(key) ?? Promise.resolve()
  const next = prev
    .then(() => ipc().then(({ saveOutfitsCore }) => saveOutfitsCore(key, snapshot)))
    .catch((e) => console.warn('[outfits] no se pudieron guardar en disco', e))
  saveQueues.set(key, next)
}

function queueOutfitsRemoteSave(accountId: string, list: Outfit[]): void {
  if (typeof window === 'undefined') return
  const key = accountId || 'guest'
  const snapshot = sanitizeOutfitsForRemote(list)
  const prev = remoteQueues.get(key) ?? Promise.resolve()
  const next = prev
    .then(() => remoteStore().then(({ syncOutfitsToStore }) => syncOutfitsToStore(accountId, snapshot)))
    .catch((e) => console.warn('[outfits] no se pudieron guardar en la nube', e))
  remoteQueues.set(key, next)
}

export function saveOutfits(accountId: string, list: Outfit[], opts?: { syncRemote?: boolean }): void {
  writeOutfitsLocal(accountId, list)
  queueOutfitsDiskSave(accountId, list)
  if (opts?.syncRemote !== false) queueOutfitsRemoteSave(accountId, list)
}

/**
 * Carga los looks guardados desde el disco del launcher (Tauri) y los sincroniza
 * con Supabase (/cosmetics/worn). Si la nube tiene looks guardados, se adoptan;
 * si la nube aún no tiene looks pero en local sí hay, se suben automáticamente.
 */
export async function hydrateOutfits(accountId: string): Promise<Outfit[] | null> {
  const key = accountId || 'guest'
  let base: Outfit[] = loadOutfits(accountId)

  if (hasTauri()) {
    try {
      const { loadOutfitsCore } = await ipc()
      const raw = await loadOutfitsCore(key)
      const fromDisk = parseOutfits(raw)
      if (fromDisk.length > 0) {
        base = fromDisk
        writeOutfitsLocal(accountId, fromDisk)
      } else if (base.length > 0) {
        queueOutfitsDiskSave(accountId, base)
      }
    } catch (e) {
      console.warn('[outfits] no se pudieron leer desde disco', e)
    }
  }

  try {
    const { pullOutfitsFromStore } = await remoteStore()
    const pulled = await pullOutfitsFromStore(accountId)
    if (pulled.found && pulled.outfits !== null) {
      const fromRemote = parseOutfits(pulled.outfits)
      if (fromRemote.length > 0) {
        writeOutfitsLocal(accountId, fromRemote)
        queueOutfitsDiskSave(accountId, fromRemote)
        emitOutfitsChanged(accountId)
        return fromRemote
      }
      if (base.length > 0) {
        queueOutfitsRemoteSave(accountId, base)
      }
    } else if (base.length > 0) {
      queueOutfitsRemoteSave(accountId, base)
    }
  } catch (e) {
    console.warn('[outfits] no se pudieron leer desde la nube', e)
  }

  return base
}

/** «Образ N» со свободным номером: после удаления «Образа 2» не появится второй «Образ 3». */
export function nextOutfitName(list: Outfit[]): string {
  const taken = new Set(list.map((o) => o.name))
  let n = list.length + 1
  for (let i = 1; i <= list.length + 1; i++) {
    if (!taken.has(t('Образ {n}', { n: i }))) {
      n = i
      break
    }
  }
  return t('Образ {n}', { n })
}

/** Новый образ в конец ряда. На лимите список не меняется — решает экран. */
export function addOutfit(list: Outfit[], look: Look, id: string = makeId()): Outfit[] {
  if (list.length >= OUTFITS_LIMIT) return list
  return list.concat({
    id,
    name: nextOutfitName(list),
    skin: { ...look.skin },
    cape: look.cape,
    cosmetics: look.cosmetics.map((c) => ({ ...c })),
  })
}

/** Пустое имя не принимаем: безымянную плитку не отличить от соседней. */
export function renameOutfit(list: Outfit[], id: string, name: string): Outfit[] {
  const clean = name.replace(/\s+/g, ' ').trim().slice(0, OUTFIT_NAME_MAX)
  if (!clean) return list
  return list.map((o) => (o.id === id ? { ...o, name: clean } : o))
}

export function removeOutfit(list: Outfit[], id: string): Outfit[] {
  return list.filter((o) => o.id !== id)
}

/**
 * Образ совпадает с тем, что надето: так подсвечивается активный. Порядок
 * косметики не важен — сервер отдаёт надетое в своём порядке.
 */
export function sameLook(o: Look, look: Look): boolean {
  if (o.skin.url !== look.skin.url || o.skin.slim !== look.skin.slim) return false
  if (o.cape !== look.cape) return false
  if (o.cosmetics.length !== look.cosmetics.length) return false
  const mark = (c: OutfitCosmetic) => c.slot + '|' + c.id + '|' + (c.variant ?? '')
  const mine = new Set(o.cosmetics.map(mark))
  return look.cosmetics.every((c) => mine.has(mark(c)))
}

/** Косметика образа, разделённая на то, что можно надеть, и то, чего у игрока нет. */
export function splitWearable(
  list: OutfitCosmetic[],
  canWear: (id: string) => boolean,
): { wear: OutfitCosmetic[]; skipped: OutfitCosmetic[] } {
  const wear: OutfitCosmetic[] = []
  const skipped: OutfitCosmetic[] = []
  for (const c of list) (canWear(c.id) ? wear : skipped).push(c)
  return { wear, skipped }
}

function makeId(): string {
  return Date.now().toString(36) + Math.random().toString(36).slice(2, 7)
}

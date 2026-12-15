import { nickSkinUrl } from './characterStage'
import { loadLocalLook, loadWardrobe, textureVersion } from './gameProfile'
import { lookHint } from './lookHint'
import { lookOwner } from '../state/accounts'
import { detectSlimFromUrl, slimDrawnFromUrl } from './skinArms'
import { answerOr, type Wait } from './lobbyLook'
import { MANNEQUIN_URL, noteBareSkin } from '../state/bareSkin'

/** Скин, плащ и тип рук игрока: то, во что одета фигура на главной до косметики. */
export interface LookSkin {
  skin: string
  slim: boolean
  cape: string | null
}

export const SLIM_DETECT_WAIT_MS = 2500

export async function wornSlim(skin: string, slim: boolean, wait?: Wait): Promise<boolean> {
  if (slim) return true
  return answerOr(
    slimDrawnFromUrl(skin).catch(() => false),
    SLIM_DETECT_WAIT_MS,
    () => false,
    wait,
  )
}

export async function nickLookSkin(nick: string, wait?: Wait): Promise<LookSkin> {
  const skin = nickSkinUrl(nick)
  const slim = await answerOr(
    detectSlimFromUrl(skin).catch(() => false),
    SLIM_DETECT_WAIT_MS,
    () => false,
    wait,
  )
  return { skin, slim, cape: null }
}

export async function loadLookSkin(nick: string, signedIn: boolean): Promise<LookSkin> {
  const owner = lookOwner()
  const applied = lookHint(owner)?.texture
  const local = loadLocalLook(owner)
  if (!signedIn && !applied && !local) return nickLookSkin(nick)
  const wardrobe = applied || !signedIn ? null : await loadWardrobe().catch(() => null)
  const active = applied ?? (local?.skinUrl !== undefined || local?.capeUrl !== undefined ? local : undefined) ?? wardrobe?.active
  const fresh = (u: string) => (textureVersion && !/^(data|blob):/i.test(u) ? u + (u.includes('?') ? '&' : '?') + 'v=' + textureVersion : u)
  const capeUrl = local?.capeUrl !== undefined ? local.capeUrl : active?.capeUrl
  const cape = capeUrl ? fresh(capeUrl) : null
  const skinUrl = local?.skinUrl !== undefined ? local.skinUrl : active?.skinUrl
  const model = local?.model ?? active?.model
  if (active && skinUrl === null) {
    noteBareSkin(true)
    return { skin: MANNEQUIN_URL, slim: false, cape }
  }
  if (skinUrl) noteBareSkin(false)
  if (skinUrl) {
    const skin = fresh(skinUrl)
    return { skin, slim: await wornSlim(skin, model === 'slim'), cape }
  }
  return { ...(await nickLookSkin(nick)), cape }
}

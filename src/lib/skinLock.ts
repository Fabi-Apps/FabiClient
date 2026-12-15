import { loadPlus, loadWardrobe } from './gameProfile'
import { t } from '../i18n'
import { uiChoice } from '../state/confirm'
import { setScreen } from '../state/ui'
import { getMillidaAccount } from '../state/accounts'
import { inTime } from './deadline'
import { STANDARD_SKIN_SIDE, isOrderedSkin, skinLockVerdict, type SkinLockVerdict } from './skinLockRule'

const PROBE_TIMEOUT_MS = 4000

function skinWidth(url: string): Promise<number> {
  return new Promise((resolve) => {
    const img = new Image()
    const timer = setTimeout(() => resolve(0), PROBE_TIMEOUT_MS)
    img.onload = () => {
      clearTimeout(timer)
      resolve(img.naturalWidth)
    }
    img.onerror = () => {
      clearTimeout(timer)
      resolve(0)
    }
    img.src = url
  })
}

interface SkinLock {
  verdict: SkinLockVerdict
  side: number
}

async function readSkinLock(): Promise<SkinLock> {
  const [plus, wardrobe] = await Promise.all([loadPlus(), loadWardrobe()])
  const url = wardrobe.active.skinUrl
  if (plus.active || !url) return { verdict: 'play', side: 0 }
  const orderedSkin = isOrderedSkin(url, wardrobe.items)
  const side = orderedSkin ? 0 : await skinWidth(url)
  return { verdict: skinLockVerdict({ millidaSkin: true, plusActive: plus.active, orderedSkin, skinWidth: side }), side }
}

const LOCK_WAIT_MS = 3_000

let lastLock: { owner: string; lock: SkinLock } | null = null

/** A slow or failed answer never holds Play: the account's last answer stands in, and without one the game starts. */
function skinLockForLaunch(): Promise<SkinLock | null> {
  const owner = getMillidaAccount()?.id ?? ''
  const fresh = readSkinLock().then((lock) => {
    lastLock = { owner, lock }
    return lock
  })
  return inTime(fresh, LOCK_WAIT_MS).catch(() => (lastLock && lastLock.owner === owner ? lastLock.lock : null))
}

export async function warnHdSkinWithoutPlus(_texture: string): Promise<void> {
  return
}

export async function holdLaunchForHdSkin(): Promise<boolean> {
  return false
}

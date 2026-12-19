import { SESSION_EXPIRED_EVENT, api, isUnauthorized } from './api'
import { apiErrorText } from './apiError'
import { hasTauri } from '../ipc/tauri'
import { saveLibraryWallpaper } from '../ipc/commands'
import { showToast } from '../state/ui'
import { useWallpaper } from '../state/wallpaper'
import { LIBRARY_BASE, libraryPath, type OwnWallpaper, type WallpaperCard, type WallpaperPage } from './wallpaperLibFormat'
import type { LibrarySort } from '../components/wallpaperLibStore'
import { t } from '../i18n'

const itemPath = (id: string) => LIBRARY_BASE + '/' + encodeURIComponent(id)

export function onlyInApp(what: string): boolean {
  if (hasTauri()) return false
  showToast(t('{what} — в приложении лаунчера', { what }), 'error')
  return true
}

/** Публичная библиотека фонов доступна без аккаунта. */
export const fetchLibrary = (sort: LibrarySort, q: string, offset: number) =>
  api<WallpaperPage>(libraryPath(sort, q, offset))

/** Личные публикации привязаны к аккаунту Fabi/Millida и отключены. */
export const fetchMine = (): Promise<OwnWallpaper[]> => Promise.resolve([])

export async function installFromLibrary(card: WallpaperCard): Promise<number | null> {
  if (onlyInApp(t('Установка фона'))) return null
  try {
    const file = await saveLibraryWallpaper(card.id)
    useWallpaper.getState().addCustom({ kind: 'image', path: file.path, name: card.name })
  } catch (e) {
    console.error('[wallpapers] install', e)
    showToast(apiErrorText(e, t('Фон не скачался — повтори через минуту')), 'error')
    return null
  }
  try {
    const r = await api<{ downloads?: number }>(itemPath(card.id) + '/installed', { method: 'POST' })
    return typeof r?.downloads === 'number' ? r.downloads : card.downloads + 1
  } catch (e) {
    // The wallpaper is already on disk and set; a lost counter bump is not worth a toast.
    console.warn('[wallpapers] installed counter', e)
    return card.downloads + 1
  }
}

/** Лайки, публикация и удаление требуют аккаунт Fabi/Millida и отключены. */
export async function toggleLike(card: WallpaperCard): Promise<{ liked: boolean; likes: number } | null> {
  void card
  return null
}

export async function publishOwn(path: string, name: string): Promise<boolean> {
  void path
  void name
  return false
}

export async function removeOwn(w: OwnWallpaper): Promise<boolean> {
  void w
  return false
}

// Keep expired-session handling available for public wallpaper responses.
void SESSION_EXPIRED_EVENT
void isUnauthorized

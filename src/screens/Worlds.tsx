import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { Icon } from '../components/Icon'
import { BuildIcon } from '../components/playhub/BuildIcon'
import {
  deleteWorld,
  openWorldFolder,
  worldDetails,
  type Profile,
  type WorldInfo,
} from '../ipc/commands'
import { hasTauri } from '../ipc/tauri'
import { useT } from '../i18n'
import { agoText, fmtSize, LOADER_NAME } from '../lib/format'
import { joinWithAuth, showLaunchError } from '../lib/launch'
import { useProfiles } from '../state/profiles'
import { setScreen, showToast } from '../state/ui'
import '../styles/pixel/servers.css'

function worldIconSrc(raw?: string | null): string | null {
  if (!raw) return null
  const trimmed = raw.trim()
  if (!trimmed) return null
  if (/^data:image\//i.test(trimmed)) return trimmed
  if (/^https?:\/\//i.test(trimmed)) return trimmed
  return 'data:image/png;base64,' + trimmed
}

const MODE_LABEL: Record<string, string> = {
  survival: 'Supervivencia',
  creative: 'Creativo',
  adventure: 'Aventura',
  spectator: 'Espectador',
}

export function Worlds({ on }: { on: boolean }) {
  const t = useT()
  const profiles = useProfiles((s) => s.profiles)
  const [byProfile, setByProfile] = useState<Record<string, WorldInfo[]>>({})
  const [loading, setLoading] = useState(false)
  const [refreshing, setRefreshing] = useState(false)
  const [filterProfile, setFilterProfile] = useState<string>('all')
  const [query, setQuery] = useState('')
  const [confirmDel, setConfirmDel] = useState<{ profile: string; folder: string } | null>(null)
  const aliveRef = useRef(true)

  useEffect(() => {
    aliveRef.current = true
    return () => {
      aliveRef.current = false
    }
  }, [])

  useEffect(() => {
    if (filterProfile !== 'all' && !profiles.some((p) => p.name === filterProfile)) {
      setFilterProfile('all')
    }
  }, [profiles, filterProfile])

  const loadAll = useCallback(
    async (isManual = false) => {
      if (!hasTauri()) {
        setByProfile({})
        return
      }
      if (isManual) setRefreshing(true)
      else setLoading(true)
      const nextMap: Record<string, WorldInfo[]> = {}
      try {
        await Promise.all(
          profiles.map(async (p) => {
            try {
              const list = await worldDetails(p.name)
              nextMap[p.name] = Array.isArray(list)
                ? [...list].sort((a, b) => (b.lastPlayed || 0) - (a.lastPlayed || 0))
                : []
            } catch {
              nextMap[p.name] = []
            }
          }),
        )
        if (!aliveRef.current) return
        setByProfile(nextMap)
      } finally {
        if (aliveRef.current) {
          setLoading(false)
          setRefreshing(false)
        }
      }
    },
    [profiles],
  )

  useEffect(() => {
    if (!on) return
    void loadAll(false)
  }, [on, loadAll])

  const handlePlay = (profileName: string, world: WorldInfo) => {
    if (!hasTauri()) {
      showToast(t('Доступно в приложении'))
      return
    }
    showToast(`Entrando a «${world.name || world.folder}»…`)
    joinWithAuth(profileName, world.folder, null).catch((e) => showLaunchError(e))
  }

  const handleOpenFolder = (profileName: string, folder: string) => {
    if (!hasTauri()) {
      showToast(t('Доступно в приложении'))
      return
    }
    openWorldFolder(profileName, folder).catch((e) => showToast('' + e, 'error'))
  }

  const handleRemove = async (profileName: string, folder: string) => {
    if (!hasTauri()) {
      showToast(t('Доступно в приложении'))
      return
    }
    try {
      await deleteWorld(profileName, folder)
      setByProfile((prev) => ({
        ...prev,
        [profileName]: (prev[profileName] || []).filter((w) => w.folder !== folder),
      }))
      window.dispatchEvent(new Event('m-worlds-changed'))
      setConfirmDel(null)
      showToast('Mundo eliminado', 'ok')
    } catch {
      showToast('No se pudo eliminar el mundo', 'error')
    }
  }

  const copySeed = (seed: string) => {
    navigator.clipboard
      ?.writeText(seed)
      .then(() => showToast('Semilla copiada', 'ok'))
      .catch(() => {})
  }

  const totalCount = useMemo(
    () => profiles.reduce((sum, p) => sum + (byProfile[p.name]?.length || 0), 0),
    [profiles, byProfile],
  )

  const q = query.trim().toLowerCase()

  const visibleGroups = useMemo(() => {
    const selected: Profile[] =
      filterProfile === 'all' ? profiles : profiles.filter((p) => p.name === filterProfile)
    return selected
      .map((profile) => {
        const list = byProfile[profile.name] || []
        const filtered = !q
          ? list
          : list.filter(
              (w) =>
                (w.name || '').toLowerCase().includes(q) ||
                (w.folder || '').toLowerCase().includes(q) ||
                (w.seed || '').toLowerCase().includes(q) ||
                profile.name.toLowerCase().includes(q) ||
                (profile.version || '').toLowerCase().includes(q),
            )
        return { profile, total: list.length, items: filtered }
      })
      .filter((g) => {
        if (filterProfile !== 'all') return true
        return g.items.length > 0
      })
  }, [profiles, filterProfile, byProfile, q])

  const shownCount = useMemo(
    () => visibleGroups.reduce((sum, g) => sum + g.items.length, 0),
    [visibleGroups],
  )

  return (
    <section className={'screen' + (on ? ' on' : '')} id="s-servers">
      <div className="srv-head">
        <div className="srv-head-left">
          <h1>Mis mundos</h1>
          {hasTauri() && totalCount > 0 ? (
            <span className="srv-head-count">
              {q || filterProfile !== 'all' ? `${shownCount} / ${totalCount}` : `${totalCount}`}
            </span>
          ) : null}
        </div>
        {hasTauri() && profiles.length > 0 ? (
          <div className="srv-head-acts">
            <button
              type="button"
              className="btn sm secondary"
              disabled={refreshing || loading}
              onClick={() => void loadAll(true)}
            >
              <Icon id="i-restart" className={'icon' + (refreshing ? ' srv-spin' : '')} />{' '}
              {t('Обновить')}
            </button>
          </div>
        ) : null}
      </div>

      {!hasTauri() ? (
        <div className="srv-empty">
          <span className="srv-empty-ic">
            <Icon id="i-map" />
          </span>
          <b>{t('Доступно в приложении')}</b>
          <span>Abre FabiClient Launcher en escritorio para ver, abrir y entrar directamente a tus mundos guardados.</span>
        </div>
      ) : !profiles.length ? (
        <div className="srv-empty">
          <span className="srv-empty-ic">
            <Icon id="i-map" />
          </span>
          <b>No tienes modpacks ni versiones todavía</b>
          <span>Crea un modpack o una versión para ver tus mundos aquí.</span>
          <button type="button" className="btn sm primary" onClick={() => setScreen('builds')}>
            <Icon id="i-plus" /> Ir a modpacks
          </button>
        </div>
      ) : (
        <>
          <div className="srv-toolbar">
            <div className="srv-filters" role="tablist" aria-label="Filtrar por modpack">
              <button
                type="button"
                role="tab"
                aria-selected={filterProfile === 'all'}
                className={'srv-chip' + (filterProfile === 'all' ? ' on' : '')}
                onClick={() => setFilterProfile('all')}
              >
                <span>{t('Все')}</span>
                <b>{totalCount}</b>
              </button>
              {profiles.map((p) => {
                const count = byProfile[p.name]?.length || 0
                return (
                  <button
                    key={p.name}
                    type="button"
                    role="tab"
                    aria-selected={filterProfile === p.name}
                    className={'srv-chip' + (filterProfile === p.name ? ' on' : '')}
                    title={`${p.name} · ${LOADER_NAME(p)} ${p.version}`}
                    onClick={() => setFilterProfile(p.name)}
                  >
                    <span>{p.name}</span>
                    <b>{count}</b>
                  </button>
                )
              })}
            </div>
            <div className="input sm srv-search">
              <Icon id="i-search" />
              <input
                type="text"
                aria-label={t('Поиск')}
                placeholder="Buscar mundo, carpeta o semilla…"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
              />
              {query ? (
                <button
                  type="button"
                  className="bpg-search-x"
                  aria-label="Limpiar búsqueda"
                  onClick={() => setQuery('')}
                >
                  <Icon id="i-x" />
                </button>
              ) : null}
            </div>
          </div>

          {loading && !Object.keys(byProfile).length ? (
            <div className="srv-empty">
              <span className="spin" />
              <span>Cargando mundos…</span>
            </div>
          ) : visibleGroups.length === 0 ? (
            q ? (
              <div className="srv-empty">
                <span className="srv-empty-ic">
                  <Icon id="i-search" />
                </span>
                <b>No se encontraron mundos</b>
                <span>No hay mundos que coincidan con “{query}”.</span>
                <button type="button" className="btn sm secondary" onClick={() => setQuery('')}>
                  Limpiar búsqueda
                </button>
              </div>
            ) : (
              <div className="srv-empty">
                <span className="srv-empty-ic">
                  <Icon id="i-map" />
                </span>
                <b>Aún no tienes mundos guardados</b>
                <span>Crea un mundo dentro de Minecraft y aparecerá aquí para abrirlo con un clic.</span>
              </div>
            )
          ) : (
            <div className="srv-groups">
              {visibleGroups.map(({ profile, items }) => (
                <section className="srv-group" key={profile.name}>
                  <div className="srv-group-head">
                    <span className="srv-group-icon">
                      <BuildIcon icon={profile.icon} name={profile.name} size={34} />
                    </span>
                    <div className="srv-group-meta">
                      <div className="srv-group-title">
                        <b>{profile.name}</b>
                        <span>
                          {LOADER_NAME(profile)} · {profile.version}
                        </span>
                      </div>
                    </div>
                  </div>

                  {!items.length ? (
                    <div className="srv-group-empty">
                      <span>
                        {q
                          ? 'Sin coincidencias en este modpack.'
                          : 'Este modpack aún no tiene mundos guardados.'}
                      </span>
                    </div>
                  ) : (
                    <div className="srv-list">
                      {items.map((w) => {
                        const iconUrl = worldIconSrc(w.icon)
                        const isConfirmingDel =
                          confirmDel?.profile === profile.name && confirmDel.folder === w.folder
                        const mode = w.hardcore ? 'Hardcore' : MODE_LABEL[w.mode] || w.mode
                        const metaParts = [
                          mode,
                          w.version || '',
                          w.sizeBytes > 0 ? fmtSize(w.sizeBytes) : '',
                          w.lastPlayed > 0 ? agoText(w.lastPlayed) : '',
                        ].filter(Boolean)
                        return (
                          <div className="srv-card" key={`${profile.name}::${w.folder}`}>
                            <span className="srv-favicon">
                              {iconUrl ? (
                                <img src={iconUrl} alt="" draggable={false} />
                              ) : (
                                <Icon id="i-map" />
                              )}
                            </span>
                            <div className="srv-info">
                              <div className="srv-title-row">
                                <b>{w.name || w.folder}</b>
                                {w.seed ? (
                                  <button
                                    type="button"
                                    className="srv-ip-btn"
                                    title="Copiar semilla"
                                    onClick={() => copySeed(w.seed)}
                                  >
                                    <span>{w.seed}</span>
                                    <Icon id="i-copy" />
                                  </button>
                                ) : null}
                              </div>
                              <div className="srv-motd muted">
                                {metaParts.length ? metaParts.join(' · ') : w.folder}
                              </div>
                            </div>
                            <div className="srv-acts">
                              {isConfirmingDel ? (
                                <span className="srv-del-confirm">
                                  <button
                                    type="button"
                                    className="btn sm danger"
                                    onClick={() => void handleRemove(profile.name, w.folder)}
                                  >
                                    {t('Удалить')}
                                  </button>
                                  <button
                                    type="button"
                                    className="btn sm secondary"
                                    onClick={() => setConfirmDel(null)}
                                  >
                                    {t('Отмена')}
                                  </button>
                                </span>
                              ) : (
                                <>
                                  <button
                                    type="button"
                                    className="btn sm primary"
                                    onClick={() => handlePlay(profile.name, w)}
                                  >
                                    <Icon id="i-play" /> {t('Играть')}
                                  </button>
                                  <button
                                    type="button"
                                    className="icon-btn"
                                    aria-label={t('Открыть папку')}
                                    title={t('Открыть папку')}
                                    onClick={() => handleOpenFolder(profile.name, w.folder)}
                                  >
                                    <Icon id="i-folder" />
                                  </button>
                                  <button
                                    type="button"
                                    className="icon-btn del"
                                    aria-label={t('Удалить')}
                                    title={t('Удалить')}
                                    onClick={() =>
                                      setConfirmDel({ profile: profile.name, folder: w.folder })
                                    }
                                  >
                                    <Icon id="i-trash" />
                                  </button>
                                </>
                              )}
                            </div>
                          </div>
                        )
                      })}
                    </div>
                  )}
                </section>
              ))}
            </div>
          )}
        </>
      )}
    </section>
  )
}

import { useCallback, useEffect, useMemo, useRef, useState, type DragEvent, type FormEvent } from 'react'
import { createPortal } from 'react-dom'
import { Icon } from '../components/Icon'
import { BuildIcon } from '../components/playhub/BuildIcon'
import {
  addServer,
  editServer,
  listServers,
  pingServer,
  removeServer,
  reorderServers,
  type PingResult,
  type Profile,
  type ServerEntry,
} from '../ipc/commands'
import { hasTauri } from '../ipc/tauri'
import { useT } from '../i18n'
import { LOADER_NAME } from '../lib/format'
import { joinWithAuth, showLaunchError } from '../lib/launch'
import { useProfiles } from '../state/profiles'
import { useViewPrefs } from '../state/viewPrefs'
import { setScreen, showToast } from '../state/ui'
import '../styles/pixel/servers.css'

const PING_CONCURRENCY = 4

function faviconSrc(raw?: string | null): string | null {
  if (!raw) return null
  const trimmed = raw.trim()
  if (!trimmed) return null
  if (/^data:image\//i.test(trimmed)) return trimmed
  if (/^https?:\/\//i.test(trimmed)) return trimmed
  return 'data:image/png;base64,' + trimmed
}

function normIp(ip: string): string {
  return ip.trim().toLowerCase().replace(/:25565$/, '')
}

function pingOnline(pg: PingResult | null | undefined): boolean {
  return !!(pg && pg.online >= 0 && (pg.max > 0 || pg.online > 0 || pg.version))
}

function stripMcCodes(raw: string): string {
  return raw
    .replace(/§[0-9a-fk-or]/gi, '')
    .replace(/[^\S\r\n]{2,}/g, ' ')
    .replace(/^\s+|\s+$/gm, '')
    .trim()
}

function msTone(ms: number): string {
  if (ms > 0 && ms < 90) return 'good'
  if (ms >= 90 && ms < 200) return 'mid'
  return 'bad'
}

export function Servers({ on }: { on: boolean }) {
  const t = useT()
  const profiles = useProfiles((s) => s.profiles)
  const [byProfile, setByProfile] = useState<Record<string, ServerEntry[]>>({})
  const [pings, setPings] = useState<Record<string, PingResult | null>>({})
  const [loading, setLoading] = useState(false)
  const [refreshing, setRefreshing] = useState(false)
  const showTopServers = useViewPrefs((s) => s.showTopServers)
  const [filterProfile, setFilterProfile] = useState<string>('all')
  const [query, setQuery] = useState('')

  // Create form
  const [showCreate, setShowCreate] = useState(false)
  const [newProfile, setNewProfile] = useState('')
  const [newName, setNewName] = useState('')
  const [newIp, setNewIp] = useState('')
  const [savingCreate, setSavingCreate] = useState(false)

  // Edit state
  const [editing, setEditing] = useState<{ profile: string; oldIp: string } | null>(null)
  const [editName, setEditName] = useState('')
  const [editIp, setEditIp] = useState('')
  const [savingEdit, setSavingEdit] = useState(false)

  // Delete inline confirmation
  const [confirmDel, setConfirmDel] = useState<{ profile: string; ip: string } | null>(null)

  // Custom pixel modpack picker state
  const [pickOpen, setPickOpen] = useState(false)
  const [pickRect, setPickRect] = useState<{ left: number; top: number; width: number } | null>(null)
  const pickBtnRef = useRef<HTMLButtonElement>(null)
  const pickPopRef = useRef<HTMLDivElement>(null)

  // Drag & drop reorder state
  const [dragItem, setDragItem] = useState<{ profile: string; ip: string } | null>(null)
  const [dropTarget, setDropTarget] = useState<{
    profile: string
    ip: string
    pos: 'before' | 'after'
  } | null>(null)
  const reorderBusyRef = useRef(false)

  const aliveRef = useRef(true)
  const pingGenRef = useRef(0)

  useEffect(() => {
    aliveRef.current = true
    return () => {
      aliveRef.current = false
    }
  }, [])

  // Keep selected profile valid when profiles list or top tab visibility changes
  useEffect(() => {
    if (filterProfile === 'top' && !showTopServers) {
      setFilterProfile('all')
    } else if (filterProfile !== 'all' && filterProfile !== 'top' && !profiles.some((p) => p.name === filterProfile)) {
      setFilterProfile('all')
    }
    if (!newProfile && profiles.length) {
      setNewProfile(profiles[0].name)
    } else if (newProfile && !profiles.some((p) => p.name === newProfile)) {
      setNewProfile(profiles[0]?.name || '')
    }
  }, [profiles, filterProfile, newProfile, showTopServers])

  const pingAddresses = useCallback(async (addrs: string[]) => {
    if (!hasTauri() || !addrs.length) return
    const unique = Array.from(new Set(addrs.map((a) => a.trim()).filter(Boolean)))
    if (!unique.length) return
    const gen = ++pingGenRef.current
    setPings((prev) => {
      const next = { ...prev }
      for (const ip of unique) delete next[ip]
      return next
    })
    let cursor = 0
    const worker = async () => {
      while (aliveRef.current && pingGenRef.current === gen) {
        const idx = cursor++
        if (idx >= unique.length) return
        const ip = unique[idx]
        let result: PingResult | null = null
        try {
          result = await pingServer(ip)
        } catch {
          result = null
        }
        if (!aliveRef.current || pingGenRef.current !== gen) return
        setPings((prev) => ({ ...prev, [ip]: result }))
      }
    }
    await Promise.all(
      Array.from({ length: Math.min(PING_CONCURRENCY, unique.length) }, () => worker()),
    )
  }, [])

  const loadAll = useCallback(
    async (isManual = false) => {
      if (!hasTauri()) {
        setByProfile({})
        return
      }
      if (isManual) setRefreshing(true)
      else setLoading(true)
      const nextMap: Record<string, ServerEntry[]> = {}
      const ips: string[] = []
      try {
        await Promise.all(
          profiles.map(async (p) => {
            try {
              const list = await listServers(p.name)
              const safe = Array.isArray(list) ? list : []
              nextMap[p.name] = safe
              for (const s of safe) {
                if (s.ip) ips.push(s.ip)
              }
            } catch {
              nextMap[p.name] = []
            }
          }),
        )
        if (!aliveRef.current) return
        setByProfile(nextMap)
        void pingAddresses(ips)
      } finally {
        if (aliveRef.current) {
          setLoading(false)
          setRefreshing(false)
        }
      }
    },
    [profiles, pingAddresses],
  )

  useEffect(() => {
    if (!on) return
    void loadAll(false)
  }, [on, loadAll])

  const openCreateFor = (profileName?: string) => {
    const target =
      profileName ||
      (filterProfile !== 'all' && filterProfile !== 'top' ? filterProfile : '') ||
      profiles[0]?.name ||
      ''
    setNewProfile(target)
    setNewName('')
    setNewIp('')
    setEditing(null)
    setConfirmDel(null)
    setPickOpen(false)
    setShowCreate(true)
  }

  const updatePickPos = useCallback(() => {
    const el = pickBtnRef.current
    if (!el) return
    const r = el.getBoundingClientRect()
    const desiredW = Math.min(Math.max(r.width, profiles.length > 1 ? 420 : 280), window.innerWidth - 16)
    const left = Math.max(8, Math.min(r.left, window.innerWidth - desiredW - 8))
    const estimatedH = Math.min(340, 44 + Math.ceil(profiles.length / (profiles.length > 1 ? 2 : 1)) * 56)
    const below = r.bottom + 6
    const fitsBelow = below + estimatedH <= window.innerHeight - 8
    const top = fitsBelow ? below : Math.max(8, r.top - estimatedH - 6)
    setPickRect({ left, top, width: desiredW })
  }, [profiles.length])

  useEffect(() => {
    if (!pickOpen) return
    updatePickPos()
    const onDown = (e: MouseEvent) => {
      const target = e.target as Node | null
      if (pickBtnRef.current?.contains(target) || pickPopRef.current?.contains(target)) return
      setPickOpen(false)
    }
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        e.preventDefault()
        e.stopPropagation()
        setPickOpen(false)
        pickBtnRef.current?.focus()
      }
    }
    const onMove = () => updatePickPos()
    document.addEventListener('mousedown', onDown)
    document.addEventListener('keydown', onKey, true)
    window.addEventListener('resize', onMove)
    window.addEventListener('scroll', onMove, true)
    return () => {
      document.removeEventListener('mousedown', onDown)
      document.removeEventListener('keydown', onKey, true)
      window.removeEventListener('resize', onMove)
      window.removeEventListener('scroll', onMove, true)
    }
  }, [pickOpen, updatePickPos])

  useEffect(() => {
    if (!showCreate || !on) setPickOpen(false)
  }, [showCreate, on])

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault()
    const ip = newIp.trim()
    const name = newName.trim() || ip
    if (!ip || !newProfile) return
    if (!hasTauri()) {
      showToast(t('Доступно в приложении'))
      return
    }
    setSavingCreate(true)
    try {
      const updated = await addServer(newProfile, name, ip)
      setByProfile((prev) => ({ ...prev, [newProfile]: Array.isArray(updated) ? updated : [] }))
      window.dispatchEvent(new Event('m-servers-changed'))
      setShowCreate(false)
      setNewName('')
      setNewIp('')
      showToast('Servidor añadido', 'ok')
      void pingAddresses([ip])
    } catch {
      showToast('No se pudo añadir el servidor', 'error')
    } finally {
      setSavingCreate(false)
    }
  }

  const startEdit = (profileName: string, entry: ServerEntry) => {
    setShowCreate(false)
    setConfirmDel(null)
    setEditing({ profile: profileName, oldIp: entry.ip })
    setEditName(entry.name || '')
    setEditIp(entry.ip || '')
  }

  const handleEdit = async (e: FormEvent) => {
    e.preventDefault()
    if (!editing) return
    const ip = editIp.trim()
    const name = editName.trim() || ip
    if (!ip) return
    if (!hasTauri()) {
      showToast(t('Доступно в приложении'))
      return
    }
    setSavingEdit(true)
    try {
      const updated = await editServer(editing.profile, editing.oldIp, name, ip)
      setByProfile((prev) => ({
        ...prev,
        [editing.profile]: Array.isArray(updated) ? updated : [],
      }))
      window.dispatchEvent(new Event('m-servers-changed'))
      setEditing(null)
      showToast('Servidor actualizado', 'ok')
      void pingAddresses([ip])
    } catch {
      showToast('No se pudo guardar el servidor', 'error')
    } finally {
      setSavingEdit(false)
    }
  }

  const handleRemove = async (profileName: string, ip: string) => {
    if (!hasTauri()) {
      showToast(t('Доступно в приложении'))
      return
    }
    try {
      const updated = await removeServer(profileName, ip)
      setByProfile((prev) => ({
        ...prev,
        [profileName]: Array.isArray(updated) ? updated : [],
      }))
      window.dispatchEvent(new Event('m-servers-changed'))
      setConfirmDel(null)
      showToast('Servidor eliminado', 'ok')
    } catch {
      showToast('No se pudo eliminar el servidor', 'error')
    }
  }

  const persistOrder = async (profileName: string, nextList: ServerEntry[], prevList: ServerEntry[]) => {
    if (reorderBusyRef.current) return
    setByProfile((prev) => ({ ...prev, [profileName]: nextList }))
    if (!hasTauri()) return
    reorderBusyRef.current = true
    try {
      const saved = await reorderServers(
        profileName,
        nextList.map((s) => s.ip),
      )
      if (aliveRef.current && Array.isArray(saved) && saved.length) {
        setByProfile((prev) => ({ ...prev, [profileName]: saved }))
        window.dispatchEvent(new Event('m-servers-changed'))
      }
    } catch {
      if (aliveRef.current) {
        setByProfile((prev) => ({ ...prev, [profileName]: prevList }))
        showToast('No se pudo guardar el orden', 'error')
      }
    } finally {
      reorderBusyRef.current = false
    }
  }

  const handleDragStart = (e: DragEvent<HTMLDivElement>, profileName: string, ip: string) => {
    setDragItem({ profile: profileName, ip })
    e.dataTransfer.effectAllowed = 'move'
    try {
      e.dataTransfer.setData('text/plain', `${profileName}::${ip}`)
    } catch {
      // Ignore if dataTransfer is restricted
    }
  }

  const handleDragOver = (e: DragEvent<HTMLDivElement>, profileName: string, ip: string) => {
    if (!dragItem || dragItem.profile !== profileName || normIp(dragItem.ip) === normIp(ip)) return
    e.preventDefault()
    e.dataTransfer.dropEffect = 'move'
    const rect = e.currentTarget.getBoundingClientRect()
    const pos: 'before' | 'after' = e.clientY < rect.top + rect.height / 2 ? 'before' : 'after'
    setDropTarget((prev) =>
      prev && prev.profile === profileName && prev.ip === ip && prev.pos === pos
        ? prev
        : { profile: profileName, ip, pos },
    )
  }

  const handleDrop = (e: DragEvent<HTMLDivElement>, profileName: string, targetIp: string) => {
    e.preventDefault()
    const dragging = dragItem
    const target = dropTarget
    setDragItem(null)
    setDropTarget(null)
    if (!dragging || dragging.profile !== profileName) return
    const current = byProfile[profileName] || []
    const fromIdx = current.findIndex((s) => normIp(s.ip) === normIp(dragging.ip))
    const toIdxBase = current.findIndex((s) => normIp(s.ip) === normIp(targetIp))
    if (fromIdx < 0 || toIdxBase < 0 || fromIdx === toIdxBase) return
    const next = current.slice()
    const [moved] = next.splice(fromIdx, 1)
    const adjusted = current.findIndex((s) => normIp(s.ip) === normIp(targetIp))
    const pos = target?.pos || 'before'
    let insertIdx = next.findIndex((s) => normIp(s.ip) === normIp(targetIp))
    if (insertIdx < 0) insertIdx = adjusted
    if (pos === 'after') insertIdx += 1
    next.splice(Math.max(0, Math.min(insertIdx, next.length)), 0, moved)
    void persistOrder(profileName, next, current)
  }

  const handleDragEnd = () => {
    setDragItem(null)
    setDropTarget(null)
  }

  const handleJoin = (profileName: string, entry: ServerEntry) => {
    if (!hasTauri()) {
      showToast(t('Доступно в приложении'))
      return
    }
    showToast(`Conectando a ${entry.ip}…`)
    joinWithAuth(profileName, null, entry.ip, entry.name).catch((e) => showLaunchError(e))
  }

  const copyAddress = (ip: string) => {
    navigator.clipboard
      ?.writeText(ip)
      .then(() => showToast('Dirección copiada', 'ok'))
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
          : list.filter((s) => {
              const motd = (pings[s.ip]?.motd || '').toLowerCase()
              return (
                (s.name || '').toLowerCase().includes(q) ||
                (s.ip || '').toLowerCase().includes(q) ||
                motd.includes(q) ||
                profile.name.toLowerCase().includes(q) ||
                (profile.version || '').toLowerCase().includes(q)
              )
            })
        return { profile, total: list.length, items: filtered }
      })
      .filter((g) => {
        if (filterProfile !== 'all') return true
        if (q) return g.items.length > 0
        return g.items.length > 0
      })
  }, [profiles, filterProfile, byProfile, q, pings])

  const uniqueTotal = useMemo(() => {
    const seen = new Set<string>()
    for (const p of profiles) {
      for (const s of byProfile[p.name] || []) {
        if (s.ip) seen.add(normIp(s.ip))
      }
    }
    return seen.size
  }, [profiles, byProfile])

  const topItems = useMemo(() => {
    const seen = new Set<string>()
    const list: { profile: Profile; srv: ServerEntry }[] = []
    for (const profile of profiles) {
      for (const srv of byProfile[profile.name] || []) {
        const key = normIp(srv.ip || '')
        if (!key || seen.has(key)) continue
        const motd = (pings[srv.ip]?.motd || '').toLowerCase()
        if (
          q &&
          !(
            (srv.name || '').toLowerCase().includes(q) ||
            (srv.ip || '').toLowerCase().includes(q) ||
            motd.includes(q) ||
            profile.name.toLowerCase().includes(q) ||
            (profile.version || '').toLowerCase().includes(q)
          )
        ) {
          continue
        }
        seen.add(key)
        list.push({ profile, srv })
      }
    }
    return list.sort((a, b) => {
      const pa = pings[a.srv.ip]
      const pb = pings[b.srv.ip]
      const oa = pingOnline(pa)
      const ob = pingOnline(pb)
      if (oa !== ob) return oa ? -1 : 1
      const diff = (pb?.online ?? -1) - (pa?.online ?? -1)
      if (diff !== 0) return diff
      const ma = pa?.ms && pa.ms > 0 ? pa.ms : Number.MAX_SAFE_INTEGER
      const mb = pb?.ms && pb.ms > 0 ? pb.ms : Number.MAX_SAFE_INTEGER
      return ma - mb
    })
  }, [profiles, byProfile, pings, q])

  const isTopView = filterProfile === 'top' && showTopServers

  const shownCount = useMemo(
    () => (isTopView ? topItems.length : visibleGroups.reduce((sum, g) => sum + g.items.length, 0)),
    [isTopView, topItems.length, visibleGroups],
  )

  return (
    <section className={'screen' + (on ? ' on' : '')} id="s-servers">
      <div className="srv-head">
        <div className="srv-head-left">
          <h1>{t('Серверы')}</h1>
          {hasTauri() && totalCount > 0 ? (
            <span className="srv-head-count">
              {isTopView
                ? `${topItems.length}`
                : q || filterProfile !== 'all'
                  ? `${shownCount} / ${totalCount}`
                  : `${totalCount}`}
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
            <button
              type="button"
              className="btn sm primary"
              onClick={() => openCreateFor()}
            >
              <Icon id="i-plus" /> {t('Добавить сервер')}
            </button>
          </div>
        ) : null}
      </div>

      {!hasTauri() ? (
        <div className="srv-empty">
          <span className="srv-empty-ic">
            <Icon id="i-server" />
          </span>
          <b>{t('Доступно в приложении')}</b>
          <span>
            Abre FabiClient Launcher en escritorio para ver, editar, crear y probar los servidores guardados en cada modpack o versión.
          </span>
        </div>
      ) : !profiles.length ? (
        <div className="srv-empty">
          <span className="srv-empty-ic">
            <Icon id="i-server" />
          </span>
          <b>No tienes modpacks ni versiones todavía</b>
          <span>Crea un modpack o una versión para añadir servidores y entrar directamente desde aquí.</span>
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
              {showTopServers ? (
                <button
                  type="button"
                  role="tab"
                  aria-selected={isTopView}
                  className={'srv-chip srv-chip-top' + (isTopView ? ' on' : '')}
                  onClick={() => setFilterProfile('top')}
                >
                  <span>{t('Топ')}</span>
                  <b>{uniqueTotal}</b>
                </button>
              ) : null}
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
                placeholder="Buscar servidor, IP o MOTD…"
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

          {showCreate ? (
            <form className="srv-create-card" onSubmit={handleCreate}>
              <div className="srv-create-head">
                <b>{t('Добавить сервер')}</b>
                <button
                  type="button"
                  className="icon-btn"
                  aria-label={t('Отмена')}
                  onClick={() => setShowCreate(false)}
                >
                  <Icon id="i-x" />
                </button>
              </div>
              <div className="srv-form-grid">
                <div className="srv-field">
                  <label htmlFor="srvNewProfile">Modpack / versión</label>
                  <div className="srv-pick">
                    {(() => {
                      const activeProfile = profiles.find((p) => p.name === newProfile) || profiles[0]
                      return (
                        <button
                          ref={pickBtnRef}
                          id="srvNewProfile"
                          type="button"
                          className="srv-pick-btn"
                          aria-haspopup="listbox"
                          aria-expanded={pickOpen}
                          onClick={() => setPickOpen((v) => !v)}
                        >
                          {activeProfile ? (
                            <>
                              <span className="srv-pick-icon">
                                <BuildIcon
                                  icon={activeProfile.icon}
                                  name={activeProfile.name}
                                  size={24}
                                />
                              </span>
                              <span className="srv-pick-text">
                                <span className="srv-pick-name">{activeProfile.name}</span>
                                <span className="srv-pick-sub">
                                  {LOADER_NAME(activeProfile)} · {activeProfile.version}
                                </span>
                              </span>
                            </>
                          ) : (
                            <span className="srv-pick-text">
                              <span className="srv-pick-name">Elegir versión</span>
                            </span>
                          )}
                          <Icon id="i-chev-d" className="icon srv-pick-chev" />
                        </button>
                      )
                    })()}
                  </div>
                </div>
                <div className="srv-field">
                  <label htmlFor="srvNewName">{t('Название')}</label>
                  <div className="input sm">
                    <input
                      id="srvNewName"
                      type="text"
                      placeholder="Mi servidor (opcional)"
                      value={newName}
                      onChange={(e) => setNewName(e.target.value)}
                    />
                  </div>
                </div>
                <div className="srv-field">
                  <label htmlFor="srvNewIp">{t('Адрес сервера')}</label>
                  <div className="input sm">
                    <input
                      id="srvNewIp"
                      type="text"
                      placeholder="mc.ejemplo.net"
                      value={newIp}
                      onChange={(e) => setNewIp(e.target.value)}
                      required
                    />
                  </div>
                </div>
                <div className="srv-form-acts">
                  <button
                    type="button"
                    className="btn sm secondary"
                    onClick={() => setShowCreate(false)}
                  >
                    {t('Отмена')}
                  </button>
                  <button
                    type="submit"
                    className="btn sm primary"
                    disabled={savingCreate || !newIp.trim() || !newProfile}
                  >
                    <Icon id="i-plus" /> {t('Сохранить')}
                  </button>
                </div>
              </div>
            </form>
          ) : null}

          {loading && !Object.keys(byProfile).length ? (
            <div className="srv-empty">
              <span className="spin" />
              <span>Cargando servidores…</span>
            </div>
          ) : isTopView ? (
            topItems.length === 0 ? (
              q ? (
                <div className="srv-empty">
                  <span className="srv-empty-ic">
                    <Icon id="i-search" />
                  </span>
                  <b>No se encontraron servidores</b>
                  <span>No hay servidores que coincidan con “{query}”.</span>
                  <button type="button" className="btn sm secondary" onClick={() => setQuery('')}>
                    Limpiar búsqueda
                  </button>
                </div>
              ) : (
                <div className="srv-empty">
                  <span className="srv-empty-ic">
                    <Icon id="i-server" />
                  </span>
                  <b>Aún no tienes servidores añadidos</b>
                  <span>Añade servidores a tus modpacks para verlos ordenados aquí por jugadores en línea.</span>
                  <button type="button" className="btn sm primary" onClick={() => openCreateFor()}>
                    <Icon id="i-plus" /> {t('Добавить сервер')}
                  </button>
                </div>
              )
            ) : (
              <div className="srv-list">
                {topItems.map(({ profile, srv }, idx) => {
                  const pg = pings[srv.ip]
                  const hasPing = Object.prototype.hasOwnProperty.call(pings, srv.ip)
                  const online = pingOnline(pg)
                  const iconUrl = faviconSrc(pg?.favicon || srv.icon)
                  const rank = idx + 1
                  return (
                    <div className="srv-card" key={`top::${normIp(srv.ip)}`}>
                      <span className={'srv-rank' + (rank <= 3 ? ` r${rank}` : '')}>#{rank}</span>
                      <span className="srv-favicon">
                        {iconUrl ? (
                          <img src={iconUrl} alt="" draggable={false} />
                        ) : (
                          <Icon id="i-server" />
                        )}
                      </span>
                      <div className="srv-info">
                        <div className="srv-title-row">
                          <b>
                            {srv.name || srv.ip}
                            <span
                              className={
                                'srv-ping-dot ' +
                                (!hasPing ? 'loading' : online ? 'on' : 'off')
                              }
                              title={
                                !hasPing
                                  ? 'Comprobando…'
                                  : online
                                    ? 'En línea'
                                    : 'Sin respuesta'
                              }
                            />
                          </b>
                          <button
                            type="button"
                            className="srv-ip-btn"
                            title={t('Копировать')}
                            onClick={() => copyAddress(srv.ip)}
                          >
                            <span>{srv.ip}</span>
                            <Icon id="i-copy" />
                          </button>
                          <span className="srv-ver" title={profile.name}>
                            {profile.name}
                          </span>
                        </div>
                        {online && pg?.motd ? (
                          <div className="srv-motd">{stripMcCodes(pg.motd) || pg.motd}</div>
                        ) : !hasPing ? (
                          <div className="srv-motd muted">Comprobando estado y MOTD…</div>
                        ) : online ? (
                          <div className="srv-motd muted">Sin MOTD</div>
                        ) : (
                          <div className="srv-motd muted">No responde</div>
                        )}
                      </div>
                      {online && pg ? (
                        <div className="srv-stats">
                          <span className="srv-players">
                            {pg.online}/{pg.max}
                          </span>
                          <span className="srv-meta-row">
                            {pg.ms > 0 ? (
                              <span className={'srv-ms ' + msTone(pg.ms)}>{pg.ms} ms</span>
                            ) : null}
                            {pg.version ? (
                              <span className="srv-ver" title={pg.version}>
                                {pg.version}
                              </span>
                            ) : null}
                          </span>
                        </div>
                      ) : null}
                      <div className="srv-acts">
                        <button
                          type="button"
                          className="btn sm primary"
                          onClick={() => handleJoin(profile.name, srv)}
                        >
                          <Icon id="i-play" /> {t('Играть')}
                        </button>
                      </div>
                    </div>
                  )
                })}
              </div>
            )
          ) : visibleGroups.length === 0 ? (
            q ? (
              <div className="srv-empty">
                <span className="srv-empty-ic">
                  <Icon id="i-search" />
                </span>
                <b>No se encontraron servidores</b>
                <span>No hay servidores que coincidan con “{query}”.</span>
                <button type="button" className="btn sm secondary" onClick={() => setQuery('')}>
                  Limpiar búsqueda
                </button>
              </div>
            ) : (
              <div className="srv-empty">
                <span className="srv-empty-ic">
                  <Icon id="i-server" />
                </span>
                <b>Aún no tienes servidores añadidos</b>
                <span>Añade un servidor a cualquiera de tus modpacks o versiones para ver su MOTD, estado y entrar con un clic.</span>
                <button type="button" className="btn sm primary" onClick={() => openCreateFor()}>
                  <Icon id="i-plus" /> {t('Добавить сервер')}
                </button>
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
                    <button
                      type="button"
                      className="btn sm secondary"
                      onClick={() => openCreateFor(profile.name)}
                    >
                      <Icon id="i-plus" /> Añadir aquí
                    </button>
                  </div>

                  {!items.length ? (
                    <div className="srv-group-empty">
                      <span>
                        {q
                          ? 'Sin coincidencias en este modpack.'
                          : 'Este modpack aún no tiene servidores guardados.'}
                      </span>
                      {!q ? (
                        <button
                          type="button"
                          className="btn sm secondary"
                          onClick={() => openCreateFor(profile.name)}
                        >
                          <Icon id="i-plus" /> {t('Добавить сервер')}
                        </button>
                      ) : null}
                    </div>
                  ) : (
                    <div className="srv-list">
                      {items.map((srv) => {
                        const isEditing =
                          editing?.profile === profile.name &&
                          normIp(editing.oldIp) === normIp(srv.ip)
                        const isConfirmingDel =
                          confirmDel?.profile === profile.name &&
                          normIp(confirmDel.ip) === normIp(srv.ip)
                        const canReorder = !q && items.length > 1 && !isEditing
                        const isDragging =
                          dragItem?.profile === profile.name &&
                          normIp(dragItem.ip) === normIp(srv.ip)
                        const dropPos =
                          dropTarget?.profile === profile.name &&
                          normIp(dropTarget.ip) === normIp(srv.ip)
                            ? dropTarget.pos
                            : null
                        const pg = pings[srv.ip]
                        const hasPing = Object.prototype.hasOwnProperty.call(pings, srv.ip)
                        const online = pingOnline(pg)
                        const iconUrl = faviconSrc(pg?.favicon || srv.icon)

                        if (isEditing) {
                          return (
                            <div className="srv-card editing" key={`${profile.name}::${srv.ip}`}>
                              <form className="srv-edit-form" onSubmit={handleEdit}>
                                <div className="srv-field">
                                  <label>{t('Название')}</label>
                                  <div className="input sm">
                                    <input
                                      type="text"
                                      placeholder="Nombre del servidor"
                                      value={editName}
                                      onChange={(e) => setEditName(e.target.value)}
                                    />
                                  </div>
                                </div>
                                <div className="srv-field">
                                  <label>{t('Адрес сервера')}</label>
                                  <div className="input sm">
                                    <input
                                      type="text"
                                      placeholder="mc.ejemplo.net"
                                      value={editIp}
                                      onChange={(e) => setEditIp(e.target.value)}
                                      required
                                    />
                                  </div>
                                </div>
                                <div className="srv-form-acts">
                                  <button
                                    type="button"
                                    className="btn sm secondary"
                                    onClick={() => setEditing(null)}
                                  >
                                    {t('Отмена')}
                                  </button>
                                  <button
                                    type="submit"
                                    className="btn sm primary"
                                    disabled={savingEdit || !editIp.trim()}
                                  >
                                    <Icon id="i-check" /> {t('Сохранить')}
                                  </button>
                                </div>
                              </form>
                            </div>
                          )
                        }

                        return (
                          <div
                            className={
                              'srv-card' +
                              (isDragging ? ' is-dragging' : '') +
                              (dropPos === 'before'
                                ? ' is-drop-before'
                                : dropPos === 'after'
                                  ? ' is-drop-after'
                                  : '')
                            }
                            key={`${profile.name}::${srv.ip}`}
                            draggable={canReorder}
                            onDragStart={
                              canReorder
                                ? (e) => handleDragStart(e, profile.name, srv.ip)
                                : undefined
                            }
                            onDragOver={
                              canReorder
                                ? (e) => handleDragOver(e, profile.name, srv.ip)
                                : undefined
                            }
                            onDrop={
                              canReorder ? (e) => handleDrop(e, profile.name, srv.ip) : undefined
                            }
                            onDragEnd={handleDragEnd}
                          >
                            {canReorder ? (
                              <span className="srv-drag-grip" aria-hidden="true" title="Arrastra para reordenar">
                                <i /><i /><i /><i /><i /><i />
                              </span>
                            ) : null}

                            <span className="srv-favicon">
                              {iconUrl ? (
                                <img src={iconUrl} alt="" draggable={false} />
                              ) : (
                                <Icon id="i-server" />
                              )}
                            </span>

                            <div className="srv-info">
                              <div className="srv-title-row">
                                <b>
                                  {srv.name || srv.ip}
                                  <span
                                    className={
                                      'srv-ping-dot ' +
                                      (!hasPing ? 'loading' : online ? 'on' : 'off')
                                    }
                                    title={
                                      !hasPing
                                        ? 'Comprobando…'
                                        : online
                                          ? 'En línea'
                                          : 'Sin respuesta'
                                    }
                                  />
                                </b>
                                <button
                                  type="button"
                                  className="srv-ip-btn"
                                  title={t('Копировать')}
                                  onClick={() => copyAddress(srv.ip)}
                                >
                                  <span>{srv.ip}</span>
                                  <Icon id="i-copy" />
                                </button>
                              </div>

                              {online && pg?.motd ? (
                                <div className="srv-motd">{stripMcCodes(pg.motd) || pg.motd}</div>
                              ) : !hasPing ? (
                                <div className="srv-motd muted">Comprobando estado y MOTD…</div>
                              ) : online ? (
                                <div className="srv-motd muted">Sin MOTD</div>
                              ) : (
                                <div className="srv-motd muted">No responde</div>
                              )}
                            </div>

                            {online && pg ? (
                              <div className="srv-stats">
                                <span className="srv-players">
                                  {pg.online}/{pg.max}
                                </span>
                                <span className="srv-meta-row">
                                  {pg.ms > 0 ? (
                                    <span className={'srv-ms ' + msTone(pg.ms)}>{pg.ms} ms</span>
                                  ) : null}
                                  {pg.version ? (
                                    <span className="srv-ver" title={pg.version}>
                                      {pg.version}
                                    </span>
                                  ) : null}
                                </span>
                              </div>
                            ) : null}

                            <div className="srv-acts">
                              {isConfirmingDel ? (
                                <span className="srv-del-confirm">
                                  <button
                                    type="button"
                                    className="btn sm danger"
                                    onClick={() => void handleRemove(profile.name, srv.ip)}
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
                                    onClick={() => handleJoin(profile.name, srv)}
                                  >
                                    <Icon id="i-play" /> {t('Играть')}
                                  </button>
                                  <button
                                    type="button"
                                    className="icon-btn"
                                    aria-label={t('Изменить')}
                                    title={t('Изменить')}
                                    onClick={() => startEdit(profile.name, srv)}
                                  >
                                    <Icon id="i-edit" />
                                  </button>
                                  <button
                                    type="button"
                                    className="icon-btn del"
                                    aria-label={t('Удалить')}
                                    title={t('Удалить')}
                                    onClick={() =>
                                      setConfirmDel({ profile: profile.name, ip: srv.ip })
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
      {pickOpen && pickRect
        ? createPortal(
            <div
              ref={pickPopRef}
              className="mk-menu srv-pick-pop"
              role="listbox"
              aria-label="Modpack / versión"
              style={{
                left: pickRect.left,
                top: pickRect.top,
                width: pickRect.width,
              }}
            >
              <div className="srv-pick-cap">Modpack / versión</div>
              <div className={'srv-pick-grid' + (profiles.length <= 1 ? ' single' : '')}>
                {profiles.map((p) => {
                  const selected = p.name === newProfile
                  const count = byProfile[p.name]?.length || 0
                  return (
                    <button
                      key={p.name}
                      type="button"
                      role="option"
                      aria-selected={selected}
                      className="srv-pick-tile"
                      onClick={() => {
                        setNewProfile(p.name)
                        setPickOpen(false)
                        pickBtnRef.current?.focus()
                      }}
                    >
                      <span className="srv-pick-tile-ic">
                        <BuildIcon icon={p.icon} name={p.name} size={30} />
                      </span>
                      <span className="srv-pick-tile-meta">
                        <span className="srv-pick-tile-name">{p.name}</span>
                        <span className="srv-pick-tile-sub">
                          {LOADER_NAME(p)} · {p.version}
                        </span>
                      </span>
                      <span className="srv-pick-tile-cnt">{count}</span>
                    </button>
                  )
                })}
              </div>
            </div>,
            document.body,
          )
        : null}
    </section>
  )
}

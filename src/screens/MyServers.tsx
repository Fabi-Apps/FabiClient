import { useCallback, useEffect, useMemo, useState } from 'react'
import { Icon } from '../components/Icon'
import { hasTauri } from '../ipc/tauri'
import { addServer, editServer, listServers, pingServer, removeServer, type ServerEntry } from '../ipc/commands'
import { useProfiles } from '../state/profiles'
import { usePlayStats } from '../state/playStats'
import { setScreen, showToast } from '../state/ui'
import { quickJoin } from '../lib/joinServer'
import { joinWithAuth, showLaunchError } from '../lib/launch'
import { fmtPlaytime } from '../lib/format'
import { useT } from '../i18n'
import '../styles/pixel/myservers.css'

export interface SavedServerItem {
  name: string
  ip: string
  icon?: string | null
  profiles: string[]
  playSeconds: number
  lastPlayed?: number
  pingMs?: number | null
  isOnline?: boolean | null
}

const LOCAL_KEY = 'm-saved-servers'
const ICON_CACHE_KEY = 'm-server-icons'

function normalizeIcon(raw?: string | null): string | null {
  if (!raw || typeof raw !== 'string') return null
  const s = raw.trim()
  if (!s) return null
  return s.startsWith('data:') ? s : `data:image/png;base64,${s}`
}

function readIconCache(): Record<string, string> {
  try {
    const raw = localStorage.getItem(ICON_CACHE_KEY)
    if (!raw) return {}
    const parsed = JSON.parse(raw)
    return parsed && typeof parsed === 'object' ? parsed : {}
  } catch {
    return {}
  }
}

function writeIconCache(map: Record<string, string>) {
  try {
    localStorage.setItem(ICON_CACHE_KEY, JSON.stringify(map))
  } catch {}
}

function readLocalSaved(): ServerEntry[] {
  try {
    const raw = localStorage.getItem(LOCAL_KEY)
    if (!raw) return []
    const parsed = JSON.parse(raw)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

function writeLocalSaved(list: ServerEntry[]) {
  try {
    localStorage.setItem(LOCAL_KEY, JSON.stringify(list))
  } catch {}
}

const normalizeIp = (ip: string) => ip.trim().toLowerCase().replace(/:25565$/, '')

export function MyServers({ on }: { on?: boolean }) {
  const t = useT()
  const profiles = useProfiles((s) => s.profiles)
  const selectedProfile = useProfiles((s) => s.selected)
  const playStats = usePlayStats((s) => s.stats.servers)
  const [servers, setServers] = useState<SavedServerItem[]>([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [showAddForm, setShowAddForm] = useState(false)
  const [newIp, setNewIp] = useState('')
  const [newName, setNewName] = useState('')
  const [targetProfile, setTargetProfile] = useState<string>('')
  const [pingMap, setPingMap] = useState<Record<string, { ms: number; online: boolean; favicon?: string | null }>>({})
  const [iconCache, setIconCache] = useState<Record<string, string>>(() => readIconCache())
  const [editingKey, setEditingKey] = useState<string | null>(null)
  const [editName, setEditName] = useState('')
  const [editIp, setEditIp] = useState('')
  const [brokenIcons, setBrokenIcons] = useState<Record<string, boolean>>({})

  // Actualizar perfil objetivo cuando cambian los perfiles
  useEffect(() => {
    if (selectedProfile && profiles.some((p) => p.name === selectedProfile)) {
      setTargetProfile(selectedProfile)
    } else if (profiles.length) {
      setTargetProfile(profiles[0]!.name)
    }
  }, [selectedProfile, profiles])

  const loadAll = useCallback(async () => {
    setLoading(true)
    const map = new Map<string, SavedServerItem>()

    // 1. Cargar servidores de servers.dat en cada perfil de Minecraft (Tauri)
    if (hasTauri() && profiles.length) {
      for (const p of profiles) {
        try {
          const list = await listServers(p.name)
          if (Array.isArray(list)) {
            for (const s of list) {
              const key = normalizeIp(s.ip)
              if (!key) continue
              const icon = normalizeIcon(s.icon)
              const existing = map.get(key)
              if (existing) {
                if (!existing.profiles.includes(p.name)) {
                  existing.profiles.push(p.name)
                }
                if (!existing.icon && icon) existing.icon = icon
              } else {
                map.set(key, {
                  name: s.name || s.ip,
                  ip: s.ip,
                  icon,
                  profiles: [p.name],
                  playSeconds: 0,
                })
              }
            }
          }
        } catch {
          // Ignorar errores de perfiles sin archivo de servidores
        }
      }
    }

    // 2. Cargar servidores guardados localmente
    const local = readLocalSaved()
    for (const s of local) {
      const key = normalizeIp(s.ip)
      if (!key) continue
      const existing = map.get(key)
      if (!existing) {
        map.set(key, {
          name: s.name || s.ip,
          ip: s.ip,
          profiles: [],
          playSeconds: 0,
        })
      }
    }

    // 3. Vincular estadísticas de juego (horas / minutos jugados)
    for (const stat of playStats) {
      const key = normalizeIp(stat.key)
      const existing = map.get(key)
      if (existing) {
        existing.playSeconds = stat.seconds
        existing.lastPlayed = stat.last
        if (!existing.name || existing.name === existing.ip) {
          if (stat.label) existing.name = stat.label
        }
      } else {
        // También incluir servidores con tiempo jugado como servidores recientes conocidos
        map.set(key, {
          name: stat.label || stat.key,
          ip: stat.key,
          profiles: [],
          playSeconds: stat.seconds,
          lastPlayed: stat.last,
        })
      }
    }

    const arr = Array.from(map.values())
    // Ordenar: primero los que tienen tiempo de juego reciente, luego alfabético
    arr.sort((a, b) => (b.playSeconds || 0) - (a.playSeconds || 0) || a.name.localeCompare(b.name))
    setServers(arr)
    setLoading(false)

    // 4. Ping en segundo plano a todos los servidores (si estamos en Tauri)
    if (hasTauri() && arr.length) {
      const queue = arr.slice()
      const workers = Array.from({ length: Math.min(6, queue.length) }, async () => {
        while (queue.length) {
          const s = queue.shift()
          if (!s) break
          const key = normalizeIp(s.ip)
          try {
            const res = await pingServer(s.ip)
            const favicon = normalizeIcon(res?.favicon)
            if (favicon) {
              setIconCache((prev) => {
                if (prev[key] === favicon) return prev
                const next = { ...prev, [key]: favicon }
                writeIconCache(next)
                return next
              })
              setBrokenIcons((prev) => (prev[key] ? { ...prev, [key]: false } : prev))
            }
            setPingMap((prev) => ({
              ...prev,
              [key]: {
                ms: res?.ms ?? 0,
                online: typeof res?.online === 'number',
                favicon,
              },
            }))
          } catch {
            setPingMap((prev) => ({
              ...prev,
              [key]: { ms: 0, online: false },
            }))
          }
        }
      })
      void Promise.all(workers)
    }
  }, [profiles, playStats])

  useEffect(() => {
    if (on !== false) {
      void loadAll()
    }
  }, [on, loadAll])

  const handleJoin = async (s: SavedServerItem) => {
    showToast(t('Подключаемся к {address}…', { address: s.ip }))
    const target = s.profiles[0] || targetProfile || selectedProfile
    if (target && hasTauri()) {
      try {
        await joinWithAuth(target, null, s.ip, s.name)
        return
      } catch (e) {
        console.warn('[myservers] direct join failed, trying quickJoin:', e)
      }
    }
    quickJoin(s.ip, s.name).catch((e) => showLaunchError(e))
  }

  const handleAddServer = async (e: React.FormEvent) => {
    e.preventDefault()
    const ip = newIp.trim()
    const name = newName.trim() || ip
    if (!ip) return

    // Guardar en servers.dat del perfil si hay Tauri y un perfil objetivo
    if (hasTauri() && targetProfile) {
      try {
        await addServer(targetProfile, name, ip)
      } catch (err) {
        console.warn('[myservers] addServer to profile failed:', err)
      }
    }

    // Guardar también en localStorage
    const local = readLocalSaved()
    if (!local.some((x) => normalizeIp(x.ip) === normalizeIp(ip))) {
      local.push({ name, ip })
      writeLocalSaved(local)
    }

    setNewIp('')
    setNewName('')
    setShowAddForm(false)
    showToast(t('Сервер добавлен'), 'ok')
    void loadAll()
  }

  const startEdit = (s: SavedServerItem) => {
    setEditingKey(normalizeIp(s.ip))
    setEditName(s.name)
    setEditIp(s.ip)
  }

  const handleSaveEdit = async (s: SavedServerItem, e: React.FormEvent) => {
    e.preventDefault()
    const nextIp = editIp.trim()
    const nextName = editName.trim() || nextIp
    if (!nextIp) return

    const oldKey = normalizeIp(s.ip)
    const nextKey = normalizeIp(nextIp)

    if (hasTauri()) {
      const targets = s.profiles.length ? s.profiles : targetProfile ? [targetProfile] : []
      for (const p of targets) {
        try {
          await editServer(p, s.ip, nextName, nextIp)
        } catch (err) {
          console.warn('[myservers] editServer failed:', err)
        }
      }
    }

    const local = readLocalSaved()
    const idx = local.findIndex((x) => normalizeIp(x.ip) === oldKey)
    if (idx >= 0) {
      local[idx] = { name: nextName, ip: nextIp }
    } else {
      local.push({ name: nextName, ip: nextIp })
    }
    writeLocalSaved(local)

    if (oldKey !== nextKey && iconCache[oldKey]) {
      setIconCache((prev) => {
        const next = { ...prev, [nextKey]: prev[oldKey]! }
        writeIconCache(next)
        return next
      })
    }

    setEditingKey(null)
    showToast(t('Сохранено'), 'ok')
    void loadAll()
  }

  const handleRemoveServer = async (s: SavedServerItem) => {
    if (hasTauri() && s.profiles.length) {
      for (const p of s.profiles) {
        try {
          await removeServer(p, s.ip)
        } catch {}
      }
    }

    const local = readLocalSaved().filter((x) => normalizeIp(x.ip) !== normalizeIp(s.ip))
    writeLocalSaved(local)

    showToast(t('Убрать сервер'), 'ok')
    void loadAll()
  }

  const handleCopy = (ip: string) => {
    navigator.clipboard.writeText(ip).catch(() => {})
    showToast(t('Скопировано'), 'ok')
  }

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase()
    if (!q) return servers
    return servers.filter(
      (s) => s.name.toLowerCase().includes(q) || s.ip.toLowerCase().includes(q)
    )
  }, [servers, search])

  const quickPicks = [
    { name: 'Hypixel Network', ip: 'mc.hypixel.net' },
    { name: 'CubeCraft Games', ip: 'play.cubecraft.net' },
    { name: 'DonutSMP', ip: 'donutsmp.net' },
    { name: 'PikaNetwork', ip: 'play.pika-network.net' },
  ]

  return (
    <section className={'screen' + (on !== false ? ' on' : '')} id="s-myservers">
      <div className="my-servers-screen">
        {/* Cabecera principal */}
        <header className="ms-header">
          <div className="ms-header-info">
            <h1>
              <Icon id="i-server" />
              {t('Мои серверы')}
            </h1>
            <p>
              {t('Быстрый доступ к твоим серверам Minecraft и вход в один клик.')}
            </p>
          </div>

          <div className="ms-header-actions">
            <button
              type="button"
              className="btn md primary"
              onClick={() => setShowAddForm((v) => !v)}
            >
              <Icon id="i-plus" />
              {t('Добавить сервер')}
            </button>
            <button
              type="button"
              className="btn md secondary"
              onClick={() => setScreen('servers')}
            >
              <Icon id="i-grid" />
              {t('Серверы')}
            </button>
            <button
              type="button"
              className="btn md ghost"
              aria-label={t('Обновить')}
              onClick={() => void loadAll()}
            >
              <Icon id="i-refresh" />
            </button>
          </div>
        </header>

        {/* Formulario desplegable para agregar un servidor */}
        {showAddForm && (
          <form className="ms-add-panel" onSubmit={handleAddServer}>
            <h3>
              <Icon id="i-plus" />
              {t('Добавить сервер')}
            </h3>
            <div className="ms-add-row">
              <label className="input">
                <input
                  required
                  placeholder={t('IP-адрес или домен (например, mc.hypixel.net)')}
                  value={newIp}
                  onChange={(e) => setNewIp(e.target.value)}
                  autoFocus
                />
              </label>
              <label className="input">
                <input
                  placeholder={t('Название сервера (необязательно)')}
                  value={newName}
                  onChange={(e) => setNewName(e.target.value)}
                />
              </label>

              {profiles.length > 1 ? (
                <div className="select">
                  <select
                    value={targetProfile}
                    onChange={(e) => setTargetProfile(e.target.value)}
                  >
                    {profiles.map((p) => (
                      <option key={p.name} value={p.name}>
                        {p.name} ({p.version})
                      </option>
                    ))}
                  </select>
                </div>
              ) : null}

              <div style={{ display: 'flex', gap: 8 }}>
                <button type="submit" className="btn md primary" disabled={!newIp.trim()}>
                  {t('Сохранить')}
                </button>
                <button
                  type="button"
                  className="btn md ghost"
                  onClick={() => setShowAddForm(false)}
                >
                  {t('Отмена')}
                </button>
              </div>
            </div>
          </form>
        )}

        {/* Barra de búsqueda y contador */}
        <div className="ms-toolbar">
          <label className="input ms-search-field">
            <Icon id="i-search" />
            <input
              value={search}
              placeholder={t('Имя или адрес сервера')}
              onChange={(e) => setSearch(e.target.value)}
            />
            {search ? (
              <button
                type="button"
                className="hs-clear"
                onClick={() => setSearch('')}
                aria-label={t('Очистить поиск')}
              >
                <Icon id="i-x" />
              </button>
            ) : null}
          </label>

          <span className="ms-count-pill">
            {t('Серверов: {n}', { n: filtered.length })}
          </span>
        </div>

        {/* Lista / Cuadrícula de servidores */}
        {filtered.length > 0 ? (
          <div className="ms-grid">
            {filtered.map((s) => {
              const key = normalizeIp(s.ip)
              const ping = pingMap[key]
              const iconSrc = !brokenIcons[key] ? ping?.favicon || s.icon || iconCache[key] || null : null
              const isEditing = editingKey === key
              return (
                <div key={s.ip} className="ms-item-card">
                  {isEditing ? (
                    <form className="ms-edit-form" onSubmit={(e) => void handleSaveEdit(s, e)}>
                      <label className="input">
                        <input
                          required
                          placeholder={t('Название сервера')}
                          value={editName}
                          onChange={(e) => setEditName(e.target.value)}
                          autoFocus
                        />
                      </label>
                      <label className="input">
                        <input
                          required
                          placeholder={t('IP-адрес или домен')}
                          value={editIp}
                          onChange={(e) => setEditIp(e.target.value)}
                        />
                      </label>
                      <div className="ms-edit-actions">
                        <button type="submit" className="btn md primary" disabled={!editIp.trim()}>
                          {t('Сохранить')}
                        </button>
                        <button
                          type="button"
                          className="btn md ghost"
                          onClick={() => setEditingKey(null)}
                        >
                          {t('Отмена')}
                        </button>
                      </div>
                    </form>
                  ) : (
                    <>
                      <div className="ms-item-top">
                        <div className="ms-item-icon">
                          {iconSrc ? (
                            <img
                              src={iconSrc}
                              alt=""
                              onError={() => setBrokenIcons((prev) => ({ ...prev, [key]: true }))}
                            />
                          ) : (
                            <Icon id="i-server" />
                          )}
                        </div>

                        <div className="ms-item-details">
                          <b className="ms-item-title" title={s.name}>
                            {s.name}
                          </b>
                          <div className="ms-item-addr-row">
                            <span className="ms-item-addr" title={s.ip}>
                              {s.ip}
                            </span>
                            <button
                              type="button"
                              className="ms-copy-btn"
                              title={t('Скопировать адрес')}
                              onClick={() => handleCopy(s.ip)}
                            >
                              <Icon id="i-copy" />
                            </button>
                          </div>
                        </div>
                      </div>

                      <div className="ms-item-meta">
                        {ping ? (
                          <span className={'ms-badge ' + (ping.online ? 'online' : 'offline')}>
                            <span className="ms-dot" />
                            {ping.online ? `${ping.ms} ms` : t('Офлайн')}
                          </span>
                        ) : null}

                        {s.playSeconds >= 60 ? (
                          <span className="ms-badge" title={t('Наиграно')}>
                            <Icon id="i-clock" />
                            {fmtPlaytime(s.playSeconds)}
                          </span>
                        ) : null}

                        {s.profiles.length > 0 ? (
                          <span className="ms-badge" title={t('Сохранено в этом профиле Minecraft')}>
                            <Icon id="i-check" />
                            {s.profiles[0]}
                          </span>
                        ) : (
                          <span className="ms-badge">{t('Сохранено')}</span>
                        )}
                      </div>

                      <div className="ms-item-actions">
                        <button
                          type="button"
                          className="btn md primary ms-join-btn"
                          onClick={() => void handleJoin(s)}
                        >
                          <Icon id="i-play" />
                          {t('Зайти')}
                        </button>
                        <button
                          type="button"
                          className="btn md ghost ms-edit-btn"
                          title={t('Редактировать')}
                          onClick={() => startEdit(s)}
                        >
                          <Icon id="i-edit" />
                        </button>
                        <button
                          type="button"
                          className="btn md ghost ms-del-btn"
                          title={t('Убрать сервер')}
                          onClick={() => void handleRemoveServer(s)}
                        >
                          <Icon id="i-trash" />
                        </button>
                      </div>
                    </>
                  )}
                </div>
              )
            })}
          </div>
        ) : loading ? (
          <div className="ms-grid">
            {Array.from({ length: 4 }).map((_, i) => (
              <div key={i} className="ms-item-card skel-card">
                <div className="ms-item-top">
                  <span className="ms-item-icon skel" />
                  <div className="ms-item-details">
                    <span className="skel skel-line" style={{ width: '60%' }} />
                    <span className="skel skel-line" style={{ width: '40%', height: 10 }} />
                  </div>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <div className="ms-empty-card">
            <div className="ms-empty-icon">
              <Icon id="i-server" />
            </div>
            <h3>{t('Пока нет сохранённых серверов')}</h3>
            <p>
              {t('Добавь адреса любимых серверов, чтобы всегда держать их под рукой и заходить в один клик.')}
            </p>
            <button
              type="button"
              className="btn md primary"
              onClick={() => setShowAddForm(true)}
            >
              <Icon id="i-plus" />
              {t('Добавить сервер')}
            </button>

            <div className="ms-quick-suggest">
              <span style={{ fontSize: 13, color: 'var(--m-fg-subtle)' }}>
                {t('Или добавь популярный в один клик:')}
              </span>
              <div className="ms-suggest-chips">
                {quickPicks.map((qp) => (
                  <button
                    key={qp.ip}
                    type="button"
                    className="ms-suggest-chip"
                    onClick={() => {
                      setNewName(qp.name)
                      setNewIp(qp.ip)
                      setShowAddForm(true)
                    }}
                  >
                    <Icon id="i-plus" />
                    {qp.name} ({qp.ip})
                  </button>
                ))}
              </div>
            </div>
          </div>
        )}
      </div>
    </section>
  )
}

import { useCallback, useEffect, useMemo, useState } from 'react'
import { Icon } from '../components/Icon'
import { hasTauri } from '../ipc/tauri'
import { addServer, listServers, pingServer, removeServer, type ServerEntry } from '../ipc/commands'
import { useProfiles } from '../state/profiles'
import { usePlayStats } from '../state/playStats'
import { setScreen, showToast } from '../state/ui'
import { quickJoin } from '../lib/joinServer'
import { joinWithAuth, showLaunchError } from '../lib/launch'
import { fmtPlaytime } from '../lib/format'
import { t, useT } from '../i18n'
import '../styles/pixel/myservers.css'

export interface SavedServerItem {
  name: string
  ip: string
  profiles: string[]
  playSeconds: number
  lastPlayed?: number
  pingMs?: number | null
  isOnline?: boolean | null
}

const LOCAL_KEY = 'm-saved-servers'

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
  const [pingMap, setPingMap] = useState<Record<string, { ms: number; online: boolean }>>({})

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
              const existing = map.get(key)
              if (existing) {
                if (!existing.profiles.includes(p.name)) {
                  existing.profiles.push(p.name)
                }
              } else {
                map.set(key, {
                  name: s.name || s.ip,
                  ip: s.ip,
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

    // 4. Ping en segundo plano a los servidores (si estamos en Tauri)
    if (hasTauri()) {
      for (const s of arr.slice(0, 15)) {
        pingServer(s.ip)
          .then((res) => {
            setPingMap((prev) => ({
              ...prev,
              [normalizeIp(s.ip)]: {
                ms: res?.ms ?? 0,
                online: typeof res?.online === 'number',
              },
            }))
          })
          .catch(() => {
            setPingMap((prev) => ({
              ...prev,
              [normalizeIp(s.ip)]: { ms: 0, online: false },
            }))
          })
      }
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
              Accede rápidamente a tus servidores guardados en Minecraft y entra a jugar en un clic.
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
                  placeholder="Dirección IP o dominio (ej. mc.hypixel.net)"
                  value={newIp}
                  onChange={(e) => setNewIp(e.target.value)}
                  autoFocus
                />
              </label>
              <label className="input">
                <input
                  placeholder="Nombre del servidor (opcional)"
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
                  Guardar
                </button>
                <button
                  type="button"
                  className="btn md ghost"
                  onClick={() => setShowAddForm(false)}
                >
                  Cancelar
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
              placeholder="Buscar por nombre o dirección IP..."
              onChange={(e) => setSearch(e.target.value)}
            />
            {search ? (
              <button
                type="button"
                className="hs-clear"
                onClick={() => setSearch('')}
                aria-label="Limpiar búsqueda"
              >
                <Icon id="i-x" />
              </button>
            ) : null}
          </label>

          <span className="ms-count-pill">
            {filtered.length} {filtered.length === 1 ? 'servidor' : 'servidores'}
          </span>
        </div>

        {/* Lista / Cuadrícula de servidores */}
        {filtered.length > 0 ? (
          <div className="ms-grid">
            {filtered.map((s) => {
              const ping = pingMap[normalizeIp(s.ip)]
              return (
                <div key={s.ip} className="ms-item-card">
                  <div className="ms-item-top">
                    <div className="ms-item-icon">
                      <Icon id="i-server" />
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
                          title="Copiar dirección IP"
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
                        {ping.online ? `${ping.ms} ms` : 'Offline'}
                      </span>
                    ) : null}

                    {s.playSeconds >= 60 ? (
                      <span className="ms-badge" title="Tiempo de juego">
                        <Icon id="i-clock" />
                        {fmtPlaytime(s.playSeconds)}
                      </span>
                    ) : null}

                    {s.profiles.length > 0 ? (
                      <span className="ms-badge" title="Guardado en este perfil de Minecraft">
                        <Icon id="i-check" />
                        {s.profiles[0]}
                      </span>
                    ) : (
                      <span className="ms-badge">Guardado</span>
                    )}
                  </div>

                  <div className="ms-item-actions">
                    <button
                      type="button"
                      className="btn md primary ms-join-btn"
                      onClick={() => void handleJoin(s)}
                    >
                      <Icon id="i-play" />
                      Entrar
                    </button>
                    <button
                      type="button"
                      className="btn md ghost ms-del-btn"
                      title="Quitar servidor"
                      onClick={() => void handleRemoveServer(s)}
                    >
                      <Icon id="i-trash" />
                    </button>
                  </div>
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
            <h3>No tienes servidores guardados aún</h3>
            <p>
              Agrega las direcciones de tus servidores favoritos para tenerlos siempre a mano
              y entrar a jugar con un solo clic.
            </p>
            <button
              type="button"
              className="btn md primary"
              onClick={() => setShowAddForm(true)}
            >
              <Icon id="i-plus" />
              Añadir un servidor
            </button>

            <div className="ms-quick-suggest">
              <span style={{ fontSize: 13, color: 'var(--m-fg-subtle)' }}>
                O añade uno popular con un clic:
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

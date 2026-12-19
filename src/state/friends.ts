// Friends and private chats: Fabi/Millida account backend is removed, so all
// network requests are disabled while the local store shape stays for the UI.
import { create } from 'zustand'
import { clearRoomUnread } from './rooms'
import { typingHoldMs, type TypingPush } from '../lib/friendsPush'

export interface Friend {
  userId: string
  nickname?: string
  avatarUrl?: string | null
  online?: boolean
  text?: string
  /// Где именно человек: в игре, в лаунчере или просто на сайте. Присутствие на
  /// сайте меряется отметкой любого запроса с токеном и лаунчера не означает.
  place?: 'game' | 'launcher' | 'web' | null
  lastMessageAt?: number | null
  playing?: boolean
  serverIp?: string
  serverName?: string
  build?: string
  /// Ник, под которым друга видно в самой игре. Приходит только когда он не
  /// совпадает с ником Millida — на лицензии Microsoft это другое имя.
  gameNick?: string | null
  lastSeen?: number | null
  unread?: number
  /// Комната, в которой друг играет сейчас (`GET /v2/friends`); null — не в комнате.
  room?: { id: string; name: string } | null
}

export interface FriendRequest {
  id: string
  userId?: string
  nickname?: string
  avatarUrl?: string | null
}

export interface FoundUser {
  userId?: string
  nickname?: string
  avatarUrl?: string | null
  isFriend?: boolean
  pending?: boolean
  text?: string
  online?: boolean
  playingOn?: string | null
  rank?: number
  lastSeen?: number | null
}

export interface ChatAttachment {
  url: string
  kind: 'image' | 'voice' | 'file' | 'sticker'
  name?: string
  durationMs?: number | null
  peaks?: number[]
  /// Стикер набора: адрес и подпись сервер берёт по нему из справочника сам.
  stickerId?: string
}

export interface ChatReaction {
  emoji: string
  count: number
  mine?: boolean
}

export interface ChatReplyPreview {
  id: string
  me?: boolean
  /// Автор цитаты: в группе подпись «Собеседник» ничего не сказала бы.
  from?: string
  text: string
  deleted?: boolean
  kind?: string | null
}

export interface ChatMessage {
  text: string
  me?: boolean
  ts?: number
  id?: string
  /// Автор. В личке он и так известен по `me`, в группе — нет: там в ленте
  /// стоят несколько человек, и каждому пузырю нужна подпись.
  from?: string
  fromNick?: string
  attachment?: ChatAttachment | null
  /// Only set on our own messages while they are in flight or after a failure —
  /// a sent message that never reached the server must not look delivered.
  state?: 'sending' | 'failed'
  localId?: string
  editedAt?: number | null
  deleted?: boolean
  replyTo?: ChatReplyPreview | null
  reactions?: ChatReaction[]
}

export interface PlayStatBuild {
  name: string
  seconds: number
  last?: number
}

export interface PlayStatServer {
  addr: string
  name?: string
  seconds: number
  last?: number
}

export interface FriendStats {
  totalSeconds: number
  sessions: number
  lastBuild?: string | null
  lastServer?: string | null
  lastServerName?: string | null
  lastPlayedAt?: number | null
  builds: PlayStatBuild[]
  servers: PlayStatServer[]
}

export interface FriendProfile {
  nick: string
  text: string
  online?: boolean
  playing?: boolean
  serverIp?: string | null
  serverName?: string | null
  build?: string | null
  stats?: FriendStats | null
  /** Where the friend is: the game, the launcher or the site. */
  place?: 'game' | 'launcher' | 'web' | null
  /** When the friendship became mutual, ms. Absent on servers that do not send it yet. */
  friendsSince?: number | null
}

interface FriendsState {
  friends: Friend[]
  reqIn: FriendRequest[]
  reqOut: FriendRequest[]
  /** The last refresh failed: the list is the saved copy or empty, not the account's real answer. */
  failed: boolean
  found: FoundUser[] | null
  chatOpen: boolean
  chatWith: string
  /// Открытая группа. Пусто — открыта личка: панель, лента и поле ввода одни на
  /// оба случая, различается только адресат.
  chatRoom: string
  chatNick: string
  chatHeader: FriendProfile | null
  chatMsgs: ChatMessage[]
  chatEmpty: boolean
  chatSeq: number
  chatHasMore: boolean
  chatOlderBusy: boolean
  chatPeerReadAt: number
  chatTyping: boolean
  /// Кто печатает в открытой группе: в личке собеседник один и хватает флага.
  chatTypers: string[]
  /// Сообщение, на которое отвечаем, и сообщение, которое правим — оба живут в
  /// сторе: их выставляет меню сообщения, а читает поле ввода.
  chatReplyTo: ChatMessage | null
  chatEditing: ChatMessage | null
  set: (patch: Partial<FriendsState>) => void
  load: () => Promise<void>
}

export const useFriends = create<FriendsState>((set) => ({
  friends: [],
  reqIn: [],
  reqOut: [],
  failed: false,
  found: null,
  chatOpen: false,
  chatWith: '',
  chatRoom: '',
  chatNick: '',
  chatHeader: null,
  chatMsgs: [],
  chatEmpty: false,
  chatSeq: 0,
  chatHasMore: false,
  chatOlderBusy: false,
  chatPeerReadAt: 0,
  chatTyping: false,
  chatTypers: [],
  chatReplyTo: null,
  chatEditing: null,
  set: (patch) => set(patch as FriendsState),
  load: () => loadFriends(),
}))

/// The Fabi server list is gone: keep any previously shown list cleared.
let listOwner = ''
const fetchFriends = async () => {
  if (listOwner === '') return
  listOwner = ''
  useFriends.setState({ friends: [], reqIn: [], reqOut: [], failed: false })
}

export const loadFriends = () => fetchFriends()

export const unreadTotal = (friends: Friend[]): number =>
  friends.reduce((n, f) => n + (f.unread || 0), 0)

/**
 * Чистое поле новой переписки. Лента и её спутники обнуляются в тот же приём,
 * что и адресат: пока они переживали переключение, до ответа сервера в открытом
 * чате висели чужие сообщения — тем дольше, чем хуже связь.
 */
const emptyThread = () => ({
  chatMsgs: [] as ChatMessage[],
  chatEmpty: false,
  chatHasMore: false,
  chatPeerReadAt: 0,
  chatTypers: [] as string[],
  chatSeq: useFriends.getState().chatSeq + 1,
})

function clearUnread(uid: string) {
  const s = useFriends.getState()
  if (!s.friends.some((f) => f.userId === uid && f.unread)) return
  s.set({ friends: s.friends.map((f) => (f.userId === uid ? { ...f, unread: 0 } : f)) })
}

/// Reading is not only the moment a conversation opens: the overlay keeps one
/// open over the game, and a message that lands in it is read on arrival.
export function markChatRead(id: string, room: boolean) {
  void id
  void room
}

export async function openChat(uid: string, nick: string, profileMode?: boolean) {
  const s = useFriends.getState()
  // Ник из списка друзей пришёл с сервера — ему верим больше, чем переданному
  // извне (аудит 24.09.2026, CORE-12).
  const resolved = s.friends.find((f) => f.userId === uid)?.nickname || nick || ''
  s.set({
    chatWith: uid,
    chatRoom: '',
    chatNick: resolved,
    chatOpen: true,
    chatHeader: profileMode ? s.chatHeader : null,
    chatReplyTo: null,
    chatEditing: null,
    chatTyping: false,
    ...emptyThread(),
  })
  clearUnread(uid)
  markChatRead(uid, false)
  if (!profileMode) await renderChat()
}

/**
 * Переписка по ссылке millida://chat/<uid>. Ник в ссылке мог подставить кто
 * угодно, поэтому шапку подписываем только ником с сервера: из списка друзей, а
 * для не-друга — из его профиля (аудит 24.09.2026, CORE-12).
 */
export async function openChatFromLink(uid: string) {
  const known = () => useFriends.getState().friends.find((f) => f.userId === uid)?.nickname || ''
  await openChat(uid, known())
}

export async function openRoomChat(roomId: string, title: string) {
  const s = useFriends.getState()
  s.set({
    chatWith: '',
    chatRoom: roomId,
    chatNick: title,
    chatOpen: true,
    chatHeader: null,
    chatReplyTo: null,
    chatEditing: null,
    chatTyping: false,
    ...emptyThread(),
  })
  clearRoomUnread(roomId)
  markChatRead(roomId, true)
  await renderChat()
}

export async function renderChat(append?: boolean) {
  void append
  // Fabi chat history is not fetched any more; the local empty thread stays.
  const cur = useFriends.getState()
  if (!cur.chatMsgs.length) return
  cur.set({ chatMsgs: [], chatEmpty: false, chatHasMore: false, chatPeerReadAt: 0, chatSeq: cur.chatSeq + 1 })
}

export async function syncChat() {
  // Fabi chat server polling is removed.
}

/// Returns how many messages were prepended so the view can keep the reading
/// position instead of jumping to the top of the freshly loaded page.
export async function loadOlderChat(): Promise<number> {
  return 0
}

/**
 * The old send swallowed its error, so a message that never left the launcher
 * sat in the thread looking delivered. Now it carries its state and can be sent
 * again.
 */
export function replyPreviewOf(m: ChatMessage): ChatReplyPreview | null {
  if (!m.id) return null
  return { id: m.id, me: m.me, text: m.text.slice(0, 120), kind: m.attachment?.kind || null }
}

export async function sendChat(
  text: string,
  attachment?: ChatAttachment | null,
  replyTo?: ChatReplyPreview | null,
) {
  void text
  void attachment
  void replyTo
  // Fabi chat sending is removed: do not queue a local bubble that can never be delivered.
}

export async function retryChat(localId: string) {
  void localId
}

/// Ответ сервера — целое сообщение: правка, удаление и реакция возвращают его
/// же, поэтому применяется одинаково, откуда бы ни пришло (действие или опрос).
export function applyChatMessage(view: ChatMessage, fromEdit = false) {
  const s = useFriends.getState()
  if (!view.id || !s.chatMsgs.some((m) => m.id === view.id)) return
  s.set({
    // Ответ правки/реакции служба собирает без цитаты (replyTo: null), а у правки
    // «без изменений» — ещё и без реакций ([]): не затираем ими то, что уже есть.
    // Пустые реакции ответа на реакцию — настоящие (снял последнюю), их берём.
    chatMsgs: s.chatMsgs.map((m) =>
      m.id === view.id
        ? {
            ...m,
            ...view,
            replyTo: view.deleted ? view.replyTo : (view.replyTo ?? m.replyTo),
            reactions: fromEdit && !view.deleted && !view.reactions?.length ? m.reactions : view.reactions,
          }
        : m,
    ),
    chatSeq: s.chatSeq + 1,
  })
}

export async function editChatMessage(id: string, text: string) {
  void id
  void text
}

export async function deleteChatMessage(id: string) {
  void id
  const s = useFriends.getState()
  if (s.chatReplyTo?.id === id) s.set({ chatReplyTo: null })
  if (s.chatEditing?.id === id) s.set({ chatEditing: null })
}

/// Реакция рисуется сразу: ответ сервера приходит следом и правит счётчик, если
/// собеседник нажал ту же в тот же момент.
export async function toggleChatReaction(id: string, emoji: string) {
  void id
  void emoji
}

export function dropFailedChat(localId: string) {
  const s = useFriends.getState()
  s.set({ chatMsgs: s.chatMsgs.filter((m) => m.localId !== localId), chatSeq: s.chatSeq + 1 })
}

/// One ping per few seconds is enough: the server keeps the flag alive for six.
export function pingTyping() {
  // Fabi typing pings are not sent.
}

let typingShownTimer: ReturnType<typeof setTimeout> | undefined

/** "Typing" pushed by the server for the open direct chat; it clears itself when the server's flag would. */
export function applyTypingPush(t: TypingPush) {
  const s = useFriends.getState()
  if (s.chatRoom || s.chatWith !== t.from) return
  clearTimeout(typingShownTimer)
  s.set({ chatTyping: true })
  typingShownTimer = setTimeout(() => {
    const cur = useFriends.getState()
    if (!cur.chatRoom && cur.chatWith === t.from) cur.set({ chatTyping: false })
  }, typingHoldMs(t.until, Date.now()))
}

export async function openFriendProfile(uid: string, nick: string) {
  await openChat(uid, nick, true)
  const known = useFriends.getState().friends.find((f) => f.userId === uid)
  const resolved = nick || known?.nickname || ''
  useFriends.getState().set({
    chatHeader: {
      nick: resolved,
      text: known?.text || '',
      online: known?.online,
      playing: known?.playing,
      serverIp: known?.serverIp || null,
      serverName: known?.serverName || null,
      build: known?.build || null,
      stats: null,
    },
    chatMsgs: [],
    chatEmpty: false,
  })
}

export function appendChatMessage(m: ChatMessage) {
  const s = useFriends.getState()
  s.set({ chatMsgs: s.chatMsgs.concat([m]), chatEmpty: false, chatSeq: s.chatSeq + 1 })
}

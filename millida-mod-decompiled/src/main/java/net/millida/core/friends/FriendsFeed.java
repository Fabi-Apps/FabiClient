/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.friends;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import net.millida.core.friends.ChatContent;
import net.millida.core.friends.ChatPictures;
import net.millida.core.friends.ChatVoice;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.http.HttpTransport;
import net.millida.core.i18n.Lang;
import net.millida.core.json.JsonValue;
import net.millida.core.text.SafeText;
import net.millida.core.text.ServiceMessage;
import net.millida.core.voice.audio.AudioLines;

public final class FriendsFeed {
    public static final long POLL_MILLIS = 120000L;
    public static final long VISIBLE_POLL_MILLIS = 20000L;
    public static final long TYPING_MILLIS = 6000L;
    public static final int OLDER_PAGE = 40;
    static final long OLDER_RETRY_MILLIS = 5000L;
    static final int MAX_KEPT = 600;
    public static final String DEEP_LINK = "millida://";
    public static final String PROFILE_ROOT = "https://millida.net/u/";
    public static final long TYPING_PING_MILLIS = 4000L;
    public static final long STREAKS_MILLIS = 120000L;
    static final long STICKERS_MILLIS = 600000L;
    static final String STICKERS_PATH = "/chat/stickers";
    static final String MESSAGE_PATH = "/friends/chat/message/";
    static final String VOICE_NOTE_PATH = "/friends/chat/voice-note";
    private final Transport transport;
    private final Executor executor;
    private final SignedIn signedIn;
    private final ChatPictures pictures;
    private final ChatVoice voice;
    private VoiceDraft voiceDraft;
    private final Queue<Runnable> inbox = new ConcurrentLinkedQueue<Runnable>();
    private final Map<String, Long> typing = new ConcurrentHashMap<String, Long>();
    private volatile List<FriendsCodec.Friend> friends = Collections.emptyList();
    private volatile List<FriendsCodec.Request> requests = Collections.emptyList();
    private volatile List<FriendsCodec.Room> rooms = Collections.emptyList();
    private volatile Conversation conversation;
    private volatile boolean loaded;
    private volatile String error;
    private volatile long version;
    private volatile boolean visible;
    private long conversationSeq;
    private boolean refreshing;
    private boolean refreshAgain;
    private long nextPoll;
    private long olderRetryAt;
    private volatile long typingSentAt;
    private volatile Map<String, Integer> streaks = Collections.emptyMap();
    private volatile long streaksAt;
    private volatile List<FriendsCodec.Sticker> stickers = Collections.emptyList();
    private volatile long stickersAt;
    private final ChatPictures stickerPictures;
    private volatile boolean streaksLoading;

    public FriendsFeed(Transport transport, Executor executor, SignedIn signedIn) {
        this(transport, executor, signedIn, AudioLines.SYSTEM, ChatVoice.VOICE_SETTINGS);
    }

    public FriendsFeed(Transport transport, Executor executor, SignedIn signedIn, AudioLines lines, ChatVoice.Devices devices) {
        this.transport = transport;
        this.executor = executor;
        this.signedIn = signedIn;
        this.pictures = new ChatPictures(new ChatPictures.Source(){

            @Override
            public HttpTransport.Reply get(String path) {
                return FriendsFeed.this.transport.get(path);
            }
        }, executor, new ChatPictures.Clock(){

            @Override
            public long millis() {
                return System.currentTimeMillis();
            }
        });
        this.stickerPictures = new ChatPictures(new ChatPictures.Source(){

            @Override
            public HttpTransport.Reply get(String path) {
                return FriendsFeed.this.transport.get(path);
            }
        }, executor, new ChatPictures.Clock(){

            @Override
            public long millis() {
                return System.currentTimeMillis();
            }
        }, "/chat/stickers/", "millida-chat-sticker-");
        this.voice = new ChatVoice(new ChatVoice.Source(){

            @Override
            public HttpTransport.Reply get(String path) {
                return FriendsFeed.this.transport.get(path);
            }
        }, executor, lines, devices);
    }

    public List<FriendsCodec.Friend> friends() {
        return this.friends;
    }

    public List<FriendsCodec.Room> rooms() {
        return this.rooms;
    }

    public ChatPictures pictures() {
        return this.pictures;
    }

    public ChatVoice voice() {
        return this.voice;
    }

    public FriendsCodec.Friend friend(String userId) {
        for (FriendsCodec.Friend each : this.friends) {
            if (!each.userId.equals(userId)) continue;
            return each;
        }
        return null;
    }

    public FriendsCodec.Room room(String roomId) {
        for (FriendsCodec.Room each : this.rooms) {
            if (!each.id.equals(roomId)) continue;
            return each;
        }
        return null;
    }

    public List<FriendsCodec.Request> incoming() {
        return this.filter(true);
    }

    public List<FriendsCodec.Request> outgoing() {
        return this.filter(false);
    }

    public int unreadTotal() {
        int total = 0;
        for (FriendsCodec.Friend friend : this.friends) {
            total += friend.unread;
        }
        for (FriendsCodec.Room room : this.rooms) {
            total += room.unread;
        }
        return total;
    }

    public int streak(String userId) {
        Integer days = userId == null ? null : this.streaks.get(userId);
        return days == null ? 0 : days;
    }

    public void wantStreaks(long now) {
        if (this.streaksLoading || !this.signedIn.signedIn() || this.streaksAt != 0L && now - this.streaksAt < 120000L) {
            return;
        }
        this.streaksLoading = true;
        this.streaksAt = now;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = FriendsFeed.this.transport.get("/friends/streaks");
                final Map<String, Integer> read = reply.success() ? FriendsCodec.streaks(reply.body()) : null;
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        FriendsFeed.this.streaksLoading = false;
                        if (read != null) {
                            FriendsFeed.this.streaks = Collections.unmodifiableMap(read);
                            FriendsFeed.this.changed();
                        }
                    }
                });
            }
        });
    }

    public List<FriendsCodec.Sticker> stickers() {
        return this.stickers;
    }

    public ChatPictures stickerPictures() {
        return this.stickerPictures;
    }

    public void wantStickers(long now) {
        if (!this.signedIn.signedIn() || this.stickersAt != 0L && now - this.stickersAt < 600000L) {
            return;
        }
        this.stickersAt = now;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                List<FriendsCodec.Sticker> read;
                HttpTransport.Reply reply = FriendsFeed.this.transport.get(FriendsFeed.STICKERS_PATH);
                List<FriendsCodec.Sticker> list = read = reply.success() ? FriendsCodec.stickers(reply.body()) : null;
                if (read == null) {
                    return;
                }
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        FriendsFeed.this.stickers = Collections.unmodifiableList(read);
                        FriendsFeed.this.changed();
                    }
                });
            }
        });
    }

    public void sendSticker(String id, boolean room, FriendsCodec.Sticker sticker, String replyToId, Done done) {
        if (!FriendsCodec.userId(id)) {
            done.done(room ? Lang.tr("friends.error.no_group") : Lang.tr("friends.error.no_friend"));
            return;
        }
        this.post(id, room, FriendsCodec.stickerSendBody(sticker, replyToId), done);
    }

    public void request(String nickname, final Done done) {
        String nick;
        String string = nick = nickname == null ? "" : SafeText.clean(nickname.trim(), 32);
        if (nick.isEmpty()) {
            done.done(Lang.tr("friends.error.no_player"));
            return;
        }
        final String body = FriendsCodec.requestBody(nick);
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = FriendsFeed.this.transport.post("/friends/request", body);
                final String failure = FriendsFeed.failure(reply, Lang.tr("friends.error.request"));
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        if (failure == null) {
                            FriendsFeed.this.nextPoll = 0L;
                        }
                        done.done(failure);
                    }
                });
            }
        });
    }

    public int onlineCount() {
        int online = 0;
        for (FriendsCodec.Friend friend : this.friends) {
            if (!friend.online) continue;
            ++online;
        }
        return online;
    }

    public boolean signedIn() {
        return this.signedIn.signedIn();
    }

    public boolean loaded() {
        return this.loaded;
    }

    public String error() {
        return this.error;
    }

    public long version() {
        return this.version;
    }

    public Conversation conversation() {
        return this.conversation;
    }

    public boolean typing(String userId, long now) {
        Long until = userId == null ? null : this.typing.get(userId);
        return until != null && now < until;
    }

    public void visible(boolean value) {
        if (value && !this.visible) {
            this.nextPoll = 0L;
        }
        if (!value && (this.voiceDraft != null || this.voice.recording())) {
            this.dropVoice();
        }
        this.visible = value;
    }

    public void refresh() {
        this.nextPoll = 0L;
    }

    public HttpTransport.Reply read(String path) {
        if (!this.signedIn.signedIn()) {
            return null;
        }
        try {
            return this.transport.get(path);
        }
        catch (RuntimeException unavailable) {
            return null;
        }
    }

    public void open(String userId) {
        this.openConversation(userId, false);
    }

    public void openRoom(String roomId) {
        this.openConversation(roomId, true);
    }

    private void openConversation(String id, boolean room) {
        if (!FriendsCodec.userId(id)) {
            return;
        }
        ++this.conversationSeq;
        this.pictures.forgetWaiting();
        this.dropVoice();
        this.conversation = new Conversation(id, room, Collections.emptyList(), false, 0L, true, false);
        this.changed();
        this.loadLatest();
    }

    public void close() {
        ++this.conversationSeq;
        this.conversation = null;
        this.dropVoice();
        this.pictures.forgetWaiting();
        this.changed();
    }

    public void older() {
        Conversation open = this.conversation;
        if (open == null || open.loading || open.loadingOlder || !open.hasMore || open.messages.isEmpty() || System.currentTimeMillis() < this.olderRetryAt) {
            return;
        }
        this.conversation = open.olderLoading(true);
        this.changed();
        final long seq = this.conversationSeq;
        final String path = FriendsFeed.threadPath(open.id, open.room) + "?before=" + open.messages.get((int)0).ts + "&limit=" + 40;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = FriendsFeed.this.transport.get(path);
                final FriendsCodec.Page page = reply.success() ? FriendsCodec.page(reply.body()) : null;
                final String failure = page == null ? FriendsFeed.failure(reply, Lang.tr("friends.error.older")) : null;
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        Conversation now = FriendsFeed.this.conversation;
                        if (now == null || seq != FriendsFeed.this.conversationSeq) {
                            return;
                        }
                        if (page == null) {
                            FriendsFeed.this.conversation = now.olderLoading(false);
                            FriendsFeed.this.olderRetryAt = System.currentTimeMillis() + 5000L;
                            FriendsFeed.this.error = failure;
                        } else {
                            List<FriendsCodec.Message> merged = FriendsFeed.mergeOlder(now.messages, page.messages);
                            boolean grew = merged.size() > now.messages.size();
                            FriendsFeed.this.conversation = new Conversation(now.id, now.room, merged, grew && page.hasMore, now.peerReadAt, false, false);
                        }
                        FriendsFeed.this.changed();
                    }
                });
            }
        });
    }

    public void send(String id, boolean room, String raw, Done done) {
        this.send(id, room, raw, null, done);
    }

    public void send(String id, boolean room, String raw, String replyToId, Done done) {
        String text = SafeText.clean(raw, 1000);
        String body = FriendsCodec.sendBody(text, replyToId);
        if (!FriendsCodec.userId(id) || text.isEmpty()) {
            done.done(text.isEmpty() ? Lang.tr("friends.error.empty_message") : (room ? Lang.tr("friends.error.no_group") : Lang.tr("friends.error.no_friend")));
            return;
        }
        this.post(id, room, body, done);
    }

    private void post(final String id, final boolean room, final String body, final Done done) {
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = FriendsFeed.this.transport.post(FriendsFeed.threadPath(id, room), body);
                FriendsFeed.this.typingSentAt = 0L;
                final String failure = FriendsFeed.failure(reply, Lang.tr("friends.error.not_sent"));
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        Conversation open = FriendsFeed.this.conversation;
                        if (failure == null && open != null && open.is(id, room)) {
                            FriendsFeed.this.loadLatest();
                        }
                        done.done(failure);
                    }
                });
            }
        });
    }

    public boolean recordVoice(String id, boolean room, String replyToId, Done done) {
        if (!FriendsCodec.userId(id) || this.voiceDraft != null) {
            return false;
        }
        if (!this.voice.startRecording()) {
            return false;
        }
        this.voiceDraft = new VoiceDraft(id, room, replyToId, done);
        return true;
    }

    public boolean recordingVoice() {
        return this.voiceDraft != null;
    }

    public void finishVoice(boolean send) {
        final VoiceDraft draft = this.voiceDraft;
        this.voiceDraft = null;
        if (draft == null) {
            this.voice.cancelRecording();
            return;
        }
        if (!send) {
            this.voice.cancelRecording();
            return;
        }
        final ChatVoice.Take take = this.voice.stopRecording();
        if (take == null || take.ogg == null) {
            draft.done.done(Lang.tr("friends.error.voice_short"));
            return;
        }
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                String failure;
                FriendsCodec.Uploaded stored;
                String body = FriendsCodec.voiceNoteBody(Base64.getEncoder().encodeToString(take.ogg), take.peaks);
                HttpTransport.Reply upload = FriendsFeed.this.transport.post(FriendsFeed.VOICE_NOTE_PATH, body);
                FriendsCodec.Uploaded uploaded = stored = upload.success() ? FriendsCodec.uploaded(upload.body()) : null;
                String string = stored != null ? null : (failure = upload.success() ? Lang.tr("friends.error.voice_not_sent") : FriendsFeed.failure(upload, Lang.tr("friends.error.voice_not_sent")));
                if (stored != null) {
                    HttpTransport.Reply sent = FriendsFeed.this.transport.post(FriendsFeed.threadPath(draft.id, draft.room), FriendsCodec.voiceSendBody(stored, draft.replyToId));
                    FriendsFeed.this.typingSentAt = 0L;
                    failure = FriendsFeed.failure(sent, Lang.tr("friends.error.voice_not_sent"));
                }
                final String result = failure;
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        Conversation open = FriendsFeed.this.conversation;
                        if (result == null && open != null && open.is(draft.id, draft.room)) {
                            FriendsFeed.this.loadLatest();
                        }
                        draft.done.done(result);
                    }
                });
            }
        });
    }

    private void dropVoice() {
        this.voiceDraft = null;
        this.voice.stopAll();
    }

    public void send(String userId, String raw, Done done) {
        this.send(userId, false, raw, done);
    }

    public void peek(final String userId, final Peeked done) {
        if (!FriendsCodec.userId(userId)) {
            done.peeked(null);
            return;
        }
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = FriendsFeed.this.transport.get(FriendsFeed.threadPath(userId, false));
                final FriendsCodec.Page page = reply.success() ? FriendsCodec.page(reply.body()) : null;
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        done.peeked(page == null ? null : page.messages);
                    }
                });
            }
        });
    }

    public void invite(String id, boolean room, String address, String name, String version, Done done) {
        if (address == null || address.trim().isEmpty()) {
            done.done(Lang.tr("friends.error.no_server"));
            return;
        }
        this.send(id, room, ChatContent.inviteText(address.trim(), name, version), done);
    }

    public void react(String messageId, String emoji, Done done) {
        if (ChatContent.reactionIndex(emoji) < 0) {
            done.done(Lang.tr("friends.error.reaction"));
            return;
        }
        this.change(messageId, "/react", FriendsCodec.reactBody(emoji), Lang.tr("friends.error.reaction"), false, done);
    }

    public void edit(String messageId, String raw, Done done) {
        String text = SafeText.clean(raw, 1000);
        if (text.isEmpty()) {
            done.done(Lang.tr("friends.error.empty_message"));
            return;
        }
        this.change(messageId, "/edit", FriendsCodec.sendBody(text), Lang.tr("friends.error.not_edited"), true, done);
    }

    public void delete(String messageId, Done done) {
        this.change(messageId, "/delete", "{}", Lang.tr("friends.error.not_deleted"), false, done);
    }

    public void typing(String id, boolean room, long now) {
        if (!FriendsCodec.userId(id) || now - this.typingSentAt < 4000L) {
            return;
        }
        this.typingSentAt = now;
        final String path = (room ? "/friends/rooms/" : "/friends/chat/") + id + "/typing";
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                FriendsFeed.this.transport.post(path, "{}");
            }
        });
    }

    private void change(String messageId, String action, final String body, final String fallback, final boolean edit, final Done done) {
        if (!FriendsCodec.userId(messageId)) {
            done.done(fallback);
            return;
        }
        final String path = MESSAGE_PATH + messageId + action;
        final long seq = this.conversationSeq;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = FriendsFeed.this.transport.post(path, body);
                final FriendsCodec.Message view = reply.success() ? FriendsCodec.view(reply.body()) : null;
                final String failure = reply.success() ? null : FriendsFeed.failure(reply, fallback);
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        if (view != null && seq == FriendsFeed.this.conversationSeq) {
                            FriendsFeed.this.replace(view, edit);
                        }
                        done.done(failure);
                    }
                });
            }
        });
    }

    private void replace(FriendsCodec.Message view, boolean edit) {
        Conversation open = this.conversation;
        if (open == null) {
            return;
        }
        ArrayList<FriendsCodec.Message> next = new ArrayList<FriendsCodec.Message>(open.messages.size());
        boolean found = false;
        for (FriendsCodec.Message message : open.messages) {
            if (message.id.equals(view.id)) {
                FriendsCodec.Message merged = view.keepingReply(message);
                next.add(edit && !merged.deleted && merged.reactions.isEmpty() ? merged.withReactions(message.reactions) : merged);
                found = true;
                continue;
            }
            next.add(message);
        }
        if (found) {
            this.conversation = new Conversation(open.id, open.room, Collections.unmodifiableList(next), open.hasMore, open.peerReadAt, open.loading, open.loadingOlder);
            this.changed();
        }
    }

    public void accept(String requestId, Done done) {
        this.answer("/friends/accept", FriendsCodec.idBody(requestId), requestId, Lang.tr("friends.error.no_request"), Lang.tr("friends.error.answer"), null, done);
    }

    public void decline(String requestId, Done done) {
        this.answer("/friends/decline", FriendsCodec.idBody(requestId), requestId, Lang.tr("friends.error.no_request"), Lang.tr("friends.error.answer"), null, done);
    }

    public void remove(String userId, Done done) {
        this.answer("/friends/remove", FriendsCodec.userIdBody(userId), userId, Lang.tr("friends.error.no_friend"), Lang.tr("friends.error.remove"), userId, done);
    }

    public void block(String userId, Done done) {
        this.answer("/friends/block", FriendsCodec.userIdBody(userId), userId, Lang.tr("friends.error.no_player"), Lang.tr("friends.error.block"), userId, done);
    }

    public static String callLink(String userId) {
        return FriendsCodec.userId(userId) ? "millida://call/" + userId : null;
    }

    public static String chatLink(String userId) {
        return FriendsCodec.userId(userId) ? "millida://chat/" + userId : null;
    }

    public static String friendsLink() {
        return "millida://friends";
    }

    public static String profileLink(FriendsCodec.Friend friend) {
        return friend != null && FriendsCodec.userId(friend.publicSlug) ? PROFILE_ROOT + friend.publicSlug : null;
    }

    public void personal(String type, JsonValue data) {
        if ("presence".equals(type)) {
            FriendsCodec.Presence update = FriendsCodec.presence(data);
            if (update != null) {
                this.apply(update);
            }
            return;
        }
        if (!"friends".equals(type)) {
            return;
        }
        if (data != null && data.get("typing").isObject()) {
            String from = FriendsCodec.typingFrom(data);
            if (from != null) {
                this.typing.put(from, System.currentTimeMillis() + 6000L);
                this.changed();
            }
            return;
        }
        this.nextPoll = 0L;
        Conversation open = this.conversation;
        if (open != null) {
            this.later(new Runnable(){

                @Override
                public void run() {
                    if (FriendsFeed.this.conversation != null) {
                        FriendsFeed.this.loadLatest();
                    }
                }
            });
        }
    }

    public void caughtUp() {
        this.nextPoll = 0L;
    }

    public void tick(long now, boolean socketLive) {
        boolean due;
        Runnable next;
        while ((next = this.inbox.poll()) != null) {
            next.run();
        }
        VoiceDraft recording = this.voiceDraft;
        if (recording != null && this.voice.recordFailed()) {
            this.voiceDraft = null;
            this.voice.cancelRecording();
            recording.done.done(Lang.tr("friends.error.mic"));
        } else if (recording != null && this.voice.limitReached()) {
            this.finishVoice(true);
        }
        if (!this.signedIn.signedIn()) {
            if (this.voiceDraft != null || this.voice.recording()) {
                this.dropVoice();
            }
            if (this.loaded) {
                this.friends = Collections.emptyList();
                this.requests = Collections.emptyList();
                this.rooms = Collections.emptyList();
                this.conversation = null;
                ++this.conversationSeq;
                this.loaded = false;
                this.changed();
            }
            return;
        }
        boolean bl = due = this.nextPoll == 0L || now >= this.nextPoll && (!socketLive || !this.loaded);
        if (!due) {
            return;
        }
        this.nextPoll = Math.max(1L, now + (this.visible ? 20000L : 120000L));
        this.load();
    }

    private void load() {
        if (this.refreshing) {
            this.refreshAgain = true;
            return;
        }
        this.refreshing = true;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply list = FriendsFeed.this.transport.get("/friends");
                HttpTransport.Reply pending = FriendsFeed.this.transport.get("/friends/requests");
                HttpTransport.Reply groups = FriendsFeed.this.transport.get("/friends/rooms");
                final List<FriendsCodec.Friend> parsed = list.success() ? FriendsCodec.friends(list.body()) : null;
                final List<FriendsCodec.Request> asked = pending.success() ? FriendsCodec.requests(pending.body()) : null;
                final List<FriendsCodec.Room> chats = groups.success() ? FriendsCodec.rooms(groups.body()) : null;
                final String failure = parsed == null ? FriendsFeed.failure(list, Lang.tr("friends.error.list")) : null;
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        FriendsFeed.this.refreshing = false;
                        if (parsed != null) {
                            FriendsFeed.this.friends = FriendsFeed.this.withOpenRead(parsed);
                            FriendsFeed.this.loaded = true;
                        }
                        if (asked != null) {
                            FriendsFeed.this.requests = asked;
                        }
                        if (chats != null) {
                            FriendsFeed.this.rooms = FriendsFeed.this.roomsWithOpenRead(chats);
                        }
                        FriendsFeed.this.error = failure;
                        FriendsFeed.this.changed();
                        if (FriendsFeed.this.refreshAgain) {
                            FriendsFeed.this.refreshAgain = false;
                            FriendsFeed.this.load();
                        }
                    }
                });
            }
        });
    }

    private void loadLatest() {
        Conversation open = this.conversation;
        if (open == null) {
            return;
        }
        final long seq = this.conversationSeq;
        final String path = FriendsFeed.threadPath(open.id, open.room);
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = FriendsFeed.this.transport.get(path);
                final FriendsCodec.Page page = reply.success() ? FriendsCodec.page(reply.body()) : null;
                final String failure = page == null ? FriendsFeed.failure(reply, Lang.tr("friends.error.chat")) : null;
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        Conversation now = FriendsFeed.this.conversation;
                        if (now == null || seq != FriendsFeed.this.conversationSeq) {
                            return;
                        }
                        if (page != null) {
                            boolean more;
                            boolean gap = FriendsFeed.gap(now.messages, page);
                            List<FriendsCodec.Message> merged = gap ? page.messages : FriendsFeed.mergeLatest(now.messages, page.messages);
                            boolean olderKept = !gap && merged.size() > page.messages.size();
                            boolean bl = more = olderKept ? now.hasMore : page.hasMore;
                            if (merged.size() > 600) {
                                merged = Collections.unmodifiableList(new ArrayList<FriendsCodec.Message>(merged.subList(merged.size() - 600, merged.size())));
                                more = true;
                            }
                            FriendsFeed.this.conversation = new Conversation(now.id, now.room, merged, more, page.peerReadAt, false, now.loadingOlder);
                            if (now.room) {
                                FriendsFeed.this.rooms = FriendsFeed.this.roomsWithOpenRead(FriendsFeed.this.rooms);
                            } else {
                                FriendsFeed.this.friends = FriendsFeed.this.withOpenRead(FriendsFeed.this.friends);
                            }
                        } else {
                            FriendsFeed.this.conversation = new Conversation(now.id, now.room, now.messages, now.hasMore, now.peerReadAt, false, now.loadingOlder);
                            FriendsFeed.this.error = failure;
                        }
                        FriendsFeed.this.changed();
                    }
                });
            }
        });
    }

    static String threadPath(String id, boolean room) {
        return room ? "/friends/rooms/" + id + "/chat" : "/friends/chat/" + id;
    }

    static boolean gap(List<FriendsCodec.Message> shown, FriendsCodec.Page latest) {
        if (shown.isEmpty() || latest.messages.isEmpty() || !latest.hasMore) {
            return false;
        }
        HashSet<String> ids = new HashSet<String>();
        for (FriendsCodec.Message message : latest.messages) {
            ids.add(message.id);
        }
        for (FriendsCodec.Message message : shown) {
            if (!ids.contains(message.id)) continue;
            return false;
        }
        return shown.get((int)(shown.size() - 1)).ts < latest.messages.get((int)0).ts;
    }

    static List<FriendsCodec.Message> mergeLatest(List<FriendsCodec.Message> shown, List<FriendsCodec.Message> latest) {
        if (latest.isEmpty()) {
            return latest;
        }
        HashSet<String> ids = new HashSet<String>();
        for (FriendsCodec.Message message : latest) {
            ids.add(message.id);
        }
        long from = latest.get((int)0).ts;
        ArrayList<FriendsCodec.Message> out = new ArrayList<FriendsCodec.Message>(shown.size() + latest.size());
        for (FriendsCodec.Message message : shown) {
            if (message.ts >= from || ids.contains(message.id)) continue;
            out.add(message);
        }
        out.addAll(latest);
        return Collections.unmodifiableList(out);
    }

    static List<FriendsCodec.Message> mergeOlder(List<FriendsCodec.Message> shown, List<FriendsCodec.Message> older) {
        HashSet<String> ids = new HashSet<String>();
        for (FriendsCodec.Message message : shown) {
            ids.add(message.id);
        }
        long before = shown.isEmpty() ? Long.MAX_VALUE : shown.get((int)0).ts;
        ArrayList<FriendsCodec.Message> out = new ArrayList<FriendsCodec.Message>(shown.size() + older.size());
        for (FriendsCodec.Message message : older) {
            if (message.ts > before || ids.contains(message.id)) continue;
            out.add(message);
        }
        out.addAll(shown);
        return Collections.unmodifiableList(out);
    }

    private void answer(final String path, final String body, String id, String missing, final String fallback, final String dropUser, final Done done) {
        if (!FriendsCodec.userId(id)) {
            done.done(missing);
            return;
        }
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = FriendsFeed.this.transport.post(path, body);
                final String failure = FriendsFeed.failure(reply, fallback);
                FriendsFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        if (failure == null) {
                            FriendsFeed.this.nextPoll = 0L;
                            if (dropUser != null) {
                                FriendsFeed.this.drop(dropUser);
                            }
                        }
                        done.done(failure);
                    }
                });
            }
        });
    }

    private void drop(String userId) {
        ArrayList<FriendsCodec.Friend> next = new ArrayList<FriendsCodec.Friend>(this.friends.size());
        for (FriendsCodec.Friend friend : this.friends) {
            if (friend.userId.equals(userId)) continue;
            next.add(friend);
        }
        this.friends = Collections.unmodifiableList(next);
        Conversation open = this.conversation;
        if (open != null && open.is(userId, false)) {
            this.close();
        }
        this.changed();
    }

    private void apply(FriendsCodec.Presence update) {
        List<FriendsCodec.Friend> current = this.friends;
        ArrayList<FriendsCodec.Friend> next = new ArrayList<FriendsCodec.Friend>(current.size());
        boolean found = false;
        for (FriendsCodec.Friend friend : current) {
            if (friend.userId.equals(update.userId)) {
                String place;
                found = true;
                boolean online = !"offline".equals(update.status);
                boolean playing = "playing".equals(update.status);
                String string = playing ? "game" : (online ? (friend.place == null ? "launcher" : friend.place) : (place = null));
                String status = playing ? (update.server == null ? Lang.tr("friends.status.playing") : Lang.tr("friends.status.playing_on", update.server)) : (online ? Lang.tr("menu.friends.online") : Lang.tr("menu.friends.offline"));
                next.add(friend.withPresence(online, playing, place, status, playing ? update.server : null));
                continue;
            }
            next.add(friend);
        }
        if (found) {
            this.friends = Collections.unmodifiableList(next);
            this.changed();
        }
    }

    private List<FriendsCodec.Friend> withOpenRead(List<FriendsCodec.Friend> list) {
        Conversation open = this.conversation;
        if (open == null || open.loading || open.room) {
            return list;
        }
        ArrayList<FriendsCodec.Friend> next = new ArrayList<FriendsCodec.Friend>(list.size());
        for (FriendsCodec.Friend friend : list) {
            next.add(friend.userId.equals(open.id) && friend.unread > 0 ? friend.read() : friend);
        }
        return Collections.unmodifiableList(next);
    }

    private List<FriendsCodec.Room> roomsWithOpenRead(List<FriendsCodec.Room> list) {
        Conversation open = this.conversation;
        if (open == null || open.loading || !open.room) {
            return list;
        }
        ArrayList<FriendsCodec.Room> next = new ArrayList<FriendsCodec.Room>(list.size());
        for (FriendsCodec.Room room : list) {
            next.add(room.id.equals(open.id) && room.unread > 0 ? room.read() : room);
        }
        return Collections.unmodifiableList(next);
    }

    private List<FriendsCodec.Request> filter(boolean incoming) {
        ArrayList<FriendsCodec.Request> out = new ArrayList<FriendsCodec.Request>();
        for (FriendsCodec.Request request : this.requests) {
            if (request.incoming != incoming) continue;
            out.add(request);
        }
        return Collections.unmodifiableList(out);
    }

    private void later(Runnable task) {
        this.inbox.add(task);
    }

    private void changed() {
        ++this.version;
    }

    static String failure(HttpTransport.Reply reply, String fallback) {
        if (reply.success()) {
            return null;
        }
        if (reply.status() == 0) {
            return Lang.tr("net.offline", fallback.toLowerCase(Locale.ROOT));
        }
        if (reply.status() == 401) {
            return Lang.tr("friends.error.login");
        }
        String said = ServiceMessage.from(reply.body());
        return said != null ? said : fallback + " (" + reply.status() + ")";
    }

    public static final class Conversation {
        public final String id;
        public final boolean room;
        public final List<FriendsCodec.Message> messages;
        public final boolean hasMore;
        public final long peerReadAt;
        public final boolean loading;
        public final boolean loadingOlder;

        Conversation(String id, boolean room, List<FriendsCodec.Message> messages, boolean hasMore, long peerReadAt, boolean loading, boolean loadingOlder) {
            this.id = id;
            this.room = room;
            this.messages = messages;
            this.hasMore = hasMore;
            this.peerReadAt = peerReadAt;
            this.loading = loading;
            this.loadingOlder = loadingOlder;
        }

        Conversation olderLoading(boolean value) {
            return new Conversation(this.id, this.room, this.messages, this.hasMore, this.peerReadAt, this.loading, value);
        }

        boolean is(String otherId, boolean otherRoom) {
            return this.room == otherRoom && this.id.equals(otherId);
        }
    }

    public static interface Transport {
        public HttpTransport.Reply get(String var1);

        public HttpTransport.Reply post(String var1, String var2);
    }

    public static interface SignedIn {
        public boolean signedIn();
    }

    public static interface Done {
        public void done(String var1);
    }

    private static final class VoiceDraft {
        final String id;
        final boolean room;
        final String replyToId;
        final Done done;

        VoiceDraft(String id, boolean room, String replyToId, Done done) {
            this.id = id;
            this.room = room;
            this.replyToId = replyToId;
            this.done = done;
        }
    }

    public static interface Peeked {
        public void peeked(List<FriendsCodec.Message> var1);
    }
}


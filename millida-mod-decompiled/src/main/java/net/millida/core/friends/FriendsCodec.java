/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.friends;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.friends.ChatContent;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.SafeText;
import net.millida.core.waypoints.WaypointShare;

public final class FriendsCodec {
    static final int MAX_FRIENDS = 500;
    static final int MAX_STICKERS = 500;
    static final int MAX_REQUESTS = 200;
    static final int MAX_ROOMS = 100;
    static final int MAX_MESSAGES = 200;
    static final int MAX_NICK = 32;
    static final int MAX_TITLE = 48;
    static final int MAX_STATUS = 80;
    static final int MAX_FILE_NAME = 80;
    static final int MAX_PEAKS = 64;
    static final int MAX_REPLY = 120;
    static final long MAX_VOICE_MILLIS = 600000L;
    static final int MAX_URL = 400;
    public static final int MAX_TEXT = 1000;

    private FriendsCodec() {
    }

    public static List<Friend> friends(String body) {
        JsonValue list;
        JsonValue jsonValue = list = body == null ? JsonValue.NULL : Json.parse(body).get("friends");
        if (!list.isArray()) {
            return null;
        }
        ArrayList<Friend> out = new ArrayList<Friend>();
        for (JsonValue raw : list.items()) {
            if (out.size() >= 500) break;
            String id = raw.get("userId").asString(null);
            if (!FriendsCodec.userId(id)) continue;
            String nickname = FriendsCodec.clean(raw.get("nickname").asString(null), 32, id);
            boolean online = raw.get("online").asBoolean(false);
            String place = FriendsCodec.place(raw.get("place").asString(null));
            String slug = raw.get("publicSlug").asString(null);
            out.add(new Friend(id, nickname, FriendsCodec.clean(raw.get("displayName").asString(null), 32, nickname), online, online && raw.get("playing").asBoolean(false), online ? place : null, FriendsCodec.clean(raw.get("text").asString(null), 80, ""), FriendsCodec.blankToNull(SafeText.clean(raw.get("serverName").asString(null), 80)), FriendsCodec.blankToNull(SafeText.clean(raw.get("gameNick").asString(null), 32)), Math.max(0, Math.min(9999, raw.get("unread").asInt(0))), (long)raw.get("lastMessageAt").asDouble(0.0), FriendsCodec.userId(slug) ? slug : null, online && raw.get("playing").asBoolean(false) ? FriendsCodec.blankToNull(SafeText.clean(raw.get("serverIp").asString(null), 80)) : null));
        }
        return Collections.unmodifiableList(out);
    }

    public static List<Request> requests(String body) {
        JsonValue root;
        JsonValue jsonValue = root = body == null ? JsonValue.NULL : Json.parse(body);
        if (!root.get("incoming").isArray() && !root.get("outgoing").isArray()) {
            return null;
        }
        ArrayList<Request> out = new ArrayList<Request>();
        FriendsCodec.readRequests(root.get("incoming"), true, out);
        FriendsCodec.readRequests(root.get("outgoing"), false, out);
        return Collections.unmodifiableList(out);
    }

    private static void readRequests(JsonValue list, boolean incoming, List<Request> out) {
        if (!list.isArray()) {
            return;
        }
        for (JsonValue raw : list.items()) {
            if (out.size() >= 200) {
                return;
            }
            String id = raw.get("id").asString(null);
            String user = raw.get("userId").asString(null);
            if (!FriendsCodec.userId(id) || !FriendsCodec.userId(user)) continue;
            out.add(new Request(id, user, FriendsCodec.clean(raw.get("nickname").asString(null), 32, user), incoming));
        }
    }

    public static List<Room> rooms(String body) {
        JsonValue list;
        JsonValue jsonValue = list = body == null ? JsonValue.NULL : Json.parse(body).get("rooms");
        if (!list.isArray()) {
            return null;
        }
        ArrayList<Room> out = new ArrayList<Room>();
        for (JsonValue raw : list.items()) {
            if (out.size() >= 100) break;
            String id = raw.get("id").asString(null);
            if (!FriendsCodec.userId(id)) continue;
            JsonValue members = raw.get("members");
            out.add(new Room(id, FriendsCodec.clean(raw.get("title").asString(null), 48, Lang.tr("friends.default_group")), members.isArray() ? members.size() : 0, Math.max(0, Math.min(9999, raw.get("unread").asInt(0))), (long)raw.get("lastMessageAt").asDouble(0.0)));
        }
        return Collections.unmodifiableList(out);
    }

    public static Page page(String body) {
        JsonValue root;
        JsonValue jsonValue = root = body == null ? JsonValue.NULL : Json.parse(body);
        if (!root.get("messages").isArray()) {
            return null;
        }
        ArrayList<Message> out = new ArrayList<Message>();
        for (JsonValue raw : root.get("messages").items()) {
            if (out.size() >= 200) break;
            Message message = FriendsCodec.message(raw);
            if (message == null) continue;
            out.add(message);
        }
        JsonValue read = root.get("peerReadAt");
        return new Page(Collections.unmodifiableList(out), root.get("hasMore").asBoolean(false), read.isNumber() ? (long)read.asDouble(0.0) : 0L);
    }

    static Message message(JsonValue raw) {
        String id = raw.get("id").asString(null);
        if (!FriendsCodec.userId(id)) {
            return null;
        }
        boolean deleted = raw.get("deleted").asBoolean(false);
        JsonValue attachment = deleted ? JsonValue.NULL : raw.get("attachment");
        String kind = attachment.isObject() ? attachment.get("kind").asString(null) : null;
        long duration = (long)Math.max(0.0, Math.min(600000.0, attachment.get("durationMs").asDouble(0.0)));
        String from = raw.get("fromNick").asString(null);
        return new Message(id, raw.get("me").asBoolean(false), deleted ? "" : SafeText.clean(raw.get("text").asString(null), 1000), (long)raw.get("ts").asDouble(0.0), deleted, raw.get("editedAt").isNumber(), kind == null ? null : FriendsCodec.attachmentKind(kind), kind == null ? null : FriendsCodec.blankToNull(SafeText.clean(attachment.get("name").asString(null), 80)), duration, FriendsCodec.peaks(attachment.get("peaks")), from == null ? null : FriendsCodec.clean(from, 32, Lang.tr("friends.default_member")), deleted ? null : FriendsCodec.reply(raw.get("replyTo")), deleted ? Collections.emptyList() : FriendsCodec.reactions(raw.get("reactions")));
    }

    static Reply reply(JsonValue raw) {
        String id;
        String string = id = raw.isObject() ? raw.get("id").asString(null) : null;
        if (!FriendsCodec.userId(id)) {
            return null;
        }
        boolean deleted = raw.get("deleted").asBoolean(false);
        String kind = deleted ? null : raw.get("kind").asString(null);
        return new Reply(id, raw.get("me").asBoolean(false), deleted ? "" : SafeText.clean(raw.get("text").asString(null), 120), deleted, kind == null || kind.isEmpty() ? null : FriendsCodec.attachmentKind(kind));
    }

    static List<Reaction> reactions(JsonValue list) {
        if (!list.isArray()) {
            return Collections.emptyList();
        }
        ArrayList<Reaction> out = new ArrayList<Reaction>();
        for (JsonValue raw : list.items()) {
            String emoji = raw.get("emoji").asString(null);
            int count = Math.max(0, Math.min(9999, raw.get("count").asInt(0)));
            if (ChatContent.reactionIndex(emoji) < 0 || count == 0 || out.size() >= ChatContent.REACTIONS.length) continue;
            boolean seen = false;
            for (Reaction each : out) {
                seen |= each.emoji.equals(emoji);
            }
            if (seen) continue;
            out.add(new Reaction(emoji, count, raw.get("mine").asBoolean(false)));
        }
        return Collections.unmodifiableList(out);
    }

    public static Message view(String body) {
        return body == null ? null : FriendsCodec.message(Json.parse(body));
    }

    static int[] peaks(JsonValue list) {
        if (!list.isArray()) {
            return new int[0];
        }
        int count = Math.min(64, list.size());
        int[] out = new int[count];
        for (int i = 0; i < count; ++i) {
            out[i] = Math.max(0, Math.min(100, list.get(i).asInt(0)));
        }
        return out;
    }

    public static Presence presence(JsonValue data) {
        JsonValue update = data == null ? JsonValue.NULL : data.get("u");
        String id = update.get("id").asString(null);
        String status = update.get("status").asString(null);
        if (!FriendsCodec.userId(id) || !"online".equals(status) && !"playing".equals(status) && !"offline".equals(status)) {
            return null;
        }
        return new Presence(id, status, FriendsCodec.blankToNull(SafeText.clean(update.get("server").asString(null), 80)));
    }

    static String typingFrom(JsonValue data) {
        String from = data == null ? null : data.get("typing").get("from").asString(null);
        return FriendsCodec.userId(from) ? from : null;
    }

    public static String sendBody(String text) {
        return FriendsCodec.sendBody(text, null);
    }

    public static String sendBody(String text, String replyToId) {
        return "{\"text\":\"" + Json.escape(text) + "\"" + (FriendsCodec.userId(replyToId) ? ",\"replyToId\":\"" + Json.escape(replyToId) + "\"" : "") + "}";
    }

    public static String voiceNoteBody(String base64, int[] peaks) {
        return "{\"dataBase64\":\"" + Json.escape(base64) + "\",\"peaks\":" + FriendsCodec.numbers(peaks) + "}";
    }

    static Uploaded uploaded(String body) {
        JsonValue root = body == null ? JsonValue.NULL : Json.parse(body);
        String url = root.get("url").asString(null);
        if (!"voice".equals(root.get("kind").asString(null)) || url == null || url.length() > 400 || !url.startsWith("https://")) {
            return null;
        }
        long duration = (long)Math.max(0.0, Math.min(600000.0, root.get("durationMs").asDouble(0.0)));
        return new Uploaded(url, FriendsCodec.blankToNull(SafeText.clean(root.get("name").asString(null), 80)), duration, FriendsCodec.peaks(root.get("peaks")));
    }

    public static String voiceSendBody(Uploaded voice, String replyToId) {
        return "{\"attachment\":{\"url\":\"" + Json.escape(voice.url) + "\",\"kind\":\"voice\"" + (voice.name == null ? "" : ",\"name\":\"" + Json.escape(voice.name) + "\"") + ",\"durationMs\":" + voice.durationMillis + ",\"peaks\":" + FriendsCodec.numbers(voice.peaks) + "}" + (FriendsCodec.userId(replyToId) ? ",\"replyToId\":\"" + Json.escape(replyToId) + "\"" : "") + "}";
    }

    private static String numbers(int[] values) {
        StringBuilder out = new StringBuilder("[");
        int count = values == null ? 0 : Math.min(64, values.length);
        for (int i = 0; i < count; ++i) {
            out.append(i == 0 ? "" : ",").append(Math.max(0, Math.min(100, values[i])));
        }
        return out.append(']').toString();
    }

    public static String reactBody(String emoji) {
        return "{\"emoji\":\"" + Json.escape(emoji) + "\"}";
    }

    public static String idBody(String id) {
        return "{\"id\":\"" + Json.escape(id) + "\"}";
    }

    public static String requestBody(String nickname) {
        return "{\"nickname\":\"" + Json.escape(SafeText.clean(nickname, 32)) + "\"}";
    }

    public static Map<String, Integer> streaks(String body) {
        JsonValue all = body == null ? JsonValue.NULL : Json.parse(body).get("streaks");
        HashMap<String, Integer> out = new HashMap<String, Integer>();
        if (!all.isObject()) {
            return out;
        }
        for (String key : all.keys()) {
            int days = all.get(key).asInt(0);
            if (!FriendsCodec.userId(key) || days <= 0 || out.size() >= 500) continue;
            out.put(key, Math.min(9999, days));
        }
        return out;
    }

    public static List<Sticker> stickers(String body) {
        ArrayList<Sticker> out = new ArrayList<Sticker>();
        JsonValue packs = body == null ? JsonValue.NULL : Json.parse(body).get("packs");
        for (int p = 0; packs.isArray() && p < packs.size(); ++p) {
            JsonValue list = packs.get(p).get("stickers");
            for (int i = 0; list.isArray() && i < list.size() && out.size() < 500; ++i) {
                String id = list.get(i).get("id").asString(null);
                String url = list.get(i).get("url").asString(null);
                if (!FriendsCodec.userId(id) || url == null || url.isEmpty() || url.length() > 400) continue;
                out.add(new Sticker(id, url, FriendsCodec.clean(list.get(i).get("alt").asString(null), 80, "")));
            }
        }
        return out;
    }

    public static String stickerSendBody(Sticker sticker, String replyToId) {
        return "{\"attachment\":{\"url\":\"" + Json.escape(sticker.url) + "\",\"kind\":\"sticker\",\"stickerId\":\"" + Json.escape(sticker.id) + "\"}" + (FriendsCodec.userId(replyToId) ? ",\"replyToId\":\"" + Json.escape(replyToId) + "\"" : "") + "}";
    }

    public static String userIdBody(String userId) {
        return "{\"userId\":\"" + Json.escape(userId) + "\"}";
    }

    public static boolean userId(String value) {
        return value != null && value.matches("[A-Za-z0-9_-]{1,40}");
    }

    static String place(String raw) {
        return "game".equals(raw) || "launcher".equals(raw) || "web".equals(raw) ? raw : null;
    }

    static String attachmentKind(String raw) {
        return "image".equals(raw) || "voice".equals(raw) || "sticker".equals(raw) ? raw : "file";
    }

    private static String clean(String raw, int max, String fallback) {
        String clean = SafeText.clean(raw, max);
        return clean.isEmpty() ? fallback : clean;
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    public static final class Friend {
        public final String userId;
        public final String nickname;
        public final String displayName;
        public final boolean online;
        public final boolean playing;
        public final String place;
        public final String status;
        public final String serverName;
        public final String gameNick;
        public final int unread;
        public final long lastMessageAt;
        public final String publicSlug;
        public final String serverIp;

        Friend(String userId, String nickname, String displayName, boolean online, boolean playing, String place, String status, String serverName, String gameNick, int unread, long lastMessageAt, String publicSlug) {
            this(userId, nickname, displayName, online, playing, place, status, serverName, gameNick, unread, lastMessageAt, publicSlug, null);
        }

        Friend(String userId, String nickname, String displayName, boolean online, boolean playing, String place, String status, String serverName, String gameNick, int unread, long lastMessageAt, String publicSlug, String serverIp) {
            this.userId = userId;
            this.nickname = nickname;
            this.displayName = displayName;
            this.online = online;
            this.playing = playing;
            this.place = place;
            this.status = status;
            this.serverName = serverName;
            this.gameNick = gameNick;
            this.unread = unread;
            this.lastMessageAt = lastMessageAt;
            this.publicSlug = publicSlug;
            this.serverIp = serverIp;
        }

        Friend withPresence(boolean online, boolean playing, String place, String status, String serverName) {
            String ip = playing && serverName != null && serverName.equals(this.serverName) ? this.serverIp : null;
            return new Friend(this.userId, this.nickname, this.displayName, online, playing, place, status, serverName, playing ? this.gameNick : null, this.unread, this.lastMessageAt, this.publicSlug, ip);
        }

        Friend read() {
            return new Friend(this.userId, this.nickname, this.displayName, this.online, this.playing, this.place, this.status, this.serverName, this.gameNick, 0, this.lastMessageAt, this.publicSlug, this.serverIp);
        }
    }

    public static final class Request {
        public final String id;
        public final String userId;
        public final String nickname;
        public final boolean incoming;

        Request(String id, String userId, String nickname, boolean incoming) {
            this.id = id;
            this.userId = userId;
            this.nickname = nickname;
            this.incoming = incoming;
        }
    }

    public static final class Room {
        public final String id;
        public final String title;
        public final int members;
        public final int unread;
        public final long lastMessageAt;

        Room(String id, String title, int members, int unread, long lastMessageAt) {
            this.id = id;
            this.title = title;
            this.members = members;
            this.unread = unread;
            this.lastMessageAt = lastMessageAt;
        }

        Room read() {
            return new Room(this.id, this.title, this.members, 0, this.lastMessageAt);
        }
    }

    public static final class Message {
        public final String id;
        public final boolean mine;
        public final String text;
        public final long ts;
        public final boolean deleted;
        public final boolean edited;
        public final String attachment;
        public final String attachmentName;
        public final long durationMillis;
        public final int[] peaks;
        public final String fromNick;
        public final Reply replyTo;
        public final List<Reaction> reactions;
        public final ChatContent.Invite invite;
        public final ChatContent.CallLog call;
        public final WaypointShare.Shared mark;

        Message(String id, boolean mine, String text, long ts, boolean deleted, boolean edited, String attachment, String attachmentName, long durationMillis, int[] peaks, String fromNick, Reply replyTo, List<Reaction> reactions) {
            this.id = id;
            this.mine = mine;
            this.text = text;
            this.ts = ts;
            this.deleted = deleted;
            this.edited = edited;
            this.attachment = attachment;
            this.attachmentName = attachmentName;
            this.durationMillis = durationMillis;
            this.peaks = peaks;
            this.fromNick = fromNick;
            this.replyTo = replyTo;
            this.reactions = reactions;
            this.invite = deleted ? null : ChatContent.invite(text);
            this.call = deleted || this.invite != null ? null : ChatContent.callLog(text);
            this.mark = deleted || this.invite != null || this.call != null ? null : WaypointShare.parse(text);
        }

        public String shown() {
            return ChatContent.withEmoji(this.text);
        }

        Message keepingReply(Message before) {
            if (this.replyTo != null || this.deleted || before == null || before.replyTo == null) {
                return this;
            }
            return new Message(this.id, this.mine, this.text, this.ts, this.deleted, this.edited, this.attachment, this.attachmentName, this.durationMillis, this.peaks, this.fromNick, before.replyTo, this.reactions);
        }

        Message withReactions(List<Reaction> value) {
            return new Message(this.id, this.mine, this.text, this.ts, this.deleted, this.edited, this.attachment, this.attachmentName, this.durationMillis, this.peaks, this.fromNick, this.replyTo, value);
        }

        public boolean reacted(String emoji) {
            for (Reaction each : this.reactions) {
                if (!each.emoji.equals(emoji)) continue;
                return each.mine;
            }
            return false;
        }

        public boolean picture() {
            return !this.deleted && ("image".equals(this.attachment) || "sticker".equals(this.attachment));
        }
    }

    public static final class Page {
        public final List<Message> messages;
        public final boolean hasMore;
        public final long peerReadAt;

        Page(List<Message> messages, boolean hasMore, long peerReadAt) {
            this.messages = messages;
            this.hasMore = hasMore;
            this.peerReadAt = peerReadAt;
        }
    }

    public static final class Reply {
        public final String id;
        public final boolean mine;
        public final String text;
        public final boolean deleted;
        public final String kind;

        Reply(String id, boolean mine, String text, boolean deleted, String kind) {
            this.id = id;
            this.mine = mine;
            this.text = text;
            this.deleted = deleted;
            this.kind = kind;
        }
    }

    public static final class Reaction {
        public final String emoji;
        public final int count;
        public final boolean mine;

        Reaction(String emoji, int count, boolean mine) {
            this.emoji = emoji;
            this.count = count;
            this.mine = mine;
        }
    }

    public static final class Presence {
        public final String userId;
        public final String status;
        public final String server;

        Presence(String userId, String status, String server) {
            this.userId = userId;
            this.status = status;
            this.server = server;
        }
    }

    public static final class Uploaded {
        public final String url;
        public final String name;
        public final long durationMillis;
        public final int[] peaks;

        Uploaded(String url, String name, long durationMillis, int[] peaks) {
            this.url = url;
            this.name = name;
            this.durationMillis = durationMillis;
            this.peaks = peaks;
        }
    }

    public static final class Sticker {
        public final String id;
        public final String url;
        public final String alt;

        Sticker(String id, String url, String alt) {
            this.id = id;
            this.url = url;
            this.alt = alt;
        }
    }
}


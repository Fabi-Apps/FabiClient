/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.duo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.millida.core.duo.DuoEmote;
import net.millida.core.duo.DuoEmotes;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class DuoCodec {
    public static final int MAX_WATCHED = 32;

    private DuoCodec() {
    }

    public static String invite(UUID self, UUID target, String emote) {
        return "{\"self\":\"" + self + "\",\"target\":\"" + target + "\",\"emote\":\"" + Json.escape(emote) + "\"}";
    }

    public static String answer(String id, boolean accept) {
        return "{\"id\":\"" + Json.escape(id) + "\",\"accept\":" + accept + "}";
    }

    public static String cancel(String id) {
        return "{\"id\":\"" + Json.escape(id) + "\"}";
    }

    public static String poll(UUID self, List<UUID> players) {
        StringBuilder out = new StringBuilder("{\"self\":\"").append(self).append("\",\"players\":[");
        int count = Math.min(players.size(), 32);
        for (int i = 0; i < count; ++i) {
            if (i > 0) {
                out.append(',');
            }
            out.append('\"').append(players.get(i)).append('\"');
        }
        return out.append("]}").toString();
    }

    public static Answer parseAnswer(String body) {
        boolean ok;
        if (body == null) {
            return Answer.silent();
        }
        JsonValue root = Json.parse(body);
        if (!root.isObject()) {
            return Answer.silent();
        }
        return new Answer(ok, (ok = root.get("ok").asBoolean(false)) ? null : DuoCodec.safeCode(root.get("code").asString(null)), DuoCodec.safeId(root.get("id").asString(null)), (long)root.get("now").asDouble(0.0), (long)root.get("expiresAt").asDouble(0.0), (long)root.get("startAt").asDouble(0.0));
    }

    public static Feed parseFeed(String body) {
        if (body == null) {
            return null;
        }
        JsonValue root = Json.parse(body);
        if (!root.isObject()) {
            return null;
        }
        ArrayList<Invite> invites = new ArrayList<Invite>();
        for (JsonValue item : root.get("invites").items()) {
            Invite invite = DuoCodec.invite(item);
            if (invite == null) continue;
            invites.add(invite);
        }
        ArrayList<Session> sessions = new ArrayList<Session>();
        for (JsonValue item : root.get("sessions").items()) {
            Session session = DuoCodec.session(item);
            if (session == null) continue;
            sessions.add(session);
        }
        return new Feed((long)root.get("now").asDouble(0.0), Collections.unmodifiableList(invites), Collections.unmodifiableList(sessions), (long)root.get("pollMs").asDouble(0.0));
    }

    public static Feed parsePublication(JsonValue data) {
        if (data == null || !data.isObject()) {
            return null;
        }
        Invite invite = DuoCodec.invite(data.get("invite"));
        Session session = DuoCodec.session(data.get("session"));
        if (invite == null && session == null) {
            return null;
        }
        return new Feed((long)data.get("now").asDouble(0.0), invite == null ? Collections.emptyList() : Collections.singletonList(invite), session == null ? Collections.emptyList() : Collections.singletonList(session), 0L);
    }

    private static Invite invite(JsonValue item) {
        if (!item.isObject()) {
            return null;
        }
        String id = DuoCodec.safeId(item.get("id").asString(null));
        UUID from = DuoCodec.uuid(item.get("from").asString(null));
        DuoEmote emote = DuoEmotes.byCode(item.get("emote").asString(null));
        if (id == null || from == null || emote == null) {
            return null;
        }
        return new Invite(id, from, DuoCodec.safeName(item.get("fromName").asString(null)), emote, (long)item.get("expiresAt").asDouble(0.0));
    }

    private static Session session(JsonValue item) {
        if (!item.isObject()) {
            return null;
        }
        String id = DuoCodec.safeId(item.get("id").asString(null));
        UUID a = DuoCodec.uuid(item.get("a").asString(null));
        UUID b = DuoCodec.uuid(item.get("b").asString(null));
        DuoEmote emote = DuoEmotes.byCode(item.get("emote").asString(null));
        String status = item.get("status").asString("");
        if (id == null || a == null || b == null || emote == null || a.equals(b)) {
            return null;
        }
        return new Session(id, emote, a, b, (long)item.get("startAt").asDouble(0.0), status);
    }

    static UUID uuid(String raw) {
        if (raw == null || raw.length() != 36) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        }
        catch (IllegalArgumentException malformed) {
            return null;
        }
    }

    static String safeId(String raw) {
        return raw != null && raw.matches("[A-Za-z0-9_-]{1,64}") ? raw : null;
    }

    static String safeCode(String raw) {
        return raw != null && raw.matches("[A-Z_]{1,32}") ? raw : "UNAVAILABLE";
    }

    static String safeName(String raw) {
        if (raw == null) {
            return "";
        }
        String clean = raw.replaceAll("\u00a7.", "").replaceAll("[^A-Za-z0-9_\\-\\p{L} ]", "");
        return clean.length() > 32 ? clean.substring(0, 32) : clean;
    }

    public static final class Answer {
        public final boolean ok;
        public final String code;
        public final String id;
        public final long now;
        public final long expiresAt;
        public final long startAt;

        Answer(boolean ok, String code, String id, long now, long expiresAt, long startAt) {
            this.ok = ok;
            this.code = code;
            this.id = id;
            this.now = now;
            this.expiresAt = expiresAt;
            this.startAt = startAt;
        }

        static Answer silent() {
            return new Answer(false, "UNAVAILABLE", null, 0L, 0L, 0L);
        }
    }

    public static final class Invite {
        public final String id;
        public final UUID from;
        public final String fromName;
        public final DuoEmote emote;
        public final long expiresAt;

        Invite(String id, UUID from, String fromName, DuoEmote emote, long expiresAt) {
            this.id = id;
            this.from = from;
            this.fromName = fromName;
            this.emote = emote;
            this.expiresAt = expiresAt;
        }
    }

    public static final class Session {
        public final String id;
        public final DuoEmote emote;
        public final UUID a;
        public final UUID b;
        public final long startAt;
        public final String status;

        Session(String id, DuoEmote emote, UUID a, UUID b, long startAt, String status) {
            this.id = id;
            this.emote = emote;
            this.a = a;
            this.b = b;
            this.startAt = startAt;
            this.status = status;
        }

        public boolean accepted() {
            return "accepted".equals(this.status);
        }
    }

    public static final class Feed {
        public final long now;
        public final List<Invite> invites;
        public final List<Session> sessions;
        public final long pollMillis;

        Feed(long now, List<Invite> invites, List<Session> sessions, long pollMillis) {
            this.now = now;
            this.invites = invites;
            this.sessions = sessions;
            this.pollMillis = pollMillis;
        }
    }
}


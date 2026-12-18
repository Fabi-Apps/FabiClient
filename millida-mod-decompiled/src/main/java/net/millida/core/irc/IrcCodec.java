/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.irc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.millida.core.i18n.Lang;
import net.millida.core.irc.IrcMessage;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.SafeText;

public final class IrcCodec {
    static final int MAX_NICK = 32;
    static final int MAX_MESSAGES = 100;
    static final int MAX_BLOCKED = 2000;

    private IrcCodec() {
    }

    public static History history(String body) {
        JsonValue jsonValue;
        if (body == null) {
            return null;
        }
        JsonValue root = Json.parse(body);
        if (!root.isObject() || !root.get("messages").isArray()) {
            return null;
        }
        ArrayList<IrcMessage> messages = new ArrayList<IrcMessage>();
        for (JsonValue jsonValue2 : root.get("messages").items()) {
            IrcMessage message = IrcCodec.message(jsonValue2);
            if (message == null || messages.size() >= 100) continue;
            messages.add(message);
        }
        LinkedHashSet<String> blocked = null;
        if (root.get("blocked").isArray()) {
            blocked = new LinkedHashSet<String>();
            for (JsonValue id : root.get("blocked").items()) {
                String value = id.asString(null);
                if (!IrcCodec.userId(value) || blocked.size() >= 2000) continue;
                blocked.add(value);
            }
        }
        long mutedUntil = (jsonValue = root.get("mutedUntil")).isNumber() ? (long)jsonValue.asDouble(0.0) : 0L;
        return new History(Collections.unmodifiableList(messages), blocked == null ? null : Collections.unmodifiableSet(blocked), mutedUntil);
    }

    public static Event publication(JsonValue data) {
        if (data == null || !data.isObject() || !"irc".equals(data.get("t").asString(null))) {
            return null;
        }
        if (data.get("d").isNumber()) {
            long removed = (long)data.get("d").asDouble(0.0);
            return removed > 0L ? new Event(null, removed) : null;
        }
        IrcMessage message = IrcCodec.message(data.get("m"));
        return message == null ? null : new Event(message, 0L);
    }

    public static IrcMessage message(JsonValue raw) {
        if (raw == null || !raw.isObject() || !raw.get("id").isNumber()) {
            return null;
        }
        long id = (long)raw.get("id").asDouble(0.0);
        String userId = raw.get("userId").asString(null);
        String text = SafeText.clean(raw.get("text").asString(null), 256);
        String nick = SafeText.clean(raw.get("nick").asString(null), 32);
        if (id <= 0L || !IrcCodec.userId(userId) || text.isEmpty()) {
            return null;
        }
        return new IrcMessage(id, userId, nick.isEmpty() ? Lang.tr("hud.target.player") : nick, text, (long)raw.get("ts").asDouble(0.0));
    }

    static boolean userId(String value) {
        return value != null && value.matches("[A-Za-z0-9_-]{1,40}");
    }

    public static String sendBody(String text) {
        return "{\"text\":\"" + Json.escape(text) + "\"}";
    }

    public static final class History {
        public final List<IrcMessage> messages;
        public final Set<String> blocked;
        public final long mutedUntil;

        History(List<IrcMessage> messages, Set<String> blocked, long mutedUntil) {
            this.messages = messages;
            this.blocked = blocked;
            this.mutedUntil = mutedUntil;
        }
    }

    public static final class Event {
        public final IrcMessage message;
        public final long removed;

        Event(IrcMessage message, long removed) {
            this.message = message;
            this.removed = removed;
        }
    }
}


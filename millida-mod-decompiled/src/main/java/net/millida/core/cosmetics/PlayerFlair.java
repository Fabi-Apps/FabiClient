/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.millida.core.json.JsonValue;

public final class PlayerFlair {
    public static final PlayerFlair NONE = new PlayerFlair(null, 0, '\u0000', Collections.emptyList());
    public static final int TAG_MAX = 8;
    public static final int EVENTS_MAX = 3;
    public static final int MONTHS_MAX = 600;
    static final Set<String> GLYPHS = new HashSet<String>(Arrays.asList("\u2744", "\u2726", "\u2694", "\u272a", "\u265b", "\u2600", "\u273f", "\u2764", "\u266b", "\u2620", "\u2691", "\u271a", "\u2618", "\u2666", "\u2605", "\u2603"));
    static final String COLORS = "0123456789abcdef";
    private final String tag;
    private final int plusMonths;
    private final char plusColor;
    private final List<EventBadge> events;

    PlayerFlair(String tag, int plusMonths, char plusColor, List<EventBadge> events) {
        this.tag = tag;
        this.plusMonths = plusMonths;
        this.plusColor = plusColor;
        this.events = events;
    }

    public static PlayerFlair parse(JsonValue value) {
        if (value == null || !value.isObject()) {
            return NONE;
        }
        String tag = PlayerFlair.cleanTag(value.get("tag").asString(null));
        int months = Math.max(0, Math.min(600, value.get("plusMonths").asInt(0)));
        char color = PlayerFlair.color(value.get("plusColor").asString(null));
        ArrayList<EventBadge> events = new ArrayList<EventBadge>();
        JsonValue list = value.get("events");
        if (list.isArray()) {
            for (JsonValue entry : list.items()) {
                if (events.size() >= 3) break;
                String id = entry.get("id").asString(null);
                String glyph = entry.get("glyph").asString(null);
                char tint = PlayerFlair.color(entry.get("color").asString(null));
                if (id == null || id.trim().isEmpty() || glyph == null || !GLYPHS.contains(glyph) || tint == '\u0000') continue;
                events.add(new EventBadge(id.trim(), glyph, tint));
            }
        }
        if (tag == null && months == 0 && color == '\u0000' && events.isEmpty()) {
            return NONE;
        }
        return new PlayerFlair(tag, months, color, Collections.unmodifiableList(events));
    }

    static char color(String raw) {
        if (raw == null) {
            return '\u0000';
        }
        String value = raw.trim().toLowerCase(Locale.ROOT);
        if (value.length() != 1 || COLORS.indexOf(value.charAt(0)) < 0) {
            return '\u0000';
        }
        return value.charAt(0);
    }

    public static String cleanTag(String raw) {
        if (raw == null) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < raw.length() && out.length() < 8; ++i) {
            boolean cyrillic;
            char c = raw.charAt(i);
            boolean latin = c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9';
            boolean bl = cyrillic = c >= '\u0410' && c <= '\u044f' || c == '\u0401' || c == '\u0451';
            if (!latin && !cyrillic && c != '_' && c != '-') continue;
            out.append(c);
        }
        return out.length() == 0 ? null : out.toString();
    }

    public String tag() {
        return this.tag;
    }

    public int plusMonths() {
        return this.plusMonths;
    }

    public char plusColor() {
        return this.plusColor;
    }

    public List<EventBadge> events() {
        return this.events;
    }

    public boolean empty() {
        return this == NONE;
    }

    public static final class EventBadge {
        public final String id;
        public final String glyph;
        public final char color;

        EventBadge(String id, String glyph, char color) {
            this.id = id;
            this.glyph = glyph;
            this.color = color;
        }
    }
}


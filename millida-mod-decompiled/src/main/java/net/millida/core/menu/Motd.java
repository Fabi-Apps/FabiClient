/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.millida.core.json.JsonValue;

final class Motd {
    static final int MAX_LINES = 2;
    static final int DEFAULT_COLOR = -1;
    static final Motd NONE = new Motd(Collections.emptyList());
    private static final char MARK = '\u00a7';
    private static final String CODES = "0123456789abcdefklmnor";
    private static final String[] NAMES = new String[]{"black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white"};
    private static final int[] PALETTE = new int[]{0, 170, 43520, 43690, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
    private static final int MAX_DEPTH = 32;
    final List<List<Run>> lines;

    private Motd(List<List<Run>> lines) {
        this.lines = lines;
    }

    boolean empty() {
        return this.lines.isEmpty();
    }

    static Motd parse(JsonValue description) {
        Builder out = new Builder();
        Motd.component(description, Style.PLAIN, out, 0);
        return out.build();
    }

    static Motd legacy(String text) {
        Builder out = new Builder();
        Motd.legacy(text, Style.PLAIN, out);
        return out.build();
    }

    private static void component(JsonValue value, Style inherited, Builder out, int depth) {
        if (depth > 32 || out.full()) {
            return;
        }
        if (value.isString()) {
            Motd.legacy(value.asString(""), inherited, out);
            return;
        }
        if (value.isNumber() || value.isBoolean()) {
            Motd.legacy(value.toJson(), inherited, out);
            return;
        }
        if (value.isArray()) {
            List<JsonValue> items = value.items();
            if (items.isEmpty()) {
                return;
            }
            JsonValue first = items.get(0);
            Motd.component(first, inherited, out, depth + 1);
            Style base = first.isObject() ? inherited.with(first) : inherited;
            for (int i = 1; i < items.size(); ++i) {
                Motd.component(items.get(i), base, out, depth + 1);
            }
            return;
        }
        if (!value.isObject()) {
            return;
        }
        Style style = inherited.with(value);
        Motd.legacy(Motd.text(value), style, out);
        for (JsonValue extra : value.get("extra").items()) {
            Motd.component(extra, style, out, depth + 1);
        }
    }

    private static String text(JsonValue value) {
        JsonValue text = value.get("text");
        if (text.isString()) {
            return text.asString("");
        }
        if (text.isNumber() || text.isBoolean()) {
            return text.toJson();
        }
        if (value.has("translate")) {
            return value.get("fallback").asString(value.get("translate").asString(""));
        }
        return "";
    }

    private static void legacy(String text, Style base, Builder out) {
        Style current = base;
        int i = 0;
        while (i < text.length() && !out.full()) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < text.length()) {
                char letter = Character.toLowerCase(text.charAt(i + 1));
                if (letter == 'x' && Motd.hex(text, i + 2)) {
                    current = Style.PLAIN.colour(Motd.hexValue(text, i + 2));
                    i += 14;
                    continue;
                }
                current = Motd.code(current, base, CODES.indexOf(letter));
                i += 2;
                continue;
            }
            if (c == '\n') {
                out.newline();
            } else if (c != '\r') {
                out.append(c == '\t' ? (char)' ' : (char)c, current);
            }
            ++i;
        }
    }

    private static Style code(Style current, Style base, int code) {
        if (code < 0) {
            return current;
        }
        if (code < 16) {
            return Style.PLAIN.colour(PALETTE[code]);
        }
        switch (CODES.charAt(code)) {
            case 'k': {
                return current.obfuscated(true);
            }
            case 'l': {
                return current.bold(true);
            }
            case 'm': {
                return current.strikethrough(true);
            }
            case 'n': {
                return current.underline(true);
            }
            case 'o': {
                return current.italic(true);
            }
        }
        return base;
    }

    private static boolean hex(String text, int from) {
        if (from + 12 > text.length()) {
            return false;
        }
        for (int j = 0; j < 6; ++j) {
            if (text.charAt(from + j * 2) == '\u00a7' && Character.digit(text.charAt(from + j * 2 + 1), 16) >= 0) continue;
            return false;
        }
        return true;
    }

    private static int hexValue(String text, int from) {
        int rgb = 0;
        for (int j = 0; j < 6; ++j) {
            rgb = rgb << 4 | Character.digit(text.charAt(from + j * 2 + 1), 16);
        }
        return rgb;
    }

    static int colour(String name) {
        if (name == null) {
            return -1;
        }
        String key = name.trim().toLowerCase(Locale.ROOT);
        if (key.length() == 7 && key.charAt(0) == '#') {
            try {
                return Integer.parseInt(key.substring(1), 16);
            }
            catch (NumberFormatException bad) {
                return -1;
            }
        }
        for (int i = 0; i < NAMES.length; ++i) {
            if (!NAMES[i].equals(key)) continue;
            return PALETTE[i];
        }
        return -1;
    }

    private static final class Builder {
        private final List<List<Run>> lines = new ArrayList<List<Run>>();
        private List<Run> line = new ArrayList<Run>();
        private final StringBuilder pending = new StringBuilder();
        private Style pendingStyle = Style.PLAIN;

        private Builder() {
        }

        boolean full() {
            return this.lines.size() >= 2;
        }

        void append(char c, Style style) {
            if (this.pending.length() > 0 && !this.pendingStyle.same(style)) {
                this.flush();
            }
            this.pendingStyle = style;
            this.pending.append(c);
        }

        void newline() {
            this.flush();
            this.lines.add(this.line);
            this.line = new ArrayList<Run>();
        }

        private void flush() {
            if (this.pending.length() > 0) {
                this.line.add(new Run(this.pending.toString(), this.pendingStyle));
                this.pending.setLength(0);
            }
        }

        Motd build() {
            if (!this.full()) {
                this.newline();
            }
            ArrayList<List<Run>> kept = new ArrayList<List<Run>>();
            for (List<Run> each : this.lines) {
                kept.add(Collections.unmodifiableList(each));
            }
            while (!kept.isEmpty() && Builder.blank((List)kept.get(kept.size() - 1))) {
                kept.remove(kept.size() - 1);
            }
            return kept.isEmpty() ? NONE : new Motd(Collections.unmodifiableList(kept));
        }

        private static boolean blank(List<Run> runs) {
            for (Run run : runs) {
                if (run.text.trim().isEmpty()) continue;
                return false;
            }
            return true;
        }
    }

    static final class Style {
        static final Style PLAIN = new Style(-1, false, false, false, false, false);
        final int rgb;
        final boolean bold;
        final boolean italic;
        final boolean underline;
        final boolean strikethrough;
        final boolean obfuscated;

        private Style(int rgb, boolean bold, boolean italic, boolean underline, boolean strikethrough, boolean obfuscated) {
            this.rgb = rgb;
            this.bold = bold;
            this.italic = italic;
            this.underline = underline;
            this.strikethrough = strikethrough;
            this.obfuscated = obfuscated;
        }

        Style with(JsonValue component) {
            int colour = component.has("color") ? Motd.colour(component.get("color").asString(null)) : -1;
            return new Style(colour == -1 ? this.rgb : colour, component.get("bold").asBoolean(this.bold), component.get("italic").asBoolean(this.italic), component.get("underlined").asBoolean(this.underline), component.get("strikethrough").asBoolean(this.strikethrough), component.get("obfuscated").asBoolean(this.obfuscated));
        }

        Style colour(int value) {
            return new Style(value, false, false, false, false, false);
        }

        Style bold(boolean on) {
            return new Style(this.rgb, on, this.italic, this.underline, this.strikethrough, this.obfuscated);
        }

        Style italic(boolean on) {
            return new Style(this.rgb, this.bold, on, this.underline, this.strikethrough, this.obfuscated);
        }

        Style underline(boolean on) {
            return new Style(this.rgb, this.bold, this.italic, on, this.strikethrough, this.obfuscated);
        }

        Style strikethrough(boolean on) {
            return new Style(this.rgb, this.bold, this.italic, this.underline, on, this.obfuscated);
        }

        Style obfuscated(boolean on) {
            return new Style(this.rgb, this.bold, this.italic, this.underline, this.strikethrough, on);
        }

        boolean same(Style other) {
            return this.rgb == other.rgb && this.bold == other.bold && this.italic == other.italic && this.underline == other.underline && this.strikethrough == other.strikethrough && this.obfuscated == other.obfuscated;
        }
    }

    static final class Run {
        final String text;
        final int rgb;
        final boolean bold;
        final boolean italic;
        final boolean underline;
        final boolean strikethrough;
        final boolean obfuscated;

        Run(String text, Style style) {
            this.text = text;
            this.rgb = style.rgb;
            this.bold = style.bold;
            this.italic = style.italic;
            this.underline = style.underline;
            this.strikethrough = style.strikethrough;
            this.obfuscated = style.obfuscated;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Toml {
    private final String text;
    private int index;

    private Toml(String text) {
        this.text = text;
    }

    static List<Table> parse(String text) {
        ArrayList<Table> tables = new ArrayList<Table>();
        if (text == null) {
            return tables;
        }
        Toml reader = new Toml(text.startsWith("\ufeff") ? text.substring(1) : text);
        Table current = new Table("", false);
        tables.add(current);
        while (reader.index < reader.text.length()) {
            reader.skipBlank();
            if (reader.index >= reader.text.length()) break;
            char c = reader.text.charAt(reader.index);
            if (c == '#') {
                reader.skipLine();
                continue;
            }
            if (c == '[') {
                Table header = reader.header();
                if (header == null) continue;
                current = header;
                tables.add(current);
                continue;
            }
            reader.pair(current);
        }
        return Collections.unmodifiableList(tables);
    }

    private void skipBlank() {
        while (this.index < this.text.length() && Character.isWhitespace(this.text.charAt(this.index))) {
            ++this.index;
        }
    }

    private void skipSpaces() {
        while (this.index < this.text.length() && (this.text.charAt(this.index) == ' ' || this.text.charAt(this.index) == '\t')) {
            ++this.index;
        }
    }

    private void skipLine() {
        while (this.index < this.text.length() && this.text.charAt(this.index) != '\n') {
            ++this.index;
        }
    }

    private Table header() {
        boolean array = this.text.startsWith("[[", this.index);
        int start = this.index + (array ? 2 : 1);
        int end = this.text.indexOf(array ? "]]" : "]", start);
        int newline = this.text.indexOf(10, start);
        if (end < 0 || newline >= 0 && newline < end) {
            this.skipLine();
            return null;
        }
        this.index = end + (array ? 2 : 1);
        this.skipLine();
        return new Table(Toml.unquoteDotted(this.text.substring(start, end)), array);
    }

    private static String unquoteDotted(String raw) {
        StringBuilder out = new StringBuilder();
        for (String part : raw.trim().split("\\.(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)")) {
            String clean = part.trim();
            if (clean.length() >= 2 && (clean.startsWith("\"") && clean.endsWith("\"") || clean.startsWith("'") && clean.endsWith("'"))) {
                clean = clean.substring(1, clean.length() - 1);
            }
            if (out.length() > 0) {
                out.append('.');
            }
            out.append(clean);
        }
        return out.toString();
    }

    private void pair(Table table) {
        int equals = -1;
        for (int i = this.index; i < this.text.length() && this.text.charAt(i) != '\n'; ++i) {
            if (this.text.charAt(i) != '=') continue;
            equals = i;
            break;
        }
        if (equals < 0) {
            this.skipLine();
            return;
        }
        String key = Toml.unquoteDotted(this.text.substring(this.index, equals));
        this.index = equals + 1;
        this.skipSpaces();
        String value = this.value();
        if (value != null && !key.isEmpty()) {
            table.values.put(key, value);
        }
        this.skipLine();
    }

    private String value() {
        if (this.index >= this.text.length()) {
            return null;
        }
        if (this.text.startsWith("\"\"\"", this.index)) {
            return this.multiline("\"\"\"", true);
        }
        if (this.text.startsWith("'''", this.index)) {
            return this.multiline("'''", false);
        }
        char c = this.text.charAt(this.index);
        if (c == '\"') {
            return this.basic();
        }
        if (c == '\'') {
            int end = this.text.indexOf(39, this.index + 1);
            int newline = this.text.indexOf(10, this.index + 1);
            if (end < 0 || newline >= 0 && newline < end) {
                return null;
            }
            String literal = this.text.substring(this.index + 1, end);
            this.index = end + 1;
            return literal;
        }
        if (c == '[' || c == '{') {
            this.skipNested();
            return null;
        }
        int start = this.index;
        while (this.index < this.text.length() && this.text.charAt(this.index) != '\n' && this.text.charAt(this.index) != '#') {
            ++this.index;
        }
        return this.text.substring(start, this.index).trim();
    }

    private String multiline(String quote, boolean escapes) {
        int start = this.index + 3;
        int end = this.text.indexOf(quote, start);
        if (end < 0) {
            this.index = this.text.length();
            return null;
        }
        this.index = end + 3;
        String body = this.text.substring(start, end);
        if (body.startsWith("\r\n")) {
            body = body.substring(2);
        } else if (body.startsWith("\n")) {
            body = body.substring(1);
        }
        return escapes ? Toml.unescape(body) : body;
    }

    private String basic() {
        StringBuilder raw = new StringBuilder();
        int i = this.index + 1;
        while (i < this.text.length()) {
            char c = this.text.charAt(i);
            if (c == '\n') {
                return null;
            }
            if (c == '\\' && i + 1 < this.text.length()) {
                raw.append(c).append(this.text.charAt(i + 1));
                i += 2;
                continue;
            }
            if (c == '\"') {
                this.index = i + 1;
                return Toml.unescape(raw.toString());
            }
            raw.append(c);
            ++i;
        }
        return null;
    }

    private static String unescape(String raw) {
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); ++i) {
            char next;
            char c = raw.charAt(i);
            if (c != '\\' || i + 1 >= raw.length()) {
                out.append(c);
                continue;
            }
            if ((next = raw.charAt(++i)) == 'n') {
                out.append('\n');
                continue;
            }
            if (next == 't') {
                out.append('\t');
                continue;
            }
            if (next == 'r') {
                out.append('\r');
                continue;
            }
            if (next == 'u' && i + 4 < raw.length() && raw.substring(i + 1, i + 5).matches("[0-9a-fA-F]{4}")) {
                out.append((char)Integer.parseInt(raw.substring(i + 1, i + 5), 16));
                i += 4;
                continue;
            }
            if (next == '\n' || next == '\r') {
                while (i + 1 < raw.length() && Character.isWhitespace(raw.charAt(i + 1))) {
                    ++i;
                }
                continue;
            }
            out.append(next);
        }
        return out.toString();
    }

    private void skipNested() {
        int depth = 0;
        while (this.index < this.text.length()) {
            char c = this.text.charAt(this.index);
            if (c == '\"' || c == '\'') {
                int end = this.text.indexOf(c, this.index + 1);
                this.index = end < 0 ? this.text.length() : end + 1;
                continue;
            }
            if (c == '#') {
                this.skipLine();
                continue;
            }
            if (c == '[' || c == '{') {
                ++depth;
            } else if ((c == ']' || c == '}') && --depth == 0) {
                ++this.index;
                return;
            }
            ++this.index;
        }
    }

    static final class Table {
        final String name;
        final boolean array;
        final Map<String, String> values = new LinkedHashMap<String, String>();

        Table(String name, boolean array) {
            this.name = name;
            this.array = array;
        }

        String get(String key) {
            return this.values.get(key);
        }
    }
}


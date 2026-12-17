/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import net.millida.core.json.JsonValue;

public final class Json {
    public static final int MAX_DEPTH = 32;
    public static final int MAX_LENGTH = 0x400000;
    private final String text;
    private int index;
    private int depth;

    private Json(String text) {
        this.text = text;
    }

    public static JsonValue parse(String text) {
        if (text == null || text.isEmpty() || text.length() > 0x400000) {
            return JsonValue.NULL;
        }
        try {
            Json reader = new Json(text);
            reader.skipSpace();
            JsonValue value = reader.readValue();
            reader.skipSpace();
            return reader.index == text.length() ? value : JsonValue.NULL;
        }
        catch (RuntimeException e) {
            return JsonValue.NULL;
        }
    }

    public static String escape(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(raw.length() + 8);
        block7: for (int i = 0; i < raw.length(); ++i) {
            char c = raw.charAt(i);
            switch (c) {
                case '\"': {
                    out.append("\\\"");
                    continue block7;
                }
                case '\\': {
                    out.append("\\\\");
                    continue block7;
                }
                case '\n': {
                    out.append("\\n");
                    continue block7;
                }
                case '\r': {
                    out.append("\\r");
                    continue block7;
                }
                case '\t': {
                    out.append("\\t");
                    continue block7;
                }
                default: {
                    if (c < ' ') {
                        out.append(String.format("\\u%04x", c));
                        continue block7;
                    }
                    out.append(c);
                }
            }
        }
        return out.toString();
    }

    private JsonValue readValue() {
        if (this.depth++ > 32) {
            throw new IllegalStateException("too deep");
        }
        try {
            char c = this.peek();
            switch (c) {
                case '{': {
                    JsonValue jsonValue = this.readObject();
                    return jsonValue;
                }
                case '[': {
                    JsonValue jsonValue = this.readArray();
                    return jsonValue;
                }
                case '\"': {
                    JsonValue jsonValue = JsonValue.of(this.readString());
                    return jsonValue;
                }
                case 't': {
                    this.expect("true");
                    JsonValue jsonValue = JsonValue.of(true);
                    return jsonValue;
                }
                case 'f': {
                    this.expect("false");
                    JsonValue jsonValue = JsonValue.of(false);
                    return jsonValue;
                }
                case 'n': {
                    this.expect("null");
                    JsonValue jsonValue = JsonValue.NULL;
                    return jsonValue;
                }
            }
            JsonValue jsonValue = JsonValue.of(this.readNumber());
            return jsonValue;
        }
        finally {
            --this.depth;
        }
    }

    private JsonValue readObject() {
        char c;
        ++this.index;
        LinkedHashMap<String, JsonValue> members = new LinkedHashMap<String, JsonValue>();
        this.skipSpace();
        if (this.peek() == '}') {
            ++this.index;
            return JsonValue.of(members);
        }
        do {
            this.skipSpace();
            String key = this.readString();
            this.skipSpace();
            if (this.peek() != ':') {
                throw new IllegalStateException("expected colon");
            }
            ++this.index;
            this.skipSpace();
            members.put(key, this.readValue());
            this.skipSpace();
            c = this.peek();
            ++this.index;
            if (c != '}') continue;
            return JsonValue.of(members);
        } while (c == ',');
        throw new IllegalStateException("expected comma");
    }

    private JsonValue readArray() {
        char c;
        ++this.index;
        ArrayList<JsonValue> items = new ArrayList<JsonValue>();
        this.skipSpace();
        if (this.peek() == ']') {
            ++this.index;
            return JsonValue.of(items);
        }
        do {
            this.skipSpace();
            items.add(this.readValue());
            this.skipSpace();
            c = this.peek();
            ++this.index;
            if (c != ']') continue;
            return JsonValue.of(items);
        } while (c == ',');
        throw new IllegalStateException("expected comma");
    }

    private String readString() {
        if (this.peek() != '\"') {
            throw new IllegalStateException("expected string");
        }
        ++this.index;
        StringBuilder out = new StringBuilder();
        block11: while (true) {
            char c;
            if ((c = this.next()) == '\"') {
                return out.toString();
            }
            if (c != '\\') {
                out.append(c);
                continue;
            }
            char escaped = this.next();
            switch (escaped) {
                case '\"': {
                    out.append('\"');
                    continue block11;
                }
                case '\\': {
                    out.append('\\');
                    continue block11;
                }
                case '/': {
                    out.append('/');
                    continue block11;
                }
                case 'b': {
                    out.append('\b');
                    continue block11;
                }
                case 'f': {
                    out.append('\f');
                    continue block11;
                }
                case 'n': {
                    out.append('\n');
                    continue block11;
                }
                case 'r': {
                    out.append('\r');
                    continue block11;
                }
                case 't': {
                    out.append('\t');
                    continue block11;
                }
                case 'u': {
                    if (this.index + 4 > this.text.length()) {
                        throw new IllegalStateException("short escape");
                    }
                    out.append((char)Integer.parseInt(this.text.substring(this.index, this.index + 4), 16));
                    this.index += 4;
                    continue block11;
                }
            }
            break;
        }
        throw new IllegalStateException("bad escape");
    }

    private double readNumber() {
        char c;
        int start = this.index++;
        if (this.peek() == '-') {
            // empty if block
        }
        while (this.index < this.text.length() && ((c = this.text.charAt(this.index)) >= '0' && c <= '9' || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-')) {
            ++this.index;
        }
        if (start == this.index) {
            throw new IllegalStateException("expected number");
        }
        return Double.parseDouble(this.text.substring(start, this.index));
    }

    private void expect(String literal) {
        if (!this.text.startsWith(literal, this.index)) {
            throw new IllegalStateException("expected " + literal);
        }
        this.index += literal.length();
    }

    private void skipSpace() {
        char c;
        while (this.index < this.text.length() && ((c = this.text.charAt(this.index)) == ' ' || c == '\t' || c == '\n' || c == '\r')) {
            ++this.index;
        }
    }

    private char peek() {
        if (this.index >= this.text.length()) {
            throw new IllegalStateException("unexpected end");
        }
        return this.text.charAt(this.index);
    }

    private char next() {
        char c = this.peek();
        ++this.index;
        return c;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.json;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.json.Json;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class JsonValue {
    public static final JsonValue NULL = new JsonValue(null);
    private final Object value;

    private JsonValue(Object value) {
        this.value = value;
    }

    static JsonValue of(Map<String, JsonValue> members) {
        return new JsonValue(members);
    }

    static JsonValue of(List<JsonValue> items) {
        return new JsonValue(items);
    }

    static JsonValue of(String text) {
        return new JsonValue(text);
    }

    static JsonValue of(double number) {
        return new JsonValue(number);
    }

    static JsonValue of(boolean flag) {
        return new JsonValue(flag);
    }

    public boolean isNull() {
        return this.value == null;
    }

    public boolean isObject() {
        return this.value instanceof Map;
    }

    public boolean isArray() {
        return this.value instanceof List;
    }

    public boolean isString() {
        return this.value instanceof String;
    }

    public boolean isNumber() {
        return this.value instanceof Double;
    }

    public boolean isBoolean() {
        return this.value instanceof Boolean;
    }

    public JsonValue get(String key) {
        if (!this.isObject() || key == null) {
            return NULL;
        }
        JsonValue found = (JsonValue)((Map)this.value).get(key);
        return found == null ? NULL : found;
    }

    public JsonValue get(int index) {
        if (!this.isArray()) {
            return NULL;
        }
        List items = (List)this.value;
        return index < 0 || index >= items.size() ? NULL : (JsonValue)items.get(index);
    }

    public boolean has(String key) {
        return !this.get(key).isNull();
    }

    public Set<String> keys() {
        return this.isObject() ? ((Map)this.value).keySet() : Collections.emptySet();
    }

    public List<JsonValue> items() {
        return this.isArray() ? (List)this.value : Collections.emptyList();
    }

    public int size() {
        if (this.isArray()) {
            return this.items().size();
        }
        return this.isObject() ? this.keys().size() : 0;
    }

    public String asString(String fallback) {
        return this.isString() ? (String)this.value : fallback;
    }

    public double asDouble(double fallback) {
        return this.isNumber() ? (Double)this.value : fallback;
    }

    public float asFloat(float fallback) {
        return this.isNumber() ? ((Double)this.value).floatValue() : fallback;
    }

    public int asInt(int fallback) {
        return this.isNumber() ? (int)((Double)this.value).doubleValue() : fallback;
    }

    public boolean asBoolean(boolean fallback) {
        if (this.isBoolean()) {
            return (Boolean)this.value;
        }
        if (this.isString()) {
            String text = (String)this.value;
            if ("true".equalsIgnoreCase(text) || "loop".equalsIgnoreCase(text)) {
                return true;
            }
            if ("false".equalsIgnoreCase(text)) {
                return false;
            }
        }
        return fallback;
    }

    public String toJson() {
        StringBuilder out = new StringBuilder();
        this.write(out);
        return out.toString();
    }

    private void write(StringBuilder out) {
        if (this.value == null) {
            out.append("null");
            return;
        }
        if (this.isString()) {
            out.append('\"').append(Json.escape((String)this.value)).append('\"');
            return;
        }
        if (this.isNumber()) {
            double number = (Double)this.value;
            if (number == Math.rint(number) && !Double.isInfinite(number)) {
                out.append((long)number);
            } else {
                out.append(number);
            }
            return;
        }
        if (this.isBoolean()) {
            out.append((Boolean)this.value);
            return;
        }
        if (this.isArray()) {
            out.append('[');
            List items = (List)this.value;
            for (int i = 0; i < items.size(); ++i) {
                if (i > 0) {
                    out.append(',');
                }
                ((JsonValue)items.get(i)).write(out);
            }
            out.append(']');
            return;
        }
        out.append('{');
        boolean first = true;
        for (Object entryObj : ((Map)this.value).entrySet()) {
            Map.Entry entry = (Map.Entry)entryObj;
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(Json.escape((String)entry.getKey())).append("\":");
            ((JsonValue)entry.getValue()).write(out);
        }
        out.append('}');
    }

    public String toString() {
        return this.toJson();
    }
}


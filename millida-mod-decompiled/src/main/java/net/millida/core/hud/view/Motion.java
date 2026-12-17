/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.millida.core.hud.theme.Curves;
import net.millida.core.hud.theme.Theme;

final class Motion {
    private static final long FORGET_MILLIS = 3000L;
    private final Map<String, Value> values = new HashMap<String, Value>();
    private Theme theme;
    private boolean lite;
    private long prunedAt;

    Motion() {
    }

    void frame(Theme theme, boolean lite, long now) {
        this.theme = theme;
        this.lite = lite;
        if (now - this.prunedAt > 3000L) {
            this.prunedAt = now;
            Iterator<Value> each = this.values.values().iterator();
            while (each.hasNext()) {
                if (now - each.next().seenAt <= 3000L) continue;
                each.remove();
            }
        }
    }

    boolean lite() {
        return this.lite;
    }

    float to(String key, float target, long now) {
        return this.to(key, target, now, 200L);
    }

    float to(String key, float target, long now, long millis) {
        Value value = this.values.get(key);
        if (value == null) {
            value = new Value();
            value.from = target;
            value.target = target;
            this.values.put(key, value);
        }
        value.seenAt = now;
        if (value.target != target) {
            value.from = this.lite ? target : this.shown(value, now);
            value.target = target;
            value.startedAt = now;
            value.millis = millis;
        }
        return this.shown(value, now);
    }

    boolean known(String key) {
        return this.values.containsKey(key);
    }

    void snap(String key, float target, long now) {
        Value value = this.values.get(key);
        if (value == null) {
            value = new Value();
            this.values.put(key, value);
        }
        value.from = target;
        value.target = target;
        value.seenAt = now;
    }

    private float shown(Value value, long now) {
        if (this.lite || value.millis <= 0L || value.from == value.target) {
            return value.target;
        }
        float t = (float)(now - value.startedAt) / (float)value.millis;
        if (t >= 1.0f) {
            value.from = value.target;
            return value.target;
        }
        float eased = this.theme == null ? Curves.easeOut(t) : this.theme.curve(t);
        return value.from + (value.target - value.from) * eased;
    }

    private static final class Value {
        float from;
        float target;
        long startedAt;
        long millis;
        long seenAt;

        private Value() {
        }
    }
}


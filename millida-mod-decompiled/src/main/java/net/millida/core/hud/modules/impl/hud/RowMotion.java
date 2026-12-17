/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.millida.core.hud.visual.fx.FxEase;

final class RowMotion {
    static final long FORGET_MILLIS = 1000L;
    private final Map<String, Row> rows = new HashMap<String, Row>();
    private final long millis;

    RowMotion(long millis) {
        this.millis = millis;
    }

    private Row row(String key, boolean on, long now) {
        Row row = this.rows.get(key);
        if (row == null || now - row.seenAt > 1000L) {
            row = new Row();
            row.appearedAt = now;
            row.changedAt = Long.MIN_VALUE;
            row.on = on;
            this.rows.put(key, row);
        }
        if (row.on != on) {
            row.on = on;
            row.changedAt = now;
        }
        row.seenAt = now;
        return row;
    }

    float appear(String key, boolean on, long now, boolean instant) {
        Row row = this.row(key, on, now);
        return instant ? 1.0f : FxEase.outCubic(FxEase.clamp((float)(now - row.appearedAt) / (float)this.millis));
    }

    float lit(String key, boolean on, long now, boolean instant) {
        Row row = this.row(key, on, now);
        float k = instant || row.changedAt == Long.MIN_VALUE ? 1.0f : FxEase.clamp((float)(now - row.changedAt) / (float)this.millis);
        return on ? k : 1.0f - k;
    }

    void prune(long now) {
        Iterator<Map.Entry<String, Row>> it = this.rows.entrySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().getValue().seenAt <= 1000L) continue;
            it.remove();
        }
    }

    private static final class Row {
        long appearedAt;
        long changedAt;
        long seenAt;
        boolean on;

        private Row() {
        }
    }
}


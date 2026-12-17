/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.telemetry;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.telemetry.ModTelemetry;

public final class BrokenItems {
    public static final int LIMIT = 3;
    private final Map<String, Integer> broken = new HashMap<String, Integer>();

    public boolean skip(String itemId) {
        Integer times = itemId == null ? null : this.broken.get(itemId);
        return times != null && times >= 3;
    }

    public boolean note(String itemId, Throwable error) {
        ModTelemetry.error("render", error);
        ModTelemetry.failed(itemId);
        if (itemId == null) {
            return false;
        }
        Integer times = this.broken.get(itemId);
        int now = times == null ? 1 : times + 1;
        this.broken.put(itemId, now);
        return now == 3;
    }
}


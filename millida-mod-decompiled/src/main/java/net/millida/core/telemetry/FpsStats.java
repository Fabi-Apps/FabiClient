/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.telemetry;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FpsStats {
    static final int MAX_FPS = 1000;
    static final int MIN_SECONDS = 30;
    private static final long STEP_MILLIS = 1000L;
    private final int[] seconds = new int[1001];
    private int count;
    private long lastAt;

    FpsStats() {
    }

    public synchronized void sample(int fps, boolean inWorld, long now) {
        if (!inWorld || fps <= 0 || now - this.lastAt < 1000L) {
            return;
        }
        this.lastAt = now;
        int n = Math.min(fps, 1000);
        this.seconds[n] = this.seconds[n] + 1;
        ++this.count;
    }

    synchronized int count() {
        return this.count;
    }

    synchronized int percentile(int percent) {
        if (this.count == 0) {
            return 0;
        }
        long need = Math.max(1L, (long)Math.ceil((double)this.count * ((double)percent / 100.0)));
        long seen = 0L;
        for (int fps = 0; fps <= 1000; ++fps) {
            if ((seen += (long)this.seconds[fps]) < need) continue;
            return fps;
        }
        return 1000;
    }

    synchronized Map<String, String> facts() {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        if (this.count < 30) {
            return out;
        }
        out.put("fps", String.valueOf(this.percentile(50)));
        out.put("fps_low", String.valueOf(this.percentile(5)));
        out.put("fps_sec", String.valueOf(this.count));
        return out;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.world;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.world.WaterDepth;

public final class ChunkFade {
    public static final int MAX_TRACKED = 60000;
    public static final float FAR_START = -2.0f;
    public static final float FAR_END = -1.0f;
    static final int MS_PER_STEP = 100;
    private static final Map<Long, Long> SEEN = new HashMap<Long, Long>();
    private static volatile boolean on;
    private static volatile long durationMs;
    private static Object world;

    private ChunkFade() {
    }

    public static boolean refresh() {
        ModuleState state = HudHooks.active("chunk_fade") ? HudHooks.state("chunk_fade") : null;
        boolean bl = on = state != null && WaterDepth.vanillaMesher();
        if (state != null) {
            durationMs = Math.max(100L, (long)state.integer("time") * 100L);
        }
        return on;
    }

    public static boolean on() {
        return on;
    }

    public static double seconds() {
        return (double)durationMs / 1000.0;
    }

    public static synchronized void level(Object current) {
        if (current != world) {
            world = current;
            SEEN.clear();
        }
    }

    public static synchronized float shown(int sectionX, int sectionY, int sectionZ, long now) {
        if (!on) {
            return 1.0f;
        }
        long key = ChunkFade.pack(sectionX, sectionY, sectionZ);
        Long first = SEEN.get(key);
        if (first == null) {
            if (SEEN.size() >= 60000) {
                SEEN.clear();
                return 1.0f;
            }
            SEEN.put(key, now);
            return 0.0f;
        }
        long age = now - first;
        if (age >= durationMs || age < 0L) {
            return 1.0f;
        }
        float k = (float)age / (float)durationMs;
        return k * k * (3.0f - 2.0f * k);
    }

    public static float lerp(float far, float natural, float shown) {
        return far + (natural - far) * shown;
    }

    static long pack(int x, int y, int z) {
        return (long)(x & 0x3FFFFF) << 42 | (long)(y & 0xFFFFF) << 22 | (long)(z & 0x3FFFFF);
    }

    static {
        durationMs = 800L;
    }
}


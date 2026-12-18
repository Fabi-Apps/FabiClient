/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.social.Sight;

public final class SightCache {
    static final long SIGHT_MILLIS = 100L;
    static final double HEAD_ABOVE = 1.6;
    static final double CHEST_ABOVE = 1.0;
    private final Map<UUID, long[]> known = new HashMap<UUID, long[]>();

    public boolean seen(UUID player, double eyeX, double eyeY, double eyeZ, double[] feet, long now) {
        long[] last = this.known.get(player);
        if (last != null && now - last[0] < 100L && now >= last[0]) {
            return last[1] != 0L;
        }
        WorldProbe probe = VisualEffects.client().probe();
        boolean clear = Sight.clear(probe, eyeX, eyeY, eyeZ, feet[0], feet[1] + 1.6, feet[2]) || Sight.clear(probe, eyeX, eyeY, eyeZ, feet[0], feet[1] + 1.0, feet[2]);
        this.known.put(player, new long[]{now, clear ? 1L : 0L});
        return clear;
    }

    public void keep(Collection<UUID> players) {
        this.known.keySet().retainAll(players);
    }

    public void clear() {
        this.known.clear();
    }
}


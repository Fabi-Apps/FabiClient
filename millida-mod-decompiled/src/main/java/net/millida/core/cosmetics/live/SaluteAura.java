/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics.live;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.millida.core.cosmetics.live.SaluteShow;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.fight.HitFeed;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxScene;

public final class SaluteAura {
    public static final String ITEM_ID = "NY26_FIREWORKS_AURA";
    public static final double MODEL_ORIGIN_HEIGHT = 1.501;
    public static final long FIGHT_LOOKBACK_MS = 4000L;
    static final int SHOWS_LIMIT = 64;
    static final long FORGET_MS = 30000L;
    static final float POOL_SHARE = 0.6f;
    private static final Map<UUID, SaluteShow> SHOWS = new HashMap<UUID, SaluteShow>();
    private static final Map<UUID, Long> SEEN = new HashMap<UUID, Long>();
    private static final PoolSink SINK = new PoolSink();

    private SaluteAura() {
    }

    public static boolean is(String itemId) {
        return ITEM_ID.equals(itemId);
    }

    public static void tick(UUID player, double x, double y, double z, boolean self) {
        if (player == null) {
            return;
        }
        FxScene scene = FxScene.client();
        long wall = System.currentTimeMillis();
        SaluteShow show = SHOWS.get(player);
        if (show == null) {
            if (SHOWS.size() >= 64) {
                SaluteAura.forget(wall);
            }
            show = new SaluteShow(player.hashCode());
            SHOWS.put(player, show);
        }
        SEEN.put(player, wall);
        SINK.bind(scene.pool(), (int)((float)scene.limit() * 0.6f), scene.now());
        show.tick(scene.now(), x, y, z, self && SaluteAura.fighting(wall), FxScene.lowQuality(), SINK);
    }

    static boolean fighting(long wall) {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return false;
        }
        for (HitFeed.Damage hit : hud.hits().damage()) {
            if (wall - hit.at >= 4000L) continue;
            return true;
        }
        return false;
    }

    static void forget(long wall) {
        Iterator<Map.Entry<UUID, Long>> it = SEEN.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Long> entry = it.next();
            if (wall - entry.getValue() <= 30000L) continue;
            SHOWS.remove(entry.getKey());
            it.remove();
        }
        if (SHOWS.size() >= 64) {
            SHOWS.clear();
            SEEN.clear();
        }
    }

    public static void reset() {
        SHOWS.clear();
        SEEN.clear();
    }

    static final class PoolSink
    implements SaluteShow.Sink {
        private final FxPool.Spec spec = new FxPool.Spec();
        private FxPool pool;
        private int limit;
        private long now;

        PoolSink() {
        }

        void bind(FxPool target, int cap, long clock) {
            this.pool = target;
            this.limit = cap;
            this.now = clock;
        }

        @Override
        public void piece(int shape, double x, double y, double z, float vx, float vy, float vz, float size, float sizeEnd, int color, int colorEnd, int lifeMs, float gravity, float drag) {
            int cell = shape == 2 ? 2 : 0;
            this.spec.reset(0, cell, this.now, lifeMs).at(x, y, z).velocity(vx, vy, vz).size(size, sizeEnd).colors(color, colorEnd);
            this.spec.gravity = gravity;
            this.spec.drag = drag;
            this.spec.glow = 0.9f;
            this.spec.fadeFrom = 0.55f;
            if (shape == 2) {
                this.spec.flags = 1;
            } else if (shape == 3) {
                this.spec.flags = 5;
            }
            this.pool.spawn(this.spec, this.limit);
        }
    }
}


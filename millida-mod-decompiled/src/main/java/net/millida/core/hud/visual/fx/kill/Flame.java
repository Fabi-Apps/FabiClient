/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillScene;
import net.millida.core.hud.visual.fx.kill.KillSpot;

final class Flame
extends KillScene {
    static final int EMBER = -13952494;
    static final int SPAN_MS = 600;

    Flame() {
    }

    static int tongues(int size) {
        return 24 + Math.max(1, Math.min(10, size)) * 3;
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int color;
        int count = Flame.tongues(look.size);
        for (int n = 0; n < count; ++n) {
            float t = (float)n / (float)count;
            color = look.pick(random.nextFloat(), spot.now);
            float lift = (1.3f + random.nextFloat() * 1.1f) * spot.grow;
            this.spec.reset(0, 6, spot.now + (long)(t * 600.0f), 700 + random.nextInt(500)).at(spot.x + (double)(Flame.spread(random) * spot.width * 0.6f), spot.y + 0.05 + (double)random.nextFloat() * 0.3, spot.z + (double)(Flame.spread(random) * spot.width * 0.6f)).velocity(Flame.spread(random) * 0.12f, lift, Flame.spread(random) * 0.12f).size((0.13f + random.nextFloat() * 0.05f) * spot.grow, 0.02f).colors(FxColor.hot(color, 0.7f), FxColor.lerp(color, -13952494, 0.8f));
            this.spec.drag = 0.8f;
            this.spec.glow = Math.max(0.5f, look.glow);
            this.spec.fadeFrom = 0.4f;
            this.spec.flags = 4;
            pool.spawn(this.spec, limit);
        }
        int sparks = 8 + look.size;
        for (int n = 0; n < sparks; ++n) {
            color = look.pick(0.0f, spot.now);
            this.spec.reset(0, 6, spot.now + (long)random.nextInt(600), 1100).at(spot.x + (double)(Flame.spread(random) * spot.width * 0.5f), spot.y + 0.3, spot.z + (double)(Flame.spread(random) * spot.width * 0.5f)).velocity(Flame.spread(random) * 0.5f, 1.8f + random.nextFloat(), Flame.spread(random) * 0.5f).size(0.04f * spot.grow, 0.01f).colors(FxColor.hot(color, 0.9f), color);
            this.spec.drag = 0.5f;
            this.spec.glow = look.glow;
            pool.spawn(this.spec, limit);
        }
        this.flash(pool, limit, look.pick(0.0f, spot.now), spot.x, spot.y + 0.4, spot.z, 1.3f * spot.grow, spot.now);
        this.shock(pool, limit, look, spot.x, spot.y + 0.03, spot.z, 1.4f * spot.grow, spot.now);
    }
}


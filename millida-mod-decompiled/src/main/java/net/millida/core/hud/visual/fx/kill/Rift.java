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

final class Rift
extends KillScene {
    static final int CRACKS = 8;
    static final int STEPS = 6;
    static final int STEP_MS = 55;
    static final float STEP_LEN = 0.45f;

    Rift() {
    }

    static float reach() {
        return 2.6999998f;
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        this.flash(pool, limit, look.pick(0.0f, spot.now), spot.x, spot.y + 0.2, spot.z, 1.5f * spot.grow, spot.now);
        this.shock(pool, limit, look, spot.x, spot.y + 0.03, spot.z, 3.2f * spot.grow, spot.now);
        for (int c = 0; c < 8; ++c) {
            float angle = (float)Math.PI * 2 * (float)c / 8.0f;
            float dx = (float)Math.cos(angle);
            float dz = (float)Math.sin(angle);
            for (int s = 0; s < 6; ++s) {
                long at = spot.now + (long)s * 55L;
                float dist = (0.5f + (float)s * 0.45f) * spot.grow;
                float t = (float)s / 6.0f;
                int color = look.pick(t, at);
                this.spec.reset(0, 6, at, 420).at(spot.x + (double)(dx * dist), spot.y + 0.05, spot.z + (double)(dz * dist)).velocity(0.0f, 0.0f, 0.0f).size(0.11f * spot.grow, 0.11f * spot.grow).colors(FxColor.hot(color, 0.5f), color);
                this.spec.glow = Math.max(0.5f, look.glow);
                this.spec.fadeFrom = 0.3f;
                pool.spawn(this.spec, limit);
                this.spec.reset(0, 6, at, 520 + random.nextInt(200)).at(spot.x + (double)(dx * dist), spot.y + 0.1, spot.z + (double)(dz * dist)).velocity(Rift.spread(random) * 0.5f, 2.0f + random.nextFloat() * 1.8f, Rift.spread(random) * 0.5f).size(0.07f * spot.grow, 0.02f).colors(FxColor.hot(color, 0.4f), color);
                this.spec.gravity = -7.0f;
                this.spec.glow = look.glow * 0.7f;
                pool.spawn(this.spec, limit);
            }
        }
    }
}


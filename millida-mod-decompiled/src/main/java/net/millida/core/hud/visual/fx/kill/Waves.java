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

final class Waves
extends KillScene {
    static final int PULSES = 4;
    static final int GAP_MS = 150;

    Waves() {
    }

    static int debris(int size) {
        return 10 + Math.max(1, Math.min(10, size)) * 2;
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        this.flash(pool, limit, look.pick(0.0f, spot.now), spot.x, spot.y + 0.2, spot.z, 1.6f * spot.grow, spot.now);
        for (int p = 0; p < 4; ++p) {
            long at = spot.now + (long)p * 150L;
            this.shock(pool, limit, look, spot.x, spot.y + 0.03 + (double)p * 0.004, spot.z, (1.5f + (float)p * 0.9f) * spot.grow, at);
            int count = Waves.debris(look.size) / 4 + 1;
            for (int n = 0; n < count; ++n) {
                float angle = (float)Math.PI * 2 * ((float)n + random.nextFloat()) / (float)count;
                float speed = (2.6f + (float)p * 1.3f) * spot.grow;
                int color = look.pick((float)p / 4.0f, at);
                this.spec.reset(0, 6, at, 520 + random.nextInt(200)).at(spot.x, spot.y + 0.08, spot.z).velocity((float)Math.cos(angle) * speed, 0.5f + random.nextFloat() * 0.6f, (float)Math.sin(angle) * speed).size(0.06f * spot.grow, 0.02f).colors(FxColor.hot(color, 0.4f), color);
                this.spec.drag = 3.0f;
                this.spec.gravity = -2.5f;
                this.spec.glow = look.glow * 0.6f;
                pool.spawn(this.spec, limit);
            }
        }
    }
}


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

final class Salute
extends KillScene {
    static final int RISE_MS = 480;
    static final int TRAIL = 6;
    static final int SUB_BURSTS = 3;
    static final int SUB_PIECES = 8;

    Salute() {
    }

    static int pieces(int size) {
        return 18 + Math.max(1, Math.min(10, size)) * 2;
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        float top = (1.1f + spot.height * 0.6f) * spot.grow;
        int core = look.pick(0.0f, spot.now);
        for (int n = 0; n < 6; ++n) {
            long at = spot.now + (long)n * 55L;
            this.spec.reset(0, 6, at, 260).at(spot.x, spot.y + 0.1, spot.z).velocity(Salute.spread(random) * 0.05f, top / 0.48f, Salute.spread(random) * 0.05f).size(0.07f * spot.grow, 0.02f).colors(FxColor.hot(core, 0.6f), core);
            this.spec.glow = look.glow;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
        }
        long boom = spot.now + 480L;
        double peak = spot.y + 0.1 + (double)top;
        this.burst(pool, limit, look, spot, spot.x, peak, spot.z, Salute.pieces(look.size), 3.6f * spot.grow, boom, random);
        for (int b = 0; b < 3; ++b) {
            float angle = (float)Math.PI * 2 * (float)b / 3.0f + random.nextFloat();
            this.burst(pool, limit, look, spot, spot.x + (double)((float)Math.cos(angle) * 0.7f * spot.grow), peak - (double)0.2f + (double)(random.nextFloat() * 0.4f), spot.z + (double)((float)Math.sin(angle) * 0.7f * spot.grow), 8, 1.8f * spot.grow, boom + 160L + (long)b * 120L, random);
        }
        this.flash(pool, limit, core, spot.x, peak, spot.z, 1.4f * spot.grow, boom);
    }

    private void burst(FxPool pool, int limit, FxLook look, KillSpot spot, double x, double y, double z, int count, float speed, long at, Random random) {
        for (int n = 0; n < count; ++n) {
            float u = Salute.spread(random);
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            int color = look.pick((float)n / (float)count, at);
            this.spec.reset(0, 6, at, 900 + random.nextInt(400)).at(x, y, z).velocity(flat * (float)Math.cos(angle) * speed, u * speed, flat * (float)Math.sin(angle) * speed).size(0.075f * spot.grow, 0.02f).colors(FxColor.hot(color, 0.5f), color);
            this.spec.drag = 2.6f;
            this.spec.gravity = -1.6f;
            this.spec.glow = look.glow;
            this.spec.fadeFrom = 0.45f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
    }
}


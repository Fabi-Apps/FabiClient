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

final class RingFlash
extends KillScene {
    static final int RING_MS = 700;
    static final int ECHO_MS = 130;

    RingFlash() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        double middle = spot.middle();
        int first = look.pick(0.0f, spot.now);
        int second = look.pick(1.0f, spot.now);
        this.flash(pool, limit, first, spot.x, middle, spot.z, 2.0f * spot.grow, spot.now);
        this.torus(pool, limit, look, spot.x, middle, spot.z, 0.0f, 1.0f, 0.0f, 0.6f * spot.grow, first, second, spot.now, 4.0f);
        this.torus(pool, limit, look, spot.x, middle, spot.z, spot.towardX, 0.0f, spot.towardZ, 0.45f * spot.grow, second, first, spot.now + 65L, -3.0f);
        this.torus(pool, limit, look, spot.x, spot.y + 0.1, spot.z, 0.0f, 1.0f, 0.0f, 0.95f * spot.grow, second, first, spot.now + 130L, 2.0f);
        int sparks = 14 + look.size * 2;
        for (int n = 0; n < sparks; ++n) {
            float angle = (float)Math.PI * 2 * (float)n / (float)sparks + random.nextFloat() * 0.2f;
            float speed = (4.0f + random.nextFloat() * 2.5f) * spot.grow;
            int color = look.pick((float)n / (float)sparks, spot.now);
            this.spec.reset(2, 5, spot.now, 380 + random.nextInt(160)).at(spot.x, middle, spot.z).velocity((float)Math.cos(angle) * speed, RingFlash.spread(random) * 0.6f, (float)Math.sin(angle) * speed).size(0.04f, 0.02f).colors(FxColor.hot(color, 0.6f), color);
            this.spec.drag = 4.0f;
            this.spec.glow = look.glow;
            pool.spawn(this.spec, limit);
        }
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 2.6f * spot.grow, spot.now + 130L);
    }

    private void torus(FxPool pool, int limit, FxLook look, double x, double y, double z, float nx, float ny, float nz, float size, int from, int to, long at, float spin) {
        this.spec.reset(5, 0, at, 700).at(x, y, z).velocity(nx, ny, nz).size(size, size).colors(FxColor.hot(from, 0.4f), to);
        this.spec.spin = spin;
        this.spec.glow = Math.max(0.4f, look.glow);
        this.spec.fadeFrom = 0.3f;
        pool.spawn(this.spec, limit);
    }
}


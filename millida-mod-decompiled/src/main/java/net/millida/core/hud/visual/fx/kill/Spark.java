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

final class Spark
extends KillScene {
    static final int MIN_SPARKS = 18;
    static final int MAX_SPARKS = 34;

    Spark() {
    }

    static int sparks(int size) {
        return Math.max(18, Math.min(34, 18 + Math.max(1, size)));
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        double middle = spot.middle();
        this.flash(pool, limit, look.pick(0.0f, spot.now), spot.x, middle, spot.z, 1.7f * spot.grow, spot.now);
        this.shock(pool, limit, look, spot.x, spot.y + 0.05, spot.z, 1.4f * spot.grow, spot.now);
        int count = Spark.sparks(look.size);
        for (int n = 0; n < count; ++n) {
            float u = Spark.spread(random);
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float speed = (3.2f + random.nextFloat() * 3.4f) * spot.grow;
            int color = look.pick((float)n / (float)count, spot.now);
            this.spec.reset(2, 5, spot.now, 480 + random.nextInt(320)).at(spot.x, middle, spot.z).velocity(flat * (float)Math.cos(angle) * speed, Math.abs(u) * speed * 0.8f + 0.6f, flat * (float)Math.sin(angle) * speed).size(0.07f * spot.grow, 0.02f).colors(FxColor.hot(color, 0.85f), color);
            this.spec.drag = 2.6f;
            this.spec.gravity = -4.0f;
            this.spec.glow = Math.max(look.glow, 0.85f);
            this.spec.fadeFrom = 0.4f;
            pool.spawn(this.spec, limit);
        }
    }
}


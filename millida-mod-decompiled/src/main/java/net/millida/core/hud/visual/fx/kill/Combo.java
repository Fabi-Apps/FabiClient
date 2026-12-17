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

final class Combo
extends KillScene {
    static final int RINGS = 3;
    static final int RING_MS = 650;

    Combo() {
    }

    static int stars(int size) {
        return 12 + Math.max(1, Math.min(10, size)) * 2;
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        double middle = spot.middle();
        this.flash(pool, limit, look.pick(0.0f, spot.now), spot.x, middle, spot.z, 1.8f * spot.grow, spot.now);
        for (int r = 0; r < 3; ++r) {
            int from = look.pick((float)r / 3.0f, spot.now);
            this.spec.reset(5, 0, spot.now + (long)r * 90L, 650).at(spot.x, middle, spot.z).velocity(r == 0 ? 0.0f : spot.towardX * (float)r, r == 0 ? 1.0f : 0.0f, r == 0 ? 0.0f : spot.towardZ * (float)r).size(0.3f * spot.grow, (0.7f + 0.3f * (float)r) * spot.grow).colors(FxColor.hot(from, 0.4f), look.pick(1.0f, spot.now));
            this.spec.spin = 3.0f - (float)r * 2.0f;
            this.spec.glow = Math.max(0.4f, look.glow);
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
        }
        int stars = Combo.stars(look.size);
        for (int n = 0; n < stars; ++n) {
            float u = Combo.spread(random);
            float angle = random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float speed = (2.6f + random.nextFloat() * 2.0f) * spot.grow;
            int color = look.pick((float)n / (float)stars, spot.now);
            this.spec.reset(0, 2, spot.now, 800 + random.nextInt(300)).at(spot.x, middle, spot.z).velocity(flat * (float)Math.cos(angle) * speed, u * speed + 0.5f, flat * (float)Math.sin(angle) * speed).size(0.17f * spot.grow, 0.05f).colors(FxColor.hot(color, 0.4f), color);
            this.spec.drag = 3.2f;
            this.spec.glow = look.glow;
            this.spec.angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = Combo.spread(random) * 6.0f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
        int hearts = 5 + look.size / 2;
        for (int n = 0; n < hearts; ++n) {
            int color = look.pick(random.nextFloat(), spot.now);
            this.spec.reset(0, 3, spot.now + (long)random.nextInt(250), 1200 + random.nextInt(400)).at(spot.x, middle, spot.z).velocity(Combo.spread(random) * 0.9f, 1.1f + random.nextFloat() * 0.6f, Combo.spread(random) * 0.9f).size(0.16f * spot.grow, 0.1f).colors(color, color);
            this.spec.drag = 1.1f;
            this.spec.fadeFrom = 0.55f;
            this.spec.flags = 2;
            pool.spawn(this.spec, limit);
        }
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 2.0f * spot.grow, spot.now);
    }
}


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

final class Freeze
extends KillScene {
    static final int ICE = -4659457;
    static final int HOLD_MS = 650;
    static final int SHATTER_MS = 900;

    Freeze() {
    }

    static int cubes(int size) {
        return 12 + Math.max(1, Math.min(10, size));
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int count = Freeze.cubes(look.size);
        for (int n = 0; n < count; ++n) {
            float t = (float)n / (float)count;
            float angle = (float)Math.PI * 2 * t * 2.3f;
            float ring = spot.width * (0.55f + 0.25f * (float)(n % 3));
            double py = spot.y + (double)(spot.height * ((float)(n * 5 % count) / (float)count));
            float px = (float)Math.cos(angle) * ring;
            float pz = (float)Math.sin(angle) * ring;
            int color = FxColor.lerp(look.pick(t, spot.now), -4659457, 0.55f);
            float scale = (0.06f + random.nextFloat() * 0.05f) * spot.grow;
            this.spec.reset(4, 0, spot.now + (long)(t * 200.0f), 650).at(spot.x + (double)px, py, spot.z + (double)pz).size(scale * 1.6f, scale * 1.6f).colors(FxColor.hot(color, 0.3f), color);
            this.spec.angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.glow = look.glow * 0.5f;
            this.spec.fadeFrom = 0.95f;
            pool.spawn(this.spec, limit);
            this.spec.reset(4, 0, spot.now + 650L, 900).at(spot.x + (double)px, py, spot.z + (double)pz).velocity(px * 5.0f + Freeze.spread(random), 0.8f + random.nextFloat() * 1.2f, pz * 5.0f + Freeze.spread(random)).size(scale * 1.6f, scale * 0.6f).colors(color, -4659457);
            this.spec.drag = 1.4f;
            this.spec.gravity = -6.0f;
            this.spec.angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = Freeze.spread(random) * 9.0f;
            this.spec.fadeFrom = 0.55f;
            pool.spawn(this.spec, limit);
        }
        int snow = 14 + look.size;
        for (int n = 0; n < snow; ++n) {
            this.spec.reset(0, 6, spot.now + 650L + (long)random.nextInt(200), 800).at(spot.x + (double)(Freeze.spread(random) * spot.width), spot.y + (double)(spot.height * random.nextFloat()), spot.z + (double)(Freeze.spread(random) * spot.width)).velocity(Freeze.spread(random) * 0.6f, 0.2f, Freeze.spread(random) * 0.6f).size(0.045f * spot.grow, 0.01f).colors(-1, -4659457);
            this.spec.gravity = -0.8f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
        this.shock(pool, limit, look, spot.x, spot.y + 0.03, spot.z, 1.8f * spot.grow, spot.now + 650L);
    }
}


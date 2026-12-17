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

final class Storm
extends KillScene {
    static final int RINGS = 4;
    static final int BOLTS = 8;
    static final int FUNNEL_MS = 1300;
    static final int CORE = -1306;
    static final int SPARK = -9856;
    static final int BOLT = -3348737;

    Storm() {
    }

    static int motes(int size) {
        return 36 + Math.max(1, Math.min(10, size)) * 4;
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int i;
        double middle = spot.middle();
        int base = look.pick(0.0f, spot.now);
        this.flash(pool, limit, FxColor.lerp(base, -1306, 0.7f), spot.x, middle, spot.z, 1.4f * spot.grow, spot.now);
        for (i = 0; i < 4; ++i) {
            double tilt = 0.2 + (double)i * 0.25;
            double around = random.nextDouble() * Math.PI * 2.0;
            float nx = (float)(Math.sin(tilt) * Math.cos(around));
            float ny = (float)Math.cos(tilt);
            float nz = (float)(Math.sin(tilt) * Math.sin(around));
            int color = FxColor.lerp(look.pick((float)i / 4.0f, spot.now), -6528, 0.5f);
            this.spec.reset(5, 0, spot.now + (long)i * 70L, 900).at(spot.x, middle, spot.z).velocity(nx, ny, nz).size((0.18f + (float)i * 0.08f) * spot.grow, 0.0f).colors(FxColor.hot(color, 0.4f), color);
            this.spec.spin = (i & 1) == 0 ? 3.0f : -3.0f;
            this.spec.glow = Math.max(0.4f, look.glow);
            this.spec.fadeFrom = 0.45f;
            pool.spawn(this.spec, limit);
        }
        for (i = 0; i < 8; ++i) {
            double a = random.nextDouble() * Math.PI * 2.0;
            double lift = (random.nextDouble() - 0.5) * 0.8;
            float reach = (0.35f + random.nextFloat() * 0.6f) * spot.grow;
            this.beam(spot.x, middle, spot.z, spot.x + Math.cos(a) * (double)reach, middle + lift * (double)reach, spot.z + Math.sin(a) * (double)reach, 0.03f * spot.grow, FxColor.lerp(-3348737, base, 0.3f), spot.now + (long)random.nextInt(700), 160 + random.nextInt(120));
            this.spec.glow = Math.max(0.4f, look.glow);
            this.spec.fadeFrom = 0.4f;
            this.spec.flags = 4;
            pool.spawn(this.spec, limit);
        }
        int motes = Storm.motes(look.size);
        for (int n = 0; n < motes; ++n) {
            float u = random.nextFloat();
            int color = n % 4 == 0 ? -9856 : look.pick(u, spot.now);
            this.spec.reset(0, 0, spot.now + 150L + (long)(u * 500.0f), 1300 - (int)(u * 400.0f)).at(spot.x, spot.y + (double)(u * spot.height) * 0.4, spot.z).velocity(0.0f, 1.4f + u * 1.6f, 0.0f).size(0.05f * spot.grow, 0.015f).colors(FxColor.hot(color, 0.3f), color);
            this.spec.swirlRadius = (0.15f + 0.65f * u) * spot.grow;
            this.spec.swirlSpeed = 8.0f - u * 3.0f;
            this.spec.angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.glow = look.glow * 0.7f;
            this.spec.fadeFrom = 0.5f;
            pool.spawn(this.spec, limit);
        }
        this.spec.reset(1, 0, spot.now, 1300).at(spot.x, spot.y + 0.03, spot.z).size(0.3f * spot.grow, 1.3f * spot.grow).colors(FxColor.hot(base, 0.3f), base);
        this.spec.alpha = 0.6f;
        this.spec.fadeFrom = 0.6f;
        this.spec.spin = 2.0f;
        pool.spawn(this.spec, limit);
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 1.2f * spot.grow, spot.now);
        this.shock(pool, limit, look, spot.x, spot.y + 0.05, spot.z, 2.6f * spot.grow, spot.now + 450L);
    }
}


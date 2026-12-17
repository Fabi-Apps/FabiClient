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

final class Galaxy
extends KillScene {
    static final int ARMS = 3;
    static final int LIFE_MS = 1800;

    Galaxy() {
    }

    static int perArm(int size) {
        return 8 + Math.max(1, Math.min(10, size));
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int n;
        double chest = spot.y + (double)spot.height * 0.5;
        int core = look.pick(0.0f, spot.now);
        this.spec.reset(0, 0, spot.now, 1800).at(spot.x, chest, spot.z).velocity(0.0f, 0.35f, 0.0f).size(0.55f * spot.grow, 0.1f).colors(FxColor.hot(core, 0.7f), core);
        this.spec.glow = Math.max(0.5f, look.glow);
        this.spec.fadeFrom = 0.5f;
        pool.spawn(this.spec, limit);
        int per = Galaxy.perArm(look.size);
        for (int arm = 0; arm < 3; ++arm) {
            for (n = 0; n < per; ++n) {
                float t = (float)(n + 1) / (float)per;
                int color = look.pick(t, spot.now);
                this.spec.reset(0, 6, spot.now + (long)(t * 260.0f), 1800 - (int)(t * 260.0f)).at(spot.x, chest - 0.2, spot.z).velocity(0.0f, 0.55f + t * 0.5f, 0.0f).size((0.1f - 0.05f * t) * spot.grow, 0.02f).colors(FxColor.hot(color, 0.4f), color);
                this.spec.swirlRadius = (0.15f + 0.9f * t) * spot.grow;
                this.spec.swirlSpeed = 3.4f - 1.6f * t;
                this.spec.angle = (float)Math.PI * 2 * (float)arm / 3.0f + t * 3.2f;
                this.spec.glow = look.glow;
                this.spec.fadeFrom = 0.5f;
                pool.spawn(this.spec, limit);
            }
        }
        int stars = 10 + look.size;
        for (n = 0; n < stars; ++n) {
            int color = look.pick(random.nextFloat(), spot.now);
            this.spec.reset(0, 2, spot.now + (long)random.nextInt(700), 700 + random.nextInt(500)).at(spot.x + (double)(Galaxy.spread(random) * 0.9f * spot.grow), chest + (double)(Galaxy.spread(random) * 0.8f), spot.z + (double)(Galaxy.spread(random) * 0.9f * spot.grow)).velocity(0.0f, 0.3f, 0.0f).size(0.11f * spot.grow, 0.03f).colors(color, color);
            this.spec.angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.glow = look.glow;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 2.0f * spot.grow, spot.now);
    }
}


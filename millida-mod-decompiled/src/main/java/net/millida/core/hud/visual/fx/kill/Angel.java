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

final class Angel
extends KillScene {
    static final int LIFE_MS = 2200;
    static final float RISE = 0.75f;
    static final int FEATHERS = 7;
    static final int PER_FEATHER = 4;

    Angel() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        double chest = spot.y + (double)spot.height * 0.6;
        int core = look.pick(0.0f, spot.now);
        int wing = look.pick(1.0f, spot.now);
        float rise = 0.75f * spot.grow;
        this.spec.reset(0, 0, spot.now, 2200).at(spot.x, chest, spot.z).velocity(0.0f, rise, 0.0f).size(0.3f * spot.grow, 0.18f * spot.grow).colors(FxColor.hot(core, 0.6f), core);
        this.spec.glow = Math.max(0.4f, look.glow);
        this.spec.fadeFrom = 0.6f;
        pool.spawn(this.spec, limit);
        this.spec.reset(1, 1, spot.now + 150L, 2050).at(spot.x, chest + 0.42 * (double)spot.grow + (double)(rise * 0.15f), spot.z).velocity(0.0f, rise, 0.0f).size(0.05f, 0.16f * spot.grow).colors(FxColor.hot(core, 0.4f), core);
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.6f;
        this.spec.flags = 1;
        pool.spawn(this.spec, limit);
        for (int sideSign = -1; sideSign <= 1; sideSign += 2) {
            for (int f = 0; f < 7; ++f) {
                float t = (float)f / 6.0f;
                double spreadAngle = Math.toRadians(-15.0f + 120.0f * t);
                float length = (0.55f - 0.25f * t) * spot.grow;
                for (int p = 1; p <= 4; ++p) {
                    float along = length * (float)p / 4.0f;
                    float out = 0.1f * spot.grow + (float)Math.cos(spreadAngle) * along;
                    float lift = (float)Math.sin(spreadAngle) * along;
                    int color = FxColor.lerp(core, wing, (float)p / 4.0f);
                    long at = spot.now + 120L + (long)(t * 160.0f) + (long)p * 35L;
                    this.spec.reset(0, p == 4 ? 7 : 0, at, 2200 - (int)(at - spot.now)).at(spot.x + (double)(spot.sideX * out * (float)sideSign), chest + (double)lift + (double)(rise * (float)(at - spot.now) / 1000.0f), spot.z + (double)(spot.sideZ * out * (float)sideSign)).velocity(0.0f, rise, 0.0f).size(0.012f, (0.075f - 0.01f * (float)p) * spot.grow).colors(FxColor.hot(color, 0.3f), color);
                    this.spec.angle = (float)(sideSign > 0 ? -spreadAngle : spreadAngle + Math.PI);
                    this.spec.glow = look.glow * 0.6f;
                    this.spec.fadeFrom = 0.6f;
                    this.spec.flags = 16;
                    pool.spawn(this.spec, limit);
                }
            }
        }
        int falling = 8 + look.size;
        for (int n = 0; n < falling; ++n) {
            int color = look.pick(random.nextFloat(), spot.now);
            this.spec.reset(0, 7, spot.now + 300L + (long)random.nextInt(900), 1600 + random.nextInt(600)).at(spot.x + (double)(Angel.spread(random) * 0.5f), chest + 0.4 + (double)(random.nextFloat() * 0.6f), spot.z + (double)(Angel.spread(random) * 0.5f)).velocity(Angel.spread(random) * 0.2f, -0.35f, Angel.spread(random) * 0.2f).size(0.05f * spot.grow, 0.04f * spot.grow).colors(color, color);
            this.spec.angle = random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = Angel.spread(random) * 3.0f;
            this.spec.fadeFrom = 0.6f;
            this.spec.flags = 2;
            pool.spawn(this.spec, limit);
        }
        this.spec.reset(3, 5, spot.now, 900).at(spot.x, spot.y, spot.z).velocity(0.0f, 7.0f, 0.0f).size(0.25f * spot.grow, 0.02f).colors(FxColor.hot(core, 0.5f), core);
        this.spec.alpha = 0.45f;
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.2f;
        pool.spawn(this.spec, limit);
        this.shock(pool, limit, look, spot.x, spot.y + 0.04, spot.z, 1.4f * spot.grow, spot.now);
    }
}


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

final class Tombstone
extends KillScene {
    static final int LIFE_MS = 2600;
    static final int ARC_STEPS = 8;
    static final float WIDE = 0.5f;
    static final float TALL = 0.8f;

    Tombstone() {
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        float half = 0.25f * spot.grow;
        float shoulder = 0.55f * spot.grow;
        float line = 0.035f * spot.grow;
        int stone = look.pick(0.0f, spot.now);
        int edge = look.pick(1.0f, spot.now);
        double base = spot.y + 0.02;
        this.edge(pool, limit, look, spot, -half, 0.0f, -half, shoulder, line, stone, 0);
        this.edge(pool, limit, look, spot, half, 0.0f, half, shoulder, line, stone, 0);
        this.edge(pool, limit, look, spot, -half * 1.3f, 0.0f, half * 1.3f, 0.0f, line, edge, 0);
        for (int s = 0; s < 8; ++s) {
            double a0 = Math.PI * (double)s / 8.0;
            double a1 = Math.PI * (double)(s + 1) / 8.0;
            int color = FxColor.lerp(stone, edge, (float)s / 8.0f);
            this.edge(pool, limit, look, spot, (float)(-Math.cos(a0) * (double)half), (float)((double)shoulder + Math.sin(a0) * (double)half), (float)(-Math.cos(a1) * (double)half), (float)((double)shoulder + Math.sin(a1) * (double)half), line, color, 40 + s * 15);
        }
        float crossMid = shoulder * 0.8f;
        this.edge(pool, limit, look, spot, 0.0f, crossMid - half * 0.75f, 0.0f, crossMid + half * 0.55f, line * 0.8f, edge, 200);
        this.edge(pool, limit, look, spot, -half * 0.42f, crossMid + half * 0.12f, half * 0.42f, crossMid + half * 0.12f, line * 0.8f, edge, 240);
        this.spec.reset(0, 0, spot.now, 2600).at(spot.x, base + (double)shoulder * 0.7, spot.z).size(0.2f * spot.grow, 0.8f * spot.grow).colors(stone, stone);
        this.spec.alpha = 0.35f;
        this.spec.fadeFrom = 0.7f;
        pool.spawn(this.spec, limit);
        int motes = 10 + look.size * 2;
        for (int n = 0; n < motes; ++n) {
            float side = Tombstone.spread(random) * half * 1.4f;
            int color = look.pick(random.nextFloat(), spot.now);
            this.spec.reset(0, 0, spot.now + (long)random.nextInt(900), 1200 + random.nextInt(600)).at(spot.x + (double)(spot.sideX * side), base, spot.z + (double)(spot.sideZ * side)).velocity(Tombstone.spread(random) * 0.15f, 0.35f + random.nextFloat() * 0.4f, Tombstone.spread(random) * 0.15f).size(0.04f * spot.grow, 0.01f).colors(FxColor.hot(color, 0.3f), color);
            this.spec.glow = look.glow * 0.6f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
        this.shock(pool, limit, look, spot.x, base + 0.02, spot.z, 1.6f * spot.grow, spot.now);
        this.flash(pool, limit, stone, spot.x, spot.middle(), spot.z, 1.2f * spot.grow, spot.now);
    }

    private void edge(FxPool pool, int limit, FxLook look, KillSpot spot, float side0, float up0, float side1, float up1, float width, int color, int delay) {
        double base = spot.y + 0.02;
        this.beam(spot.x + (double)(spot.sideX * side0), base + (double)up0, spot.z + (double)(spot.sideZ * side0), spot.x + (double)(spot.sideX * side1), base + (double)up1, spot.z + (double)(spot.sideZ * side1), width, color, spot.now + (long)delay, 2600 - delay);
        this.spec.size = width;
        this.spec.sizeEnd = width;
        this.spec.glow = Math.max(0.35f, look.glow);
        this.spec.fadeFrom = 0.75f;
        this.spec.flags = 16;
        pool.spawn(this.spec, limit);
    }
}


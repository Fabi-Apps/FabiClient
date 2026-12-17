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

final class MillaPillar
extends KillScene {
    static final int ROWS = 14;
    static final int ROW_MS = 38;
    static final float ROW_STEP = 0.32f;

    MillaPillar() {
    }

    static float height(int rows) {
        return (float)rows * 0.32f;
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int color;
        this.shock(pool, limit, look, spot.x, spot.y + 0.03, spot.z, 2.2f * spot.grow, spot.now);
        for (int row = 0; row < 14; ++row) {
            long at = spot.now + (long)row * 38L;
            float up = (float)row / 14.0f;
            color = look.pick(up, at);
            float side = 0.5f * (1.0f - up * 0.6f) * spot.grow;
            for (int cell = 0; cell < 4; ++cell) {
                float angle = (float)Math.PI * 2 * ((float)cell + random.nextFloat() * 0.5f) / 4.0f + (float)row * 0.4f;
                this.spec.reset(0, 6, at, 520 + random.nextInt(160)).at(spot.x + Math.cos(angle) * (double)side * 0.5, spot.y + 0.1 + (double)((float)row * 0.32f * spot.grow), spot.z + Math.sin(angle) * (double)side * 0.5).velocity(0.0f, 0.5f + up * 1.2f, 0.0f).size(0.2f * (1.0f - up * 0.5f) * spot.grow, 0.04f).colors(FxColor.hot(color, 0.5f), color);
                this.spec.glow = Math.max(0.5f, look.glow);
                this.spec.fadeFrom = 0.3f;
                pool.spawn(this.spec, limit);
            }
        }
        int embers = 12 + Math.max(1, Math.min(10, look.size)) * 2;
        for (int n = 0; n < embers; ++n) {
            long at = spot.now + (long)random.nextInt(532);
            color = look.pick(random.nextFloat(), at);
            this.spec.reset(0, 6, at, 900 + random.nextInt(500)).at(spot.x + (double)MillaPillar.spread(random) * 0.35, spot.y + 0.1, spot.z + (double)MillaPillar.spread(random) * 0.35).velocity(MillaPillar.spread(random) * 0.3f, 2.4f + random.nextFloat() * 2.0f, MillaPillar.spread(random) * 0.3f).size(0.06f * spot.grow, 0.015f).colors(FxColor.hot(color, 0.6f), color);
            this.spec.drag = 0.6f;
            this.spec.glow = look.glow;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
        this.flash(pool, limit, look.pick(0.0f, spot.now), spot.x, spot.y + (double)(MillaPillar.height(14) * spot.grow), spot.z, 1.2f * spot.grow, spot.now + 532L);
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillSpot;

public abstract class KillScene {
    static final float TAU = (float)Math.PI * 2;
    static final float SHOCK_REACH = 0.7f;
    final FxPool.Spec spec = new FxPool.Spec();

    public abstract void play(FxPool var1, int var2, FxLook var3, KillSpot var4, Random var5);

    void flash(FxPool pool, int limit, int color, double x, double y, double z, float size, long at) {
        this.spec.reset(0, 0, at, 320).at(x, y, z).size(size * 0.4f, size).colors(FxColor.hot(color, 0.6f), color);
        this.spec.fadeFrom = 0.15f;
        pool.spawn(this.spec, limit);
    }

    void shock(FxPool pool, int limit, FxLook look, double x, double y, double z, float radius, long at) {
        this.spec.reset(1, 1, at, 480).at(x, y, z).size(radius * 0.1f, radius * 0.7f).colors(FxColor.hot(look.pick(0.0f, at), 0.3f), look.pick(1.0f, at));
        this.spec.fadeFrom = 0.25f;
        pool.spawn(this.spec, limit);
        if (look.glow > 0.0f) {
            this.spec.reset(1, 1, at, 480).at(x, y - 0.002, z).size(radius * 0.12f, radius * 0.7f * 1.08f).colors(look.pick(0.0f, at), look.pick(1.0f, at));
            this.spec.alpha = 0.5f * look.glow;
            this.spec.fadeFrom = 0.2f;
            pool.spawn(this.spec, limit);
        }
    }

    FxPool.Spec beam(double ax, double ay, double az, double bx, double by, double bz, float width, int color, long at, int life) {
        return this.spec.reset(3, 5, at, life).at(ax, ay, az).velocity((float)(bx - ax), (float)(by - ay), (float)(bz - az)).size(width, width).colors(color, color);
    }

    static float spread(Random random) {
        return random.nextFloat() * 2.0f - 1.0f;
    }
}


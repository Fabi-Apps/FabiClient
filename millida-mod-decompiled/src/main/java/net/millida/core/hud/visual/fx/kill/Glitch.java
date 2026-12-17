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

final class Glitch
extends KillScene {
    static final int RED = -54705;
    static final int CYAN = -13961985;
    static final int SPAN_MS = 650;
    static final float SPLIT = 0.045f;

    Glitch() {
    }

    static int slices(int size) {
        return 12 + Math.max(1, Math.min(10, size)) * 2;
    }

    @Override
    public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
        int slices = Glitch.slices(look.size);
        for (int n = 0; n < slices; ++n) {
            long at = spot.now + (long)random.nextInt(650);
            int life = 140 + random.nextInt(180);
            double py = spot.y + (double)(spot.height * random.nextFloat());
            float shift = Glitch.spread(random) * spot.width * 0.6f;
            float half = spot.width * (0.4f + random.nextFloat() * 0.6f) * spot.grow;
            float thick = (0.05f + random.nextFloat() * 0.08f) * spot.grow;
            int color = look.pick(random.nextFloat(), spot.now);
            this.bar(pool, limit, spot, py, shift - 0.045f, half, thick, -54705, at, life, 0.6f);
            this.bar(pool, limit, spot, py, shift + 0.045f, half, thick, -13961985, at, life, 0.6f);
            this.bar(pool, limit, spot, py, shift, half, thick * 0.7f, color, at, life, 1.0f);
        }
        int blocks = slices * 2;
        for (int n = 0; n < blocks; ++n) {
            long at = spot.now + (long)random.nextInt(650);
            float side = Glitch.spread(random) * spot.width;
            int color = n % 3 == 0 ? -54705 : (n % 3 == 1 ? -13961985 : look.pick(random.nextFloat(), spot.now));
            this.spec.reset(0, 6, at, 120 + random.nextInt(160)).at(spot.x + (double)(spot.sideX * side), spot.y + (double)(spot.height * random.nextFloat()), spot.z + (double)(spot.sideZ * side)).size((0.04f + random.nextFloat() * 0.07f) * spot.grow, 0.05f * spot.grow).colors(color, color);
            this.spec.fadeFrom = 0.7f;
            this.spec.flags = 4;
            pool.spawn(this.spec, limit);
        }
        int core = look.pick(0.0f, spot.now);
        this.flash(pool, limit, core, spot.x, spot.middle(), spot.z, 1.3f * spot.grow, spot.now + 650L);
        this.spec.reset(3, 5, spot.now + 650L, 260).at(spot.x - (double)(spot.sideX * spot.width * 2.0f), spot.middle(), spot.z - (double)(spot.sideZ * spot.width * 2.0f)).velocity(spot.sideX * spot.width * 4.0f, 0.0f, spot.sideZ * spot.width * 4.0f).size(0.06f * spot.grow, 0.005f).colors(FxColor.hot(core, 0.6f), core);
        this.spec.glow = Math.max(0.4f, look.glow);
        this.spec.fadeFrom = 0.1f;
        pool.spawn(this.spec, limit);
    }

    private void bar(FxPool pool, int limit, KillSpot spot, double py, float shift, float half, float thick, int color, long at, int life, float alpha) {
        double cx = spot.x + (double)(spot.sideX * shift);
        double cz = spot.z + (double)(spot.sideZ * shift);
        this.beam(cx - (double)(spot.sideX * half), py, cz - (double)(spot.sideZ * half), cx + (double)(spot.sideX * half), py, cz + (double)(spot.sideZ * half), thick, color, at, life);
        this.spec.alpha = alpha;
        this.spec.fadeFrom = 0.6f;
        this.spec.flags = 4;
        pool.spawn(this.spec, limit);
    }
}


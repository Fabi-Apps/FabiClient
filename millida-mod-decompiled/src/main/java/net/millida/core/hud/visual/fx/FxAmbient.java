/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxActions;
import net.millida.core.hud.visual.fx.FxDust;
import net.millida.core.hud.visual.fx.FxFireflies;
import net.millida.core.hud.visual.fx.FxGlows;
import net.millida.core.hud.visual.fx.FxLeaves;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxPotions;
import net.millida.core.hud.visual.fx.FxSplashes;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class FxAmbient {
    static final int SAMPLE_MS = 250;
    static final int SAMPLE_MS_LOW = 500;
    static final float EYES = 0.9f;
    public final FxDust dust;
    public final FxFireflies fireflies;
    public final FxLeaves leaves;
    public final FxSplashes splashes;
    public final FxGlows glows = new FxGlows();
    public final FxPotions potions = new FxPotions();
    public final FxActions actions = new FxActions();
    private long sampledAt = -4611686018427387904L;

    FxAmbient(Random random) {
        this.dust = new FxDust(random);
        this.fireflies = new FxFireflies(random);
        this.leaves = new FxLeaves(random);
        this.splashes = new FxSplashes(random);
    }

    void reset() {
        this.dust.reset();
        this.fireflies.reset();
        this.leaves.reset();
        this.splashes.reset();
        this.glows.reset();
        this.potions.reset();
        this.actions.reset();
        this.sampledAt = -4611686018427387904L;
    }

    boolean wanted() {
        return this.dust.on || this.fireflies.on || this.leaves.on || this.splashes.on || this.glows.wanted() || this.potions.on;
    }

    boolean showing() {
        return this.dust.live() + this.fireflies.live() + this.leaves.live() + this.glows.live() + this.potions.live() + this.actions.live() > 0;
    }

    static int budget(int limit) {
        return limit * 3 / 4;
    }

    void tick(WorldProbe probe, FxPool pool, int limit, double x, double y, double z, float height, long dayTime, boolean raining, long now, boolean low) {
        int period;
        if (probe == null || !this.wanted()) {
            this.reset();
            return;
        }
        int budget = FxAmbient.budget(limit);
        this.glows.tick(probe, x, y, z, now, low);
        if (this.potions.on) {
            this.potions.tick(x, y, z, height, now);
        } else {
            this.potions.reset();
        }
        this.splashes.bodies(probe, pool, budget, x, y, z, now, low);
        int n = period = low ? 500 : 250;
        if (now - this.sampledAt < (long)period) {
            return;
        }
        this.sampledAt = now;
        this.dust.sample(probe, x, y + (double)(height * 0.9f), z, low);
        this.fireflies.sample(probe, x, y, z, dayTime, raining, low);
        this.leaves.sample(probe, x, y, z, low);
        this.splashes.sample(probe, pool, budget, x, y, z, raining, now, period, low);
    }

    void draw(FxMesh mesh, long now, boolean halos) {
        this.dust.draw(mesh, now, halos);
        this.fireflies.draw(mesh, now, halos);
        this.leaves.draw(mesh, now);
        this.glows.draw(mesh, now, halos);
        this.potions.draw(mesh, now, halos);
        this.actions.draw(mesh, now, halos);
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxDebris;
import net.millida.core.hud.visual.fx.FxPool;

public final class FxBlast {
    public static final int RING_LIFE_MS = 750;
    public static final int FLASH_LIFE_MS = 220;
    public static final int DEBRIS_LIFE_MS = 1900;
    public static final int MAX_DEBRIS = 28;
    public static final int MIN_DEBRIS = 4;
    public static final float RING_REACH = 2.6f;
    public static final float DEBRIS_GRAVITY = -16.0f;
    public static final float MIN_HALF = 0.05f;
    public static final float MAX_HALF = 0.11f;
    public static final float MIN_FRAGMENT = 0.25f;
    public static final float MAX_FRAGMENT = 0.45f;
    public static final int RING_COLOR = -6480;
    public static final int RING_COLOR_END = -30148;
    public static final int FLASH_COLOR = -2858;
    static final float TAU = (float)Math.PI * 2;
    private final Random random;
    private final FxPool.Spec spec = new FxPool.Spec();
    private final FxDebris.Spec piece = new FxDebris.Spec();

    public FxBlast(Random random) {
        this.random = random;
    }

    public static int debrisCount(int amount, float share, float radius) {
        if (share <= 0.0f) {
            return 0;
        }
        float size = Math.max(0.5f, Math.min(2.0f, radius / 4.0f));
        int wanted = Math.round((float)Math.max(1, Math.min(10, amount)) * 2.8f * size * share);
        return Math.max(4, Math.min(28, wanted));
    }

    public int spawn(FxPool pool, int limit, Look look, double x, double y, double z, float radius, long now) {
        int spawned = 0;
        float reach = Math.max(1.5f, radius) * 2.6f;
        if (look.ring) {
            this.spec.reset(1, 1, now, 750).at(x, y + 0.05, z).size(0.4f, reach).colors(-6480, -30148);
            this.spec.glow = 0.8f;
            this.spec.fadeFrom = 0.25f;
            spawned += pool.spawn(this.spec, limit) ? 1 : 0;
            if (look.share > 0.5f) {
                this.spec.reset(1, 1, now + 90L, 630).at(x, y + 0.06, z).size(0.3f, reach * 0.7f).colors(-6480, -30148);
                this.spec.alpha = 0.55f;
                this.spec.fadeFrom = 0.2f;
                spawned += pool.spawn(this.spec, limit) ? 1 : 0;
            }
        }
        if (look.flash) {
            this.spec.reset(0, 0, now, 220).at(x, y + 0.6, z).size(radius * 0.9f, radius * 1.8f).colors(-2858, -30148);
            this.spec.glow = 1.0f;
            this.spec.fadeFrom = 0.05f;
            spawned += pool.spawn(this.spec, limit) ? 1 : 0;
        }
        return spawned;
    }

    public boolean chunk(FxDebris debris, double centreX, double centreY, double centreZ, float radius, double fromX, double fromY, double fromZ, float u0, float v0, float u1, float v1, int tint, int light, long now) {
        double dx = fromX - centreX;
        double dz = fromZ - centreZ;
        double flat = Math.sqrt(dx * dx + dz * dz);
        float angle = flat < 0.05 ? this.random.nextFloat() * ((float)Math.PI * 2) : (float)Math.atan2(dz, dx);
        angle += (this.random.nextFloat() - 0.5f) * 0.7f;
        float out = 2.2f + this.random.nextFloat() * 3.2f * Math.max(0.6f, Math.min(2.0f, radius / 4.0f));
        float fragment = 0.25f + this.random.nextFloat() * 0.19999999f;
        float offsetU = this.random.nextFloat() * (1.0f - fragment);
        float offsetV = this.random.nextFloat() * (1.0f - fragment);
        this.piece.x = fromX + (double)((this.random.nextFloat() - 0.5f) * 0.6f);
        this.piece.y = Math.max(fromY, centreY) + 0.2 + (double)(this.random.nextFloat() * 0.4f);
        this.piece.z = fromZ + (double)((this.random.nextFloat() - 0.5f) * 0.6f);
        this.piece.vx = (float)Math.cos(angle) * out;
        this.piece.vy = 4.5f + this.random.nextFloat() * 5.5f;
        this.piece.vz = (float)Math.sin(angle) * out;
        this.piece.gravity = -16.0f;
        this.piece.floor = Math.floor(centreY) - 0.02;
        this.piece.half = 0.05f + this.random.nextFloat() * 0.06f;
        this.piece.spinX = (this.random.nextFloat() - 0.5f) * 14.0f;
        this.piece.spinY = (this.random.nextFloat() - 0.5f) * 14.0f;
        this.piece.turnX = this.random.nextFloat() * ((float)Math.PI * 2);
        this.piece.turnY = this.random.nextFloat() * ((float)Math.PI * 2);
        this.piece.u0 = u0 + (u1 - u0) * offsetU;
        this.piece.u1 = u0 + (u1 - u0) * (offsetU + fragment);
        this.piece.v0 = v0 + (v1 - v0) * offsetV;
        this.piece.v1 = v0 + (v1 - v0) * (offsetV + fragment);
        this.piece.tint = tint;
        this.piece.light = light;
        this.piece.born = now;
        this.piece.lifeMs = 1900 - this.random.nextInt(500);
        return debris.spawn(this.piece);
    }

    public static final class Look {
        public boolean ring = true;
        public boolean flash = true;
        public float share = 1.0f;
    }
}


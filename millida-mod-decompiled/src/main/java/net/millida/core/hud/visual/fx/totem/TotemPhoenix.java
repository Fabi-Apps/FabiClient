/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.totem.PixelWings;
import net.millida.core.hud.visual.fx.totem.TotemSpot;

final class TotemPhoenix {
    static final int EMBER = -49902;
    static final int FLAME = -30177;
    static final int GOLD = -10138;
    static final int BIRD_FROM_MS = 480;
    static final int BIRD_FRAMES = 5;
    static final int BIRD_FRAME_MS = 170;
    static final float BIRD_CLIMB = 3.4f;
    static final int SPARKS = 24;
    static final int[] PALETTE = new int[]{-49902, -30177, -10138, -3384};
    private final FxPool.Spec spec = new FxPool.Spec();
    private final PixelWings wings = new PixelWings();

    TotemPhoenix() {
    }

    void play(FxPool pool, int limit, FxLook look, TotemSpot spot, boolean thirdPerson, Random random) {
        float glow = Math.max(0.35f, look.glow);
        if (thirdPerson) {
            this.wings.play(pool, limit, spot, spot.x, spot.y + (double)spot.height * 0.72, spot.z, PALETTE, 0.16f * spot.grow, 0.0f, 0.0f, glow, spot.now);
        }
        this.bird(pool, limit, glow, spot);
        this.sparks(pool, limit, glow, spot, random);
        this.spec.reset(1, 1, spot.now, 700).at(spot.x, spot.y + 0.04, spot.z).size(0.3f * spot.grow, 1.6f * spot.grow).colors(-10138, -49902);
        this.spec.glow = glow;
        this.spec.fadeFrom = 0.35f;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 0, spot.now, 420).at(spot.x, spot.y + (double)spot.height * 0.7, spot.z).size(0.4f * spot.grow, 1.2f * spot.grow).colors(-10138, -30177);
        this.spec.glow = glow;
        this.spec.alpha = 0.6f;
        this.spec.fadeFrom = 0.2f;
        pool.spawn(this.spec, limit);
    }

    private void bird(FxPool pool, int limit, float glow, TotemSpot spot) {
        for (int frame = 0; frame < 5; ++frame) {
            long at = spot.now + 480L + (long)frame * 170L;
            boolean last = frame == 4;
            int life = last ? 410 : 210;
            float k = (float)frame / 4.0f;
            float size = (0.9f - 0.25f * k) * spot.grow;
            double cx = spot.x + (double)(spot.forwardX * 0.4f * k);
            double cz = spot.z + (double)(spot.forwardZ * 0.4f * k);
            double cy = spot.y + (double)spot.height + 0.2 + (double)(3.4f * k) * (0.6 + 0.4 * (double)k);
            this.spec.reset(0, 0, at, life).at(cx, cy, cz).size(0.22f * size, 0.22f * size).colors(-10138, -30177);
            this.spec.glow = glow;
            this.spec.fadeFrom = 0.7f;
            pool.spawn(this.spec, limit);
            this.spec.reset(0, 2, at, life).at(cx, cy + (double)(0.28f * size), cz).size(0.16f * size, 0.16f * size).colors(-1, -10138);
            this.spec.glow = glow;
            this.spec.fadeFrom = 0.7f;
            pool.spawn(this.spec, limit);
            for (int t = -1; t <= 1; ++t) {
                this.spec.reset(3, 5, at, life).at(cx, cy - (double)(0.05f * size), cz).velocity(spot.rightX * 0.22f * (float)t * size, -0.85f * size, spot.rightZ * 0.22f * (float)t * size).size(0.05f * size, 0.04f * size).colors(-30177, -49902);
                this.spec.glow = glow;
                this.spec.fadeFrom = 0.7f;
                pool.spawn(this.spec, limit);
            }
            double beat = (frame & 1) == 0 ? 0.55 : -0.2;
            for (int side = -1; side <= 1; side += 2) {
                for (int f = 0; f < 4; ++f) {
                    float t = (float)f / 3.0f;
                    double angle = beat + Math.toRadians(-20.0f + 40.0f * t);
                    float length = (0.95f - 0.25f * t) * size;
                    float out = (float)Math.cos(angle) * length;
                    float lift = (float)Math.sin(angle) * length;
                    this.spec.reset(3, 5, at, life).at(cx, cy + (double)(0.08f * size), cz).velocity(spot.rightX * out * (float)side, lift, spot.rightZ * out * (float)side).size(0.06f * size, 0.05f * size).colors(-30177, FxColor.lerp(-10138, -30177, t));
                    this.spec.glow = glow;
                    this.spec.fadeFrom = 0.7f;
                    pool.spawn(this.spec, limit);
                }
            }
        }
    }

    private void sparks(FxPool pool, int limit, float glow, TotemSpot spot, Random random) {
        for (int n = 0; n < 24; ++n) {
            long delay = random.nextInt(1100);
            float k = Math.min(1.0f, Math.max(0.0f, (float)(delay - 480L) / 850.0f));
            double height = (double)spot.height * 0.6 + (double)(3.4f * k) * (0.6 + 0.4 * (double)k);
            double turn = (double)random.nextFloat() * Math.PI * 2.0;
            float reach = 0.3f + random.nextFloat() * 0.6f;
            int color = FxColor.lerp(-30177, -10138, random.nextFloat());
            this.spec.reset(2, 0, spot.now + delay, 500 + random.nextInt(400)).at(spot.x + Math.cos(turn) * (double)reach * (double)spot.grow, spot.y + height, spot.z + Math.sin(turn) * (double)reach * (double)spot.grow).velocity((float)Math.cos(turn) * 0.8f, 1.5f + random.nextFloat() * 1.8f, (float)Math.sin(turn) * 0.8f).size(0.025f, 0.008f).colors(FxColor.hot(color, 0.4f), -49902);
            this.spec.drag = 1.4f;
            this.spec.gravity = 0.8f;
            this.spec.glow = glow;
            pool.spawn(this.spec, limit);
        }
    }
}


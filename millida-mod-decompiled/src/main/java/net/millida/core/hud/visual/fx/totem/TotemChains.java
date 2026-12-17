/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.totem.TotemSpot;

final class TotemChains {
    static final int STEEL = -6311736;
    static final int SHINE = -1511688;
    static final int SPARK = -19641;
    static final int RUNE = -4887297;
    static final float[] HEIGHTS = new float[]{0.28f, 0.52f, 0.76f};
    static final float[] TILTS = new float[]{0.16f, -0.12f, 0.2f};
    static final int LINKS = 9;
    static final int TIGHTEN_FRAMES = 3;
    static final int FRAME_MS = 90;
    static final int HOLD_MS = 330;
    static final float WIDE = 1.15f;
    static final float TIGHT = 0.46f;
    static final int SPARKS = 18;
    private final FxPool.Spec spec = new FxPool.Spec();

    TotemChains() {
    }

    void play(FxPool pool, int limit, FxLook look, TotemSpot spot, Random random) {
        float glow = Math.max(0.35f, look.glow);
        int frames = 4;
        long snap = spot.now + 270L + 330L;
        this.spec.reset(1, 6, spot.now, (int)(snap - spot.now) + 200).at(spot.x, spot.y + 0.04, spot.z).size(1.1f * spot.grow, 0.7f * spot.grow).colors(-4887297, -4887297);
        this.spec.spin = 1.2f;
        this.spec.glow = glow * 0.7f;
        this.spec.alpha = 0.7f;
        this.spec.fadeFrom = 0.7f;
        pool.spawn(this.spec, limit);
        for (int frame = 0; frame < frames; ++frame) {
            boolean hold = frame == 3;
            long at = spot.now + (long)frame * 90L;
            int life = hold ? 330 : 120;
            float k = (float)frame / 3.0f;
            float radius = (1.15f + -0.68999994f * (1.0f - (1.0f - k) * (1.0f - k))) * spot.grow;
            double turn = 0.35 * (double)frame;
            for (int ring = 0; ring < HEIGHTS.length; ++ring) {
                double ringY = spot.y + (double)(spot.height * HEIGHTS[ring]);
                double spin = (ring & 1) == 0 ? turn : -turn;
                for (int n = 0; n < 9; ++n) {
                    double step = 0.6981317007977318;
                    double a0 = spin + step * (double)n;
                    double a1 = a0 + step * 0.5;
                    double a2 = a0 + step * 0.78;
                    double ax = spot.x + Math.cos(a0) * (double)radius;
                    double ay = ringY + Math.sin(a0) * (double)TILTS[ring] * (double)radius;
                    double az = spot.z + Math.sin(a0) * (double)radius;
                    this.spec.reset(3, 5, at, life).at(ax, ay, az).velocity((float)(spot.x + Math.cos(a1) * (double)radius - ax), (float)(ringY + Math.sin(a1) * (double)TILTS[ring] * (double)radius - ay), (float)(spot.z + Math.sin(a1) * (double)radius - az)).size(0.045f * spot.grow, 0.045f * spot.grow).colors(-6311736, -1511688);
                    this.spec.glow = glow * 0.6f;
                    this.spec.fadeFrom = 0.9f;
                    if (hold) {
                        this.spec.flags = 2;
                    }
                    pool.spawn(this.spec, limit);
                    this.spec.reset(0, 1, at, life).at(spot.x + Math.cos(a2) * (double)radius, ringY + Math.sin(a2) * (double)TILTS[ring] * (double)radius, spot.z + Math.sin(a2) * (double)radius).size(0.1f * spot.grow, 0.1f * spot.grow).colors(-1511688, -6311736);
                    this.spec.glow = glow * 0.6f;
                    this.spec.fadeFrom = 0.9f;
                    if (hold) {
                        this.spec.flags = 2;
                    }
                    pool.spawn(this.spec, limit);
                }
            }
        }
        this.shatter(pool, limit, glow, spot, snap, random);
    }

    private void shatter(FxPool pool, int limit, float glow, TotemSpot spot, long at, Random random) {
        float radius = 0.46f * spot.grow;
        double turn = 1.0499999999999998;
        for (int ring = 0; ring < HEIGHTS.length; ++ring) {
            double ringY = spot.y + (double)(spot.height * HEIGHTS[ring]);
            double spin = (ring & 1) == 0 ? turn : -turn;
            for (int n = 0; n < 9; ++n) {
                double a = spin + Math.PI * 2 * (double)n / 9.0;
                float outX = (float)Math.cos(a);
                float outZ = (float)Math.sin(a);
                float speed = 3.0f + random.nextFloat() * 2.5f;
                this.spec.reset(0, n % 2 == 0 ? 1 : 6, at, 650 + random.nextInt(300)).at(spot.x + (double)(outX * radius), ringY + Math.sin(a) * (double)TILTS[ring] * (double)radius, spot.z + (double)(outZ * radius)).velocity(outX * speed, 1.2f + random.nextFloat() * 2.0f, outZ * speed).size(0.1f * spot.grow, 0.07f * spot.grow).colors(-1511688, -6311736);
                this.spec.drag = 1.6f;
                this.spec.gravity = -9.0f;
                this.spec.spin = (random.nextFloat() - 0.5f) * 14.0f;
                this.spec.glow = glow * 0.6f;
                this.spec.fadeFrom = 0.55f;
                pool.spawn(this.spec, limit);
            }
        }
        for (int n = 0; n < 18; ++n) {
            double a = (double)random.nextFloat() * Math.PI * 2.0;
            float speed = 5.0f + random.nextFloat() * 4.0f;
            this.spec.reset(2, 0, at, 300 + random.nextInt(200)).at(spot.x, spot.y + (double)(spot.height * (0.25f + random.nextFloat() * 0.55f)), spot.z).velocity((float)Math.cos(a) * speed, (random.nextFloat() - 0.3f) * 3.0f, (float)Math.sin(a) * speed).size(0.03f, 0.01f).colors(FxColor.hot(-19641, 0.6f), -19641);
            this.spec.drag = 3.0f;
            this.spec.glow = glow;
            pool.spawn(this.spec, limit);
        }
        this.spec.reset(0, 0, at, 260).at(spot.x, spot.y + (double)spot.height * 0.55, spot.z).size(0.5f * spot.grow, 1.5f * spot.grow).colors(-1, -4887297);
        this.spec.alpha = 0.7f;
        this.spec.glow = glow;
        this.spec.fadeFrom = 0.2f;
        pool.spawn(this.spec, limit);
        this.spec.reset(1, 1, at, 520).at(spot.x, spot.y + 0.05, spot.z).size(0.4f * spot.grow, 2.2f * spot.grow).colors(-1511688, -4887297);
        this.spec.glow = glow;
        this.spec.fadeFrom = 0.3f;
        pool.spawn(this.spec, limit);
    }
}


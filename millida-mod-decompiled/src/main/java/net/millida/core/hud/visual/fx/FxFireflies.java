/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxSites;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class FxFireflies {
    public static final int MAX = 64;
    static final int PER_FULL = 14;
    static final float RADIUS = 14.0f;
    static final float NEAR = 2.0f;
    static final int TRIES = 6;
    static final int LOOK_UP = 4;
    static final int LOOK_DOWN = 5;
    static final float FADE_S = 1.5f;
    public boolean on;
    public int density = 100;
    public boolean nightOnly = true;
    public int color = -1507478;
    private final Random random;
    private final double[] homeX = new double[64];
    private final double[] homeY = new double[64];
    private final double[] homeZ = new double[64];
    private final float[] reach = new float[64];
    private final float[] age = new float[64];
    private final float[] life = new float[64];
    private final float[] phase = new float[64];
    private int live;
    private long lastFrame;

    FxFireflies(Random random) {
        this.random = random;
    }

    void reset() {
        this.live = 0;
        this.lastFrame = 0L;
    }

    public int live() {
        return this.live;
    }

    static float wanted(long dayTime, boolean raining, boolean nightOnly, float biome) {
        if (raining) {
            return 0.0f;
        }
        return (nightOnly ? FxSites.night(dayTime) : 1.0f) * biome;
    }

    void sample(WorldProbe probe, double px, double py, double pz, long dayTime, boolean raining, boolean low) {
        if (!this.on) {
            this.reset();
            return;
        }
        int bx = FxSites.floor(px);
        int by = FxSites.floor(py);
        int bz = FxSites.floor(pz);
        float biome = FxSites.fireflyBiome(probe.biome(bx, by, bz));
        float share = (low ? 0.5f : 1.0f) * (float)this.density / 100.0f;
        int target = Math.min(64, Math.round(FxFireflies.wanted(dayTime, raining, this.nightOnly, biome) * share * 14.0f));
        double far = 400.0;
        int kept = 0;
        for (int i = 0; i < this.live; ++i) {
            double dx = this.homeX[i] - px;
            double dz = this.homeZ[i] - pz;
            if (kept < target && dx * dx + dz * dz <= far) {
                ++kept;
                continue;
            }
            this.life[i] = Math.min(this.life[i], this.age[i] + 1.5f);
        }
        for (int attempt = 0; attempt < 6 && kept < target && this.live < 64; ++attempt) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double distance = 2.0 + 12.0 * Math.sqrt(this.random.nextDouble());
            double sx = px + Math.cos(angle) * distance;
            double sz = pz + Math.sin(angle) * distance;
            int spot = FxSites.fireflySpot(probe, FxSites.floor(sx), FxSites.floor(sz), by + 4, by - 5, biome > 1.0f);
            if (spot == -2147483647) continue;
            ++this.live;
            int i = this.live - 1;
            this.homeX[i] = sx;
            this.homeY[i] = (double)spot + 0.5 + this.random.nextDouble() * 1.3;
            this.homeZ[i] = sz;
            this.reach[i] = 0.5f + this.random.nextFloat() * 0.9f;
            this.phase[i] = this.random.nextFloat() * 6.2832f;
            this.age[i] = 0.0f;
            this.life[i] = 9.0f + this.random.nextFloat() * 8.0f;
            ++kept;
        }
    }

    private void remove(int i) {
        int last = --this.live;
        this.homeX[i] = this.homeX[last];
        this.homeY[i] = this.homeY[last];
        this.homeZ[i] = this.homeZ[last];
        this.reach[i] = this.reach[last];
        this.age[i] = this.age[last];
        this.life[i] = this.life[last];
        this.phase[i] = this.phase[last];
    }

    void draw(FxMesh mesh, long now, boolean halos) {
        float dt = this.lastFrame == 0L ? 0.0f : Math.max(0.0f, Math.min(0.1f, (float)(now - this.lastFrame) / 1000.0f));
        this.lastFrame = now;
        float r = FxColor.red(this.color);
        float g = FxColor.green(this.color);
        float b = FxColor.blue(this.color);
        for (int i = 0; i < this.live; ++i) {
            int n = i;
            this.age[n] = this.age[n] + dt;
            if (this.age[i] >= this.life[i]) {
                this.remove(i--);
                continue;
            }
            float t = this.age[i];
            float p = this.phase[i];
            double x = this.homeX[i] + Math.sin(t * 0.5f + p) * (double)this.reach[i];
            double y = this.homeY[i] + Math.sin(t * 0.8f + p * 1.7f) * 0.35;
            double z = this.homeZ[i] + Math.cos(t * 0.4f + p * 2.3f) * (double)this.reach[i];
            float k = t / this.life[i];
            float blink = Math.max(0.0f, (float)Math.sin(t * 2.1f + p * 3.0f));
            float a = Math.min(1.0f, Math.min(k * 6.0f, (1.0f - k) * 4.0f)) * (0.2f + 0.8f * blink * blink);
            if (halos) {
                mesh.sprite(x, y, z, 0.17f, 0.0f, 0, r, g, b, a * 0.4f);
            }
            mesh.sprite(x, y, z, 0.05f, 0.0f, 0, r, g, b, a);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;

final class FxBolt {
    static final int MAIN_STEPS = 22;
    static final int MAX_BRANCHES = 5;
    static final int BRANCH_STEPS = 7;
    static final int MAX_SEGMENTS = 57;
    static final float REACH = 0.4f;
    static final float MAIN_JITTER = 0.75f;
    static final float BRANCH_RUN = 0.9f;
    static final int LIFE_MS = 520;
    final float[] ax = new float[57];
    final float[] ay = new float[57];
    final float[] az = new float[57];
    final float[] bx = new float[57];
    final float[] by = new float[57];
    final float[] bz = new float[57];
    final float[] width = new float[57];
    final float[] light = new float[57];
    private final Random random = new Random();
    private final float[] trunkX = new float[23];
    private final float[] trunkY = new float[23];
    private final float[] trunkZ = new float[23];
    private int count;
    private float height;

    FxBolt() {
    }

    int count() {
        return this.count;
    }

    float height() {
        return this.height;
    }

    int build(long seed, float tall) {
        this.random.setSeed(seed);
        this.height = Math.max(1.0f, tall);
        this.count = 0;
        float step = this.height / 22.0f;
        float limit = this.height * 0.4f;
        float x = 0.0f;
        float z = 0.0f;
        float driftX = (this.random.nextFloat() - 0.5f) * step * 0.6f;
        float driftZ = (this.random.nextFloat() - 0.5f) * step * 0.6f;
        this.trunkX[0] = 0.0f;
        this.trunkY[0] = this.height;
        this.trunkZ[0] = 0.0f;
        for (int i = 1; i <= 22; ++i) {
            x = FxBolt.clamp(x + driftX + (this.random.nextFloat() - 0.5f) * step * 0.75f * 2.0f, limit);
            z = FxBolt.clamp(z + driftZ + (this.random.nextFloat() - 0.5f) * step * 0.75f * 2.0f, limit);
            float y = i == 22 ? 0.0f : this.height - (float)i * step + (this.random.nextFloat() - 0.5f) * step * 0.5f;
            this.trunkX[i] = x;
            this.trunkY[i] = Math.max(0.0f, Math.min(this.trunkY[i - 1], y));
            this.trunkZ[i] = z;
            float k = ((float)i - 0.5f) / 22.0f;
            this.add(this.trunkX[i - 1], this.trunkY[i - 1], this.trunkZ[i - 1], x, this.trunkY[i], z, 1.0f - 0.35f * k, 1.0f);
        }
        int branches = 2 + this.random.nextInt(4);
        for (int b = 0; b < branches; ++b) {
            int fork = 3 + this.random.nextInt(14);
            this.branch(fork, step, limit);
        }
        return this.count;
    }

    private void branch(int fork, float step, float limit) {
        float x = this.trunkX[fork];
        float y = this.trunkY[fork];
        float z = this.trunkZ[fork];
        double heading = this.random.nextDouble() * Math.PI * 2.0;
        float outX = (float)Math.cos(heading);
        float outZ = (float)Math.sin(heading);
        int steps = 3 + this.random.nextInt(5);
        float start = 0.55f - 0.25f * (float)fork / 22.0f;
        for (int s = 0; s < steps && this.count < 57; ++s) {
            float run = step * 0.9f * (0.6f + this.random.nextFloat() * 0.6f);
            float nx = FxBolt.clamp(x + outX * run + (this.random.nextFloat() - 0.5f) * step * 0.8f, limit);
            float nz = FxBolt.clamp(z + outZ * run + (this.random.nextFloat() - 0.5f) * step * 0.8f, limit);
            float ny = Math.max(0.0f, y - step * (0.5f + this.random.nextFloat() * 0.6f));
            float fade = 1.0f - (float)s / (float)steps;
            this.add(x, y, z, nx, ny, nz, start * (0.35f + 0.65f * fade), 0.3f + 0.4f * fade);
            x = nx;
            y = ny;
            z = nz;
            if (!(y <= 0.0f)) continue;
            return;
        }
    }

    private void add(float x0, float y0, float z0, float x1, float y1, float z1, float w, float l) {
        if (this.count >= 57) {
            return;
        }
        this.ax[this.count] = x0;
        this.ay[this.count] = y0;
        this.az[this.count] = z0;
        this.bx[this.count] = x1;
        this.by[this.count] = y1;
        this.bz[this.count] = z1;
        this.width[this.count] = w;
        this.light[this.count] = l;
        ++this.count;
    }

    private static float clamp(float value, float limit) {
        return value < -limit ? -limit : (value > limit ? limit : value);
    }

    static float flicker(long ageMs) {
        if (ageMs < 0L || ageMs >= 520L) {
            return 0.0f;
        }
        if (ageMs < 70L) {
            return 1.0f;
        }
        if (ageMs < 120L) {
            return 0.3f;
        }
        if (ageMs < 190L) {
            return 0.9f;
        }
        float k = (float)(ageMs - 190L) / 330.0f;
        return 0.6f * (1.0f - k) * (1.0f - k);
    }
}


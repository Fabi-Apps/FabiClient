/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxDebris;
import net.millida.core.hud.visual.fx.FxScene;

public final class FxGround {
    public static final int MAX = 4;
    static final long WAIT_MS = 400L;
    static final float TAU = (float)Math.PI * 2;
    static final float START_SHARE = 0.15f;
    static final long STAGGER_MS = 9L;
    static final int SETTLE_MS = 450;
    static final float MIN_HALF = 0.055f;
    static final float MAX_HALF = 0.1f;
    static final float MIN_FRAGMENT = 0.3f;
    static final float MAX_FRAGMENT = 0.5f;
    static final int MAX_PIECES = 32;
    private static final FxGround CLIENT = new FxGround(new Random());
    private final Random random;
    private final FxDebris.Spec piece = new FxDebris.Spec();
    private final double[] x = new double[4];
    private final double[] y = new double[4];
    private final double[] z = new double[4];
    private final float[] reach = new float[4];
    private final float[] lift = new float[4];
    private final int[] amount = new int[4];
    private final long[] at = new long[4];
    private int count;

    FxGround(Random random) {
        this.random = random;
    }

    public static FxGround client() {
        return CLIENT;
    }

    public void request(double px, double py, double pz, float radius, float rise, int pieces, long now) {
        int i;
        int kept = 0;
        for (i = 0; i < this.count; ++i) {
            if (now - this.at[i] > 400L) continue;
            this.copy(i, kept++);
        }
        this.count = kept;
        if (this.count == 4) {
            for (i = 1; i < 4; ++i) {
                this.copy(i, i - 1);
            }
            --this.count;
        }
        this.x[this.count] = px;
        this.y[this.count] = py;
        this.z[this.count] = pz;
        this.reach[this.count] = radius;
        this.lift[this.count] = rise;
        this.amount[this.count] = Math.max(1, Math.min(32, pieces));
        this.at[this.count] = now;
        ++this.count;
    }

    private void copy(int from, int to) {
        if (from == to) {
            return;
        }
        this.x[to] = this.x[from];
        this.y[to] = this.y[from];
        this.z[to] = this.z[from];
        this.reach[to] = this.reach[from];
        this.lift[to] = this.lift[from];
        this.amount[to] = this.amount[from];
        this.at[to] = this.at[from];
    }

    public int size() {
        return this.count;
    }

    public double x(int i) {
        return this.x[i];
    }

    public double y(int i) {
        return this.y[i];
    }

    public double z(int i) {
        return this.z[i];
    }

    public void clear() {
        this.count = 0;
    }

    public void resolve(int i, double floor, float u0, float v0, float u1, float v1, int tint, int light) {
        if (i < 0 || i >= this.count) {
            return;
        }
        FxScene scene = FxScene.client();
        this.ring(scene.debris(), i, floor, u0, v0, u1, v1, 0xFF000000 | tint, light, scene.now());
    }

    static float travel(float seconds) {
        return (1.0f - (float)Math.exp(-1.4f * seconds)) / 1.4f;
    }

    private void ring(FxDebris debris, int i, double floor, float u0, float v0, float u1, float v1, int tint, int light, long now) {
        int pieces = this.amount[i];
        float spin = this.random.nextFloat() * ((float)Math.PI * 2);
        for (int n = 0; n < pieces; ++n) {
            float angle = spin + (float)Math.PI * 2 * (float)n / (float)pieces + (this.random.nextFloat() - 0.5f) * 0.25f;
            float half = 0.055f + this.random.nextFloat() * 0.045f;
            float start = this.reach[i] * 0.15f;
            float distance = this.reach[i] * (0.75f + this.random.nextFloat() * 0.35f);
            float vy = this.lift[i] * (0.8f + this.random.nextFloat() * 0.4f);
            double startY = floor + (double)half + 0.02;
            float landing = FxDebris.landingSeconds(startY, vy, -16.0f, floor);
            float out = (distance - start) / Math.max(0.05f, FxGround.travel(Math.min(2.0f, landing)));
            float cos = (float)Math.cos(angle);
            float sin = (float)Math.sin(angle);
            float fragment = 0.3f + this.random.nextFloat() * 0.19999999f;
            float offsetU = this.random.nextFloat() * (1.0f - fragment);
            float offsetV = this.random.nextFloat() * (1.0f - fragment);
            this.piece.x = this.x[i] + (double)(cos * start);
            this.piece.y = startY;
            this.piece.z = this.z[i] + (double)(sin * start);
            this.piece.vx = cos * out;
            this.piece.vy = vy;
            this.piece.vz = sin * out;
            this.piece.gravity = -16.0f;
            this.piece.floor = floor;
            this.piece.half = half;
            this.piece.spinX = (this.random.nextFloat() - 0.5f) * 12.0f;
            this.piece.spinY = (this.random.nextFloat() - 0.5f) * 12.0f;
            this.piece.turnX = this.random.nextFloat() * ((float)Math.PI * 2);
            this.piece.turnY = this.random.nextFloat() * ((float)Math.PI * 2);
            this.piece.u0 = u0 + (u1 - u0) * offsetU;
            this.piece.u1 = u0 + (u1 - u0) * (offsetU + fragment);
            this.piece.v0 = v0 + (v1 - v0) * offsetV;
            this.piece.v1 = v0 + (v1 - v0) * (offsetV + fragment);
            this.piece.tint = tint;
            this.piece.light = light;
            this.piece.born = now + (long)n * 9L;
            this.piece.lifeMs = Math.round(Math.min(2.0f, landing) * 1000.0f) + 450 + this.random.nextInt(200);
            if (debris.spawn(this.piece)) continue;
            return;
        }
    }
}


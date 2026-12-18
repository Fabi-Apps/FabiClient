/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxSites;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class FxLeaves {
    public static final int MAX = 64;
    static final float RADIUS = 10.0f;
    static final int TRIES = 4;
    static final float CHANCE = 0.45f;
    static final int LOOK_UP = 10;
    static final int LOOK_DOWN = 2;
    static final int AHEAD = 3;
    static final float MAX_FALL_S = 14.0f;
    static final float FADE_S = 0.5f;
    static final float WIND_SPEED = 1.1f;
    static final float FLOAT_DRIFT = 0.15f;
    static final float BRIGHT = 0.85f;
    static final int GREEN = -9590209;
    static final int AUTUMN = -1920196;
    static final int AUTUMN_LATE = -3582933;
    static final double NO_FLOOR = -1.0E9;
    static final int FALLING = 0;
    static final int RESTING = 1;
    static final int FLOATING = 2;
    public boolean on;
    public int density = 100;
    public int wind = 50;
    public boolean biomeColor = true;
    private final Random random;
    private final double[] x = new double[64];
    private final double[] y = new double[64];
    private final double[] z = new double[64];
    private final double[] floor = new double[64];
    private final boolean[] floorWet = new boolean[64];
    private final float[] fall = new float[64];
    private final float[] age = new float[64];
    private final float[] life = new float[64];
    private final float[] phase = new float[64];
    private final float[] size = new float[64];
    private final int[] color = new int[64];
    private final byte[] state = new byte[64];
    private int live;
    private long lastFrame;

    FxLeaves(Random random) {
        this.random = random;
    }

    void reset() {
        this.live = 0;
        this.lastFrame = 0L;
    }

    public int live() {
        return this.live;
    }

    int state(int i) {
        return this.state[i];
    }

    double height(int i) {
        return this.y[i];
    }

    void sample(WorldProbe probe, double px, double py, double pz, boolean low) {
        if (!this.on) {
            this.reset();
            return;
        }
        for (int i = 0; i < this.live; ++i) {
            if (this.state[i] != 0) continue;
            this.lookDown(probe, i);
        }
        int by = FxSites.floor(py);
        int cap = low ? 32 : 64;
        float tries = 4.0f * (low ? 0.5f : 1.0f) * (float)this.density / 100.0f;
        int whole = (int)tries;
        if (this.random.nextFloat() < tries - (float)whole) {
            ++whole;
        }
        for (int attempt = 0; attempt < whole && this.live < cap; ++attempt) {
            int i;
            int cz;
            if (this.random.nextFloat() > 0.45f) continue;
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double distance = 10.0 * Math.sqrt(this.random.nextDouble());
            double sx = px + Math.cos(angle) * distance;
            double sz = pz + Math.sin(angle) * distance;
            int cx = FxSites.floor(sx);
            int source = FxSites.leafSource(probe, cx, cz = FxSites.floor(sz), by + 10, by - 2);
            if (source == -2147483647) continue;
            int at = this.live++;
            this.place(at, sx, (double)source - 0.08, sz, this.biomeColor ? probe.foliage(cx, source, cz) : 0);
            this.lookDown(probe, at);
        }
    }

    private void place(int i, double px, double py, double pz, int tint) {
        this.x[i] = px;
        this.y[i] = py;
        this.z[i] = pz;
        this.floor[i] = -1.0E9;
        this.floorWet[i] = false;
        this.fall[i] = 0.55f + this.random.nextFloat() * 0.4f;
        this.age[i] = 0.0f;
        this.life[i] = 14.0f;
        this.phase[i] = this.random.nextFloat() * 6.2832f;
        this.size[i] = 0.085f + this.random.nextFloat() * 0.045f;
        this.color[i] = FxLeaves.tone(tint, this.biomeColor, this.random.nextFloat());
        this.state[i] = 0;
    }

    static int tone(int tint, boolean fromWorld, float mix) {
        if (!fromWorld) {
            return FxColor.lerp(-1920196, -3582933, mix);
        }
        int rgb = tint == 0 ? -9590209 : tint;
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        int peak = Math.max(1, Math.max(r, Math.max(g, b)));
        float lift = 216.75f / (float)peak;
        return 0xFF000000 | Math.min(255, Math.round((float)r * lift)) << 16 | Math.min(255, Math.round((float)g * lift)) << 8 | Math.min(255, Math.round((float)b * lift));
    }

    private void lookDown(WorldProbe probe, int i) {
        int cz;
        int cy;
        int cx = FxSites.floor(this.x[i]);
        int hit = FxSites.obstacle(probe, cx, cy = FxSites.floor(this.y[i]), cz = FxSites.floor(this.z[i]), 3);
        if (hit == -2147483647) {
            this.floor[i] = -1.0E9;
            return;
        }
        int kind = probe.kind(cx, hit, cz);
        if (kind == 4 || hit == cy && !FxSites.wet(kind)) {
            this.life[i] = Math.min(this.life[i], this.age[i] + 0.5f);
            this.floor[i] = -1.0E9;
            return;
        }
        this.floor[i] = FxSites.restingHeight(kind, hit) + 0.02;
        this.floorWet[i] = FxSites.wet(kind);
    }

    private void remove(int i) {
        int last = --this.live;
        this.x[i] = this.x[last];
        this.y[i] = this.y[last];
        this.z[i] = this.z[last];
        this.floor[i] = this.floor[last];
        this.floorWet[i] = this.floorWet[last];
        this.fall[i] = this.fall[last];
        this.age[i] = this.age[last];
        this.life[i] = this.life[last];
        this.phase[i] = this.phase[last];
        this.size[i] = this.size[last];
        this.color[i] = this.color[last];
        this.state[i] = this.state[last];
    }

    void draw(FxMesh mesh, long now) {
        float dt = this.lastFrame == 0L ? 0.0f : Math.max(0.0f, Math.min(0.1f, (float)(now - this.lastFrame) / 1000.0f));
        this.lastFrame = now;
        double heading = 0.6 + Math.sin((double)now * 5.0E-5) * 0.8;
        float strength = (float)this.wind / 100.0f * 1.1f;
        float windX = (float)Math.cos(heading) * strength;
        float windZ = (float)Math.sin(heading) * strength;
        for (int i = 0; i < this.live; ++i) {
            int n = i;
            this.age[n] = this.age[n] + dt;
            if (this.age[i] >= this.life[i]) {
                this.remove(i--);
                continue;
            }
            float t = this.age[i];
            float p = this.phase[i];
            float fade = Math.min(1.0f, Math.min(t * 4.0f, (this.life[i] - t) / 0.5f));
            float r = FxColor.red(this.color[i]);
            float g = FxColor.green(this.color[i]);
            float b = FxColor.blue(this.color[i]);
            if (this.state[i] == 0) {
                float gust = 0.6f + 0.4f * (float)Math.sin((double)now * 7.0E-4 + (double)p);
                int n2 = i;
                this.x[n2] = this.x[n2] + (double)((windX * gust + (float)Math.sin(t * 2.3f + p) * 0.35f) * dt);
                int n3 = i;
                this.z[n3] = this.z[n3] + (double)((windZ * gust + (float)Math.cos(t * 1.9f + p * 1.4f) * 0.35f) * dt);
                int n4 = i;
                this.y[n4] = this.y[n4] - (double)(this.fall[i] * (0.75f + 0.25f * (float)Math.sin(t * 3.0f + p)) * dt);
                if (this.y[i] <= this.floor[i]) {
                    this.y[i] = this.floor[i];
                    this.state[i] = (byte)(this.floorWet[i] ? 2 : 1);
                    this.life[i] = t + (this.floorWet[i] ? 4.0f : 2.5f) + p * 0.35f;
                }
            } else if (this.state[i] == 2) {
                int n5 = i;
                this.x[n5] = this.x[n5] + (double)(windX * 0.15f * dt);
                int n6 = i;
                this.z[n6] = this.z[n6] + (double)(windZ * 0.15f * dt);
            }
            if (this.state[i] == 0) {
                mesh.sprite(this.x[i], this.y[i], this.z[i], this.size[i], p + t * (1.4f + p * 0.3f), 7, r, g, b, fade * 0.9f);
                continue;
            }
            double bob = this.state[i] == 2 ? Math.sin(t * 2.0f + p) * 0.012 : 0.0;
            mesh.ground(this.x[i], this.y[i] + bob, this.z[i], this.size[i], p, 7, r, g, b, fade * 0.9f);
        }
    }
}


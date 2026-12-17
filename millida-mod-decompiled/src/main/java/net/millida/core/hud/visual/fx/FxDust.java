/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxSites;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class FxDust {
    public static final int MAX = 96;
    static final int PER_FULL = 28;
    static final int EMBERS = 10;
    static final float RADIUS = 7.0f;
    static final float HEIGHT = 4.0f;
    static final int TRIES = 8;
    static final int LAVA_REACH = 3;
    static final float FADE_S = 1.2f;
    static final int DUST = -2501950;
    static final int EMBER = -30148;
    public boolean on;
    public int density = 100;
    public boolean embers = true;
    private final Random random;
    private final double[] x = new double[96];
    private final double[] y = new double[96];
    private final double[] z = new double[96];
    private final float[] vx = new float[96];
    private final float[] vy = new float[96];
    private final float[] vz = new float[96];
    private final float[] age = new float[96];
    private final float[] life = new float[96];
    private final float[] phase = new float[96];
    private final boolean[] ember = new boolean[96];
    private int live;
    private long lastFrame;

    FxDust(Random random) {
        this.random = random;
    }

    void reset() {
        this.live = 0;
        this.lastFrame = 0L;
    }

    public int live() {
        return this.live;
    }

    void sample(WorldProbe probe, double eyeX, double eyeY, double eyeZ, boolean low) {
        if (!this.on) {
            this.reset();
            return;
        }
        int bx = FxSites.floor(eyeX);
        int by = FxSites.floor(eyeY);
        int bz = FxSites.floor(eyeZ);
        float deep = FxSites.underground(probe, bx, by, bz);
        float share = (low ? 0.5f : 1.0f) * (float)this.density / 100.0f;
        int dust = Math.round(deep * FxSites.unlit(probe.blockLight(bx, by, bz)) * share * 28.0f);
        int sparks = this.embers && deep > 0.0f ? Math.round(10.0f * share) : 0;
        int dustLive = 0;
        int sparksLive = 0;
        double reach = 81.0;
        for (int i = 0; i < this.live; ++i) {
            boolean keep;
            double dx = this.x[i] - eyeX;
            double dz = this.z[i] - eyeZ;
            boolean bl = dx * dx + dz * dz <= reach && (this.ember[i] ? sparksLive < sparks : dustLive < dust) ? true : (keep = false);
            if (!keep) {
                this.life[i] = Math.min(this.life[i], this.age[i] + 1.2f);
                continue;
            }
            if (this.ember[i]) {
                ++sparksLive;
                continue;
            }
            ++dustLive;
        }
        for (int attempt = 0; attempt < 8 && this.live < 96 && (dustLive < dust || sparksLive < sparks); ++attempt) {
            int cz;
            int cy;
            double px = eyeX + (this.random.nextDouble() * 2.0 - 1.0) * 7.0;
            double py = eyeY + (this.random.nextDouble() * 2.0 - 1.0) * 4.0;
            double pz = eyeZ + (this.random.nextDouble() * 2.0 - 1.0) * 7.0;
            int cx = FxSites.floor(px);
            if (probe.kind(cx, cy = FxSites.floor(py), cz = FxSites.floor(pz)) != 0) continue;
            if (sparksLive < sparks && FxDust.overLava(probe, cx, cy, cz)) {
                this.place(this.live++, px, py, pz, true);
                ++sparksLive;
                continue;
            }
            if (dustLive >= dust || probe.blockLight(cx, cy, cz) >= 12) continue;
            this.place(this.live++, px, py, pz, false);
            ++dustLive;
        }
    }

    private static boolean overLava(WorldProbe probe, int x, int y, int z) {
        for (int down = 1; down <= 3; ++down) {
            int kind = probe.kind(x, y - down, z);
            if (kind == 4) {
                return true;
            }
            if (kind == 0) continue;
            return false;
        }
        return false;
    }

    private void place(int i, double px, double py, double pz, boolean spark) {
        this.x[i] = px;
        this.y[i] = py;
        this.z[i] = pz;
        this.ember[i] = spark;
        this.phase[i] = this.random.nextFloat() * 6.2832f;
        this.age[i] = 0.0f;
        if (spark) {
            this.vx[i] = (this.random.nextFloat() - 0.5f) * 0.25f;
            this.vy[i] = 0.35f + this.random.nextFloat() * 0.45f;
            this.vz[i] = (this.random.nextFloat() - 0.5f) * 0.25f;
            this.life[i] = 2.5f + this.random.nextFloat() * 2.5f;
        } else {
            this.vx[i] = (this.random.nextFloat() - 0.5f) * 0.08f;
            this.vy[i] = -0.01f - this.random.nextFloat() * 0.03f;
            this.vz[i] = (this.random.nextFloat() - 0.5f) * 0.08f;
            this.life[i] = 7.0f + this.random.nextFloat() * 6.0f;
        }
    }

    private void remove(int i) {
        int last = --this.live;
        this.x[i] = this.x[last];
        this.y[i] = this.y[last];
        this.z[i] = this.z[last];
        this.vx[i] = this.vx[last];
        this.vy[i] = this.vy[last];
        this.vz[i] = this.vz[last];
        this.age[i] = this.age[last];
        this.life[i] = this.life[last];
        this.phase[i] = this.phase[last];
        this.ember[i] = this.ember[last];
    }

    void draw(FxMesh mesh, long now, boolean halos) {
        float dt = this.lastFrame == 0L ? 0.0f : Math.max(0.0f, Math.min(0.1f, (float)(now - this.lastFrame) / 1000.0f));
        this.lastFrame = now;
        for (int i = 0; i < this.live; ++i) {
            int n = i;
            this.age[n] = this.age[n] + dt;
            if (this.age[i] >= this.life[i]) {
                this.remove(i--);
                continue;
            }
            float t = this.age[i];
            int n2 = i;
            this.x[n2] = this.x[n2] + (double)((this.vx[i] + (float)Math.sin(this.phase[i] + t * 0.7f) * 0.03f) * dt);
            int n3 = i;
            this.y[n3] = this.y[n3] + (double)(this.vy[i] * dt);
            int n4 = i;
            this.z[n4] = this.z[n4] + (double)((this.vz[i] + (float)Math.cos(this.phase[i] * 1.3f + t * 0.5f) * 0.03f) * dt);
            float k = t / this.life[i];
            float a = Math.min(1.0f, Math.min(k * 5.0f, (1.0f - k) * 3.0f));
            if (this.ember[i]) {
                a *= 0.6f + 0.4f * (float)Math.abs(Math.sin(t * 5.0f + this.phase[i]));
                float r = FxColor.red(-30148);
                float g = FxColor.green(-30148);
                float b = FxColor.blue(-30148);
                if (halos) {
                    mesh.sprite(this.x[i], this.y[i], this.z[i], 0.11f, 0.0f, 0, r, g, b, a * 0.3f);
                }
                mesh.sprite(this.x[i], this.y[i], this.z[i], 0.035f, 0.0f, 0, r, g, b, a);
                continue;
            }
            mesh.sprite(this.x[i], this.y[i], this.z[i], 0.018f + this.phase[i] * 0.003f, 0.0f, 0, FxColor.red(-2501950), FxColor.green(-2501950), FxColor.blue(-2501950), a *= 0.34f * (0.7f + 0.3f * (float)Math.sin(t * 1.1f + this.phase[i])));
        }
    }
}


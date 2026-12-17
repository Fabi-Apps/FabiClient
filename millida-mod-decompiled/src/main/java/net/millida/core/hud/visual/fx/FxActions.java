/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxMesh;

public final class FxActions {
    public static final int PLACE = 1;
    public static final int WAX = 2;
    public static final int SCRAPE = 3;
    public static final int STRIP = 4;
    public static final int MAX = 24;
    static final long PLACE_MS = 650L;
    static final long SHINE_MS = 1100L;
    static final int PLACE_DUST = 12;
    static final int SHINE_SPARKS = 14;
    static final float GOLDEN = 2.39996f;
    private final int[] kind = new int[24];
    private final double[] x = new double[24];
    private final double[] y = new double[24];
    private final double[] z = new double[24];
    private final int[] color = new int[24];
    private final long[] born = new long[24];
    private int next;

    public void spawn(int what, double blockX, double blockY, double blockZ, int argb, long now) {
        int i = this.next;
        this.next = (this.next + 1) % 24;
        this.kind[i] = what;
        this.x[i] = blockX;
        this.y[i] = blockY;
        this.z[i] = blockZ;
        this.color[i] = argb;
        this.born[i] = now;
    }

    void reset() {
        for (int i = 0; i < 24; ++i) {
            this.kind[i] = 0;
        }
    }

    int live() {
        int count = 0;
        for (int i = 0; i < 24; ++i) {
            if (this.kind[i] == 0) continue;
            ++count;
        }
        return count;
    }

    void draw(FxMesh mesh, long now, boolean halos) {
        for (int i = 0; i < 24; ++i) {
            long life;
            if (this.kind[i] == 0) continue;
            long age = now - this.born[i];
            long l = life = this.kind[i] == 1 ? 650L : 1100L;
            if (age < 0L || age >= life) {
                this.kind[i] = 0;
                continue;
            }
            float k = (float)age / (float)life;
            if (this.kind[i] == 1) {
                this.place(mesh, i, k, halos);
                continue;
            }
            this.shine(mesh, i, k, halos);
        }
    }

    private void place(FxMesh mesh, int i, float k, boolean halos) {
        float r = FxColor.red(this.color[i]);
        float g = FxColor.green(this.color[i]);
        float b = FxColor.blue(this.color[i]);
        float spread = FxEase.outCubic(k);
        float fade = (1.0f - k) * (1.0f - k);
        for (int d = 0; d < 12; ++d) {
            float angle = (float)d * 2.39996f + (float)i;
            float reach = 0.55f + 0.45f * spread + 0.08f * (float)(d % 3);
            double px = this.x[i] + Math.cos(angle) * (double)reach;
            double pz = this.z[i] + Math.sin(angle) * (double)reach;
            double py = this.y[i] - 0.45 + 0.35 * (double)spread * (double)((float)(d % 4) / 3.0f);
            mesh.sprite(px, py, pz, 0.05f + 0.02f * (float)(d % 2), angle, 6, r, g, b, fade * 0.9f);
        }
        mesh.ground(this.x[i], this.y[i] - 0.48, this.z[i], 0.6f + 0.7f * spread, 0.0f, 1, r, g, b, fade * 0.6f);
        if (halos) {
            mesh.sprite(this.x[i], this.y[i], this.z[i], 0.9f, 0.0f, 0, r, g, b, fade * 0.18f);
        }
    }

    private void shine(FxMesh mesh, int i, float k, boolean halos) {
        float r = FxColor.red(this.color[i]);
        float g = FxColor.green(this.color[i]);
        float b = FxColor.blue(this.color[i]);
        float fade = FxEase.popHold(k);
        for (int s = 0; s < 14; ++s) {
            float angle = (float)s * 2.39996f + k * 2.4f + (float)i;
            float rise = (float)(s % 5) / 5.0f;
            float reach = 0.56f + 0.06f * (float)Math.sin(k * 9.0f + (float)s);
            double px = this.x[i] + Math.cos(angle) * (double)reach;
            double pz = this.z[i] + Math.sin(angle) * (double)reach;
            double py = this.y[i] - 0.5 + (double)rise + 0.3 * (double)k;
            float twinkle = 0.5f + 0.5f * (float)Math.abs(Math.sin(k * 14.0f + (float)s * 1.7f));
            mesh.sprite(px, py, pz, 0.07f * twinkle + 0.03f, angle, 2, r, g, b, fade * twinkle);
            if (!halos) continue;
            mesh.sprite(px, py, pz, 0.2f, 0.0f, 0, r, g, b, fade * twinkle * 0.25f);
        }
    }
}


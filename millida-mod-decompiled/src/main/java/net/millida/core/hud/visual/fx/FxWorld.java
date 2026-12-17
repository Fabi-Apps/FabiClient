/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;

public final class FxWorld {
    public static final String SNOW = "snow";
    public static final String FIREFLIES = "fireflies";
    public static final String PETALS = "petals";
    public static final String STARS = "stars";
    public static final String HEARTS = "hearts";
    public static final String CUBES = "cubes";
    public static final String EMBERS = "embers";
    public static final String BUBBLES = "bubbles";
    public static final String WIRE_CUBES = "wire_cubes";
    public static final String DIAMONDS = "diamonds";
    public static final int WIRE_MAX = 60;
    static final float TURBULENCE_SCALE = 0.35f;
    private static final float[][] CUBE = new float[][]{{-1.0f, -1.0f, -1.0f}, {1.0f, -1.0f, -1.0f}, {1.0f, 1.0f, -1.0f}, {-1.0f, 1.0f, -1.0f}, {-1.0f, -1.0f, 1.0f}, {1.0f, -1.0f, 1.0f}, {1.0f, 1.0f, 1.0f}, {-1.0f, 1.0f, 1.0f}};
    private static final int[] CUBE_EDGES = new int[]{0, 1, 1, 2, 2, 3, 3, 0, 4, 5, 5, 6, 6, 7, 7, 4, 0, 4, 1, 5, 2, 6, 3, 7};
    private static final float[][] DIAMOND = new float[][]{{0.0f, 1.5f, 0.0f}, {0.0f, -1.5f, 0.0f}, {1.0f, 0.0f, 0.0f}, {-1.0f, 0.0f, 0.0f}, {0.0f, 0.0f, 1.0f}, {0.0f, 0.0f, -1.0f}};
    private static final int[] DIAMOND_EDGES = new int[]{0, 2, 0, 3, 0, 4, 0, 5, 1, 2, 1, 3, 1, 4, 1, 5, 2, 4, 4, 3, 3, 5, 5, 2};
    public static final int MAX_MOTES = 200;
    static final int PER_DENSITY = 14;
    static final int COMETS = 2;
    static final float COMET_SPEED = 16.0f;
    static final int COMET_MS = 1100;
    private final Random random;
    private final double[] x = new double[200];
    private final double[] y = new double[200];
    private final double[] z = new double[200];
    private final float[] vx = new float[200];
    private final float[] vy = new float[200];
    private final float[] vz = new float[200];
    private final float[] phase = new float[200];
    private final float[] age = new float[200];
    private final float[] life = new float[200];
    private final float[] tone = new float[200];
    private final String[] kind = new String[200];
    private final float[] corner = new float[CUBE.length * 3];
    private String blend = "";
    private final double[] cometX = new double[2];
    private final double[] cometY = new double[2];
    private final double[] cometZ = new double[2];
    private final float[] cometDx = new float[2];
    private final float[] cometDz = new float[2];
    private final long[] cometAt = new long[2];
    private int live;
    private String mode = "";
    private long lastFrame;
    private long nextComet;

    public FxWorld(Random random) {
        this.random = random;
        for (int i = 0; i < 2; ++i) {
            this.cometAt[i] = -4611686018427387904L;
        }
    }

    public void reset() {
        this.live = 0;
        this.lastFrame = 0L;
    }

    public static int defaultColor(String mode) {
        if (FIREFLIES.equals(mode)) {
            return -2556054;
        }
        if (PETALS.equals(mode)) {
            return -22318;
        }
        if (STARS.equals(mode)) {
            return -3646;
        }
        if (HEARTS.equals(mode)) {
            return -37986;
        }
        if (CUBES.equals(mode)) {
            return -10566401;
        }
        if (EMBERS.equals(mode)) {
            return -11170;
        }
        if (BUBBLES.equals(mode)) {
            return -6301441;
        }
        if (WIRE_CUBES.equals(mode)) {
            return -10566401;
        }
        if (DIAMONDS.equals(mode)) {
            return -37936;
        }
        return -1379073;
    }

    public static int defaultColor2(String mode) {
        if (FIREFLIES.equals(mode)) {
            return -14242;
        }
        if (PETALS.equals(mode)) {
            return -7441;
        }
        if (STARS.equals(mode)) {
            return -6301441;
        }
        if (HEARTS.equals(mode)) {
            return -15654;
        }
        if (CUBES.equals(mode)) {
            return -4748033;
        }
        if (EMBERS.equals(mode)) {
            return -38050;
        }
        if (BUBBLES.equals(mode)) {
            return -1379073;
        }
        if (WIRE_CUBES.equals(mode)) {
            return -4748033;
        }
        if (DIAMONDS.equals(mode)) {
            return -10566401;
        }
        return -4596481;
    }

    public int live() {
        return this.live;
    }

    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, String which, double px, double py, double pz, float radius, int wanted, long now, boolean halos) {
        String mixed;
        String string = mixed = look.blend == null || look.blend.equals(which) ? "" : look.blend;
        if (!which.equals(this.mode) || !mixed.equals(this.blend)) {
            this.mode = which;
            this.blend = mixed;
            this.live = 0;
        }
        float dt = this.lastFrame == 0L ? 0.0f : Math.max(0.0f, Math.min(0.1f, (float)(now - this.lastFrame) / 1000.0f));
        this.lastFrame = now;
        int target = Math.max(0, Math.min(FxWorld.wire(this.mode) || FxWorld.wire(this.blend) ? 60 : 200, wanted));
        while (this.live < target) {
            int i;
            ++this.live;
            this.kind[i] = this.kindOf(i);
            this.place(i, px, py, pz, radius, true);
        }
        this.live = target;
        float pace = 0.4f + (float)look.speed * 0.12f;
        float sizeScale = 0.5f + (float)look.size * 0.1f;
        float wireScale = 0.8f + (float)look.size * 0.16f;
        float swirl = look.turbulence * 0.35f;
        float clock = (float)now / 1000.0f;
        boolean anyStars = STARS.equals(this.mode) || STARS.equals(this.blend);
        for (int i = 0; i < this.live; ++i) {
            int cell;
            float scale;
            String own = this.kind[i];
            boolean fireflies = FIREFLIES.equals(own);
            boolean petals = PETALS.equals(own);
            boolean stars = STARS.equals(own);
            boolean rising = FxWorld.rising(own);
            int n = i;
            this.age[n] = this.age[n] + dt;
            int n2 = i;
            this.phase[n2] = this.phase[n2] + dt;
            if (fireflies) {
                float turn = (float)Math.sin(this.phase[i] * 0.9f + (float)i) * 1.6f * dt;
                float c = (float)Math.cos(turn);
                float s = (float)Math.sin(turn);
                float nx = this.vx[i] * c - this.vz[i] * s;
                this.vz[i] = this.vx[i] * s + this.vz[i] * c;
                this.vx[i] = nx;
                this.vy[i] = (float)Math.sin(this.phase[i] * 0.7f + (float)i * 1.3f) * 0.25f;
            }
            float sway = petals || SNOW.equals(own) || rising ? (float)Math.sin(this.phase[i] * 1.4f + (float)i) * 0.35f : 0.0f;
            int n3 = i;
            this.x[n3] = this.x[n3] + (double)((this.vx[i] + sway) * dt * pace);
            int n4 = i;
            this.y[n4] = this.y[n4] + (double)(this.vy[i] * dt * pace);
            int n5 = i;
            this.z[n5] = this.z[n5] + ((double)this.vz[i] + (petals ? Math.cos(this.phase[i] * 1.1f + (float)i) * 0.25 : 0.0)) * (double)dt * (double)pace;
            if (swirl > 0.0f) {
                int n6 = i;
                this.x[n6] = this.x[n6] + (double)(swirl * dt * ((float)Math.sin(this.z[i] * 0.45 + (double)(clock * 1.3f)) + (float)Math.sin(this.y[i] * 0.8 + (double)(clock * 0.7f) + (double)i)));
                int n7 = i;
                this.y[n7] = this.y[n7] + (double)(swirl * dt * 0.5f * (float)Math.sin(this.x[i] * 0.5 + this.z[i] * 0.3 + (double)(clock * 1.1f)));
                int n8 = i;
                this.z[n8] = this.z[n8] + (double)(swirl * dt * ((float)Math.cos(this.x[i] * 0.45 + (double)(clock * 1.1f)) + (float)Math.cos(this.y[i] * 0.7 + (double)(clock * 0.9f) + (double)((float)i * 1.3f))));
            }
            double dx = this.x[i] - px;
            double dz = this.z[i] - pz;
            if (this.age[i] >= this.life[i] || dx * dx + dz * dz > (double)(radius * radius) * 1.3 || this.y[i] < py - 3.0 || this.y[i] > py + 18.0) {
                this.place(i, px, py, pz, radius, false);
            }
            float k = this.age[i] / this.life[i];
            float a = Math.min(1.0f, Math.min(k * 6.0f, (1.0f - k) * 4.0f));
            float turn = 0.0f;
            if (fireflies) {
                float blink = Math.max(0.0f, (float)Math.sin(this.phase[i] * 2.1f + (float)i * 0.7f));
                a *= 0.35f + 0.65f * blink * blink;
                scale = 0.075f * sizeScale;
                cell = 0;
            } else if (petals) {
                scale = 0.13f * sizeScale;
                cell = 7;
                turn = this.phase[i] * 2.2f + (float)i;
            } else if (stars) {
                a *= 0.45f + 0.55f * (float)Math.abs(Math.sin(this.phase[i] * 1.7f + (float)i * 2.1f));
                scale = 0.09f * sizeScale;
                cell = 2;
                turn = i;
            } else {
                if (FxWorld.wire(own)) {
                    int shade = look.pick(this.tone[i], now);
                    float spin = this.phase[i] * (0.6f + 0.1f * (float)(i % 5)) + (float)i;
                    this.wire(mesh, own, this.x[i], this.y[i], this.z[i], (0.1f + (float)(i % 3) * 0.03f) * wireScale, spin, spin * 0.7f + (float)i, shade, a, look.glow, halos);
                    continue;
                }
                if (HEARTS.equals(own)) {
                    scale = 0.12f * sizeScale * (1.0f + 0.1f * (float)Math.max(0.0, Math.sin(this.phase[i] * 5.0f)));
                    cell = 3;
                    turn = (float)Math.sin(this.phase[i] * 1.3f + (float)i) * 0.35f;
                } else if (CUBES.equals(own)) {
                    scale = (0.08f + (float)(i % 4) * 0.02f) * sizeScale;
                    cell = 6;
                    turn = this.phase[i] * 1.8f + (float)i;
                } else if (EMBERS.equals(own)) {
                    a *= 0.5f + 0.5f * (float)Math.abs(Math.sin(this.phase[i] * 6.0f + (float)i));
                    scale = (0.055f + (float)(i % 3) * 0.015f) * sizeScale;
                    cell = 0;
                } else if (BUBBLES.equals(own)) {
                    scale = (0.07f + (float)(i % 5) * 0.015f) * sizeScale;
                    cell = 4;
                    turn = i;
                } else {
                    scale = (0.05f + (float)(i % 5) * 0.012f) * sizeScale;
                    cell = 0;
                    a *= 0.85f;
                }
            }
            int color = look.pick(this.tone[i], now);
            float r = FxColor.red(color);
            float g = FxColor.green(color);
            float b = FxColor.blue(color);
            if (halos && look.glow > 0.0f && (fireflies || stars || rising)) {
                mesh.sprite(this.x[i], this.y[i], this.z[i], scale * 3.2f, 0.0f, 0, r, g, b, a * look.glow * 0.45f);
            }
            mesh.sprite(this.x[i], this.y[i], this.z[i], scale, turn, cell, r, g, b, a);
        }
        if (anyStars) {
            this.comets(mesh, ribbon, look, px, py, pz, radius, now, halos);
        }
    }

    private String kindOf(int i) {
        return this.blend.isEmpty() || i % 2 == 0 ? this.mode : this.blend;
    }

    static boolean wire(String which) {
        return WIRE_CUBES.equals(which) || DIAMONDS.equals(which);
    }

    private void wire(FxMesh mesh, String which, double cx, double cy, double cz, float half, float yaw, float roll, int color, float alpha, float glow, boolean halos) {
        float[][] shape = DIAMONDS.equals(which) ? DIAMOND : CUBE;
        int[] links = DIAMONDS.equals(which) ? DIAMOND_EDGES : CUBE_EDGES;
        float cosY = (float)Math.cos(yaw);
        float sinY = (float)Math.sin(yaw);
        float cosR = (float)Math.cos(roll);
        float sinR = (float)Math.sin(roll);
        float ox = (float)(cx - mesh.originX);
        float oy = (float)(cy - mesh.originY);
        float oz = (float)(cz - mesh.originZ);
        for (int p = 0; p < shape.length; ++p) {
            float sx = shape[p][0];
            float sy = shape[p][1] * cosR - shape[p][2] * sinR;
            float sz = shape[p][1] * sinR + shape[p][2] * cosR;
            this.corner[p * 3] = ox + (sx * cosY - sz * sinY) * half;
            this.corner[p * 3 + 1] = oy + sy * half;
            this.corner[p * 3 + 2] = oz + (sx * sinY + sz * cosY) * half;
        }
        float r = FxColor.red(color);
        float g = FxColor.green(color);
        float b = FxColor.blue(color);
        float width = half * 0.18f;
        boolean glowing = halos && glow > 0.0f;
        for (int e = 0; e < links.length; e += 2) {
            int a = links[e] * 3;
            int c = links[e + 1] * 3;
            if (glowing) {
                FxRibbon.line(mesh, this.corner[a], this.corner[a + 1], this.corner[a + 2], this.corner[c], this.corner[c + 1], this.corner[c + 2], width * 3.5f, r, g, b, alpha * glow * 0.35f, alpha * glow * 0.35f);
            }
            FxRibbon.line(mesh, this.corner[a], this.corner[a + 1], this.corner[a + 2], this.corner[c], this.corner[c + 1], this.corner[c + 2], width, r, g, b, alpha, alpha);
        }
        if (halos && glow > 0.0f) {
            mesh.sprite(cx, cy, cz, half * 2.6f, 0.0f, 0, r, g, b, alpha * glow * 0.5f);
        }
    }

    private void place(int i, double px, double py, double pz, float radius, boolean anywhere) {
        String own;
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double distance = (double)radius * Math.sqrt(this.random.nextDouble());
        this.x[i] = px + Math.cos(angle) * distance;
        this.z[i] = pz + Math.sin(angle) * distance;
        this.tone[i] = this.random.nextFloat();
        this.phase[i] = this.random.nextFloat() * 10.0f;
        String string = own = this.kind[i] == null ? this.mode : this.kind[i];
        if (FIREFLIES.equals(own)) {
            this.y[i] = py - 0.5 + this.random.nextDouble() * 3.5;
            float heading = this.random.nextFloat() * 6.2832f;
            this.vx[i] = (float)Math.cos(heading) * 0.45f;
            this.vz[i] = (float)Math.sin(heading) * 0.45f;
            this.vy[i] = 0.0f;
            this.life[i] = 5.0f + this.random.nextFloat() * 5.0f;
        } else if (PETALS.equals(own)) {
            this.y[i] = py + (anywhere ? this.random.nextDouble() * 9.0 : 5.0 + this.random.nextDouble() * 4.0);
            this.vx[i] = 0.35f + this.random.nextFloat() * 0.2f;
            this.vy[i] = -0.55f - this.random.nextFloat() * 0.2f;
            this.vz[i] = (this.random.nextFloat() - 0.5f) * 0.3f;
            this.life[i] = 9.0f + this.random.nextFloat() * 6.0f;
        } else if (FxWorld.rising(own)) {
            this.y[i] = py - 1.0 + (anywhere ? this.random.nextDouble() * 6.0 : this.random.nextDouble());
            this.vx[i] = (this.random.nextFloat() - 0.5f) * 0.2f;
            this.vy[i] = (EMBERS.equals(own) ? 0.9f : (FxWorld.wire(own) ? 0.25f : 0.45f)) + this.random.nextFloat() * 0.35f;
            this.vz[i] = (this.random.nextFloat() - 0.5f) * 0.2f;
            this.life[i] = 6.0f + this.random.nextFloat() * 5.0f;
        } else if (STARS.equals(own)) {
            this.y[i] = py + 5.0 + this.random.nextDouble() * 10.0;
            this.vx[i] = 0.0f;
            this.vy[i] = 0.0f;
            this.vz[i] = 0.0f;
            this.life[i] = 4.0f + this.random.nextFloat() * 6.0f;
        } else {
            this.y[i] = py + (anywhere ? this.random.nextDouble() * 10.0 : 7.0 + this.random.nextDouble() * 4.0);
            this.vx[i] = (this.random.nextFloat() - 0.5f) * 0.2f;
            this.vy[i] = -0.8f - this.random.nextFloat() * 0.5f;
            this.vz[i] = (this.random.nextFloat() - 0.5f) * 0.2f;
            this.life[i] = 9.0f + this.random.nextFloat() * 5.0f;
        }
        this.age[i] = anywhere ? this.random.nextFloat() * this.life[i] * 0.5f : 0.0f;
    }

    static boolean rising(String which) {
        return HEARTS.equals(which) || CUBES.equals(which) || EMBERS.equals(which) || BUBBLES.equals(which) || FxWorld.wire(which);
    }

    private void comets(FxMesh mesh, FxRibbon ribbon, FxLook look, double px, double py, double pz, float radius, long now, boolean halos) {
        int c;
        if (now >= this.nextComet) {
            for (c = 0; c < 2; ++c) {
                if (now - this.cometAt[c] <= 1100L) continue;
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                this.cometX[c] = px + Math.cos(angle) * (double)radius * 0.8;
                this.cometZ[c] = pz + Math.sin(angle) * (double)radius * 0.8;
                this.cometY[c] = py + 10.0 + this.random.nextDouble() * 5.0;
                double heading = angle + Math.PI + (this.random.nextDouble() - 0.5);
                this.cometDx[c] = (float)Math.cos(heading);
                this.cometDz[c] = (float)Math.sin(heading);
                this.cometAt[c] = now;
                break;
            }
            this.nextComet = now + 2200L + (long)this.random.nextInt(3500);
        }
        for (c = 0; c < 2; ++c) {
            long age = now - this.cometAt[c];
            if (age < 0L || age > 1100L) continue;
            float t = (float)age / 1000.0f;
            float k = (float)age / 1100.0f;
            float fade = Math.min(1.0f, Math.min(k * 5.0f, (1.0f - k) * 3.0f));
            double hx = this.cometX[c] + (double)(this.cometDx[c] * 16.0f * t);
            double hy = this.cometY[c] - 3.5 * (double)t;
            double hz = this.cometZ[c] + (double)(this.cometDz[c] * 16.0f * t);
            ribbon.begin();
            for (int s = 0; s <= 10; ++s) {
                float back = (float)s * 0.025f;
                float q = (float)s / 10.0f;
                ribbon.add(mesh, hx - (double)(this.cometDx[c] * 16.0f * back), hy + 3.5 * (double)back, hz - (double)(this.cometDz[c] * 16.0f * back), 0.09f * (1.0f - q), look.pick(q, now), fade * (1.0f - q) * (1.0f - q));
            }
            if (halos && look.glow > 0.0f) {
                ribbon.flush(mesh, 3.0f, look.glow * 0.35f, false);
            }
            ribbon.flush(mesh, 1.0f, 1.0f, false);
            int color = look.pick(0.0f, now);
            mesh.sprite(hx, hy, hz, 0.22f, 0.0f, 0, FxColor.red(color), FxColor.green(color), FxColor.blue(color), fade);
        }
    }
}


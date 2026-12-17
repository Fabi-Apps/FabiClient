/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.FxWeather;

public final class FxSeason {
    public static final int WISPS = 10;
    public static final int WISPS_LOW = 5;
    public static final int BATS = 7;
    public static final int BATS_LOW = 4;
    public static final int EMBERS = 36;
    public static final int EMBERS_LOW = 16;
    public static final int LEAVES = 150;
    public static final int LEAVES_LOW = 64;
    static final float WISP_NEAR = 3.0f;
    static final float WISP_FAR = 13.0f;
    static final float WISP_AWAY = 17.0f;
    static final int WISP_TAIL = 7;
    static final float WISP_TAIL_S = 0.11f;
    static final float EMBER_FAR = 10.0f;
    static final float LEAF_NEAR = 1.5f;
    static final float LEAF_FAR = 15.0f;
    static final float LEAF_AWAY = 17.0f;
    static final float LEAF_TOP = 10.0f;
    static final float LEAF_WIND = 1.6f;
    static final float LEAF_BRIGHT = 0.8f;
    static final int PUMPKIN = -30166;
    static final int GHOST = -7536790;
    static final int BAT = -6262529;
    static final int BAT_EYES = -34274;
    static final int EMBER = -34274;
    static final int[] AUTUMN_TONES = new int[]{-1920196, -2065622, -3582933, -4684241, -2513855, -5749718};
    private final Random random;
    private final double[] wispX = new double[10];
    private final double[] wispY = new double[10];
    private final double[] wispZ = new double[10];
    private final float[] wispVX = new float[10];
    private final float[] wispVZ = new float[10];
    private final float[] wispAge = new float[10];
    private final float[] wispLife = new float[10];
    private final float[] wispPhase = new float[10];
    private final int[] wispColor = new int[10];
    private final boolean[] wispLive = new boolean[10];
    private final double[] emberX = new double[36];
    private final double[] emberY = new double[36];
    private final double[] emberZ = new double[36];
    private final float[] emberRise = new float[36];
    private final float[] emberAge = new float[36];
    private final float[] emberLife = new float[36];
    private final boolean[] emberLive = new boolean[36];
    private final double[] leafX = new double[150];
    private final double[] leafY = new double[150];
    private final double[] leafZ = new double[150];
    private final double[] leafFloor = new double[150];
    private final float[] leafFall = new float[150];
    private final float[] leafPhase = new float[150];
    private final float[] leafSize = new float[150];
    private final float[] leafAge = new float[150];
    private final float[] leafRest = new float[150];
    private final float[] leafStay = new float[150];
    private final int[] leafColor = new int[150];
    private final boolean[] leafLive = new boolean[150];

    FxSeason(Random random) {
        this.random = random;
    }

    void reset() {
        int i;
        for (i = 0; i < 10; ++i) {
            this.wispLive[i] = false;
        }
        for (i = 0; i < 36; ++i) {
            this.emberLive[i] = false;
        }
        for (i = 0; i < 150; ++i) {
            this.leafLive[i] = false;
        }
    }

    int wisps() {
        int n = 0;
        for (int i = 0; i < 10; ++i) {
            n += this.wispLive[i] ? 1 : 0;
        }
        return n;
    }

    int leaves() {
        int n = 0;
        for (int i = 0; i < 150; ++i) {
            n += this.leafLive[i] ? 1 : 0;
        }
        return n;
    }

    void halloween(FxMesh mesh, FxWeather weather, double px, double py, double pz, float night, float dt, long now, boolean low, boolean halos) {
        float shine = 0.55f + 0.45f * night;
        this.wisps(mesh, weather, px, py, pz, shine, dt, low ? 5 : 10, halos);
        this.embers(mesh, weather, px, py, pz, shine, dt, low ? 16 : 36);
        this.bats(mesh, px, py, pz, shine, now, low ? 4 : 7, halos);
    }

    private void wisps(FxMesh mesh, FxWeather weather, double px, double py, double pz, float shine, float dt, int count, boolean halos) {
        for (int i = 0; i < count; ++i) {
            if (!this.wispLive[i]) {
                this.placeWisp(weather, i, px, pz);
                if (!this.wispLive[i]) continue;
            }
            int n = i;
            this.wispAge[n] = this.wispAge[n] + dt;
            double dx = this.wispX[i] + (double)(this.wispVX[i] * this.wispAge[i]) - px;
            double dz = this.wispZ[i] + (double)(this.wispVZ[i] * this.wispAge[i]) - pz;
            if (this.wispAge[i] >= this.wispLife[i] || dx * dx + dz * dz > 289.0) {
                this.wispLive[i] = false;
                continue;
            }
            float age = this.wispAge[i];
            float fade = Math.min(1.0f, Math.min(age / 1.2f, (this.wispLife[i] - age) / 1.5f));
            int color = this.wispColor[i];
            float r = FxColor.red(color);
            float g = FxColor.green(color);
            float b = FxColor.blue(color);
            for (int s = 7; s >= 0; --s) {
                float at = age - (float)s * 0.11f;
                if (at < 0.0f) continue;
                float k = (float)s / 7.0f;
                double wx = this.wispX[i] + (double)(this.wispVX[i] * at) + Math.cos(at * 2.1f + this.wispPhase[i]) * 0.18;
                double wy = this.wispY[i] + Math.sin(at * 1.6f + this.wispPhase[i]) * 0.25;
                double wz = this.wispZ[i] + (double)(this.wispVZ[i] * at) + Math.sin(at * 1.8f + this.wispPhase[i]) * 0.18;
                if (s == 0) {
                    if (halos) {
                        mesh.sprite(wx, wy, wz, 0.6f, 0.0f, 0, r, g, b, 0.22f * fade * shine);
                    }
                    mesh.sprite(wx, wy, wz, 0.2f, 0.0f, 0, r, g, b, 0.6f * fade * shine);
                    int hot = FxColor.hot(color, 0.6f);
                    mesh.sprite(wx, wy, wz, 0.08f, 0.0f, 0, FxColor.red(hot), FxColor.green(hot), FxColor.blue(hot), fade);
                    continue;
                }
                float left = 1.0f - k;
                mesh.sprite(wx, wy, wz, 0.1f * left + 0.02f, 0.0f, 0, r, g, b, 0.45f * left * fade * shine);
            }
        }
    }

    private void placeWisp(FxWeather weather, int i, double px, double pz) {
        double sz;
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double distance = 3.0 + this.random.nextDouble() * 10.0;
        double sx = px + Math.cos(angle) * distance;
        double floor = weather.floorAt(sx, sz = pz + Math.sin(angle) * distance);
        if (floor == -2.147483647E9) {
            return;
        }
        double heading = this.random.nextDouble() * Math.PI * 2.0;
        float pace = 0.2f + this.random.nextFloat() * 0.35f;
        this.wispX[i] = sx;
        this.wispY[i] = floor + 0.7 + this.random.nextDouble() * 1.6;
        this.wispZ[i] = sz;
        this.wispVX[i] = (float)Math.cos(heading) * pace;
        this.wispVZ[i] = (float)Math.sin(heading) * pace;
        this.wispAge[i] = 0.0f;
        this.wispLife[i] = 7.0f + this.random.nextFloat() * 6.0f;
        this.wispPhase[i] = this.random.nextFloat() * 6.2832f;
        this.wispColor[i] = this.random.nextFloat() < 0.65f ? -30166 : -7536790;
        this.wispLive[i] = true;
    }

    private void embers(FxMesh mesh, FxWeather weather, double px, double py, double pz, float shine, float dt, int count) {
        float r = FxColor.red(-34274);
        float g = FxColor.green(-34274);
        float b = FxColor.blue(-34274);
        for (int i = 0; i < count; ++i) {
            if (!this.emberLive[i]) {
                double sz;
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                double distance = 1.5 + Math.sqrt(this.random.nextDouble()) * 8.5;
                double sx = px + Math.cos(angle) * distance;
                double floor = weather.floorAt(sx, sz = pz + Math.sin(angle) * distance);
                if (floor == -2.147483647E9) continue;
                this.emberX[i] = sx;
                this.emberY[i] = floor + 0.1 + this.random.nextDouble() * 1.2;
                this.emberZ[i] = sz;
                this.emberRise[i] = 0.25f + this.random.nextFloat() * 0.35f;
                this.emberAge[i] = 0.0f;
                this.emberLife[i] = 3.0f + this.random.nextFloat() * 3.0f;
                this.emberLive[i] = true;
            }
            int n = i;
            this.emberAge[n] = this.emberAge[n] + dt;
            float age = this.emberAge[i];
            if (age >= this.emberLife[i]) {
                this.emberLive[i] = false;
                continue;
            }
            float fade = Math.min(1.0f, Math.min(age * 2.0f, (this.emberLife[i] - age) / 1.2f));
            float flicker = 0.6f + 0.4f * (float)Math.sin(age * 9.0f + (float)i * 1.3f);
            double ex = this.emberX[i] + Math.sin(age * 1.4f + (float)i) * 0.2;
            double ez = this.emberZ[i] + Math.cos(age * 1.2f + (float)i * 0.7f) * 0.2;
            mesh.sprite(ex, this.emberY[i] + (double)(this.emberRise[i] * age), ez, 0.035f, 0.0f, 0, r, g, b, 0.8f * fade * flicker * shine);
        }
    }

    private void bats(FxMesh mesh, double px, double py, double pz, float shine, long now, int count, boolean halos) {
        float t = (float)now / 1000.0f;
        float r = FxColor.red(-6262529);
        float g = FxColor.green(-6262529);
        float b = FxColor.blue(-6262529);
        for (int i = 0; i < count; ++i) {
            float turn = (0.35f + 0.08f * (float)(i % 3)) * (i % 2 == 0 ? 1.0f : -1.0f);
            double angle = (double)(t * turn) + (double)i * 0.9;
            double reach = 6.0 + (double)(i % 3) * 2.5 + Math.sin((double)t * 0.4 + (double)i) * 1.2;
            float bx = (float)(px + Math.cos(angle) * reach - mesh.originX);
            float by = (float)(py + 6.5 + (double)(i % 4) * 1.2 + Math.sin((double)t * 0.5 + (double)i) * 0.8 - mesh.originY);
            float bz = (float)(pz + Math.sin(angle) * reach - mesh.originZ);
            float headX = (float)(-Math.sin(angle)) * Math.signum(turn);
            float headZ = (float)Math.cos(angle) * Math.signum(turn);
            float sideX = -headZ;
            float sideZ = headX;
            float flap = (float)Math.sin(t * 14.0f + (float)i * 1.7f);
            float a = 0.65f * shine;
            for (int side = -1; side <= 1; side += 2) {
                float ex = bx + sideX * (float)side * 0.17f;
                float ey = by + 0.05f + flap * 0.09f;
                float ez = bz + sideZ * (float)side * 0.17f;
                float tx = bx + sideX * (float)side * 0.34f - headX * 0.06f;
                float ty = by - 0.04f + flap * 0.2f;
                float tz = bz + sideZ * (float)side * 0.34f - headZ * 0.06f;
                FxRibbon.line(mesh, bx, by, bz, ex, ey, ez, 0.035f, r, g, b, a, a);
                FxRibbon.line(mesh, ex, ey, ez, tx, ty, tz, 0.03f, r, g, b, a, a * 0.6f);
            }
            double wx = (double)bx + mesh.originX;
            double wy = (double)by + mesh.originY;
            double wz = (double)bz + mesh.originZ;
            if (halos) {
                mesh.sprite(wx, wy, wz, 0.4f, 0.0f, 0, r, g, b, 0.12f * shine);
            }
            mesh.sprite(wx + (double)headX * 0.05, wy + 0.02, wz + (double)headZ * 0.05, 0.03f, 0.0f, 0, FxColor.red(-34274), FxColor.green(-34274), FxColor.blue(-34274), shine);
        }
    }

    void autumn(FxMesh mesh, FxWeather weather, double px, double py, double pz, float windX, float windZ, float night, float dt, long now, boolean low) {
        int count = low ? 64 : 150;
        float dim = 0.8f * (1.0f - 0.6f * night);
        float t = (float)now / 1000.0f;
        for (int i = 0; i < count; ++i) {
            if (!this.leafLive[i]) {
                this.placeLeaf(weather, i, px, py, pz);
                if (!this.leafLive[i]) continue;
            }
            int n = i;
            this.leafAge[n] = this.leafAge[n] + dt;
            float p = this.leafPhase[i];
            float age = this.leafAge[i];
            double dx = this.leafX[i] - px;
            double dz = this.leafZ[i] - pz;
            if (dx * dx + dz * dz > 289.0) {
                this.leafLive[i] = false;
                continue;
            }
            int color = this.leafColor[i];
            float r = FxColor.red(color) * dim;
            float g = FxColor.green(color) * dim;
            float b = FxColor.blue(color) * dim;
            if (this.leafRest[i] >= 0.0f) {
                int n2 = i;
                this.leafRest[n2] = this.leafRest[n2] + dt;
                if (this.leafRest[i] >= this.leafStay[i]) {
                    this.leafLive[i] = false;
                    continue;
                }
                float fade = Math.min(1.0f, (this.leafStay[i] - this.leafRest[i]) / 1.0f);
                mesh.ground(this.leafX[i], this.leafY[i], this.leafZ[i], this.leafSize[i], p, 7, r, g, b, 0.85f * fade);
                continue;
            }
            float gust = 0.6f + 0.4f * (float)Math.sin(t * 0.9f + p);
            int n3 = i;
            this.leafX[n3] = this.leafX[n3] + (double)((windX * 1.6f * gust + (float)Math.sin(age * 2.3f + p) * 0.45f) * dt);
            int n4 = i;
            this.leafZ[n4] = this.leafZ[n4] + (double)((windZ * 1.6f * gust + (float)Math.cos(age * 1.9f + p * 1.4f) * 0.45f) * dt);
            int n5 = i;
            this.leafY[n5] = this.leafY[n5] - (double)(this.leafFall[i] * (0.7f + 0.3f * (float)Math.sin(age * 3.0f + p)) * dt);
            double floor = weather.floorAt(this.leafX[i], this.leafZ[i]);
            if (floor != -2.147483647E9) {
                this.leafFloor[i] = floor;
            }
            if (this.leafY[i] <= this.leafFloor[i]) {
                this.leafY[i] = this.leafFloor[i] + 0.02;
                this.leafRest[i] = 0.0f;
                continue;
            }
            float fade = Math.min(1.0f, age * 2.0f);
            float flutter = 0.7f + 0.3f * Math.abs((float)Math.cos(age * 4.0f + p));
            mesh.sprite(this.leafX[i], this.leafY[i], this.leafZ[i], this.leafSize[i] * flutter, p + age * (1.5f + p * 0.3f), 7, r, g, b, 0.9f * fade);
        }
    }

    private void placeLeaf(FxWeather weather, int i, double px, double py, double pz) {
        double sz;
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double distance = 1.5 + Math.sqrt(this.random.nextDouble()) * 13.5;
        double sx = px + Math.cos(angle) * distance;
        double floor = weather.floorAt(sx, sz = pz + Math.sin(angle) * distance);
        if (floor == -2.147483647E9 || floor > py + 10.0) {
            return;
        }
        this.leafX[i] = sx;
        this.leafZ[i] = sz;
        this.leafFloor[i] = floor;
        this.leafY[i] = Math.max(floor + 0.4, py - 2.0) + this.random.nextDouble() * 10.0;
        this.leafFall[i] = 0.5f + this.random.nextFloat() * 0.5f;
        this.leafPhase[i] = this.random.nextFloat() * 6.2832f;
        this.leafSize[i] = 0.07f + this.random.nextFloat() * 0.05f;
        this.leafAge[i] = 0.0f;
        this.leafRest[i] = -1.0f;
        this.leafStay[i] = 3.0f + this.random.nextFloat() * 3.0f;
        this.leafColor[i] = AUTUMN_TONES[this.random.nextInt(AUTUMN_TONES.length)];
        this.leafLive[i] = true;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxBolt;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.FxSeason;
import net.millida.core.hud.visual.fx.FxSites;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class FxWeather {
    public static final int NOTHING = 0;
    public static final int RAIN = 1;
    public static final int SNOW = 2;
    public static final int NO_SEASON = 0;
    public static final int BLIZZARD = 1;
    public static final int HALLOWEEN = 2;
    public static final int AUTUMN = 3;
    public static final int MAX_DROPS = 900;
    public static final int MAX_DROPS_LOW = 320;
    public static final int MAX_FLAKES = 700;
    public static final int MAX_FLAKES_LOW = 260;
    public static final int MAX_BLIZZARD = 1400;
    public static final int MAX_BLIZZARD_LOW = 520;
    static final int GRID_RADIUS = 16;
    static final int SIDE = 33;
    static final int ROWS_PER_TICK = 4;
    static final int ROWS_PER_TICK_LOW = 2;
    static final float[] BAND_FROM = new float[]{0.8f, 4.5f, 9.0f};
    static final float[] BAND_TO = new float[]{4.5f, 9.0f, 15.0f};
    static final float ABOVE = 16.0f;
    static final float BELOW = 10.0f;
    static final float BLUR_S = 0.045f;
    static final float MAX_SLANT = 1.0f;
    static final float BREEZE = 0.9f;
    static final float GALE = 2.2f;
    static final float SPLASH_RADIUS = 8.0f;
    static final float SPLASH_RATE = 70.0f;
    static final float SPLASH_RATE_LOW = 20.0f;
    static final float HAZE_DISTANCE = 18.0f;
    static final int HAZE = 10;
    static final float BLIZZARD_WIND = 3.4f;
    static final float BLIZZARD_STREAK_S = 0.05f;
    static final int WHITEOUT = 16;
    static final float WHITEOUT_NEAR = 4.0f;
    static final float WHITEOUT_FAR = 11.0f;
    static final float BOLT_NEAR = 36.0f;
    static final float BOLT_FAR = 80.0f;
    static final int RAIN_TONE = -3613441;
    static final int SNOW_TONE = -722689;
    static final int HAZE_TONE = -6441258;
    static final int BOLT_CORE = -722689;
    static final int BOLT_HALO = -5654273;
    static final int WATER = -3151361;
    static final int FOAM = -1;
    private final Random random;
    private final FxPool.Spec spec = new FxPool.Spec();
    private final FxBolt bolt = new FxBolt();
    private final FxSeason seasons;
    private final int[] top = new int[1089];
    private final int[] keyX = new int[1089];
    private final int[] keyZ = new int[1089];
    private final boolean[] wet = new boolean[1089];
    private final boolean[] known = new boolean[1089];
    private final int capacity = Math.max(1400, Math.max(900, 700));
    private final double[] x = new double[this.capacity];
    private final double[] y = new double[this.capacity];
    private final double[] z = new double[this.capacity];
    private final float[] speed = new float[this.capacity];
    private final float[] length = new float[this.capacity];
    private final float[] alpha = new float[this.capacity];
    private final float[] size = new float[this.capacity];
    private final float[] phase = new float[this.capacity];
    private final boolean[] waiting = new boolean[this.capacity];
    private int live;
    private int falls = 0;
    private int drawn = 0;
    private int season = 0;
    private boolean blizzard;
    private float rain;
    private float storm;
    private float night;
    private boolean low;
    private int row;
    private long lastFrame;
    private float splashes;
    private double playerX;
    private double playerY;
    private double playerZ;
    private long boltAt = -4611686018427387904L;
    private double boltX;
    private double boltY;
    private double boltZ;
    private float boltDim;
    private boolean pendingStrike;
    private double pendingSide;

    FxWeather(Random random) {
        this.random = random;
        this.seasons = new FxSeason(random);
    }

    void reset() {
        this.live = 0;
        this.season = 0;
        this.seasons.reset();
        this.lastFrame = 0L;
        this.rain = 0.0f;
        this.falls = 0;
        this.drawn = 0;
        this.pendingStrike = false;
        this.boltAt = -4611686018427387904L;
        for (int i = 0; i < this.known.length; ++i) {
            this.known[i] = false;
        }
    }

    public int live() {
        return this.live;
    }

    boolean placed(int i) {
        return !this.waiting[i];
    }

    double x(int i) {
        return this.x[i];
    }

    double y(int i) {
        return this.y[i];
    }

    double z(int i) {
        return this.z[i];
    }

    static int drops(float strength, boolean weak) {
        return Math.round(FxEase.clamp(strength) * (float)(weak ? 320 : 900));
    }

    static int flakes(float strength, boolean weak) {
        return Math.round(FxEase.clamp(strength) * (float)(weak ? 260 : 700));
    }

    static int blizzardFlakes(float strength, boolean weak) {
        return Math.round(FxEase.clamp(strength) * (float)(weak ? 520 : 1400));
    }

    public int season() {
        return this.season;
    }

    public boolean sheltered() {
        return this.covered();
    }

    static float windX(long now, float thunder) {
        return (float)Math.cos(FxWeather.heading(now)) * FxWeather.gust(now, thunder);
    }

    static float windZ(long now, float thunder) {
        return (float)Math.sin(FxWeather.heading(now)) * FxWeather.gust(now, thunder);
    }

    private static double heading(long now) {
        return 0.8 + 0.9 * Math.sin((double)now * 3.7E-5);
    }

    static float gust(long now, float thunder) {
        return (float)(0.6 + 0.4 * Math.sin((double)now * 1.1E-4 + 1.3)) * (0.9f + 2.2f * FxEase.clamp(thunder));
    }

    static float slant(float wind, float playerSpeed, float fall) {
        float lean = (wind - playerSpeed) / Math.max(0.1f, fall);
        return lean < -1.0f ? -1.0f : (lean > 1.0f ? 1.0f : lean);
    }

    static int band(int i) {
        int tenth = i % 10;
        return tenth < 3 ? 0 : (tenth < 7 ? 1 : 2);
    }

    void tick(WorldProbe world, double px, double py, double pz, float rainLevel, float thunderLevel, int kind, long dayTime, boolean weak) {
        this.tick(world, px, py, pz, rainLevel, thunderLevel, kind, dayTime, weak, 0);
    }

    void tick(WorldProbe world, double px, double py, double pz, float rainLevel, float thunderLevel, int kind, long dayTime, boolean weak, int seasonal) {
        int n = this.season = world == null ? 0 : seasonal;
        if (this.season == 0) {
            this.seasons.reset();
        }
        this.playerX = px;
        this.playerY = py;
        this.playerZ = pz;
        this.low = weak;
        this.night = FxSites.night(dayTime);
        if (world == null) {
            this.rain = 0.0f;
            this.falls = 0;
            this.pendingStrike = false;
            return;
        }
        this.rain = FxEase.clamp(rainLevel);
        this.storm = FxEase.clamp(thunderLevel);
        this.falls = kind;
        if (this.pendingStrike) {
            this.pendingStrike = false;
            this.place(world, this.pendingSide);
        }
        if (this.rain > 0.0f && this.falls != 0 || this.season != 0) {
            this.sweep(world, FxSites.floor(px), FxSites.floor(pz), weak ? 2 : 4);
        }
    }

    private void sweep(WorldProbe world, int cx, int cz, int rows) {
        for (int r = 0; r < rows; ++r) {
            int bz = cz - 16 + this.row;
            this.row = (this.row + 1) % 33;
            for (int bx = cx - 16; bx <= cx + 16; ++bx) {
                int at = FxWeather.cell(bx, bz);
                int height = world.top(bx, bz);
                this.keyX[at] = bx;
                this.keyZ[at] = bz;
                this.known[at] = height != -2147483647;
                this.top[at] = height;
                this.wet[at] = this.known[at] && FxSites.wet(world.kind(bx, height - 1, bz));
            }
        }
    }

    private static int cell(int bx, int bz) {
        return Math.floorMod(bx, 33) * 33 + Math.floorMod(bz, 33);
    }

    double floorAt(double wx, double wz) {
        int bz;
        int bx = FxSites.floor(wx);
        int at = FxWeather.cell(bx, bz = FxSites.floor(wz));
        if (!this.known[at] || this.keyX[at] != bx || this.keyZ[at] != bz) {
            return -2.147483647E9;
        }
        return this.wet[at] ? (double)(this.top[at] - 1) + 0.8888888888888888 : (double)this.top[at];
    }

    private boolean wetAt(double wx, double wz) {
        return this.wet[FxWeather.cell(FxSites.floor(wx), FxSites.floor(wz))];
    }

    private boolean covered() {
        double floor = this.floorAt(this.playerX, this.playerZ);
        return floor == -2.147483647E9 || floor > this.playerY + 2.0;
    }

    public void strike(double side) {
        this.pendingStrike = true;
        this.pendingSide = side;
    }

    private void place(WorldProbe world, double side) {
        float distance = 36.0f + this.random.nextFloat() * 44.0f;
        this.boltX = this.playerX + Math.cos(side) * (double)distance;
        this.boltZ = this.playerZ + Math.sin(side) * (double)distance;
        int ground = world.top(FxSites.floor(this.boltX), FxSites.floor(this.boltZ));
        this.boltY = ground == -2147483647 ? this.playerY - 2.0 : Math.min((double)ground, this.playerY + 20.0);
        this.boltDim = 1.0f - 0.6f * (distance - 36.0f) / 44.0f;
        this.bolt.build(this.random.nextLong(), 55.0f + this.random.nextFloat() * 20.0f);
        this.boltAt = Long.MIN_VALUE;
    }

    boolean showing() {
        return this.rain > 0.0f && this.falls != 0 || this.live > 0 || this.boltAt != -4611686018427387904L || this.pendingStrike || this.season != 0;
    }

    void draw(FxMesh mesh, FxPool pool, int limit, double px, double py, double pz, float moveX, float moveZ, long now, boolean halos) {
        int target;
        boolean storming;
        float dt = this.lastFrame == 0L ? 0.0f : Math.max(0.0f, Math.min(0.1f, (float)(now - this.lastFrame) / 1000.0f));
        this.lastFrame = now;
        if (this.boltAt == Long.MIN_VALUE) {
            this.boltAt = now;
        }
        int kind = this.rain > 0.0f ? this.falls : 0;
        boolean bl = storming = kind == 2 && this.season == 1;
        int n = kind == 1 ? FxWeather.drops(this.rain, this.low) : (kind != 2 ? 0 : (target = storming ? FxWeather.blizzardFlakes(this.rain, this.low) : FxWeather.flakes(this.rain, this.low)));
        if (kind != this.drawn || storming != this.blizzard) {
            this.drawn = kind;
            this.blizzard = storming;
            this.live = 0;
        }
        while (this.live < target) {
            this.spawn(this.live++, px, py, pz, true);
        }
        this.live = target;
        float windX = FxWeather.windX(now, this.blizzard ? 1.0f : this.storm) * (this.blizzard ? 3.4f : 1.0f);
        float windZ = FxWeather.windZ(now, this.blizzard ? 1.0f : this.storm) * (this.blizzard ? 3.4f : 1.0f);
        if (this.drawn == 1) {
            this.splashes = Math.min(8.0f, this.splashes + dt * (this.low ? 20.0f : 70.0f) * this.rain);
            this.streaks(mesh, pool, limit, px, py, pz, windX, windZ, moveX, moveZ, dt, now);
            if (halos) {
                this.haze(mesh, px, py, pz);
            }
        } else if (this.drawn == 2 && this.blizzard) {
            this.blizzard(mesh, px, py, pz, windX, windZ, dt, now, halos);
        } else if (this.drawn == 2) {
            this.snowfall(mesh, px, py, pz, windX, windZ, dt, now, halos);
        }
        if (this.season == 2) {
            this.seasons.halloween(mesh, this, px, py, pz, this.night, dt, now, this.low, halos);
        } else if (this.season == 3) {
            this.seasons.autumn(mesh, this, px, py, pz, FxWeather.windX(now, 0.0f), FxWeather.windZ(now, 0.0f), this.night, dt, now, this.low);
        }
        this.lightning(mesh, now, halos);
    }

    private void spawn(int i, double px, double py, double pz, boolean anywhere) {
        int b = FxWeather.band(i);
        int attempts = this.waiting[i] ? 1 : 3;
        for (int attempt = 0; attempt < attempts; ++attempt) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            float from = BAND_FROM[b];
            float to = BAND_TO[b];
            double distance = Math.sqrt((double)(from * from) + this.random.nextDouble() * (double)(to * to - from * from));
            double sx = px + Math.cos(angle) * distance;
            double sz = pz + Math.sin(angle) * distance;
            double floor = this.floorAt(sx, sz);
            double ceiling = py + 16.0;
            if (floor == -2.147483647E9 || floor > ceiling - 1.0) continue;
            double bottom = Math.max(floor, py - 10.0);
            this.x[i] = sx;
            this.z[i] = sz;
            this.y[i] = anywhere ? bottom + this.random.nextDouble() * (ceiling - bottom) : ceiling - this.random.nextDouble() * 2.0;
            this.phase[i] = this.random.nextFloat() * 6.2832f;
            this.waiting[i] = false;
            if (this.drawn == 2 && this.blizzard) {
                this.speed[i] = 1.6f + this.random.nextFloat() * 1.3f;
                this.size[i] = (i % 9 == 0 ? 0.06f : 0.018f + this.random.nextFloat() * 0.03f) * (1.0f + (float)b * 0.2f);
                this.alpha[i] = 0.5f + this.random.nextFloat() * 0.35f;
            } else if (this.drawn == 2) {
                this.speed[i] = 0.7f + this.random.nextFloat() * 0.8f - (float)b * 0.1f;
                this.size[i] = (i % 13 == 0 ? 0.08f : 0.025f + this.random.nextFloat() * 0.035f) * (1.0f + (float)b * 0.15f);
                this.alpha[i] = 0.55f + this.random.nextFloat() * 0.3f;
            } else {
                this.speed[i] = 13.0f - (float)b * 2.0f + this.random.nextFloat() * 4.0f;
                this.length[i] = this.speed[i] * 0.045f * (0.8f + this.random.nextFloat() * 0.5f);
                this.size[i] = 0.008f + (float)b * 0.005f;
                this.alpha[i] = (b == 1 ? 0.25f : 0.19f) + this.random.nextFloat() * 0.13f;
            }
            return;
        }
        this.waiting[i] = true;
        this.y[i] = py;
    }

    private boolean away(int i, double px, double pz) {
        double dx = this.x[i] - px;
        double dz = this.z[i] - pz;
        double reach = (double)BAND_TO[FxWeather.band(i)] * 1.25;
        return dx * dx + dz * dz > reach * reach;
    }

    private void streaks(FxMesh mesh, FxPool pool, int limit, double px, double py, double pz, float windX, float windZ, float moveX, float moveZ, float dt, long now) {
        float dim = (0.55f + 0.45f * this.rain) * (1.0f - 0.55f * this.night) * (1.0f + 0.2f * this.storm);
        float r = FxColor.red(-3613441);
        float g = FxColor.green(-3613441);
        float b = FxColor.blue(-3613441);
        for (int i = 0; i < this.live; ++i) {
            if (this.waiting[i] || this.away(i, px, pz)) {
                this.spawn(i, px, py, pz, this.waiting[i]);
                if (this.waiting[i]) continue;
            }
            int n = i;
            this.x[n] = this.x[n] + (double)(windX * dt);
            int n2 = i;
            this.z[n2] = this.z[n2] + (double)(windZ * dt);
            int n3 = i;
            this.y[n3] = this.y[n3] - (double)(this.speed[i] * dt);
            double floor = this.floorAt(this.x[i], this.z[i]);
            if (floor == -2.147483647E9 || this.y[i] <= floor || this.y[i] < py - 10.0) {
                if (floor != -2.147483647E9 && this.y[i] <= floor) {
                    this.land(pool, limit, this.x[i], floor, this.z[i], px, pz, now);
                }
                this.spawn(i, px, py, pz, false);
                continue;
            }
            float slantX = FxWeather.slant(windX, moveX, this.speed[i]);
            float slantZ = FxWeather.slant(windZ, moveZ, this.speed[i]);
            float head = this.length[i];
            float hx = (float)(this.x[i] - mesh.originX);
            float hy = (float)(this.y[i] - mesh.originY);
            float hz = (float)(this.z[i] - mesh.originZ);
            float near = FxEase.clamp((float)Math.sqrt(hx * hx + hy * hy + hz * hz) - 0.6f);
            float a = this.alpha[i] * dim * near;
            if (a <= 0.01f) continue;
            FxRibbon.line(mesh, hx, hy, hz, hx - slantX * head, hy + head, hz - slantZ * head, this.size[i], r, g, b, a, a * 0.12f);
        }
    }

    private void land(FxPool pool, int limit, double wx, double floor, double wz, double px, double pz, long now) {
        double dx = wx - px;
        double dz = wz - pz;
        if (this.splashes < 1.0f || dx * dx + dz * dz > 64.0) {
            return;
        }
        this.splashes -= 1.0f;
        boolean water = this.wetAt(wx, wz);
        double level = floor + 0.02;
        this.spec.reset(1, 1, now, water ? 520 : 300).at(wx, level, wz).size(0.03f, water ? 0.24f + this.random.nextFloat() * 0.1f : 0.12f).colors(-1, -3151361);
        this.spec.alpha = water ? 0.5f : 0.28f;
        this.spec.fadeFrom = 0.3f;
        pool.spawn(this.spec, limit);
        int drops = water ? 1 : 2;
        for (int n = 0; n < drops; ++n) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            float out = water ? 0.0f : 0.5f + this.random.nextFloat() * 0.5f;
            this.spec.reset(0, 0, now, 300 + this.random.nextInt(200)).at(wx, level, wz).velocity((float)Math.cos(angle) * out, 1.1f + this.random.nextFloat() * 0.7f, (float)Math.sin(angle) * out).size(0.035f, 0.015f).colors(-1, -3151361);
            this.spec.gravity = -11.0f;
            this.spec.alpha = 0.6f;
            this.spec.flags = 32;
            pool.spawn(this.spec, limit);
        }
    }

    private void haze(FxMesh mesh, double px, double py, double pz) {
        float a = 0.032f * this.rain * (1.0f - 0.6f * this.night);
        float r = FxColor.red(-6441258);
        float g = FxColor.green(-6441258);
        float b = FxColor.blue(-6441258);
        for (int n = 0; n < 10; ++n) {
            double angle = (double)n * 0.6283185307179586;
            mesh.sprite(px + Math.cos(angle) * 18.0, py + 3.0 + (double)(n % 3 * 2), pz + Math.sin(angle) * 18.0, 9.0f, 0.0f, 0, r, g, b, a);
        }
    }

    private void snowfall(FxMesh mesh, double px, double py, double pz, float windX, float windZ, float dt, long now, boolean halos) {
        float dim = (0.6f + 0.4f * this.rain) * (1.0f - 0.45f * this.night);
        float r = FxColor.red(-722689);
        float g = FxColor.green(-722689);
        float b = FxColor.blue(-722689);
        float t = (float)now / 1000.0f;
        for (int i = 0; i < this.live; ++i) {
            if (this.waiting[i] || this.away(i, px, pz)) {
                this.spawn(i, px, py, pz, this.waiting[i]);
                if (this.waiting[i]) continue;
            }
            float p = this.phase[i];
            float sway = (float)Math.sin(t * (1.1f + (float)(i % 7) * 0.12f) + p) * 0.35f + (float)Math.sin(t * 3.3f + p * 1.7f) * 0.12f;
            float drift = (float)Math.cos(t * (0.9f + (float)(i % 5) * 0.1f) + p * 1.3f) * 0.3f;
            int n = i;
            this.x[n] = this.x[n] + (double)((windX * 0.45f + sway) * dt);
            int n2 = i;
            this.z[n2] = this.z[n2] + (double)((windZ * 0.45f + drift) * dt);
            int n3 = i;
            this.y[n3] = this.y[n3] - (double)(this.speed[i] * (0.8f + 0.2f * (float)Math.sin(t * 2.1f + p)) * dt);
            double floor = this.floorAt(this.x[i], this.z[i]);
            if (floor == -2.147483647E9 || this.y[i] <= floor || this.y[i] < py - 10.0) {
                this.spawn(i, px, py, pz, false);
                continue;
            }
            float a = this.alpha[i] * dim * FxEase.clamp((float)(this.y[i] - floor) / 0.3f);
            if (i % 6 == 0) {
                float glint = (float)Math.abs(Math.sin(t * 2.6f + p * 3.0f));
                glint *= glint * glint * glint;
                a = Math.min(1.0f, a * (0.75f + 0.6f * glint));
                if (halos && glint > 0.2f) {
                    mesh.sprite(this.x[i], this.y[i], this.z[i], this.size[i] * 3.2f, 0.0f, 0, r, g, b, a * glint * 0.2f);
                }
            }
            mesh.sprite(this.x[i], this.y[i], this.z[i], this.size[i], 0.0f, 0, r, g, b, a);
        }
    }

    private void blizzard(FxMesh mesh, double px, double py, double pz, float windX, float windZ, float dt, long now, boolean halos) {
        float dim = (0.65f + 0.35f * this.rain) * (1.0f - 0.55f * this.night);
        float r = FxColor.red(-722689);
        float g = FxColor.green(-722689);
        float b = FxColor.blue(-722689);
        float t = (float)now / 1000.0f;
        for (int i = 0; i < this.live; ++i) {
            if (this.waiting[i] || this.away(i, px, pz)) {
                this.spawn(i, px, py, pz, true);
                if (this.waiting[i]) continue;
            }
            float p = this.phase[i];
            float swirl = (float)Math.sin(t * (2.2f + (float)(i % 7) * 0.2f) + p) * 0.9f;
            float lift = (float)Math.sin(t * 1.7f + p * 2.1f) * 0.6f;
            float share = 0.85f + 0.3f * (float)(i % 5) / 4.0f;
            float vx = windX * share - windZ * swirl * 0.15f;
            float vz = windZ * share + windX * swirl * 0.15f;
            float vy = -this.speed[i] + lift;
            int n = i;
            this.x[n] = this.x[n] + (double)(vx * dt);
            int n2 = i;
            this.z[n2] = this.z[n2] + (double)(vz * dt);
            int n3 = i;
            this.y[n3] = this.y[n3] + (double)(vy * dt);
            double floor = this.floorAt(this.x[i], this.z[i]);
            if (floor == -2.147483647E9 || this.y[i] <= floor || this.y[i] < py - 10.0) {
                this.spawn(i, px, py, pz, true);
                continue;
            }
            float hx = (float)(this.x[i] - mesh.originX);
            float hy = (float)(this.y[i] - mesh.originY);
            float hz = (float)(this.z[i] - mesh.originZ);
            float near = FxEase.clamp((float)Math.sqrt(hx * hx + hy * hy + hz * hz) - 0.4f);
            float a = this.alpha[i] * dim * near * FxEase.clamp((float)(this.y[i] - floor) / 0.3f);
            if (a <= 0.01f) continue;
            if (i % 3 == 0) {
                mesh.sprite(this.x[i], this.y[i], this.z[i], this.size[i] * 1.2f, 0.0f, 0, r, g, b, a);
                continue;
            }
            float tail = 0.05f * (0.7f + (float)(i % 4) * 0.15f);
            FxRibbon.line(mesh, hx, hy, hz, hx - vx * tail, hy - vy * tail, hz - vz * tail, this.size[i] * 0.75f, r, g, b, a, a * 0.15f);
        }
        if (halos) {
            this.whiteout(mesh, px, py, pz, windX, windZ, now);
        }
    }

    private void whiteout(FxMesh mesh, double px, double py, double pz, float windX, float windZ, long now) {
        float a = 0.05f * this.rain * (1.0f - 0.7f * this.night) * (this.covered() ? 0.35f : 1.0f);
        float r = FxColor.red(-6441258);
        float g = FxColor.green(-6441258);
        float b = FxColor.blue(-6441258);
        float t = (float)now / 1000.0f;
        float span = 7.0f;
        for (int n = 0; n < 16; ++n) {
            double angle = (double)n * 0.39269908169872414 + (double)n * 0.37;
            float along = ((t * 0.35f + (float)n * 0.61f) % 1.0f + 1.0f) % 1.0f;
            float reach = 4.0f + span * ((float)n * 0.53f % 1.0f);
            double cx = px + Math.cos(angle) * (double)reach + (double)((along - 0.5f) * windX * 1.6f);
            double cz = pz + Math.sin(angle) * (double)reach + (double)((along - 0.5f) * windZ * 1.6f);
            float swell = (float)Math.sin((double)along * Math.PI);
            mesh.sprite(cx, py + 0.6 + (double)(n % 4) * 1.1, cz, 3.5f + (float)(n % 3) * 1.5f, 0.0f, 0, r, g, b, a * swell);
        }
    }

    private void lightning(FxMesh mesh, long now, boolean halos) {
        if (this.boltAt == -4611686018427387904L) {
            return;
        }
        long age = now - this.boltAt;
        float light = FxBolt.flicker(age);
        if (age >= 520L) {
            this.boltAt = -4611686018427387904L;
            return;
        }
        if (light <= 0.0f) {
            return;
        }
        float dim = light * this.boltDim;
        float distance = (float)Math.sqrt((this.boltX - mesh.originX) * (this.boltX - mesh.originX) + (this.boltZ - mesh.originZ) * (this.boltZ - mesh.originZ));
        float core = 0.005f * distance;
        float cr = FxColor.red(-722689);
        float cg = FxColor.green(-722689);
        float cb = FxColor.blue(-722689);
        float hr = FxColor.red(-5654273);
        float hg = FxColor.green(-5654273);
        float hb = FxColor.blue(-5654273);
        float ox = (float)(this.boltX - mesh.originX);
        float oy = (float)(this.boltY - mesh.originY);
        float oz = (float)(this.boltZ - mesh.originZ);
        for (int s = 0; s < this.bolt.count(); ++s) {
            float ax = ox + this.bolt.ax[s];
            float ay = oy + this.bolt.ay[s];
            float az = oz + this.bolt.az[s];
            float bx = ox + this.bolt.bx[s];
            float by = oy + this.bolt.by[s];
            float bz = oz + this.bolt.bz[s];
            float w = core * this.bolt.width[s];
            float a = dim * this.bolt.light[s];
            if (halos) {
                FxRibbon.line(mesh, ax, ay, az, bx, by, bz, w * 7.0f, hr, hg, hb, a * 0.22f, a * 0.22f);
            }
            FxRibbon.line(mesh, ax, ay, az, bx, by, bz, w, cr, cg, cb, a, a);
        }
        double cloud = this.boltY + (double)this.bolt.height();
        mesh.sprite(this.boltX, cloud, this.boltZ, 22.0f, 0.0f, 0, hr, hg, hb, dim * 0.35f);
        if (halos) {
            mesh.sprite(this.boltX, this.boltY + 1.0, this.boltZ, 6.0f, 0.0f, 0, cr, cg, cb, dim * 0.25f);
        }
        float flash = dim * (this.covered() ? 0.04f : 0.12f);
        mesh.sprite(mesh.originX + (double)(mesh.forwardX * 3.0f), mesh.originY + (double)(mesh.forwardY * 3.0f), mesh.originZ + (double)(mesh.forwardZ * 3.0f), 7.0f, 0.0f, 0, cr, cg, cb, flash);
    }
}


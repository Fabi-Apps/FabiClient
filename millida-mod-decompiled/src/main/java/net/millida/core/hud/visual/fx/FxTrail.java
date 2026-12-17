/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;

public final class FxTrail {
    public static final String RIBBON = "ribbon";
    public static final String SOLID = "solid";
    public static final String LINE = "line";
    public static final String ORBS = "orbs";
    public static final String STARS = "stars";
    public static final String DASH = "dash";
    public static final String PLASMA = "plasma";
    public static final String AURORA = "aurora";
    public static final String CRYSTALS = "crystals";
    public static final String SILK = "silk";
    public static final String CUBES = "cubes";
    public static final String FULL = "full";
    public static final String FEET = "feet";
    static final int HISTORY = 512;
    static final double TELEPORT = 8.0;
    static final double STEP = 0.08;
    static final int TICK_MS = 50;
    static final int MAX_COLUMNS = 192;
    static final float FLOOR = 0.02f;
    static final float FEET_LIFT = 0.08f;
    static final float[] EDGE_ROWS = new float[]{0.0f, 0.08f, 0.2f, 0.35f, 0.5f, 0.65f, 0.8f, 0.92f, 1.0f};
    static final float[] FLAT_ROWS = new float[]{0.0f, 1.0f};
    static final float EDGE_POWER = 0.8f;
    static final float FADE_POWER = 0.93f;
    static final float EDGE_LINE = 0.025f;
    static final float GLOW_REACH = 0.14f;
    static final float GLOW_SHARE = 0.5f;
    static final float HEIGHT_SHIFT = 0.4f;
    static final int LENGTH_MS = 150;
    static final float NEAR_START = 0.35f;
    static final float NEAR_FULL = 1.1f;
    static final float SPARK_RISE = 0.35f;
    static final float[] AURORA_ROWS = new float[]{0.0f, 0.12f, 0.35f, 0.65f, 1.0f};
    static final float[] AURORA_ALPHA = new float[]{0.5f, 1.0f, 0.85f, 0.45f, 0.0f};
    static final float SILK_GRAVITY = 1.6f;
    static final float SILK_SWAY = 0.09f;
    static final float CUBE_RISE = 0.45f;
    static final float CUBE_FACE = 0.12f;
    static final float CUBE_EDGE = 0.09f;
    static final int[] CUBE_FACES = new int[]{0, 1, 3, 2, 4, 5, 7, 6, 0, 1, 5, 4, 2, 3, 7, 6, 0, 2, 6, 4, 1, 3, 7, 5};
    static final int[] CUBE_EDGES = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 0, 2, 1, 3, 4, 6, 5, 7, 0, 4, 1, 5, 2, 6, 3, 7};
    private final double[] hx = new double[512];
    private final double[] hy = new double[512];
    private final double[] hz = new double[512];
    private final float[] hh = new float[512];
    private final long[] ht = new long[512];
    private final double[] cx = new double[194];
    private final double[] cy = new double[194];
    private final double[] cz = new double[194];
    private final float[] ch = new float[194];
    private final float[] ck = new float[194];
    private final long[] ct = new long[194];
    private final float[] along = new float[194];
    private final float[] corners = new float[24];
    private int columns;
    private int newest = -1;
    private int stored;
    private boolean started;
    private double carry;
    private double prevX;
    private double prevY;
    private double prevZ;
    private float prevH;
    private long prevAt;
    private double curX;
    private double curY;
    private double curZ;
    private float curH;
    private long curAt;

    public void reset() {
        this.started = false;
        this.stored = 0;
        this.newest = -1;
        this.columns = 0;
        this.carry = 0.0;
    }

    public void tick(double x, double y, double z, float height, long now) {
        double at;
        if (!this.started || Math.abs(x - this.curX) + Math.abs(y - this.curY) + Math.abs(z - this.curZ) > 8.0) {
            this.reset();
            this.started = true;
            this.prevX = x;
            this.prevY = y;
            this.prevZ = z;
            this.prevH = height;
            this.prevAt = now;
            this.curX = x;
            this.curY = y;
            this.curZ = z;
            this.curH = height;
            this.curAt = now;
            this.push(x, y, z, height, now);
            return;
        }
        this.prevX = this.curX;
        this.prevY = this.curY;
        this.prevZ = this.curZ;
        this.prevH = this.curH;
        this.prevAt = this.curAt;
        this.curX = x;
        this.curY = y;
        this.curZ = z;
        this.curH = height;
        this.curAt = now;
        double dx = this.curX - this.prevX;
        double dy = this.curY - this.prevY;
        double dz = this.curZ - this.prevZ;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-9) {
            return;
        }
        for (at = 0.08 - this.carry; at <= length; at += 0.08) {
            double f = at / length;
            this.push(this.prevX + dx * f, this.prevY + dy * f, this.prevZ + dz * f, this.prevH + (this.curH - this.prevH) * (float)f, this.prevAt + (long)((double)(this.curAt - this.prevAt) * f));
        }
        this.carry = length - (at - 0.08);
    }

    private void push(double x, double y, double z, float height, long now) {
        this.newest = (this.newest + 1) % 512;
        this.hx[this.newest] = x;
        this.hy[this.newest] = y;
        this.hz[this.newest] = z;
        this.hh[this.newest] = height;
        this.ht[this.newest] = now;
        this.stored = Math.min(512, this.stored + 1);
    }

    public int stored() {
        return this.stored;
    }

    int columns() {
        return this.columns;
    }

    double columnX(int i) {
        return this.cx[i];
    }

    double columnY(int i) {
        return this.cy[i];
    }

    double columnZ(int i) {
        return this.cz[i];
    }

    float columnHeight(int i) {
        return this.ch[i];
    }

    float columnAge(int i) {
        return this.ck[i];
    }

    static int durationMs(int length) {
        return Math.max(1, length) * 150;
    }

    static float edge(float t) {
        float d = Math.abs(FxEase.clamp(t) - 0.5f) / 0.5f;
        return (float)Math.pow(d, 0.8f);
    }

    static float halfWidth(int width) {
        return 0.03f + (float)Math.max(1, width) * 0.022f;
    }

    static float feetBand(int width) {
        return 0.12f + (float)Math.max(1, width) * 0.04f;
    }

    static float fade(float k) {
        float left = 1.0f - FxEase.clamp(k);
        return (float)Math.pow(left, 0.93f);
    }

    static float near(float distance) {
        if (distance <= 0.35f) {
            return 0.0f;
        }
        if (distance >= 1.1f) {
            return 1.0f;
        }
        float t = (distance - 0.35f) / 0.75f;
        return t * t * (3.0f - 2.0f * t);
    }

    float partial(long now, float gamePartial) {
        if (gamePartial >= 0.0f) {
            return FxEase.clamp(gamePartial);
        }
        return FxEase.clamp((float)(now - this.curAt) / 50.0f);
    }

    void gather(long now, float gamePartial, int duration) {
        this.columns = 0;
        if (!this.started || this.stored == 0) {
            return;
        }
        float p = this.partial(now, gamePartial);
        double headX = this.prevX + (this.curX - this.prevX) * (double)p;
        double headY = this.prevY + (this.curY - this.prevY) * (double)p;
        double headZ = this.prevZ + (this.curZ - this.prevZ) * (double)p;
        float headH = this.prevH + (this.curH - this.prevH) * p;
        long headTime = this.prevAt + (long)((float)(this.curAt - this.prevAt) * p);
        this.column(headX, headY, headZ, headH, 0.0f, headTime);
        for (int n = 0; n < this.stored && this.columns < 192; ++n) {
            int i = Math.floorMod(this.newest - n, 512);
            if (this.ht[i] >= headTime) continue;
            float k = (float)(headTime - this.ht[i]) / (float)duration;
            if (k >= 1.0f) {
                int last = this.columns - 1;
                float span = k - this.ck[last];
                double f = span <= 0.0f ? 0.0 : (double)((1.0f - this.ck[last]) / span);
                this.column(this.cx[last] + (this.hx[i] - this.cx[last]) * f, this.cy[last] + (this.hy[i] - this.cy[last]) * f, this.cz[last] + (this.hz[i] - this.cz[last]) * f, this.ch[last] + (this.hh[i] - this.ch[last]) * (float)f, 1.0f, this.ct[last] + (long)((double)(this.ht[i] - this.ct[last]) * f));
                return;
            }
            this.column(this.hx[i], this.hy[i], this.hz[i], this.hh[i], k, this.ht[i]);
        }
    }

    private void column(double x, double y, double z, float height, float k, long time) {
        this.cx[this.columns] = x;
        this.cy[this.columns] = y;
        this.cz[this.columns] = z;
        this.ch[this.columns] = height;
        this.ck[this.columns] = k;
        this.ct[this.columns] = time;
        ++this.columns;
    }

    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, String height, long now, float gamePartial, boolean halos) {
        boolean full;
        this.gather(now, gamePartial, FxTrail.durationMs(look.length));
        if (this.columns < 2) {
            return;
        }
        boolean bl = full = !FEET.equals(height);
        if (look.is(ORBS) || look.is(STARS)) {
            this.dots(mesh, look, full, now, halos);
        } else if (look.is(PLASMA)) {
            this.plasma(mesh, ribbon, look, full, now, halos);
        } else if (look.is(AURORA)) {
            this.aurora(mesh, look, full, now, halos);
        } else if (look.is(CRYSTALS)) {
            this.crystals(mesh, look, full, now, halos);
        } else if (look.is(SILK)) {
            this.silk(mesh, ribbon, look, full, now, halos);
        } else if (look.is(CUBES)) {
            this.cubes(mesh, look, full, now, halos);
        } else if (look.is(LINE)) {
            this.line(mesh, ribbon, look, full, now, halos);
        } else {
            this.curtain(mesh, look, full, now, halos);
        }
        if (look.sparks) {
            this.sparks(mesh, look, full, now);
        }
    }

    static float top(float body, boolean full, int width) {
        if (full) {
            return Math.max(0.04f, body);
        }
        return Math.min(Math.max(0.04f, body), 0.02f + FxTrail.feetBand(width));
    }

    private void curtain(FxMesh mesh, FxLook look, boolean full, long now, boolean halos) {
        boolean edges = !look.is(SOLID);
        boolean glow = halos && look.glow > 0.0f;
        for (int i = 1; i < this.columns && !mesh.full(); ++i) {
            int a = i - 1;
            float ax = (float)(this.cx[a] - mesh.originX);
            float az = (float)(this.cz[a] - mesh.originZ);
            float bx = (float)(this.cx[i] - mesh.originX);
            float bz = (float)(this.cz[i] - mesh.originZ);
            float aBase = (float)(this.cy[a] - mesh.originY) + 0.02f;
            float bBase = (float)(this.cy[i] - mesh.originY) + 0.02f;
            float aSpan = FxTrail.top(this.ch[a], full, look.size) - 0.02f;
            float bSpan = FxTrail.top(this.ch[i], full, look.size) - 0.02f;
            float aAlpha = look.opacity * FxTrail.fade(this.ck[a]) * FxTrail.near((float)Math.sqrt(ax * ax + az * az));
            float bAlpha = look.opacity * FxTrail.fade(this.ck[i]) * FxTrail.near((float)Math.sqrt(bx * bx + bz * bz));
            if (aAlpha <= 0.0f && bAlpha <= 0.0f) continue;
            int aLow = look.pick(this.ck[a], now);
            int aHigh = look.pick(Math.min(1.0f, this.ck[a] + 0.4f), now);
            int bLow = look.pick(this.ck[i], now);
            int bHigh = look.pick(Math.min(1.0f, this.ck[i] + 0.4f), now);
            float[] rows = edges ? EDGE_ROWS : FLAT_ROWS;
            for (int r = 1; r < rows.length; ++r) {
                float low = rows[r - 1];
                float high = rows[r];
                float lowShare = edges ? FxTrail.edge(low) : 1.0f;
                float highShare = edges ? FxTrail.edge(high) : 1.0f;
                mesh.wall(ax, az, aBase + aSpan * low, aBase + aSpan * high, FxColor.lerp(aLow, aHigh, low), aAlpha * lowShare, FxColor.lerp(aLow, aHigh, high), aAlpha * highShare, bx, bz, bBase + bSpan * low, bBase + bSpan * high, FxColor.lerp(bLow, bHigh, low), bAlpha * lowShare, FxColor.lerp(bLow, bHigh, high), bAlpha * highShare);
            }
            if (edges) {
                FxTrail.band(mesh, ax, az, aBase, aBase + 0.025f, aLow, aAlpha, aAlpha, bx, bz, bBase, bBase + 0.025f, bLow, bAlpha, bAlpha);
                FxTrail.band(mesh, ax, az, aBase + aSpan - 0.025f, aBase + aSpan, aHigh, aAlpha, aAlpha, bx, bz, bBase + bSpan - 0.025f, bBase + bSpan, bHigh, bAlpha, bAlpha);
            }
            if (!glow) continue;
            float aGlow = aAlpha * look.glow * 0.5f;
            float bGlow = bAlpha * look.glow * 0.5f;
            FxTrail.band(mesh, ax, az, aBase + aSpan, aBase + aSpan + 0.14f, aHigh, aGlow, 0.0f, bx, bz, bBase + bSpan, bBase + bSpan + 0.14f, bHigh, bGlow, 0.0f);
            if (!edges) continue;
            FxTrail.band(mesh, ax, az, aBase + 0.025f, aBase + 0.025f + 0.14f, aLow, aGlow, 0.0f, bx, bz, bBase + 0.025f, bBase + 0.025f + 0.14f, bLow, bGlow, 0.0f);
            FxTrail.band(mesh, ax, az, aBase + aSpan - 0.025f - 0.14f, aBase + aSpan - 0.025f, aHigh, 0.0f, aGlow, bx, bz, bBase + bSpan - 0.025f - 0.14f, bBase + bSpan - 0.025f, bHigh, 0.0f, bGlow);
        }
    }

    private static void band(FxMesh mesh, float ax, float az, float ay0, float ay1, int aColor, float aa0, float aa1, float bx, float bz, float by0, float by1, int bColor, float ba0, float ba1) {
        mesh.wall(ax, az, ay0, ay1, aColor, aa0, aColor, aa1, bx, bz, by0, by1, bColor, ba0, bColor, ba1);
    }

    private float lift(int i, boolean full) {
        return full ? this.ch[i] * 0.5f : 0.08f;
    }

    private void line(FxMesh mesh, FxRibbon ribbon, FxLook look, boolean full, long now, boolean halos) {
        float core = FxTrail.halfWidth(look.size) * 0.35f;
        ribbon.begin();
        for (int i = 0; i < this.columns && !ribbon.full(); ++i) {
            float k = this.ck[i];
            float left = 1.0f - k;
            ribbon.add(mesh, this.cx[i], this.cy[i] + (double)this.lift(i, full), this.cz[i], core * (float)Math.pow(left, 0.6), look.pick(k, now), look.opacity * left * left);
        }
        if (halos && look.glow > 0.0f) {
            ribbon.flush(mesh, 6.0f, look.glow * 0.45f, false);
        }
        ribbon.flush(mesh, 1.0f, 1.0f, false);
    }

    private void dots(FxMesh mesh, FxLook look, boolean full, long now, boolean halos) {
        double spacing = 1.0 / (0.6 + (double)look.count * 0.45);
        boolean stars = look.is(STARS);
        float half = FxTrail.halfWidth(look.size) * (stars ? 2.4f : 1.8f);
        double carried = 0.0;
        for (int i = 1; i < this.columns && !mesh.full(); ++i) {
            double at;
            int a = i - 1;
            double dx = this.cx[i] - this.cx[a];
            double dy = this.cy[i] + (double)this.lift(i, full) - this.cy[a] - (double)this.lift(a, full);
            double dz = this.cz[i] - this.cz[a];
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            for (at = spacing - carried; at <= length; at += spacing) {
                double f = length <= 0.0 ? 0.0 : at / length;
                float k = this.ck[a] + (this.ck[i] - this.ck[a]) * (float)f;
                long time = this.ct[a] + (long)((double)(this.ct[i] - this.ct[a]) * f);
                double sx = this.cx[a] + dx * f;
                double sy = this.cy[a] + (double)this.lift(a, full) + dy * f;
                double sz = this.cz[a] + dz * f;
                int color = look.pick(k, now);
                float r = FxColor.red(color);
                float g = FxColor.green(color);
                float b = FxColor.blue(color);
                float left = 1.0f - k;
                float alpha = look.opacity * left * left;
                float scale = half * (0.4f + 0.6f * left);
                if (halos && look.glow > 0.0f) {
                    mesh.sprite(sx, sy, sz, scale * 2.4f, 0.0f, 0, r, g, b, alpha * look.glow * 0.4f);
                }
                float turn = stars ? (float)((double)(time % 100000L) * 0.004) : 0.0f;
                mesh.sprite(sx, sy, sz, scale, turn, stars ? 2 : 0, r, g, b, alpha);
            }
            carried = length - (at - spacing);
        }
    }

    private void measure() {
        this.along[0] = 0.0f;
        for (int i = 1; i < this.columns; ++i) {
            double dx = this.cx[i] - this.cx[i - 1];
            double dy = this.cy[i] - this.cy[i - 1];
            double dz = this.cz[i] - this.cz[i - 1];
            this.along[i] = this.along[i - 1] + (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }

    private double sideX(int i) {
        double dz;
        int a = Math.max(0, i - 1);
        int b = Math.min(this.columns - 1, i + 1);
        double dx = this.cx[b] - this.cx[a];
        double flat = Math.sqrt(dx * dx + (dz = this.cz[b] - this.cz[a]) * dz);
        return flat < 1.0E-6 ? 1.0 : -dz / flat;
    }

    private double sideZ(int i) {
        double dz;
        int a = Math.max(0, i - 1);
        int b = Math.min(this.columns - 1, i + 1);
        double dx = this.cx[b] - this.cx[a];
        double flat = Math.sqrt(dx * dx + (dz = this.cz[b] - this.cz[a]) * dz);
        return flat < 1.0E-6 ? 0.0 : dx / flat;
    }

    private void plasma(FxMesh mesh, FxRibbon ribbon, FxLook look, boolean full, long now, boolean halos) {
        this.measure();
        float base = FxTrail.halfWidth(look.size);
        double swirl = (double)now * 0.012;
        for (int strand = 0; strand < 2 && !mesh.full(); ++strand) {
            ribbon.begin();
            for (int i = 0; i < this.columns && !ribbon.full(); ++i) {
                float k = this.ck[i];
                float left = 1.0f - k;
                double phase = (double)this.along[i] * 7.0 - swirl + (double)strand * Math.PI;
                float amp = base * 1.4f * (0.4f + 0.6f * left);
                double side = Math.cos(phase) * (double)amp;
                double up = Math.sin(phase) * (double)amp;
                float flicker = 0.75f + 0.25f * (float)Math.sin((double)now * 0.045 + (double)i * 1.7 + (double)strand * 2.0);
                int color = look.pick(strand == 0 ? k : 1.0f - k, now);
                ribbon.add(mesh, this.cx[i] + this.sideX(i) * side, this.cy[i] + (double)this.lift(i, full) + up, this.cz[i] + this.sideZ(i) * side, base * 0.35f * (0.5f + 0.5f * left), color, look.opacity * left * flicker);
            }
            if (halos && look.glow > 0.0f) {
                ribbon.flush(mesh, 5.0f, look.glow * 0.4f, false);
            }
            ribbon.flush(mesh, 1.0f, 1.0f, false);
        }
        ribbon.begin();
        for (int i = 0; i < this.columns && !ribbon.full(); ++i) {
            float k = this.ck[i];
            float left = 1.0f - k;
            ribbon.add(mesh, this.cx[i], this.cy[i] + (double)this.lift(i, full), this.cz[i], base * 0.2f * left, FxColor.hot(look.pick(k, now), 0.7f), look.opacity * left * left);
        }
        if (halos && look.glow > 0.0f) {
            ribbon.flush(mesh, 8.0f, look.glow * 0.3f, false);
        }
        ribbon.flush(mesh, 1.0f, 1.0f, false);
    }

    private void aurora(FxMesh mesh, FxLook look, boolean full, long now, boolean halos) {
        this.measure();
        double time = (double)now * 0.001;
        boolean glow = halos && look.glow > 0.0f;
        for (int i = 1; i < this.columns && !mesh.full(); ++i) {
            int a = i - 1;
            float ax = (float)(this.cx[a] - mesh.originX);
            float az = (float)(this.cz[a] - mesh.originZ);
            float bx = (float)(this.cx[i] - mesh.originX);
            float bz = (float)(this.cz[i] - mesh.originZ);
            float aBase = (float)(this.cy[a] - mesh.originY) + 0.02f;
            float bBase = (float)(this.cy[i] - mesh.originY) + 0.02f;
            float aSpan = (FxTrail.top(this.ch[a], full, look.size) - 0.02f) * FxTrail.auroraHeight(this.along[a], time);
            float bSpan = (FxTrail.top(this.ch[i], full, look.size) - 0.02f) * FxTrail.auroraHeight(this.along[i], time);
            float aAlpha = look.opacity * FxTrail.fade(this.ck[a]) * FxTrail.near((float)Math.sqrt(ax * ax + az * az)) * FxTrail.auroraRay(this.along[a], time);
            float bAlpha = look.opacity * FxTrail.fade(this.ck[i]) * FxTrail.near((float)Math.sqrt(bx * bx + bz * bz)) * FxTrail.auroraRay(this.along[i], time);
            if (aAlpha <= 0.0f && bAlpha <= 0.0f) continue;
            int aLow = look.pick(this.ck[a], now);
            int aHigh = look.pick(Math.min(1.0f, this.ck[a] + 0.5f), now);
            int bLow = look.pick(this.ck[i], now);
            int bHigh = look.pick(Math.min(1.0f, this.ck[i] + 0.5f), now);
            for (int r = 1; r < AURORA_ROWS.length; ++r) {
                float low = AURORA_ROWS[r - 1];
                float high = AURORA_ROWS[r];
                mesh.wall(ax, az, aBase + aSpan * low, aBase + aSpan * high, FxColor.lerp(aLow, aHigh, low), aAlpha * AURORA_ALPHA[r - 1], FxColor.lerp(aLow, aHigh, high), aAlpha * AURORA_ALPHA[r], bx, bz, bBase + bSpan * low, bBase + bSpan * high, FxColor.lerp(bLow, bHigh, low), bAlpha * AURORA_ALPHA[r - 1], FxColor.lerp(bLow, bHigh, high), bAlpha * AURORA_ALPHA[r]);
            }
            if (!glow) continue;
            float aGlow = aAlpha * look.glow * 0.5f;
            float bGlow = bAlpha * look.glow * 0.5f;
            float aEdge = aBase + aSpan * AURORA_ROWS[1];
            float bEdge = bBase + bSpan * AURORA_ROWS[1];
            FxTrail.band(mesh, ax, az, aEdge, aEdge + 0.14f, FxColor.hot(aLow, 0.4f), aGlow, 0.0f, bx, bz, bEdge, bEdge + 0.14f, FxColor.hot(bLow, 0.4f), bGlow, 0.0f);
        }
    }

    static float auroraHeight(float along, double time) {
        return 0.75f + 0.3f * (float)Math.sin((double)along * 2.3 + time * 1.7);
    }

    static float auroraRay(float along, double time) {
        float wave = 0.5f + 0.5f * (float)Math.sin((double)along * 6.0 - time * 2.6);
        return 0.4f + 0.6f * wave * wave;
    }

    private void crystals(FxMesh mesh, FxLook look, boolean full, long now, boolean halos) {
        double spacing = 1.0 / (0.4 + (double)look.count * 0.3);
        float half = FxTrail.halfWidth(look.size) * 3.4f;
        double carried = 0.0;
        for (int i = 1; i < this.columns && !mesh.full(); ++i) {
            double at;
            int a = i - 1;
            double dx = this.cx[i] - this.cx[a];
            double dy = this.cy[i] + (double)this.lift(i, full) - this.cy[a] - (double)this.lift(a, full);
            double dz = this.cz[i] - this.cz[a];
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            for (at = spacing - carried; at <= length; at += spacing) {
                double f = length <= 0.0 ? 0.0 : at / length;
                float k = this.ck[a] + (this.ck[i] - this.ck[a]) * (float)f;
                long time = this.ct[a] + (long)((double)(this.ct[i] - this.ct[a]) * f);
                int seed = FxTrail.hash(time);
                float vary = 0.7f + (float)(seed & 0xFF) / 255.0f * 0.6f;
                float rise = ((float)(seed >>> 24 & 0xFF) / 255.0f - 0.4f) * (full ? 0.5f : 0.08f);
                double sx = this.cx[a] + dx * f;
                double sy = this.cy[a] + (double)this.lift(a, full) + dy * f + (double)rise;
                double sz = this.cz[a] + dz * f;
                float left = 1.0f - k;
                float grow = FxEase.outBack(FxEase.clamp(k * 8.0f));
                float scale = half * vary * grow * (0.35f + 0.65f * left);
                float shine = 0.7f + 0.3f * (float)Math.sin((double)now * 0.008 + (double)(seed >>> 8 & 0xFF) * 0.1);
                float turn = 0.7853982f + ((float)(seed >>> 16 & 0xFF) / 255.0f - 0.5f) * 0.5f + k * 1.5f;
                int color = look.pick(k, now);
                float r = FxColor.red(color);
                float g = FxColor.green(color);
                float b = FxColor.blue(color);
                float alpha = look.opacity * left * shine;
                if (!(scale > 0.002f)) continue;
                if (halos && look.glow > 0.0f) {
                    mesh.sprite(sx, sy, sz, scale * 2.2f, 0.0f, 0, r, g, b, alpha * look.glow * 0.4f);
                }
                mesh.sprite(sx, sy, sz, scale, turn, 6, r, g, b, alpha);
                int hot = FxColor.hot(color, 0.7f);
                mesh.sprite(sx, sy, sz, scale * 0.45f, turn, 6, FxColor.red(hot), FxColor.green(hot), FxColor.blue(hot), alpha);
            }
            carried = length - (at - spacing);
        }
    }

    private void cubes(FxMesh mesh, FxLook look, boolean full, long now, boolean halos) {
        double spacing = 1.0 / (0.6 + (double)look.count * 0.35);
        float base = FxTrail.halfWidth(look.size) * 4.2f;
        double carried = 0.0;
        for (int i = 1; i < this.columns && !mesh.full(); ++i) {
            double at;
            int a = i - 1;
            double dx = this.cx[i] - this.cx[a];
            double dy = this.cy[i] - this.cy[a];
            double dz = this.cz[i] - this.cz[a];
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            for (at = spacing - carried; at <= length && !mesh.full(); at += spacing) {
                double f = length <= 0.0 ? 0.0 : at / length;
                float k = this.ck[a] + (this.ck[i] - this.ck[a]) * (float)f;
                long time = this.ct[a] + (long)((double)(this.ct[i] - this.ct[a]) * f);
                int seed = FxTrail.hash(time);
                float left = 1.0f - k;
                float vary = 0.55f + (float)(seed & 0xFF) / 255.0f * 0.9f;
                float half = base * vary * FxEase.outBack(FxEase.clamp(k * 6.0f)) * (0.3f + 0.7f * left);
                float spreadX = ((float)(seed >>> 8 & 0xFF) / 255.0f - 0.5f) * 0.7f;
                float spreadZ = ((float)(seed >>> 16 & 0xFF) / 255.0f - 0.5f) * 0.7f;
                float span = full ? FxTrail.top(this.ch[a], true, look.size) * 0.8f : 0.2f;
                float rise = (float)(seed >>> 24 & 0xFF) / 255.0f * span + half + k * 0.45f;
                double sx = this.cx[a] + dx * f + (double)spreadX;
                double sy = this.cy[a] + dy * f + (double)0.02f + (double)rise;
                double sz = this.cz[a] + dz * f + (double)spreadZ;
                if (!(half > 0.004f)) continue;
                int color = look.pick(k, now);
                float spin = k * 2.4f + (float)(seed >>> 4 & 0xFF) * 0.0245f;
                this.cube(mesh, look, sx, sy, sz, half, spin, spin * 0.7f + (float)(seed >>> 12 & 0xFF) * 0.0123f, color, look.opacity * left, halos);
            }
            carried = length - (at - spacing);
        }
    }

    private void cube(FxMesh mesh, FxLook look, double x, double y, double z, float half, float yaw, float tilt, int color, float alpha, boolean halos) {
        float cosYaw = (float)Math.cos(yaw);
        float sinYaw = (float)Math.sin(yaw);
        float cosTilt = (float)Math.cos(tilt);
        float sinTilt = (float)Math.sin(tilt);
        float ox = (float)(x - mesh.originX);
        float oy = (float)(y - mesh.originY);
        float oz = (float)(z - mesh.originZ);
        for (int c = 0; c < 8; ++c) {
            float lx = (c & 1) == 0 ? -half : half;
            float ly = (c & 2) == 0 ? -half : half;
            float lz = (c & 4) == 0 ? -half : half;
            float ry = ly * cosTilt - lz * sinTilt;
            float rz = ly * sinTilt + lz * cosTilt;
            this.corners[c * 3] = ox + lx * cosYaw + rz * sinYaw;
            this.corners[c * 3 + 1] = oy + ry;
            this.corners[c * 3 + 2] = oz - lx * sinYaw + rz * cosYaw;
        }
        float r = FxColor.red(color);
        float g = FxColor.green(color);
        float b = FxColor.blue(color);
        if (halos && look.glow > 0.0f) {
            mesh.sprite(x, y, z, half * 3.0f, 0.0f, 0, r, g, b, alpha * look.glow * 0.3f);
        }
        float face = alpha * 0.12f;
        for (int f = 0; f < CUBE_FACES.length; f += 4) {
            int p0 = CUBE_FACES[f] * 3;
            int p1 = CUBE_FACES[f + 1] * 3;
            int p2 = CUBE_FACES[f + 2] * 3;
            int p3 = CUBE_FACES[f + 3] * 3;
            mesh.patch(this.corners[p0], this.corners[p0 + 1], this.corners[p0 + 2], color, face, this.corners[p1], this.corners[p1 + 1], this.corners[p1 + 2], color, face, this.corners[p2], this.corners[p2 + 1], this.corners[p2 + 2], color, face, this.corners[p3], this.corners[p3 + 1], this.corners[p3 + 2], color, face);
        }
        int hot = FxColor.hot(color, 0.5f);
        float hr = FxColor.red(hot);
        float hg = FxColor.green(hot);
        float hb = FxColor.blue(hot);
        float edge = Math.max(0.006f, half * 0.09f);
        for (int e = 0; e < CUBE_EDGES.length; e += 2) {
            int p0 = CUBE_EDGES[e] * 3;
            int p1 = CUBE_EDGES[e + 1] * 3;
            FxRibbon.line(mesh, this.corners[p0], this.corners[p0 + 1], this.corners[p0 + 2], this.corners[p1], this.corners[p1 + 1], this.corners[p1 + 2], edge, hr, hg, hb, alpha, alpha);
        }
    }

    private void silk(FxMesh mesh, FxRibbon ribbon, FxLook look, boolean full, long now, boolean halos) {
        this.measure();
        float base = FxTrail.halfWidth(look.size) * 1.3f;
        float seconds = (float)FxTrail.durationMs(look.length) / 1000.0f;
        ribbon.begin();
        for (int i = 0; i < this.columns && !ribbon.full(); ++i) {
            float k = this.ck[i];
            float left = 1.0f - k;
            float age = k * seconds;
            double lift = this.lift(i, full);
            double drop = Math.min(Math.max(0.0, lift - 0.04), (double)0.8f * (double)age * (double)age);
            double sway = Math.sin((double)age * 4.0 + (double)this.along[i] * 1.3) * (double)0.09f * (double)Math.min(1.0f, age * 2.0f);
            ribbon.add(mesh, this.cx[i] + this.sideX(i) * sway, this.cy[i] + lift - drop, this.cz[i] + this.sideZ(i) * sway, base * (float)Math.sqrt(left), look.pick(k, now), look.opacity * left);
        }
        if (halos && look.glow > 0.0f) {
            ribbon.flush(mesh, 4.0f, look.glow * 0.4f, false);
        }
        ribbon.flush(mesh, 1.0f, 1.0f, false);
    }

    static int hash(long time) {
        long h = time * -7046029254386353131L;
        h ^= h >>> 29;
        return (int)((h *= -4658895280553007687L) ^ h >>> 32);
    }

    private void sparks(FxMesh mesh, FxLook look, boolean full, long now) {
        int chance = 2 + Math.max(1, Math.min(10, look.count));
        for (int i = 1; i < this.columns - 1 && !mesh.full(); ++i) {
            int seed = FxTrail.hash(this.ct[i]);
            if ((seed & 0xF) >= chance) continue;
            float k = this.ck[i];
            float span = FxTrail.top(this.ch[i], full, look.size) - 0.02f;
            float share = (float)(seed >>> 4 & 0xFF) / 255.0f;
            float sway = ((float)(seed >>> 12 & 0xFF) / 255.0f - 0.5f) * 0.24f;
            float swayZ = ((float)(seed >>> 20 & 0xFF) / 255.0f - 0.5f) * 0.24f;
            float rise = k * (float)FxTrail.durationMs(look.length) / 1000.0f * 0.35f;
            int color = look.pick(k, now);
            float left = 1.0f - k;
            float half = 0.03f + 0.025f * left;
            mesh.sprite(this.cx[i] + (double)sway, this.cy[i] + (double)0.02f + (double)(span * share) + (double)rise, this.cz[i] + (double)swayZ, half, 0.0f, 0, FxColor.red(color), FxColor.green(color), FxColor.blue(color), look.opacity * left);
        }
    }
}


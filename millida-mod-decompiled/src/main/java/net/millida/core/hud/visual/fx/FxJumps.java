/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxBursts;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxGround;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxTiles;

public final class FxJumps {
    public static final String DISCHARGE = "discharge";
    public static final String BLOCKS = "blocks";
    public static final String FILINGS = "filings";
    public static final String RUNES = "runes";
    public static final String TILES = "tiles";
    public static final String STAR = "star";
    public static final String HEX = "hex";
    public static final String PETALS = "petals";
    public static final String SPIRAL = "spiral";
    static final float TAU = (float)Math.PI * 2;
    static final float FLOOR_LIFT = 0.04f;
    static final int BOLT_RINGS = 3;
    static final int BOLT_ARMS = 6;
    static final int BOLT_STEPS = 4;
    static final long RING_DELAY_MS = 70L;
    static final int MIN_FILINGS = 40;
    static final int MAX_FILINGS = 160;
    static final long FILING_WAVE_MS = 260L;
    static final float POLE_SHARE = 0.18f;
    static final int RUNES_ON_RING = 8;
    static final long RUNE_STAGGER_MS = 35L;
    static final float RUNE_RING = 0.8f;
    static final float RUNE_SIZE = 0.09f;
    static final float STAR_RING = 0.6f;
    static final int STAR_TIPS = 5;
    static final int STAR_WAVES = 3;
    static final float STAR_INNER = 0.45f;
    static final float TURN_PER_SECOND = (float)Math.toRadians(120.0);
    static final int HEX_WAVES = 4;
    static final long HEX_DELAY_MS = 60L;
    static final int PETAL_COUNT = 6;
    static final int SPIRAL_ARMS = 3;
    static final int SPIRAL_DOTS = 9;
    static final float TILE_REACH_PER_SIZE = 0.45f;
    static final float[][] GLYPHS = new float[][]{{0.0f, -1.0f, 0.0f, 1.0f, 0.0f, 0.2f, 0.7f, 0.7f, 0.0f, -0.3f, 0.7f, 0.2f}, {-0.5f, -1.0f, -0.5f, 1.0f, -0.5f, 1.0f, 0.5f, 0.4f, 0.5f, 0.4f, 0.5f, -1.0f}, {-0.3f, -1.0f, -0.3f, 1.0f, -0.3f, 0.5f, 0.4f, 0.0f, 0.4f, 0.0f, -0.3f, -0.5f}, {0.0f, -1.0f, 0.0f, 1.0f, 0.0f, 1.0f, 0.6f, 0.5f, 0.0f, 0.4f, 0.6f, -0.1f}, {-0.4f, -1.0f, -0.4f, 1.0f, -0.4f, 1.0f, 0.4f, 0.5f, 0.4f, 0.5f, -0.4f, 0.0f, -0.4f, 0.0f, 0.4f, -1.0f}, {0.4f, 1.0f, -0.4f, 0.0f, -0.4f, 0.0f, 0.4f, -1.0f}, {0.0f, -1.0f, 0.0f, 1.0f, 0.0f, 0.3f, -0.6f, 1.0f, 0.0f, 0.3f, 0.6f, 1.0f}, {0.0f, 1.0f, -0.5f, 0.3f, -0.5f, 0.3f, 0.0f, -0.3f, 0.0f, -0.3f, 0.5f, 0.3f, 0.5f, 0.3f, 0.0f, 1.0f, 0.0f, -0.3f, -0.6f, -1.0f, 0.0f, -0.3f, 0.6f, -1.0f}};
    private final FxPool.Spec spec = new FxPool.Spec();
    private final FxTiles tiles = new FxTiles();
    private final Random random;

    public FxJumps(Random random) {
        this.random = random;
    }

    public static boolean owns(FxLook look) {
        return look.is(DISCHARGE) || look.is(BLOCKS) || look.is(FILINGS) || look.is(RUNES) || look.is(TILES) || look.is(STAR) || look.is(HEX) || look.is(PETALS) || look.is(SPIRAL);
    }

    public void spawn(FxPool pool, int limit, FxLook look, double x, double y, double z, int sparkles, long now) {
        float radius = FxBursts.circleRadius(look.size);
        int life = FxBursts.circleLifeMs(look.life);
        float spin = this.random.nextFloat() * ((float)Math.PI * 2);
        double floor = y + (double)0.04f;
        if (look.is(DISCHARGE)) {
            this.discharge(pool, limit, look, x, floor, z, radius, life, spin, now);
        } else if (look.is(BLOCKS)) {
            this.blocks(pool, limit, look, x, y, z, radius, life, sparkles, now);
        } else if (look.is(TILES)) {
            this.tiles.wave(pool, limit, look, x, y, z, 1.5f + (float)look.size * 0.45f, life, true, now);
            this.glowFloor(pool, limit, look, x, floor, z, radius, life, now);
        } else if (look.is(STAR)) {
            this.star(pool, limit, look, x, floor, z, radius, life, spin, now);
        } else if (look.is(HEX)) {
            this.hex(pool, limit, look, x, floor, z, radius, life, spin, now);
        } else if (look.is(PETALS)) {
            this.petals(pool, limit, look, x, floor, z, radius, life, spin, now);
        } else if (look.is(SPIRAL)) {
            this.spiral(pool, limit, look, x, floor, z, radius, life, spin, now);
        } else if (look.is(FILINGS)) {
            this.filings(pool, limit, look, x, floor, z, radius, life, sparkles, spin, now);
        } else {
            this.runes(pool, limit, look, x, floor, z, radius, life, spin, now);
        }
    }

    private void glowFloor(FxPool pool, int limit, FxLook look, double x, double floor, double z, float radius, int life, long now) {
        if (look.glow <= 0.0f) {
            return;
        }
        this.spec.reset(1, 0, now, life * 2 / 3).at(x, floor - 0.01, z).size(radius * 0.3f, radius * 1.1f).colors(look.pick(0.0f, now), look.pick(1.0f, now));
        this.spec.alpha = 0.3f * look.glow;
        this.spec.fadeFrom = 0.1f;
        pool.spawn(this.spec, limit);
    }

    private boolean stroke(FxPool pool, int limit, FxLook look, double ax, double ay, double az, double bx, double by, double bz, float width, int color, long born, int life, int flags) {
        this.spec.reset(3, 5, born, life).at(ax, ay, az).velocity((float)(bx - ax), (float)(by - ay), (float)(bz - az)).size(width, width * 0.7f).colors(FxColor.hot(color, 0.35f), color);
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.35f;
        this.spec.flags = flags;
        return pool.spawn(this.spec, limit);
    }

    private void discharge(FxPool pool, int limit, FxLook look, double x, double floor, double z, float radius, int life, float spin, long now) {
        int flash = 200 + life / 4;
        float width = 0.018f + (float)look.size * 0.002f;
        for (int r = 0; r < 3; ++r) {
            float reach = radius * (0.45f + 0.275f * (float)r);
            int steps = 18 + r * 6;
            long born = now + (long)r * 70L;
            double lastX = 0.0;
            double lastZ = 0.0;
            double firstX = 0.0;
            double firstZ = 0.0;
            for (int s = 0; s <= steps; ++s) {
                double pz;
                double px;
                if (s == steps) {
                    px = firstX;
                    pz = firstZ;
                } else {
                    float angle = spin + (float)Math.PI * 2 * (float)s / (float)steps;
                    float jitter = 1.0f + (this.random.nextFloat() - 0.5f) * 0.22f;
                    px = x + Math.cos(angle) * (double)reach * (double)jitter;
                    pz = z + Math.sin(angle) * (double)reach * (double)jitter;
                }
                if (s == 0) {
                    firstX = px;
                    firstZ = pz;
                } else {
                    int color = look.pick((float)s / (float)steps, now);
                    this.stroke(pool, limit, look, lastX, floor, lastZ, px, floor, pz, width, color, born, flash, 4);
                }
                lastX = px;
                lastZ = pz;
            }
        }
        for (int arm = 0; arm < 6; ++arm) {
            float angle = spin + (float)Math.PI * 2 * (float)arm / 6.0f + (this.random.nextFloat() - 0.5f) * 0.4f;
            double lastX = x;
            double lastZ = z;
            for (int s = 1; s <= 4; ++s) {
                float share = (float)s / 4.0f;
                float bend = (this.random.nextFloat() - 0.5f) * 0.5f;
                double px = x + Math.cos(angle + bend * (1.0f - share)) * (double)radius * (double)share;
                double pz = z + Math.sin(angle + bend * (1.0f - share)) * (double)radius * (double)share;
                this.stroke(pool, limit, look, lastX, floor + 0.005, lastZ, px, floor + 0.005, pz, width * (1.3f - share), look.pick(share, now), now, flash, 4);
                lastX = px;
                lastZ = pz;
            }
        }
        int color = look.pick(0.0f, now);
        this.spec.reset(0, 0, now, 160).at(x, floor + 0.15, z).size(radius * 0.4f, radius * 0.9f).colors(FxColor.hot(color, 0.7f), color);
        this.spec.fadeFrom = 0.1f;
        pool.spawn(this.spec, limit);
        for (int n = 0; n < 8; ++n) {
            float angle = this.random.nextFloat() * ((float)Math.PI * 2);
            float speed = 2.0f + this.random.nextFloat() * 2.5f;
            int spark = look.pick(this.random.nextFloat(), now);
            this.spec.reset(2, 5, now, 300 + this.random.nextInt(200)).at(x + Math.cos(angle) * (double)radius * 0.5, floor, z + Math.sin(angle) * (double)radius * 0.5).velocity((float)Math.cos(angle) * speed, 2.5f + this.random.nextFloat() * 2.0f, (float)Math.sin(angle) * speed).size(0.025f, 0.015f).colors(FxColor.hot(spark, 0.6f), spark);
            this.spec.drag = 4.0f;
            this.spec.gravity = -9.0f;
            this.spec.glow = look.glow;
            pool.spawn(this.spec, limit);
        }
        this.glowFloor(pool, limit, look, x, floor, z, radius, life, now);
    }

    private void blocks(FxPool pool, int limit, FxLook look, double x, double y, double z, float radius, int life, int sparkles, long now) {
        FxGround.client().request(x, y, z, radius, 3.2f + (float)look.size * 0.15f, Math.max(10, Math.min(28, sparkles / 2)), now);
        this.spec.reset(1, 1, now, life).at(x, y + (double)0.04f, z).size(radius * 0.15f, radius).colors(look.pick(0.0f, now), look.pick(1.0f, now));
        this.spec.alpha = 0.55f;
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.3f;
        pool.spawn(this.spec, limit);
        this.glowFloor(pool, limit, look, x, y + (double)0.04f, z, radius, life, now);
    }

    private void star(FxPool pool, int limit, FxLook look, double x, double floor, double z, float radius, int life, float spin, long now) {
        float width = 0.024f + (float)look.size * 0.0025f;
        int each = Math.max(260, life * 2 / 3);
        int corners = 10;
        for (int w = 0; w < 3; ++w) {
            float share = (float)(w + 1) / 3.0f;
            float reach = radius * (0.35f + 0.75f * FxEase.outCubic(share));
            float turn = spin + TURN_PER_SECOND * (float)w * 60.0f / 1000.0f;
            long born = now + (long)w * 60L;
            for (int k = 0; k < corners; ++k) {
                float a = turn + (float)Math.PI * 2 * (float)k / (float)corners;
                float b = turn + (float)Math.PI * 2 * (float)(k + 1) / (float)corners;
                float ra = k % 2 == 0 ? reach : reach * 0.45f;
                float rb = k % 2 == 0 ? reach * 0.45f : reach;
                this.stroke(pool, limit, look, x + Math.cos(a) * (double)ra, floor + (double)w * 0.002, z + Math.sin(a) * (double)ra, x + Math.cos(b) * (double)rb, floor + (double)w * 0.002, z + Math.sin(b) * (double)rb, width * (1.3f - share * 0.4f), look.pick((float)((k / 2 + w) % 5) / 4.0f, now), born, each, 0);
            }
        }
        this.glowFloor(pool, limit, look, x, floor, z, radius, life, now);
    }

    private void hex(FxPool pool, int limit, FxLook look, double x, double floor, double z, float radius, int life, float spin, long now) {
        float width = 0.02f + (float)look.size * 0.002f;
        int each = Math.max(220, life / 2);
        for (int w = 0; w < 4; ++w) {
            float share = (float)(w + 1) / 4.0f;
            float reach = radius * (0.3f + 0.7f * FxEase.outCubic(share));
            float turn = spin + TURN_PER_SECOND * (float)w * 60.0f / 1000.0f;
            long born = now + (long)w * 60L;
            for (int k = 0; k < 6; ++k) {
                float a = turn + (float)Math.PI * 2 * (float)k / 6.0f;
                float b = turn + (float)Math.PI * 2 * (float)(k + 1) / 6.0f;
                this.stroke(pool, limit, look, x + Math.cos(a) * (double)reach, floor + (double)w * 0.002, z + Math.sin(a) * (double)reach, x + Math.cos(b) * (double)reach, floor + (double)w * 0.002, z + Math.sin(b) * (double)reach, width * (1.3f - share * 0.5f), look.pick((float)((k + w) % 6) / 5.0f, now), born, each, 0);
            }
        }
        this.glowFloor(pool, limit, look, x, floor, z, radius, life, now);
    }

    private void petals(FxPool pool, int limit, FxLook look, double x, double floor, double z, float radius, int life, float spin, long now) {
        int hold = life + 200;
        for (int p = 0; p < 6; ++p) {
            float angle = spin + (float)Math.PI * 2 * (float)p / 6.0f;
            int color = look.pick((float)p / 6.0f, now);
            this.spec.reset(1, 7, now + (long)p * 25L, hold).at(x, floor + (double)p * 0.001, z).size(radius * 0.08f, radius * 0.42f).colors(FxColor.hot(color, 0.3f), color);
            this.spec.glow = look.glow;
            this.spec.angle = angle;
            this.spec.spin = TURN_PER_SECOND;
            this.spec.swirlRadius = radius * 0.45f;
            this.spec.swirlSpeed = TURN_PER_SECOND;
            this.spec.fadeFrom = 0.45f;
            pool.spawn(this.spec, limit);
        }
        this.glowFloor(pool, limit, look, x, floor, z, radius, hold, now);
    }

    private void spiral(FxPool pool, int limit, FxLook look, double x, double floor, double z, float radius, int life, float spin, long now) {
        int hold = life + 200;
        float dot = 0.09f + (float)look.size * 0.012f;
        for (int arm = 0; arm < 3; ++arm) {
            for (int d = 0; d < 9; ++d) {
                float along = (float)d / 8.0f;
                float angle = spin + (float)Math.PI * 2 * (float)arm / 3.0f + along * ((float)Math.PI * 2) * 0.33f;
                int color = look.pick(along, now);
                this.spec.reset(1, 0, now + (long)d * 20L, hold - d * 20).at(x, floor, z).size(dot * 0.4f, dot * (1.4f - along * 0.7f)).colors(FxColor.hot(color, 0.4f), color);
                this.spec.glow = look.glow;
                this.spec.angle = angle;
                this.spec.swirlRadius = radius * (0.35f + 0.65f * along);
                this.spec.swirlSpeed = TURN_PER_SECOND * 1.6f;
                this.spec.fadeFrom = 0.4f;
                pool.spawn(this.spec, limit);
            }
        }
        this.glowFloor(pool, limit, look, x, floor, z, radius, hold, now);
    }

    static float fieldAngle(float px, float pz) {
        float r = (float)Math.sqrt(px * px + pz * pz);
        if (r < 1.0E-4f) {
            return 0.0f;
        }
        float cos = px / r;
        float fx = 3.0f * cos * px / r - 1.0f;
        float fz = 3.0f * cos * pz / r;
        return (float)Math.atan2(fz, fx);
    }

    private void filings(FxPool pool, int limit, FxLook look, double x, double floor, double z, float radius, int life, int sparkles, float spin, long now) {
        int count = Math.max(40, Math.min(160, sparkles * 3));
        float cos = (float)Math.cos(spin);
        float sin = (float)Math.sin(spin);
        float width = 0.022f + (float)look.size * 0.003f;
        int placed = 0;
        for (int tries = 0; placed < count && tries < count * 3; ++tries) {
            float lz;
            float lx = (this.random.nextFloat() * 2.0f - 1.0f) * radius;
            float distance = (float)Math.sqrt(lx * lx + (lz = (this.random.nextFloat() * 2.0f - 1.0f) * radius) * lz);
            if (distance > radius || distance < radius * 0.12f) continue;
            ++placed;
            float field = FxJumps.fieldAngle(lx, lz) + spin;
            float half = 0.07f + this.random.nextFloat() * 0.045f;
            double cx = x + (double)(lx * cos) - (double)(lz * sin);
            double cz = z + (double)(lx * sin) + (double)(lz * cos);
            double hx = Math.cos(field) * (double)half;
            double hz = Math.sin(field) * (double)half;
            float share = distance / radius;
            long born = now + (long)(share * 260.0f);
            this.stroke(pool, limit, look, cx - hx, floor, cz - hz, cx + hx, floor, cz + hz, width, look.pick(share, now), born, Math.max(200, life - (int)(share * 260.0f)), 1);
        }
        for (int pole = -1; pole <= 1; pole += 2) {
            double px = x + (double)(cos * radius * 0.18f * (float)pole);
            double pz = z + (double)(sin * radius * 0.18f * (float)pole);
            int color = pole < 0 ? look.pick(0.0f, now) : look.pick(1.0f, now);
            this.spec.reset(0, 0, now, life).at(px, floor + 0.06, pz).size(0.18f, 0.08f).colors(FxColor.hot(color, 0.5f), color);
            this.spec.glow = look.glow;
            this.spec.fadeFrom = 0.4f;
            pool.spawn(this.spec, limit);
        }
        this.glowFloor(pool, limit, look, x, floor, z, radius, life, now);
    }

    private void runes(FxPool pool, int limit, FxLook look, double x, double floor, double z, float radius, int life, float spin, long now) {
        int hold = life + 250;
        this.spec.reset(1, 1, now, hold).at(x, floor, z).size(radius * 0.6f, radius).colors(look.pick(0.0f, now), look.pick(1.0f, now));
        this.spec.glow = look.glow;
        this.spec.angle = spin;
        this.spec.spin = 0.8f;
        this.spec.fadeFrom = 0.55f;
        pool.spawn(this.spec, limit);
        this.spec.reset(1, 1, now + 60L, hold - 60).at(x, floor + 0.003, z).size(radius * 0.4f, radius * 0.62f).colors(look.pick(1.0f, now), look.pick(0.0f, now));
        this.spec.alpha = 0.8f;
        this.spec.glow = look.glow;
        this.spec.angle = -spin;
        this.spec.spin = -1.2f;
        this.spec.fadeFrom = 0.55f;
        pool.spawn(this.spec, limit);
        float width = 0.014f + (float)look.size * 0.0015f;
        float star = radius * 0.6f;
        for (int k = 0; k < 6; ++k) {
            float offset = k < 3 ? 0.0f : 1.0471976f;
            float a = spin + offset + (float)Math.PI * 2 * (float)(k % 3) / 3.0f;
            float b = spin + offset + (float)Math.PI * 2 * (float)(k % 3 + 1) / 3.0f;
            this.stroke(pool, limit, look, x + Math.cos(a) * (double)star, floor + 0.006, z + Math.sin(a) * (double)star, x + Math.cos(b) * (double)star, floor + 0.006, z + Math.sin(b) * (double)star, width, look.pick((float)k / 6.0f, now), now + 80L, hold - 80, 0);
        }
        float ring = radius * 0.8f;
        float glyph = radius * 0.09f;
        for (int n = 0; n < 8; ++n) {
            float angle = spin + (float)Math.PI * 2 * (float)n / 8.0f;
            float rx = (float)Math.cos(angle);
            float rz = (float)Math.sin(angle);
            float tx = -rz;
            float tz = rx;
            float[] strokes = GLYPHS[this.random.nextInt(GLYPHS.length)];
            int color = look.pick((float)n / 8.0f, now);
            long born = now + (long)n * 35L;
            int s = 0;
            while (s + 3 < strokes.length) {
                double ax = x + (double)(rx * (ring + strokes[s + 1] * glyph)) + (double)(tx * strokes[s] * glyph);
                double az = z + (double)(rz * (ring + strokes[s + 1] * glyph)) + (double)(tz * strokes[s] * glyph);
                double bx = x + (double)(rx * (ring + strokes[s + 3] * glyph)) + (double)(tx * strokes[s + 2] * glyph);
                double bz = z + (double)(rz * (ring + strokes[s + 3] * glyph)) + (double)(tz * strokes[s + 2] * glyph);
                this.stroke(pool, limit, look, ax, floor + 0.008, az, bx, floor + 0.008, bz, width * 0.8f, color, born, hold - (int)((long)n * 35L), 1);
                s += 4;
            }
        }
        this.glowFloor(pool, limit, look, x, floor, z, radius, hold, now);
    }
}


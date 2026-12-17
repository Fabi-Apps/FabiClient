/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxGround;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxTiles;

public final class FxImpacts {
    public static final String IMPACT = "impact";
    public static final String GLASS = "glass";
    public static final String NEON = "neon";
    public static final String STAR_RING = "starRing";
    public static final String MACE_OFF = "off";
    public static final String MACE_WAVE = "wave";
    public static final String MACE_FULL = "full";
    static final float TAU = (float)Math.PI * 2;
    static final double SMASH_FALL = 1.5;
    static final long SMASH_WINDOW_MS = 700L;
    static final long FALL_MEMORY_MS = 250L;
    static final int CRACKS = 7;
    static final int CRACK_STEPS = 4;
    static final int MAX_STAR_POINTS = 12;
    static final int MIN_STAR_POINTS = 5;
    static final int GLASS_LIFE_MS = 1100;
    static final float GLASS_SPIN = (float)Math.toRadians(100.0);
    static final int MACE_WAVE_MS = 900;
    private final FxPool.Spec spec = new FxPool.Spec();
    private final FxTiles tiles = new FxTiles();
    private final Random random;
    private double fall;
    private long fallAt;
    private double swingFall;
    private long swingAt = Long.MIN_VALUE;

    public FxImpacts(Random random) {
        this.random = random;
    }

    public static boolean owns(FxLook look) {
        return look.is(IMPACT) || look.is(GLASS) || look.is(NEON) || look.is(STAR_RING);
    }

    public void falling(double fallDistance, boolean swing, long now) {
        if (fallDistance > 0.0 || now - this.fallAt > 250L) {
            this.fall = fallDistance;
            this.fallAt = now;
        }
        if (swing) {
            this.swingFall = Math.max(this.fall, fallDistance);
            this.swingAt = now;
        }
    }

    public double smash(long now) {
        if (this.swingAt == Long.MIN_VALUE || now - this.swingAt > 700L || this.swingFall < 1.5) {
            return 0.0;
        }
        return this.swingFall;
    }

    public static boolean maceHeld() {
        Hud hud = HudHooks.hud();
        HudSnapshot game = hud == null ? null : hud.game();
        HudSnapshot.Item held = game == null ? null : game.mainHand;
        return held != null && held.id != null && ("mace".equals(held.id) || held.id.endsWith(".mace"));
    }

    public void reset() {
        this.fall = 0.0;
        this.swingFall = 0.0;
        this.swingAt = Long.MIN_VALUE;
    }

    static float ringRadius(int size) {
        return 0.3f + (float)Math.max(1, size) * 0.07f;
    }

    public void hit(FxPool pool, int limit, FxLook look, double x, double y, double z, float facingX, float facingY, float facingZ, long now) {
        float radius = FxImpacts.ringRadius(look.size);
        int first = look.pick(0.0f, now);
        int second = look.pick(1.0f, now);
        float spin = this.random.nextFloat() * ((float)Math.PI * 2);
        if (look.is(GLASS)) {
            this.glass(pool, limit, look, x, y, z, radius, first, second, spin, now);
        } else if (look.is(NEON)) {
            this.neon(pool, limit, look, x, y, z, radius, first, second, spin, now);
        } else if (look.is(STAR_RING)) {
            this.ring(pool, limit, look, x, y, z, radius, first, second, spin, 420, now);
            this.starRing(pool, limit, look, x, y, z, radius, facingX, facingY, facingZ, spin, now);
        } else {
            this.ring(pool, limit, look, x, y, z, radius, first, second, spin, 380, now);
        }
    }

    private void ring(FxPool pool, int limit, FxLook look, double x, double y, double z, float radius, int first, int second, float spin, int life, long now) {
        this.spec.reset(0, 0, now, 160).at(x, y, z).size(radius * 0.3f, radius * 0.9f).colors(FxColor.hot(first, 0.7f), first);
        this.spec.fadeFrom = 0.1f;
        this.spec.alpha = 0.8f;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 1, now, life).at(x, y, z).size(radius * 0.1f, radius).colors(FxColor.hot(first, 0.4f), second);
        this.spec.glow = look.glow;
        this.spec.angle = spin;
        this.spec.spin = -2.5f;
        this.spec.fadeFrom = 0.3f;
        pool.spawn(this.spec, limit);
    }

    private void glass(FxPool pool, int limit, FxLook look, double x, double y, double z, float radius, int first, int second, float spin, long now) {
        int life = 1100;
        int pale = FxColor.hot(first, 0.55f);
        this.spec.reset(0, 4, now, life).at(x, y, z).size(radius * 0.1f, radius * 1.6f).colors(pale, FxColor.hot(second, 0.4f));
        this.spec.alpha = 0.6f;
        this.spec.glow = look.glow * 0.5f;
        this.spec.angle = spin;
        this.spec.spin = GLASS_SPIN;
        this.spec.fadeFrom = 0.7f;
        this.spec.flags = 8;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 1, now, life).at(x, y, z).size(radius * 0.1f, radius * 1.55f).colors(-1, pale);
        this.spec.alpha = 0.45f;
        this.spec.angle = spin;
        this.spec.spin = GLASS_SPIN;
        this.spec.fadeFrom = 0.7f;
        this.spec.flags = 8;
        pool.spawn(this.spec, limit);
        int shards = 6 + look.size / 2;
        long pop = now + (long)life * 3L / 4L;
        for (int n = 0; n < shards; ++n) {
            float u = this.random.nextFloat() * 2.0f - 1.0f;
            float angle = this.random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float speed = 1.6f + this.random.nextFloat() * 1.4f;
            float dx = flat * (float)Math.cos(angle);
            float dz = flat * (float)Math.sin(angle);
            this.spec.reset(0, 6, pop, 380 + this.random.nextInt(200)).at(x + (double)(dx * radius), y + (double)(u * radius), z + (double)(dz * radius)).velocity(dx * speed, u * speed + 0.6f, dz * speed).size(0.05f, 0.015f).colors(-1, pale);
            this.spec.drag = 3.0f;
            this.spec.gravity = -6.0f;
            this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = (this.random.nextFloat() - 0.5f) * 16.0f;
            this.spec.glow = look.glow * 0.4f;
            this.spec.fadeFrom = 0.4f;
            pool.spawn(this.spec, limit);
        }
    }

    private void neon(FxPool pool, int limit, FxLook look, double x, double y, double z, float radius, int first, int second, float spin, long now) {
        this.spec.reset(0, 1, now, 460).at(x, y, z).size(radius * 0.2f, radius * 1.15f).colors(first, second);
        this.spec.alpha = 0.55f;
        this.spec.glow = Math.max(0.5f, look.glow);
        this.spec.angle = spin;
        this.spec.fadeFrom = 0.4f;
        this.spec.flags = 4;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 1, now, 460).at(x, y, z).size(radius * 0.18f, radius).colors(FxColor.hot(first, 0.75f), FxColor.hot(second, 0.5f));
        this.spec.angle = spin;
        this.spec.fadeFrom = 0.4f;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 1, now + 80L, 400).at(x, y, z).size(radius * 0.1f, radius * 0.7f).colors(second, first);
        this.spec.glow = look.glow;
        this.spec.angle = -spin;
        this.spec.fadeFrom = 0.35f;
        pool.spawn(this.spec, limit);
    }

    private void starRing(FxPool pool, int limit, FxLook look, double x, double y, double z, float radius, float facingX, float facingY, float facingZ, float spin, long now) {
        float length = (float)Math.sqrt(facingX * facingX + facingY * facingY + facingZ * facingZ);
        float nx = length < 1.0E-4f ? 0.0f : facingX / length;
        float ny = length < 1.0E-4f ? 0.0f : facingY / length;
        float nz = length < 1.0E-4f ? 1.0f : facingZ / length;
        float ax = Math.abs(ny) < 0.9f ? 0.0f : 1.0f;
        float ay = Math.abs(ny) < 0.9f ? 1.0f : 0.0f;
        float ux = ay * nz;
        float uy = -ax * nz;
        float uz = ax * ny - ay * nx;
        float ul = (float)Math.sqrt(ux * ux + uy * uy + uz * uz);
        float wx = ny * (uz /= ul) - nz * (uy /= ul);
        float wy = nz * (ux /= ul) - nx * uz;
        float wz = nx * uy - ny * ux;
        int points = Math.max(5, Math.min(12, look.count));
        float drag = 5.0f;
        float pace = radius * 1.2f * drag;
        for (int n = 0; n < points; ++n) {
            float angle = spin + (float)Math.PI * 2 * (float)n / (float)points;
            float c = (float)Math.cos(angle);
            float s = (float)Math.sin(angle);
            float dx = ux * c + wx * s;
            float dy = uy * c + wy * s;
            float dz = uz * c + wz * s;
            int color = look.pick((float)n / (float)points, now);
            this.spec.reset(0, 2, now, 560).at(x, y, z).velocity(dx * pace, dy * pace, dz * pace).size(0.05f + (float)look.size * 0.01f, 0.03f).colors(FxColor.hot(color, 0.3f), color);
            this.spec.drag = drag;
            this.spec.glow = look.glow;
            this.spec.angle = angle;
            this.spec.spin = 6.0f;
            this.spec.fadeFrom = 0.5f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
    }

    public void mace(FxPool pool, int limit, FxLook look, String mode, double x, double ground, double z, float height, double power, long now) {
        float strength = (float)Math.max(0.0, Math.min(1.0, (power - 1.5) / 8.0));
        float reach = 2.2f + strength * 2.6f + (float)look.size * 0.1f;
        double floor = ground + 0.04;
        int first = look.pick(0.0f, now);
        int second = look.pick(1.0f, now);
        for (int n = 0; n < 3; ++n) {
            long born = now + (long)n * 90L;
            this.spec.reset(1, 1, born, 700 - n * 80).at(x, floor + (double)n * 0.004, z).size(0.3f, reach * (1.0f - (float)n * 0.2f)).colors(FxColor.hot(first, 0.5f), second);
            this.spec.glow = look.glow;
            this.spec.alpha = 1.0f - (float)n * 0.25f;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
        }
        this.spec.reset(1, 0, now, 520).at(x, floor - 0.01, z).size(reach * 0.3f, reach).colors(first, second);
        this.spec.alpha = 0.4f;
        this.spec.fadeFrom = 0.1f;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 0, now, 240).at(x, ground + (double)height * 0.5, z).size(0.6f + strength, 1.6f + strength * 1.5f).colors(-1, first);
        this.spec.glow = 1.0f;
        this.spec.fadeFrom = 0.05f;
        pool.spawn(this.spec, limit);
        int dust = 10 + Math.round(strength * 10.0f);
        for (int n = 0; n < dust; ++n) {
            float angle = this.random.nextFloat() * ((float)Math.PI * 2);
            float speed = 3.0f + this.random.nextFloat() * 3.0f;
            int color = look.pick(this.random.nextFloat(), now);
            this.spec.reset(2, 5, now, 380 + this.random.nextInt(220)).at(x + Math.cos(angle) * 0.3, floor + 0.05, z + Math.sin(angle) * 0.3).velocity((float)Math.cos(angle) * speed, 1.5f + this.random.nextFloat() * 2.5f, (float)Math.sin(angle) * speed).size(0.03f, 0.02f).colors(FxColor.hot(color, 0.6f), color);
            this.spec.drag = 3.5f;
            this.spec.gravity = -10.0f;
            this.spec.glow = look.glow;
            pool.spawn(this.spec, limit);
        }
        if (!MACE_FULL.equals(mode)) {
            return;
        }
        this.cracks(pool, limit, look, x, floor + 0.006, z, reach * 0.75f, now);
        this.tiles.wave(pool, limit, look, x, ground, z, reach * 1.4f, 900, true, now);
        FxGround.client().request(x, ground, z, reach * 0.6f, 4.0f + strength * 3.0f, 14 + Math.round(strength * 14.0f), now);
    }

    private void cracks(FxPool pool, int limit, FxLook look, double x, double floor, double z, float reach, long now) {
        float spin = this.random.nextFloat() * ((float)Math.PI * 2);
        float width = 0.03f + (float)look.size * 0.003f;
        for (int c = 0; c < 7; ++c) {
            float angle = spin + (float)Math.PI * 2 * (float)c / 7.0f + (this.random.nextFloat() - 0.5f) * 0.5f;
            float length = reach * (0.6f + this.random.nextFloat() * 0.4f);
            double lastX = x;
            double lastZ = z;
            for (int s = 1; s <= 4; ++s) {
                float share = (float)s / 4.0f;
                float turn = angle + (this.random.nextFloat() - 0.5f) * 0.7f;
                double px = x + Math.cos(turn) * (double)length * (double)share;
                double pz = z + Math.sin(turn) * (double)length * (double)share;
                int color = look.pick(share, now);
                this.spec.reset(3, 5, now + (long)s * 25L, 1300 - s * 60).at(lastX, floor, lastZ).velocity((float)(px - lastX), 0.0f, (float)(pz - lastZ)).size(width * (1.2f - share * 0.7f), width * (1.2f - share * 0.7f) * 0.6f).colors(FxColor.hot(color, 0.6f), color);
                this.spec.glow = look.glow;
                this.spec.fadeFrom = 0.55f;
                pool.spawn(this.spec, limit);
                if (s == 2 && this.random.nextBoolean()) {
                    float side = turn + (this.random.nextBoolean() ? 0.8f : -0.8f);
                    this.spec.reset(3, 5, now + 70L, 1100).at(px, floor, pz).velocity((float)Math.cos(side) * length * 0.25f, 0.0f, (float)Math.sin(side) * length * 0.25f).size(width * 0.6f, width * 0.35f).colors(FxColor.hot(color, 0.5f), color);
                    this.spec.glow = look.glow;
                    this.spec.fadeFrom = 0.55f;
                    pool.spawn(this.spec, limit);
                }
                lastX = px;
                lastZ = pz;
            }
        }
    }

    public void projectile(FxPool pool, int limit, FxLook look, double x, double y, double z, float dirX, float dirY, float dirZ, long now) {
        int first = look.pick(0.0f, now);
        int second = look.pick(1.0f, now);
        float scale = 0.05f + (float)look.size * 0.018f;
        this.spec.reset(0, 0, now, 220).at(x, y, z).size(scale * 2.0f, scale * 5.0f).colors(FxColor.hot(first, 0.8f), first);
        this.spec.fadeFrom = 0.1f;
        this.spec.glow = look.glow;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 1, now, 340).at(x, y, z).size(scale, scale * 5.0f).colors(FxColor.hot(first, 0.4f), second);
        this.spec.glow = look.glow * 0.6f;
        this.spec.fadeFrom = 0.25f;
        pool.spawn(this.spec, limit);
        float length = (float)Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
        float bx = length < 1.0E-4f ? 0.0f : -dirX / length;
        float by = length < 1.0E-4f ? 1.0f : -dirY / length;
        float bz = length < 1.0E-4f ? 0.0f : -dirZ / length;
        int sparks = Math.max(4, Math.min(16, look.count));
        float pace = 1.8f + (float)look.speed * 0.4f;
        for (int n = 0; n < sparks; ++n) {
            float u = this.random.nextFloat() * 2.0f - 1.0f;
            float angle = this.random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float sx = flat * (float)Math.cos(angle) + bx * 1.2f;
            float sy = u + by * 1.2f;
            float sz = flat * (float)Math.sin(angle) + bz * 1.2f;
            float speed = pace * (0.6f + this.random.nextFloat() * 0.6f);
            int color = look.pick((float)n / (float)sparks, now);
            this.spec.reset(2, 5, now, 320 + this.random.nextInt(200)).at(x, y, z).velocity(sx * speed, sy * speed + 0.8f, sz * speed).size(scale * 0.35f, scale * 0.2f).colors(FxColor.hot(color, 0.5f), color);
            this.spec.drag = 4.5f;
            this.spec.gravity = -7.0f;
            this.spec.glow = look.glow;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
        }
    }
}


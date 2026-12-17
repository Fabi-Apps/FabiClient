/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.Palette;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.KillScenes;

public final class FxBursts {
    public static final String RING = "ring";
    public static final String DOUBLE = "double";
    public static final String WAVE = "wave";
    public static final String BURST_STARS = "stars";
    public static final String STAR = "star";
    public static final String HEART = "heart";
    public static final String SPARK = "spark";
    public static final String BUBBLE = "bubble";
    public static final String FLASH = "flash";
    public static final String CUBE = "cube";
    public static final String SHOCKWAVE = "shockwave";
    public static final String TORUS = "torus";
    public static final String BURST = "burst";
    public static final String SOUL = "soul";
    public static final String LIGHTNING = "lightning";
    public static final String CONFETTI = "confetti";
    public static final String SHARDS = "shards";
    public static final String FRAG = "frag";
    public static final String PILLAR = "pillar";
    public static final String ENERGY = "energy";
    public static final String SPARKLE = "sparkle";
    static final float TAU = (float)Math.PI * 2;
    static final double DASH_MIN_STEP = 0.08;
    private final FxPool.Spec spec = new FxPool.Spec();
    private final KillScenes scenes = new KillScenes();
    private final Random random;
    private float facingX;
    private float facingY;
    private float facingZ = 1.0f;

    public FxBursts(Random random) {
        this.random = random;
    }

    static int circleLifeMs(int life) {
        return 380 + Math.max(1, life) * 110;
    }

    static float circleRadius(int size) {
        return 0.55f + (float)Math.max(1, size) * 0.13f;
    }

    public void jumpCircle(FxPool pool, int limit, FxLook look, double x, double y, double z, int sparkles, long now) {
        if (look.is(BURST_STARS)) {
            this.jumpStars(pool, limit, look, x, y, z, sparkles, now);
            return;
        }
        int life = FxBursts.circleLifeMs(look.life);
        float radius = FxBursts.circleRadius(look.size);
        float spin = this.random.nextFloat() * ((float)Math.PI * 2);
        double floor = y + 0.03;
        int rings = look.is(WAVE) ? 3 : (look.is(DOUBLE) ? 2 : 1);
        for (int n = 0; n < rings; ++n) {
            float share = (float)n / (float)Math.max(1, rings);
            int delay = n * (look.is(WAVE) ? 110 : 140);
            float reach = radius * (look.is(DOUBLE) && n == 1 ? 0.62f : 1.0f - share * 0.18f);
            this.spec.reset(1, 1, now + (long)delay, life - delay / 2).at(x, floor + (double)n * 0.004, z).size(reach * 0.12f, reach).colors(look.pick(share, now), look.pick(Math.min(1.0f, share + 0.6f), now));
            this.spec.glow = look.glow;
            this.spec.angle = spin;
            this.spec.spin = 0.6f;
            this.spec.fadeFrom = 0.35f;
            pool.spawn(this.spec, limit);
        }
        if (look.glow > 0.0f) {
            this.spec.reset(1, 0, now, life * 2 / 3).at(x, floor, z).size(radius * 0.3f, radius * 0.9f).colors(look.pick(0.0f, now), look.pick(1.0f, now));
            this.spec.alpha = 0.35f * look.glow;
            this.spec.fadeFrom = 0.1f;
            pool.spawn(this.spec, limit);
        }
        int dots = Math.max(0, Math.min(16, sparkles / 4));
        float lifeSeconds = (float)life / 1000.0f;
        float drag = 4.0f;
        float pace = radius * 0.88f * drag / (1.0f - (float)Math.exp(-drag * lifeSeconds));
        for (int n = 0; n < dots; ++n) {
            float angle = spin + (float)Math.PI * 2 * (float)n / (float)dots;
            float dx = (float)Math.cos(angle);
            float dz = (float)Math.sin(angle);
            this.spec.reset(0, 0, now, life).at(x + (double)(dx * radius * 0.12f), floor + 0.05, z + (double)(dz * radius * 0.12f)).velocity(dx * pace, 0.25f, dz * pace).size(0.07f, 0.04f).colors(FxColor.hot(look.pick((float)n / (float)dots, now), 0.4f), look.pick((float)n / (float)dots, now));
            this.spec.drag = drag;
            this.spec.glow = look.glow;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
    }

    public void facing(float x, float y, float z) {
        this.facingX = x;
        this.facingY = y;
        this.facingZ = z;
    }

    public void hit(FxPool pool, int limit, FxLook look, double x, double y, double z, boolean fall, long now) {
        if (look.is(SHOCKWAVE)) {
            this.hitShockwave(pool, limit, look, x, y, z, now);
            return;
        }
        if (look.is(TORUS)) {
            this.hitTorus(pool, limit, look, x, y, z, now);
            return;
        }
        if (look.is(FLASH)) {
            this.hitFlash(pool, limit, look, x, y, z, fall, now);
            return;
        }
        if (look.is(CUBE)) {
            this.hitCube(pool, limit, look, x, y, z, now);
            return;
        }
        int count = Math.max(1, look.count);
        float pace = 1.4f + (float)look.speed * 0.45f;
        float scale = 0.05f + (float)look.size * 0.018f;
        for (int n = 0; n < count; ++n) {
            float t = (float)n / (float)count;
            float u = this.random.nextFloat() * 2.0f - 1.0f;
            float angle = this.random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float speed = pace * (0.55f + this.random.nextFloat() * 0.45f);
            float dx = flat * (float)Math.cos(angle) * speed;
            float dy = u * speed;
            float dz = flat * (float)Math.sin(angle) * speed;
            int color = look.pick(t, now);
            if (look.is(SPARK)) {
                this.spec.reset(2, 5, now, 380 + this.random.nextInt(220)).at(x, y, z).velocity(dx * 2.6f, dy * 2.6f + 1.2f, dz * 2.6f).size(scale * 0.35f, scale * 0.25f).colors(FxColor.hot(color, 0.4f), color);
                this.spec.drag = 4.5f;
                this.spec.gravity = fall ? -9.0f : -5.0f;
                this.spec.fadeFrom = 0.3f;
            } else if (look.is(HEART)) {
                this.spec.reset(0, 3, now, 700 + this.random.nextInt(300)).at(x, y, z).velocity(dx * 1.1f, Math.abs(dy) * 0.5f + 1.1f, dz * 1.1f).size(scale * 0.45f, scale * 0.95f).colors(color, look.pick(Math.min(1.0f, t + 0.5f), now));
                this.spec.drag = 3.0f;
                this.spec.gravity = fall ? -4.0f : 0.4f;
                this.spec.angle = (this.random.nextFloat() - 0.5f) * 0.6f;
                this.spec.flags = 2;
            } else if (look.is(BUBBLE)) {
                this.spec.reset(0, 4, now, 750 + this.random.nextInt(450)).at(x, y, z).velocity(dx * 1.1f, dy * 0.6f + 0.6f, dz * 1.1f).size(scale * 0.5f, scale * 1.25f).colors(color, look.pick(Math.min(1.0f, t + 0.5f), now));
                this.spec.drag = 2.4f;
                this.spec.gravity = fall ? -2.5f : 0.8f;
                this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
                this.spec.fadeFrom = 0.75f;
                this.spec.flags = 10;
            } else {
                this.spec.reset(0, 2, now, 650 + this.random.nextInt(350)).at(x, y, z).velocity(dx * 1.2f, dy * 1.2f + 0.4f, dz * 1.2f).size(scale * 1.5f, scale * 0.5f).colors(FxColor.hot(color, 0.2f), color);
                this.spec.drag = 3.2f;
                this.spec.gravity = fall ? -6.0f : 0.0f;
                this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
                this.spec.spin = (this.random.nextFloat() - 0.5f) * 8.0f;
                this.spec.flags = 1;
            }
            this.spec.glow = look.glow * 0.6f;
            pool.spawn(this.spec, limit);
        }
    }

    public void kill(FxPool pool, int limit, FxLook look, double x, double y, double z, float height, long now) {
        if (this.scenes.play(pool, limit, look, x, y, z, height, this.facingX, this.facingZ, this.random, now)) {
            return;
        }
        double middle = y + (double)height * 0.5;
        float grow = 0.75f + (float)look.size * 0.1f;
        if (look.is(BURST)) {
            this.flash(pool, limit, look, x, middle, z, 1.4f * grow, now);
            int stars = 16 + look.size * 3;
            for (int n = 0; n < stars; ++n) {
                float u = this.random.nextFloat() * 2.0f - 1.0f;
                float angle = this.random.nextFloat() * ((float)Math.PI * 2);
                float flat = (float)Math.sqrt(1.0f - u * u);
                float speed = (3.2f + this.random.nextFloat() * 2.4f) * grow;
                int color = look.pick((float)n / (float)stars, now);
                this.spec.reset(0, 2, now, 800 + this.random.nextInt(400)).at(x, middle, z).velocity(flat * (float)Math.cos(angle) * speed, u * speed + 0.6f, flat * (float)Math.sin(angle) * speed).size(0.2f * grow, 0.06f).colors(FxColor.hot(color, 0.4f), color);
                this.spec.drag = 3.6f;
                this.spec.gravity = -1.2f;
                this.spec.glow = look.glow;
                this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
                this.spec.spin = (this.random.nextFloat() - 0.5f) * 6.0f;
                this.spec.flags = 1;
                pool.spawn(this.spec, limit);
            }
            this.shock(pool, limit, look, x, y + 0.04, z, 2.2f * grow, now);
        } else if (look.is(SOUL)) {
            int motes = 14 + look.size * 2;
            for (int n = 0; n < motes; ++n) {
                float t = (float)n / (float)motes;
                int color = look.pick(t, now);
                this.spec.reset(0, 0, now + (long)(t * 420.0f), 1300 + this.random.nextInt(400)).at(x, y + 0.1 + (double)t * 0.4, z).velocity(0.0f, 1.3f + this.random.nextFloat() * 0.5f, 0.0f).size(0.12f * grow, 0.03f).colors(FxColor.hot(color, 0.3f), color);
                this.spec.drag = 0.4f;
                this.spec.swirlRadius = 0.35f * grow * (1.0f - t * 0.4f);
                this.spec.swirlSpeed = 5.5f;
                this.spec.angle = (float)Math.PI * 2 * t * 2.0f;
                this.spec.glow = look.glow;
                this.spec.fadeFrom = 0.4f;
                pool.spawn(this.spec, limit);
            }
            int color = look.pick(0.0f, now);
            this.spec.reset(0, 0, now, 1600).at(x, middle, z).velocity(0.0f, 1.1f, 0.0f).size(0.45f * grow, 0.2f).colors(FxColor.hot(color, 0.5f), color);
            this.spec.alpha = 0.9f;
            this.spec.glow = look.glow;
            this.spec.drag = 0.3f;
            pool.spawn(this.spec, limit);
            this.shock(pool, limit, look, x, y + 0.04, z, 1.4f * grow, now);
        } else if (look.is(FRAG)) {
            this.frag(pool, limit, look, x, y, z, height, now);
        } else if (look.is(PILLAR)) {
            this.pillar(pool, limit, look, x, y, z, now);
        } else if (look.is(SHARDS)) {
            this.shards(pool, limit, look, x, y, z, height, grow, now);
        } else if (look.is(CONFETTI)) {
            int pieces = 30 + look.size * 5;
            boolean rainbow = "solid".equals(look.colorMode) || "chroma".equals(look.colorMode);
            for (int n = 0; n < pieces; ++n) {
                float angle = this.random.nextFloat() * ((float)Math.PI * 2);
                float spread = 1.2f + this.random.nextFloat() * 2.2f;
                int color = rainbow ? Palette.hsv(this.random.nextFloat(), 0.7f, 1.0f) : look.pick(this.random.nextFloat(), now);
                this.spec.reset(0, 7, now, 1400 + this.random.nextInt(700)).at(x, middle, z).velocity((float)Math.cos(angle) * spread * grow, 4.5f + this.random.nextFloat() * 2.5f, (float)Math.sin(angle) * spread * grow).size(0.1f * grow, 0.09f * grow).colors(color, color);
                this.spec.drag = 2.2f;
                this.spec.gravity = -4.5f;
                this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
                this.spec.spin = (this.random.nextFloat() - 0.5f) * 16.0f;
                this.spec.glow = look.glow * 0.5f;
                this.spec.fadeFrom = 0.7f;
                this.spec.flags = 2;
                pool.spawn(this.spec, limit);
            }
            this.flash(pool, limit, look, x, middle, z, 0.9f * grow, now);
        } else {
            this.bolt(pool, limit, look, x, y, z, 5.5f + (float)look.size * 0.6f, grow, now);
            this.flash(pool, limit, look, x, y + 0.3, z, 1.8f * grow, now);
            this.shock(pool, limit, look, x, y + 0.04, z, 2.6f * grow, now);
            for (int n = 0; n < 10 + look.size; ++n) {
                float angle = this.random.nextFloat() * ((float)Math.PI * 2);
                float speed = 2.5f + this.random.nextFloat() * 3.0f;
                int color = look.pick(this.random.nextFloat(), now);
                this.spec.reset(2, 5, now, 420 + this.random.nextInt(200)).at(x, y + 0.15, z).velocity((float)Math.cos(angle) * speed, 2.0f + this.random.nextFloat() * 3.0f, (float)Math.sin(angle) * speed).size(0.035f, 0.025f).colors(FxColor.hot(color, 0.6f), color);
                this.spec.drag = 3.5f;
                this.spec.gravity = -9.0f;
                this.spec.glow = look.glow;
                pool.spawn(this.spec, limit);
            }
        }
    }

    private void hitFlash(FxPool pool, int limit, FxLook look, double x, double y, double z, boolean fall, long now) {
        float scale = 0.05f + (float)look.size * 0.018f;
        int color = look.pick(0.0f, now);
        this.spec.reset(0, 0, now, 220).at(x, y, z).size(scale * 1.5f, scale * 4.0f).colors(FxColor.hot(color, 0.8f), color);
        this.spec.fadeFrom = 0.1f;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 1, now, 360).at(x, y, z).size(scale * 0.8f, scale * 5.5f).colors(FxColor.hot(color, 0.5f), look.pick(1.0f, now));
        this.spec.glow = look.glow * 0.6f;
        this.spec.fadeFrom = 0.2f;
        pool.spawn(this.spec, limit);
        int pieces = Math.max(3, Math.min(14, look.count / 2));
        float pace = 1.8f + (float)look.speed * 0.5f;
        for (int n = 0; n < pieces; ++n) {
            float u = this.random.nextFloat() * 2.0f - 1.0f;
            float angle = this.random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float speed = pace * (0.6f + this.random.nextFloat() * 0.6f);
            int piece = look.pick((float)n / (float)pieces, now);
            this.spec.reset(0, 6, now, 420 + this.random.nextInt(260)).at(x, y, z).velocity(flat * (float)Math.cos(angle) * speed, u * speed + 0.8f, flat * (float)Math.sin(angle) * speed).size(scale * 0.9f, scale * 0.2f).colors(FxColor.hot(piece, 0.5f), piece);
            this.spec.drag = 3.4f;
            this.spec.gravity = fall ? -8.0f : -3.0f;
            this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = (this.random.nextFloat() - 0.5f) * 18.0f;
            this.spec.glow = look.glow * 0.5f;
            this.spec.fadeFrom = 0.45f;
            pool.spawn(this.spec, limit);
        }
    }

    public void pickup(FxPool pool, int limit, FxLook look, double x, double y, double z, float height, long now) {
        float grow = 0.7f + (float)look.size * 0.06f;
        double chest = y + (double)height * 0.55;
        int color = look.pick(0.0f, now);
        if (look.is(RING)) {
            this.spec.reset(1, 1, now, 520).at(x, y + 0.04, z).size(0.1f * grow, 1.1f * grow).colors(FxColor.hot(color, 0.4f), look.pick(1.0f, now));
            this.spec.glow = look.glow;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
            this.spec.reset(1, 1, now + 90L, 460).at(x, y + 0.045, z).size(0.05f * grow, 0.7f * grow).colors(FxColor.hot(color, 0.4f), look.pick(1.0f, now));
            this.spec.glow = look.glow;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
            return;
        }
        if (look.is(SPARKLE)) {
            int stars = 8 + look.size;
            for (int n = 0; n < stars; ++n) {
                float angle = (float)Math.PI * 2 * (float)n / (float)stars + this.random.nextFloat() * 0.5f;
                float speed = (0.8f + this.random.nextFloat() * 0.8f) * grow;
                int piece = look.pick((float)n / (float)stars, now);
                this.spec.reset(0, 2, now, 520 + this.random.nextInt(260)).at(x, chest, z).velocity((float)Math.cos(angle) * speed, 1.2f + this.random.nextFloat() * 1.2f, (float)Math.sin(angle) * speed).size(0.11f * grow, 0.03f).colors(FxColor.hot(piece, 0.4f), piece);
                this.spec.drag = 3.0f;
                this.spec.gravity = -2.5f;
                this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
                this.spec.spin = (this.random.nextFloat() - 0.5f) * 8.0f;
                this.spec.glow = look.glow;
                this.spec.flags = 1;
                pool.spawn(this.spec, limit);
            }
            return;
        }
        this.spec.reset(0, 0, now + 300L, 300).at(x, chest, z).size(0.2f * grow, 0.75f * grow).colors(FxColor.hot(color, 0.6f), color);
        this.spec.fadeFrom = 0.15f;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 1, now + 300L, 380).at(x, chest, z).size(0.1f * grow, 1.0f * grow).colors(FxColor.hot(color, 0.4f), look.pick(1.0f, now));
        this.spec.glow = look.glow * 0.6f;
        this.spec.fadeFrom = 0.2f;
        pool.spawn(this.spec, limit);
        int motes = 10 + look.size;
        float drag = 6.0f;
        for (int n = 0; n < motes; ++n) {
            float u = this.random.nextFloat() * 2.0f - 1.0f;
            float angle = this.random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float reach = (0.7f + this.random.nextFloat() * 0.4f) * grow;
            float dx = flat * (float)Math.cos(angle);
            float dy = u;
            float dz = flat * (float)Math.sin(angle);
            int piece = look.pick((float)n / (float)motes, now);
            this.spec.reset(0, 0, now, 420).at(x + (double)(dx * reach), chest + (double)(dy * reach), z + (double)(dz * reach)).velocity(-dx * reach * drag, -dy * reach * drag, -dz * reach * drag).size(0.07f * grow, 0.03f * grow).colors(piece, FxColor.hot(piece, 0.6f));
            this.spec.drag = drag;
            this.spec.glow = look.glow;
            this.spec.fadeFrom = 0.7f;
            pool.spawn(this.spec, limit);
        }
    }

    static int shockwaveLifeMs(int speed) {
        return 1300 - Math.max(1, Math.min(10, speed)) * 70;
    }

    private void hitShockwave(FxPool pool, int limit, FxLook look, double x, double y, double z, long now) {
        int life = FxBursts.shockwaveLifeMs(look.speed);
        float reach = 0.18f + (float)look.size * 0.05f;
        int color = look.pick(0.0f, now);
        int edge = look.pick(1.0f, now);
        if (look.glow > 0.0f) {
            this.spec.reset(0, 0, now, life).at(x, y, z).size(0.0f, reach * 1.3f).colors(color, edge);
            this.spec.alpha = 0.4f * look.glow;
            this.spec.fadeFrom = 0.6f;
            this.spec.flags = 16;
            pool.spawn(this.spec, limit);
        }
        this.spec.reset(0, 1, now, life).at(x, y, z).size(0.0f, reach).colors(FxColor.hot(color, 0.35f), edge);
        this.spec.glow = look.glow * 0.5f;
        this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
        this.spec.spin = -1.05f * (0.4f + (float)look.speed * 0.15f);
        this.spec.fadeFrom = 0.75f;
        this.spec.flags = 16;
        pool.spawn(this.spec, limit);
        this.spec.reset(0, 1, now + 60L, life - 60).at(x, y, z).size(0.0f, reach * 0.55f).colors(FxColor.hot(edge, 0.5f), color);
        this.spec.alpha = 0.7f;
        this.spec.fadeFrom = 0.7f;
        this.spec.flags = 16;
        pool.spawn(this.spec, limit);
    }

    static int torusLifeMs(int speed) {
        return 1400 - Math.max(1, Math.min(10, speed)) * 80;
    }

    private void hitTorus(FxPool pool, int limit, FxLook look, double x, double y, double z, long now) {
        float scale = 0.2f + (float)look.size * 0.07f;
        int color = look.pick(0.0f, now);
        this.spec.reset(5, 5, now, FxBursts.torusLifeMs(look.speed)).at(x, y, z).velocity(this.facingX, this.facingY, this.facingZ).size(scale, scale).colors(FxColor.hot(color, 0.25f), look.pick(1.0f, now));
        this.spec.glow = look.glow;
        this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
        this.spec.spin = 1.2f;
        this.spec.fadeFrom = 0.55f;
        pool.spawn(this.spec, limit);
    }

    static float dashLifeMs(int length) {
        return 300 + Math.max(1, Math.min(10, length)) * 150;
    }

    static int dashPieces(double moved, int density) {
        if (moved < 0.08) {
            return 0;
        }
        return Math.max(1, Math.min(Math.max(1, density) * 2, (int)Math.ceil(moved / 0.08)));
    }

    public void dash(FxPool pool, int limit, FxLook look, double fromX, double fromY, double fromZ, double toX, double toY, double toZ, float height, boolean feet, long now) {
        double dx = toX - fromX;
        double dz = toZ - fromZ;
        int pieces = FxBursts.dashPieces(Math.sqrt(dx * dx + dz * dz), look.count);
        if (pieces == 0) {
            return;
        }
        float span = FxBursts.dashLifeMs(look.length);
        float half = 0.08f + (float)look.size * 0.028f;
        for (int n = 0; n < pieces; ++n) {
            float t = ((float)n + this.random.nextFloat()) / (float)pieces;
            double px = fromX + dx * (double)t + (double)((this.random.nextFloat() - 0.5f) * 0.6f);
            double py = fromY + (toY - fromY) * (double)t + (double)(feet ? 0.05f + this.random.nextFloat() * 0.35f : 0.1f + this.random.nextFloat() * height * 0.85f);
            double pz = fromZ + dz * (double)t + (double)((this.random.nextFloat() - 0.5f) * 0.6f);
            int color = look.pick(this.random.nextFloat(), now);
            int life = (int)(span * (0.82f + this.random.nextFloat() * 0.36f));
            this.spec.reset(0, 6, now, life).at(px, py, pz).velocity((this.random.nextFloat() - 0.5f) * 0.5f, (this.random.nextFloat() - 0.3f) * 0.4f, (this.random.nextFloat() - 0.5f) * 0.5f).size(half * (0.6f + this.random.nextFloat() * 0.6f), half * 0.15f).colors(FxColor.hot(color, 0.45f), color);
            this.spec.alpha = look.opacity;
            this.spec.drag = 1.5f;
            this.spec.gravity = -0.5f;
            this.spec.glow = look.glow;
            this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = (this.random.nextFloat() - 0.5f) * 5.0f;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
            if (!look.sparks || this.random.nextInt(12) <= 5) continue;
            this.spec.reset(0, 0, now, life / 2).at(px, py, pz).velocity((this.random.nextFloat() - 0.5f) * 1.2f, (this.random.nextFloat() - 0.2f) * 0.8f, (this.random.nextFloat() - 0.5f) * 1.2f).size(half * 0.25f, half * 0.1f).colors(-1, color);
            this.spec.drag = 2.0f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
    }

    public void totem(FxPool pool, int limit, FxLook look, double x, double y, double z, float height, long now) {
        float grow = 0.7f + (float)look.size * 0.06f;
        double chest = y + (double)height * 0.55;
        this.flash(pool, limit, look, x, chest, z, 1.2f * grow, now);
        this.shock(pool, limit, look, x, y + 0.04, z, 1.8f * grow, now);
        int motes = 24 + look.size * 3;
        for (int n = 0; n < motes; ++n) {
            float t = (float)n / (float)motes;
            float angle = this.random.nextFloat() * ((float)Math.PI * 2);
            float speed = (1.6f + this.random.nextFloat() * 2.4f) * grow;
            int color = look.pick(t, now);
            boolean star = n % 3 == 0;
            this.spec.reset(0, star ? 2 : 0, now + (long)(t * 160.0f), 900 + this.random.nextInt(600)).at(x, y + (double)(this.random.nextFloat() * height), z).velocity((float)Math.cos(angle) * speed, 2.0f + this.random.nextFloat() * 3.0f, (float)Math.sin(angle) * speed).size((star ? 0.13f : 0.08f) * grow, 0.03f).colors(FxColor.hot(color, 0.4f), color);
            this.spec.drag = 2.6f;
            this.spec.gravity = -2.2f;
            this.spec.glow = look.glow;
            this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = (this.random.nextFloat() - 0.5f) * 6.0f;
            this.spec.flags = 1;
            pool.spawn(this.spec, limit);
        }
    }

    static int fragPieces(int size) {
        return 60 + Math.max(1, Math.min(10, size)) * 16;
    }

    private void frag(FxPool pool, int limit, FxLook look, double x, double y, double z, float height, long now) {
        double middle = y + (double)height * 0.48;
        int life = 1150;
        float seconds = (float)life / 1000.0f;
        this.flash(pool, limit, look, x, middle, z, 1.6f, now);
        int pieces = FxBursts.fragPieces(look.size);
        for (int n = 0; n < pieces; ++n) {
            float angle = (float)Math.PI * 2 * (float)n / (float)pieces;
            float start = 0.22f + this.random.nextFloat() * 0.3f;
            float reach = 0.12f + this.random.nextFloat() * 0.28f;
            float turn = (float)Math.toRadians(this.random.nextFloat() * 36.0f);
            float lift = (this.random.nextFloat() - 0.5f) * 0.22f;
            float mix = this.random.nextFloat();
            int color = look.pick(mix, now);
            this.spec.reset(0, 0, now, life).at(x, middle, z).velocity((float)Math.cos(angle) * reach / seconds, lift / seconds, (float)Math.sin(angle) * reach / seconds).size(0.035f + mix * 0.02f, 0.03f).colors(FxColor.hot(color, 0.5f * mix), color);
            this.spec.alpha = 0.55f + mix * 0.45f;
            this.spec.swirlRadius = start;
            this.spec.swirlSpeed = turn / seconds;
            this.spec.angle = angle;
            this.spec.glow = look.glow * 0.5f;
            this.spec.fadeFrom = 0.33f;
            pool.spawn(this.spec, limit);
        }
    }

    static float pillarHeight(int size) {
        return 6.0f + (float)Math.max(1, Math.min(10, size)) * 0.8f;
    }

    private void pillar(FxPool pool, int limit, FxLook look, double x, double y, double z, long now) {
        float tall = FxBursts.pillarHeight(look.size);
        int points = 50;
        double px = x;
        double pz = z;
        for (int n = 0; n < points; ++n) {
            float t = (float)n / (float)points;
            if (n > 0) {
                px += (double)((this.random.nextFloat() - 0.5f) * 0.3f);
                pz += (double)((this.random.nextFloat() - 0.5f) * 0.3f);
            }
            int color = look.pick(t, now);
            this.spec.reset(0, 0, now + (long)(t * 180.0f), 1400 + this.random.nextInt(500)).at(px, y + (double)(tall * (1.0f - t)), pz).velocity((this.random.nextFloat() - 0.5f) * 0.2f, 0.15f + this.random.nextFloat() * 0.2f, (this.random.nextFloat() - 0.5f) * 0.2f).size(0.16f, 0.05f).colors(FxColor.hot(color, 0.6f), color);
            this.spec.drag = 0.8f;
            this.spec.glow = Math.max(0.3f, look.glow);
            this.spec.fadeFrom = 0.35f;
            this.spec.flags = 4;
            pool.spawn(this.spec, limit);
        }
        this.shock(pool, limit, look, x, y + 0.04, z, 1.8f, now);
    }

    private void jumpStars(FxPool pool, int limit, FxLook look, double x, double y, double z, int sparkles, long now) {
        int count = Math.max(4, Math.min(32, sparkles * 5 / 8));
        int life = FxBursts.circleLifeMs(look.life) * 3;
        float scale = 0.05f + (float)look.size * 0.014f;
        for (int n = 0; n < count; ++n) {
            float yaw = this.random.nextFloat() * ((float)Math.PI * 2);
            float pitch = (float)Math.toRadians(10.0f + this.random.nextFloat() * 50.0f);
            float speed = 1.6f + this.random.nextFloat() * 1.6f;
            float flat = (float)Math.cos(pitch) * speed;
            int color = look.pick((float)n / (float)count, now);
            this.spec.reset(0, 2, now, life + this.random.nextInt(300)).at(x, y + 0.05, z).velocity((float)Math.cos(yaw) * flat, (float)Math.sin(pitch) * speed * 1.6f, (float)Math.sin(yaw) * flat).size(scale, scale * 0.6f).colors(FxColor.hot(color, 0.3f), color);
            this.spec.drag = 1.4f;
            this.spec.gravity = -7.0f;
            this.spec.glow = look.glow;
            this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = (this.random.nextFloat() - 0.5f) * 6.0f;
            this.spec.fadeFrom = 0.6f;
            this.spec.flags = 33;
            pool.spawn(this.spec, limit);
        }
    }

    private void hitCube(FxPool pool, int limit, FxLook look, double x, double y, double z, long now) {
        float scale = 0.05f + (float)look.size * 0.018f;
        int color = look.pick(0.0f, now);
        this.spec.reset(4, 0, now, 520 + look.speed * 40).at(x, y, z).velocity(0.0f, 0.35f, 0.0f).size(scale * 1.2f, scale * 3.2f).colors(FxColor.hot(color, 0.3f), look.pick(1.0f, now));
        this.spec.drag = 2.0f;
        this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
        this.spec.spin = 5.0f + (float)look.speed * 0.6f;
        this.spec.glow = Math.max(0.3f, look.glow);
        this.spec.fadeFrom = 0.45f;
        pool.spawn(this.spec, limit);
        int sparks = Math.max(2, Math.min(10, look.count / 3));
        for (int n = 0; n < sparks; ++n) {
            float angle = (float)Math.PI * 2 * (float)n / (float)sparks + this.random.nextFloat() * 0.4f;
            float speed = 1.6f + this.random.nextFloat() * 1.4f;
            int piece = look.pick((float)n / (float)sparks, now);
            this.spec.reset(2, 5, now, 300 + this.random.nextInt(160)).at(x, y, z).velocity((float)Math.cos(angle) * speed, (this.random.nextFloat() - 0.3f) * speed, (float)Math.sin(angle) * speed).size(scale * 0.3f, scale * 0.2f).colors(FxColor.hot(piece, 0.4f), piece);
            this.spec.drag = 4.0f;
            this.spec.glow = look.glow * 0.5f;
            pool.spawn(this.spec, limit);
        }
    }

    private void shards(FxPool pool, int limit, FxLook look, double x, double y, double z, float height, float grow, long now) {
        double middle = y + (double)height * 0.5;
        this.flash(pool, limit, look, x, middle, z, 1.6f * grow, now);
        int color = look.pick(0.0f, now);
        this.spec.reset(3, 5, now, 380).at(x, y, z).velocity(0.0f, height * 1.8f, 0.0f).size(0.16f * grow, 0.04f * grow).colors(FxColor.hot(color, 0.7f), color);
        this.spec.glow = Math.max(0.4f, look.glow);
        this.spec.fadeFrom = 0.15f;
        this.spec.flags = 4;
        pool.spawn(this.spec, limit);
        int pieces = 22 + look.size * 3;
        for (int n = 0; n < pieces; ++n) {
            float u = this.random.nextFloat() * 2.0f - 1.0f;
            float angle = this.random.nextFloat() * ((float)Math.PI * 2);
            float flat = (float)Math.sqrt(1.0f - u * u);
            float speed = (3.0f + this.random.nextFloat() * 3.0f) * grow;
            int piece = look.pick((float)n / (float)pieces, now);
            this.spec.reset(0, 6, now, 900 + this.random.nextInt(500)).at(x, middle + (double)((this.random.nextFloat() - 0.5f) * height * 0.6f), z).velocity(flat * (float)Math.cos(angle) * speed, u * speed + 1.5f, flat * (float)Math.sin(angle) * speed).size((0.07f + this.random.nextFloat() * 0.06f) * grow, 0.02f * grow).colors(FxColor.hot(piece, 0.5f), piece);
            this.spec.drag = 1.2f;
            this.spec.gravity = -9.0f;
            this.spec.angle = this.random.nextFloat() * ((float)Math.PI * 2);
            this.spec.spin = (this.random.nextFloat() - 0.5f) * 14.0f;
            this.spec.glow = look.glow * 0.7f;
            this.spec.fadeFrom = 0.55f;
            pool.spawn(this.spec, limit);
        }
        this.shock(pool, limit, look, x, y + 0.04, z, 2.4f * grow, now);
        this.spec.reset(1, 1, now + 120L, 600).at(x, y + 0.05, z).size(0.3f * grow, 3.2f * grow).colors(FxColor.hot(look.pick(1.0f, now), 0.3f), look.pick(0.0f, now));
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.25f;
        pool.spawn(this.spec, limit);
    }

    private void flash(FxPool pool, int limit, FxLook look, double x, double y, double z, float size, long now) {
        int color = look.pick(0.0f, now);
        this.spec.reset(0, 0, now, 320).at(x, y, z).size(size * 0.4f, size).colors(FxColor.hot(color, 0.6f), color);
        this.spec.fadeFrom = 0.15f;
        pool.spawn(this.spec, limit);
    }

    private void shock(FxPool pool, int limit, FxLook look, double x, double y, double z, float radius, long now) {
        this.spec.reset(1, 1, now, 550).at(x, y, z).size(radius * 0.15f, radius).colors(FxColor.hot(look.pick(0.0f, now), 0.3f), look.pick(1.0f, now));
        this.spec.glow = look.glow;
        this.spec.fadeFrom = 0.25f;
        pool.spawn(this.spec, limit);
    }

    private void bolt(FxPool pool, int limit, FxLook look, double x, double y, double z, float height, float grow, long now) {
        int pieces = 9;
        double fromX = x + (this.random.nextDouble() - 0.5) * 0.6;
        double fromY = y + (double)height;
        double fromZ = z + (this.random.nextDouble() - 0.5) * 0.6;
        for (int n = 1; n <= pieces; ++n) {
            float t = (float)n / (float)pieces;
            double toX = n == pieces ? x : x + (this.random.nextDouble() - 0.5) * 1.1 * (double)(1.0f - t * 0.6f);
            double toY = y + (double)(height * (1.0f - t));
            double toZ = n == pieces ? z : z + (this.random.nextDouble() - 0.5) * 1.1 * (double)(1.0f - t * 0.6f);
            int color = look.pick(t, now);
            this.spec.reset(3, 5, now, 480).at(fromX, fromY, fromZ).velocity((float)(toX - fromX), (float)(toY - fromY), (float)(toZ - fromZ)).size(0.06f * grow, 0.06f * grow).colors(color, color);
            this.spec.glow = Math.max(0.4f, look.glow);
            this.spec.fadeFrom = 0.3f;
            this.spec.flags = 4;
            pool.spawn(this.spec, limit);
            if (n == pieces / 2 || n == pieces / 2 + 2) {
                double branchX = toX + (this.random.nextDouble() - 0.5) * 1.6;
                double branchZ = toZ + (this.random.nextDouble() - 0.5) * 1.6;
                this.spec.reset(3, 5, now + 40L, 380).at(toX, toY, toZ).velocity((float)(branchX - toX), -0.9f * height / (float)pieces, (float)(branchZ - toZ)).size(0.035f * grow, 0.035f * grow).colors(color, color);
                this.spec.glow = Math.max(0.4f, look.glow);
                this.spec.fadeFrom = 0.2f;
                this.spec.flags = 4;
                pool.spawn(this.spec, limit);
            }
            fromX = toX;
            fromY = toY;
            fromZ = toZ;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics.live;

import java.util.Random;

public final class SaluteShow {
    public static final int TRAIL = 0;
    public static final int FLASH = 1;
    public static final int STAR = 2;
    public static final int SPARK = 3;
    public static final int GREEN = -13712294;
    public static final int RED = -1755077;
    public static final int GOLD = -14275;
    public static final int[] PALETTE = new int[]{-13712294, -1755077, -14275};
    public static final long CALM_MIN_MS = 2000L;
    public static final long CALM_SPAN_MS = 2000L;
    public static final long MOVING_MIN_MS = 4000L;
    public static final long MOVING_SPAN_MS = 3000L;
    public static final long FIGHT_HOLD_MS = 4000L;
    public static final long RISE_MS = 700L;
    public static final long TRAIL_MS = 50L;
    public static final float MOVING_SPEED = 0.6f;
    public static final float START_HEIGHT = 1.9f;
    public static final float APEX_MIN = 3.3f;
    public static final float APEX_SPAN = 0.5f;
    public static final int STAR_POINTS = 20;
    public static final int STAR_POINTS_LOW = 10;
    public static final int SPARKS = 8;
    public static final int SPARKS_LOW = 4;
    public static final int TIPS = 5;
    public static final float INNER = 0.45f;
    static final long MAX_STEP_MS = 100L;
    static final double TAU = Math.PI * 2;
    private final Random random;
    private long lastTick;
    private boolean placed;
    private double lastX;
    private double lastZ;
    private float speed;
    private long nextAt;
    private boolean rocket;
    private long launchedAt;
    private long trailAt;
    private float offX;
    private float offZ;
    private float apex;
    private float planeCos = 1.0f;
    private float planeSin;
    private int color;
    private int shots;

    public SaluteShow(long seed) {
        this.random = new Random(seed);
    }

    public boolean rocketUp() {
        return this.rocket;
    }

    public boolean moving() {
        return this.speed > 0.6f;
    }

    public int shots() {
        return this.shots;
    }

    public long nextAt() {
        return this.nextAt;
    }

    public static long interval(boolean moving, Random random) {
        return moving ? 4000L + (long)(random.nextFloat() * 3000.0f) : 2000L + (long)(random.nextFloat() * 2000.0f);
    }

    public static float starRadius(double angle) {
        double sector = 1.2566370614359172;
        double within = (angle % sector + sector) % sector / sector;
        double tri = Math.abs(within * 2.0 - 1.0);
        return (float)((double)0.45f + (double)0.55f * tri);
    }

    public static float climb(float u) {
        float clamped = Math.max(0.0f, Math.min(1.0f, u));
        float left = 1.0f - clamped;
        return 1.0f - left * left;
    }

    public static int dim(int argb, float share) {
        int r = (int)((float)(argb >> 16 & 0xFF) * share);
        int g = (int)((float)(argb >> 8 & 0xFF) * share);
        int b = (int)((float)(argb & 0xFF) * share);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    public void tick(long now, double x, double y, double z, boolean fighting, boolean low, Sink sink) {
        long step;
        if (this.placed && now <= this.lastTick) {
            return;
        }
        long l = step = this.placed ? Math.min(100L, now - this.lastTick) : 0L;
        if (this.placed && step > 0L) {
            double run = Math.hypot(x - this.lastX, z - this.lastZ) / ((double)step / 1000.0);
            this.speed += (float)(run - (double)this.speed) * Math.min(1.0f, (float)step / 250.0f);
        }
        this.placed = true;
        this.lastTick = now;
        this.lastX = x;
        this.lastZ = z;
        if (fighting) {
            this.rocket = false;
            this.nextAt = now + 4000L;
            return;
        }
        if (this.nextAt == 0L) {
            this.nextAt = now + 500L + (long)(this.random.nextFloat() * 1000.0f);
        }
        if (!this.rocket && now >= this.nextAt) {
            this.launch(now);
        }
        if (!this.rocket) {
            return;
        }
        float u = (float)(now - this.launchedAt) / 700.0f;
        double height = y + (double)1.9f + (double)((this.apex - 1.9f) * SaluteShow.climb(u));
        if (u >= 1.0f) {
            this.rocket = false;
            ++this.shots;
            this.nextAt = now + SaluteShow.interval(this.moving(), this.random);
            this.burst(sink, x + (double)this.offX, y + (double)this.apex, z + (double)this.offZ, low);
            return;
        }
        while (this.trailAt <= now) {
            double spread = 0.02;
            sink.piece(0, x + (double)this.offX + (double)(this.random.nextFloat() - 0.5f) * spread, height, z + (double)this.offZ + (double)(this.random.nextFloat() - 0.5f) * spread, 0.0f, -0.3f, 0.0f, 0.09f, 0.02f, -5720, -30178, 380, -1.5f, 0.0f);
            this.trailAt += 50L;
        }
    }

    private void launch(long now) {
        this.rocket = true;
        this.launchedAt = now;
        this.trailAt = now;
        double around = this.random.nextDouble() * (Math.PI * 2);
        float reach = 0.4f + this.random.nextFloat() * 0.5f;
        this.offX = (float)Math.cos(around) * reach;
        this.offZ = (float)Math.sin(around) * reach;
        this.apex = 3.3f + this.random.nextFloat() * 0.5f;
        double plane = this.random.nextDouble() * Math.PI;
        this.planeCos = (float)Math.cos(plane);
        this.planeSin = (float)Math.sin(plane);
        this.color = PALETTE[this.random.nextInt(PALETTE.length)];
    }

    private void burst(Sink sink, double x, double y, double z, boolean low) {
        sink.piece(1, x, y, z, 0.0f, 0.0f, 0.0f, 0.25f, 1.3f, -2872, this.color, 240, 0.0f, 0.0f);
        int points = low ? 10 : 20;
        float turn = this.random.nextFloat() * 1.2566371f;
        for (int n = 0; n < points; ++n) {
            double angle = (double)turn + Math.PI * 2 * (double)n / (double)points;
            float reach = SaluteShow.starRadius(angle - (double)turn) * 2.3f;
            float along = (float)Math.cos(angle) * reach;
            float vy = (float)Math.sin(angle) * reach;
            sink.piece(2, x, y, z, along * this.planeCos, vy, along * this.planeSin, 0.14f, 0.04f, SaluteShow.warm(this.color), SaluteShow.dim(this.color, 0.7f), 950 + this.random.nextInt(200), -2.4f, 2.2f);
        }
        int sparks = low ? 4 : 8;
        for (int n = 0; n < sparks; ++n) {
            double yaw = this.random.nextDouble() * (Math.PI * 2);
            float lift = this.random.nextFloat() * 1.2f - 0.2f;
            float out = 0.4f + this.random.nextFloat() * 0.9f;
            sink.piece(3, x, y, z, (float)Math.cos(yaw) * out, lift, (float)Math.sin(yaw) * out, 0.07f, 0.02f, -14275, -30178, 1100 + this.random.nextInt(500), -6.0f, 0.8f);
        }
    }

    static int warm(int argb) {
        int r = Math.min(255, (argb >> 16 & 0xFF) + 70);
        int g = Math.min(255, (argb >> 8 & 0xFF) + 70);
        int b = Math.min(255, (argb & 0xFF) + 70);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static interface Sink {
        public void piece(int var1, double var2, double var4, double var6, float var8, float var9, float var10, float var11, float var12, int var13, int var14, int var15, float var16, float var17);
    }
}


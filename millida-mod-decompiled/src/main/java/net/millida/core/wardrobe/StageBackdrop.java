/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

public final class StageBackdrop {
    public static final int ACCENT = -10566067;
    private static final int RAYS = 14;
    private static final int SPARKS = 34;
    private static final int[] STOPS_COLOR = new int[]{StageBackdrop.shade(-10566067, 0.32f), StageBackdrop.shade(-10566067, 0.32f), StageBackdrop.mixBlack(-10566067, 0.18f), StageBackdrop.mixBlack(-10566067, 0.34f), StageBackdrop.mixBlack(-10566067, 0.5f), StageBackdrop.mixBlack(-10566067, 0.66f)};
    private static final float[] STOPS_AT = new float[]{0.0f, 0.16f, 0.4f, 0.62f, 0.82f, 1.0f};
    private static final int SPARK_GREEN = StageBackdrop.shade(-10566067, 0.62f);
    private static final int SPARK_WARM = -7558;

    private StageBackdrop() {
    }

    public static int colorAt(float x, float y, float width, float height) {
        float cx = width / 2.0f;
        float cy = height / 2.0f;
        float dx = x - cx;
        float dy = y - cy;
        float diagonal = (float)Math.hypot(width, height);
        float t = (float)Math.sqrt(dx * dx + dy * dy) / (diagonal * 0.42f);
        int base = StageBackdrop.ramp(Math.min(1.0f, t));
        float ray = StageBackdrop.rayAt(dx, dy, diagonal * 0.55f);
        int lit = StageBackdrop.blend(base, -1, ray);
        float floor = y > height * 0.7f ? (y - height * 0.7f) / (height * 0.3f) * 0.28f : 0.0f;
        return StageBackdrop.blend(lit, -16777216, floor);
    }

    static float rayAt(float dx, float dy, float radius) {
        double step;
        double into;
        float distance = (float)Math.sqrt(dx * dx + dy * dy);
        if (distance < radius * 0.06f || distance > radius * 0.78f) {
            return 0.0f;
        }
        double angle = Math.atan2(dy, dx);
        if (angle < 0.0) {
            angle += Math.PI * 2;
        }
        if ((into = (angle - 0.11 + Math.PI * 2) % (step = 0.4487989505128276)) > step * 0.45) {
            return 0.0f;
        }
        float fall = (distance - radius * 0.06f) / (radius * 0.72f);
        return fall < 0.5f ? 0.07f - 0.08f * fall : 0.03f * (1.0f - (fall - 0.5f) * 2.0f);
    }

    static int ramp(float t) {
        for (int i = 1; i < STOPS_AT.length; ++i) {
            if (!(t <= STOPS_AT[i])) continue;
            float span = STOPS_AT[i] - STOPS_AT[i - 1];
            float local = span <= 0.0f ? 0.0f : (t - STOPS_AT[i - 1]) / span;
            return StageBackdrop.blend(STOPS_COLOR[i - 1], STOPS_COLOR[i], local);
        }
        return STOPS_COLOR[STOPS_COLOR.length - 1];
    }

    public static Spark[] sparks(long millis, float width, float height) {
        Spark[] out = new Spark[34];
        for (int i = 0; i < 34; ++i) {
            long seed = 1337L + (long)i * 7919L;
            float life = 2600.0f + StageBackdrop.unit(seed, 1) * 2600.0f;
            float phase = StageBackdrop.unit(seed, 2) * life;
            long cycle = (long)(((float)millis + phase) / life);
            float age = ((float)millis + phase) % life / life;
            long spark = seed + cycle * 104729L;
            float x = width * (0.32f + StageBackdrop.unit(spark, 3) * 0.36f);
            float y0 = height * (0.35f + StageBackdrop.unit(spark, 4) * 0.4f);
            float rise = (10.0f + StageBackdrop.unit(spark, 5) * 22.0f) * age * life / 1000.0f;
            float sway = (float)Math.sin((double)(age * life / 700.0f) + (double)StageBackdrop.unit(spark, 6) * Math.PI * 2.0) * 6.0f;
            float envelope = age < 0.15f ? age / 0.15f : (age > 0.7f ? (1.0f - age) / 0.3f : 1.0f);
            float twinkle = 0.6f + 0.4f * (float)Math.sin(age * life / 140.0f + StageBackdrop.unit(spark, 7) * 6.0f);
            float alpha = (float)Math.ceil(Math.max(0.0f, envelope * twinkle) * 4.0f) / 4.0f;
            int color = StageBackdrop.unit(spark, 8) < 0.4f ? -7558 : SPARK_GREEN;
            out[i] = new Spark(x + sway, y0 - rise, StageBackdrop.unit(spark, 9) < 0.3f ? 8.0f : 5.0f, (Math.round(alpha * 255.0f) & 0xFF) << 24 | color & 0xFFFFFF);
        }
        return out;
    }

    static float unit(long seed, int salt) {
        long h = seed * -7046029254386353131L + (long)salt * -4417276706812531889L;
        h ^= h >>> 31;
        h *= -4658895280553007687L;
        h ^= h >>> 29;
        return (float)(h >>> 11 & 0xFFFFFFL) / 1.6777216E7f;
    }

    static int shade(int color, float amount) {
        return StageBackdrop.blend(color, -1, amount);
    }

    static int mixBlack(int color, float amount) {
        return StageBackdrop.blend(color, -16777216, amount);
    }

    static int blend(int from, int to, float t) {
        if (t <= 0.0f) {
            return from;
        }
        if (t >= 1.0f) {
            return to;
        }
        int r = Math.round((float)(from >> 16 & 0xFF) + (float)((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
        int g = Math.round((float)(from >> 8 & 0xFF) + (float)((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
        int b = Math.round((float)(from & 0xFF) + (float)((to & 0xFF) - (from & 0xFF)) * t);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static final class Spark {
        public final float x;
        public final float y;
        public final float size;
        public final int color;

        Spark(float x, float y, float size, int color) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.color = color;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

public final class ItemInspect {
    public static final String TURN = "turn";
    public static final String FLIP = "flip";
    public static final String SPIN = "spin";
    public static final String KNIFE = "knife";
    static final long DURATION_NANOS = 2400000000L;
    static final int FRAME_SIZE = 7;
    private static final float[][] TURN_FRAMES = new float[][]{{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f}, {0.16f, -0.1f, 0.1f, 0.06f, -55.0f, 18.0f, -12.0f}, {0.42f, -0.12f, 0.12f, 0.08f, -65.0f, 22.0f, -18.0f}, {0.58f, -0.06f, 0.14f, 0.1f, 55.0f, -12.0f, -28.0f}, {0.82f, -0.04f, 0.12f, 0.08f, 62.0f, -16.0f, -30.0f}, {1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f}};
    private static final float[][] FLIP_FRAMES = new float[][]{{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f}, {0.14f, -0.08f, 0.04f, 0.04f, -40.0f, 10.0f, 0.0f}, {0.36f, -0.08f, 0.26f, 0.04f, -40.0f, 10.0f, -360.0f}, {0.52f, -0.08f, 0.06f, 0.06f, -40.0f, 10.0f, -360.0f}, {0.76f, -0.05f, 0.1f, 0.08f, 58.0f, -14.0f, -380.0f}, {1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, -360.0f}};
    private static final float[][] SPIN_FRAMES = new float[][]{{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f}, {0.18f, -0.1f, 0.1f, 0.08f, -50.0f, 15.0f, -10.0f}, {0.62f, -0.1f, 0.12f, 0.08f, -410.0f, 15.0f, -10.0f}, {0.84f, -0.06f, 0.08f, 0.06f, -360.0f, 6.0f, -4.0f}, {1.0f, 0.0f, 0.0f, 0.0f, -360.0f, 0.0f, 0.0f}};
    private static final float[][] KNIFE_FRAMES = new float[][]{{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f}, {0.1f, -0.06f, 0.1f, 0.06f, -30.0f, 10.0f, -20.0f}, {0.3f, -0.1f, 0.16f, 0.1f, -34.0f, 160.0f, -24.0f}, {0.46f, -0.1f, 0.16f, 0.1f, -34.0f, 340.0f, -24.0f}, {0.6f, -0.12f, 0.16f, 0.12f, 62.0f, 366.0f, -16.0f}, {0.78f, -0.12f, 0.17f, 0.12f, 74.0f, 372.0f, -14.0f}, {0.9f, -0.06f, 0.06f, 0.04f, 12.0f, 362.0f, -6.0f}, {1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 360.0f, 0.0f}};
    private long startedAt;
    private boolean running;
    private int stackKey;
    private String style = "turn";

    public static String[] styles() {
        return new String[]{TURN, "\u041f\u043e\u0432\u043e\u0440\u043e\u0442", FLIP, "\u041f\u043e\u0434\u0431\u0440\u043e\u0441", SPIN, "\u0412\u0440\u0430\u0449\u0435\u043d\u0438\u0435", KNIFE, "\u041d\u043e\u0436\u0435\u0432\u043e\u0439"};
    }

    public static String[] plusStyles() {
        return new String[]{FLIP, SPIN, KNIFE};
    }

    public void start(String chosen, long nanos) {
        this.style = chosen == null ? TURN : chosen;
        this.startedAt = nanos;
        this.running = true;
        this.stackKey = 0;
    }

    public void stop() {
        this.running = false;
    }

    public boolean running() {
        return this.running;
    }

    public boolean pose(int side, float swing, int heldKey, long nanos, float[] out) {
        if (!this.running) {
            return false;
        }
        if (this.stackKey == 0) {
            this.stackKey = heldKey;
        }
        float progress = (float)(nanos - this.startedAt) / 2.4E9f;
        if (swing > 0.0f || heldKey != this.stackKey || progress >= 1.0f || progress < 0.0f) {
            this.running = false;
            return false;
        }
        ItemInspect.sample(ItemInspect.frames(this.style), progress, side, out);
        return true;
    }

    public float progress(long nanos) {
        float progress = this.running ? (float)(nanos - this.startedAt) / 2.4E9f : 0.0f;
        return progress >= 1.0f || progress < 0.0f ? 0.0f : progress;
    }

    static float[][] frames(String style) {
        if (FLIP.equals(style)) {
            return FLIP_FRAMES;
        }
        if (SPIN.equals(style)) {
            return SPIN_FRAMES;
        }
        if (KNIFE.equals(style)) {
            return KNIFE_FRAMES;
        }
        return TURN_FRAMES;
    }

    static void sample(float[][] frames, float progress, int side, float[] out) {
        int next;
        for (next = 1; next < frames.length - 1 && frames[next][0] < progress; ++next) {
        }
        float[] to = frames[next];
        float[] from = frames[next - 1];
        float span = to[0] - from[0];
        float t = span <= 0.0f ? 1.0f : Math.max(0.0f, Math.min(1.0f, (progress - from[0]) / span));
        float eased = t * t * (3.0f - 2.0f * t);
        out[0] = (float)side * ItemInspect.mix(from[1], to[1], eased);
        out[1] = ItemInspect.mix(from[2], to[2], eased);
        out[2] = ItemInspect.mix(from[3], to[3], eased);
        out[3] = (float)side * ItemInspect.mix(from[4], to[4], eased);
        out[4] = (float)side * ItemInspect.mix(from[5], to[5], eased);
        out[5] = ItemInspect.mix(from[6], to[6], eased);
        out[6] = 0.0f;
    }

    private static float mix(float from, float to, float t) {
        return from + (to - from) * t;
    }
}


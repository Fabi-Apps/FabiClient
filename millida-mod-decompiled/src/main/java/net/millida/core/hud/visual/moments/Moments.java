/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.moments;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.visual.photo.Shutter;

public final class Moments {
    public static final int HEIGHT = 108;
    public static final int CAPACITY = 24;
    public static final String EVERY = "every";
    public static final int DEFAULT_EVERY_SECONDS = 20;
    static final long CARD_ONLY_EVERY_MS = 60000L;
    static final long STALE_MS = 1000L;
    static final int MAX_WIDTH = 512;
    private static final Frame[] RING = new Frame[24];
    private static int next;
    private static int count;
    private static long lastAt;
    private static volatile boolean ready;
    private static volatile boolean ownReader;
    private static volatile long observedAt;

    private Moments() {
    }

    public static void observe(HudSnapshot game, long now) {
        boolean dead = game.health > -0.5f && game.health <= 0.0f;
        ready = game.inWorld && !game.screenOpen && !dead && !game.hideGui;
        observedAt = now;
    }

    static long every() {
        if (HudHooks.active("death_moments")) {
            return (long)Math.max(5, HudHooks.integer("death_moments", EVERY, 20)) * 1000L;
        }
        return HudHooks.active("session_card") ? 60000L : 0L;
    }

    public static synchronized boolean claim(long now) {
        long seen = observedAt;
        if (!ready || seen == Long.MIN_VALUE || now - seen > 1000L || Shutter.pending()) {
            return false;
        }
        long every = Moments.every();
        if (every <= 0L || lastAt != Long.MIN_VALUE && now - lastAt < every && now >= lastAt) {
            return false;
        }
        lastAt = now;
        return true;
    }

    public static void offer(byte[] rgbaBottomUp, int width, int height, long at) {
        if (rgbaBottomUp == null || width <= 0 || height <= 0 || width > 512 || rgbaBottomUp.length < width * height * 4) {
            return;
        }
        int[] argb = new int[width * height];
        for (int y = 0; y < height; ++y) {
            int row = (height - 1 - y) * width * 4;
            for (int x = 0; x < width; ++x) {
                int i = row + x * 4;
                argb[y * width + x] = 0xFF000000 | (rgbaBottomUp[i] & 0xFF) << 16 | (rgbaBottomUp[i + 1] & 0xFF) << 8 | rgbaBottomUp[i + 2] & 0xFF;
            }
        }
        Moments.store(new Frame(argb, width, height, at));
    }

    public static void offerArgb(int[] argb, int width, int height, long at) {
        if (argb == null || width <= 0 || height <= 0 || width > 512 || argb.length < width * height) {
            return;
        }
        Moments.store(new Frame(argb, width, height, at));
    }

    public static int width(int sourceWidth, int sourceHeight) {
        int h = Moments.height(sourceHeight);
        return sourceHeight <= 0 ? 0 : Math.max(2, Math.round((float)(h * sourceWidth) / (float)sourceHeight)) & 0xFFFFFFFE;
    }

    public static int height(int sourceHeight) {
        return Math.min(108, sourceHeight) & 0xFFFFFFFE;
    }

    public static void ownReader() {
        ownReader = true;
    }

    public static boolean hasOwnReader() {
        return ownReader;
    }

    static synchronized void store(Frame frame) {
        Moments.RING[Moments.next] = frame;
        next = (next + 1) % 24;
        count = Math.min(24, count + 1);
    }

    public static synchronized List<Frame> recent(int max) {
        int take;
        ArrayList<Frame> out = new ArrayList<Frame>();
        for (int i = take = Math.min(Math.max(0, max), count); i >= 1; --i) {
            out.add(RING[((next - i) % 24 + 24) % 24]);
        }
        return out;
    }

    public static synchronized List<Frame> spread(int max) {
        List<Frame> all = Moments.recent(count);
        if (all.size() <= max || max <= 0) {
            return all;
        }
        ArrayList<Frame> out = new ArrayList<Frame>();
        for (int i = 0; i < max; ++i) {
            out.add(all.get(Math.round((float)(i * (all.size() - 1)) / (float)(max - 1))));
        }
        return out;
    }

    public static synchronized void clear() {
        for (int i = 0; i < 24; ++i) {
            Moments.RING[i] = null;
        }
        next = 0;
        count = 0;
        lastAt = Long.MIN_VALUE;
    }

    static {
        lastAt = Long.MIN_VALUE;
        observedAt = Long.MIN_VALUE;
    }

    public static final class Frame {
        public final int[] argb;
        public final int width;
        public final int height;
        public final long at;

        Frame(int[] argb, int width, int height, long at) {
            this.argb = argb;
            this.width = width;
            this.height = height;
            this.at = at;
        }
    }
}


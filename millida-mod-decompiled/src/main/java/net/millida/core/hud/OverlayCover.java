/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

public final class OverlayCover {
    static final long BOSS_FRESH_MS = 500L;
    static final long TITLE_HOLD_MS = 5000L;
    private static long bossAt = Long.MIN_VALUE;
    private static int bossCount;
    private static long titleAt;

    private OverlayCover() {
    }

    public static long now() {
        return System.nanoTime() / 1000000L;
    }

    public static synchronized void reportBossBars(int count, long now) {
        bossCount = Math.max(0, count);
        bossAt = now;
    }

    public static synchronized void title(long now) {
        titleAt = now;
    }

    public static synchronized int bossBars(int snapshot, long now) {
        int drawn = bossAt != Long.MIN_VALUE && now - bossAt >= 0L && now - bossAt <= 500L ? bossCount : 0;
        return Math.max(Math.max(0, snapshot), drawn);
    }

    public static synchronized boolean titleUp(long now) {
        return titleAt != Long.MIN_VALUE && now - titleAt >= 0L && now - titleAt <= 5000L;
    }

    public static synchronized void reset() {
        bossAt = Long.MIN_VALUE;
        bossCount = 0;
        titleAt = Long.MIN_VALUE;
    }

    static {
        titleAt = Long.MIN_VALUE;
    }
}


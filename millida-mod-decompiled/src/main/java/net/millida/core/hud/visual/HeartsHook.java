/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class HeartsHook {
    public static final long LIVE_MILLIS = 300L;
    private static volatile long last = -301L;

    private HeartsHook() {
    }

    public static void asked() {
        last = System.currentTimeMillis();
    }

    public static boolean live() {
        return HeartsHook.live(System.currentTimeMillis());
    }

    static boolean live(long now) {
        return now - last <= 300L;
    }

    static void reset() {
        last = -301L;
    }
}


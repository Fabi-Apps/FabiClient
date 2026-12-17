/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

public final class FgHooks {
    private static volatile boolean levelBefore;
    private static volatile boolean levelAfter;
    private static volatile boolean present;
    private static volatile boolean swap;

    private FgHooks() {
    }

    static void levelBefore() {
        levelBefore = true;
    }

    static void levelAfter() {
        levelAfter = true;
    }

    static void present() {
        present = true;
    }

    public static void swap() {
        swap = true;
    }

    public static boolean upscalingReady() {
        return levelBefore && levelAfter;
    }

    public static boolean frameGenerationReady() {
        return FgHooks.upscalingReady() && present && swap;
    }
}


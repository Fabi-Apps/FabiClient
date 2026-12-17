/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

public final class ComfortScale {
    static final float PER_STEP = 400.0f;
    static final float PER_STEP_RETINA = 500.0f;

    private ComfortScale() {
    }

    public static int pick(int height, int gameAuto) {
        return ComfortScale.pick(height, gameAuto, 1);
    }

    public static int pick(int height, int gameAuto, int ratio) {
        int comfort = ratio >= 2 ? Math.max(1, Math.round((float)height / (float)ratio / 500.0f)) * ratio : Math.max(2, Math.round((float)height / 400.0f));
        return Math.max(1, Math.min(gameAuto, comfort));
    }
}


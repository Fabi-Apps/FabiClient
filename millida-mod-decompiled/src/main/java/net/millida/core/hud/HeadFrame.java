/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

public final class HeadFrame {
    static final float SPAN_PER_WIDTH = 1.1f;
    static final float MIN_SPAN = 0.5f;
    static final float MAX_SPAN = 4.0f;

    private HeadFrame() {
    }

    public static int pixelsPerBlock(int box, float width) {
        float span = Math.max(0.5f, Math.min(4.0f, width * 1.1f));
        return Math.max(1, Math.round((float)box / span));
    }
}


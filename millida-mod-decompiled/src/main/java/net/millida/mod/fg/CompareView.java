/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.TexView;

public final class CompareView {
    private static TexView source;
    private static int sourceWidth;
    private static int sourceHeight;
    private static float jitterPixX;
    private static float jitterPixY;
    private static int scalePercent;

    private CompareView() {
    }

    static void offer(TexView view, int width, int height, int outWidth, float jitterX, float jitterY) {
        if (FgConfig.get().isCompareView() && view != null && width > 0 && height > 0) {
            source = view;
            sourceWidth = width;
            sourceHeight = height;
            jitterPixX = jitterX;
            jitterPixY = jitterY;
            scalePercent = outWidth > 0 ? Math.round((float)width * 100.0f / (float)outWidth) : 100;
        } else {
            source = null;
        }
    }

    static void clear() {
        source = null;
    }

    static TexView source() {
        return source;
    }

    static float uvOffsetX() {
        return -jitterPixX / (float)sourceWidth;
    }

    static float uvOffsetY() {
        return -jitterPixY / (float)sourceHeight;
    }

    public static int scalePercent() {
        return scalePercent;
    }

    static {
        scalePercent = 100;
    }
}


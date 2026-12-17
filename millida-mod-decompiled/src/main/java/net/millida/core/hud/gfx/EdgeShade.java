/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;

public final class EdgeShade {
    public static final int MAX_ROWS = 256;

    private EdgeShade() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void paint(HudCanvas canvas, float x, float y, float width, float height, float depth, int rgb, int edgeAlpha) {
        if (depth <= 0.0f || edgeAlpha <= 0 || width <= 0.0f || height <= 0.0f) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        int right = Math.round((x + width) * (float)scale);
        int bottom = Math.round((y + height) * (float)scale);
        int depthPx = Math.min(Math.round(depth * (float)scale), Math.min(right - left, bottom - top) / 2);
        if (depthPx <= 0) {
            return;
        }
        int step = EdgeShade.rowHeight(depthPx);
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        try {
            for (int p = 0; p < depthPx; p += step) {
                int a = EdgeShade.alpha(edgeAlpha, p, depthPx);
                if (a <= 0) {
                    break;
                }
                int argb = Gfx.fade(a << 24 | rgb & 0xFFFFFF);
                int q = Math.min(p + step, depthPx);
                canvas.fill(left, top + p, right, top + q, argb);
                canvas.fill(left, bottom - q, right, bottom - p, argb);
                canvas.fill(left + p, top, left + q, bottom, argb);
                canvas.fill(right - q, top, right - p, bottom, argb);
            }
        }
        finally {
            canvas.pop();
        }
    }

    static int rowHeight(int depthPx) {
        return Math.max(1, (depthPx + 256 - 1) / 256);
    }

    public static int alpha(int edgeAlpha, int pixels, int depthPx) {
        if (depthPx <= 0 || pixels >= depthPx) {
            return 0;
        }
        float left = (float)(depthPx - pixels) / (float)depthPx;
        return Math.round((float)edgeAlpha * left * left);
    }
}


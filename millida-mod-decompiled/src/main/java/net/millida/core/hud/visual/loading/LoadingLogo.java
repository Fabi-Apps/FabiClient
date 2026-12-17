/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.HudCanvas;

final class LoadingLogo {
    static final int UNITS = 120;
    static final int HALF = 60;

    private LoadingLogo() {
    }

    static void mojang(HudCanvas canvas, Object logo, float x, float y, float width, float height, int argb) {
        if (logo == null || argb >>> 24 == 0) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        int x0 = Math.round(x * (float)scale);
        int middle = Math.round((x + width / 2.0f) * (float)scale);
        int x1 = Math.round((x + width) * (float)scale);
        int y0 = Math.round(y * (float)scale);
        int y1 = Math.round((y + height) * (float)scale);
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        canvas.imageRegion(logo, x0, y0, middle - x0, y1 - y0, 120, 120, 0, 0, 120, 60, argb);
        canvas.imageRegion(logo, middle, y0, x1 - middle, y1 - y0, 120, 120, 0, 60, 120, 60, argb);
        canvas.pop();
    }
}


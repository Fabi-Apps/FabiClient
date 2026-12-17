/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;

public final class Cover {
    private static final int CELLS = 5;

    private Cover() {
    }

    public static void draw(HudCanvas canvas, float x, float y, float size, int seed, int tint) {
        int base = Cover.shade(tint, 0.38f);
        Gfx.rect(canvas, x, y, size, size, base);
        int state = seed * -1640531535 + 2135587861;
        float cell = size / 5.0f;
        for (int row = 0; row < 5; ++row) {
            for (int column = 0; column < 3; ++column) {
                int pick = (state = state * 1103515245 + 12345) >>> 16 & 7;
                if (pick < 3) continue;
                int colour = pick < 6 ? tint : Cover.shade(tint, 1.35f);
                Gfx.rect(canvas, x + (float)column * cell, y + (float)row * cell, cell, cell, colour);
                if (column >= 2) continue;
                Gfx.rect(canvas, x + (float)(4 - column) * cell, y + (float)row * cell, cell, cell, colour);
            }
        }
    }

    static int shade(int argb, float factor) {
        int r = Math.min(255, Math.round((float)(argb >> 16 & 0xFF) * factor));
        int g = Math.min(255, Math.round((float)(argb >> 8 & 0xFF) * factor));
        int b = Math.min(255, Math.round((float)(argb & 0xFF) * factor));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}


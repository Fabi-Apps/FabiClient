/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.loading.LoadingBlocks;
import net.millida.core.hud.visual.loading.LoadingEase;
import net.millida.core.hud.visual.loading.LoadingFrame;
import net.millida.core.hud.visual.loading.LoadingLayout;
import net.millida.core.hud.visual.loading.LoadingNoise;

final class LoadingBlockBar {
    static final int BLOCKS = 20;
    static final float FILL = 0.7f;
    static final float DEPTH = 0.22f;
    static final float RISE = 1.4f;
    static final float EMPTY_ALPHA = 0.16f;

    private LoadingBlockBar() {
    }

    static void paint(HudCanvas canvas, LoadingFrame frame, LoadingLayout layout, int fromRgb, int toRgb) {
        if (frame.bar <= 0.0f) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        float length = layout.barLength * (float)scale;
        float slot = length / 20.0f;
        float cube = Math.max(2.0f, (float)Math.round(slot * 0.7f));
        float depth = Math.max(1.0f, (float)Math.round(cube * 0.22f));
        float start = layout.centreX * (float)scale - length / 2.0f + (slot - cube) / 2.0f;
        float top = Math.round(layout.barY * (float)scale - cube / 2.0f);
        float filled = frame.done ? 20.0f : frame.progress * 20.0f;
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        for (int i = 0; i < 20; ++i) {
            float x = Math.round(start + (float)i * slot);
            float f = LoadingEase.clamp(filled - (float)i);
            if (f < 1.0f) {
                canvas.fill(Math.round(x), Math.round(top), Math.round(x + cube), Math.round(top + cube), LoadingNoise.argb(0xFFFFFF, 0.16f * frame.bar));
            }
            if (f <= 0.0f) continue;
            float rise = frame.done ? 0.0f : (1.0f - LoadingEase.outBack(f)) * cube * 1.4f;
            int colour = LoadingNoise.mix(fromRgb, toRgb, (float)i / 19.0f);
            LoadingBlocks.solid(canvas, x, top - rise, cube, cube, depth, colour, (frame.done ? 1.0f : LoadingEase.clamp(f * 3.0f)) * frame.bar);
        }
        canvas.pop();
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.visual.loading.LoadingBlockBar;
import net.millida.core.hud.visual.loading.LoadingBlocks;
import net.millida.core.hud.visual.loading.LoadingEase;
import net.millida.core.hud.visual.loading.LoadingFrame;
import net.millida.core.hud.visual.loading.LoadingLayout;
import net.millida.core.hud.visual.loading.LoadingLook;
import net.millida.core.hud.visual.loading.LoadingMark;
import net.millida.core.hud.visual.loading.LoadingMosaic;
import net.millida.core.hud.visual.loading.LoadingPickaxe;
import net.millida.core.hud.visual.loading.LoadingStyle;
import net.millida.core.hud.visual.loading.LoadingTerrain;

final class LoadingPainter {
    static final int TEXTURE_UNITS = 120;
    static final int HALF_UNITS = 60;
    static final int SLICES_PER_HALF = 8;
    static final int SLICE_UNITS = 15;
    static final float RISE = 0.55f;
    static final float PIECE_SHOW = 0.6f;
    static final float TRACK_ALPHA = 0.22f;
    static final int STONE_BAR = 0xA9A9A9;

    private LoadingPainter() {
    }

    static void paint(HudCanvas canvas, LoadingFrame frame, LoadingLook look, LoadingBlocks blocks, LoadingPickaxe pickaxe, int width, int height, int vanillaArgb, Object mojangLogo) {
        if (!LoadingPainter.usable(canvas, look)) {
            throw new IllegalStateException("loading screen art did not load");
        }
        LoadingLayout layout = LoadingLayout.of(width, height);
        boolean monochrome = (vanillaArgb & 0xFFFFFF) == 0;
        int rgb = look.style == LoadingStyle.LOGO ? 0x131314 : look.backdrop.rgb(vanillaArgb);
        int background = Math.round(255.0f * LoadingEase.clamp(frame.background));
        if (background > 0) {
            canvas.fill(0, 0, width, height, background << 24 | rgb);
        }
        LoadingPainter.prepare(canvas, look);
        switch (look.style) {
            case LOGO: {
                LoadingMark.paint(canvas, frame, width, height);
                break;
            }
            case BLOCKS: {
                blocks.paint(canvas, frame, LoadingMosaic.mojang(), mojangLogo, monochrome, layout.centreX, layout.centreY, layout.logoWidth * frame.logoScale, layout.logoHeight * frame.logoScale, height);
                break;
            }
            case PICKAXE: {
                pickaxe.paint(canvas, frame, layout, mojangLogo, monochrome, height);
                break;
            }
            default: {
                if (!(frame.logoAlpha > 0.0f)) break;
                LoadingPainter.mojang(canvas, frame, layout, mojangLogo);
            }
        }
        if (look.progressBar && frame.bar > 0.0f) {
            if (look.style == LoadingStyle.LOGO) {
                LoadingMark.bar(canvas, frame, width, height);
            } else if (look.style == LoadingStyle.BLOCKS) {
                LoadingBlockBar.paint(canvas, frame, layout, 0xFFFFFF, 0xFFFFFF);
            } else if (look.style == LoadingStyle.PICKAXE) {
                LoadingBlockBar.paint(canvas, frame, layout, 0xA9A9A9, 0xFFFFFF);
            } else {
                LoadingPainter.bar(canvas, frame, layout, -1);
            }
        }
    }

    static boolean usable(HudCanvas canvas, LoadingLook look) {
        return look.style != LoadingStyle.LOGO || LoadingMark.word(canvas) != null;
    }

    static void prepare(HudCanvas canvas, LoadingLook look) {
        if (look.style == LoadingStyle.LOGO) {
            LoadingMark.word(canvas);
        } else if (look.style == LoadingStyle.BLOCKS) {
            LoadingMosaic.mojang();
        } else if (look.style == LoadingStyle.PICKAXE) {
            LoadingTerrain.texture(canvas);
        }
    }

    private static void mojang(HudCanvas canvas, LoadingFrame frame, LoadingLayout layout, Object logo) {
        if (logo == null) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        float height = layout.logoHeight * frame.logoScale;
        float slice = layout.logoHeight * 4.0f * frame.logoScale / 16.0f;
        float left = layout.centreX - slice * 16.0f / 2.0f;
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        for (int index = 0; index < 16; ++index) {
            float progress = LoadingEase.clamp(frame.since((float)index * 45.0f) / 560.0f);
            float alpha = LoadingEase.outCubic(progress / 0.6f) * frame.logoAlpha;
            int a = Math.round(255.0f * alpha);
            if (a <= 0) continue;
            float direction = (index & 1) == 0 ? 1.0f : -1.0f;
            float offset = direction * (1.0f - LoadingEase.outBack(progress)) * 0.55f * height;
            float top = layout.centreY - height / 2.0f + offset;
            int x0 = Math.round((left + (float)index * slice) * (float)scale);
            int x1 = Math.round((left + (float)(index + 1) * slice) * (float)scale);
            int y0 = Math.round(top * (float)scale);
            int y1 = Math.round((top + height) * (float)scale);
            int column = index % 8;
            int row = index / 8;
            canvas.imageRegion(logo, x0, y0, x1 - x0, y1 - y0, 120, 120, column * 15, row * 60, 15, 60, a << 24 | 0xFFFFFF);
        }
        canvas.pop();
    }

    private static void bar(HudCanvas canvas, LoadingFrame frame, LoadingLayout layout, int colour) {
        float thick = layout.barThickness;
        float length = layout.barLength;
        float x = layout.centreX - length / 2.0f;
        float y = layout.barY - thick / 2.0f;
        Gfx.pushAlpha(frame.bar);
        Gfx.roundRect(canvas, x, y, length, thick, thick / 2.0f, Math.round(56.1f) << 24 | 0xFFFFFF);
        float filled = length * frame.progress;
        if (filled > 0.0f) {
            Gfx.roundRect(canvas, x, y, Math.max(filled, Math.min(thick, length)), thick, thick / 2.0f, colour);
        }
        Gfx.popAlpha();
    }
}


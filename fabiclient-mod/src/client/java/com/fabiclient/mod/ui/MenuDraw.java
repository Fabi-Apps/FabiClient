package com.fabiclient.mod.ui;

import com.fabiclient.mod.ui.theme.ThemeLibrary;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Dibujo de formas redondeadas y efectos de cristal sobre GuiGraphics (Mojang 1.21.11).
 * Portado y simplificado de Velo Client MenuDraw.java (MIT) para la capa moderna.
 */
public final class MenuDraw {
    private MenuDraw() {}

    public static void fillRounded(GuiGraphics gfx, int x, int y, int w, int h, int radius, int color) {
        fillRounded(gfx, (float) x, (float) y, (float) w, (float) h, (float) radius, color);
    }

    public static void fillRounded(GuiGraphics gfx, float x, float y, float w, float h, float radius, int color) {
        if (gfx == null || (color >>> 24) == 0 || w <= 0f || h <= 0f) return;
        fillRoundedGradient(gfx, x, y, w, h, radius, color, color);
    }

    public static void fillRoundedGradient(GuiGraphics gfx, float x, float y, float w, float h,
                                           float radius, int topColor, int bottomColor) {
        if (gfx == null || w <= 0f || h <= 0f) return;
        if ((topColor >>> 24) == 0 && (bottomColor >>> 24) == 0) return;
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.max(1, Math.round(w));
        int ih = Math.max(1, Math.round(h));
        float r = Math.max(0f, Math.min(radius, Math.min(iw, ih) / 2f));
        if (r <= 0.5f) {
            if (topColor == bottomColor) {
                gfx.fill(ix, iy, ix + iw, iy + ih, topColor);
            } else {
                gfx.fillGradient(ix, iy, ix + iw, iy + ih, topColor, bottomColor);
            }
            return;
        }
        for (int py = 0; py < ih; py++) {
            float t = ih <= 1 ? 0f : py / (float) (ih - 1);
            int color = topColor == bottomColor ? topColor : ThemeLibrary.mix(topColor, bottomColor, t);
            if ((color >>> 24) == 0) continue;
            int[] span = rowSpan(py + 0.5f, iw, ih, r);
            if (span[1] > span[0]) {
                gfx.fill(ix + span[0], iy + py, ix + span[1], iy + py + 1, color);
            }
        }
    }

    /** Solo las esquinas superiores redondeadas (p.ej. barra de acento superior). */
    public static void fillRoundedTop(GuiGraphics gfx, int x, int y, int w, int h, int radius, int color) {
        if (gfx == null || (color >>> 24) == 0 || w <= 0 || h <= 0) return;
        float r = Math.max(0f, Math.min(radius, Math.min(w, h) / 2f));
        for (int py = 0; py < h; py++) {
            float inset = 0f;
            if (py < r) {
                float dy = r - (py + 0.5f);
                inset = r - (float) Math.sqrt(Math.max(0f, r * r - dy * dy));
            }
            int x0 = Math.round(x + inset);
            int x1 = Math.round(x + w - inset);
            if (x1 > x0) gfx.fill(x0, y + py, x1, y + py + 1, color);
        }
    }

    public static void strokeRounded(GuiGraphics gfx, float x, float y, float w, float h,
                                     float radius, float thickness, int color) {
        if (gfx == null || (color >>> 24) == 0 || w <= 0f || h <= 0f || thickness <= 0f) return;
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.max(1, Math.round(w));
        int ih = Math.max(1, Math.round(h));
        float r = Math.max(0f, Math.min(radius, Math.min(iw, ih) / 2f));
        float t = Math.min(thickness, Math.min(iw, ih) / 2f);
        if (t <= 0.1f) return;
        int innerW = Math.round(iw - 2f * t);
        int innerH = Math.round(ih - 2f * t);
        float innerR = Math.max(0f, r - t);
        int innerX = Math.round(ix + t);
        int innerY = Math.round(iy + t);
        for (int py = 0; py < ih; py++) {
            int[] outer = rowSpan(py + 0.5f, iw, ih, r);
            int ox0 = ix + outer[0];
            int ox1 = ix + outer[1];
            if (ox1 <= ox0) continue;
            int iyRel = py - Math.round(t);
            int[] inner = null;
            if (iyRel >= 0 && iyRel < innerH && innerW > 0) {
                inner = rowSpan(iyRel + 0.5f, innerW, innerH, innerR);
            }
            if (inner == null || inner[1] <= inner[0]) {
                gfx.fill(ox0, iy + py, ox1, iy + py + 1, color);
            } else {
                int sx0 = innerX + inner[0];
                int sx1 = innerX + inner[1];
                if (sx0 > ox0) gfx.fill(ox0, iy + py, Math.min(sx0, ox1), iy + py + 1, color);
                if (sx1 < ox1) gfx.fill(Math.max(sx1, ox0), iy + py, ox1, iy + py + 1, color);
            }
        }
    }

    public static void strokeRounded(GuiGraphics gfx, int x, int y, int w, int h, int radius, int thickness, int color) {
        strokeRounded(gfx, (float) x, (float) y, (float) w, (float) h, (float) radius, (float) thickness, color);
    }

    public static void shadow(GuiGraphics gfx, int x, int y, int w, int h, int radius, int spread, int color) {
        if (gfx == null || spread <= 0 || (color >>> 24) == 0) return;
        int baseAlpha = (color >>> 24) & 0xFF;
        int rgb = color & 0x00FFFFFF;
        for (int i = spread; i >= 1; i--) {
            int alpha = Math.max(1, baseAlpha / (i + 1));
            int c = (alpha << 24) | rgb;
            fillRounded(gfx, x - i, y - i + Math.max(1, spread / 3), w + 2 * i, h + 2 * i, radius + i, c);
        }
    }

    public static void fillCircle(GuiGraphics gfx, float cx, float cy, float radius, int color) {
        fillRounded(gfx, cx - radius, cy - radius, radius * 2f, radius * 2f, radius, color);
    }

    public static void strokeCircle(GuiGraphics gfx, float cx, float cy, float radius, float thickness, int color) {
        strokeRounded(gfx, cx - radius, cy - radius, radius * 2f, radius * 2f, radius, thickness, color);
    }

    public static void radialGlow(GuiGraphics gfx, float cx, float cy, float radius, int color) {
        if (gfx == null || radius <= 0f) return;
        int baseAlpha = (color >>> 24) & 0xFF;
        int rgb = color & 0x00FFFFFF;
        int layers = 6;
        for (int i = layers; i >= 1; i--) {
            float r = radius * (i / (float) layers);
            int alpha = Math.max(1, baseAlpha / (i + 1));
            fillCircle(gfx, cx, cy, r, (alpha << 24) | rgb);
        }
    }

    public static void horizontalGradient(GuiGraphics gfx, int x, int y, int w, int h, int left, int right) {
        if (gfx == null || w <= 0 || h <= 0) return;
        int steps = Math.min(32, Math.max(1, w / 4));
        for (int i = 0; i < steps; i++) {
            int x0 = x + Math.round(w * (i / (float) steps));
            int x1 = x + Math.round(w * ((i + 1) / (float) steps));
            float t = steps <= 1 ? 0f : i / (float) (steps - 1);
            int c = ThemeLibrary.mix(left, right, t);
            if (x1 > x0) gfx.fill(x0, y, x1, y + h, c);
        }
    }

    public static void line(GuiGraphics gfx, float x1, float y1, float x2, float y2, float thickness, int color) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 0.01f) return;
        int steps = Math.max(1, Math.round(len * 0.75f));
        float half = Math.max(0.5f, thickness * 0.5f);
        for (int i = 0; i <= steps; i++) {
            float t = i / (float) steps;
            float px = x1 + dx * t;
            float py = y1 + dy * t;
            int ix = Math.round(px - half);
            int iy = Math.round(py - half);
            int size = Math.max(1, Math.round(thickness));
            gfx.fill(ix, iy, ix + size, iy + size, color);
        }
    }

    private static int[] rowSpan(float py, int w, int h, float r) {
        float inset = 0f;
        if (r > 0f) {
            float dy = 0f;
            if (py < r) {
                dy = r - py;
            } else if (py > h - r) {
                dy = py - (h - r);
            }
            if (dy > 0f) {
                inset = r - (float) Math.sqrt(Math.max(0f, r * r - dy * dy));
            }
        }
        int x0 = Math.round(inset);
        int x1 = Math.round(w - inset);
        if (x1 < x0) x1 = x0;
        return new int[] {x0, x1};
    }
}

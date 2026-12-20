package com.fabiclient.mod.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class UiGfx {
    private UiGfx() {}

    public static void panel(GuiGraphics gfx, int x, int y, int w, int h, int fill, int border, boolean pixel) {
        if (w <= 0 || h <= 0) return;
        if (pixel || w < 6 || h < 6) {
            gfx.fill(x, y, x + w, y + h, fill);
            if ((border >>> 24) > 0) {
                borderRect(gfx, x, y, w, h, border);
            }
            return;
        }
        // Esquinas recortadas 1px/2px suaves compatibles con render 2D nítido en cualquier GUI scale
        gfx.fill(x + 2, y, x + w - 2, y + h, fill);
        gfx.fill(x + 1, y + 1, x + 2, y + h - 1, fill);
        gfx.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, fill);
        gfx.fill(x, y + 2, x + 1, y + h - 2, fill);
        gfx.fill(x + w - 1, y + 2, x + w, y + h - 2, fill);

        if ((border >>> 24) > 0) {
            gfx.fill(x + 2, y, x + w - 2, y + 1, border);
            gfx.fill(x + 2, y + h - 1, x + w - 2, y + h, border);
            gfx.fill(x, y + 2, x + 1, y + h - 2, border);
            gfx.fill(x + w - 1, y + 2, x + w, y + h - 2, border);
            gfx.fill(x + 1, y + 1, x + 2, y + 2, border);
            gfx.fill(x + w - 2, y + 1, x + w - 1, y + 2, border);
            gfx.fill(x + 1, y + h - 2, x + 2, y + h - 1, border);
            gfx.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, border);
        }
    }

    public static void borderRect(GuiGraphics gfx, int x, int y, int w, int h, int color) {
        gfx.fill(x, y, x + w, y + 1, color);
        gfx.fill(x, y + h - 1, x + w, y + h, color);
        gfx.fill(x, y + 1, x + 1, y + h - 1, color);
        gfx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    public static void button(GuiGraphics gfx, Font font, int x, int y, int w, int h, String label, boolean hovered, boolean primary, ThemeManager.Palette p) {
        int fill = primary
            ? (hovered ? p.accentHover() : p.accent())
            : (hovered ? p.cardHover() : p.cardBg());
        int border = primary
            ? p.accentEdge()
            : (hovered ? p.accent() : p.border());
        int textCol = primary ? p.onAccent() : p.text();
        panel(gfx, x, y, w, h, fill, border, p.pixel());
        String fitted = fitText(font, label, Math.max(12, w - 10));
        int tw = font.width(fitted);
        gfx.drawString(font, fitted, x + (w - tw) / 2, y + (h - 8) / 2, textCol, !primary);
    }

    public static void toggleSwitch(GuiGraphics gfx, int x, int y, int w, int h, boolean on, boolean hovered, ThemeManager.Palette p) {
        int track = on ? (hovered ? p.accentHover() : p.accent()) : (hovered ? p.cardHover() : p.switchOff());
        panel(gfx, x, y, w, h, track, on ? p.accentEdge() : p.border(), p.pixel());
        int knobSize = Math.max(6, h - 4);
        int kx = on ? (x + w - knobSize - 2) : (x + 2);
        int ky = y + 2;
        panel(gfx, kx, ky, knobSize, knobSize, 0xFFF8FAFC, 0x33000000, p.pixel());
    }

    public static void scaledText(GuiGraphics gfx, Font font, String text, float x, float y, float scale, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return;
        gfx.pose().pushMatrix();
        gfx.pose().translate(x, y);
        gfx.pose().scale(scale, scale);
        gfx.drawString(font, text, 0, 0, color, shadow);
        gfx.pose().popMatrix();
    }

    public static String fitText(Font font, String text, int maxWidth) {
        if (text == null) return "";
        if (font.width(text) <= maxWidth) return text;
        String ellipsis = "...";
        int ew = font.width(ellipsis);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (font.width(sb.toString() + c) + ew > maxWidth) break;
            sb.append(c);
        }
        return sb + ellipsis;
    }

    public static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    public static void drawVignette(GuiGraphics gfx, int w, int h, int maxAlpha) {
        int steps = 10;
        int edge = Math.max(24, Math.min(w, h) / 6);
        for (int i = 0; i < steps; i++) {
            float k = 1f - (float) i / steps;
            int a = Math.round(maxAlpha * k * k);
            int col = a << 24;
            int d = Math.round((float) edge * i / steps);
            int band = Math.max(1, edge / steps);
            gfx.fill(0, d, w, d + band, col);
            gfx.fill(0, h - d - band, w, h - d, col);
            gfx.fill(d, 0, d + band, h, col);
            gfx.fill(w - d - band, 0, w - d, h, col);
        }
    }

    public static void drawSnow(GuiGraphics gfx, int w, int h, long nowMs) {
        int flakes = Math.min(72, Math.max(24, w / 16));
        for (int i = 0; i < flakes; i++) {
            long seed = (i * 2654435761L) ^ 0x9E3779B97F4A7C15L;
            float speed = 18f + (Math.abs(seed % 26));
            float t = (nowMs / 1000f) * speed + (Math.abs((seed >> 8) % 500));
            int sx = (int) ((Math.abs((seed >> 16) % Math.max(1, w)) + Math.sin(nowMs / 1400.0 + i) * 18.0) % Math.max(1, w));
            if (sx < 0) sx += w;
            int sy = (int) (t % Math.max(1, h + 16)) - 8;
            int sz = (i % 4 == 0) ? 2 : 1;
            int a = 80 + (i % 5) * 28;
            gfx.fill(sx, sy, sx + sz, sy + sz, (a << 24) | 0xFFFFFF);
        }
    }

    public static void renderScaledCentered(GuiGraphics gfx, Font font, String text, int cx, int y, float scale, int color) {
        int tw = Math.round(font.width(text) * scale);
        scaledText(gfx, font, text, cx - tw / 2f, y, scale, color, true);
    }

    public static int hsvToRgb(float h, float s, float v) {
        float hh = ((h % 1f) + 1f) % 1f * 6f;
        int sector = (int) Math.floor(hh);
        float f = hh - sector;
        float p = v * (1f - s);
        float q = v * (1f - s * f);
        float t = v * (1f - s * (1f - f));
        float r, g, b;
        switch (sector % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return 0xFF000000
            | (Math.round(r * 255f) << 16)
            | (Math.round(g * 255f) << 8)
            | Math.round(b * 255f);
    }

    public static float[] rgbToHsv(int argb) {
        float r = ((argb >>> 16) & 0xFF) / 255f;
        float g = ((argb >>> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float d = max - min;
        float h = 0f;
        if (d > 1e-5f) {
            if (max == r) h = ((g - b) / d) % 6f;
            else if (max == g) h = (b - r) / d + 2f;
            else h = (r - g) / d + 4f;
            h /= 6f;
            if (h < 0f) h += 1f;
        }
        float s = max <= 1e-5f ? 0f : d / max;
        return new float[] { h, s, max };
    }

    public static Font font() {
        return Minecraft.getInstance().font;
    }
}

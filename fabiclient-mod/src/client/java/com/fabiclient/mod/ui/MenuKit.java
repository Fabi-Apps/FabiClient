package com.fabiclient.mod.ui;

import com.fabiclient.mod.ui.theme.ThemeLibrary;
import com.fabiclient.mod.ui.theme.MenuStyle;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Helpers visuales del estilo Velo para los menus de FabiClient.
 */
public final class MenuKit {
    private MenuKit() {}

    public static int mix(int a, int b, float t) {
        return ThemeLibrary.mix(a, b, t);
    }

    public static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public static void text(GuiGraphics gfx, Font font, String text, int x, int y, int color) {
        if (gfx != null && text != null && !text.isEmpty()) gfx.drawString(font, text, x, y, color, false);
    }

    public static void textShadow(GuiGraphics gfx, Font font, String text, int x, int y, int color) {
        if (gfx != null && text != null && !text.isEmpty()) gfx.drawString(font, text, x, y, color, true);
    }

    public static void centered(GuiGraphics gfx, Font font, String text, int cx, int y, int color) {
        if (gfx == null || text == null || text.isEmpty()) return;
        gfx.drawString(font, text, cx - font.width(text) / 2, y, color, false);
    }

    public static String fit(Font font, String text, int maxWidth) {
        if (text == null) return "";
        if (font.width(text) <= maxWidth) return text;
        if (maxWidth <= 0) return "";
        String ellipsis = "...";
        int budget = maxWidth - font.width(ellipsis);
        if (budget <= 0) return ellipsis;
        StringBuilder out = new StringBuilder();
        int used = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int cw = font.width(String.valueOf(c));
            if (used + cw > budget) break;
            out.append(c);
            used += cw;
        }
        return out + ellipsis;
    }

    public static void scaledText(GuiGraphics gfx, Font font, String text, float x, float y,
                                  float scale, int color, boolean shadow) {
        if (gfx == null || text == null || text.isEmpty()) return;
        gfx.pose().pushMatrix();
        gfx.pose().translate(x, y);
        gfx.pose().scale(scale, scale);
        gfx.drawString(font, text, 0, 0, color, shadow);
        gfx.pose().popMatrix();
    }

    public static void centeredScaled(GuiGraphics gfx, Font font, String text, float cx, float y,
                                      float scale, int color, boolean shadow) {
        float w = font.width(text) * scale;
        scaledText(gfx, font, text, cx - w / 2f, y, scale, color, shadow);
    }

    /** Ventana de cristal Velo: sombra, fondo, borde, barra de acento superior y brillo. */
    public static void window(GuiGraphics gfx, MenuStyle st, int x, int y, int w, int h) {
        int radius = st.theme().cornerRadius() + 2;
        MenuDraw.shadow(gfx, x, y, w, h, radius, 10, 0x66000000);
        MenuDraw.fillRoundedGradient(gfx, x, y, w, h, radius,
                ColorAlpha.alpha(st.window(), 0xF2), ColorAlpha.alpha(st.window(), 0xDC));
        MenuDraw.strokeRounded(gfx, x, y, w, h, radius, 1f, st.border());
        int glow = st.accentGlow(70);
        MenuDraw.horizontalGradient(gfx, x + radius, y, Math.max(4, w - radius * 2), 2,
                ColorAlpha.alpha(st.accent(), 0x30), ColorAlpha.alpha(st.accent(), 0x30));
        int gradW = Math.max(8, Math.min(w - radius * 2, 180));
        MenuDraw.horizontalGradient(gfx, x + (w - gradW) / 2, y, gradW, 2, glow, ColorAlpha.alpha(st.accentEnd(), 0));
        MenuDraw.fillRoundedTop(gfx, x + 1, y + 1, w - 2, 1, radius, 0x14FFFFFF);
    }

    public static void card(GuiGraphics gfx, MenuStyle st, int x, int y, int w, int h, boolean hover) {
        int radius = st.theme().cornerRadius();
        MenuDraw.fillRounded(gfx, x, y, w, h, radius, hover ? st.cardHover() : st.card());
        MenuDraw.strokeRounded(gfx, x, y, w, h, radius, 1f, hover ? st.borderStrong() : st.border());
    }

    public static void button(GuiGraphics gfx, Font font, MenuStyle st, int x, int y, int w, int h,
                              String label, boolean hovered, boolean primary) {
        int radius = Math.max(4, st.theme().cornerRadius() - 2);
        if (primary) {
            int top = hovered ? st.accentHover() : st.accent();
            int bottom = hovered ? st.accent() : st.accentEnd();
            MenuDraw.fillRoundedGradient(gfx, x, y, w, h, radius, top, bottom);
            MenuDraw.strokeRounded(gfx, x, y, w, h, radius, 1f,
                    ColorAlpha.alpha(0xFFFFFFFF, hovered ? 0x44 : 0x22));
            String fitted = fit(font, label, w - 12);
            int ty = y + (h - font.lineHeight) / 2;
            centered(gfx, font, fitted, x + w / 2, ty, st.onAccent());
        } else {
            MenuDraw.fillRounded(gfx, x, y, w, h, radius, hovered ? st.cardHover() : st.card());
            MenuDraw.strokeRounded(gfx, x, y, w, h, radius, 1f, hovered ? st.accent() : st.border());
            String fitted = fit(font, label, w - 12);
            int ty = y + (h - font.lineHeight) / 2;
            centered(gfx, font, fitted, x + w / 2, ty, hovered ? st.text() : st.textMuted());
        }
    }

    public static void switchControl(GuiGraphics gfx, MenuStyle st, int x, int y, int w, int h, boolean on, boolean hovered) {
        int radius = h / 2;
        int track = on ? st.accent() : (hovered ? 0x60FFFFFF : 0x40FFFFFF);
        MenuDraw.fillRounded(gfx, x, y, w, h, radius, track);
        if (!on) MenuDraw.strokeRounded(gfx, x, y, w, h, radius, 1f, st.borderStrong());
        int knob = h - 4;
        int kx = on ? x + w - knob - 2 : x + 2;
        MenuDraw.fillRounded(gfx, kx, y + 2, knob, knob, knob / 2f, on ? st.onAccent() : 0xFFE6E8EC);
    }

    public static void pill(GuiGraphics gfx, Font font, MenuStyle st, int x, int y, int w, int h,
                            String label, boolean active, boolean hovered) {
        int radius = h / 2;
        if (active) {
            MenuDraw.fillRounded(gfx, x, y, w, h, radius, st.accentSoft(0.28f));
            MenuDraw.strokeRounded(gfx, x, y, w, h, radius, 1f, st.accent());
            centered(gfx, font, fit(font, label, w - 10), x + w / 2, y + (h - font.lineHeight) / 2, st.text());
        } else {
            MenuDraw.fillRounded(gfx, x, y, w, h, radius, hovered ? st.cardHover() : st.card());
            MenuDraw.strokeRounded(gfx, x, y, w, h, radius, 1f, hovered ? st.borderStrong() : st.border());
            centered(gfx, font, fit(font, label, w - 10), x + w / 2, y + (h - font.lineHeight) / 2,
                    hovered ? st.text() : st.textMuted());
        }
    }

    private static final class ColorAlpha {
        static int alpha(int color, int alpha) {
            return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
        }
    }
}

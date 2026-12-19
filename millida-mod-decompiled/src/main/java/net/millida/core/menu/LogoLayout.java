/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Type;
import net.millida.core.menu.LogoTier;
import net.millida.core.menu.MenuApp;

public final class LogoLayout {
    static final float MARK = 84.0f;
    static final float WORD = 64.0f;
    static final float GAP = 18.0f;
    private static final float BLOCK = 320.0f;
    static final float TO_BUTTONS = 40.0f;
    private static volatile int framebufferWidth;
    private static volatile int framebufferHeight;
    private static volatile int screenWidth;
    private static volatile int forcedRatio;

    private LogoLayout() {
    }

    public static void window(int framebufferW, int framebufferH, int screenW) {
        framebufferWidth = framebufferW;
        framebufferHeight = framebufferH;
        screenWidth = screenW;
    }

    public static void ratio(int value) {
        forcedRatio = value;
    }

    public static int ratio() {
        if (forcedRatio > 0) {
            return forcedRatio;
        }
        return Math.max(1, Math.min(2, Math.round((float)framebufferWidth / (float)Math.max(1, screenWidth))));
    }

    public static float unit(int guiWidth) {
        int ratio = LogoLayout.ratio();
        return MenuApp.unit(guiWidth, framebufferWidth / ratio, framebufferHeight / ratio);
    }

    static float top(float designHeight) {
        float group = 444.0f;
        return Math.max(120.0f, 120.0f + (designHeight - 96.0f - 120.0f - group) / 2.0f);
    }

    static void draw(HudCanvas canvas, float u, float designWidth, float logoTop, String plan) {
        float wordWidth = Type.width(canvas, "FabiClient", Type.Face.BRAND, 64.0f * u) / u;
        float total = 102.0f + wordWidth;
        float startX = LogoLayout.startX(canvas, u, designWidth, total);
        Brand.Mark mark = LogoTier.mark(plan, Brand.status());
        Brand.draw(canvas, mark, startX * u, logoTop * u, 84.0f * u);
        int word = -1;
        float wordTop = (logoTop + 42.0f) * u - Type.figureMiddle(canvas, Type.Face.BRAND, 64.0f * u);
        Type.draw(canvas, "FabiClient", (startX + 84.0f + 18.0f) * u, wordTop, Type.Face.BRAND, 64.0f * u, word);
    }

    static float startX(HudCanvas canvas, float u, float designWidth, float total) {
        return LogoLayout.centred(canvas, u, designWidth, total);
    }

    static float centred(HudCanvas canvas, float u, float designWidth, float width) {
        int scale = Math.max(1, canvas.guiScale());
        float window = framebufferWidth > 0 && Math.abs((float)framebufferWidth - designWidth * u * (float)scale) <= (float)scale ? (float)framebufferWidth : designWidth * u * (float)scale;
        float left = Math.round((window - width * u * (float)scale) / 2.0f);
        return left / (float)scale / u;
    }

    static float width(HudCanvas canvas, float u) {
        return 102.0f + Type.width(canvas, "FabiClient", Type.Face.BRAND, 64.0f * u) / u;
    }

    public static float[] spot(HudCanvas canvas, int guiWidth, int guiHeight) {
        float u = LogoLayout.unit(guiWidth);
        float wordWidth = Type.width(canvas, "FabiClient", Type.Face.BRAND, 64.0f * u) / u;
        float total = 102.0f + wordWidth;
        float top = LogoLayout.top((float)guiHeight / u);
        return new float[]{(float)guiWidth / 2.0f, (top + 42.0f) * u, total * u, 84.0f * u};
    }

    public static void drawFor(HudCanvas canvas, int guiWidth, int guiHeight) {
        float u = LogoLayout.unit(guiWidth);
        LogoLayout.draw(canvas, u, (float)guiWidth / u, LogoLayout.top((float)guiHeight / u), "");
    }
}


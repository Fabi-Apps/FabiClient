/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class XpColors {
    public static final String MODE_OPTION = "mode";
    public static final String COLOR_OPTION = "color";
    public static final String VANILLA_MODE = "vanilla";
    public static final String MILLIDA_MODE = "millida";
    public static final String RAINBOW_MODE = "rainbow";
    public static final String CUSTOM_MODE = "custom";
    public static final int VANILLA = -8323296;
    public static final int MILLIDA = -10566067;
    public static final int BAR_WIDTH = 182;
    public static final int BAR_HEIGHT = 5;
    static final long RAINBOW_MILLIS = 3000L;
    static final float RAINBOW_SATURATION = 0.7f;
    static final float EDGE_SHADE = 0.55f;
    static final float SHINE = 0.35f;

    private XpColors() {
    }

    public static int color(String mode, int custom, long now) {
        if (MILLIDA_MODE.equals(mode)) {
            return -10566067;
        }
        if (RAINBOW_MODE.equals(mode)) {
            return XpColors.rainbow(now);
        }
        if (CUSTOM_MODE.equals(mode)) {
            return 0xFF000000 | custom;
        }
        return -8323296;
    }

    static int rainbow(long now) {
        long phase = (now % 3000L + 3000L) % 3000L;
        return XpColors.hsv((float)phase / 3000.0f, 0.7f, 1.0f);
    }

    static int hsv(float hue, float saturation, float value) {
        float b;
        float g;
        float r;
        float h = (hue - (float)Math.floor(hue)) * 6.0f;
        int sector = Math.min(5, (int)h);
        float f = h - (float)sector;
        float p = value * (1.0f - saturation);
        float q = value * (1.0f - saturation * f);
        float t = value * (1.0f - saturation * (1.0f - f));
        switch (sector) {
            case 0: {
                r = value;
                g = t;
                b = p;
                break;
            }
            case 1: {
                r = q;
                g = value;
                b = p;
                break;
            }
            case 2: {
                r = p;
                g = value;
                b = t;
                break;
            }
            case 3: {
                r = p;
                g = q;
                b = value;
                break;
            }
            case 4: {
                r = t;
                g = p;
                b = value;
                break;
            }
            default: {
                r = value;
                g = p;
                b = q;
            }
        }
        return 0xFF000000 | XpColors.channel(r) << 16 | XpColors.channel(g) << 8 | XpColors.channel(b);
    }

    private static int channel(float value) {
        return Math.max(0, Math.min(255, Math.round(value * 255.0f)));
    }

    static int shade(int argb, float factor) {
        int r = Math.min(255, Math.round((float)(argb >> 16 & 0xFF) * factor));
        int g = Math.min(255, Math.round((float)(argb >> 8 & 0xFF) * factor));
        int b = Math.min(255, Math.round((float)(argb & 0xFF) * factor));
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    static int shine(int argb, float amount) {
        int r = argb >> 16 & 0xFF;
        int g = argb >> 8 & 0xFF;
        int b = argb & 0xFF;
        r += Math.round((float)(255 - r) * amount);
        g += Math.round((float)(255 - g) * amount);
        b += Math.round((float)(255 - b) * amount);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static int filled(float progress) {
        if (!(progress > 0.0f)) {
            return 0;
        }
        return Math.min(182, (int)(Math.min(progress, 1.0f) * 183.0f));
    }

    public static boolean recolors() {
        ModuleState state = XpColors.on();
        return state != null && !VANILLA_MODE.equals(state.text(MODE_OPTION));
    }

    public static int current(long now) {
        ModuleState state = XpColors.on();
        return state == null ? -8323296 : XpColors.color(state.text(MODE_OPTION), state.integer(COLOR_OPTION), now);
    }

    public static int levelColor(int vanilla, long now) {
        return XpColors.recolors() ? XpColors.current(now) : vanilla;
    }

    private static ModuleState on() {
        return HudHooks.active("xp_color") ? HudHooks.state("xp_color") : null;
    }

    public static void paintBar(HudCanvas canvas, int left, int top, float progress, long now) {
        if (!XpColors.recolors()) {
            return;
        }
        int width = XpColors.filled(progress);
        if (width <= 0) {
            return;
        }
        int color = XpColors.current(now);
        canvas.fill(left, top, left + width, top + 5, XpColors.shade(color, 0.55f));
        if (width > 2) {
            canvas.fill(left + 1, top + 1, left + width - 1, top + 5 - 1, color);
            canvas.fill(left + 1, top + 1, left + width - 1, top + 2, XpColors.shine(color, 0.35f));
        }
    }
}


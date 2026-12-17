/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.tooltip;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.fx.FxRarity;

public final class TooltipFrame {
    public static final String ID = "tooltip_frame";
    static final long FRESH_MS = 120L;
    static final long BREATH_MS = 2400L;
    static final int GLOW_LAYERS = 5;
    static final int PAD = 3;
    private static int seenTier = 0;
    private static long seenAt = Long.MIN_VALUE;

    private TooltipFrame() {
    }

    public static synchronized void seen(String rarityName, boolean enchanted, long now) {
        seenTier = FxRarity.tierOfName(rarityName, enchanted);
        seenAt = now;
    }

    public static synchronized boolean wanted(long now) {
        return HudHooks.active(ID) && seenAt != Long.MIN_VALUE && now - seenAt <= 120L && now >= seenAt;
    }

    static synchronized int tier() {
        return seenTier;
    }

    public static void paint(HudCanvas canvas, int x, int y, int width, int height, long now) {
        ModuleState state;
        ModuleState moduleState = state = HudHooks.active(ID) ? HudHooks.state(ID) : null;
        if (state == null || !TooltipFrame.wanted(now)) {
            return;
        }
        int tier = TooltipFrame.tier();
        if (tier < TooltipFrame.minTier(state.text("from"))) {
            return;
        }
        int rgb = FxRarity.color(tier) & 0xFFFFFF;
        float breath = state.bool("pulse") ? TooltipFrame.breath(now) : 1.0f;
        TooltipFrame.draw(canvas, x - 3, y - 3, x + width + 3, y + height + 3, rgb, state.integer("width"), (float)state.integer("glow") / 100.0f * breath, (float)state.integer("opacity") / 100.0f);
    }

    static int minTier(String stored) {
        if ("uncommon".equals(stored)) {
            return 1;
        }
        if ("rare".equals(stored)) {
            return 2;
        }
        if ("epic".equals(stored)) {
            return 3;
        }
        return 0;
    }

    static float breath(long now) {
        double phase = (double)(now % 2400L) / 2400.0 * Math.PI * 2.0;
        return 0.85f + 0.15f * (float)Math.sin(phase);
    }

    static void draw(HudCanvas canvas, int left, int top, int right, int bottom, int rgb, int line, float glow, float opacity) {
        int thick = Math.max(1, Math.min(3, line));
        int a = TooltipFrame.alpha(opacity);
        if (a > 0) {
            int color = a << 24 | rgb;
            canvas.fill(left, top, right, top + thick, color);
            canvas.fill(left, bottom - thick, right, bottom, color);
            canvas.fill(left, top + thick, left + thick, bottom - thick, color);
            canvas.fill(right - thick, top + thick, right, bottom - thick, color);
        }
        for (int layer = 1; layer <= 5 && glow > 0.0f; ++layer) {
            float fall = 1.0f - (float)(layer - 1) / 5.0f;
            int g = TooltipFrame.alpha(glow * opacity * 0.38f * fall * fall);
            if (g <= 0) continue;
            int color = g << 24 | rgb;
            canvas.fill(left - layer, top - layer, right + layer, top - layer + 1, color);
            canvas.fill(left - layer, bottom + layer - 1, right + layer, bottom + layer, color);
            canvas.fill(left - layer, top - layer + 1, left - layer + 1, bottom + layer - 1, color);
            canvas.fill(right + layer - 1, top - layer + 1, right + layer, bottom + layer - 1, color);
        }
    }

    static int alpha(float share) {
        return Math.round(Math.max(0.0f, Math.min(1.0f, share)) * 255.0f);
    }

    public static synchronized void reset() {
        seenAt = Long.MIN_VALUE;
        seenTier = 0;
    }
}


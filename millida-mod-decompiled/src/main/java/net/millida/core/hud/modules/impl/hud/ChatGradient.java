/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.modules.impl.visuals.Animations;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.visual.Palette;

public final class ChatGradient {
    public static final String CAPABILITY = "animations.chat_gradient";
    static final int WHITE = 0xFFFFFF;
    static final float GRADIENT_STEP = 0.06f;
    static final float RAINBOW_STEP = 0.025f;
    static final float GRADIENT_SPEED = 6.0E-4f;
    static final long RAINBOW_PERIOD = 3000L;
    private static boolean offered;

    private ChatGradient() {
    }

    public static Style style() {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return Style.OFF;
        }
        if (!offered) {
            offered = true;
            hud.provide(CAPABILITY);
        }
        if (!hud.active("animations")) {
            return Style.OFF;
        }
        HudModule module = hud.registry().get("animations");
        return module instanceof Animations ? (Style)((Animations)module).chatGradient.get() : Style.OFF;
    }

    public static int recolor(Style style, int rgb, int index, long now) {
        if (style == Style.OFF || rgb >= 0 && rgb != 0xFFFFFF) {
            return -1;
        }
        if (style == Style.RAINBOW) {
            float phase = (float)Math.floorMod(now, 3000L) / 3000.0f;
            return Palette.hsv(phase + (float)index * 0.025f, 0.55f, 1.0f) & 0xFFFFFF;
        }
        Hud hud = HudHooks.hud();
        int accent = hud == null ? -10566067 : hud.theme().accentColor() | 0xFF000000;
        double angle = (double)((float)index * 0.06f - (float)now * 6.0E-4f) * Math.PI * 2.0;
        float wave = 0.5f + 0.5f * (float)Math.sin(angle);
        return Palette.lerp(accent, -10566401, wave) & 0xFFFFFF;
    }

    public static enum Style implements Labeled
    {
        OFF("\u041d\u0435\u0442", false),
        GRADIENT("\u0413\u0440\u0430\u0434\u0438\u0435\u043d\u0442", false),
        RAINBOW("\u0420\u0430\u0434\u0443\u0433\u0430", true);

        private final String label;
        private final boolean paid;

        private Style(String label, boolean paid) {
            this.label = label;
            this.paid = paid;
        }

        @Override
        public String label() {
            return this.label;
        }

        @Override
        public boolean plus() {
            return this.paid;
        }
    }
}


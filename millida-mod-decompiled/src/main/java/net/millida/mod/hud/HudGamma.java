/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.hud;

import net.millida.core.hud.HudHooks;

public final class HudGamma {
    static final double PER_PERCENT = 0.01;
    private static volatile Object option;
    private static volatile boolean saving;

    private HudGamma() {
    }

    public static void option(Object gamma) {
        if (gamma != null) {
            option = gamma;
        }
    }

    public static void saving(boolean value) {
        saving = value;
    }

    public static boolean known() {
        return option != null;
    }

    public static Double override(Object asked) {
        if (asked != option || saving || !HudHooks.active("fullbright")) {
            return null;
        }
        return (double)HudHooks.integer("fullbright", "level", 1000) * 0.01;
    }
}


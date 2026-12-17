/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class NameTagLook {
    public static final int SHADOW = -12632257;
    static final double NEAR = 8.0;
    static final float LINE = 9.0f;
    static final float STACK = 10.349999f;
    static final float MIN_SCALE = 0.25f;
    static final float MAX_SCALE = 6.0f;

    private NameTagLook() {
    }

    private static ModuleState on() {
        Hud hud = HudHooks.hud();
        return hud != null && hud.active("nametag_style") ? hud.state("nametag_style") : null;
    }

    public static boolean active() {
        return NameTagLook.on() != null;
    }

    public static float scale(double distanceSq) {
        ModuleState state = NameTagLook.on();
        return state == null ? 1.0f : NameTagLook.scale(state.integer("scale"), state.integer("far"), distanceSq);
    }

    static float scale(int percent, int farPercent, double distanceSq) {
        double distance = Math.sqrt(Math.max(0.0, distanceSq));
        double growth = Math.max(1.0, Math.min((double)farPercent / 100.0, distance / 8.0));
        return (float)Math.max(0.25, Math.min(6.0, (double)percent / 100.0 * growth));
    }

    public static float shift(float scale, boolean upperLine) {
        float own = 9.0f / scale - 9.0f;
        return upperLine ? own - 10.349999f * (scale - 1.0f) / scale : own;
    }

    public static float opacity(float vanilla) {
        ModuleState state = NameTagLook.on();
        return state == null ? vanilla : NameTagLook.opacity(state.bool("background"), state.integer("opacity"));
    }

    static float opacity(boolean background, int percent) {
        return background ? (float)Math.max(0, Math.min(100, percent)) / 100.0f : 0.0f;
    }

    public static boolean shadow() {
        ModuleState state = NameTagLook.on();
        return state != null && state.bool("shadow");
    }
}


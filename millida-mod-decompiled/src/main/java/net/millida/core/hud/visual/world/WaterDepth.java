/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.world;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class WaterDepth {
    public static final int MAX_DEPTH = 12;
    static final int FULL_DEPTH = 6;
    static final float SHALLOW_LIFT = 0.28f;
    static final float DEEP_DROP = 0.65f;
    static final int SHALLOW_TINT = 7334112;
    private static final String[] OTHER_MESHERS = new String[]{"net.caffeinemc.mods.sodium.client.SodiumClientMod", "me.jellysquid.mods.sodium.client.SodiumClientMod", "org.embeddedt.embeddium.impl.Embeddium", "me.jellysquid.mods.sodium.client.SodiumMod", "net.optifine.Config", "net.irisshaders.iris.Iris", "net.coderbot.iris.Iris"};
    private static volatile boolean on;
    private static volatile int strength;
    private static Boolean vanilla;

    private WaterDepth() {
    }

    public static synchronized boolean vanillaMesher() {
        if (vanilla == null) {
            boolean found = false;
            for (String name : OTHER_MESHERS) {
                if (!WaterDepth.present(name)) continue;
                found = true;
                break;
            }
            vanilla = !found;
        }
        return vanilla;
    }

    private static boolean present(String name) {
        try {
            Class.forName(name, false, WaterDepth.class.getClassLoader());
            return true;
        }
        catch (Throwable absent) {
            return false;
        }
    }

    public static boolean refresh() {
        ModuleState state = HudHooks.active("atmosphere") ? HudHooks.state("atmosphere") : null;
        boolean wanted = state != null && state.bool("waterDepth") && WaterDepth.vanillaMesher();
        int wantedStrength = state == null ? strength : state.integer("waterStrength");
        boolean changed = wanted != on || wanted && wantedStrength != strength;
        on = wanted;
        strength = wantedStrength;
        return changed;
    }

    public static boolean on() {
        return on;
    }

    public static int tint(int rgb, int depth) {
        if (!on) {
            return rgb;
        }
        float share = (float)strength / 100.0f;
        float deep = (float)Math.min(6, Math.max(0, depth)) / 6.0f;
        float shallow = 1.0f - Math.min(1.0f, deep * 4.0f);
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        float lift = 0.28f * shallow * share;
        r += Math.round((float)(111 - r) * lift);
        g += Math.round((float)(232 - g) * lift);
        b += Math.round((float)(224 - b) * lift);
        float keep = 1.0f - 0.65f * deep * share;
        r = Math.max(0, Math.min(255, Math.round((float)r * keep)));
        g = Math.max(0, Math.min(255, Math.round((float)g * keep)));
        b = Math.max(0, Math.min(255, Math.round((float)b * (0.15f + 0.85f * keep))));
        return rgb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    static {
        strength = 60;
    }
}


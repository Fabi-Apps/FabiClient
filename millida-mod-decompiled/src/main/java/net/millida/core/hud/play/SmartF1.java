/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class SmartF1 {
    public static final String KEEP_HUD = "hud";
    public static final String KEEP_CHAT = "chat";
    public static final String KEEP_CROSSHAIR = "crosshair";
    private static volatile boolean forced;

    private SmartF1() {
    }

    public static void forced(boolean value) {
        forced = value;
    }

    public static Pass pass(boolean hidden, boolean keepHud, boolean keepCrosshair) {
        if (!hidden || keepHud) {
            return Pass.ALL;
        }
        return keepCrosshair ? Pass.CROSSHAIR : Pass.NONE;
    }

    public static Pass pass(Hud hud, boolean hidden) {
        return SmartF1.pass(hidden || forced, SmartF1.keeps(hud, KEEP_HUD), SmartF1.keeps(hud, KEEP_CROSSHAIR));
    }

    public static boolean keeps(Hud hud, String part) {
        if (hud == null || !hud.active("better_f1")) {
            return false;
        }
        ModuleState state = hud.state("better_f1");
        return state != null && state.bool(part);
    }

    public static boolean keepsChat() {
        return SmartF1.keeps(HudHooks.hud(), KEEP_CHAT);
    }

    public static boolean keepsCrosshair() {
        return SmartF1.keeps(HudHooks.hud(), KEEP_CROSSHAIR);
    }

    public static boolean wantsPass() {
        Hud hud = HudHooks.hud();
        return SmartF1.keeps(hud, KEEP_HUD) || SmartF1.keeps(hud, KEEP_CROSSHAIR) && hud.active(KEEP_CROSSHAIR);
    }

    public static enum Pass {
        NONE,
        CROSSHAIR,
        ALL;

    }
}


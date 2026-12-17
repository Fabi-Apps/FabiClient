/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_408
 *  net.minecraft.class_437
 *  net.minecraft.class_465
 */
package net.millida.mod.hud;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.HubWheel;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.mod.hud.HudScreens;
import net.minecraft.class_310;
import net.minecraft.class_408;
import net.minecraft.class_437;
import net.minecraft.class_465;

public final class HudMenuBlur {
    public static final float VISIBLE = 0.5f;
    private static final String OWN_SCREENS = "net.millida.";

    private HudMenuBlur() {
    }

    public static boolean active() {
        return HudHooks.active("menu_blur");
    }

    public static float radius(class_310 client) {
        if (!HudMenuBlur.active()) {
            return 0.0f;
        }
        class_437 screen = HudScreens.current(client);
        return VisualEffects.menuBlur(screen != null && !(screen instanceof class_408), screen instanceof class_465, HudMenuBlur.own(screen));
    }

    public static boolean blursItself(class_310 client) {
        if (!HudMenuBlur.active()) {
            return false;
        }
        class_437 screen = HudScreens.current(client);
        return (HudMenuBlur.own(screen) || screen instanceof class_465) && HudMenuBlur.radius(client) >= 0.5f;
    }

    private static boolean own(class_437 screen) {
        return screen != null && screen.getClass().getName().startsWith(OWN_SCREENS) && !HubWheel.overGame();
    }
}


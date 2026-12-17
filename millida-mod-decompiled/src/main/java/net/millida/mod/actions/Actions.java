/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package net.millida.mod.actions;

import net.millida.core.hud.HudHooks;
import net.millida.mod.actions.ActionsClient;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.sound.LocalPlayerSounds;
import net.millida.mod.actions.sound.MobAttackSounds;
import net.minecraft.class_310;

public final class Actions {
    public static final boolean SUPPORTED = true;
    private static final String GECKOLIB_PROBE = "software.bernie.geckolib.animation.state.AnimationPoint$Axis";
    private static boolean registered;
    private static volatile boolean running;

    private Actions() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;
        if (!Actions.geckolibPresent()) {
            ActionsCommon.LOGGER.warn("GeckoLib is not loaded; living animations are off in this game");
            return;
        }
        try {
            HudHooks.provide("visual.living_animations");
            ActionsClient.start();
            running = true;
        }
        catch (LinkageError broken) {
            ActionsCommon.LOGGER.warn("Living animations are off: GeckoLib does not match this game", (Throwable)broken);
        }
    }

    private static boolean geckolibPresent() {
        try {
            Class.forName(GECKOLIB_PROBE, false, Actions.class.getClassLoader());
            return true;
        }
        catch (ClassNotFoundException | LinkageError absent) {
            return false;
        }
    }

    public static void tick(class_310 client) {
        if (!running) {
            return;
        }
        ActionsSwitch.tick(client);
        LocalPlayerSounds.tick(client);
        MobAttackSounds.tick(client);
    }
}


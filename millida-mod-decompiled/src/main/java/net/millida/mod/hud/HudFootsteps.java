/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_3419
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.HudHooks;
import net.millida.core.sound.StepSounds;
import net.millida.mod.hud.GameSoundOutput;
import net.millida.mod.hud.HudWorldProbe;
import net.millida.mod.mixin.HudGroundAccessor;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_746;

public final class HudFootsteps {
    private static final HudWorldProbe WORLD = new HudWorldProbe();
    private static boolean offered;

    private HudFootsteps() {
    }

    static void tick(class_310 client) {
        class_746 player;
        if (!offered) {
            HudHooks.provide("footsteps");
            offered = true;
        }
        if ((player = client.field_1724) == null || client.field_1687 == null) {
            StepSounds.client().rest();
            return;
        }
        if (client.method_1493()) {
            return;
        }
        boolean carried = player.method_5765() || player.method_7325() || player.method_5681() || player.method_6128();
        StepSounds.frame(WORLD, player.method_23317(), player.method_23318(), player.method_23321(), ((HudGroundAccessor)player).millida$onGround(), player.method_5799(), player.method_5624(), player.method_21749(), carried);
    }

    public static boolean silenced(class_3414 sound) {
        StepSounds steps = StepSounds.client();
        return steps.on() && steps.silences(GameSoundOutput.id(sound));
    }

    public static boolean revoiced(double x, double y, double z, class_3414 sound, class_3419 source, float volume, float pitch) {
        StepSounds steps = StepSounds.client();
        if (!steps.on() || source != class_3419.field_15248 || !class_310.method_1551().method_18854()) {
            return false;
        }
        return steps.revoice(WORLD, GameSoundOutput.id(sound), x, y, z, volume, pitch);
    }
}


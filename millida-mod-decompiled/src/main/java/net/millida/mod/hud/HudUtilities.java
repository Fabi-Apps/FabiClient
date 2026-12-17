/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  org.lwjgl.openal.AL
 *  org.lwjgl.openal.AL10
 */
package net.millida.mod.hud;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.play.IdleWindow;
import net.millida.core.hud.play.MacroRunner;
import net.millida.core.hud.play.MacroScript;
import net.millida.core.hud.play.QuickPhrases;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudMacroKeys;
import net.millida.mod.hud.HudUtility;
import net.millida.mod.hud.HudVersion;
import net.minecraft.class_310;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;

final class HudUtilities {
    private static boolean offered;

    private HudUtilities() {
    }

    static void tick(class_310 client) {
        if (!offered) {
            HudHooks.provide("chat_history", "unfocused_fps", "fov_dynamic");
            HudHooks.provide("autotext", "macros");
            HudHooks.provide("windowed_fullscreen");
            offered = true;
        }
        HudUtility.frame(client);
        String line = QuickPhrases.client().take(HudVersion.screenOpen(client));
        if (line != null) {
            HudUtility.say(client, line);
        } else {
            HudUtilities.macro(client);
        }
        HudUtilities.sound(client.method_1569());
    }

    private static void macro(class_310 client) {
        String notice;
        boolean blocked = HudVersion.screenOpen(client) || client.field_1724 == null;
        MacroScript.Step step = MacroRunner.tick(System.currentTimeMillis(), client.method_1562(), blocked);
        if (step != null && step.sends()) {
            HudUtility.say(client, step.line);
        } else if (step != null) {
            HudMacroKeys.press(client, step);
        }
        HudMacroKeys.hold(client, blocked ? null : MacroRunner.client().held());
        if (client.field_1724 != null && (notice = MacroRunner.client().notice()) != null) {
            HudVersion.message(client, Compat.text(notice), true);
        }
    }

    private static void sound(boolean focused) {
        if (!IdleWindow.soundBusy(focused)) {
            return;
        }
        try {
            AL.getCapabilities();
        }
        catch (IllegalStateException noSoundDevice) {
            return;
        }
        float gain = IdleWindow.gain(focused, AL10.alGetListenerf((int)4106));
        if (gain != -1.0f) {
            AL10.alListenerf((int)4106, (float)gain);
        }
    }
}


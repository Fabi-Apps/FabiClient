/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.window;

import com.fabiclient.mod.modules.fabiapi.Module;
import net.minecraft.client.gui.GuiGraphics;

/**
 * FabiClient build of Velo's ModuleScenes: the per-module live scene previews inside the
 * settings window. Velo draws bespoke animated scenes for its own modules; FabiClient's
 * module set differs, so scenes are opt-in and empty for now - the settings window keeps
 * Velo's exact layout and falls back to the world/none preview kinds.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class ModuleScenes {

    private ModuleScenes() {
    }

    /** Whether this module has a bespoke scene preview. */
    public static boolean has(Module module) {
        return false;
    }

    /** Whether the scene wants the 3D player figure drawn over it. */
    public static boolean wantsFigure(Module module) {
        return false;
    }

    /** Extra red pulse while the player is hurt, for health-style previews. */
    public static boolean hurtPulse(Module module) {
        return false;
    }

    public static void drawUnder(GuiGraphics context, Module module, int x, int y, int w, int h) {
    }

    public static void drawOver(GuiGraphics context, Module module, int x, int y, int w, int h) {
    }

    public static void push(GuiGraphics context) {
        context.pose().pushMatrix();
    }

    public static void pop(GuiGraphics context) {
        context.pose().popMatrix();
    }

    public static void move(GuiGraphics context, float x, float y) {
        context.pose().translate(x, y);
    }

    public static void scale(GuiGraphics context, float x, float y) {
        context.pose().scale(x, y);
    }
}

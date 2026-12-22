/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import com.fabiclient.mod.mixin.GuiGraphicsAccessor;
import com.fabiclient.mod.mixin.ScissorStackAccessor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;

import java.util.Deque;

/** Bridges GuiGraphics' package-private render state + scissor stack to the ported Velo shape renderer. */
public final class GuiAccess {

    private GuiAccess() {
    }

    /** The current scissor rectangle, or null when nothing is scissored. */
    public static ScreenRectangle peekScissor(GuiGraphics gfx) {
        try {
            Object stack = ((GuiGraphicsAccessor) (Object) gfx).fabiclient$scissorStack();
            if (stack == null) {
                return null;
            }
            Deque<ScreenRectangle> deque = ((ScissorStackAccessor) stack).fabiclient$stack();
            return deque.peekLast();
        } catch (Throwable t) {
            return null;
        }
    }

    /** Submits a custom gui element to the frame's render state. */
    public static void submit(GuiGraphics gfx, GuiElementRenderState element) {
        GuiRenderState state = ((GuiGraphicsAccessor) (Object) gfx).fabiclient$guiRenderState();
        if (state != null) {
            state.submitGuiElement(element);
        }
    }
}

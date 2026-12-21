/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiGraphics.class)
public interface GuiGraphicsAccessor {

    // Typed with the real inner type: Loom's mixin remapper cannot infer the field
    // descriptor for Object-returning accessors and leaves the name unmapped, which
    // crashes in production (intermediary) - see InvalidAccessorException.
    @Accessor("scissorStack")
    GuiGraphics.ScissorStack fabiclient$scissorStack();

    @Accessor("guiRenderState")
    GuiRenderState fabiclient$guiRenderState();
}

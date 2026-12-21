/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes RenderPipelines' private GUI_TEXTURED_SNIPPET (public in Yarn). */
@Mixin(RenderPipelines.class)
public interface RenderPipelinesAccessor {

    @Accessor("GUI_TEXTURED_SNIPPET")
    static RenderPipeline.Snippet guiTexturedSnippet() {
        throw new AssertionError();
    }
}

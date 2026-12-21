package com.fabiclient.mod.mixin;

import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/**
 * Exposes Screen's private auto-render list ({@code renderables} on Mojang mappings) so the
 * ported Velo TitleScreenMixin/PauseScreen glue can remove a repositioned vanilla button from it.
 *
 * <p>Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
@Mixin(Screen.class)
public interface ScreenAccessMixin {

    @Accessor("renderables")
    List<Renderable> fabiclient$renderables();
}

package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.FabiScreens;
import com.fabiclient.mod.ui.fabi.title.TitleScreenTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces vanilla's rotating-cubemap panorama with TitleScreenTheme#tryDrawPanorama.
 * {@code renderPanorama} is declared on Screen, not overridden by TitleScreen, so this targets
 * Screen directly. Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
@Mixin(Screen.class)
public abstract class FabiTitlePanoramaMixin {

    @Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
    private void fabiclient$panorama(GuiGraphics context, float delta, CallbackInfo ci) {
        if (!FabiScreens.title()) {
            return;
        }
        if (!(((Object) this) instanceof TitleScreen self)) {
            return;
        }
        if (TitleScreenTheme.tryDrawPanorama(context, self.width, self.height)) {
            ci.cancel();
        }
    }
}

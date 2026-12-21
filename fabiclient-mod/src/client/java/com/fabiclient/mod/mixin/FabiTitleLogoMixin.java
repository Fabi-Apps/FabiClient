package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.velo.FabiScreens;
import net.minecraft.client.gui.components.LogoRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cancels vanilla's "MINECRAFT" title logo - the ported TitleScreenTheme draws the FabiClient
 * logo/wordmark in its place instead. Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
@Mixin(LogoRenderer.class)
public abstract class FabiTitleLogoMixin {

    @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IF)V", at = @At("HEAD"), cancellable = true)
    private void fabiclient$cancel(CallbackInfo ci) {
        if (!FabiScreens.title()) {
            return;
        }
        ci.cancel();
    }

    @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at = @At("HEAD"), cancellable = true)
    private void fabiclient$cancelWithOffset(CallbackInfo ci) {
        if (!FabiScreens.title()) {
            return;
        }
        ci.cancel();
    }
}

package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.velo.FabiScreens;
import net.minecraft.client.gui.components.SplashRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cancels vanilla's rotating yellow splash-text tagline. Ported from Velo Client (MIT).
 */
@Mixin(SplashRenderer.class)
public abstract class FabiTitleSplashMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void fabiclient$cancel(CallbackInfo ci) {
        if (!FabiScreens.title()) {
            return;
        }
        ci.cancel();
    }
}

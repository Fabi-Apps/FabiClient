package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.fabi.scene.SceneBackdrop;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Options.class)
public abstract class FabiMenuBlurMixin {

    @Inject(method = "getMenuBackgroundBlurriness", at = @At("RETURN"), cancellable = true, require = 0)
    private void fabiclient$menuBlur(CallbackInfoReturnable<Integer> cir) {
        if (FabiClientMod.config() != null && !FabiClientMod.config().menuBlur()) {
            cir.setReturnValue(0);
            return;
        }
        if (FabiClientMod.modules() != null && !FabiClientMod.modules().isEnabled("menu_blur")) {
            cir.setReturnValue(0);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null && SceneBackdrop.sceneEnabled()) {
            Screen screen = mc.screen;
            if (screen != null && !screen.getClass().getName().startsWith("com.fabiclient.mod.")) {
                cir.setReturnValue(0);
            }
        }
    }
}

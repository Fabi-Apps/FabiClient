package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.FabiScreens;
import com.fabiclient.mod.ui.fabi.title.MenuBackdrop;
import com.fabiclient.mod.ui.fabi.title.TitleScreenTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces vanilla panorama with the animated 3D voxel scene across title, worlds,
 * servers, and options menus. Falls back to TitleScreenTheme if 3D scene is disabled.
 */
@Mixin(Screen.class)
public abstract class FabiTitlePanoramaMixin {

    @Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
    private void fabiclient$panorama(GuiGraphics context, float delta, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (MenuBackdrop.draw(context, self)) {
            ci.cancel();
            return;
        }
        if (FabiScreens.title() && self instanceof TitleScreen title) {
            if (TitleScreenTheme.tryDrawPanorama(context, title.width, title.height)) {
                ci.cancel();
            }
        }
    }
}

package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.title.FabiMenuStyleDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public abstract class FabiMenuScreenTitleMixin {

    @Inject(method = "drawCenteredString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void fabiclient$screenTitle(Font font, Component text, int x, int y, int color, CallbackInfo info) {
        if (FabiMenuStyleDraw.title((GuiGraphics) (Object) this, font, text, x, y)) {
            info.cancel();
        }
    }
}

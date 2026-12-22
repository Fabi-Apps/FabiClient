package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.title.FabiMenuStyleDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.TabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AbstractButton.class, TabButton.class})
public abstract class FabiMenuButtonMixin {

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void fabiclient$plate(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (FabiMenuStyleDraw.plate((AbstractWidget) (Object) this, graphics)) {
            info.cancel();
        }
    }
}

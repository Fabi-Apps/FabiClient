package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.title.FabiMenuStyleDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSliderButton.class)
public abstract class FabiMenuSliderMixin {

    @Shadow
    protected double value;

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void fabiclient$slider(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (FabiMenuStyleDraw.slider((AbstractWidget) (Object) this, graphics, this.value)) {
            info.cancel();
        }
    }
}

package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.title.FabiMenuMotion;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class FabiMenuMotionMixin {

    @Unique
    private boolean fabiclient$motionPushed;

    @Inject(method = "renderWithTooltipAndSubtitles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"), require = 0)
    private void fabiclient$motionStart(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo info) {
        this.fabiclient$motionPushed = FabiMenuMotion.begin(graphics, (Screen) (Object) this);
    }

    @Inject(method = "renderWithTooltipAndSubtitles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", shift = At.Shift.AFTER), require = 0)
    private void fabiclient$motionEnd(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo info) {
        FabiMenuMotion.end(graphics, this.fabiclient$motionPushed);
        this.fabiclient$motionPushed = false;
    }
}

package com.fabiclient.mod.mixin;

import com.fabiclient.mod.ui.fabi.loading.FabiMessageScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sustituye el cuadro negro estándar de pantallas de guardado/progreso
 * (GenericMessageScreen, ProgressScreen) por la tarjeta limpia de FabiClient.
 */
@Mixin(Screen.class)
public abstract class FabiMessageScreenMixin {

    @Inject(
        method = "renderWithTooltipAndSubtitles",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"
        ),
        cancellable = true,
        require = 0
    )
    private void fabiclient$renderMessageScreen(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (FabiMessageScreen.render(graphics, self)) {
            ci.cancel();
        }
    }
}

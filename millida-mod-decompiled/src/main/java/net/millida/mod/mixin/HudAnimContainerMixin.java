/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.anim.GameMotion;
import net.millida.mod.hud.HudMotion;
import net.minecraft.class_332;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_465.class})
public abstract class HudAnimContainerMixin {
    private static final String RENDER_BG = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V";
    private static boolean millida$pushed;

    @Inject(method={"method_25420"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_465;method_2389(Lnet/minecraft/class_332;FII)V")}, require=0)
    private void millida$start(class_332 graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        HudAnimContainerMixin self = this;
        millida$pushed = HudMotion.pose(graphics, (float)graphics.method_51421() / 2.0f, (float)graphics.method_51443() / 2.0f, GameMotion.screenPose(self));
    }

    @Inject(method={"method_25420"}, at={@At(value="RETURN")}, require=0)
    private void millida$end(class_332 graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        HudMotion.pop(graphics, millida$pushed);
        millida$pushed = false;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.anim.GameMotion;
import net.millida.mod.hud.HudMotion;
import net.millida.mod.ui.ScreenFxOverlay;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_437.class})
public abstract class HudAnimScreenMixin {
    private static final String RENDER = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V";
    private static boolean millida$pushed;
    @Shadow
    public int field_22789;
    @Shadow
    public int field_22790;

    @Inject(method={"method_47413"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_437;method_25394(Lnet/minecraft/class_332;IIF)V")}, require=0)
    private void millida$start(class_332 graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        Object self = this;
        millida$pushed = (self instanceof class_465 )&& HudMotion.pose(graphics, (float)this.field_22789 / 2.0f, (float)this.field_22790 / 2.0f, GameMotion.screenPose(self));
    }

    @Inject(method={"method_47413"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_437;method_25394(Lnet/minecraft/class_332;IIF)V", shift=At.Shift.AFTER)}, require=0)
    private void millida$end(class_332 graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        boolean animating = millida$pushed;
        HudMotion.pop(graphics, millida$pushed);
        millida$pushed = false;
        if (animating) {
            ScreenFxOverlay.render(graphics, this);
        }
    }
}


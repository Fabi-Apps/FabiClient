/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_8020
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.ui.MenuStyleDraw;
import net.minecraft.class_332;
import net.minecraft.class_8020;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_8020.class})
public abstract class MenuLogoMixin {
    @Inject(method={"method_48209(Lnet/minecraft/class_332;IF)V"}, at={@At(value="HEAD")}, require=0)
    private void millida$glow(class_332 graphics, int width, float alpha, CallbackInfo info) {
        MenuStyleDraw.logoGlow(graphics, width);
    }

    @Inject(method={"method_48210(Lnet/minecraft/class_332;IFI)V"}, at={@At(value="HEAD")}, require=0)
    private void millida$glowAt(class_332 graphics, int width, float alpha, int top, CallbackInfo info) {
        MenuStyleDraw.logoGlow(graphics, width);
    }

    @ModifyVariable(method={"method_48209(Lnet/minecraft/class_332;IF)V"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0, require=0)
    private float millida$fade(float alpha) {
        return MenuStyleDraw.replacesLogo() ? alpha * MenuStyleDraw.fade() : alpha;
    }

    @ModifyVariable(method={"method_48210(Lnet/minecraft/class_332;IFI)V"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0, require=0)
    private float millida$fadeAt(float alpha) {
        return MenuStyleDraw.replacesLogo() ? alpha * MenuStyleDraw.fade() : alpha;
    }
}


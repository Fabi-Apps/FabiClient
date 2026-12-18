/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_7842
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.ui.MenuStyleDraw;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_7842;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net/minecraft/class_528$class_4272"})
public abstract class MenuWorldRowMixin {
    @Shadow
    @Final
    private class_7842 field_62206;

    @Inject(method={"method_25343"}, at={@At(value="HEAD")}, require=0)
    private void millida$row(class_332 graphics, int mouseX, int mouseY, boolean hovered, float delta, CallbackInfo info) {
        MenuStyleDraw.worldRow((class_339)(Object)this.field_62206);
    }

    @Inject(method={"method_25343"}, at={@At(value="TAIL")}, require=0)
    private void millida$rowDone(class_332 graphics, int mouseX, int mouseY, boolean hovered, float delta, CallbackInfo info) {
        MenuStyleDraw.worldRow(null);
    }
}


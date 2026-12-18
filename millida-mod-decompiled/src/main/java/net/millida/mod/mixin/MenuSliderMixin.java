/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_357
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
import net.minecraft.class_357;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;

@Mixin(value={class_357.class})
public abstract class MenuSliderMixin {
    @Shadow
    protected double field_22753;

    @Inject(method={"method_48579(Lnet/minecraft/class_332;IIF)V"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$plate(class_332 graphics, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (MenuStyleDraw.slider((class_339)(Object)this, graphics, this.field_22753)) {
            info.cancel();
        }
    }
}


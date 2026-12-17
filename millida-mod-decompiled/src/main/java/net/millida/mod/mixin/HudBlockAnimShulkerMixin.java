/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11683$class_11792
 *  net.minecraft.class_11970
 *  net.minecraft.class_243
 *  net.minecraft.class_2627
 *  net.minecraft.class_834
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudBlockAnims;
import net.minecraft.class_11683;
import net.minecraft.class_11970;
import net.minecraft.class_243;
import net.minecraft.class_2627;
import net.minecraft.class_834;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_834.class})
public abstract class HudBlockAnimShulkerMixin {
    @Inject(method={"method_74384(Lnet/minecraft/class_2627;Lnet/minecraft/class_11970;FLnet/minecraft/class_243;Lnet/minecraft/class_11683$class_11792;)V"}, at={@At(value="TAIL")}, require=0)
    private void millida$easeLid(class_2627 box, class_11970 state, float partial, class_243 camera, class_11683.class_11792 crumbling, CallbackInfo info) {
        state.field_62738 = HudBlockAnims.shulker(state.field_62738);
    }
}


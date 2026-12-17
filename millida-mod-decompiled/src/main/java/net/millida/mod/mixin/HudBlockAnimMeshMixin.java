/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_853
 *  net.minecraft.class_9810
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudBlockAnims;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_853;
import net.minecraft.class_9810;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_9810.class})
public abstract class HudBlockAnimMeshMixin {
    @Redirect(method={"method_60904"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_853;method_8320(Lnet/minecraft/class_2338;)Lnet/minecraft/class_2680;"), require=0)
    private class_2680 millida$leaveOutAnimated(class_853 region, class_2338 pos) {
        class_2680 state = region.method_8320(pos);
        return HudBlockAnims.hidden(pos) ? state.method_26227().method_15759() : state;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10426
 *  net.minecraft.class_11659
 *  net.minecraft.class_4587
 *  net.minecraft.class_989
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudFarLayers;
import net.minecraft.class_10017;
import net.minecraft.class_10426;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_989;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_989.class})
public abstract class HudFarHeldItemMixin {
    @Inject(method={"method_17162(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10426;FF)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$far(class_4587 pose, class_11659 collector, int light, class_10426 state, float yaw, float pitch, CallbackInfo info) {
        if (HudFarLayers.skipped((class_10017)state)) {
            info.cancel();
        }
    }
}


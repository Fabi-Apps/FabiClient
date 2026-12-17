/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10034
 *  net.minecraft.class_11659
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_4587
 *  net.minecraft.class_970
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudArmorColor;
import net.minecraft.class_10034;
import net.minecraft.class_11659;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_970;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_970.class})
public abstract class HudArmorColorMixin {
    @Inject(method={"method_4169(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_1799;Lnet/minecraft/class_1304;ILnet/minecraft/class_10034;)V"}, at={@At(value="HEAD")}, require=0)
    private void millida$tintBegin(class_4587 pose, class_11659 collector, class_1799 stack, class_1304 slot, int light, class_10034 state, CallbackInfo info) {
        HudArmorColor.begin(state, slot, stack);
    }

    @Inject(method={"method_4169(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_1799;Lnet/minecraft/class_1304;ILnet/minecraft/class_10034;)V"}, at={@At(value="RETURN")}, require=0)
    private void millida$tintEnd(class_4587 pose, class_11659 collector, class_1799 stack, class_1304 slot, int light, class_10034 state, CallbackInfo info) {
        HudArmorColor.end();
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10186$class_10189
 *  net.minecraft.class_10197
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudArmorColor;
import net.minecraft.class_10186;
import net.minecraft.class_10197;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_10197.class})
public abstract class HudArmorColorLayerMixin {
    @Inject(method={"method_64076(Lnet/minecraft/class_10186$class_10189;I)I"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private static void millida$tint(class_10186.class_10189 layer, int dye, CallbackInfoReturnable<Integer> info) {
        int shown = HudArmorColor.apply(info.getReturnValueI());
        if (shown != info.getReturnValueI()) {
            info.setReturnValue((Integer)((Object)shown));
        }
    }
}


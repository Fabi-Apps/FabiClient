/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10034
 *  net.minecraft.class_1304
 *  net.minecraft.class_572
 *  net.minecraft.class_970
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudBaby;
import net.minecraft.class_10034;
import net.minecraft.class_1304;
import net.minecraft.class_572;
import net.minecraft.class_970;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_970.class})
public abstract class HudBabyArmorMixin {
    @Inject(method={"method_4172"}, at={@At(value="RETURN")}, cancellable=true)
    private void millida$baby(class_10034 state, class_1304 slot, CallbackInfoReturnable<class_572<?>> info) {
        if (HudBaby.marked(state)) {
            info.setReturnValue(HudBaby.armor(slot));
        }
    }
}


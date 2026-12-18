/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1531
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.tune.ArmorStandHurt;
import net.minecraft.class_1531;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net/millida/mod/actions/mob/groups/ObjectMobs"}, remap=false)
public abstract class ArmorStandHurtMixin {
    @Inject(method={"lambda$armorStand$0"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private static void actions$hurtDir(class_1531 var0, CallbackInfoReturnable<Double> var1) {
        if (!"false".equals(System.getProperty("ans.standWiggle", "true"))) {
            var1.setReturnValue((Double)((Object)ArmorStandHurt.direction(var0)));
        }
    }
}


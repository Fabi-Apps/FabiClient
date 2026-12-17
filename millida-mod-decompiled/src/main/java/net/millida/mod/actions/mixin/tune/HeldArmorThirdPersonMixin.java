/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import java.util.EnumSet;
import net.millida.mod.actions.equipment.EquipmentLayer;
import net.millida.mod.actions.mixin.tune.AttachablesAccessor;
import net.millida.mod.actions.tune.HeldArmor;
import net.minecraft.class_10042;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={EquipmentLayer.class}, remap=false)
public abstract class HeldArmorThirdPersonMixin {
    @Inject(method={"attachables"}, at={@At(value="RETURN")})
    private void actions$hideHeldArmorItem(class_1309 var1, class_10042 var2, float var3, CallbackInfoReturnable<EnumSet<class_1304>> var4) {
        if (var1 instanceof class_1657 && HeldArmor.active(AttachablesAccessor.actions$ownerRuntime((class_1297)var1))) {
            ((EnumSet)var4.getReturnValue()).add(class_1304.field_6173);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_3489
 *  net.minecraft.class_7923
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.equipment.EquipmentQueries;
import net.minecraft.class_1799;
import net.minecraft.class_3489;
import net.minecraft.class_7923;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={EquipmentQueries.class}, remap=false)
public abstract class HeldArmorTagsMixin {
    @Inject(method={"hasTag"}, at={@At(value="HEAD")}, cancellable=true)
    private static void actions$armorTags(class_1799 var0, String var1, CallbackInfoReturnable<Boolean> var2) {
        Object var3;
        Object object = var3 = var1.indexOf(58) >= 0 ? var1 : "minecraft:" + var1;
        if (((String)var3).equals("minecraft:harness")) {
            if (var0.method_31573(class_3489.field_59663)) {
                var2.setReturnValue((Boolean)((Object)true));
            }
        } else if (((String)var3).startsWith("minecraft:") && ((String)var3).endsWith("_tier") && (var0.method_31573(class_3489.field_48297) || var0.method_31573(class_3489.field_48296) || var0.method_31573(class_3489.field_48295) || var0.method_31573(class_3489.field_48294))) {
            String var4 = ((String)var3).substring(10, ((String)var3).length() - 5) + "_";
            if (class_7923.field_41178.method_10221((class_1792)((Object)var0.method_7909())).method_12832().startsWith(var4)) {
                var2.setReturnValue((Boolean)((Object)true));
            }
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Mutable
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.millida.mod.actions.attachable.Attachables;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.tune.GhastHarness;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Attachables.class}, remap=false)
public abstract class GhastHarnessAttachMixin {
    @Shadow
    @Final
    @Mutable
    public static Map<class_1304, String> SLOT_NAMES;

    @Inject(method={"<clinit>"}, at={@At(value="TAIL")})
    private static void actions$bodySlot(CallbackInfo var0) {
        HashMap<class_1304, String> var1 = new HashMap<class_1304, String>(SLOT_NAMES);
        var1.put(class_1304.field_48824, "body");
        SLOT_NAMES = Map.copyOf(var1);
    }

    @Inject(method={"slots"}, at={@At(value="RETURN")}, cancellable=true)
    private static void actions$ghastBody(class_1309 var0, CallbackInfoReturnable<class_1304[]> var1) {
        if (GhastHarness.ON && var0.method_5864() == EntityTypes.HAPPY_GHAST) {
            class_1304[] var2 = (class_1304[])var1.getReturnValue();
            class_1304[] var3 = Arrays.copyOf(var2, var2.length + 1);
            var3[var2.length] = class_1304.field_48824;
            var1.setReturnValue((class_1304[])((Object)var3));
        }
    }
}


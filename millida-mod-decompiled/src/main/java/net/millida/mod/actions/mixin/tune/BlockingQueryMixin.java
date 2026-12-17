/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_9334
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.molang.BedrockQueries;
import net.millida.mod.actions.molang.MolangQueries;
import net.minecraft.class_1309;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={BedrockQueries.class}, remap=false)
public abstract class BlockingQueryMixin {
    @Inject(method={"state"}, at={@At(value="TAIL")}, require=0)
    private static void actions$blocking(CallbackInfo var0) {
        if (!"false".equals(System.getProperty("ans.instantBlock", "true"))) {
            MolangQueries.flag("blocking", BlockingQueryMixin::actions$isBlocking);
        }
    }

    @Unique
    private static boolean actions$isBlocking(class_1309 var0) {
        return var0.method_6039() || var0.method_6115() && var0.method_6030().method_57826(class_9334.field_56396);
    }
}


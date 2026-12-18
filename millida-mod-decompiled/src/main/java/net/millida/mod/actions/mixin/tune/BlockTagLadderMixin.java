/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2246
 *  net.minecraft.class_2680
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import java.util.Locale;
import net.millida.mod.actions.molang.BlockTagQueries;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={BlockTagQueries.class}, remap=false)
public abstract class BlockTagLadderMixin {
    @Inject(method={"has"}, at={@At(value="HEAD")}, cancellable=true)
    private static void actions$ladder(class_2680 var0, String var1, CallbackInfoReturnable<Boolean> var2) {
        if (var0.method_27852(class_2246.field_9983) && "wood".equals(var1.toLowerCase(Locale.ROOT).replace("minecraft:", ""))) {
            var2.setReturnValue((Boolean)((Object)true));
        }
    }
}


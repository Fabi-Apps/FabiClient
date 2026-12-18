/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.bedrock.ActorScales;
import net.millida.mod.actions.compat.EntityTypes;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ActorScales.class}, remap=false)
public abstract class WitherSizeMixin {
    @Unique
    private static final float ANS_SCALE = WitherSizeMixin.actions$f("ans.witherScale", 0.85f);

    @Unique
    private static float actions$f(String var0, float var1) {
        try {
            return Float.parseFloat(System.getProperty(var0, Float.toString(var1)));
        }
        catch (NumberFormatException var3) {
            return var1;
        }
    }

    @Inject(method={"correction"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private static void actions$wither(class_1297 var0, CallbackInfoReturnable<Float> var1) {
        if (var0.method_5864() == EntityTypes.WITHER && ANS_SCALE != 1.0f) {
            var1.setReturnValue((Float)((Object)Float.valueOf(var1.getReturnValueF() * ANS_SCALE)));
        }
    }
}


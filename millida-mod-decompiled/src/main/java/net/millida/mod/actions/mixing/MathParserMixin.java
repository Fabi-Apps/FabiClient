/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  software.bernie.geckolib.loading.math.MathParser
 *  software.bernie.geckolib.loading.math.MathValue
 */
package net.millida.mod.actions.mixing;

import net.millida.mod.actions.gecko.ActionsGeckoLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.loading.math.MathValue;

@Mixin(value={MathParser.class}, remap=false)
public abstract class MathParserMixin {
    @Inject(method={"compileMolang"}, at={@At(value="HEAD")}, cancellable=true)
    private static void actions$packMolang(String expression, CallbackInfoReturnable<MathValue> cir) {
        if (ActionsGeckoLoader.active()) {
            cir.setReturnValue((MathValue)((Object)ActionsGeckoLoader.compile(expression)));
        }
    }
}


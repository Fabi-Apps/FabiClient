/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.light.DynamicLights;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class HudLightLookup {
    private HudLightLookup() {
    }

    public static void raise(class_2680 state, class_2338 pos, CallbackInfoReturnable<Integer> info) {
        if (!DynamicLights.lit()) {
            return;
        }
        int packed = info.getReturnValueI();
        int lit = DynamicLights.block(packed, pos.method_10263(), pos.method_10264(), pos.method_10260());
        if (lit != packed && !state.method_26216()) {
            info.setReturnValue((Integer)((Object)lit));
        }
    }
}


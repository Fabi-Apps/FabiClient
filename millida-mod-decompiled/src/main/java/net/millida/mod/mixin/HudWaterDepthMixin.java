/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1163
 *  net.minecraft.class_2338
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudBlockEvents;
import net.minecraft.class_1163;
import net.minecraft.class_2338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1163.class})
public abstract class HudWaterDepthMixin {
    @Inject(method={"method_4961"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private static void millida$depth(@Coerce Object level, class_2338 pos, CallbackInfoReturnable<Integer> info) {
        int vanilla = info.getReturnValueI();
        int tinted = HudBlockEvents.water(level, pos, vanilla);
        if (tinted != vanilla) {
            info.setReturnValue((Integer)((Object)tinted));
        }
    }
}


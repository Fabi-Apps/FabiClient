/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2338
 *  net.minecraft.class_897
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.light.DynamicLights;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_897.class})
public abstract class HudEntityLightMixin {
    @Inject(method={"method_24087(Lnet/minecraft/class_1297;Lnet/minecraft/class_2338;)I"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$dynamicLight(class_1297 entity, class_2338 pos, CallbackInfoReturnable<Integer> info) {
        if (!DynamicLights.lit()) {
            return;
        }
        int level = info.getReturnValueI();
        int lit = DynamicLights.entity(level, pos.method_10263(), pos.method_10264(), pos.method_10260());
        if (lit != level) {
            info.setReturnValue((Integer)((Object)lit));
        }
    }
}


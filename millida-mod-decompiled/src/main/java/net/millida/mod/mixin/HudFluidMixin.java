/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4603
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.VisualEffects;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_4603.class})
public abstract class HudFluidMixin {
    @Inject(method={"method_23069"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private static void millida$water(CallbackInfo info) {
        if (VisualEffects.hideWaterOverlay()) {
            info.cancel();
        }
    }

    @Inject(method={"submitWater"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private static void millida$submitWater(CallbackInfo info) {
        if (VisualEffects.hideWaterOverlay()) {
            info.cancel();
        }
    }
}


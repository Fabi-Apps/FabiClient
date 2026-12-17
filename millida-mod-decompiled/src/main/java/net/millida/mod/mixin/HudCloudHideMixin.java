/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.air.AirEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net/minecraft/class_9955"})
public abstract class HudCloudHideMixin {
    @Inject(method={"method_62168"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$ownClouds(CallbackInfo info) {
        if (AirEffects.client().replacesVanillaClouds(System.currentTimeMillis())) {
            info.cancel();
        }
    }
}


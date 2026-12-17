/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_310
 *  net.minecraft.class_702
 *  net.minecraft.class_703
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.millida.mod.mixin.HudParticleSpotAccessor;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_702;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_702.class})
public abstract class HudParticleCapMixin {
    @Inject(method={"method_3058(Lnet/minecraft/class_703;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$limit(class_703 particle, CallbackInfo info) {
        if (!PlayTweaks.keepParticle()) {
            info.cancel();
            return;
        }
        class_1297 camera = class_310.method_1551().method_1560();
        if (camera == null) {
            return;
        }
        HudParticleSpotAccessor spot = (HudParticleSpotAccessor)particle;
        if (!PlayTweaks.keepFarParticle(camera.method_5649(spot.millida$x(), spot.millida$y(), spot.millida$z()))) {
            info.cancel();
        }
    }
}


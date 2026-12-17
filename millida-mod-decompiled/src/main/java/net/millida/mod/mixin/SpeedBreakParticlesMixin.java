/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_638
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_638.class})
abstract class SpeedBreakParticlesMixin {
    SpeedBreakParticlesMixin() {
    }

    @Inject(method={"method_31595"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$noDestroyCrumbs(class_2338 pos, class_2680 state, CallbackInfo info) {
        if (PlayTweaks.noBreakParticles()) {
            info.cancel();
        }
    }

    @Inject(method={"method_74254"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$noHitCrumbs(class_2338 pos, class_2350 side, CallbackInfo info) {
        if (PlayTweaks.noBreakParticles()) {
            info.cancel();
        }
    }
}


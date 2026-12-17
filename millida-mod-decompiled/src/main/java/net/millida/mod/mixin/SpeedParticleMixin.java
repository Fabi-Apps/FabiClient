/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_702
 *  net.minecraft.class_703
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.millida.mod.mixin.SpeedParticleAccess;
import net.minecraft.class_702;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_702.class})
abstract class SpeedParticleMixin {
    SpeedParticleMixin() {
    }

    @Inject(method={"method_3058"}, at={@At(value="HEAD")})
    private void millida$simple(class_703 particle, CallbackInfo info) {
        if (PlayTweaks.simpleParticles()) {
            ((SpeedParticleAccess)particle).millida$physics(false);
        }
    }
}


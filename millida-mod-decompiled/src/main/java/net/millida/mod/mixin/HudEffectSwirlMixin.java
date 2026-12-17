/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_702
 *  net.minecraft.class_703
 *  net.minecraft.class_711
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.world.WorldGlows;
import net.millida.mod.mixin.HudParticleSpotAccessor;
import net.minecraft.class_310;
import net.minecraft.class_702;
import net.minecraft.class_703;
import net.minecraft.class_711;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_702.class})
public abstract class HudEffectSwirlMixin {
    private static final double OWN_REACH_SQ = 2.25;

    @Inject(method={"method_3058(Lnet/minecraft/class_703;)V"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$ownSwirls(class_703 particle, CallbackInfo info) {
        if (!(particle instanceof class_711) || !WorldGlows.replacesOwnSwirls()) {
            return;
        }
        class_746 self = class_310.method_1551().field_1724;
        if (self == null) {
            return;
        }
        HudParticleSpotAccessor spot = (HudParticleSpotAccessor)particle;
        double dx = spot.millida$x() - self.method_23317();
        double dz = spot.millida$z() - self.method_23321();
        double dy = spot.millida$y() - self.method_23318();
        if (dx * dx + dz * dz <= 2.25 && dy > -0.5 && dy < (double)self.method_17682() + 0.5) {
            info.cancel();
        }
    }
}


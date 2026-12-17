/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  net.minecraft.class_702
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.VisualEffects;
import net.minecraft.class_1297;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_702;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_702.class})
public abstract class HudTotemParticlesMixin {
    @Inject(method={"method_3051(Lnet/minecraft/class_1297;Lnet/minecraft/class_2394;I)V"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$ownTotem(class_1297 entity, class_2394 options, int lifetime, CallbackInfo info) {
        if (options == class_2398.field_11220 && VisualEffects.hidesTotemParticles()) {
            info.cancel();
        }
    }
}


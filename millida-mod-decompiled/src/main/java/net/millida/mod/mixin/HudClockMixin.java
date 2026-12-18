/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.WorldLook;
import net.millida.core.hud.visual.FeatureLook;
import net.millida.mod.hud.HudVisuals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"net/minecraft/client/ClientClockManager"})
public abstract class HudClockMixin {
    @Inject(method={"getTotalTicks"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$clock(CallbackInfoReturnable<Long> info) {
        HudVisuals.timeSeen();
        long chosen = WorldLook.dayTime();
        if (chosen >= 0L) {
            info.setReturnValue((Long)((Object)FeatureLook.withHour((Long)info.getReturnValue(), chosen)));
        }
    }
}


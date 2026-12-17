/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.mob.nether.HappyGhastHarnessLayer;
import net.millida.mod.actions.tune.GhastHarness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HappyGhastHarnessLayer.class}, remap=false)
public abstract class GhastHarnessLayerMixin {
    @Inject(method={"submitRenderTask"}, at={@At(value="HEAD")}, cancellable=true)
    private void actions$skip(CallbackInfo var1) {
        if (GhastHarness.ON && ActionsSwitch.live()) {
            var1.cancel();
        }
    }
}


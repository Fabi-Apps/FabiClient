/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_757
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudHandFx;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_757.class})
public abstract class HudHandFxMixin {
    @Inject(method={"method_3172"}, at={@At(value="HEAD")}, require=0)
    private void millida$handsBefore(CallbackInfo info) {
        HudHandFx.before();
    }

    @Inject(method={"method_3172"}, at={@At(value="TAIL")}, require=0)
    private void millida$handsAfter(CallbackInfo info) {
        HudHandFx.after();
    }
}


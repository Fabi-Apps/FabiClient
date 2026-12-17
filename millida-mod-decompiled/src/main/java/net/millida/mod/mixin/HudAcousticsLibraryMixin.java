/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4225
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudAcoustics;
import net.minecraft.class_4225;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_4225.class})
public abstract class HudAcousticsLibraryMixin {
    @Inject(method={"method_19664()V"}, at={@At(value="INVOKE", target="Lorg/lwjgl/openal/ALC10;alcDestroyContext(J)V", remap=false)}, require=0)
    private void millida$release(CallbackInfo info) {
        HudAcoustics.release();
    }
}


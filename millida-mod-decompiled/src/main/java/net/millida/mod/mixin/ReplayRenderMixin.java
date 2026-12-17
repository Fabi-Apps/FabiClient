/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_757
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.rewind.replay.ReplaySession;
import net.minecraft.class_757;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_757.class})
abstract class ReplayRenderMixin {
    ReplayRenderMixin() {
    }

    @Inject(method={"method_3192"}, at={@At(value="HEAD")})
    private void millida$cameraPath(class_9779 delta, boolean renderLevel, CallbackInfo info) {
        ReplaySession.beforeRender(delta.method_60637(true));
    }

    @Inject(method={"method_3192"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_758;method_71108()V")})
    private void millida$film(class_9779 delta, boolean renderLevel, CallbackInfo info) {
        ReplaySession.worldDrawn();
    }
}


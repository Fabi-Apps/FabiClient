/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4587
 *  net.minecraft.class_757
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.CameraFx;
import net.millida.mod.compat.HudTurn;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_757.class}, priority=900)
public abstract class HudCameraFxMixin {
    @Inject(method={"method_3198"}, at={@At(value="HEAD")}, require=0)
    private void millida$cameraFx(class_4587 pose, float partialTick, CallbackInfo info) {
        float[] view = CameraFx.view(System.nanoTime());
        if (view == null) {
            return;
        }
        HudTurn.z(pose, view[0]);
        HudTurn.x(pose, view[2]);
        HudTurn.y(pose, view[1]);
        float zoom = view[3];
        if (zoom != 1.0f) {
            pose.method_22905(zoom, zoom, 1.0f);
        }
    }
}


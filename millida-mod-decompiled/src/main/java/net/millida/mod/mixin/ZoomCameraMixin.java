/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.zoom.Zoom;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_4184.class})
public abstract class ZoomCameraMixin {
    @Inject(method={"calculateFov"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$zoom(float partialTick, CallbackInfoReturnable<Float> info) {
        info.setReturnValue((Float)((Object)Float.valueOf((float)((double)((Float)info.getReturnValue()).floatValue() * Zoom.client().advance(System.nanoTime())))));
        WaypointHooks.fov(((Float)info.getReturnValue()).floatValue());
    }
}


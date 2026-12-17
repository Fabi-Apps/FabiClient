/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_757
 *  org.joml.Matrix4f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudVisuals;
import net.minecraft.class_757;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_757.class})
public abstract class HudAspectMixin {
    @Inject(method={"method_22973"}, at={@At(value="RETURN")}, require=0)
    private void millida$stretch(float fov, CallbackInfoReturnable<Matrix4f> info) {
        HudVisuals.aspectSeen();
        float stretch = HudVisuals.stretch();
        if (stretch != 1.0f) {
            ((Matrix4f)info.getReturnValue()).scaleLocal(stretch, 1.0f, 1.0f);
        }
    }
}


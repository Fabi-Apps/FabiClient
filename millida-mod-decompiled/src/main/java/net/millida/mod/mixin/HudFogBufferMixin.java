/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Vector4f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.VisualEffects;
import net.millida.mod.hud.HudFogTint;
import net.millida.mod.hud.HudVisuals;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets={"net/minecraft/class_758"})
public abstract class HudFogBufferMixin {
    @ModifyVariable(method={"method_71110(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private Vector4f millida$fogColor(Vector4f color) {
        HudVisuals.atmosphereSeen();
        HudFogTint.tint(color);
        return color;
    }

    @ModifyVariable(method={"method_71110(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"}, at=@At(value="HEAD"), argsOnly=true, ordinal=2, require=0)
    private float millida$fogStart(float start) {
        return VisualEffects.fogStart(start);
    }

    @ModifyVariable(method={"method_71110(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"}, at=@At(value="HEAD"), argsOnly=true, ordinal=3, require=0)
    private float millida$fogEnd(float end) {
        return VisualEffects.fogEnd(end);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.anim.GameMotion;
import net.millida.mod.hud.HudMotion;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_4184.class})
public abstract class HudAnimCameraMixin {
    @Shadow
    private float field_18717;
    @Shadow
    private float field_18718;

    @Shadow
    protected abstract void method_19325(float var1, float var2);

    @Shadow
    private float method_19318(float distance) {
        throw new AssertionError();
    }

    @ModifyVariable(method={"method_19321"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0, require=0)
    private boolean millida$detached(boolean detached) {
        GameMotion.cameraView(HudMotion.view());
        return GameMotion.cameraDetached(detached);
    }

    @ModifyVariable(method={"method_19321"}, at=@At(value="HEAD"), argsOnly=true, ordinal=1, require=0)
    private boolean millida$mirrored(boolean mirrored) {
        GameMotion.cameraView(HudMotion.view());
        return GameMotion.cameraMirrored(mirrored);
    }

    @Redirect(method={"method_19321"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4184;method_19318(F)F"), require=0)
    private float millida$zoom(class_4184 camera, float distance) {
        if (!GameMotion.cameraMoving()) {
            return this.method_19318(distance);
        }
        this.method_19325(GameMotion.cameraYaw(this.field_18718), GameMotion.cameraPitch(this.field_18717));
        return this.method_19318(GameMotion.cameraDistance(distance));
    }
}


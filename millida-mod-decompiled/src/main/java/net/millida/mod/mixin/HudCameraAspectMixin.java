/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudVisuals;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={class_4184.class})
public abstract class HudCameraAspectMixin {
    @ModifyVariable(method={"setupPerspective"}, at=@At(value="HEAD"), argsOnly=true, ordinal=3, require=0)
    private float millida$width(float width) {
        HudVisuals.aspectSeen();
        return width / HudVisuals.stretch();
    }
}


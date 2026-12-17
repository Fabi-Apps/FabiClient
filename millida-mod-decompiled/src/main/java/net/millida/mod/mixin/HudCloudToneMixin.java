/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_761
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.sky.SkyEffects;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={class_761.class})
public abstract class HudCloudToneMixin {
    @ModifyVariable(method={"method_62204"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0, require=0)
    private int millida$cloudTone(int color) {
        return SkyEffects.clouds(color);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_9975
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.VisualEffects;
import net.millida.mod.hud.HudVisuals;
import net.minecraft.class_9975;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_9975.class})
public abstract class HudSkyMixin {
    @Redirect(method={"method_74926"}, at=@At(value="INVOKE", target="Ljava/lang/Integer;intValue()I", ordinal=0), require=0)
    private int millida$sunrise(Integer color) {
        return VisualEffects.sunrise(color);
    }

    @Redirect(method={"method_74926"}, at=@At(value="INVOKE", target="Ljava/lang/Integer;intValue()I", ordinal=1), require=0)
    private int millida$sky(Integer color) {
        HudVisuals.atmosphereSeen();
        int argb = color;
        int tinted = VisualEffects.sky(argb & 0xFFFFFF);
        return argb & 0xFF000000 | tinted;
    }
}


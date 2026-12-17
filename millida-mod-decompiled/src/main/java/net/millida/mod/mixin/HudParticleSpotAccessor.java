/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_703
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package net.millida.mod.mixin;

import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_703.class})
public interface HudParticleSpotAccessor {
    @Accessor(value="field_3874")
    public double millida$x();

    @Accessor(value="field_3854")
    public double millida$y();

    @Accessor(value="field_3871")
    public double millida$z();
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12136
 *  net.minecraft.class_12137
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package net.millida.mod.mixin;

import net.minecraft.class_12136;
import net.minecraft.class_12137;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_12136.class})
public interface FgSamplerCacheAccessor {
    @Accessor(value="field_63453")
    public class_12137[] millida$fgSamplers();
}


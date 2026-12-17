/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_265
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package net.millida.mod.mixin;

import net.minecraft.class_2338;
import net.minecraft.class_265;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets={"net/minecraft/class_12074", "net/minecraft/client/renderer/state/level/BlockOutlineRenderState"})
public interface HudOutlineStateAccessor {
    @Accessor(value="comp_4932")
    public class_2338 millida$pos();

    @Accessor(value="comp_4935")
    public class_265 millida$shape();
}


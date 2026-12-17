/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.molang.MolangContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={EntityRuntime.class}, remap=false)
public interface RuntimeCtxAccessor {
    @Accessor(value="ctx")
    public MolangContext actions$ctx();
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Invoker
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.attachable.Attachables;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={Attachables.class}, remap=false)
public interface AttachablesAccessor {
    @Invoker(value="ownerRuntime")
    public static EntityRuntime actions$ownerRuntime(class_1297 var0) {
        throw new AssertionError();
    }
}


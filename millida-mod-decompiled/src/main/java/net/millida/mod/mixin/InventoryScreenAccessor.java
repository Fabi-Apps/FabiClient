/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_1309
 *  net.minecraft.class_490
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Invoker
 */
package net.millida.mod.mixin;

import net.minecraft.class_10017;
import net.minecraft.class_1309;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={class_490.class})
public interface InventoryScreenAccessor {
    @Invoker(value="method_48472")
    public static class_10017 millida$extractRenderState(class_1309 entity) {
        throw new AssertionError();
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1606
 *  net.minecraft.class_2940
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package net.millida.mod.actions.mixin.client;

import net.minecraft.class_1606;
import net.minecraft.class_2940;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_1606.class})
public interface ShulkerAccessor {
    @Accessor(value="field_7346")
    public static class_2940<Byte> actions$peek() {
        throw new AssertionError();
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_5617
 *  net.minecraft.class_5619
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 *  org.spongepowered.asm.mixin.gen.Invoker
 */
package net.millida.mod.actions.mixin.client;

import java.util.Map;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_5617;
import net.minecraft.class_5619;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={class_5619.class})
public interface EntityRenderersInvoker {
    @Accessor(value="field_27768")
    public static Map<class_1299<?>, class_5617<?>> actions$providers() {
        throw new AssertionError();
    }

    @Invoker(value="method_32173")
    public static <T extends class_1297> void actions$register(class_1299<? extends T> type, class_5617<T> provider) {
        throw new AssertionError();
    }
}


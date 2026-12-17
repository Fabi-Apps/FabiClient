/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  net.minecraft.class_10017
 *  net.minecraft.class_1309
 *  net.minecraft.class_490
 *  org.spongepowered.asm.mixin.Mixin
 */
package net.millida.mod.actions.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.millida.mod.actions.render.UiRender;
import net.minecraft.class_10017;
import net.minecraft.class_1309;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value={class_490.class})
public abstract class InventoryScreenMixin {
    @WrapMethod(method={"method_48472(Lnet/minecraft/class_1309;)Lnet/minecraft/class_10017;"})
    private static class_10017 actions$uiRender(class_1309 entity, Operation<class_10017> original) {
        class_10017 var2;
        UiRender.begin();
        try {
            var2 = (class_10017)original.call(new Object[]{entity});
        }
        finally {
            UiRender.end();
        }
        return var2;
    }
}


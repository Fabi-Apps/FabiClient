/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.VisualEffects;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_746.class})
public abstract class HudTotemActivationMixin {
    @Inject(method={"displayItemActivation(Lnet/minecraft/world/item/ItemStack;)V"}, at={@At(value="HEAD")}, require=0)
    private void millida$popped(class_1799 stack, CallbackInfo info) {
        if (stack.method_31574(class_1802.field_8288)) {
            VisualEffects.client().totemPopped(System.currentTimeMillis());
        }
    }
}


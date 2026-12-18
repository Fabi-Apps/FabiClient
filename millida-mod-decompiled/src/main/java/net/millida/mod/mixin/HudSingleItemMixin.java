/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10428
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_10428;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_10428.class})
public abstract class HudSingleItemMixin {
    @Inject(method={"method_65580(I)I"}, at={@At(value="HEAD")}, cancellable=true)
    private static void millida$one(int count, CallbackInfoReturnable<Integer> info) {
        if (PlayTweaks.singleItems()) {
            info.setReturnValue((Integer)((Object)1));
        }
    }
}


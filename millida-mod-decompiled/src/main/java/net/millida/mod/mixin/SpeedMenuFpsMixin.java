/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_433
 *  net.minecraft.class_465
 *  net.minecraft.class_9919
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.IdleWindow;
import net.minecraft.class_310;
import net.minecraft.class_433;
import net.minecraft.class_465;
import net.minecraft.class_9919;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_9919.class})
abstract class SpeedMenuFpsMixin {
    SpeedMenuFpsMixin() {
    }

    @Inject(method={"method_61937"}, at={@At(value="RETURN")}, cancellable=true)
    private void millida$menuFrames(CallbackInfoReturnable<Integer> info) {
        boolean resting;
        class_310 client = class_310.method_1551();
        int vanilla = info.getReturnValueI();
        int limit = IdleWindow.menuFrameLimit(vanilla, resting = client.field_1687 != null && (client.field_1755 instanceof class_465 || client.field_1755 instanceof class_433));
        if (limit != vanilla) {
            info.setReturnValue((Integer)((Object)limit));
        }
    }
}


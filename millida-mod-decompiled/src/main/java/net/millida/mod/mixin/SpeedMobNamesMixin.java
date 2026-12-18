/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_897
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_897.class})
abstract class SpeedMobNamesMixin {
    SpeedMobNamesMixin() {
    }

    @Inject(method={"method_3921"}, at={@At(value="RETURN")}, cancellable=true)
    private void millida$farNames(class_1297 entity, double distanceSquared, CallbackInfoReturnable<Boolean> info) {
        if (info.getReturnValueZ() && !(entity instanceof class_1657) && PlayTweaks.mobNameHidden(distanceSquared)) {
            info.setReturnValue((Boolean)((Object)false));
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11683$class_11792
 *  net.minecraft.class_11973
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2636
 *  net.minecraft.class_839
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_11683;
import net.minecraft.class_11973;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2636;
import net.minecraft.class_839;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_839.class})
public abstract class HudSpawnerMobMixin {
    @Inject(method={"method_74388(Lnet/minecraft/class_2636;Lnet/minecraft/class_11973;FLnet/minecraft/class_243;Lnet/minecraft/class_11683$class_11792;)V"}, at={@At(value="TAIL")})
    private void millida$farMob(class_2636 spawner, class_11973 state, float partial, class_243 camera, class_11683.class_11792 crumbling, CallbackInfo info) {
        if (state.field_62750 != null && PlayTweaks.spawnerMobHidden(camera.method_1025(class_243.method_24953((class_2382)spawner.method_11016())))) {
            state.field_62750 = null;
        }
    }
}


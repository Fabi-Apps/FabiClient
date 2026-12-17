/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11683$class_11792
 *  net.minecraft.class_11954
 *  net.minecraft.class_2374
 *  net.minecraft.class_243
 *  net.minecraft.class_2586
 *  net.minecraft.class_2631
 *  net.minecraft.class_2640
 *  net.minecraft.class_824
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.millida.mod.speed.Occlusion;
import net.minecraft.class_11683;
import net.minecraft.class_11954;
import net.minecraft.class_2374;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2631;
import net.minecraft.class_2640;
import net.minecraft.class_824;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_824.class})
abstract class SpeedBlockEntityMixin {
    @Shadow
    private class_243 field_63069;

    SpeedBlockEntityMixin() {
    }

    @Inject(method={"method_74348"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$far(class_2586 entity, float partial, class_11683.class_11792 breaking, CallbackInfoReturnable<class_11954> info) {
        class_243 camera = this.field_63069;
        if (camera == null) {
            return;
        }
        if (entity instanceof class_2631 && PlayTweaks.hidesSkulls() || entity instanceof class_2640 && PlayTweaks.hidesPortals() || PlayTweaks.blockEntityHidden(entity.method_11016().method_19770((class_2374)camera)) || PlayTweaks.cullsBlockEntities() && Occlusion.blockHidden(entity, camera.field_1352, camera.field_1351, camera.field_1350)) {
            info.setReturnValue(null);
        }
    }
}


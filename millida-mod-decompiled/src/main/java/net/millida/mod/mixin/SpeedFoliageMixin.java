/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10595
 *  net.minecraft.class_10735
 *  net.minecraft.class_10736
 *  net.minecraft.class_2248
 *  net.minecraft.class_2311
 *  net.minecraft.class_2320
 *  net.minecraft.class_2356
 *  net.minecraft.class_2464
 *  net.minecraft.class_2526
 *  net.minecraft.class_4970$class_4971
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_10595;
import net.minecraft.class_10735;
import net.minecraft.class_10736;
import net.minecraft.class_2248;
import net.minecraft.class_2311;
import net.minecraft.class_2320;
import net.minecraft.class_2356;
import net.minecraft.class_2464;
import net.minecraft.class_2526;
import net.minecraft.class_4970;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_4970.class_4971.class})
abstract class SpeedFoliageMixin {
    SpeedFoliageMixin() {
    }

    @Shadow
    public abstract class_2248 method_26204();

    @Inject(method={"method_26217"}, at={@At(value="RETURN")}, cancellable=true)
    private void millida$foliage(CallbackInfoReturnable<class_2464> info) {
        if (PlayTweaks.hidesFoliageNow() && SpeedFoliageMixin.millida$foliage(this.method_26204())) {
            info.setReturnValue((class_2464)((Object)class_2464.field_11455));
        }
    }

    private static boolean millida$foliage(class_2248 block) {
        return block instanceof class_2526 || block instanceof class_2320 || block instanceof class_2356 || block instanceof class_10735 || block instanceof class_2311 || block instanceof class_10736 || block instanceof class_10595;
    }
}


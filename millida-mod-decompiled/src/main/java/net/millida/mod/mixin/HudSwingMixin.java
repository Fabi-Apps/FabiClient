/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.VisualEffects;
import net.minecraft.class_1309;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_1309.class})
public abstract class HudSwingMixin {
    @Inject(method={"method_6028"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$swingSpeed(CallbackInfoReturnable<Integer> info) {
        if (!((Object)this instanceof class_746)) {
            return;
        }
        int vanilla = (Integer)info.getReturnValue();
        int ticks = VisualEffects.swingTicks(vanilla);
        if (ticks != vanilla) {
            info.setReturnValue((Integer)((Object)ticks));
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.FreeLook;
import net.minecraft.class_1297;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_1297.class})
public abstract class HudFreeLookMixin {
    @Inject(method={"method_5872"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$freeLook(double yawUnits, double pitchUnits, CallbackInfo info) {
        Object self = this;
        if (!((self instanceof class_746))) {
            return;
        }
        class_746 player = (class_746)self;
        if (FreeLook.turn(yawUnits, pitchUnits, player.method_5705(1.0f), player.method_5695(1.0f))) {
            info.cancel();
        }
    }
}


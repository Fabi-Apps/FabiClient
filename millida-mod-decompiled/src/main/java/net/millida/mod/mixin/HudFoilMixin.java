/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.glint.GlintEffects;
import net.millida.mod.hud.HudSwords;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1799.class})
public abstract class HudFoilMixin {
    @Inject(method={"method_7958"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$foil(CallbackInfoReturnable<Boolean> info) {
        if (info.getReturnValueZ() || !GlintEffects.widened()) {
            return;
        }
        class_1799 self = (class_1799)(Object)this;
        if (self.method_7960()) {
            return;
        }
        if (GlintEffects.foil(false, HudFoilMixin.millida$heldSword(self))) {
            info.setReturnValue((Boolean)((Object)Boolean.TRUE));
        }
    }

    private static boolean millida$heldSword(class_1799 stack) {
        class_746 player;
        class_310 client = class_310.method_1551();
        class_746 class_7462 = player = client == null ? null : client.field_1724;
        if (player == null || !HudSwords.sword(stack)) {
            return false;
        }
        return stack == player.method_6047() || stack == player.method_6079();
    }
}


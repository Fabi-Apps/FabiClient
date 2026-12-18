/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10034
 *  net.minecraft.class_10055
 *  net.minecraft.class_1657
 *  net.minecraft.class_572
 *  net.minecraft.class_630
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudBodyPose;
import net.millida.mod.hud.HudBodyView;
import net.minecraft.class_10034;
import net.minecraft.class_10055;
import net.minecraft.class_1657;
import net.minecraft.class_572;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_572.class})
public abstract class HudBodyPoseMixin {
    @Inject(method={"method_17087(Lnet/minecraft/class_10034;)V"}, at={@At(value="TAIL")}, require=0)
    private void millida$pose(class_10034 state, CallbackInfo info) {
        int hidden;
        if (!(state instanceof class_10055)) {
            return;
        }
        class_572 model = (class_572)(Object)this;
        class_1657 player = HudBodyPose.player(((class_10055)state).field_53528);
        if (player != null) {
            HudBodyPose.apply(model, player, player.method_24828(), player.method_6101());
        }
        if (((hidden = HudBodyView.parts(state)) & 1) != 0) {
            HudBodyPoseMixin.millida$hide(model.field_3398);
        }
        if ((hidden & 2) != 0) {
            HudBodyPoseMixin.millida$hide(model.field_3401);
        }
        if ((hidden & 4) != 0) {
            HudBodyPoseMixin.millida$hide(model.field_27433);
        }
    }

    @Unique
    private static void millida$hide(class_630 part) {
        part.field_37938 = 0.0f;
        part.field_37939 = 0.0f;
        part.field_37940 = 0.0f;
    }
}


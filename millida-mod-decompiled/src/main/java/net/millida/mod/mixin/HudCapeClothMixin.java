/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_11659
 *  net.minecraft.class_4587
 *  net.minecraft.class_572
 *  net.minecraft.class_972
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Mutable
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudCapeCloth;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_572;
import net.minecraft.class_972;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_972.class})
public abstract class HudCapeClothMixin {
    @Shadow
    @Final
    @Mutable
    private class_572<class_10055> field_53206;
    @Unique
    private class_572<class_10055> millida$rigidCape;

    @Inject(method={"method_4177(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10055;FF)V"}, at={@At(value="HEAD")}, require=0)
    private void millida$clothCape(class_4587 pose, class_11659 collector, int light, class_10055 state, float yaw, float pitch, CallbackInfo info) {
        if (HudCapeCloth.wanted(state)) {
            this.millida$rigidCape = this.field_53206;
            this.field_53206 = HudCapeCloth.model();
        }
    }

    @Inject(method={"method_4177(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10055;FF)V"}, at={@At(value="RETURN")}, require=0)
    private void millida$rigidCapeBack(class_4587 pose, class_11659 collector, int light, class_10055 state, float yaw, float pitch, CallbackInfo info) {
        if (this.millida$rigidCape != null) {
            this.field_53206 = this.millida$rigidCape;
            this.millida$rigidCape = null;
        }
    }
}


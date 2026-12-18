/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1007
 *  net.minecraft.class_11659
 *  net.minecraft.class_2960
 *  net.minecraft.class_4587
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_591
 *  net.minecraft.class_630
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudArmSleeve;
import net.minecraft.class_1007;
import net.minecraft.class_11659;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_5617;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_1007.class})
public abstract class HudArmSleeveMixin {
    @Unique
    private HudArmSleeve millida$sleeve;

    @Inject(method={"<init>"}, at={@At(value="RETURN")}, require=0)
    private void millida$bake(class_5617.class_5618 context, boolean slim, CallbackInfo info) {
        this.millida$sleeve = new HudArmSleeve(context, slim);
    }

    @Inject(method={"method_23205(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_2960;Lnet/minecraft/class_630;Z)V"}, at={@At(value="TAIL")}, require=0)
    private void millida$wear(class_4587 pose, class_11659 queue, int light, class_2960 skin, class_630 arm, boolean sleeve, CallbackInfo info) {
        if (this.millida$sleeve != null) {
            boolean right = arm == ((class_591)((class_1007)(Object)this).method_4038()).field_3401;
            this.millida$sleeve.submit(pose, queue, light, arm, right);
        }
    }
}


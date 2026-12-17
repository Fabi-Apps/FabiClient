/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1531
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.ActionsSwitch;
import net.minecraft.class_1531;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_1531.class})
public abstract class ArmorStandArmsMixin {
    @Unique
    private static final boolean ANS_ON = !"false".equals(System.getProperty("ans.armorStandArms", "true"));

    @Redirect(method={"method_5688", "method_6915", "method_56991"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_1531;method_6929()Z"), require=0)
    private boolean actions$arms(class_1531 var1) {
        return ANS_ON && ActionsSwitch.live() && var1.method_73183().method_8608() || var1.method_6929();
    }
}


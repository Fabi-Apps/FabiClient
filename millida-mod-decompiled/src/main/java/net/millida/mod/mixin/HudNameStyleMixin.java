/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_4587
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudNameStyle;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets={"net/minecraft/class_11689$class_12050"})
public abstract class HudNameStyleMixin {
    @ModifyVariable(method={"method_74829"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private class_2561 millida$tagLine(class_2561 text) {
        HudNameStyle.line();
        if (text == null || !HudNameStyle.shadow(false)) {
            return text;
        }
        return class_2561.method_43473().method_27696(class_2583.field_24360.method_65302(-12632257)).method_10852(text);
    }

    @ModifyVariable(method={"method_74829"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_22905(FFF)V", shift=At.Shift.AFTER), argsOnly=true, require=0)
    private class_4587 millida$tagScale(class_4587 pose) {
        HudNameStyle.scale(pose);
        return pose;
    }

    @ModifyArg(method={"method_74829"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11661$class_11672;<init>(Lorg/joml/Matrix4f;FFLnet/minecraft/class_2561;IIID)V"), index=6, require=0)
    private int millida$tagPlate(Matrix4f pose, float x, float y, class_2561 text, int light, int color, int background, double distance) {
        return color == -1 ? background : HudNameStyle.plate(background);
    }

    @ModifyArg(method={"method_74829"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11661$class_11672;<init>(Lorg/joml/Matrix4fc;FFLnet/minecraft/class_2561;IIID)V"), index=6, require=0)
    private int millida$tagPlateFixed(Matrix4fc pose, float x, float y, class_2561 text, int light, int color, int background, double distance) {
        return color == -1 ? background : HudNameStyle.plate(background);
    }
}


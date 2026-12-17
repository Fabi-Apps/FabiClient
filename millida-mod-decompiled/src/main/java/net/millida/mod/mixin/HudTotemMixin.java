/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_4587
 *  net.minecraft.class_4603
 *  net.minecraft.class_5819
 *  net.minecraft.class_7833
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.anim.TotemMotion;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_4587;
import net.minecraft.class_4603;
import net.minecraft.class_5819;
import net.minecraft.class_7833;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_4603.class})
public abstract class HudTotemMixin {
    private static boolean millida$posed;

    @Inject(method={"method_70938"}, at={@At(value="HEAD")}, require=0)
    private void millida$popped(class_1799 stack, class_5819 random, CallbackInfo info) {
        if (stack.method_31574(class_1802.field_8288)) {
            VisualEffects.client().totemPopped(System.currentTimeMillis());
        }
    }

    @Redirect(method={"method_70939"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_46416(FFF)V"), require=0)
    private void millida$place(class_4587 pose, float x, float y, float z) {
        float[] frame = TotemMotion.frame(System.currentTimeMillis());
        boolean bl = millida$posed = frame != null;
        if (frame == null) {
            pose.method_46416(x, y, z);
            return;
        }
        pose.method_46416(frame[0], frame[1], frame[2]);
        pose.method_34425((Matrix4fc)new Matrix4f().rotation((Quaternionfc)class_7833.field_40718.rotationDegrees(frame[6])));
        pose.method_34425((Matrix4fc)new Matrix4f().rotation((Quaternionfc)class_7833.field_40716.rotationDegrees(frame[5])));
        pose.method_34425((Matrix4fc)new Matrix4f().rotation((Quaternionfc)class_7833.field_40714.rotationDegrees(frame[4])));
        float scale = frame[3];
        pose.method_22905(scale, scale, scale);
    }

    @Redirect(method={"method_70939"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_22905(FFF)V"), require=0)
    private void millida$scale(class_4587 pose, float x, float y, float z) {
        if (!millida$posed) {
            pose.method_22905(x, y, z);
        }
    }

    @Redirect(method={"method_70939"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_22907(Lorg/joml/Quaternionfc;)V"), require=0)
    private void millida$turn(class_4587 pose, Quaternionfc turn) {
        if (!millida$posed) {
            pose.method_34425((Matrix4fc)new Matrix4f().rotation(turn));
        }
    }

    @Redirect(method={"method_70939"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;rotateDegrees(Lnet/minecraft/class_7833;F)V"), require=0)
    private void millida$turnDegrees(class_4587 pose, class_7833 axis, float degrees) {
        if (!millida$posed) {
            pose.method_34425((Matrix4fc)new Matrix4f().rotation((Quaternionfc)axis.rotationDegrees(degrees)));
        }
    }
}


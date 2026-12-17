/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4587
 *  net.minecraft.class_7833
 *  net.minecraft.class_916
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.FeatureLook;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_916;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_916.class})
public abstract class HudItemPhysicsMixin {
    private static final Quaternionf MILLIDA_FLAT = new Quaternionf();

    @ModifyArg(method={"render", "method_3996"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;mulPose(Lorg/joml/Quaternionf;)V", ordinal=0), require=0)
    private Quaternionf millida$flat(Quaternionf spin) {
        return FeatureLook.itemPhysics() ? MILLIDA_FLAT.set((Quaternionfc)spin).rotateX(FeatureLook.ITEM_TILT_RADIANS) : spin;
    }

    @ModifyArg(method={"render", "method_3996"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_22907(Lorg/joml/Quaternionfc;)V", ordinal=0), require=0)
    private Quaternionfc millida$flatView(Quaternionfc spin) {
        return FeatureLook.itemPhysics() ? MILLIDA_FLAT.set(spin).rotateX(FeatureLook.ITEM_TILT_RADIANS) : spin;
    }

    @ModifyArg(method={"render", "method_3996"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_7833;rotation(F)Lorg/joml/Quaternionf;", ordinal=0), require=0)
    private float millida$spin(float angle) {
        return FeatureLook.itemSpin(angle);
    }

    @Redirect(method={"method_3996"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;rotate(Lnet/minecraft/class_7833;F)V", ordinal=0), require=0)
    private void millida$rotateFlat(class_4587 pose, class_7833 axis, float angle) {
        Quaternionf spin = axis.rotation(FeatureLook.itemSpin(angle));
        if (FeatureLook.itemPhysics()) {
            spin.rotateX(FeatureLook.ITEM_TILT_RADIANS);
        }
        pose.method_34425((Matrix4fc)new Matrix4f().rotation((Quaternionfc)spin));
    }

    @ModifyArg(method={"render", "method_3996"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_46416(FFF)V", ordinal=0), index=1, require=0)
    private float millida$lift(float y) {
        return FeatureLook.itemLift(y);
    }
}


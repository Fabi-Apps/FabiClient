/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 */
package net.millida.mod.actions.mixin.tune;

import java.util.Map;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.compat.Client;
import net.millida.mod.actions.particle.BedrockParticles;
import net.millida.mod.actions.tune.FpFlag;
import net.minecraft.class_243;
import net.minecraft.class_310;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import software.bernie.geckolib.cache.model.BakedGeoModel;

@Mixin(targets={"net/millida/mod/actions/attachable/AttachableRenderer"}, remap=false)
public abstract class FpParticleSpaceMixin {
    @Redirect(method={"submit"}, at=@At(value="INVOKE", target="Lcom/ans/client/particle/BedrockParticles;captureAttachable(Lcom/ans/client/bedrock/EntityRuntime;Lorg/joml/Matrix4fc;Lnet/minecraft/class_243;Lcom/ans/client/bedrock/FrameResult;Ljava/util/Map;)V"), require=0)
    private static void actions$capture(EntityRuntime var0, Matrix4fc var1, class_243 var2, FrameResult var3, Map<BakedGeoModel, ? extends Map<String, ? extends Matrix4fc>> var4) {
        if (FpFlag.active && !"false".equals(System.getProperty("ans.fpParticles", "true"))) {
            class_310 var5 = class_310.method_1551();
            Matrix4fc var6 = "true".equals(System.getProperty("ans.fpParticleRot")) ? new Matrix4f().rotation((Quaternionfc)Client.camera(var5).method_23767()).mul(var1) : var1;
            BedrockParticles.captureAttachable(var0, var6, Client.camera(var5).method_71156(), var3, var4);
        } else {
            BedrockParticles.captureAttachable(var0, var1, var2, var3, var4);
        }
    }
}


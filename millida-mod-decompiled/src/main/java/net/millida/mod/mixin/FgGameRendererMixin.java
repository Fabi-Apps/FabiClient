/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_4184
 *  net.minecraft.class_757
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.fg.WorldRenderHook;
import net.minecraft.class_243;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_757.class})
public abstract class FgGameRendererMixin {
    private static final String LEVEL_RENDER = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V";
    @Shadow
    @Final
    private class_4184 field_18765;

    @ModifyArg(method={"method_3188"}, require=0, index=0, at=@At(value="INVOKE", target="Lnet/minecraft/class_11286;method_71123(Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"))
    private Matrix4f millida$fgJitterProjection(Matrix4f projection) {
        return WorldRenderHook.jitterGpuProjection(projection);
    }

    @ModifyArg(method={"method_3188"}, require=0, index=4, at=@At(value="INVOKE", target="Lnet/minecraft/class_761;method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"))
    private Matrix4f millida$fgJitterView(Matrix4f view) {
        WorldRenderHook.captureViewRotation((Matrix4fc)view);
        class_243 position = this.field_18765.method_71156();
        WorldRenderHook.noteRenderCamera(position.field_1352, position.field_1351, position.field_1350);
        return WorldRenderHook.jitterView((Matrix4fc)view);
    }

    @Inject(method={"method_3188"}, require=0, at={@At(value="INVOKE", target="Lnet/minecraft/class_761;method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V")})
    private void millida$fgBeforeLevel(CallbackInfo info) {
        class_243 position = this.field_18765.method_71156();
        WorldRenderHook.beforeLevelRender(position.field_1352, position.field_1351, position.field_1350);
    }

    @Inject(method={"method_3188"}, require=0, at={@At(value="INVOKE", target="Lnet/minecraft/class_761;method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V", shift=At.Shift.AFTER)})
    private void millida$fgAfterLevel(CallbackInfo info) {
        WorldRenderHook.probePackMatrices();
        WorldRenderHook.afterLevelRender();
    }

    @Inject(method={"method_3188"}, require=0, at={@At(value="RETURN")})
    private void millida$fgHandMask(CallbackInfo info) {
        WorldRenderHook.captureHandMask();
    }
}


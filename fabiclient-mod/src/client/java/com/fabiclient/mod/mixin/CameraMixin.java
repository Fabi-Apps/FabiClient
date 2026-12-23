package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.impl.CameraControlModules;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private float xRot;
    @Shadow private float yRot;

    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow protected abstract void setPosition(double x, double y, double z);

    @Inject(method = "setup", at = @At("TAIL"))
    private void fabiclient$applyFreelook(Level level, Entity entity, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci) {
        if (FabiClientMod.modules() == null || entity == null || level == null) {
            return;
        }
        CameraControlModules.FreelookModule fl = FabiClientMod.modules().freelook;
        if (!fl.isActive()) {
            return;
        }
        fl.captureBaseIfNeeded(this.yRot, this.xRot);
        float orbitYaw = fl.effectiveYaw();
        float orbitPitch = fl.effectivePitch();
        double distance = fl.orbitDistance();

        double[] rawOffset = CameraControlModules.FreelookModule.cameraOffset(orbitYaw, orbitPitch, distance);
        Vec3 target = entity.getEyePosition(partialTick);
        Vec3 desired = target.add(rawOffset[0], rawOffset[1], rawOffset[2]);

        BlockHitResult hit = level.clip(new ClipContext(
                target, desired, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
        double[] offset = rawOffset;
        if (hit.getType() != HitResult.Type.MISS) {
            double clamped = Math.max(0.3, target.distanceTo(hit.getLocation()) - 0.1);
            offset = CameraControlModules.FreelookModule.cameraOffset(orbitYaw, orbitPitch, clamped);
        }

        this.setPosition(target.x + offset[0], target.y + offset[1], target.z + offset[2]);
        this.setRotation(orbitYaw, orbitPitch);
    }
}

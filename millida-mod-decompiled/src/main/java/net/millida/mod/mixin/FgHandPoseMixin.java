/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.class_11659
 *  net.minecraft.class_1268
 *  net.minecraft.class_1799
 *  net.minecraft.class_4587
 *  net.minecraft.class_742
 *  net.minecraft.class_759
 *  org.joml.Matrix4fc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.millida.mod.fg.HandMotion;
import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_759;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_759.class})
public abstract class FgHandPoseMixin {
    @Inject(method={"method_3228"}, require=0, at={@At(value="HEAD")})
    private void millida$fgHandPose(class_742 player, float partialTick, float pitch, class_1268 hand, float swing, class_1799 stack, float equip, class_4587 poseStack, class_11659 collector, int light, CallbackInfo info) {
        HandMotion.capture((Matrix4fc)RenderSystem.getModelViewStack(), poseStack.method_23760().method_23761());
    }
}


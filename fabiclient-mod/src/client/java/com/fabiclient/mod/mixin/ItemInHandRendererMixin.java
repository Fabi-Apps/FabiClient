package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public final class ItemInHandRendererMixin {
    @Inject(
        method = "renderArmWithItem",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER, ordinal = 0)
    )
    private void fabiclient$lowShield(
            AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand,
            float swingProgress, ItemStack stack, float equipProgress,
            PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (FabiClientMod.modules() == null || stack.isEmpty()) return;
        if (!(stack.getItem() instanceof ShieldItem)) return;
        FabiModule mod = FabiClientMod.modules().get("low_shield");
        if (mod != null && mod.isEnabled()) {
            float off = (float) mod.numOpt("offset", 0.24);
            poseStack.translate(0.0f, -off, 0.0f);
        }
    }
}

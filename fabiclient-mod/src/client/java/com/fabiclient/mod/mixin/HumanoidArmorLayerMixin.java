package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public final class HumanoidArmorLayerMixin<S extends HumanoidRenderState> {
    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void fabiclient$hideArmor(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack,
                                      EquipmentSlot slot, int light, S state, CallbackInfo ci) {
        if (FabiClientMod.modules() == null) return;
        FabiModule mod = FabiClientMod.modules().get("hide_armor");
        if (mod == null || !mod.isEnabled()) return;
        if (!(state instanceof AvatarRenderState ars)) return;

        if (mod.boolOpt("self_only", true)) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || ars.id != mc.player.getId()) return;
        }
        ci.cancel();
    }
}

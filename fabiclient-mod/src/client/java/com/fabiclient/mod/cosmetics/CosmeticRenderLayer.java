package com.fabiclient.mod.cosmetics;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class CosmeticRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public CosmeticRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        var cfg = FabiClientMod.config();
        if (!cfg.cosmeticsEnabled() || state.isSpectator) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity entity = mc.level.getEntity(state.id);
        if (!(entity instanceof Player player) || player.isInvisible()) return;

        UUID uuid = player.getUUID();
        if (mc.player != null && uuid.equals(mc.player.getUUID()) && !cfg.ownCosmeticsVisible()) {
            return;
        }
        if (cfg.hideCosmeticsInCombat() && player.hurtTime > 0) {
            return;
        }

        List<CosmeticItem.Equipped> worn = FabiClientMod.cosmetics().equippedFor(uuid);
        if (worn.isEmpty()) return;

        float timeSec = state.ageInTicks / 20.0f;
        for (CosmeticItem.Equipped eq : worn) {
            if (eq.slot() == CosmeticSlot.CAPE || eq.slot() == CosmeticSlot.EMOTE) continue;

            BedrockCosmeticModel model = FabiClientMod.cosmetics().getOrRequestModel(eq.id());
            Identifier tex = FabiClientMod.cosmetics().getCosmeticTexture(eq);
            if (model == null || tex == null) continue;

            int tintArgb = parseTint(eq.color());
            poseStack.pushPose();
            if (eq.slot() == CosmeticSlot.HAT) {
                getParentModel().head.translateAndRotate(poseStack);
            } else if (eq.slot() == CosmeticSlot.WINGS || eq.slot() == CosmeticSlot.BACK) {
                getParentModel().body.translateAndRotate(poseStack);
            }

            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutoutNoCull(tex), (pose, vc) -> {
                PoseStack local = new PoseStack();
                local.last().set(pose);
                model.render(local, vc, light, OverlayTexture.NO_OVERLAY, tintArgb, timeSec);
            });
            poseStack.popPose();
        }
    }

    private static int parseTint(String colorHex) {
        if (colorHex == null || colorHex.isBlank()) return 0xFFFFFFFF;
        String clean = colorHex.startsWith("#") ? colorHex.substring(1) : colorHex;
        try {
            if (clean.length() == 6) {
                return 0xFF000000 | Integer.parseInt(clean, 16);
            }
            if (clean.length() == 8) {
                return (int) Long.parseLong(clean, 16);
            }
        } catch (NumberFormatException ignored) {
        }
        return 0xFFFFFFFF;
    }
}

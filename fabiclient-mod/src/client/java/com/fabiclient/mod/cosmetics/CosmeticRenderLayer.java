package com.fabiclient.mod.cosmetics;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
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
    private static final int BROKEN_LIMIT = 3;
    private final Map<String, Integer> broken = new ConcurrentHashMap<>();

    public CosmeticRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        var cfg = FabiClientMod.config();
        if (!cfg.cosmeticsEnabled() || state.isSpectator) return;

        Minecraft mc = Minecraft.getInstance();
        List<CosmeticItem.Equipped> worn;
        if (com.fabiclient.mod.ui.fabi.widget.MenuAvatar.is(state.id)) {
            worn = FabiClientMod.cosmetics().localEquipped();
        } else {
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
            worn = FabiClientMod.cosmetics().equippedFor(uuid);
        }
        if (worn.isEmpty()) return;

        float timeSec = state.ageInTicks / 20.0f;
        PlayerModel parentModel = getParentModel();

        for (CosmeticItem.Equipped eq : worn) {
            if (eq.slot() == CosmeticSlot.CAPE || eq.slot() == CosmeticSlot.EMOTE) continue;
            if (isBroken(eq.id())) continue;

            CosmeticItem item = FabiClientMod.cosmetics().catalogItem(eq.id());
            String modelId = item != null && !item.modelId.isBlank() ? item.modelId : eq.id();
            CosmeticModel model = FabiClientMod.cosmetics().getOrRequestModel(modelId);
            if (model == null && !eq.id().equals(modelId)) {
                model = FabiClientMod.cosmetics().getOrRequestModel(eq.id());
            }
            Identifier tex = FabiClientMod.cosmetics().getCosmeticTexture(eq);
            if (model == null || tex == null) continue;
            int[] texSize = FabiClientMod.cosmetics().textureSize(eq.id());
            if (texSize != null) model.setAtlas(texSize[0], texSize[1]);
            final CosmeticModel renderModel = model;

            int tintArgb = parseTint(eq.color());
            String apiSlot = (eq.apiSlot() == null || eq.apiSlot().isBlank()) && item != null
                ? item.apiSlot
                : eq.apiSlot();
            CosmeticModel.PartProvider provider = model.hasAnchors ? anchor -> partMatrix(parentModel, anchor) : null;
            float[] fallback = model.hasAnchors
                ? null
                : partMatrix(parentModel, CosmeticAnchor.forSlot(eq.slot(), apiSlot));
            try {
                collector.submitCustomGeometry(poseStack, RenderTypes.entityCutoutNoCull(tex), (pose, vc) -> {
                    try {
                        renderModel.render(pose, vc, light, OverlayTexture.NO_OVERLAY, tintArgb, timeSec, fallback, provider);
                    } catch (RuntimeException e) {
                        noteBroken(eq.id(), e);
                    }
                });
            } catch (RuntimeException e) {
                noteBroken(eq.id(), e);
            }
        }
    }

    private static float[] partMatrix(PlayerModel model, CosmeticAnchor anchor) {
        if (model == null || anchor == null) return null;
        return switch (anchor) {
            case HEAD -> CosmeticModel.partMatrix(model.head);
            case BODY -> CosmeticModel.partMatrix(model.body);
            case LEFT_ARM -> CosmeticModel.partMatrix(model.leftArm);
            case RIGHT_ARM -> CosmeticModel.partMatrix(model.rightArm);
            case LEFT_LEG -> CosmeticModel.partMatrix(model.leftLeg);
            case RIGHT_LEG -> CosmeticModel.partMatrix(model.rightLeg);
            case CAPE -> CosmeticModel.capeHang(CosmeticModel.partMatrix(model.body));
            case ROOT -> null;
        };
    }

    private boolean isBroken(String itemId) {
        if (itemId == null) return false;
        Integer times = broken.get(itemId);
        return times != null && times >= BROKEN_LIMIT;
    }

    private void noteBroken(String itemId, RuntimeException error) {
        if (itemId == null) return;
        int now = broken.merge(itemId, 1, Integer::sum);
        if (now == BROKEN_LIMIT) {
            FabiClientMod.LOGGER.warn("Cosmético {} desactivado en esta sesión: {}", itemId, String.valueOf(error));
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

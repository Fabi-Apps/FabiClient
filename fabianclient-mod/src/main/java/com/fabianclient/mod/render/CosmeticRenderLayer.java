package com.fabianclient.mod.render;

import java.util.UUID;

import com.fabianclient.mod.FabianClient;
import com.fabianclient.mod.cosmetics.CosmeticItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

/**
 * Capa de renderizado de cosméticos para jugadores.
 * Aplica los cosméticos del vestidor local únicamente al propio jugador para evitar
 * duplicar el equipamiento local sobre otros jugadores en multijugador.
 */
public final class CosmeticRenderLayer
        extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {

    public CosmeticRenderLayer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        if (!FabianClient.started() || state.invisible) {
            return;
        }
        if (FabianClient.wardrobe() == null || FabianClient.catalog() == null || FabianClient.textures() == null) {
            return;
        }
        if (!FabianClient.settings().cosmeticsEnabled || !FabianClient.settings().showOwn) {
            return;
        }
        UUID player = playerId(state);
        if (player == null || !isSelf(player)) {
            return;
        }
        float sway = Math.min(limbDistance, 1.0f) * 1.2f;
        drawSlot(matrices, queue, light, "CAPE", CosmeticQuads.cape(sway), this.getContextModel().body);
        drawSlot(matrices, queue, light, "BACK", CosmeticQuads.backItem(sway), this.getContextModel().body);
        drawSlot(matrices, queue, light, "HAT", CosmeticQuads.hat(), this.getContextModel().head);
    }

    private void drawSlot(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                          String slot, float[] quads, net.minecraft.client.model.ModelPart anchor) {
        String itemId = FabianClient.wardrobe().equippedIn(slot);
        if (itemId == null || anchor == null) {
            return;
        }
        CosmeticItem item = FabianClient.catalog().byId(itemId);
        if (item == null) {
            return;
        }
        Identifier texture = FabianClient.textures().lookup(item);
        if (texture == null) {
            return;
        }
        matrices.push();
        try {
            anchor.applyTransform(matrices);
            queue.submitCustom(matrices, RenderLayers.entityTranslucent(texture),
                    (pose, consumer) -> CosmeticQuads.draw(quads, pose, (VertexConsumer) consumer, light));
        } catch (RuntimeException broken) {
            FabianClient.platform().logger().debug("Cosmetico {} fallo al renderizar: {}", itemId, broken.toString());
        } finally {
            matrices.pop();
        }
    }

    static UUID playerId(PlayerEntityRenderState state) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return FabianClient.started() && FabianClient.wardrobe() != null
                    ? FabianClient.wardrobe().owner()
                    : null;
        }
        Entity entity = client.world.getEntityById(state.id);
        return entity == null ? null : entity.getUuid();
    }

    static boolean isSelf(UUID player) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            return client.player.getUuid().equals(player);
        }
        UUID owner = FabianClient.wardrobe() != null ? FabianClient.wardrobe().owner() : null;
        return owner != null && owner.equals(player);
    }
}

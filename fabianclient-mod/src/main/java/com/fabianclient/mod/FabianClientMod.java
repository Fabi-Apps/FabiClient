package com.fabianclient.mod;

import java.nio.file.Path;

import com.fabianclient.mod.render.CosmeticRenderLayer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

/**
 * Entrypoint de FabiClient Cosmetics.
 * Portado de la arquitectura de Millida (net.millida.mod.MillidaMod) con
 * la pila social (friends/party/duo) eliminada y la marca FabiClient.
 */
public final class FabianClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabianClient.start(new FabricPlatform());
        FabianKeys.register();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer) {
                LivingEntityRenderer playerContext = renderer;
                helper.register((FeatureRenderer) new CosmeticRenderLayer(
                        (FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel>) playerContext));
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> FabianClient.tick());
    }

    /** Plataforma Fabric: rutas y datos del entorno (port de MillidaMod.FabricPlatform). */
    private static final class FabricPlatform extends ClientPlatform {
        private FabricPlatform() {
        }

        @Override
        public String loaderName() {
            return "fabric";
        }

        @Override
        public String modVersion() {
            return FabricLoader.getInstance().getModContainer("fabianclient")
                    .map(container -> container.getMetadata().getVersion().getFriendlyString())
                    .orElse("dev");
        }

        @Override
        public Path dataDir() {
            return FabricLoader.getInstance().getGameDir().resolve("fabianclient");
        }

        @Override
        public Path configFile() {
            return FabricLoader.getInstance().getConfigDir().resolve("fabianclient.json");
        }

        @Override
        public boolean development() {
            return FabricLoader.getInstance().isDevelopmentEnvironment();
        }
    }
}

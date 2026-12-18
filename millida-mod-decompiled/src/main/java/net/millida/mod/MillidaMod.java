/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_10055
 *  net.minecraft.class_1007
 *  net.minecraft.class_3883
 *  net.minecraft.class_3887
 *  net.minecraft.class_591
 *  net.minecraft.class_922
 */
package net.millida.mod;

import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.millida.mod.ClientPlatform;
import net.millida.mod.Millida;
import net.millida.mod.OptionalUi;
import net.millida.mod.actions.Actions;
import net.millida.mod.cosmetics.CosmeticRenderLayer;
import net.millida.mod.cosmetics.DemoWardrobe;
import net.millida.mod.net.CosmeticChannel;
import net.millida.mod.voice.VoiceLoader;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_591;
import net.minecraft.class_922;

public final class MillidaMod
implements ClientModInitializer {
    public void onInitializeClient() {
        Millida.start(new FabricPlatform());
        Actions.register();
        CosmeticChannel.register();
        VoiceLoader.register();
        OptionalUi.register();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof class_1007) {
                class_922 playerContext = renderer;
                helper.register((class_3887)new CosmeticRenderLayer((class_3883<class_10055, class_591>)playerContext, Millida.assets(), Millida.motion()));
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Millida.tick();
            DemoWardrobe.tick();
        });
    }

    private static final class FabricPlatform
    extends ClientPlatform {
        private FabricPlatform() {
        }

        @Override
        public String loaderName() {
            return "fabric";
        }

        @Override
        public String modVersion() {
            return FabricLoader.getInstance().getModContainer("fabiclient")
                .or(() -> FabricLoader.getInstance().getModContainer("millida"))
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("dev");
        }

        @Override
        public Path dataDir() {
            return FabricLoader.getInstance().getGameDir().resolve("millida");
        }

        @Override
        public Path configFile() {
            return FabricLoader.getInstance().getConfigDir().resolve("millida.json");
        }

        @Override
        public boolean development() {
            return FabricLoader.getInstance().isDevelopmentEnvironment();
        }
    }
}


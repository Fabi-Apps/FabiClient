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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.millida.mod.ClientPlatform;
import net.millida.mod.Millida;
import net.millida.mod.compat.GameVersion;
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
    private static final Logger LOGGER = LoggerFactory.getLogger("FabiClient");

    public void onInitializeClient() {
        // Rango declarado: 1.7 ... 26.4+. Antes de 1.14 no hay intermediary:
        // los hooks no pueden mapear, así que el mod queda inerte (sin crash).
        if (GameVersion.isPreIntermediary()) {
            LOGGER.info("FabiClient: Minecraft " + GameVersion.raw() + " anterior a 1.14 no soportado; mod inactivo");
            return;
        }
        // Cada subsistema se registra de forma tolerante: si una API cambió en
        // esta versión del juego, la feature se apaga y el cliente sigue vivo.
        try {
            Millida.start(new FabricPlatform());
        }
        catch (Throwable broken) {
            LOGGER.warn("FabiClient: núcleo no disponible en " + GameVersion.raw() + ": " + broken);
            return;
        }
        this.safe(() -> Actions.register(), "acciones");
        this.safe(() -> CosmeticChannel.register(), "canal de cosméticos");
        this.safe(() -> VoiceLoader.register(), "voz");
        this.safe(() -> OptionalUi.register(), "UI opcional");
        try {
            LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
                if (renderer instanceof class_1007) {
                    class_922 playerContext = renderer;
                    helper.register((class_3887)new CosmeticRenderLayer((class_3883<class_10055, class_591>)playerContext, Millida.assets(), Millida.motion()));
                }
            });
        }
        catch (Throwable broken) {
            LOGGER.warn("FabiClient: capa de cosméticos no disponible en " + GameVersion.raw() + ": " + broken);
        }
        try {
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                if (client.method_22683() != null) {
                    net.millida.mod.FabiClientWindowIcon.ensureApplied(client.method_22683().method_4490());
                }
                if (Millida.started() && client.method_1548() != null) {
                    java.util.UUID sessionId = client.field_1724 != null
                        ? client.field_1724.method_5667()
                        : client.method_1548().method_44717();
                    if (sessionId != null && !sessionId.equals(Millida.wardrobe().owner())) {
                        String sessionNick = client.method_1548().method_1676();
                        Millida.wardrobe().bind(sessionId, sessionNick);
                        Millida.core().skins().refresh(sessionId);
                        Millida.skins().forget(sessionId);
                    }
                }
                Millida.tick();
                DemoWardrobe.tick();
            });
        }
        catch (Throwable broken) {
            LOGGER.warn("FabiClient: tick de cliente no disponible en " + GameVersion.raw() + ": " + broken);
        }
    }

    private void safe(Runnable step, String what) {
        try {
            step.run();
        }
        catch (Throwable broken) {
            LOGGER.warn("FabiClient: " + what + " no disponible en " + GameVersion.raw() + ": " + broken);
        }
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
            return FabricLoader.getInstance().getModContainer("millida").map(container -> container.getMetadata().getVersion().getFriendlyString()).orElse("dev");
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


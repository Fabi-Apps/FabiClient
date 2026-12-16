package com.fabianclient.mod;

import java.util.Locale;

import com.fabianclient.mod.bridge.LauncherBridge;
import com.fabianclient.mod.config.FabianSettings;
import com.fabianclient.mod.cosmetics.CosmeticCatalog;
import com.fabianclient.mod.cosmetics.CosmeticTextures;
import com.fabianclient.mod.cosmetics.Wardrobe;

/**
 * Hub central del mod (port de net.millida.mod.Millida, sin social).
 * Da acceso estático a plataforma, ajustes, catálogo, vestidor y bridge del launcher.
 */
public final class FabianClient {
    private static ClientPlatform platform;
    private static FabianSettings settings;
    private static LauncherBridge bridge;
    private static CosmeticCatalog catalog;
    private static CosmeticTextures textures;
    private static Wardrobe wardrobe;
    private static long lastCatalogCheck;

    private FabianClient() {
    }

    public static void start(ClientPlatform host) {
        platform = host;
        settings = FabianSettings.load(host.configFile());
        bridge = LauncherBridge.discover(host.dataDir());
        textures = new CosmeticTextures(host);
        catalog = CosmeticCatalog.load(host.dataDir(), bridge, host.development());
        wardrobe = new Wardrobe(settings, catalog);
        platform.logger().info("FabiClient {} [{}] iniciado; launcher={} catalogo={} items",
                platform.modVersion(), platform.loaderName(), bridge.connected() ? "conectado" : "no detectado",
                catalog.size());
    }

    public static boolean started() {
        return platform != null;
    }

    public static ClientPlatform platform() {
        return platform;
    }

    public static FabianSettings settings() {
        return settings;
    }

    public static LauncherBridge bridge() {
        return bridge;
    }

    public static CosmeticCatalog catalog() {
        return catalog;
    }

    public static CosmeticTextures textures() {
        return textures;
    }

    public static Wardrobe wardrobe() {
        return wardrobe;
    }

    /** Tick global: refresca el catálogo si el launcher lo reescribió y guarda ajustes con cambios. */
    public static void tick() {
        if (!started()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastCatalogCheck > 5000L) {
            lastCatalogCheck = now;
            catalog.refreshIfChanged();
        }
        wardrobe.tick();
        settings.saveIfDirty(platform.configFile());
    }
}

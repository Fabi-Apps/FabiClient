package com.fabiclient.legacy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Legacy Fabric ClientModInitializer entrypoint for Minecraft 1.7.10, 1.8.9, and 1.12.2.
 */
public final class FabiLegacyClientInit implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabiLegacyMod.init(FabricLoader.getInstance().getGameDir().toFile());
    }
}

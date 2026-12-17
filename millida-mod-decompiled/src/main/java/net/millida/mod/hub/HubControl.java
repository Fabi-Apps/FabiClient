/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.loader.api.FabricLoader
 */
package net.millida.mod.hub;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.millida.mod.hub.HubGame;
import net.millida.mod.hub.HubWeb;

public final class HubControl
implements ClientModInitializer {
    private static final String LOADER = "fabric";
    private static final String GAME = "minecraft";

    public void onInitializeClient() {
        HubGame.install();
        FabricLoader loader = FabricLoader.getInstance();
        String version = loader.getModContainer(GAME).map(game -> game.getMetadata().getVersion().getFriendlyString()).orElse("");
        HubWeb.install(loader.getGameDir(), version, LOADER);
        ClientTickEvents.END_CLIENT_TICK.register(HubGame::tick);
    }
}


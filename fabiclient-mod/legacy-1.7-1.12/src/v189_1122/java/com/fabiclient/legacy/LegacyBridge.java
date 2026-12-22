package com.fabiclient.legacy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;

public final class LegacyBridge {
    private LegacyBridge() {}

    public static Entity player(MinecraftClient client) {
        return client == null ? null : client.player;
    }

    public static Window window(MinecraftClient client) {
        return new Window(client);
    }
}

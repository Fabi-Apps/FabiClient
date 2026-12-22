package com.fabiclient.legacy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;

public final class LegacyBridge {
    private LegacyBridge() {}

    public static Entity player(MinecraftClient client) {
        return client == null ? null : client.field_3805;
    }

    public static Window window(MinecraftClient client) {
        return new Window(client, client.width, client.height);
    }
}

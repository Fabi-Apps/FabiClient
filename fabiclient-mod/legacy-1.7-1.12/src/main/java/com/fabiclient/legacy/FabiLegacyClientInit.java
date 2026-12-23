package com.fabiclient.legacy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.legacyfabric.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.legacyfabric.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.Entity;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Legacy Fabric ClientModInitializer entrypoint for Minecraft 1.7.10, 1.8.9, and 1.12.2.
 */
public final class FabiLegacyClientInit implements ClientModInitializer {
    private static boolean prevMenuDown;
    private static boolean prevWaypointDown;
    private static boolean prevLeftDown;
    private static boolean prevRightDown;
    private static boolean zooming;
    private static float savedFov = 70.0f;
    private static boolean fullbrightApplied;
    private static float savedGamma = 1.0f;

    @Override
    public void onInitializeClient() {
        FabiLegacyMod.init(FabricLoader.getInstance().getGameDir().toFile());

        ClientTickEvents.END_CLIENT_TICK.register(new ClientTickEvents.EndTick() {
            @Override
            public void onEndTick(MinecraftClient client) {
                onClientTick(client);
            }
        });

        HudRenderCallback.EVENT.register(new HudRenderCallback() {
            @Override
            public void onHudRender(MinecraftClient client, float tickDelta) {
                FabiLegacyHud.INSTANCE.render(client);
            }
        });
    }

    private static void onClientTick(MinecraftClient client) {
        if (client == null || client.options == null) {
            return;
        }

        boolean leftDown = Mouse.isButtonDown(0);
        boolean rightDown = Mouse.isButtonDown(1);
        FabiLegacyCpsTracker cps = FabiLegacyMod.cpsTracker();
        if (cps != null) {
            if (leftDown && !prevLeftDown) {
                cps.recordLeftClick();
            }
            if (rightDown && !prevRightDown) {
                cps.recordRightClick();
            }
        }
        prevLeftDown = leftDown;
        prevRightDown = rightDown;

        // Fullbright
        if (FabiLegacyMod.isModuleEnabled("fullbright")) {
            if (!fullbrightApplied) {
                savedGamma = client.options.gamma;
                fullbrightApplied = true;
            }
            client.options.gamma = 12.0f;
        } else if (fullbrightApplied) {
            client.options.gamma = savedGamma;
            fullbrightApplied = false;
        }

        // ToggleSprint
        Entity player = LegacyBridge.player(client);
        if (FabiLegacyMod.isModuleEnabled("toggle_sprint") && player != null && client.currentScreen == null) {
            if (Keyboard.isKeyDown(Keyboard.KEY_W) && !Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
                player.setSprinting(true);
            }
        }

        // Zoom (C)
        boolean wantZoom = client.currentScreen == null
            && FabiLegacyMod.isModuleEnabled("zoom")
            && Keyboard.isKeyDown(Keyboard.KEY_C);
        if (wantZoom) {
            if (!zooming) {
                savedFov = client.options.fov;
                zooming = true;
            }
            FabiLegacyConfig cfg = FabiLegacyMod.config();
            float factor = cfg != null ? cfg.zoomFactor() : 4.0f;
            float target = Math.max(10.0f, savedFov / factor);
            client.options.fov = client.options.fov + (target - client.options.fov) * 0.4f;
        } else if (zooming) {
            client.options.fov = savedFov;
            zooming = false;
        }

        if (client.currentScreen != null) {
            prevMenuDown = Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
            prevWaypointDown = Keyboard.isKeyDown(Keyboard.KEY_B);
            return;
        }

        boolean menuDown = Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
        if (menuDown && !prevMenuDown) {
            client.setScreen(new FabiLegacyMenuScreen());
        }
        prevMenuDown = menuDown;

        boolean wpDown = Keyboard.isKeyDown(Keyboard.KEY_B);
        if (wpDown && !prevWaypointDown && FabiLegacyMod.isModuleEnabled("waypoints") && player != null) {
            String worldKey = currentWorldKey(client);
            int idx = FabiLegacyMod.waypoints().list(worldKey, player.dimension).size() + 1;
            String wpId = "wp_" + System.currentTimeMillis();
            FabiLegacyMod.waypoints().add(new FabiLegacyWaypoints.Waypoint(
                wpId, "Punto #" + idx, worldKey, player.dimension, player.x, player.y, player.z, 0x5EC46D, true
            ));
        }
        prevWaypointDown = wpDown;
    }

    public static String currentWorldKey(MinecraftClient client) {
        if (client != null) {
            ServerInfo srv = client.getCurrentServerEntry();
            if (srv != null && srv.address != null && !srv.address.trim().isEmpty()) {
                return "server:" + srv.address.trim();
            }
            if (client.isInSingleplayer()) {
                return "local:singleplayer";
            }
        }
        return "local:default";
    }
}

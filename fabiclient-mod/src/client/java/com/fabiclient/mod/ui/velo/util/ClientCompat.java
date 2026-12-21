/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.world.level.storage.LevelResource;

/**
 * The handful of client accessors the ported menu code needs. FabiClient builds for
 * 1.21.11 only, so there is no version branching here.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class ClientCompat {

    private ClientCompat() {
    }

    public static Screen currentScreen() {
        return Minecraft.getInstance().screen;
    }

    public static Screen screen() {
        return Minecraft.getInstance().screen;
    }

    /** A resource reload is running (the loading overlay is up). */
    public static boolean reloadingResources() {
        return Minecraft.getInstance().getOverlay() != null;
    }

    /** The integer GUI scale (screen pixels per GUI unit). */
    public static int guiScale() {
        return Math.round(Minecraft.getInstance().getWindow().getGuiScale());
    }

    /** The window's framebuffer size in real pixels (what the GUI scale divides). */
    public static int framebufferWidth() {
        return Minecraft.getInstance().getWindow().getWidth();
    }

    public static int framebufferHeight() {
        return Minecraft.getInstance().getWindow().getHeight();
    }

    public static boolean isSingleplayer() {
        return Minecraft.getInstance().isSingleplayer();
    }

    /** The open singleplayer world's save name, or null when not in singleplayer. */
    public static String singleplayerWorldName() {
        try {
            var server = Minecraft.getInstance().getSingleplayerServer();
            return server == null ? null : server.getWorldData().getLevelName();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** The open singleplayer world's save folder, or null. */
    public static String singleplayerFolderName() {
        try {
            var server = Minecraft.getInstance().getSingleplayerServer();
            var root = server == null ? null : server.getWorldPath(LevelResource.ROOT);
            if (root == null) {
                return null;
            }
            var folder = root.toAbsolutePath().normalize().getFileName();
            return folder == null ? null : folder.toString();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Address as typed in the server list ("play.example.net"), or null when not on a remote server. */
    public static String currentServerAddress() {
        ServerData entry = Minecraft.getInstance().getCurrentServer();
        return entry == null ? null : entry.ip;
    }

    public static String currentServerName() {
        ServerData entry = Minecraft.getInstance().getCurrentServer();
        return entry == null ? null : entry.name;
    }

    public static boolean isRealm() {
        ServerData entry = Minecraft.getInstance().getCurrentServer();
        return entry != null && entry.isRealm();
    }

    /** The Minecraft version the game runs. */
    public static String minecraftVersion() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("");
    }

    /** Leaves the current world/server and connects to {@code address}. */
    public static void joinServer(String address, String label) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            client.disconnectFromWorld(net.minecraft.network.chat.Component.literal("Joining a friend"));
        }
        var info = new ServerData(label, address, ServerData.Type.OTHER);
        net.minecraft.client.gui.screens.ConnectScreen.startConnecting(
                new net.minecraft.client.gui.screens.TitleScreen(), client,
                ServerAddress.parseString(address), info, false, null);
    }

    /** "minecraft:overworld" etc, or null outside a world. */
    public static String dimensionId() {
        Minecraft client = Minecraft.getInstance();
        return client.level == null ? null : String.valueOf(client.level.dimension().identifier());
    }

    /**
     * Where a world position sits relative to the live render camera: {@code {viewX, viewY, viewZ, tanHalfFov}}.
     * {@link #project} turns it into screen coordinates.
     */
    public static float[] cameraView(double x, double y, double z) {
        Minecraft client = Minecraft.getInstance();
        var camera = client.gameRenderer.getMainCamera();
        var position = camera.position();
        org.joml.Quaternionf rotation = new org.joml.Quaternionf(camera.rotation());
        float fov = client.options.fov().get().floatValue();
        org.joml.Vector3f view = new org.joml.Vector3f(
                (float) (x - position.x), (float) (y - position.y), (float) (z - position.z));
        rotation.conjugate().transform(view);
        float tanHalf = (float) Math.tan(Math.toRadians(Math.max(1f, fov)) / 2.0);
        return new float[] {view.x, view.y, view.z, tanHalf};
    }

    /** Screen position of a {@link #cameraView} result, or null when it's behind the camera. */
    public static float[] project(float[] view, int screenWidth, int screenHeight) {
        if (view[2] >= -0.05f) {
            return null;
        }
        float aspect = screenWidth / (float) Math.max(1, screenHeight);
        float ndcX = view[0] / (-view[2] * view[3] * aspect);
        float ndcY = view[1] / (-view[2] * view[3]);
        return new float[] {(ndcX + 1f) / 2f * screenWidth, (1f - ndcY) / 2f * screenHeight};
    }
}

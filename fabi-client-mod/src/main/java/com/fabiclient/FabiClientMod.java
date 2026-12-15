package com.fabiclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//? if <1.21.10 {
/*import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?} else if <26.1 {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
*///?}

//? if =1.21.10 {
/*import net.minecraft.resources.ResourceLocation;
*///?} else if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?}

//? if <1.21.11 {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.GuiGraphics;
*///?} else if <26.1 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.GuiGraphics;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}

public final class FabiClientMod implements ClientModInitializer {
    public static final String MOD_ID = "fabiclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("FabiClient");

    private static FabiClientConfig config;
    private static KeyMapping zoomKey;
    private static KeyMapping sprintKey;
    private static KeyMapping fullbrightKey;
    private static KeyMapping hudKey;

    private static boolean zooming = false;
    private static boolean wasZooming = false;
    private static double savedSensitivity = 0.5;
    private static double currentZoomMultiplier = 1.0;

    private static String hudNotice = null;
    private static long hudNoticeUntilMs = 0L;

    @Override
    public void onInitializeClient() {
        config = FabiClientConfig.load();

        //? if <1.21.10 {
        /*zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.fabiclient"));
        sprintKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.sprint", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.fabiclient"));
        fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.fullbright", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "category.fabiclient"));
        hudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.fabiclient"));
        *///?} else if =1.21.10 {
        /*KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "main"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.zoom", GLFW.GLFW_KEY_C, category));
        sprintKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.sprint", GLFW.GLFW_KEY_V, category));
        fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.fullbright", GLFW.GLFW_KEY_B, category));
        hudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.hud", GLFW.GLFW_KEY_H, category));
        *///?} else if <26.1 {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.zoom", GLFW.GLFW_KEY_C, category));
        sprintKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.sprint", GLFW.GLFW_KEY_V, category));
        fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.fullbright", GLFW.GLFW_KEY_B, category));
        hudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabiclient.hud", GLFW.GLFW_KEY_H, category));
        //?} else {
        /*KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.fabiclient.zoom", GLFW.GLFW_KEY_C, category));
        sprintKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.fabiclient.sprint", GLFW.GLFW_KEY_V, category));
        fullbrightKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.fabiclient.fullbright", GLFW.GLFW_KEY_B, category));
        hudKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.fabiclient.hud", GLFW.GLFW_KEY_H, category));
        *///?}

        ClientTickEvents.END_CLIENT_TICK.register(FabiClientMod::onClientTick);

        //? if <1.21.11 {
        /*HudRenderCallback.EVENT.register((gui, delta) -> renderHud(gui));
        *///?} else {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "hud"),
                (gui, delta) -> renderHud(gui));
        //?}

        LOGGER.info("FabiClient mod initialized (HUD={}, ToggleSprint={}, Fullbright={})",
                config.hudEnabled, config.toggleSprint, config.fullbright);
    }

    private static void onClientTick(Minecraft mc) {
        if (mc.player == null) {
            return;
        }

        while (sprintKey.consumeClick()) {
            config.toggleSprint = !config.toggleSprint;
            config.save();
            showNotice(config.toggleSprint ? "Sprint: ON" : "Sprint: OFF");
        }

        while (fullbrightKey.consumeClick()) {
            config.fullbright = !config.fullbright;
            config.save();
            showNotice(config.fullbright ? "Fullbright: ON" : "Fullbright: OFF");
        }

        while (hudKey.consumeClick()) {
            config.hudEnabled = !config.hudEnabled;
            config.save();
            showNotice(config.hudEnabled ? "HUD: ON" : "HUD: OFF");
        }

        if (config.toggleSprint && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) {
            mc.player.setSprinting(true);
        }

        boolean wantZoom = zoomKey.isDown() && mc.screen == null;
        if (wantZoom != wasZooming) {
            if (wantZoom) {
                savedSensitivity = mc.options.sensitivity().get();
                mc.options.sensitivity().set(savedSensitivity * 0.35);
            } else {
                mc.options.sensitivity().set(savedSensitivity);
            }
            wasZooming = wantZoom;
        }
        zooming = wantZoom;
        double target = zooming ? config.zoomFactor : 1.0;
        currentZoomMultiplier += (target - currentZoomMultiplier) * 0.35;
    }

    private static void showNotice(String text) {
        hudNotice = text;
        hudNoticeUntilMs = System.currentTimeMillis() + 2000L;
    }

    //? if <26.1 {
    private static void renderHud(GuiGraphics gui) {
    //?} else {
    /*private static void renderHud(GuiGraphicsExtractor gui) {
    *///?}
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        //? if <1.21.11 {
        /*if (mc.options.hideGui) {
            return;
        }
        *///?}

        long now = System.currentTimeMillis();
        boolean showToast = hudNotice != null && now < hudNoticeUntilMs;
        if (!config.hudEnabled && !showToast) {
            return;
        }

        int x = 8;
        int y = 8;

        if (config.hudEnabled) {
            int fps = mc.getFps();
            int px = (int) Math.floor(mc.player.getX());
            int py = (int) Math.floor(mc.player.getY());
            int pz = (int) Math.floor(mc.player.getZ());
            String dir = facingLabel(mc.player.getYRot());

            int ping = 0;
            ClientPacketListener conn = mc.getConnection();
            if (conn != null) {
                PlayerInfo info = conn.getPlayerInfo(mc.player.getUUID());
                if (info != null) {
                    ping = info.getLatency();
                }
            }

            String line1 = "FabiClient  " + fps + " FPS  " + ping + " ms";
            String line2 = "XYZ: " + px + " " + py + " " + pz + " [" + dir + "]";
            StringBuilder flags = new StringBuilder();
            if (config.toggleSprint) flags.append("[Sprint] ");
            if (config.fullbright) flags.append("[Fullbright] ");
            if (zooming) flags.append("[Zoom]");
            String line3 = flags.toString().trim();

            int width = Math.max(mc.font.width(line1), mc.font.width(line2));
            if (!line3.isEmpty()) {
                width = Math.max(width, mc.font.width(line3));
            }
            int rows = line3.isEmpty() ? 2 : 3;
            int boxW = width + 10;
            int boxH = rows * 11 + 6;

            gui.fill(x - 4, y - 4, x - 4 + boxW, y - 4 + boxH, 0x90101418);
            gui.fill(x - 4, y - 4, x - 2, y - 4 + boxH, 0xFF38C96D);

            drawText(gui, mc, line1, x + 1, y, 0xFFEAF7EE);
            drawText(gui, mc, line2, x + 1, y + 11, 0xFFB8C7D4);
            if (!line3.isEmpty()) {
                drawText(gui, mc, line3, x + 1, y + 22, 0xFF6CE598);
            }
            y += boxH + 4;
        }

        if (showToast) {
            int tw = mc.font.width(hudNotice) + 10;
            gui.fill(x - 4, y - 2, x - 4 + tw, y + 12, 0xB0101418);
            drawText(gui, mc, hudNotice, x + 1, y + 1, 0xFF6CE598);
        }
    }

    //? if <26.1 {
    private static void drawText(GuiGraphics gui, Minecraft mc, String text, int x, int y, int color) {
        gui.drawString(mc.font, text, x, y, color);
    }
    //?} else {
    /*private static void drawText(GuiGraphicsExtractor gui, Minecraft mc, String text, int x, int y, int color) {
        gui.text(mc.font, text, x, y, color);
    }
    *///?}

    private static String facingLabel(float yaw) {
        float norm = ((yaw % 360.0f) + 360.0f) % 360.0f;
        if (norm >= 337.5f || norm < 22.5f) return "S";
        if (norm < 67.5f) return "SW";
        if (norm < 112.5f) return "W";
        if (norm < 157.5f) return "NW";
        if (norm < 202.5f) return "N";
        if (norm < 247.5f) return "NE";
        if (norm < 292.5f) return "E";
        return "SE";
    }

    public static boolean isZooming() {
        return zooming || currentZoomMultiplier < 0.995;
    }

    public static double getZoomMultiplier() {
        return currentZoomMultiplier;
    }

    public static boolean isFullbright() {
        return config != null && config.fullbright;
    }
}

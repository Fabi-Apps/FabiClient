package com.fabiclient.legacy;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Renderizador HUD en vivo para Minecraft Legacy (1.7.10, 1.8.9 y 1.12.2).
 */
public final class FabiLegacyHud extends DrawableHelper {
    public static final FabiLegacyHud INSTANCE = new FabiLegacyHud();

    private FabiLegacyHud() {}

    public void render(MinecraftClient client) {
        if (client == null || client.options == null || client.textRenderer == null) {
            return;
        }
        if (client.currentScreen != null || client.options.debugEnabled) {
            return;
        }

        FabiLegacyConfig cfg = FabiLegacyMod.config();
        if (cfg == null) {
            return;
        }

        Window win = LegacyBridge.window(client);
        int sw = (int) Math.round(win.getScaledWidth());
        int sh = (int) Math.round(win.getScaledHeight());
        if (sw <= 0 || sh <= 0) {
            return;
        }

        int accent = 0xFF000000 | cfg.accentRgb();
        int bg = 0xB811151B;
        int fg = 0xFFF1F4F8;
        Entity player = LegacyBridge.player(client);

        if (FabiLegacyMod.isModuleEnabled("fps")) {
            drawBadge(client, "FPS: " + client.currentFps, cfg.hudX("fps", 0.02f), cfg.hudY("fps", 0.02f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("cps")) {
            FabiLegacyCpsTracker cps = FabiLegacyMod.cpsTracker();
            String txt = "CPS: " + (cps != null ? (cps.leftCps() + " | " + cps.rightCps()) : "0 | 0");
            drawBadge(client, txt, cfg.hudX("cps", 0.02f), cfg.hudY("cps", 0.07f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("ping")) {
            ServerInfo srv = client.getCurrentServerEntry();
            String pingTxt = (srv != null && srv.ping >= 0) ? ("Ping: " + srv.ping + " ms") : "Ping: Local";
            drawBadge(client, pingTxt, cfg.hudX("ping", 0.02f), cfg.hudY("ping", 0.12f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("coordinates") && player != null) {
            int px = (int) Math.floor(player.x);
            int py = (int) Math.floor(player.y);
            int pz = (int) Math.floor(player.z);
            String coords = cfg.maskCoordinates(px, py, pz) + " [" + cardinal(player.yaw) + "]";
            drawBadge(client, coords, cfg.hudX("coordinates", 0.02f), cfg.hudY("coordinates", 0.17f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("toggle_sprint") && player != null) {
            String sprintLabel = player.isSprinting() ? "[Sprint: Activo]" : "[Sprint: Listo]";
            drawBadge(client, sprintLabel, cfg.hudX("toggle_sprint", 0.02f), cfg.hudY("toggle_sprint", 0.90f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("keystrokes")) {
            renderKeystrokes(client, cfg, sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("waypoints") && player != null && FabiLegacyMod.waypoints() != null) {
            renderWaypoints(client, cfg, player, sw, sh, bg, accent, fg);
        }

        drawBadge(client, "FabiClient " + FabiLegacyMod.VERSION, 0.02f, 0.95f, sw, sh, bg, accent, 0xFFB8C4D4);
    }

    private void drawBadge(
            MinecraftClient client,
            String text,
            float nx,
            float ny,
            int sw,
            int sh,
            int bg,
            int accent,
            int fg) {
        int w = client.textRenderer.getStringWidth(text) + 12;
        int h = 15;
        int x = Math.round(nx * sw);
        int y = Math.round(ny * sh);
        if (x + w > sw - 4) x = Math.max(4, sw - w - 4);
        if (y + h > sh - 4) y = Math.max(4, sh - h - 4);
        fill(x, y, x + w, y + h, bg);
        fill(x, y, x + 2, y + h, accent);
        drawWithShadow(client.textRenderer, text, x + 6, y + 4, fg);
    }

    private void renderKeystrokes(
            MinecraftClient client,
            FabiLegacyConfig cfg,
            int sw,
            int sh,
            int bg,
            int accent,
            int fg) {
        int bx = Math.round(cfg.hudX("keystrokes", 0.02f) * sw);
        int by = Math.round(cfg.hudY("keystrokes", 0.25f) * sh);
        int s = 18;
        int g = 2;
        int totalW = s * 3 + g * 2;
        if (bx + totalW > sw - 4) bx = Math.max(4, sw - totalW - 4);

        drawKey(client, bx + s + g, by, s, s, "W", Keyboard.isKeyDown(Keyboard.KEY_W), bg, accent, fg);
        drawKey(client, bx, by + s + g, s, s, "A", Keyboard.isKeyDown(Keyboard.KEY_A), bg, accent, fg);
        drawKey(client, bx + s + g, by + s + g, s, s, "S", Keyboard.isKeyDown(Keyboard.KEY_S), bg, accent, fg);
        drawKey(client, bx + (s + g) * 2, by + s + g, s, s, "D", Keyboard.isKeyDown(Keyboard.KEY_D), bg, accent, fg);

        int clickY = by + (s + g) * 2;
        int clickW = (totalW - g) / 2;
        FabiLegacyCpsTracker cps = FabiLegacyMod.cpsTracker();
        String lTxt = cps != null ? ("L " + cps.leftCps()) : "LMB";
        String rTxt = cps != null ? ("R " + cps.rightCps()) : "RMB";
        drawKey(client, bx, clickY, clickW, 14, lTxt, Mouse.isButtonDown(0), bg, accent, fg);
        drawKey(client, bx + clickW + g, clickY, totalW - clickW - g, 14, rTxt, Mouse.isButtonDown(1), bg, accent, fg);
        drawKey(client, bx, clickY + 16, totalW, 11, "---", Keyboard.isKeyDown(Keyboard.KEY_SPACE), bg, accent, fg);
    }

    private void drawKey(
            MinecraftClient client,
            int x,
            int y,
            int w,
            int h,
            String label,
            boolean active,
            int bg,
            int accent,
            int fg) {
        fill(x, y, x + w, y + h, active ? accent : bg);
        int tw = client.textRenderer.getStringWidth(label);
        int tx = x + Math.max(2, (w - tw) / 2);
        int ty = y + Math.max(1, (h - 8) / 2);
        drawWithShadow(client.textRenderer, label, tx, ty, active ? 0xFF0E1318 : fg);
    }

    private void renderWaypoints(
            MinecraftClient client,
            FabiLegacyConfig cfg,
            Entity player,
            int sw,
            int sh,
            int bg,
            int accent,
            int fg) {
        String worldKey = FabiLegacyClientInit.currentWorldKey(client);
        List<FabiLegacyWaypoints.Waypoint> list = FabiLegacyMod.waypoints().list(worldKey, player.dimension);
        if (list.isEmpty()) {
            return;
        }
        int count = Math.min(4, list.size());
        int w = 136;
        int h = 14 + count * 12;
        int x = Math.round(cfg.hudX("waypoints", 0.78f) * sw);
        int y = Math.round(cfg.hudY("waypoints", 0.10f) * sh);
        if (x + w > sw - 4) x = Math.max(4, sw - w - 4);
        if (y + h > sh - 4) y = Math.max(4, sh - h - 4);

        fill(x, y, x + w, y + h, bg);
        fill(x, y, x + 2, y + h, accent);
        drawWithShadow(client.textRenderer, "Waypoints", x + 6, y + 3, accent);
        for (int i = 0; i < count; i++) {
            FabiLegacyWaypoints.Waypoint wp = list.get(i);
            int dist = (int) Math.round(wp.distanceTo(player.x, player.y, player.z));
            int ry = y + 14 + i * 12;
            fill(x + 6, ry + 2, x + 10, ry + 6, 0xFF000000 | wp.color);
            drawWithShadow(client.textRenderer, wp.name + " " + dist + "m", x + 14, ry, fg);
        }
    }

    private static String cardinal(float yaw) {
        float y = yaw % 360.0f;
        if (y >= 180.0f) y -= 360.0f;
        if (y < -180.0f) y += 360.0f;
        if (y >= -45.0f && y < 45.0f) return "S";
        if (y >= 45.0f && y < 135.0f) return "O";
        if (y >= -135.0f && y < -45.0f) return "E";
        return "N";
    }
}

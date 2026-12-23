package com.fabiclient.legacy;

import java.text.SimpleDateFormat;
import java.util.Date;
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
    private static final long SESSION_START_MS = System.currentTimeMillis();
    private static final SimpleDateFormat CLOCK_FMT = new SimpleDateFormat("HH:mm");
    private long lastSpeedNs = -1L;
    private double lastX;
    private double lastZ;
    private double smoothBps;
    private long lastFrameNs = -1L;
    private double smoothFrameMs;
    private boolean hasPrevDist;
    private double prevDistX;
    private double prevDistZ;
    private double totalDistanceM;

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
            drawBadge(client, "FPS: " + LegacyBridge.fps(client), cfg.hudX("fps", 0.02f), cfg.hudY("fps", 0.02f), sw, sh, bg, accent, fg);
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

        if (FabiLegacyMod.isModuleEnabled("direction") && player != null) {
            float yaw = wrapYaw(player.yaw);
            String dirTxt = cardinalLong(yaw) + " (" + Math.round(yaw) + "°)";
            drawBadge(client, dirTxt, cfg.hudX("direction", 0.44f), cfg.hudY("direction", 0.02f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("portal_coords") && player != null && !(FabiLegacyMod.isModuleEnabled("streamer_mode") && cfg.hideCoordsInStreamerMode())) {
            if (player.dimension == 0 || player.dimension == -1) {
                boolean inNether = player.dimension == -1;
                long tx = Math.round(inNether ? player.x * 8.0 : player.x / 8.0);
                long tz = Math.round(inNether ? player.z * 8.0 : player.z / 8.0);
                String pTxt = (inNether ? "Overworld: " : "Nether: ") + tx + ", " + tz;
                drawBadge(client, pTxt, cfg.hudX("portal_coords", 0.02f), cfg.hudY("portal_coords", 0.54f), sw, sh, bg, accent, fg);
            }
        }

        if (FabiLegacyMod.isModuleEnabled("memory_hud")) {
            Runtime rt = Runtime.getRuntime();
            long usedMb = Math.max(0L, (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L));
            long maxMb = Math.max(1L, rt.maxMemory() / (1024L * 1024L));
            int pct = (int) Math.min(100L, Math.round(usedMb * 100.0 / maxMb));
            drawBadge(client, "RAM: " + pct + "% (" + usedMb + " MB)", cfg.hudX("memory_hud", 0.80f), cfg.hudY("memory_hud", 0.14f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("speed_hud") && player != null) {
            double bps = updateBps(player.x, player.z);
            drawBadge(client, String.format("Velocidad: %.2f BPS", bps), cfg.hudX("speed_hud", 0.02f), cfg.hudY("speed_hud", 0.22f), sw, sh, bg, accent, fg);
        } else if (player == null) {
            lastSpeedNs = -1L;
            smoothBps = 0.0;
        }

        if (FabiLegacyMod.isModuleEnabled("clock")) {
            drawBadge(client, CLOCK_FMT.format(new Date()), cfg.hudX("clock", 0.88f), cfg.hudY("clock", 0.02f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("session_timer")) {
            long sec = Math.max(0L, (System.currentTimeMillis() - SESSION_START_MS) / 1000L);
            long hh = sec / 3600L;
            long mm = (sec % 3600L) / 60L;
            long ss = sec % 60L;
            String sTxt = hh > 0 ? String.format("Sesión: %d:%02d:%02d", hh, mm, ss) : String.format("Sesión: %02d:%02d", mm, ss);
            drawBadge(client, sTxt, cfg.hudX("session_timer", 0.80f), cfg.hudY("session_timer", 0.08f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("server_address")) {
            ServerInfo srv = client.getCurrentServerEntry();
            String srvTxt;
            if (FabiLegacyMod.isModuleEnabled("streamer_mode")) {
                srvTxt = "Servidor: Oculto";
            } else if (srv != null && srv.address != null && !srv.address.trim().isEmpty()) {
                srvTxt = "Servidor: " + srv.address.trim();
            } else {
                srvTxt = "Servidor: Un jugador";
            }
            drawBadge(client, srvTxt, cfg.hudX("server_address", 0.78f), cfg.hudY("server_address", 0.20f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("custom_crosshair")) {
            int cx = sw / 2;
            int cy = sh / 2;
            fill(cx - 6, cy, cx - 2, cy + 1, accent);
            fill(cx + 3, cy, cx + 7, cy + 1, accent);
            fill(cx, cy - 6, cx + 1, cy - 2, accent);
            fill(cx, cy + 3, cx + 1, cy + 7, accent);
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

        long nowNs = System.nanoTime();
        if (lastFrameNs > 0L) {
            double rawMs = (nowNs - lastFrameNs) / 1000000.0;
            if (rawMs > 0.2 && rawMs < 500.0) {
                smoothFrameMs = smoothFrameMs <= 0.0 ? rawMs : (smoothFrameMs * 0.85 + rawMs * 0.15);
            }
        }
        lastFrameNs = nowNs;

        if (player != null) {
            if (hasPrevDist) {
                double dx = player.x - prevDistX;
                double dz = player.z - prevDistZ;
                double step = Math.sqrt(dx * dx + dz * dz);
                if (step > 0.005 && step < 25.0) {
                    totalDistanceM += step;
                }
            }
            prevDistX = player.x;
            prevDistZ = player.z;
            hasPrevDist = true;
        } else {
            hasPrevDist = false;
        }

        if (FabiLegacyMod.isModuleEnabled("mouse_buttons")) {
            int bx = Math.round(cfg.hudX("mouse_buttons", 0.02f) * sw);
            int by = Math.round(cfg.hudY("mouse_buttons", 0.48f) * sh);
            FabiLegacyCpsTracker cps = FabiLegacyMod.cpsTracker();
            String lTxt = cps != null ? ("L " + cps.leftCps()) : "LMB";
            String rTxt = cps != null ? ("R " + cps.rightCps()) : "RMB";
            drawKey(client, bx, by, 34, 15, lTxt, Mouse.isButtonDown(0), bg, accent, fg);
            drawKey(client, bx + 36, by, 34, 15, rTxt, Mouse.isButtonDown(1), bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("chunk_coords") && player != null && !(FabiLegacyMod.isModuleEnabled("streamer_mode") && cfg.hideCoordsInStreamerMode())) {
            int bx = (int) Math.floor(player.x);
            int by = (int) Math.floor(player.y);
            int bz = (int) Math.floor(player.z);
            String cTxt = "Chunk: " + (bx >> 4) + ", " + (by >> 4) + ", " + (bz >> 4)
                + " [" + (bx & 15) + " " + (by & 15) + " " + (bz & 15) + "]";
            drawBadge(client, cTxt, cfg.hudX("chunk_coords", 0.02f), cfg.hudY("chunk_coords", 0.60f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("frametime_hud")) {
            drawBadge(client, String.format("Frame: %.1f ms", smoothFrameMs), cfg.hudX("frametime_hud", 0.78f), cfg.hudY("frametime_hud", 0.26f), sw, sh, bg, accent, fg);
        }

        if (FabiLegacyMod.isModuleEnabled("session_stats")) {
            String dTxt = totalDistanceM >= 1000.0
                ? String.format("%.2f km", totalDistanceM / 1000.0)
                : (Math.round(totalDistanceM) + " m");
            FabiLegacyCpsTracker cps = FabiLegacyMod.cpsTracker();
            long clicks = cps != null ? (cps.totalLeft() + cps.totalRight()) : 0L;
            drawBadge(client, "Stats: " + dTxt + " | " + clicks + " clics", cfg.hudX("session_stats", 0.74f), cfg.hudY("session_stats", 0.32f), sw, sh, bg, accent, fg);
        }

        drawBadge(client, "FabiClient " + FabiLegacyMod.VERSION, 0.02f, 0.95f, sw, sh, bg, accent, 0xFFB8C4D4);
    }

    private double updateBps(double x, double z) {
        long now = System.nanoTime();
        if (lastSpeedNs < 0L) {
            lastSpeedNs = now;
            lastX = x;
            lastZ = z;
            return 0.0;
        }
        double dt = (now - lastSpeedNs) / 1000000000.0;
        if (dt >= 0.05) {
            double dx = x - lastX;
            double dz = z - lastZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            double instant = dist > 20.0 ? 0.0 : dist / dt;
            smoothBps = smoothBps * 0.65 + instant * 0.35;
            if (smoothBps < 0.01) smoothBps = 0.0;
            lastSpeedNs = now;
            lastX = x;
            lastZ = z;
        }
        return smoothBps;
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

    private static float wrapYaw(float yaw) {
        float y = yaw % 360.0f;
        if (y >= 180.0f) y -= 360.0f;
        if (y < -180.0f) y += 360.0f;
        return y;
    }

    private static String cardinal(float yaw) {
        float y = wrapYaw(yaw);
        if (y >= -45.0f && y < 45.0f) return "S";
        if (y >= 45.0f && y < 135.0f) return "O";
        if (y >= -135.0f && y < -45.0f) return "E";
        return "N";
    }

    private static String cardinalLong(float yaw) {
        float y = wrapYaw(yaw);
        if (y >= -22.5f && y < 22.5f) return "Sur";
        if (y >= 22.5f && y < 67.5f) return "Suroeste";
        if (y >= 67.5f && y < 112.5f) return "Oeste";
        if (y >= 112.5f && y < 157.5f) return "Noroeste";
        if (y >= -67.5f && y < -22.5f) return "Sureste";
        if (y >= -112.5f && y < -67.5f) return "Este";
        if (y >= -157.5f && y < -112.5f) return "Noreste";
        return "Norte";
    }
}

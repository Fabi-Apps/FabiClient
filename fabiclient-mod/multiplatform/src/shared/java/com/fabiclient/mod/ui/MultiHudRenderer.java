package com.fabiclient.mod.ui;

import com.fabiclient.mod.core.CpsTracker;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.modules.MultiModule;
import com.fabiclient.mod.modules.MultiModuleRegistry;
import com.fabiclient.mod.platform.GuiBridge;
import com.fabiclient.mod.waypoints.MultiWaypoints;
import com.fabiclient.mod.waypoints.Waypoint;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

public final class MultiHudRenderer {
    private static final DateTimeFormatter FMT_SHORT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FMT_LONG = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter FMT_12_SHORT = DateTimeFormatter.ofPattern("hh:mm a");
    private static final DateTimeFormatter FMT_12_LONG = DateTimeFormatter.ofPattern("hh:mm:ss a");
    private static final long SESSION_START_MS = System.currentTimeMillis();
    private static long lastSpeedNs = -1L;
    private static double lastX;
    private static double lastY;
    private static double lastZ;
    private static double smoothBps;
    private static long lastFrameNs = -1L;
    private static double smoothFrameMs;
    private static double peakFrameMs;
    private static long peakFrameAt;
    private static boolean hasPrevDist;
    private static double prevDistX;
    private static double prevDistZ;
    private static double totalDistanceM;
    private static int maxFpsSeen;

    public record HudSnapshot(
        int fps,
        int pingMs,
        boolean inWorld,
        double playerX,
        double playerY,
        double playerZ,
        float yaw,
        String serverAddress,
        String worldScope,
        String dimension,
        boolean sprinting,
        boolean keyW,
        boolean keyA,
        boolean keyS,
        boolean keyD,
        boolean keyJump,
        boolean leftDown,
        boolean rightDown,
        String mcVersion
    ) {}

    private MultiHudRenderer() {}

    public static void render(
            GuiBridge g,
            FabiConfig cfg,
            MultiModuleRegistry mods,
            CpsTracker cps,
            MultiWaypoints waypoints,
            HudSnapshot snap,
            int sw,
            int sh) {
        if (g == null || cfg == null || mods == null || snap == null) return;

        ThemeManager.Palette pal = ThemeManager.current(cfg);
        MultiModule styleMod = mods.get("hud_background");
        int alphaPct = styleMod != null ? styleMod.intOpt("alpha", 72) : 72;
        boolean accentBorder = styleMod == null || styleMod.boolOpt("accent_border", true);
        int bgAlpha = Math.max(20, Math.min(240, Math.round(alphaPct * 2.3f)));
        int panelBg = (bgAlpha << 24) | (pal.panelBg() & 0x00FFFFFF);

        boolean streamer = mods.isEnabled("streamer_mode");
        MultiModule streamerMod = mods.get("streamer_mode");
        boolean maskCoords = streamer && (streamerMod == null || streamerMod.boolOpt("mask_coords", true));
        boolean maskServer = streamer && (streamerMod == null || streamerMod.boolOpt("mask_server", true));

        MultiModule fpsMod = mods.get("fps");
        if (fpsMod != null && fpsMod.isEnabled()) {
            String text = fpsMod.boolOpt("show_label", true) ? ("FPS: " + snap.fps()) : Integer.toString(snap.fps());
            drawTag(g, fpsMod, text, sw, sh, fpsMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        }

        MultiModule cpsMod = mods.get("cps");
        if (cpsMod != null && cpsMod.isEnabled() && cps != null) {
            String text = cpsMod.boolOpt("show_right", true)
                ? ("CPS: " + cps.leftCps() + " | " + cps.rightCps())
                : ("CPS: " + cps.leftCps());
            if (cpsMod.boolOpt("show_peak", false)) {
                text += " (max " + cps.peakLeft() + ")";
            }
            drawTag(g, cpsMod, text, sw, sh, cpsMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        }

        MultiModule pingMod = mods.get("ping");
        if (pingMod != null && pingMod.isEnabled()) {
            String text = snap.pingMs() >= 0 ? ("Ping: " + snap.pingMs() + " ms") : "Ping: Local";
            drawTag(g, pingMod, text, sw, sh, pingMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        }

        MultiModule coordsMod = mods.get("coordinates");
        if (coordsMod != null && coordsMod.isEnabled() && snap.inWorld()) {
            String xyz = maskCoords
                ? "XYZ: ***, ***, ***"
                : String.format("XYZ: %d, %d, %d", Math.round(snap.playerX()), Math.round(snap.playerY()), Math.round(snap.playerZ()));
            if (coordsMod.boolOpt("show_direction", true)) {
                xyz += " [" + cardinalShort(snap.yaw()) + "]";
            }
            drawTag(g, coordsMod, xyz, sw, sh, coordsMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        }

        MultiModule dirMod = mods.get("direction");
        if (dirMod != null && dirMod.isEnabled() && snap.inWorld()) {
            String text = cardinalLong(snap.yaw());
            if (dirMod.boolOpt("show_yaw", true)) {
                float wrapped = wrapYaw(snap.yaw());
                text += String.format(" (%.0f°)", wrapped);
            }
            drawTag(g, dirMod, text, sw, sh, panelBg, pal, accentBorder);
        }

        MultiModule clockMod = mods.get("clock");
        if (clockMod != null && clockMod.isEnabled()) {
            boolean secs = clockMod.boolOpt("seconds", false);
            boolean h24 = clockMod.boolOpt("format_24h", true);
            DateTimeFormatter fmt = h24 ? (secs ? FMT_LONG : FMT_SHORT) : (secs ? FMT_12_LONG : FMT_12_SHORT);
            String now = LocalTime.now().format(fmt);
            drawTag(g, clockMod, now, sw, sh, panelBg, pal, accentBorder);
        }

        MultiModule srvMod = mods.get("server_address");
        if (srvMod != null && srvMod.isEnabled()) {
            String srv = (maskServer || srvMod.boolOpt("hide_ip", false))
                ? "Servidor: Oculto"
                : ("Servidor: " + (snap.serverAddress() == null || snap.serverAddress().isBlank() ? "Un jugador" : snap.serverAddress()));
            drawTag(g, srvMod, srv, sw, sh, panelBg, pal, accentBorder);
        }

        MultiModule timerMod = mods.get("session_timer");
        if (timerMod != null && timerMod.isEnabled()) {
            long sec = Math.max(0L, (System.currentTimeMillis() - SESSION_START_MS) / 1000L);
            long h = sec / 3600L;
            long m = (sec % 3600L) / 60L;
            long s = sec % 60L;
            String text = h > 0 ? String.format("Sesión: %d:%02d:%02d", h, m, s) : String.format("Sesión: %02d:%02d", m, s);
            drawTag(g, timerMod, text, sw, sh, timerMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        }

        MultiModule sprintMod = mods.get("toggle_sprint");
        if (sprintMod != null && sprintMod.isEnabled() && sprintMod.boolOpt("show_hud", true)) {
            String label = snap.sprinting() ? "[Sprint: Activo]" : "[Sprint: Listo]";
            drawTag(g, sprintMod, label, sw, sh, panelBg, pal, accentBorder);
        }

        MultiModule wmMod = mods.get("performance_hud");
        if (wmMod != null && wmMod.isEnabled()) {
            String label = wmMod.boolOpt("show_version", true)
                ? ("FabiClient " + snap.mcVersion())
                : "FabiClient";
            drawTag(g, wmMod, label, sw, sh, panelBg, pal, accentBorder);
        }

        MultiModule ksMod = mods.get("keystrokes");
        if (ksMod != null && ksMod.isEnabled()) {
            renderKeystrokes(g, ksMod, cps, snap, sw, sh, panelBg, pal);
        }

        MultiModule memMod = mods.get("memory_hud");
        if (memMod != null && memMod.isEnabled()) {
            Runtime rt = Runtime.getRuntime();
            long usedMb = Math.max(0L, (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L));
            long maxMb = Math.max(1L, rt.maxMemory() / (1024L * 1024L));
            int pct = (int) Math.min(100L, Math.round(usedMb * 100.0 / maxMb));
            String text = memMod.boolOpt("show_percent", true)
                ? ("RAM: " + pct + "% (" + usedMb + " MB)")
                : ("RAM: " + usedMb + "/" + maxMb + " MB");
            drawTag(g, memMod, text, sw, sh, memMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        }

        MultiModule speedMod = mods.get("speed_hud");
        if (speedMod != null && speedMod.isEnabled() && snap.inWorld()) {
            double bps = updateBps(snap.playerX(), snap.playerY(), snap.playerZ());
            String text = String.format("Velocidad: %.2f BPS", bps);
            drawTag(g, speedMod, text, sw, sh, speedMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        } else if (!snap.inWorld()) {
            lastSpeedNs = -1L;
            smoothBps = 0.0;
        }

        MultiModule portalMod = mods.get("portal_coords");
        if (portalMod != null && portalMod.isEnabled() && snap.inWorld() && !maskCoords) {
            String dim = snap.dimension() == null ? "" : snap.dimension().toLowerCase();
            if (!dim.contains("end")) {
                boolean inNether = dim.contains("nether");
                long px = Math.round(inNether ? snap.playerX() * 8.0 : snap.playerX() / 8.0);
                long pz = Math.round(inNether ? snap.playerZ() * 8.0 : snap.playerZ() / 8.0);
                String text = (inNether ? "Overworld: " : "Nether: ") + px + ", " + pz;
                drawTag(g, portalMod, text, sw, sh, portalMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
            }
        }

        MultiModule crossMod = mods.get("custom_crosshair");
        if (crossMod != null && crossMod.isEnabled()) {
            renderCrosshair(g, crossMod, sw, sh, pal);
        }

        // Actualizar métricas reales de frame y distancia
        long nowNs = System.nanoTime();
        if (lastFrameNs > 0L) {
            double rawMs = (nowNs - lastFrameNs) / 1_000_000.0;
            if (rawMs > 0.2 && rawMs < 500.0) {
                smoothFrameMs = smoothFrameMs <= 0.0 ? rawMs : (smoothFrameMs * 0.85 + rawMs * 0.15);
                if (rawMs >= peakFrameMs || nowNs - peakFrameAt > 5_000_000_000L) {
                    peakFrameMs = rawMs;
                    peakFrameAt = nowNs;
                }
            }
        }
        lastFrameNs = nowNs;

        if (snap.fps() > maxFpsSeen && snap.fps() < 10000) {
            maxFpsSeen = snap.fps();
        }
        if (snap.inWorld()) {
            if (hasPrevDist) {
                double dx = snap.playerX() - prevDistX;
                double dz = snap.playerZ() - prevDistZ;
                double step = Math.sqrt(dx * dx + dz * dz);
                if (step > 0.005 && step < 25.0) {
                    totalDistanceM += step;
                }
            }
            prevDistX = snap.playerX();
            prevDistZ = snap.playerZ();
            hasPrevDist = true;
        } else {
            hasPrevDist = false;
        }

        MultiModule mbMod = mods.get("mouse_buttons");
        if (mbMod != null && mbMod.isEnabled()) {
            renderMouseButtons(g, mbMod, cps, snap, sw, sh, panelBg, pal);
        }

        MultiModule chunkMod = mods.get("chunk_coords");
        if (chunkMod != null && chunkMod.isEnabled() && snap.inWorld() && !maskCoords) {
            int bx = (int) Math.floor(snap.playerX());
            int by = (int) Math.floor(snap.playerY());
            int bz = (int) Math.floor(snap.playerZ());
            int cx = bx >> 4;
            int cy = by >> 4;
            int cz = bz >> 4;
            String text = "Chunk: " + cx + ", " + cy + ", " + cz;
            if (chunkMod.boolOpt("show_local", true)) {
                text += " [" + (bx & 15) + " " + (by & 15) + " " + (bz & 15) + "]";
            }
            drawTag(g, chunkMod, text, sw, sh, chunkMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        }

        MultiModule ftMod = mods.get("frametime_hud");
        if (ftMod != null && ftMod.isEnabled()) {
            String text = String.format("Frame: %.1f ms", smoothFrameMs);
            if (ftMod.boolOpt("show_peak", false)) {
                text += String.format(" (max %.1f)", peakFrameMs);
            }
            drawTag(g, ftMod, text, sw, sh, ftMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        }

        MultiModule statsMod = mods.get("session_stats");
        if (statsMod != null && statsMod.isEnabled()) {
            StringBuilder sb = new StringBuilder();
            if (statsMod.boolOpt("show_distance", true)) {
                if (totalDistanceM >= 1000.0) {
                    sb.append(String.format("%.2f km", totalDistanceM / 1000.0));
                } else {
                    sb.append(Math.round(totalDistanceM)).append(" m");
                }
            }
            if (statsMod.boolOpt("show_clicks", true) && cps != null) {
                if (sb.length() > 0) sb.append(" | ");
                sb.append(cps.totalLeft() + cps.totalRight()).append(" clics");
            }
            if (sb.length() == 0) {
                sb.append("Max ").append(maxFpsSeen).append(" FPS");
            }
            drawTag(g, statsMod, "Sesión: " + sb, sw, sh, statsMod.boolOpt("background", true) ? panelBg : 0, pal, accentBorder);
        }

        MultiModule wpMod = mods.get("waypoints");
        if (wpMod != null && wpMod.isEnabled() && wpMod.boolOpt("show_hud_list", true) && snap.inWorld() && waypoints != null) {
            renderWaypointsHud(g, wpMod, waypoints, snap, sw, sh, panelBg, pal, accentBorder);
        }
    }

    private static void renderMouseButtons(
            GuiBridge g,
            MultiModule mod,
            CpsTracker cps,
            HudSnapshot snap,
            int sw,
            int sh,
            int panelBg,
            ThemeManager.Palette pal) {
        int bx = Math.round(mod.state().x * sw);
        int by = Math.round(mod.state().y * sh);
        int w = 34;
        int h = 15;
        int gap = 2;
        int totalW = w * 2 + gap;
        if (bx + totalW > sw - 4) bx = Math.max(4, sw - totalW - 4);
        boolean showCps = mod.boolOpt("show_cps", true) && cps != null;
        String lTxt = showCps ? ("L " + cps.leftCps()) : "LMB";
        String rTxt = showCps ? ("R " + cps.rightCps()) : "RMB";
        drawKeyBox(g, bx, by, w, h, lTxt, snap.leftDown(), panelBg, pal);
        drawKeyBox(g, bx + w + gap, by, w, h, rTxt, snap.rightDown(), panelBg, pal);
    }

    private static double updateBps(double x, double y, double z) {
        long now = System.nanoTime();
        if (lastSpeedNs < 0L) {
            lastSpeedNs = now;
            lastX = x;
            lastY = y;
            lastZ = z;
            return 0.0;
        }
        double dt = (now - lastSpeedNs) / 1_000_000_000.0;
        if (dt >= 0.05) {
            double dx = x - lastX;
            double dz = z - lastZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            double instant = dist > 20.0 ? 0.0 : dist / dt;
            smoothBps = smoothBps * 0.65 + instant * 0.35;
            if (smoothBps < 0.01) smoothBps = 0.0;
            lastSpeedNs = now;
            lastX = x;
            lastY = y;
            lastZ = z;
        }
        return smoothBps;
    }

    private static void renderCrosshair(GuiBridge g, MultiModule mod, int sw, int sh, ThemeManager.Palette pal) {
        int cx = sw / 2;
        int cy = sh / 2;
        String style = mod.strOpt("style", "CRUZ");
        int size = Math.max(2, Math.min(10, mod.intOpt("size", 4)));
        int gap = Math.max(0, Math.min(6, mod.intOpt("gap", 2)));
        int col = mod.boolOpt("accent_color", true) ? pal.accent() : 0xFFFFFFFF;
        if ("PUNTO".equals(style) || "CRUZ+PUNTO".equals(style)) {
            g.fillRect(cx - 1, cy - 1, cx + 1, cy + 1, col);
        }
        if ("CRUZ".equals(style) || "CRUZ+PUNTO".equals(style)) {
            g.fillRect(cx - gap - size, cy, cx - gap, cy + 1, col);
            g.fillRect(cx + gap + 1, cy, cx + gap + 1 + size, cy + 1, col);
            g.fillRect(cx, cy - gap - size, cx + 1, cy - gap, col);
            g.fillRect(cx, cy + gap + 1, cx + 1, cy + gap + 1 + size, col);
        }
    }

    private static void drawTag(
            GuiBridge g,
            MultiModule mod,
            String text,
            int sw,
            int sh,
            int bg,
            ThemeManager.Palette pal,
            boolean accentBorder) {
        int x = Math.round(mod.state().x * sw);
        int y = Math.round(mod.state().y * sh);
        int w = g.textWidth(text) + 12;
        int h = 15;
        if (x + w > sw - 4) x = Math.max(4, sw - w - 4);
        if (y + h > sh - 4) y = Math.max(4, sh - h - 4);
        if (bg != 0) {
            g.fillRect(x, y, x + w, y + h, bg);
            if (accentBorder) {
                g.fillRect(x, y, x + 2, y + h, pal.accent());
            }
        }
        g.drawText(text, x + 6, y + 4, pal.text(), true);
    }

    private static void renderKeystrokes(
            GuiBridge g,
            MultiModule mod,
            CpsTracker cps,
            HudSnapshot snap,
            int sw,
            int sh,
            int panelBg,
            ThemeManager.Palette pal) {
        int bx = Math.round(mod.state().x * sw);
        int by = Math.round(mod.state().y * sh);
        int keySize = 18;
        int gap = 2;
        int totalW = keySize * 3 + gap * 2;
        if (bx + totalW > sw - 4) bx = Math.max(4, sw - totalW - 4);

        drawKeyBox(g, bx + keySize + gap, by, keySize, keySize, "W", snap.keyW(), panelBg, pal);
        drawKeyBox(g, bx, by + keySize + gap, keySize, keySize, "A", snap.keyA(), panelBg, pal);
        drawKeyBox(g, bx + keySize + gap, by + keySize + gap, keySize, keySize, "S", snap.keyS(), panelBg, pal);
        drawKeyBox(g, bx + (keySize + gap) * 2, by + keySize + gap, keySize, keySize, "D", snap.keyD(), panelBg, pal);

        int curY = by + (keySize + gap) * 2;
        if (mod.boolOpt("show_clicks", true)) {
            int clickW = (totalW - gap) / 2;
            String lLabel = cps != null ? ("L " + cps.leftCps()) : "LMB";
            String rLabel = cps != null ? ("R " + cps.rightCps()) : "RMB";
            drawKeyBox(g, bx, curY, clickW, 14, lLabel, snap.leftDown(), panelBg, pal);
            drawKeyBox(g, bx + clickW + gap, curY, totalW - clickW - gap, 14, rLabel, snap.rightDown(), panelBg, pal);
            curY += 16;
        }
        if (mod.boolOpt("show_space", true)) {
            drawKeyBox(g, bx, curY, totalW, 11, "---", snap.keyJump(), panelBg, pal);
        }
    }

    private static void drawKeyBox(
            GuiBridge g,
            int x,
            int y,
            int w,
            int h,
            String label,
            boolean active,
            int panelBg,
            ThemeManager.Palette pal) {
        int bg = active ? pal.accent() : panelBg;
        int fg = active ? pal.onAccent() : pal.text();
        g.fillRect(x, y, x + w, y + h, bg);
        int tw = g.textWidth(label);
        g.drawText(label, x + Math.max(2, (w - tw) / 2), y + Math.max(1, (h - 8) / 2), fg, !active);
    }

    private static void renderWaypointsHud(
            GuiBridge g,
            MultiModule mod,
            MultiWaypoints waypoints,
            HudSnapshot snap,
            int sw,
            int sh,
            int panelBg,
            ThemeManager.Palette pal,
            boolean accentBorder) {
        List<Waypoint> list = waypoints.matching(snap.worldScope(), snap.dimension());
        if (list.isEmpty()) return;
        list.sort(Comparator.comparingDouble(w -> w.distanceTo(snap.playerX(), snap.playerY(), snap.playerZ())));
        int maxShown = Math.max(1, Math.min(8, mod.intOpt("max_shown", 3)));
        int count = Math.min(maxShown, list.size());

        int x = Math.round(mod.state().x * sw);
        int y = Math.round(mod.state().y * sh);
        int w = 138;
        if (x + w > sw - 4) x = Math.max(4, sw - w - 4);
        int h = 14 + count * 12;
        if (y + h > sh - 4) y = Math.max(4, sh - h - 4);

        g.fillRect(x, y, x + w, y + h, panelBg);
        if (accentBorder) g.fillRect(x, y, x + 2, y + h, pal.accent());
        g.drawText("Waypoints", x + 6, y + 3, pal.accent(), true);

        for (int i = 0; i < count; i++) {
            Waypoint wp = list.get(i);
            int dist = (int) Math.round(wp.distanceTo(snap.playerX(), snap.playerY(), snap.playerZ()));
            String line = trimTo(g, wp.name, 88) + " " + dist + "m";
            int ry = y + 14 + i * 12;
            g.fillRect(x + 6, ry + 2, x + 10, ry + 6, wp.color | 0xFF000000);
            g.drawText(line, x + 14, ry, pal.text(), true);
        }
    }

    private static String trimTo(GuiBridge g, String text, int maxPx) {
        if (text == null) return "";
        if (g.textWidth(text) <= maxPx) return text;
        String t = text;
        while (t.length() > 1 && g.textWidth(t + "...") > maxPx) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "...";
    }

    private static float wrapYaw(float yaw) {
        float y = yaw % 360f;
        if (y >= 180f) y -= 360f;
        if (y < -180f) y += 360f;
        return y;
    }

    private static String cardinalShort(float yaw) {
        float y = wrapYaw(yaw);
        if (y >= -45f && y < 45f) return "S";
        if (y >= 45f && y < 135f) return "O";
        if (y >= -135f && y < -45f) return "E";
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

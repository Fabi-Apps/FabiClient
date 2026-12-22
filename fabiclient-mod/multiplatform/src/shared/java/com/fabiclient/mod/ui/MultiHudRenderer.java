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
    private static final long SESSION_START_MS = System.currentTimeMillis();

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
            String now = LocalTime.now().format(clockMod.boolOpt("seconds", false) ? FMT_LONG : FMT_SHORT);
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

        MultiModule wpMod = mods.get("waypoints");
        if (wpMod != null && wpMod.isEnabled() && wpMod.boolOpt("show_hud_list", true) && snap.inWorld() && waypoints != null) {
            renderWaypointsHud(g, wpMod, waypoints, snap, sw, sh, panelBg, pal, accentBorder);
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

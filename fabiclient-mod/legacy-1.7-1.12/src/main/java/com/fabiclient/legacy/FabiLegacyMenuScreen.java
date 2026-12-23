package com.fabiclient.legacy;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.Entity;
import org.lwjgl.input.Keyboard;

/**
 * Menú Right-Shift interactivo para FabiClient Legacy (1.7.10, 1.8.9 y 1.12.2).
 */
public final class FabiLegacyMenuScreen extends Screen {
    private static final int[] ACCENTS = {
        0x5EC46D, 0x3FA9F5, 0x8B5CF6, 0xFF3E85, 0xFF7A45, 0xFFC53D
    };

    private static final class Zone {
        final int x, y, w, h;
        final Runnable action;

        Zone(int x, int y, int w, int h, Runnable action) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.action = action;
        }

        boolean contains(int mx, int my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final List<Zone> zones = new ArrayList<Zone>();
    private String statusMessage = "";
    private long statusUntil = 0L;

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        zones.clear();
        final MinecraftClient mc = MinecraftClient.getInstance();
        final FabiLegacyConfig cfg = FabiLegacyMod.config();
        int accent = 0xFF000000 | (cfg != null ? cfg.accentRgb() : 0x5EC46D);

        fill(0, 0, width, height, 0x88080A0E);

        int pw = Math.min(440, Math.max(280, width - 32));
        int ph = Math.min(280, Math.max(200, height - 32));
        int px = (width - pw) / 2;
        int py = (height - ph) / 2;

        fill(px, py, px + pw, py + ph, 0xE6111419);
        fill(px, py, px + pw, py + 2, accent);
        fill(px, py + ph - 1, px + pw, py + ph, 0x4DFFFFFF);

        drawWithShadow(textRenderer, "FabiClient Legacy v" + FabiLegacyMod.VERSION, px + 12, py + 10, 0xFFF1F4F8);

        // Botón +Waypoint
        int wpW = 78;
        int wpX = px + pw - wpW - 12;
        boolean wpHover = mouseX >= wpX && mouseX < wpX + wpW && mouseY >= py + 7 && mouseY < py + 22;
        fill(wpX, py + 7, wpX + wpW, py + 22, wpHover ? 0xFF7AD687 : accent);
        drawWithShadow(textRenderer, "+ Waypoint", wpX + 8, py + 11, 0xFF0E1318);
        zones.add(new Zone(wpX, py + 7, wpW, 15, new Runnable() {
            @Override
            public void run() {
                Entity player = LegacyBridge.player(mc);
                if (player == null) {
                    notifyMsg("Entra a un mundo para guardar un waypoint.");
                    return;
                }
                String worldKey = FabiLegacyClientInit.currentWorldKey(mc);
                int idx = FabiLegacyMod.waypoints().list(worldKey, player.dimension).size() + 1;
                String wpId = "wp_" + System.currentTimeMillis();
                int col = ACCENTS[idx % ACCENTS.length];
                FabiLegacyMod.waypoints().add(new FabiLegacyWaypoints.Waypoint(
                    wpId, "Punto #" + idx, worldKey, player.dimension, player.x, player.y, player.z, col, true
                ));
                notifyMsg("Waypoint guardado en " + Math.round(player.x) + ", " + Math.round(player.y) + ", " + Math.round(player.z));
            }
        }));

        // Paleta de acento
        int swX = px + 12;
        int swY = py + 28;
        drawWithShadow(textRenderer, "Color:", swX, swY + 2, 0xFF949DAD);
        for (int i = 0; i < ACCENTS.length; i++) {
            final int col = ACCENTS[i];
            int bx = swX + 38 + i * 16;
            if (cfg != null && cfg.accentRgb() == col) {
                fill(bx - 1, swY - 1, bx + 13, swY + 13, 0xFFFFFFFF);
            }
            fill(bx, swY, bx + 12, swY + 12, 0xFF000000 | col);
            zones.add(new Zone(bx, swY, 12, 12, new Runnable() {
                @Override
                public void run() {
                    if (cfg != null) {
                        cfg.setAccentRgb(col);
                    }
                }
            }));
        }

        // Rejilla de módulos esenciales
        List<String> ids = FabiLegacyMod.ESSENTIAL_MODULES;
        int cols = pw >= 360 ? 3 : 2;
        int gap = 6;
        int cardW = (pw - 24 - gap * (cols - 1)) / cols;
        int cardH = 20;
        int startY = py + 48;

        for (int i = 0; i < ids.size(); i++) {
            final String id = ids.get(i);
            int col = i % cols;
            int row = i / cols;
            int cx = px + 12 + col * (cardW + gap);
            int cy = startY + row * (cardH + 4);
            if (cy + cardH > py + ph - 20) break;

            final boolean on = FabiLegacyMod.isModuleEnabled(id);
            boolean hover = mouseX >= cx && mouseX < cx + cardW && mouseY >= cy && mouseY < cy + cardH;
            fill(cx, cy, cx + cardW, cy + cardH, hover ? 0xE6262C37 : 0xD91E232C);
            fill(cx, cy, cx + 2, cy + cardH, on ? accent : 0xFF2D333E);

            drawWithShadow(textRenderer, prettyName(id), cx + 6, cy + 6, 0xFFF1F4F8);

            String pill = on ? "ON" : "OFF";
            int pillW = 24;
            int pillX = cx + cardW - pillW - 5;
            fill(pillX, cy + 3, pillX + pillW, cy + 17, on ? accent : 0xFF2D333E);
            drawWithShadow(textRenderer, pill, pillX + (on ? 6 : 4), cy + 6, on ? 0xFF0E1318 : 0xFF949DAD);

            zones.add(new Zone(cx, cy, cardW, cardH, new Runnable() {
                @Override
                public void run() {
                    FabiLegacyMod.setModuleEnabled(id, !on);
                }
            }));
        }

        int footY = py + ph - 16;
        if (System.currentTimeMillis() < statusUntil && !statusMessage.isEmpty()) {
            drawWithShadow(textRenderer, statusMessage, px + 12, footY, accent);
        } else {
            drawWithShadow(textRenderer, "Clic para activar/desactivar | ESC para cerrar", px + 12, footY, 0xFF949DAD);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        for (int i = zones.size() - 1; i >= 0; i--) {
            Zone z = zones.get(i);
            if (z.contains(mouseX, mouseY)) {
                z.action.run();
                return;
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void keyPressed(char character, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            MinecraftClient.getInstance().setScreen(null);
            return;
        }
        super.keyPressed(character, keyCode);
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    private void notifyMsg(String msg) {
        this.statusMessage = msg;
        this.statusUntil = System.currentTimeMillis() + 3000L;
    }

    private static String prettyName(String id) {
        if ("fps".equals(id)) return "FPS";
        if ("cps".equals(id)) return "CPS";
        if ("ping".equals(id)) return "Ping";
        if ("coordinates".equals(id)) return "Coords";
        if ("direction".equals(id)) return "Dirección";
        if ("portal_coords".equals(id)) return "Portal";
        if ("keystrokes".equals(id)) return "Keystrokes";
        if ("memory_hud".equals(id)) return "RAM";
        if ("speed_hud".equals(id)) return "Velocidad";
        if ("clock".equals(id)) return "Reloj IRL";
        if ("session_timer".equals(id)) return "Sesión";
        if ("server_address".equals(id)) return "Servidor";
        if ("toggle_sprint".equals(id)) return "Sprint";
        if ("zoom".equals(id)) return "Zoom (C)";
        if ("waypoints".equals(id)) return "Waypoints";
        if ("fullbright".equals(id)) return "Fullbright";
        if ("custom_crosshair".equals(id)) return "Mira";
        if ("mouse_buttons".equals(id)) return "Ratón";
        if ("chunk_coords".equals(id)) return "Chunk";
        if ("frametime_hud".equals(id)) return "Frametime";
        if ("session_stats".equals(id)) return "Stats";
        if ("streamer_mode".equals(id)) return "Streamer";
        return id;
    }
}

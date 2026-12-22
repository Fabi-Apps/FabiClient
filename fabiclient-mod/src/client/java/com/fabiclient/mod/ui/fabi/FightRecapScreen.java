package com.fabiclient.mod.ui.fabi;

import com.fabiclient.mod.combat.FightRecapTracker;
import com.fabiclient.mod.combat.FightRecapTracker.Fight;
import com.fabiclient.mod.combat.FightRecapTracker.HitEvent;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Fight Recap screen displaying real recorded PvP fights: opponent list on the left,
 * outcome, hits, best combo, avg/max reach, damage dealt/taken, and hit timeline on the right.
 */
public final class FightRecapScreen extends Screen {

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private static final int WIN_W = 540;
    private static final int WIN_H = 360;

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private int selectedIdx = 0;
    private int scroll = 0;
    private int maxScroll = 0;

    public FightRecapScreen(Screen parent) {
        super(Component.literal("Fight Recap"));
        this.parent = parent;
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        super.render(gfx, mouseX, mouseY, delta);
        hits.clear();

        List<Fight> fights = FightRecapTracker.history();
        if (fights.isEmpty()) selectedIdx = -1;
        else if (selectedIdx < 0 || selectedIdx >= fights.size()) selectedIdx = 0;

        int wx = (this.width - WIN_W) / 2;
        int wy = (this.height - WIN_H) / 2;
        int accent = MenuKit.accent();

        gfx.fill(0, 0, this.width, this.height, 0x66000000);
        FabiDraw.shadow(gfx, wx, wy, WIN_W, WIN_H, FabiStyle.RADIUS_WINDOW, 18, 6, 0x80000000);
        FabiDraw.fillRounded(gfx, wx, wy, WIN_W, WIN_H, FabiStyle.RADIUS_WINDOW, FabiStyle.window());
        FabiDraw.strokeRounded(gfx, wx, wy, WIN_W, WIN_H, FabiStyle.RADIUS_WINDOW, 1f, FabiStyle.border());

        int pad = 16;
        MenuKit.icon(gfx, "fight_recap", wx + pad, wy + 15, 14, accent);
        MenuKit.text(gfx, this.font, MenuKit.uiBold("Fight Recap"), wx + pad + 20, wy + 15, MenuKit.TEXT);
        MenuKit.text(gfx, this.font, MenuKit.small("Historial real de tus combates PvP"), wx + pad + 20, wy + 27, MenuKit.TEXT_2);

        // Botón clips + cerrar
        int clipsW = 78;
        int clipsX = wx + WIN_W - pad - 28 - clipsW;
        boolean clHov = MenuKit.inside(mouseX, mouseY, clipsX, wy + 14, clipsW, 20);
        FabiDraw.fillRounded(gfx, clipsX, wy + 14, clipsW, 20, 6, clHov ? accent : 0x18FFFFFF);
        MenuKit.text(gfx, this.font, MenuKit.small("Ver clips"), clipsX + 18, wy + 20, clHov ? MenuKit.onAccent() : MenuKit.TEXT);
        hits.add(new Hit(clipsX, wy + 14, clipsW, 20, () -> this.minecraft.setScreen(new MediaScreen(this))));

        int closeX = wx + WIN_W - pad - 22;
        boolean cHov = MenuKit.inside(mouseX, mouseY, closeX, wy + 14, 22, 22);
        FabiDraw.fillRounded(gfx, closeX, wy + 14, 22, 22, 6, cHov ? 0x28FFFFFF : 0x12FFFFFF);
        MenuKit.icon(gfx, "close", closeX + 6, wy + 20, 10, MenuKit.TEXT);
        hits.add(new Hit(closeX, wy + 14, 22, 22, this::onClose));

        gfx.fill(wx + pad, wy + 44, wx + WIN_W - pad, wy + 45, 0x18FFFFFF);

        int listX = wx + pad;
        int listY = wy + 54;
        int listW = 175;
        int listH = WIN_H - 72;
        int rowH = 38;
        int gap = 5;
        maxScroll = Math.max(0, fights.size() * (rowH + gap) - listH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        if (fights.isEmpty()) {
            MenuKit.text(gfx, this.font, MenuKit.small("Aún no has combatido."), listX + 6, listY + 14, MenuKit.TEXT_2);
        } else {
            gfx.enableScissor(listX, listY, listX + listW, listY + listH);
            int ry = listY - scroll;
            for (int i = 0; i < fights.size(); i++) {
                Fight f = fights.get(i);
                boolean sel = i == selectedIdx;
                boolean hov = MenuKit.inside(mouseX, mouseY, listX, ry, listW, rowH);
                FabiDraw.fillRounded(gfx, listX, ry, listW, rowH, 7, sel ? 0x26FFFFFF : (hov ? 0x1AFFFFFF : 0x10FFFFFF));
                FabiDraw.strokeRounded(gfx, listX, ry, listW, rowH, 7, sel ? 1.2f : 1f, sel ? accent : 0x16FFFFFF);
                MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.uiBold(f.opponent), listW - 16), listX + 8, ry + 8, MenuKit.TEXT);
                int resCol = "Victoria".equals(f.result) ? 0xFF5EC46D : ("Derrota".equals(f.result) ? 0xFFFF5E6C : MenuKit.TEXT_2);
                MenuKit.text(gfx, this.font, MenuKit.small(f.result + " · " + (f.durationMs() / 1000) + "s"), listX + 8, ry + 21, resCol);
                int idx = i;
                if (MenuKit.inside(mouseX, mouseY, listX, listY, listW, listH)) {
                    hits.add(new Hit(listX, ry, listW, rowH, () -> selectedIdx = idx));
                }
                ry += rowH + gap;
            }
            gfx.disableScissor();
        }

        // Panel derecho: estadísticas y línea de tiempo real
        int detX = listX + listW + 14;
        int detW = wx + WIN_W - pad - detX;
        int detY = listY;
        int detH = listH;
        FabiDraw.fillRounded(gfx, detX, detY, detW, detH, 9, 0x12FFFFFF);
        FabiDraw.strokeRounded(gfx, detX, detY, detW, detH, 9, 1f, 0x18FFFFFF);

        if (selectedIdx < 0 || selectedIdx >= fights.size()) {
            MenuKit.text(gfx, this.font, MenuKit.small("Cuando pelees contra otro jugador aparecerá aquí."),
                detX + 16, detY + detH / 2 - 4, MenuKit.TEXT_2);
            return;
        }

        Fight f = fights.get(selectedIdx);
        MenuKit.text(gfx, this.font, MenuKit.uiBold("vs. " + f.opponent), detX + 14, detY + 14, MenuKit.TEXT);
        int resCol = "Victoria".equals(f.result) ? 0xFF5EC46D : ("Derrota".equals(f.result) ? 0xFFFF5E6C : accent);
        MenuKit.text(gfx, this.font, MenuKit.mono(f.result.toUpperCase()), detX + detW - 84, detY + 15, resCol);

        int colW = (detW - 36) / 2;
        drawStatCard(gfx, detX + 14, detY + 38, colW, "Golpes dados / recibidos", f.hitsLanded + " / " + f.hitsTaken);
        drawStatCard(gfx, detX + 22 + colW, detY + 38, colW, "Mejor combo", String.valueOf(f.bestCombo));
        drawStatCard(gfx, detX + 14, detY + 84, colW, "Alcance medio / máx.",
            String.format("%.2f / %.2f m", f.avgReach(), f.maxReach));
        drawStatCard(gfx, detX + 22 + colW, detY + 84, colW, "Daño dado / recibido",
            String.format("%.1f / %.1f HP", f.damageDealt, f.damageTaken));

        // Línea de tiempo real de impactos
        int tlX = detX + 14;
        int tlY = detY + 146;
        int tlW = detW - 28;
        int tlH = 88;
        MenuKit.text(gfx, this.font, MenuKit.small("Línea de tiempo (verde = golpe dado, rojo = recibido)"), tlX, tlY - 12, MenuKit.TEXT_2);
        FabiDraw.fillRounded(gfx, tlX, tlY, tlW, tlH, 7, 0x18FFFFFF);
        long dur = Math.max(1000L, f.durationMs());
        int midY = tlY + tlH / 2;
        gfx.fill(tlX + 6, midY, tlX + tlW - 6, midY + 1, 0x28FFFFFF);
        for (HitEvent ev : f.timeline) {
            float t = Math.max(0f, Math.min(1f, ev.offsetMs() / (float) dur));
            int ex = tlX + 8 + Math.round(t * (tlW - 16));
            int ey = ev.outgoing() ? midY - 18 : midY + 4;
            gfx.fill(ex - 1, ey, ex + 2, ey + 14, ev.outgoing() ? 0xFF5EC46D : 0xFFFF5E6C);
        }

        MenuKit.text(gfx, this.font, MenuKit.small("Duración: " + (f.durationMs() / 1000) + " s  ·  Eventos registrados: " + f.timeline.size()),
            tlX, tlY + tlH + 12, MenuKit.TEXT_2);
    }

    private void drawStatCard(GuiGraphics gfx, int x, int y, int w, String label, String value) {
        FabiDraw.fillRounded(gfx, x, y, w, 38, 7, 0x16FFFFFF);
        MenuKit.text(gfx, this.font, MenuKit.small(label), x + 8, y + 8, MenuKit.TEXT_2);
        MenuKit.text(gfx, this.font, MenuKit.uiBold(value), x + 8, y + 21, MenuKit.TEXT);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.contains(event.x(), event.y())) {
                h.action().run();
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (sy * 24)));
        return true;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

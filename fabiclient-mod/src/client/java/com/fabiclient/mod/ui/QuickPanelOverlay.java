package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class QuickPanelOverlay extends Screen {
    private final int triggerKey;
    private int selectedSlot = -1;

    public QuickPanelOverlay(int triggerKey) {
        super(Component.literal("Panel Rápido"));
        this.triggerKey = triggerKey;
    }

    @Override
    protected void init() {
        // Centrar cursor ligeramente para evitar selección accidental al abrir
    }

    @Override
    public void tick() {
        if (triggerKey > 0 && !InputConstants.isKeyDown(minecraft.getWindow(), triggerKey)) {
            if (selectedSlot >= 0) {
                toggleSlot(selectedSlot);
            }
            minecraft.setScreen(null);
        }
    }

    @Override
    public void renderBackground(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        // Sin blur para mantener visible la partida
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        ThemeManager.Palette p = ThemeManager.current(FabiClientMod.config());
        List<FabiModule> items = FabiClientMod.modules().quickPanelItems();
        int cx = width / 2;
        int cy = height / 2;
        int radius = 92;

        double dx = mouseX - cx;
        double dy = mouseY - cy;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist > 22.0) {
            double angle = Math.toDegrees(Math.atan2(dx, -dy));
            if (angle < 0) angle += 360.0;
            selectedSlot = (int) Math.floor((angle + 30.0) / 60.0) % 6;
        } else {
            selectedSlot = -1;
        }

        // Fondo circular central
        UiGfx.panel(gfx, cx - 44, cy - 18, 88, 36, p.windowBg(), p.border(), p.pixel());
        UiGfx.renderScaledCentered(gfx, font, "PANEL RÁPIDO", cx, cy - 11, 0.85f, p.accent());
        UiGfx.renderScaledCentered(gfx, font, selectedSlot >= 0 && selectedSlot < items.size()
            ? UiGfx.fitText(font, items.get(selectedSlot).fallbackTitle(), 78) : "Elige un módulo", cx, cy + 2, 0.8f, p.muted());

        for (int i = 0; i < 6; i++) {
            double rad = Math.toRadians(i * 60.0);
            int sx = cx + (int) Math.round(Math.sin(rad) * radius);
            int sy = cy - (int) Math.round(Math.cos(rad) * radius);
            int bw = 92;
            int bh = 30;
            int bx = sx - bw / 2;
            int by = sy - bh / 2;

            boolean sel = i == selectedSlot;
            if (i < items.size()) {
                FabiModule m = items.get(i);
                boolean on = m.isEnabled();
                int fill = sel ? (on ? p.accent() : p.cardHover()) : (on ? p.accentLo() : p.panelBg());
                int border = sel ? p.accentHi() : (on ? p.accent() : p.border());
                int fg = (sel && on) ? p.onAccent() : p.text();
                UiGfx.panel(gfx, bx, by, bw, bh, fill, border, p.pixel());
                String title = UiGfx.fitText(font, m.fallbackTitle(), bw - 10);
                gfx.drawString(font, title, bx + (bw - font.width(title)) / 2, by + 6, fg, false);
                String st = on ? "ACTIVO" : "APAGADO";
                gfx.drawString(font, st, bx + (bw - font.width(st)) / 2, by + 17, (sel && on) ? p.onAccent() : (on ? p.accent() : p.muted()), false);
            } else {
                UiGfx.panel(gfx, bx, by, bw, bh, p.panelBg(), p.border(), p.pixel());
                gfx.drawString(font, "—", sx - 3, sy - 4, p.muted(), false);
            }
        }
    }

    private void toggleSlot(int slot) {
        List<FabiModule> items = FabiClientMod.modules().quickPanelItems();
        if (slot < 0 || slot >= items.size()) return;
        FabiModule mod = items.get(slot);
        boolean next = mod.toggle();
        FabiClientMod.saveConfig();
        UiAudio.toggle(next);
        ToastOverlay.push(mod.fallbackTitle(), next ? "Módulo activado" : "Módulo desactivado",
            next ? FabiClientMod.config().accentColor() : 0xFF949DAD);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        if (evt.button() == 0 && selectedSlot >= 0) {
            toggleSlot(selectedSlot);
            minecraft.setScreen(null);
            return true;
        }
        return super.mouseClicked(evt, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent evt) {
        if (evt.key() == 256) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(evt);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

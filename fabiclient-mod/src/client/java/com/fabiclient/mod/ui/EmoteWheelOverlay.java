package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.cosmetics.EmoteManager;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class EmoteWheelOverlay extends Screen {
    private final int triggerKey;
    private int selected = -1;

    public EmoteWheelOverlay(int triggerKey) {
        super(Component.literal("Rueda de Emotes"));
        this.triggerKey = triggerKey;
    }

    @Override
    public void tick() {
        if (triggerKey > 0 && !InputConstants.isKeyDown(minecraft.getWindow(), triggerKey)) {
            if (selected >= 0) {
                triggerSlot(selected);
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
        List<String> slots = FabiClientMod.config().emoteWheel();
        int cx = width / 2;
        int cy = height / 2;
        int radius = 98;

        double dx = mouseX - cx;
        double dy = mouseY - cy;
        if (Math.hypot(dx, dy) > 22.0) {
            double angle = Math.toDegrees(Math.atan2(dx, -dy));
            if (angle < 0) angle += 360.0;
            selected = (int) Math.floor((angle + 22.5) / 45.0) % 8;
        } else {
            selected = -1;
        }

        UiGfx.panel(gfx, cx - 44, cy - 16, 88, 32, p.windowBg(), p.border(), p.pixel());
        UiGfx.renderScaledCentered(gfx, font, "EMOTES", cx, cy - 10, 0.9f, p.accent());
        UiGfx.renderScaledCentered(gfx, font, "8 ranuras", cx, cy + 3, 0.8f, p.muted());

        for (int i = 0; i < 8; i++) {
            double rad = Math.toRadians(i * 45.0);
            int sx = cx + (int) Math.round(Math.sin(rad) * radius);
            int sy = cy - (int) Math.round(Math.cos(rad) * radius);
            int bw = 82;
            int bh = 24;
            int bx = sx - bw / 2;
            int by = sy - bh / 2;

            boolean sel = i == selected;
            String emoteId = i < slots.size() ? slots.get(i) : "";
            EmoteManager.EmoteDef def = emoteId.isEmpty() ? null : FabiClientMod.emotes().get(emoteId);
            String label = def != null ? def.name() : (emoteId.isEmpty() ? "Vacío" : emoteId);

            UiGfx.panel(gfx, bx, by, bw, bh, sel ? p.accent() : p.panelBg(), sel ? p.accentEdge() : p.border(), p.pixel());
            String fitted = UiGfx.fitText(font, label, bw - 8);
            gfx.drawString(font, fitted, bx + (bw - font.width(fitted)) / 2, by + 8,
                sel ? p.onAccent() : (emoteId.isEmpty() ? p.muted() : p.text()), false);
        }
    }

    private void triggerSlot(int slot) {
        List<String> slots = FabiClientMod.config().emoteWheel();
        if (slot < 0 || slot >= slots.size()) return;
        String id = slots.get(slot);
        if (id != null && !id.isBlank()) {
            FabiClientMod.emotes().trigger(id);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        if (evt.button() == 0 && selected >= 0) {
            triggerSlot(selected);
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

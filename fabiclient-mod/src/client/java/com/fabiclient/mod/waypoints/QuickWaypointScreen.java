package com.fabiclient.mod.waypoints;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.ThemeManager;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.UiAudio;
import com.fabiclient.mod.ui.UiGfx;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class QuickWaypointScreen extends Screen {
    private final Screen parent;
    private final StringBuilder name = new StringBuilder();
    private int colorIdx = 0;

    public QuickWaypointScreen() {
        this(null);
    }

    public QuickWaypointScreen(Screen parent) {
        super(Component.literal("Nuevo Marcador"));
        this.parent = parent;
        if (net.minecraft.client.Minecraft.getInstance().player != null) {
            int n = FabiClientMod.waypoints().list(
                FabiClientMod.waypoints().currentScope(net.minecraft.client.Minecraft.getInstance())
            ).size() + 1;
            name.append("Punto ").append(n);
        }
    }

    @Override
    public void renderBackground(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        // Sin blur ni oscurecimiento adicional de Minecraft
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        ThemeManager.Palette p = ThemeManager.current(FabiClientMod.config());
        gfx.fill(0, 0, width, height, 0x66000000);

        int w = 240;
        int h = 114;
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        UiGfx.panel(gfx, x, y, w, h, p.windowBg(), p.border(), p.pixel());
        gfx.drawString(font, "Crear Waypoint aquí", x + 12, y + 10, p.text(), true);

        // Caja de texto
        UiGfx.panel(gfx, x + 12, y + 28, w - 24, 20, 0xFF0E1117, p.accent(), p.pixel());
        String cursor = ((System.currentTimeMillis() / 450L) % 2 == 0) ? "_" : "";
        gfx.drawString(font, UiGfx.fitText(font, name + cursor, w - 34), x + 18, y + 34, p.text(), false);

        // Selector de 6 colores
        int cx = x + 12;
        int cy = y + 56;
        for (int i = 0; i < WaypointManager.PALETTE.length; i++) {
            int col = WaypointManager.PALETTE[i];
            int bx = cx + i * 24;
            if (i == colorIdx) UiGfx.borderRect(gfx, bx - 2, cy - 2, 20, 20, 0xFFFFFFFF);
            gfx.fill(bx, cy, bx + 16, cy + 16, col);
        }

        UiGfx.button(gfx, font, x + 12, y + 84, 102, 20, "Cancelar", UiGfx.hit(mouseX, mouseY, x + 12, y + 84, 102, 20), false, p);
        UiGfx.button(gfx, font, x + w - 114, y + 84, 102, 20, "Guardar", UiGfx.hit(mouseX, mouseY, x + w - 114, y + 84, 102, 20), true, p);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        if (evt.button() != 0) return super.mouseClicked(evt, doubleClick);
        int w = 240;
        int h = 114;
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        int cx = x + 12;
        int cy = y + 56;
        for (int i = 0; i < WaypointManager.PALETTE.length; i++) {
            if (UiGfx.hit(evt.x(), evt.y(), cx + i * 24, cy, 18, 18)) {
                colorIdx = i;
                UiAudio.click();
                return true;
            }
        }
        if (UiGfx.hit(evt.x(), evt.y(), x + 12, y + 84, 102, 20)) {
            UiAudio.close();
            minecraft.setScreen(parent);
            return true;
        }
        if (UiGfx.hit(evt.x(), evt.y(), x + w - 114, y + 84, 102, 20)) {
            saveAndClose();
            return true;
        }
        return super.mouseClicked(evt, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent evt) {
        if (evt.key() == GLFW.GLFW_KEY_ESCAPE) {
            minecraft.setScreen(parent);
            return true;
        }
        if (evt.key() == GLFW.GLFW_KEY_ENTER || evt.key() == GLFW.GLFW_KEY_KP_ENTER) {
            saveAndClose();
            return true;
        }
        if (evt.key() == GLFW.GLFW_KEY_BACKSPACE && !name.isEmpty()) {
            name.deleteCharAt(name.length() - 1);
            return true;
        }
        return super.keyPressed(evt);
    }

    @Override
    public boolean charTyped(CharacterEvent evt) {
        if (evt.isAllowedChatCharacter() && name.length() < 32) {
            name.append(evt.codepointAsString());
            return true;
        }
        return super.charTyped(evt);
    }

    private void saveAndClose() {
        Waypoint wp = FabiClientMod.waypoints().addAtPlayer(minecraft, name.toString(), WaypointManager.PALETTE[colorIdx]);
        if (wp != null) {
            UiAudio.toggle(true);
            ToastOverlay.push("Waypoint creado", wp.name, wp.color);
        }
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

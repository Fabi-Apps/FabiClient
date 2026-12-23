package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class HudEditorScreen extends Screen {
    private final Screen returnTo;
    private FabiModule dragging;
    private float dragOffsetX;
    private float dragOffsetY;
    private boolean showGrid = true;
    private boolean altDown;

    public HudEditorScreen(Screen returnTo) {
        super(Component.literal("Editor HUD · FabiClient"));
        this.returnTo = returnTo;
    }

    @Override
    public void renderBackground(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        // Sin blur ni oscurecimiento para ver el mundo claramente al mover el HUD
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        ThemeManager.Palette p = ThemeManager.current(FabiClientMod.config());
        gfx.fill(0, 0, width, height, 0x55090B10);

        if (showGrid) {
            int center = width / 2;
            int middle = height / 2;
            gfx.fill(center, 0, center + 1, height, 0x44FFFFFF);
            gfx.fill(0, middle, width, middle + 1, 0x44FFFFFF);
        }

        List<FabiModule> hudMods = FabiClientMod.modules().hudModules();
        for (FabiModule mod : hudMods) {
            if (!mod.isEnabled()) continue;
            mod.renderHud(gfx, minecraft, p, width, height, true);

            int x = Math.round(mod.normX() * width);
            int y = Math.round(mod.normY() * height);
            int w = Math.max(24, Math.round(mod.renderedWidth() * mod.scale()));
            int h = Math.max(12, Math.round(mod.renderedHeight() * mod.scale()));
            boolean hovered = UiGfx.hit(mouseX, mouseY, x - 2, y - 2, w + 4, h + 4);
            int border = (dragging == mod) ? p.accent() : (hovered ? p.accentHi() : 0x88FFFFFF);
            UiGfx.borderRect(gfx, x - 2, y - 2, w + 4, h + 4, border);
            if (hovered || dragging == mod) {
                String tag = mod.fallbackTitle() + " (" + String.format("%.1fx", mod.scale()) + ")";
                gfx.drawString(font, tag, x, Math.max(2, y - 11), p.accent(), true);
            }
        }

        // Barra inferior de herramientas del editor
        int barW = 360;
        int barH = 28;
        int bx = (width - barW) / 2;
        int by = height - barH - 12;
        UiGfx.panel(gfx, bx, by, barW, barH, p.windowBg(), p.border(), p.pixel());
        UiGfx.button(gfx, font, bx + 6, by + 4, 86, 20, showGrid ? "Guías: Sí" : "Guías: No",
            UiGfx.hit(mouseX, mouseY, bx + 6, by + 4, 86, 20), false, p);
        UiGfx.button(gfx, font, bx + 98, by + 4, 86, 20, "Módulos",
            UiGfx.hit(mouseX, mouseY, bx + 98, by + 4, 86, 20), false, p);
        UiGfx.button(gfx, font, bx + 190, by + 4, 86, 20, "Restablecer",
            UiGfx.hit(mouseX, mouseY, bx + 190, by + 4, 86, 20), false, p);
        UiGfx.button(gfx, font, bx + 282, by + 4, 72, 20, "Listo",
            UiGfx.hit(mouseX, mouseY, bx + 282, by + 4, 72, 20), true, p);

        String hint = "Arrastra para mover · Alt: sin imán · Rueda: escala · Clic derecho: opciones";
        gfx.drawString(font, hint, (width - font.width(hint)) / 2, by - 12, p.text(), true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        int mx = (int) evt.x();
        int my = (int) evt.y();
        int barW = 360;
        int bx = (width - barW) / 2;
        int by = height - 40;

        if (evt.button() == 0) {
            if (UiGfx.hit(mx, my, bx + 6, by + 4, 86, 20)) {
                showGrid = !showGrid;
                UiAudio.click();
                return true;
            }
            if (UiGfx.hit(mx, my, bx + 98, by + 4, 86, 20)) {
                FabiClientMod.saveConfig();
                UiAudio.click();
                minecraft.setScreen(new com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen());
                return true;
            }
            if (UiGfx.hit(mx, my, bx + 190, by + 4, 86, 20)) {
                for (FabiModule mod : FabiClientMod.modules().hudModules()) mod.resetPosition();
                FabiClientMod.saveConfig();
                UiAudio.toggle(true);
                return true;
            }
            if (UiGfx.hit(mx, my, bx + 282, by + 4, 72, 20)) {
                closeEditor();
                return true;
            }
        }

        FabiModule hitMod = findModuleAt(mx, my);
        if (hitMod != null) {
            if (evt.button() == 0) {
                dragging = hitMod;
                dragOffsetX = mx - hitMod.normX() * width;
                dragOffsetY = my - hitMod.normY() * height;
                return true;
            }
            if (evt.button() == 1) {
                FabiClientMod.saveConfig();
                UiAudio.click();
                minecraft.setScreen(new com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen());
                return true;
            }
        }
        return super.mouseClicked(evt, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent evt, double dx, double dy) {
        if (dragging != null && evt.button() == 0) {
            float rawX = (float) evt.x() - dragOffsetX;
            float rawY = (float) evt.y() - dragOffsetY;
            float boxW = dragging.renderedWidth() * dragging.scale();
            float boxH = dragging.renderedHeight() * dragging.scale();

            if (!altDown && showGrid) {
                if (Math.abs((rawX + boxW / 2f) - width / 2f) < 6f) {
                    rawX = width / 2f - boxW / 2f;
                }
                if (Math.abs((rawY + boxH / 2f) - height / 2f) < 6f) {
                    rawY = height / 2f - boxH / 2f;
                }
            }
            float maxX = Math.max(1f, width - boxW);
            float maxY = Math.max(1f, height - boxH);
            rawX = Math.max(0f, Math.min(maxX, rawX));
            rawY = Math.max(0f, Math.min(maxY, rawY));
            dragging.setPosition(rawX / Math.max(1f, width), rawY / Math.max(1f, height));
            return true;
        }
        return super.mouseDragged(evt, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent evt) {
        if (dragging != null) {
            dragging = null;
            FabiClientMod.saveConfig();
            return true;
        }
        return super.mouseReleased(evt);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        FabiModule hit = findModuleAt((int) mx, (int) my);
        if (hit != null && scrollY != 0) {
            hit.setScale(hit.scale() + (float) (scrollY * 0.1));
            FabiClientMod.saveConfig();
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent evt) {
        if (evt.key() == GLFW.GLFW_KEY_LEFT_ALT || evt.key() == GLFW.GLFW_KEY_RIGHT_ALT) {
            altDown = true;
        }
        if (evt.key() == GLFW.GLFW_KEY_ESCAPE) {
            closeEditor();
            return true;
        }
        return super.keyPressed(evt);
    }

    @Override
    public boolean keyReleased(KeyEvent evt) {
        if (evt.key() == GLFW.GLFW_KEY_LEFT_ALT || evt.key() == GLFW.GLFW_KEY_RIGHT_ALT) {
            altDown = false;
        }
        return super.keyReleased(evt);
    }

    private FabiModule findModuleAt(int mx, int my) {
        List<FabiModule> mods = FabiClientMod.modules().hudModules();
        for (int i = mods.size() - 1; i >= 0; i--) {
            FabiModule m = mods.get(i);
            if (!m.isEnabled()) continue;
            int x = Math.round(m.normX() * width);
            int y = Math.round(m.normY() * height);
            int w = Math.max(24, Math.round(m.renderedWidth() * m.scale()));
            int h = Math.max(12, Math.round(m.renderedHeight() * m.scale()));
            if (UiGfx.hit(mx, my, x - 3, y - 3, w + 6, h + 6)) {
                return m;
            }
        }
        return null;
    }

    private void closeEditor() {
        FabiClientMod.saveConfig();
        UiAudio.close();
        minecraft.setScreen(returnTo);
    }
}

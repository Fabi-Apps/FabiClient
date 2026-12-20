package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class FabiPauseScreen extends Screen {
    private final List<PauseBtn> buttons = new ArrayList<>();
    private long leaveGuardArmedAt = 0L;

    private record PauseBtn(int x, int y, int w, int h, String label, boolean primary, Runnable action) {}

    public FabiPauseScreen() {
        super(Component.literal("Pausa · " + FabiClientMod.BRAND_NAME));
    }

    @Override
    protected void init() {
        buttons.clear();
        var lang = FabiClientMod.lang();
        int panelW = 240;
        int bw = panelW - 24;
        int half = (bw - 6) / 2;
        int bh = 21;
        int gap = 6;
        int x = (width - bw) / 2;
        int y = Math.max(66, height / 2 - 86);

        buttons.add(new PauseBtn(x, y, bw, bh, lang.trOr("menu.returnToGame", "Volver al juego"), true,
            () -> minecraft.setScreen(null)));

        int y2 = y + bh + gap;
        buttons.add(new PauseBtn(x, y2, half, bh, "Módulos HUD", false,
            () -> minecraft.setScreen(HudMenuScreen.openTab(HudMenuScreen.Tab.MODULES))));
        buttons.add(new PauseBtn(x + half + gap, y2, bw - half - gap, bh, "Editor HUD", false,
            () -> minecraft.setScreen(new HudEditorScreen(this))));

        int y3 = y2 + bh + gap;
        buttons.add(new PauseBtn(x, y3, half, bh, "Waypoints", false,
            () -> minecraft.setScreen(HudMenuScreen.openTab(HudMenuScreen.Tab.WAYPOINTS))));
        buttons.add(new PauseBtn(x + half + gap, y3, bw - half - gap, bh, "Rewind", false,
            () -> minecraft.setScreen(HudMenuScreen.openTab(HudMenuScreen.Tab.REWIND))));

        int y4 = y3 + bh + gap;
        buttons.add(new PauseBtn(x, y4, half, bh, "Cosméticos", false,
            () -> minecraft.setScreen(HudMenuScreen.openTab(HudMenuScreen.Tab.COSMETICS))));
        buttons.add(new PauseBtn(x + half + gap, y4, bw - half - gap, bh, lang.trOr("menu.options", "Opciones"), false,
            () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));

        int y5 = y4 + bh + gap;
        if (minecraft.player != null) {
            buttons.add(new PauseBtn(x, y5, half, bh, "Progreso", false,
                () -> minecraft.setScreen(new AdvancementsScreen(minecraft.player.connection.getAdvancements(), this))));
            buttons.add(new PauseBtn(x + half + gap, y5, bw - half - gap, bh, "Estadísticas", false,
                () -> minecraft.setScreen(new StatsScreen(this, minecraft.player.getStats()))));
        }

        int y6 = y5 + bh + gap + 4;
        boolean armed = FabiClientMod.modules().isEnabled("leave_guard")
            && System.currentTimeMillis() - leaveGuardArmedAt < 3500L;
        String exitLabel = armed
            ? "¿Confirmar salida? Clic de nuevo"
            : (minecraft.isLocalServer() ? "Guardar y salir al menú" : "Desconectarse");
        buttons.add(new PauseBtn(x, y6, bw, bh, exitLabel, false, this::disconnectToMenu));

        buttons.add(new PauseBtn(10, 10, 88, 19, "Pausa clásica", false, () -> {
            FabiClientMod.config().customPauseMenu(false);
            FabiClientMod.saveConfig();
            minecraft.setScreen(new PauseScreen(true));
        }));
    }

    private void disconnectToMenu() {
        long now = System.currentTimeMillis();
        if (FabiClientMod.modules().isEnabled("leave_guard") && now - leaveGuardArmedAt > 3500L) {
            leaveGuardArmedAt = now;
            init();
            return;
        }
        boolean singleplayer = minecraft.isLocalServer();
        if (minecraft.level != null) {
            minecraft.level.disconnect(Component.literal("Saliendo al menú"));
        }
        if (singleplayer) {
            minecraft.disconnectWithSavingScreen();
        } else {
            minecraft.disconnectWithProgressScreen();
        }
        minecraft.setScreen(FabiClientMod.config().customMainMenu() ? new FabiMainMenuScreen() : new TitleScreen());
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        FabiConfig cfg = FabiClientMod.config();
        ThemeManager.Palette p = ThemeManager.current(cfg);

        if (cfg.menuBlur()) {
            renderBlurredBackground(gfx);
        }
        gfx.fill(0, 0, width, height, 0x800B0D12);
        UiGfx.drawVignette(gfx, width, height, 90);

        int panelW = 248;
        int panelH = 216;
        int px = (width - panelW) / 2;
        int py = Math.max(42, height / 2 - 110);
        UiGfx.panel(gfx, px, py, panelW, panelH, p.windowBg(), p.border(), p.pixel());
        UiGfx.renderScaledCentered(gfx, font, "FABICLIENT · PAUSA", width / 2, py + 10, 1.15f, p.text());

        for (PauseBtn btn : buttons) {
            UiGfx.button(gfx, font, btn.x, btn.y, btn.w, btn.h, btn.label,
                UiGfx.hit(mouseX, mouseY, btn.x, btn.y, btn.w, btn.h), btn.primary, p);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        if (evt.button() == 0) {
            for (PauseBtn btn : buttons) {
                if (UiGfx.hit(evt.x(), evt.y(), btn.x, btn.y, btn.w, btn.h)) {
                    UiAudio.click();
                    btn.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(evt, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent evt) {
        if (evt.key() == GLFW.GLFW_KEY_ESCAPE) {
            minecraft.setScreen(null);
            return true;
        }
        if (evt.key() == FabiClientMod.config().menuKey()) {
            UiAudio.open();
            minecraft.setScreen(HudMenuScreen.openTab(HudMenuScreen.Tab.MODULES));
            return true;
        }
        return super.keyPressed(evt);
    }
}

package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.ui.theme.MenuTheme;
import com.fabiclient.mod.ui.theme.MenuAnim;
import com.fabiclient.mod.ui.theme.MenuStyle;
import com.fabiclient.mod.ui.window.MenuShellScreen;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Menu de pausa de FabiClient con la misma estetica Velo que el menu principal.
 */
public class FabiPauseScreen extends Screen {
    private record PauseBtn(int x, int y, int w, int h, String label, boolean primary, boolean danger, Runnable action) {}

    private final List<PauseBtn> buttons = new ArrayList<>();
    private long leaveGuardArmedAt;
    private long openedAt;
    private int winX, winY, winW, winH;

    public FabiPauseScreen() {
        super(Component.literal("Pausa · " + FabiClientMod.BRAND_NAME));
    }

    @Override
    protected void init() {
        openedAt = System.nanoTime();
        rebuildLayout();
    }

    private void rebuildLayout() {
        buttons.clear();
        winW = Math.min(600, Math.max(300, width - 28));
        winH = Math.min(368, Math.max(286, height - 28));
        winX = (width - winW) / 2;
        winY = (height - winH) / 2;

        int pad = 22;
        int gap = 8;
        int bh = 27;
        int colW = (winW - pad * 2 - gap) / 2;
        int leftX = winX + pad;
        int rightX = leftX + colW + gap;
        int top = winY + 64;

        buttons.add(new PauseBtn(leftX, top, colW, bh, "Volver al juego", true, false,
                () -> minecraft.setScreen(null)));
        buttons.add(new PauseBtn(rightX, top, colW, bh, "Menú Fabi", false, false,
                () -> minecraft.setScreen(new MenuShellScreen())));

        buttons.add(new PauseBtn(leftX, top + (bh + gap), colW, bh, "Módulos HUD", false, false,
                () -> minecraft.setScreen(new com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen())));
        buttons.add(new PauseBtn(rightX, top + (bh + gap), colW, bh, "Editor HUD", false, false,
                () -> minecraft.setScreen(new HudEditorScreen(this))));

        buttons.add(new PauseBtn(leftX, top + 2 * (bh + gap), colW, bh, "Waypoints", false, false,
                () -> minecraft.setScreen(new com.fabiclient.mod.ui.fabi.WorldMapScreen(this))));
        buttons.add(new PauseBtn(rightX, top + 2 * (bh + gap), colW, bh, "Rewind", false, false,
                () -> minecraft.setScreen(new com.fabiclient.mod.ui.fabi.MediaScreen(this))));

        buttons.add(new PauseBtn(leftX, top + 3 * (bh + gap), colW, bh, "Cosméticos", false, false,
                () -> minecraft.setScreen(new com.fabiclient.mod.ui.fabi.store.WardrobeScreen(this))));
        buttons.add(new PauseBtn(rightX, top + 3 * (bh + gap), colW, bh, "Opciones", false, false,
                () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));

        if (minecraft.player != null) {
            buttons.add(new PauseBtn(leftX, top + 4 * (bh + gap), colW, bh, "Progreso", false, false,
                    () -> minecraft.setScreen(new AdvancementsScreen(minecraft.player.connection.getAdvancements(), this))));
            buttons.add(new PauseBtn(rightX, top + 4 * (bh + gap), colW, bh, "Estadísticas", false, false,
                    () -> minecraft.setScreen(new StatsScreen(this, minecraft.player.getStats()))));
        }

        boolean armed = isLeaveGuardArmed();
        boolean local = minecraft.isLocalServer();
        String exitLabel = armed ? "¿Confirmar salida? Clic de nuevo"
                : (local ? "Guardar y salir al menú" : "Desconectarse");
        int exitY = winY + winH - 58;
        buttons.add(new PauseBtn(leftX, exitY, winW - pad * 2, 30, exitLabel, false, true,
                this::disconnectToMenu));
    }

    private boolean isLeaveGuardArmed() {
        return FabiClientMod.modules().isEnabled("leave_guard")
                && leaveGuardArmedAt > 0L
                && System.nanoTime() - leaveGuardArmedAt < 3_500_000_000L;
    }

    private void disconnectToMenu() {
        if (FabiClientMod.modules().isEnabled("leave_guard")) {
            long now = System.nanoTime();
            if (leaveGuardArmedAt <= 0L || now - leaveGuardArmedAt >= 3_500_000_000L) {
                leaveGuardArmedAt = now;
                init();
                return;
            }
        }
        boolean local = minecraft.isLocalServer();
        if (minecraft.level != null) {
            minecraft.level.disconnect(Component.literal("Saliendo al menú"));
        }
        if (local) {
            minecraft.disconnectWithSavingScreen();
        } else {
            minecraft.disconnectWithProgressScreen();
        }
        FabiConfig cfg = FabiClientMod.config();
        minecraft.setScreen(cfg.customMainMenu() ? new FabiMainMenuScreen() : new TitleScreen());
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        if (buttons.isEmpty()) rebuildLayout();
        FabiConfig cfg = FabiClientMod.config();
        MenuStyle st = MenuTheme.style(cfg);

        gfx.fill(0, 0, width, height, 0x99070A0D);
        UiGfx.drawVignette(gfx, width, height, 100);
        MenuKit.window(gfx, st, winX, winY, winW, winH);

        MenuDraw.fillRounded(gfx, winX + 22, winY + 22, 36, 4, 2, st.accent());
        MenuKit.scaledText(gfx, font, "PAUSA", winX + 22, winY + 30, 1.35f, st.text(), true);
        MenuKit.text(gfx, font, "FABICLIENT", winX + winW - 24 - font.width("FABICLIENT"),
                winY + 34, st.accent());

        float entry = MenuAnim.easeOutCubic(Math.min(1f, (System.nanoTime() - openedAt) / 220_000_000f));
        int offsetY = Math.round((1f - entry) * 8f);
        gfx.pose().pushMatrix();
        gfx.pose().translate(0f, offsetY);
        for (PauseBtn b : buttons) {
            boolean hovered = MenuKit.hit(mouseX, mouseY - offsetY, b.x, b.y, b.w, b.h);
            if (b.danger) {
                int fill = hovered ? 0xD9A62A2A : 0xB3842020;
                MenuDraw.fillRounded(gfx, b.x, b.y, b.w, b.h, 7, fill);
                MenuDraw.strokeRounded(gfx, b.x, b.y, b.w, b.h, 7, 1f,
                        hovered ? 0xFFFF9A9A : 0x66FF8080);
                MenuKit.centered(gfx, font, MenuKit.fit(font, b.label, b.w - 12), b.x + b.w / 2,
                        b.y + (b.h - font.lineHeight) / 2, 0xFFFDF2F2);
            } else {
                MenuKit.button(gfx, font, st, b.x, b.y, b.w, b.h, b.label, hovered, b.primary);
            }
        }
        gfx.pose().popMatrix();

        MenuKit.text(gfx, font, "ESC: reanudar · Right Shift: Menú Fabi",
                winX + 24, winY + winH - 22, st.textFaint());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        if (evt.button() != 0) return super.mouseClicked(evt, doubleClick);
        for (PauseBtn b : buttons) {
            if (MenuKit.hit(evt.x(), evt.y(), b.x, b.y, b.w, b.h)) {
                UiAudio.click();
                b.action.run();
                return true;
            }
        }
        return super.mouseClicked(evt, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent evt) {
        FabiConfig cfg = FabiClientMod.config();
        if (evt.key() == GLFW.GLFW_KEY_ESCAPE) {
            minecraft.setScreen(null);
            return true;
        }
        if (evt.key() == cfg.menuKey()) {
            UiAudio.open();
            minecraft.setScreen(new MenuShellScreen());
            return true;
        }
        return super.keyPressed(evt);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}

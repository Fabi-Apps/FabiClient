package com.fabiclient.mod.ui.window;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.ui.MenuKit;
import com.fabiclient.mod.ui.theme.MenuTheme;
import com.fabiclient.mod.ui.theme.VeloStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Ventana única tipo shell (estilo Velo) de FabiClient:
 * rail 30px, 940×580, gap 12, animación de entrada y cambio de página.
 *
 * @implNote Fase 2 pendiente: entradas del rail, páginas y pestañas se conectarán a
 * FabiModule / ModuleRegistry / HudMenuScreen. Por ahora se incluye un esqueleto navegable
 * para que los menús principales ya lo invocan sin romper la estructura del build.
 */
public final class MenuShellScreen extends Screen {

    public static final int RAIL = 30;
    public static final int GAP = 12;
    public static final int WIDTH = 940;
    public static final int HEIGHT = 580;

    private enum Page {
        MODULES("Módulos", "Gestión de módulos (pendiente)"),
        HUD("HUD", "Editor HUD (pendiente)"),
        WAYPOINTS("Waypoints", "Waypoints (pendiente)"),
        COSMETICS("Cosméticos", "Cosméticos propios de FabiClient (pendiente)"),
        SETTINGS("Ajustes", "Ajustes del cliente (pendiente)");

        private final String label;
        private final String subtitle;

        Page(String label, String subtitle) {
            this.label = label;
            this.subtitle = subtitle;
        }
    }

    private Page currentPage = Page.MODULES;
    private int winX, winY;

    public MenuShellScreen() {
        super(Component.literal("Menú Fabi"));
    }

    public static MenuShellScreen open() {
        return new MenuShellScreen();
    }

    @Override
    public void init() {
        winX = (width - WIDTH) / 2;
        winY = (height - HEIGHT) / 2;
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        gfx.fill(0, 0, width, height, 0x80070A0D);

        FabiConfig cfg = FabiClientMod.config();
        VeloStyle st = MenuTheme.style(cfg);

        // Dibujar barra lateral (rail)
        int railX = winX;
        int railY = winY;
        int railW = RAIL;
        int railH = HEIGHT;
        MenuKit.window(gfx, st, railX, railY, railW, railH);

        int iconY = railY + 40;
        MenuKit.text(gfx, font, "F", railX + railW / 2 - 2, iconY, st.accent());

        int pageY = railY + 100;
        int pageH = 32;
        int pageGap = 8;
        for (Page page : Page.values()) {
            boolean active = page == currentPage;
            MenuKit.pill(gfx, font, st,
                    railX + 4, pageY, railW - 8, pageH,
                    page.label, active, false);
            pageY += pageH + pageGap;
        }

        // Dibujar contenido de página activa
        int bodyX = winX + RAIL + GAP;
        int bodyW = WIDTH - RAIL - GAP;
        MenuKit.window(gfx, st,
                bodyX, winY, bodyW, HEIGHT);
        MenuKit.text(gfx, font, currentPage.label, bodyX + 16, winY + 30, st.text());
        MenuKit.text(gfx, font, currentPage.subtitle, bodyX + 16, winY + 50, st.textMuted());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        return super.mouseClicked(evt, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent evt) {
        if (evt.key() == GLFW.GLFW_KEY_ESCAPE) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(evt);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

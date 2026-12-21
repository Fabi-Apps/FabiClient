package com.fabiclient.mod.ui.window;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.ui.MenuKit;
import com.fabiclient.mod.ui.ModuleConfigScreen;
import com.fabiclient.mod.ui.SettingsTabScreen;
import com.fabiclient.mod.ui.theme.MenuTheme;
import com.fabiclient.mod.ui.theme.MenuStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Ventana principal tipo shell estilo Velo de FabiClient.
 *
 * Fase 2:
 * - Placeholder con selector de menús (Menú Fabi)
 * - Fase 3: Rail animado con gestión de páginas (Inicio, Módulos, Ajustes)
 */
public final class MenuShellScreen extends Screen {

    public static final int RAIL = 30;
    private static final int GAP = 12;
    private static final int WIDTH = 940;
    private static final int HEIGHT = 580;

    public MenuShellScreen() {
        super(Component.literal("Menú Fabi"));
    }

    @Override
    public void init() {
        // Placeholder - Fase 3
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        FabiConfig cfg = FabiClientMod.config();
        MenuStyle st = MenuTheme.style(cfg);

        // Fondo tipo Velo (ventana con cristal)
        gfx.fill(0, 0, width, height, st.background());

        // Border (glow effect placeholder)
        gfx.fill(0, 0, WIDTH, HEIGHT, st.border());
        gfx.fill(WIDTH + GAP, 0, WIDTH + GAP + 4, HEIGHT, st.border());
        gfx.fill(0, HEIGHT + GAP, WIDTH, HEIGHT + GAP + 4, st.border());
        gfx.fill(RAIL + GAP, 0, RAIL + GAP + 4, HEIGHT, st.border());

        // Título
        Component title = Component.literal("Menú Fabi");
        int titleX = WIDTH / 2 - font.width(title) / 2;
        gfx.drawString(font, title, titleX, 60, st.accent());

        Component subtitle = Component.literal("Fase 2 - Placeholder");
        gfx.drawString(font, subtitle, titleX, 85, st.textMuted());

        // Menú principal (Fase 2 - visual placeholder)
        String[] menuItems = {
            "Jugar",
            "Multijugador",
            "Menú Fabi (esta pantalla)",
            "Opciones de Ajustes",
            "Salir"
        };

        for (int i = 0; i < menuItems.length; i++) {
            int y = 150 + i * 70;
            String text = menuItems[i];
            int x = WIDTH / 2 - 100;

            if (font != null) {
                gfx.drawString(font, text, x, y, 0xFFFFFFFF);
            }
        }

        // Fase 3: Implementar rail lateral como componente de Velo
        // Fase 3: Implementar animaciones de entrada/salida
        // Fase 3: Conectar con ModuleConfigScreen y SettingsTabScreen
    }

    public boolean keyPressed(KeyEvent evt) {
        if (evt.key() == GLFW.GLFW_KEY_ESCAPE) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(evt);
    }

    public boolean shouldPause() {
        return false;
    }
}

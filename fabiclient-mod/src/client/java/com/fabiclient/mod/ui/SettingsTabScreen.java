package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.core.LangManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Pantalla de ajustes para FabiClient (Fase 2).
 *
 * Implementación Fase 2:
 * - Selector de temas (7 presets)
 * - Toggles de estilo (Glass/Solid placeholder)
 * - Fallback UI básico estilo Velo
 */
public final class SettingsTabScreen extends Screen {

    public SettingsTabScreen() {
        super(Component.literal("Ajustes · " + FabiClientMod.BRAND_NAME));
    }

    @Override
    public void init() {
        // Placeholder para Fase 3: configuración detallada
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        gfx.fill(0, 0, width, height, 0xAA070A0D);

        FabiConfig cfg = FabiClientMod.config();
        com.fabiclient.mod.ui.theme.MenuStyle st = com.fabiclient.mod.ui.theme.MenuTheme.style(cfg);
        LangManager lang = FabiClientMod.lang();

        // Título
        if (font instanceof net.minecraft.client.gui.Font f) {
            String title = "Ajustes";
            int titleX = width / 2 - f.width(title) / 2;
            gfx.drawString(f, title, titleX, 24, st.accent());
            gfx.drawString(f, "Preferencias del cliente", titleX, 40, st.textMuted());
        }

        // Mostrar selector de temas
        mostrarSelectorTemas(st, gfx, cfg);
    }

    private void mostrarSelectorTemas(
            com.fabiclient.mod.ui.theme.MenuStyle st,
            GuiGraphics gfx,
            FabiConfig cfg
    ) {
        int startX = 16;
        int startY = 70;
        int cardW = 300;
        int cardH = 100;

        String[] temas = {
            "fabiclient_dark",
            "midnight",
            "nord",
            "monochrome",
            "emerald",
            "sunset",
            "fabiclient"
        };

        for (int i = 0; i < temas.length; i++) {
            int cardX = (i % 3) * (cardW + 12) + startX;
            int cardY = (i / 3) * (cardH + 12) + startY;

            boolean active = cfg.menuTheme().equals(temas[i]);

            // Dibujar tarjeta tipo Velo
            gfx.fill(cardX - 4, cardY - 8, cardX + cardW + 4, cardY + cardH + 8, 0xFF000000 | (st.background() & 0x00FFFFFF));
            gfx.fill(cardX - 4, cardY - 8, cardX + cardW + 4, cardY + cardH + 8, 0x80000000);

            if (active) {
                gfx.fill(cardX - 4, cardY - 8, cardX + cardW + 4, cardY + 8, st.accent());
            }

            // Icono de tema (placeholder)
            String icon = obtenerIconoTema(temas[i]);
            Component iconComponent = Component.literal(icon);
            gfx.drawString(font, iconComponent, cardX + 12, cardY + 24, st.onAccent());

            String themeName = temas[i].replace("_", " ").toUpperCase();
            Component themeComponent = Component.literal(themeName);
            gfx.drawString(font, themeComponent, cardX + 44, cardY + 16, st.text());

            Component themeSubtitle = Component.literal("Tema " + (i + 1));
            gfx.drawString(font, themeSubtitle, cardX + 44, cardY + 36, st.textMuted());
        }
    }

    private String obtenerIconoTema(String tema) {
        switch (tema) {
            case "fabiclient_dark": return "⬛";
            case "midnight": return "🌑";
            case "nord": return "❄️";
            case "monochrome": return "⚪";
            case "emerald": return "💚";
            case "sunset": return "🌅";
            case "fabiclient": return "🎨";
            default: return "⚙️";
        }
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

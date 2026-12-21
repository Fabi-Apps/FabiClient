package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.core.LangManager;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Pantalla de configuración de módulos estilo Velo para FabiClient.
 *
 * Fase 2:
 * - Render de tarjeta con toggle simple (placeholder Fase 3 para opciones)
 * - Filtro por grupo (VISUALS, HUD, PLAYER, WORLD, UTILITY)
 */
public final class ModuleConfigScreen extends Screen {

    public ModuleConfigScreen() {
        super(Component.literal("Configuración de Módulos"));
    }

    @Override
    public void init() {
        // Placeholder para Fase 3: lista de módulos y opciones
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        gfx.fill(0, 0, width, height, 0xAA070A0D);

        FabiConfig cfg = FabiClientMod.config();
        com.fabiclient.mod.ui.theme.MenuStyle st = com.fabiclient.mod.ui.theme.MenuTheme.style(cfg);
        LangManager lang = FabiClientMod.lang();

        // Título
        if (font instanceof net.minecraft.client.gui.font.Font f) {
            String title = "Configuración de Módulos";
            int x = width / 2 - f.width(title) / 2;
            gfx.drawString(f, title, x, 24, st.accent());
            gfx.drawString(f, "", x, 40, st.textMuted());
        }

        // Render placeholder de tarjetas
        int cardY = 70;
        int cardH = 48;
        int cardW = 400;
        int cardX = (width - cardW) / 2;

        for (ModuleGroup group : ModuleGroup.values()) {
            coleccionModulesPorGrupo(st, gfx, font, group, cardX, cardY, cardW, cardH, mouseX, mouseY);
            cardY += cardH + 12;
        }
    }

    private int coleccionModulesPorGrupo(
            com.fabiclient.mod.ui.theme.MenuStyle st,
            GuiGraphics gfx,
            Object font,
            ModuleGroup group,
            int cardX,
            int cardY,
            int cardW,
            int cardH,
            int mouseX,
            int mouseY
    ) {
        List<FabiModule> modules = ModuleRegistry.filter(group, null);
        if (modules.isEmpty()) return 0;

        int cardYBase = cardY;
        for (FabiModule module : modules) {
            Minecraft mc = Minecraft.getInstance();
            boolean enbable = module.isEnabled();

            // Dibujar tarjeta tipo Velo (fallback simple)
            gfx.fill(cardX - 4, cardYBase - 8, cardX + cardW + 4, cardYBase + cardH + 8, 0xFF000000 | (st.background() & 0x00FFFFFF));
            gfx.fill(cardX - 4, cardYBase - 8, cardX + cardW + 4, cardYBase + cardH + 8, 0x80000000);

            // Toggle button
            int toggleX = cardX + 12;
            gfx.fill(toggleX, cardYBase + 12, toggleX + 32, cardYBase + 36, enbable ? st.accent() : 0xFF444444);

            // Label
            String displayName = module.displayName(lang);
            gfx.drawString(font, displayName, toggleX + 44, cardYBase + 16, st.text());

            // Fase 3: Más detalles (icon, description, slider, etc.)

            cardYBase += cardH * 0.9f + 12;
        }

        return modules.size() * (cardH * 0.9f + 12);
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

package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class FabiMainMenuScreen extends Screen {
    private static final Identifier ICON = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "icon.png");

    private final long openedAt = System.currentTimeMillis();
    private final List<MenuBtn> buttons = new ArrayList<>();

    private record MenuBtn(int x, int y, int w, int h, String label, boolean primary, Runnable action) {}

    public FabiMainMenuScreen() {
        super(Component.literal(FabiClientMod.BRAND_NAME));
    }

    @Override
    protected void init() {
        rebuildLayout();
    }

    private void rebuildLayout() {
        buttons.clear();
        var lang = FabiClientMod.lang();
        int bw = Math.min(220, Math.max(168, width / 4));
        int bh = 22;
        int gap = 6;
        int startX = (width - bw) / 2;
        int startY = Math.max(116, height / 2 - 44);

        buttons.add(new MenuBtn(startX, startY, bw, bh, lang.trOr("menu.singleplayer", "Un jugador"), true,
            () -> minecraft.setScreen(new SelectWorldScreen(this))));
        buttons.add(new MenuBtn(startX, startY + (bh + gap), bw, bh, lang.trOr("menu.multiplayer", "Multijugador"), false,
            () -> minecraft.setScreen(new JoinMultiplayerScreen(this))));

        int half = (bw - gap) / 2;
        int row2Y = startY + (bh + gap) * 2;
        buttons.add(new MenuBtn(startX, row2Y, half, bh, lang.trOr("menu.cosmetics.title", "Cosméticos"), false,
            () -> minecraft.setScreen(HudMenuScreen.openTab(HudMenuScreen.Tab.COSMETICS))));
        buttons.add(new MenuBtn(startX + half + gap, row2Y, bw - half - gap, bh, "FabiClient HUD", false,
            () -> minecraft.setScreen(HudMenuScreen.openTab(HudMenuScreen.Tab.MODULES))));

        int row3Y = startY + (bh + gap) * 3;
        buttons.add(new MenuBtn(startX, row3Y, half, bh, lang.trOr("menu.options", "Opciones"), false,
            () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
        buttons.add(new MenuBtn(startX + half + gap, row3Y, bw - half - gap, bh, lang.trOr("menu.quit", "Salir"), false,
            () -> minecraft.stop()));

        // Botones de acceso rápido arriba a la izquierda
        buttons.add(new MenuBtn(10, 10, 22, 20, "ID", false,
            () -> minecraft.setScreen(new LanguageSelectScreen(this, minecraft.options, minecraft.getLanguageManager()))));
        buttons.add(new MenuBtn(36, 10, 74, 20, lang.trOr("menu.classic", "Menú clásico"), false, () -> {
            FabiClientMod.config().customMainMenu(false);
            FabiClientMod.saveConfig();
            minecraft.setScreen(new TitleScreen(false));
        }));
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        if (buttons.isEmpty()) rebuildLayout();
        long now = System.currentTimeMillis();
        FabiConfig cfg = FabiClientMod.config();
        ThemeManager.Palette p = ThemeManager.current(cfg);

        // Fondo panorámico real de Minecraft + tinte/blur opcional + viñeta
        renderPanorama(gfx, delta);
        if (cfg.menuBlur()) {
            renderBlurredBackground(gfx);
        }
        gfx.fill(0, 0, width, height, 0x7A090B0F);
        UiGfx.drawVignette(gfx, width, height, 115);

        if (shouldSnow(cfg)) {
            UiGfx.drawSnow(gfx, width, height, now);
        }

        // Animación suave de entrada
        float progress = Math.min(1f, (now - openedAt) / 260f);
        float ease = 1f - (1f - progress) * (1f - progress);
        int logoY = Math.round(height / 2f - 102 - (1f - ease) * 8f);

        // Emblema + Título
        UiGfx.renderScaledCentered(gfx, font, "FABICLIENT", width / 2, logoY, 2.2f, p.text());
        UiGfx.renderScaledCentered(gfx, font, "Fabric " + SharedConstants.getCurrentVersion().name() + " · Mod Limpio",
            width / 2, logoY + 24, 0.9f, p.accent());

        // Tarjeta de cuenta en esquina superior derecha
        if (cfg.menuCardShown() && minecraft.getUser() != null) {
            drawAccountCard(gfx, p, mouseX, mouseY);
        }

        for (MenuBtn btn : buttons) {
            boolean hover = UiGfx.hit(mouseX, mouseY, btn.x, btn.y, btn.w, btn.h);
            UiGfx.button(gfx, font, btn.x, btn.y, btn.w, btn.h, btn.label, hover, btn.primary, p);
        }

        // Pie de página limpio
        String footerLeft = "FabiClient Mod v1.0.0 (" + FabiClientMod.bridge().launcherName() + ")";
        String footerRight = "Right Shift: Menú rápido";
        gfx.drawString(font, footerLeft, 10, height - 14, p.muted(), false);
        gfx.drawString(font, footerRight, width - font.width(footerRight) - 10, height - 14, p.muted(), false);
    }

    private void drawAccountCard(GuiGraphics gfx, ThemeManager.Palette p, int mouseX, int mouseY) {
        String name = minecraft.getUser().getName();
        boolean isOffline = minecraft.getUser().getAccessToken() == null
            || minecraft.getUser().getAccessToken().isBlank()
            || "0".equals(minecraft.getUser().getAccessToken());
        String tag = isOffline ? "Local" : "Premium";

        int textW = Math.max(font.width(name), font.width(tag));
        int cw = Math.max(118, Math.min(180, textW + 44));
        int ch = 28;
        int cx = width - cw - 10;
        int cy = 10;
        boolean hover = UiGfx.hit(mouseX, mouseY, cx, cy, cw, ch);

        UiGfx.panel(gfx, cx, cy, cw, ch, hover ? p.cardHover() : 0x9912151B, hover ? p.accent() : p.border(), p.pixel());
        Identifier skin = FabiClientMod.skinResolver().resolveLocalPreviewSkin(minecraft);
        if (skin != null) {
            PlayerFaceRenderer.draw(gfx, skin, cx + 5, cy + 4, 20, true, false, -1);
        } else {
            gfx.fill(cx + 5, cy + 4, cx + 25, cy + 24, p.accent());
        }
        gfx.drawString(font, UiGfx.fitText(font, name, cw - 36), cx + 30, cy + 5, p.text(), false);
        gfx.drawString(font, tag, cx + 30, cy + 16, isOffline ? p.muted() : p.accent(), false);
    }

    private static boolean shouldSnow(FabiConfig cfg) {
        String mode = cfg.menuSnow();
        if ("ALWAYS".equalsIgnoreCase(mode)) return true;
        if ("NEVER".equalsIgnoreCase(mode)) return false;
        return Calendar.getInstance().get(Calendar.MONTH) == Calendar.DECEMBER;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        if (evt.button() == 0) {
            for (MenuBtn btn : buttons) {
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
        if (evt.key() == FabiClientMod.config().menuKey()) {
            UiAudio.open();
            minecraft.setScreen(HudMenuScreen.openTab(HudMenuScreen.Tab.MODULES));
            return true;
        }
        return super.keyPressed(evt);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

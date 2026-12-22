package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.ui.theme.MenuTheme;
import com.fabiclient.mod.ui.theme.ThemeSpec;
import com.fabiclient.mod.ui.theme.MenuAnim;
import com.fabiclient.mod.ui.theme.MenuStyle;
import com.fabiclient.mod.ui.window.MenuShellScreen;
import com.mojang.authlib.minecraft.UserApiService;
import net.minecraft.SharedConstants;
import net.minecraft.client.User;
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

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Menu principal de FabiClient con estetica de cristal, rail de acento y animaciones suaves.
 * La logica de navegacion sigue conectada a los sistemas propios de FabiClient.
 */
public class FabiMainMenuScreen extends Screen {
    private static final Identifier ICON = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "icon.png");

    private record MenuBtn(int x, int y, int w, int h, String label, boolean primary, Runnable action) {}

    private long openedAt;
    private int winX, winY, winW, winH;
    private int leftX, rightX, buttonW;
    private boolean compact;
    private final List<MenuBtn> buttons = new ArrayList<>();

    public FabiMainMenuScreen() {
        super(Component.literal(FabiClientMod.BRAND_NAME));
    }

    @Override
    protected void init() {
        openedAt = System.nanoTime();
        rebuildLayout();
    }

    private void rebuildLayout() {
        buttons.clear();
        winW = Math.min(620, Math.max(280, width - 24));
        winH = Math.min(392, Math.max(272, height - 24));
        winX = (width - winW) / 2;
        winY = (height - winH) / 2;
        compact = winW < 500;
        int pad = 24;
        leftX = winX + pad;
        rightX = compact ? leftX : winX + Math.min(246, Math.round(winW * 0.42f));
        buttonW = compact ? winW - pad * 2 : winX + winW - pad - rightX;

        int gap = 8;
        int bh = 30;
        int half = (buttonW - gap) / 2;
        int startY = compact ? winY + 62 : winY + Math.max(92, (winH - (bh * 5 + gap * 4)) / 2 + 10);

        buttons.add(new MenuBtn(rightX, startY, buttonW, bh, "Jugar", true,
                () -> minecraft.setScreen(new SelectWorldScreen(this))));
        buttons.add(new MenuBtn(rightX, startY + (bh + gap), buttonW, bh, "Multijugador", false,
                () -> minecraft.setScreen(new JoinMultiplayerScreen(this))));
        buttons.add(new MenuBtn(rightX, startY + 2 * (bh + gap), buttonW, bh, "Menú Fabi", false,
                () -> minecraft.setScreen(new MenuShellScreen())));
        int row3 = startY + 3 * (bh + gap);
        buttons.add(new MenuBtn(rightX, row3, half, bh, "Cosméticos", false,
                () -> minecraft.setScreen(new com.fabiclient.mod.ui.fabi.store.WardrobeScreen(this))));
        buttons.add(new MenuBtn(rightX + half + gap, row3, half, bh, "FabiClient HUD", false,
                () -> minecraft.setScreen(new com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen())));
        int row4 = row3 + bh + gap;
        buttons.add(new MenuBtn(rightX, row4, half, bh, "Ajustes", false,
                () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
        buttons.add(new MenuBtn(rightX + half + gap, row4, half, bh, "Salir", false,
                () -> minecraft.stop()));
        int row5 = row4 + bh + gap;
        int smallH = 24;
        buttons.add(new MenuBtn(rightX, row5, half, smallH, "Idioma", false,
                () -> minecraft.setScreen(new LanguageSelectScreen(this, minecraft.options, minecraft.getLanguageManager()))));
        buttons.add(new MenuBtn(rightX + half + gap, row5, half, smallH, "Menú clásico", false, () -> {
            FabiConfig cfg = FabiClientMod.config();
            cfg.customMainMenu(false);
            FabiClientMod.saveConfig();
            minecraft.setScreen(new TitleScreen(false));
        }));
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        if (buttons.isEmpty()) rebuildLayout();
        FabiConfig cfg = FabiClientMod.config();
        MenuStyle st = MenuTheme.style(cfg);
        ThemeSpec theme = st.theme();

        renderPanorama(gfx, delta);
        gfx.fill(0, 0, width, height, 0x66070A0C);
        UiGfx.drawVignette(gfx, width, height, 115);
        if (snowEnabled(cfg)) UiGfx.drawSnow(gfx, width, height, System.currentTimeMillis());

        float time = (System.nanoTime() - openedAt) / 1_000_000_000f;
        int pulse = (int) (Math.sin(time * 0.8f) * 10f);
        MenuDraw.radialGlow(gfx, winX + 120, winY + 110, 160 + pulse, st.accentGlow(22));

        MenuKit.window(gfx, st, winX, winY, winW, winH);

        if (!compact) {
            drawBrandPane(gfx, st, theme, cfg);
        } else {
            MenuKit.centeredScaled(gfx, font, "FABICLIENT", winX + winW / 2f, winY + 15, 1.25f, st.text(), true);
            MenuKit.centered(gfx, font, "Fabi UI · " + SharedConstants.getCurrentVersion().name(),
                    winX + winW / 2, winY + 34, st.textMuted());
        }

        int sectionY = compact ? winY + 44 : winY + 24;
        if (!compact) {
            MenuDraw.fillCircle(gfx, rightX + 4, sectionY + 6, 3f, st.accent());
            MenuKit.textShadow(gfx, font, "Inicio", rightX + 14, sectionY, st.text());
        }

        float entry = MenuAnim.easeOutCubic(Math.min(1f, (System.nanoTime() - openedAt) / 260_000_000f));
        int offsetY = Math.round((1f - entry) * 10f);
        for (MenuBtn b : buttons) {
            boolean hovered = MenuKit.hit(mouseX, mouseY, b.x, b.y + offsetY, b.w, b.h);
            boolean primary = b.primary;
            if (primary) {
                MenuDraw.shadow(gfx, b.x, b.y + offsetY + 2, b.w, b.h, 8, 5, st.accentGlow(55));
            }
            gfx.pose().pushMatrix();
            gfx.pose().translate(0f, offsetY);
            MenuKit.button(gfx, font, st, b.x, b.y, b.w, b.h, b.label, hovered, primary);
            gfx.pose().popMatrix();
        }

        MenuKit.text(gfx, font, "FabiClient Mod v1.0.1 · " + FabiClientMod.bridge().launcherName(),
                winX + 24, winY + winH - 20, st.textFaint());
        String hint = "Right Shift: Menú Fabi";
        MenuKit.text(gfx, font, hint, winX + winW - 24 - font.width(hint), winY + winH - 20, st.textFaint());

        if (cfg.menuCardShown() && minecraft.getUser() != null) {
            drawAccountCard(gfx, st, mouseX, mouseY);
        }
    }

    private void drawBrandPane(GuiGraphics gfx, MenuStyle st, ThemeSpec theme, FabiConfig cfg) {
        int leftW = rightX - leftX - 12;
        int titleY = winY + 54;
        MenuDraw.fillRounded(gfx, leftX, winY + 28, 44, 4, 2, st.accent());
        MenuKit.scaledText(gfx, font, "FABICLIENT", leftX, titleY, 1.62f, st.text(), true);
        MenuKit.text(gfx, font, "Fabi UI · " + SharedConstants.getCurrentVersion().name(), leftX, titleY + 34, st.accent());
        MenuKit.text(gfx, font, "Menús de cristal, módulos y HUD", leftX, titleY + 52, st.textMuted());

        int cardY = titleY + 86;
        int cardH = compactCardHeight(winH);
        MenuKit.card(gfx, st, leftX, cardY, leftW, cardH, false);
        MenuKit.text(gfx, font, "Tema activo", leftX + 12, cardY + 10, st.textFaint());
        MenuKit.text(gfx, font, theme.displayName(), leftX + 12, cardY + 24, st.text());
        MenuDraw.horizontalGradient(gfx, leftX + 12, cardY + 42, leftW - 24, 3,
                st.accent(), st.accentEnd());
        MenuKit.text(gfx, font, "Fabric " + SharedConstants.getCurrentVersion().name(), leftX + 12, cardY + 52, st.textMuted());
    }

    private int compactCardHeight(int h) {
        return Math.max(64, Math.min(92, h - 250));
    }

    private void drawAccountCard(GuiGraphics gfx, MenuStyle st, int mouseX, int mouseY) {
        User user = minecraft.getUser();
        if (user == null) return;
        String name = user.getName();
        String token = user.getAccessToken();
        boolean offline = token == null || token.isBlank() || "0".equals(token);
        String tag = offline
                ? FabiClientMod.lang().trOr("account.kind.offline", "Offline")
                : FabiClientMod.lang().trOr("account.kind.license", "Licencia");
        int cw = Math.max(124, Math.min(188, font.width(name) + 48));
        int ch = 30;
        int cx = width - cw - 12;
        int cy = 12;
        boolean hovered = MenuKit.hit(mouseX, mouseY, cx, cy, cw, ch);
        MenuDraw.shadow(gfx, cx, cy, cw, ch, 8, 4, 0x55000000);
        MenuDraw.fillRoundedGradient(gfx, cx, cy, cw, ch, 8,
                hovered ? st.cardHover() : 0xCC12161C, 0xB3101216);
        MenuDraw.strokeRounded(gfx, cx, cy, cw, ch, 8, 1f, hovered ? st.accent() : st.border());
        Identifier skin = FabiClientMod.skinResolver().resolveLocalPreviewSkin(minecraft);
        if (skin != null) {
            PlayerFaceRenderer.draw(gfx, skin, cx + 5, cy + 5, 20, true, false, -1);
        } else {
            MenuDraw.fillRounded(gfx, cx + 5, cy + 5, 20, 20, 5, st.accentSoft(0.3f));
        }
        MenuKit.text(gfx, font, MenuKit.fit(font, name, cw - 36), cx + 30, cy + 5, st.text());
        MenuKit.text(gfx, font, tag, cx + 30, cy + 16, offline ? st.textFaint() : st.accent());
    }

    private boolean snowEnabled(FabiConfig cfg) {
        String snow = cfg.menuSnow();
        if (snow == null) return false;
        if ("ALWAYS".equalsIgnoreCase(snow)) return true;
        if ("NEVER".equalsIgnoreCase(snow)) return false;
        return "DECEMBER".equalsIgnoreCase(snow)
                && Calendar.getInstance().get(Calendar.MONTH) == Calendar.DECEMBER;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        if (evt.button() != 0) return super.mouseClicked(evt, doubleClick);
        for (MenuBtn b : buttons) {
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
        if (evt.key() == cfg.menuKey()) {
            UiAudio.open();
            minecraft.setScreen(new MenuShellScreen());
            return true;
        }
        return super.keyPressed(evt);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

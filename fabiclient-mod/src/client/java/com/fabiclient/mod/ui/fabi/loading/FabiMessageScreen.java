package com.fabiclient.mod.ui.fabi.loading;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.ui.fabi.title.MenuBackdrop;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import java.lang.ref.WeakReference;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Rediseño de las pantallas de estado/transición de Minecraft (como "Guardando...",
 * "Cargando..." o mensajes genéricos) con la estética limpia de FabiClient.
 */
public final class FabiMessageScreen {

    private static final int BACKDROP_SCRIM = 0x7A06080C;
    private static final int CARD_SHADOW = 0x66000000;
    private static final int CARD_BG = 0xE8111319;
    private static final int CARD_BORDER = 0x33FFFFFF;
    private static final int TRACK_BG = 0x26FFFFFF;
    private static final int INK_TITLE = 0xFFF5F6F8;
    private static final int INK_SUB = 0xFFA7B0BE;
    private static final int DEFAULT_ACCENT_RGB = FabiConfig.DEFAULT_ACCENT & 0xFFFFFF;

    private static WeakReference<Screen> tracked = new WeakReference<>(null);
    private static long openedAtNs;

    private FabiMessageScreen() {
    }

    public static boolean handles(Screen screen) {
        if (screen == null || !FabiLoadingScreen.isEnabled()) {
            return false;
        }
        return screen instanceof GenericMessageScreen || screen instanceof ProgressScreen;
    }

    public static boolean render(GuiGraphics graphics, Screen screen) {
        if (!handles(screen)) {
            return false;
        }
        int width = screen.width;
        int height = screen.height;
        if (width <= 0 || height <= 0) {
            return false;
        }

        long now = System.nanoTime();
        if (tracked.get() != screen) {
            tracked = new WeakReference<>(screen);
            openedAtNs = now;
        }
        float elapsedSec = Math.max(0f, (now - openedAtNs) / 1_000_000_000f);
        float enter = easeOutCubic(Math.min(1f, elapsedSec / 0.18f));

        Minecraft mc = Minecraft.getInstance();
        Font font = mc != null ? mc.font : null;
        if (font == null) {
            return false;
        }

        int accentRgb = accentRgb();
        int accent = 0xFF000000 | accentRgb;

        String titleText = cleanText(screen.getTitle());
        if (titleText.isEmpty()) {
            titleText = "Procesando...";
        }
        String subtitleText = subtitleFor(titleText);

        Component titleComp = MenuKit.displaySm(titleText);
        Component subComp = MenuKit.ui(subtitleText);
        int titleW = MenuKit.width(font, titleComp);
        int subW = MenuKit.width(font, subComp);
        int maxTextW = Math.min(Math.max(160, width - 110), 340);

        if (titleW > maxTextW) {
            titleComp = MenuKit.fit(font, titleComp, maxTextW);
            titleW = MenuKit.width(font, titleComp);
        }
        if (subW > maxTextW) {
            subComp = MenuKit.fit(font, subComp, maxTextW);
            subW = MenuKit.width(font, subComp);
        }

        int iconSize = 26;
        int gap = 12;
        int padX = 20;
        int padY = 16;
        int contentW = iconSize + gap + Math.max(titleW, subW);
        int cardW = Math.max(220, Math.min(width - 28, contentW + padX * 2));
        int cardH = padY + Math.max(iconSize, MenuKit.H_DISPLAY_SM + 3 + MenuKit.H_UI) + 14 + 4 + 12;

        float x = (width - cardW) * 0.5f;
        float y = (height - cardH) * 0.5f + (1f - enter) * 6f;

        // Fondo de estaciones / escena 3D detrás de la tarjeta de guardado
        boolean sceneDrawn = MenuBackdrop.drawMessageBackdrop(graphics, screen);
        if (sceneDrawn) {
            graphics.fill(0, 0, width, height, 0x3606080C);
            graphics.fillGradient(0, 0, width, Math.max(36, height / 7), 0x4404060A, 0x00000000);
            graphics.fillGradient(0, height - Math.max(48, height / 4), width, height, 0x00000000, 0x6604060A);
        } else {
            graphics.fill(0, 0, width, height, BACKDROP_SCRIM);
        }

        // Sombra suave + panel principal redondeado
        FabiDraw.fillRounded(graphics, x - 1, y + 4, cardW + 2, cardH + 2, 12f, withAlpha(CARD_SHADOW, enter * 0.85f));
        FabiDraw.fillRounded(graphics, x, y, cardW, cardH, 10f, withAlpha(CARD_BG, enter));
        FabiDraw.strokeRounded(graphics, x, y, cardW, cardH, 10f, 1f, withAlpha(CARD_BORDER, enter));

        // Acento discreto superior centrado
        float lineW = Math.min(cardW * 0.36f, 84f);
        FabiDraw.fillRounded(
            graphics,
            x + (cardW - lineW) * 0.5f,
            y + 1f,
            lineW,
            2f,
            1f,
            withAlpha(accent, enter * 0.9f)
        );

        // Emblema FabiClient
        int ix = Math.round(x + padX);
        int iy = Math.round(y + padY);
        drawEmblem(graphics, ix, iy, iconSize, enter, accent);

        // Textos limpios (sin caja negra ni tipografía pixelada)
        int tx = ix + iconSize + gap;
        int textBlockH = MenuKit.H_DISPLAY_SM + 3 + MenuKit.H_UI;
        int ty = iy + (iconSize - textBlockH) / 2;
        graphics.drawString(font, titleComp, tx, ty, withAlpha(INK_TITLE, enter), false);
        graphics.drawString(font, subComp, tx, ty + MenuKit.H_DISPLAY_SM + 3, withAlpha(INK_SUB, enter), false);

        // Barra de progreso indeterminada suave
        float barX = x + padX;
        float barY = y + cardH - 15f;
        float barW = cardW - padX * 2;
        float barH = 3.5f;
        FabiDraw.fillRounded(graphics, barX, barY, barW, barH, 1.75f, withAlpha(TRACK_BG, enter));

        float cycle = (elapsedSec * 0.95f) % 1.0f;
        float segW = barW * 0.34f;
        float slide = (barW + segW) * cycle - segW;
        float drawX = Math.max(barX, barX + slide);
        float drawEnd = Math.min(barX + barW, barX + slide + segW);
        if (drawEnd > drawX + 0.5f) {
            FabiDraw.fillRounded(graphics, drawX, barY, drawEnd - drawX, barH, 1.75f, withAlpha(accent, enter));
        }

        return true;
    }

    private static void drawEmblem(GuiGraphics graphics, int x, int y, int size, float alpha, int accent) {
        Identifier tex = FabiLoadingScreen.sharedLogoTexture();
        if (tex != null) {
            int tint = withAlpha(0xFFFFFFFF, alpha);
            graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                tex,
                x,
                y,
                0f,
                0f,
                size,
                size,
                FabiLoadingScreen.sharedLogoWidth(),
                FabiLoadingScreen.sharedLogoHeight(),
                FabiLoadingScreen.sharedLogoWidth(),
                FabiLoadingScreen.sharedLogoHeight(),
                tint
            );
            return;
        }
        FabiDraw.fillRounded(graphics, x, y, size, size, 6f, withAlpha(accent & 0x00FFFFFF | 0x26000000, alpha));
        FabiDraw.strokeRounded(graphics, x, y, size, size, 6f, 1.2f, withAlpha(accent, alpha));
    }

    private static String subtitleFor(String title) {
        String lower = title.toLowerCase(Locale.ROOT);
        if (lower.contains("guardando") || lower.contains("saving")) {
            return "Conservando el progreso del mundo...";
        }
        if (lower.contains("conectando") || lower.contains("connecting")) {
            return "Estableciendo conexión...";
        }
        if (lower.contains("desconect") || lower.contains("disconnect")) {
            return "Cerrando la sesión de juego...";
        }
        if (lower.contains("cargando") || lower.contains("loading") || lower.contains("preparando")) {
            return "Preparando el entorno de juego...";
        }
        return "Un momento, por favor...";
    }

    private static String cleanText(Component text) {
        if (text == null) {
            return "";
        }
        return text.getString().replace('\n', ' ').trim();
    }

    private static int accentRgb() {
        try {
            FabiConfig cfg = FabiClientMod.config();
            if (cfg != null) {
                return cfg.accentColor() & 0xFFFFFF;
            }
        } catch (Throwable ignored) {
        }
        return DEFAULT_ACCENT_RGB;
    }

    private static int withAlpha(int argb, float alpha) {
        float clamped = Math.max(0f, Math.min(1f, alpha));
        int a = Math.round(((argb >>> 24) & 0xFF) * clamped);
        return (a << 24) | (argb & 0xFFFFFF);
    }

    private static float easeOutCubic(float t) {
        float u = 1f - Math.max(0f, Math.min(1f, t));
        return 1f - u * u * u;
    }
}

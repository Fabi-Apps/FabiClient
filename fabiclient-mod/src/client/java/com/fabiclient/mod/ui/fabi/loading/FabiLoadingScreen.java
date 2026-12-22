package com.fabiclient.mod.ui.fabi.loading;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Pantalla de carga personalizada de FabiClient (inspirada en el enfoque visual de
 * Millida y la composición limpia centrada con barra inferior enmarcada).
 * Carga el logo real de FabiClient desde el classpath y dibuja el wordmark con
 * geometría vectorial para verse nítida desde el primer fotograma, incluso antes
 * de que terminen de cargarse los resource packs y fuentes externas.
 */
public final class FabiLoadingScreen {

    private static final String LOGO_RESOURCE = "/assets/fabiclient/textures/icon/logo.png";
    private static final Identifier LOGO_ID = Identifier.fromNamespaceAndPath("fabiclient", "textures/loading/logo");
    private static final int LOGO_TEX_SIZE = 256;

    private static final int BACKDROP_RGB = 0x0F1115;
    private static final int WHITE_RGB = 0xFFFFFF;
    private static final int DEFAULT_ACCENT_RGB = FabiConfig.DEFAULT_ACCENT & 0xFFFFFF;

    private static final String WORDMARK = "FABICLIENT";
    private static final String SUBTITLE = "CLIENT";

    private static boolean logoTried;
    private static Identifier logoTexture;
    private static int logoWidth = LOGO_TEX_SIZE;
    private static int logoHeight = LOGO_TEX_SIZE;

    private static long firstFrameMs = -1L;
    private static float smoothedBar = 0f;
    private static long lastTickMs = -1L;

    private FabiLoadingScreen() {
    }

    public static boolean isEnabled() {
        try {
            FabiConfig cfg = FabiClientMod.config();
            return cfg == null || cfg.customLoadingScreen();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void resetCycle(long nowMs) {
        firstFrameMs = nowMs;
        lastTickMs = nowMs;
        smoothedBar = 0f;
    }

    public static long elapsedSinceFirst(long nowMs) {
        if (firstFrameMs < 0L) {
            return 0L;
        }
        return Math.max(0L, nowMs - firstFrameMs);
    }

    private static int accentRgb() {
        try {
            FabiConfig cfg = FabiClientMod.config();
            if (cfg != null) {
                return cfg.accentColor() & 0xFFFFFF;
            }
        } catch (Throwable ignored) {
            // Ignorar durante el arranque temprano
        }
        return DEFAULT_ACCENT_RGB;
    }

    private static Identifier ensureLogo() {
        if (logoTried) {
            return logoTexture;
        }
        logoTried = true;
        try (InputStream in = FabiLoadingScreen.class.getResourceAsStream(LOGO_RESOURCE)) {
            if (in == null) {
                return null;
            }
            NativeImage image = NativeImage.read(in);
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
                return null;
            }
            logoWidth = image.getWidth();
            logoHeight = image.getHeight();
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getTextureManager() != null) {
                mc.getTextureManager().register(LOGO_ID, new DynamicTexture(() -> "fabiclient-loading-logo", image));
                logoTexture = LOGO_ID;
            } else {
                image.close();
                logoTried = false;
            }
        } catch (Throwable t) {
            logoTexture = null;
        }
        return logoTexture;
    }

    public static void render(
        GuiGraphics graphics,
        int width,
        int height,
        float overlayAlpha,
        float actualProgress,
        float fadeOutProgress,
        long nowMs,
        boolean fadeIn
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }
        if (firstFrameMs < 0L || (fadeIn && fadeOutProgress < 0f && nowMs - lastTickMs > 2500L)) {
            resetCycle(nowMs);
        }
        float dtSec = lastTickMs < 0L ? 0.016f : Math.max(0.001f, Math.min(0.1f, (nowMs - lastTickMs) / 1000f));
        lastTickMs = nowMs;

        float target = fadeOutProgress >= 0f ? 1f : clamp01(actualProgress);
        float catchRate = fadeOutProgress >= 0f ? 14f : 7.5f;
        smoothedBar += (target - smoothedBar) * (1f - (float) Math.exp(-catchRate * dtSec));
        if (target >= 0.999f && smoothedBar > 0.995f) {
            smoothedBar = 1f;
        }
        float progress = clamp01(smoothedBar);

        float alpha = clamp01(overlayAlpha);
        int bgA = Math.round(255f * alpha);
        if (bgA <= 0) {
            return;
        }

        int accentRgb = accentRgb();

        // Fondo oscuro FabiClient limpio
        graphics.fill(0, 0, width, height, (bgA << 24) | BACKDROP_RGB);

        // Resplandor radial sutil detrás del logotipo usando el color de acento real
        float cx = width * 0.5f;
        float cy = height * 0.455f;
        float glowReach = Math.max(width, height) * 0.48f;
        int glowA = Math.round(34f * alpha);
        if (glowA > 0) {
            FabiDraw.radialGlow(graphics, 0f, 0f, width, height, 0f, cx, cy, glowReach, (glowA << 24) | accentRgb);
        }

        // Animación de entrada suave (escala + desplazamiento vertical)
        float elapsedMs = Math.max(0f, nowMs - firstFrameMs);
        float intro = easeOutCubic(elapsedMs / 520f);
        float introAlpha = smooth(elapsedMs / 340f) * alpha;
        float breath = fadeOutProgress >= 0f
            ? 1f + 0.018f * (float) Math.sin(clamp01(fadeOutProgress) * Math.PI)
            : 1f;
        float scale = (0.94f + 0.06f * intro) * breath;
        float riseY = (1f - intro) * Math.max(6f, height * 0.025f);

        // Tamaño responsivo para ventana (854x480) y pantalla completa (1080p/4K)
        float capH = Math.min(height * 0.105f, width * 0.056f) * scale;
        capH = Math.max(18f, Math.min(62f, capH));
        float logoSize = capH * 1.48f;
        float lockupGap = capH * 0.42f;
        float wordSpacing = capH * 0.14f;
        float wordW = measureWord(WORDMARK, capH, wordSpacing);
        float totalW = logoSize + lockupGap + wordW;

        // Si la ventana es muy estrecha, ajustar proporcionalmente para no cortar los bordes
        float maxW = width * 0.80f;
        if (totalW > maxW && totalW > 1f) {
            float shrink = maxW / totalW;
            capH *= shrink;
            logoSize *= shrink;
            lockupGap *= shrink;
            wordSpacing *= shrink;
            wordW *= shrink;
            totalW = logoSize + lockupGap + wordW;
        }

        float lockupX = cx - totalW * 0.5f;
        float lockupCenterY = cy + riseY - capH * 0.22f;

        // Iluminación progresiva del emblema (0..35%) y luego barrido por FABICLIENT (35..100%)
        float emblemLit = fadeOutProgress >= 0f ? 1f : clamp01(progress / 0.35f);
        float wordLit = fadeOutProgress >= 0f ? 1f : clamp01((progress - 0.35f) / 0.65f);

        // 1. Emblema FabiClient (PNG real cargado desde classpath, fallback geométrico si falla)
        float lx = lockupX;
        float ly = lockupCenterY - logoSize * 0.5f;
        float logoAlpha = introAlpha * (0.34f + 0.66f * emblemLit);
        drawLogo(graphics, lx, ly, logoSize, logoAlpha, accentRgb);

        // 2. Wordmark geométrico "FABICLIENT" con barrido de brillo según el progreso real
        float wx = lockupX + logoSize + lockupGap;
        float wy = lockupCenterY - capH * 0.5f;
        drawWordWithReveal(graphics, WORDMARK, wx, wy, capH, wordSpacing, introAlpha, wordLit);

        // 3. Subtítulo espaciado "C L I E N T" estilo icónico minimalista
        float subH = Math.max(5.5f, capH * 0.24f);
        float subSpacing = subH * 1.15f;
        float subW = measureWord(SUBTITLE, subH, subSpacing);
        float subX = cx - subW * 0.5f;
        float subY = lockupCenterY + capH * 0.80f;
        int subColor = argb(introAlpha * (0.58f + 0.32f * progress), WHITE_RGB);
        drawWord(graphics, SUBTITLE, subX, subY, subH, subSpacing, subColor);

        // 4. Barra de progreso inferior enmarcada (proporciones inspiradas en la pantalla de referencia)
        float barW = Math.min(width * 0.60f, Math.max(180f, totalW * 0.96f));
        float barH = Math.max(7f, Math.min(13f, Math.round(height * 0.026f)));
        float barX = cx - barW * 0.5f;
        float barY = height * 0.785f - barH * 0.5f + riseY * 0.35f;
        float barAlpha = smooth(elapsedMs / 420f) * alpha;
        drawProgressBar(graphics, barX, barY, barW, barH, progress, barAlpha, accentRgb);
    }

    private static void drawLogo(GuiGraphics graphics, float x, float y, float size, float alpha, int accentRgb) {
        int a = Math.round(255f * clamp01(alpha));
        if (a <= 0 || size <= 1f) {
            return;
        }
        Identifier tex = ensureLogo();
        int tint = (a << 24) | WHITE_RGB;
        if (tex != null) {
            int ix = Math.round(x);
            int iy = Math.round(y);
            int is = Math.max(1, Math.round(size));
            graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                tex,
                ix,
                iy,
                0f,
                0f,
                is,
                is,
                logoWidth,
                logoHeight,
                logoWidth,
                logoHeight,
                tint
            );
            return;
        }
        // Fallback vectorial si el PNG no estuviera disponible
        float r = Math.max(2f, size * 0.18f);
        FabiDraw.strokeRounded(graphics, x, y, size, size, r, Math.max(1.5f, size * 0.08f), tint);
        float pad = size * 0.25f;
        drawGlyph(graphics, 'F', x + pad, y + pad, size - pad * 2f, argb(alpha, accentRgb));
    }

    private static void drawProgressBar(
        GuiGraphics graphics,
        float x,
        float y,
        float w,
        float h,
        float progress,
        float alpha,
        int accentRgb
    ) {
        if (alpha <= 0.004f || w <= 4f || h <= 2f) {
            return;
        }
        float radius = Math.min(2.5f, h * 0.28f);
        float border = Math.max(1f, Math.min(1.6f, h * 0.13f));

        // Fondo sutil del carril
        FabiDraw.fillRounded(graphics, x, y, w, h, radius, argb(alpha * 0.10f, WHITE_RGB));
        // Marco exterior nítido blanco
        FabiDraw.strokeRounded(graphics, x, y, w, h, radius, border, argb(alpha * 0.92f, WHITE_RGB));

        float pad = border + Math.max(1f, h * 0.13f);
        float innerW = w - pad * 2f;
        float innerH = h - pad * 2f;
        if (innerW <= 1f || innerH <= 1f) {
            return;
        }
        float filled = innerW * clamp01(progress);
        if (filled > 0.5f) {
            float fillR = Math.max(0.8f, radius - pad * 0.5f);
            float fx = x + pad;
            float fy = y + pad;
            int fillColor = argb(alpha, WHITE_RGB);
            FabiDraw.fillRounded(graphics, fx, fy, Math.max(fillR * 2f, filled), innerH, fillR, fillColor);

            // Toque sutil de color de acento en el borde de avance mientras carga
            if (progress < 0.995f && filled > 4f) {
                float tipW = Math.min(filled, Math.max(8f, innerW * 0.08f));
                int tipA = Math.round(210f * alpha * (1f - progress * 0.45f));
                if (tipA > 0) {
                    FabiDraw.fillRounded(
                        graphics,
                        fx + filled - tipW,
                        fy,
                        tipW,
                        innerH,
                        fillR,
                        (tipA << 24) | accentRgb
                    );
                }
            }
        }
    }

    private static void drawWordWithReveal(
        GuiGraphics graphics,
        String word,
        float x,
        float y,
        float capH,
        float spacing,
        float alpha,
        float reveal
    ) {
        if (alpha <= 0.004f) {
            return;
        }
        int dimColor = argb(alpha * 0.28f, WHITE_RGB);
        int brightColor = argb(alpha, WHITE_RGB);
        float totalW = measureWord(word, capH, spacing);
        float revealX = x + totalW * clamp01(reveal);

        float cx = x;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            float gw = glyphWidth(ch, capH);
            if (ch != ' ') {
                float mid = cx + gw * 0.5f;
                float t = clamp01((revealX - cx) / Math.max(1f, gw));
                int color = mid <= revealX
                    ? brightColor
                    : lerpArgb(dimColor, brightColor, t * 0.85f);
                drawGlyph(graphics, ch, cx, y, capH, color);
            }
            cx += gw + spacing;
        }
    }

    private static void drawWord(
        GuiGraphics graphics,
        String word,
        float x,
        float y,
        float capH,
        float spacing,
        int color
    ) {
        if ((color >>> 24) == 0) {
            return;
        }
        float cx = x;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            float gw = glyphWidth(ch, capH);
            if (ch != ' ') {
                drawGlyph(graphics, ch, cx, y, capH, color);
            }
            cx += gw + spacing;
        }
    }

    private static float measureWord(String word, float capH, float spacing) {
        if (word.isEmpty()) {
            return 0f;
        }
        float total = 0f;
        for (int i = 0; i < word.length(); i++) {
            total += glyphWidth(word.charAt(i), capH);
            if (i < word.length() - 1) {
                total += spacing;
            }
        }
        return total;
    }

    private static float glyphWidth(char ch, float h) {
        return switch (ch) {
            case 'I' -> h * 0.24f;
            case ' ' -> h * 0.42f;
            case 'L' -> h * 0.62f;
            case 'F', 'E' -> h * 0.66f;
            case 'C', 'T' -> h * 0.70f;
            case 'B' -> h * 0.72f;
            case 'A', 'N' -> h * 0.76f;
            default -> h * 0.66f;
        };
    }

    /**
     * Dibuja letras geométricas sólidas en mayúsculas usando únicamente formas positivas
     * (sin recortar con color de fondo) para soportar fade y resplandor radial limpios.
     */
    private static void drawGlyph(GuiGraphics g, char ch, float x, float y, float h, int color) {
        float w = glyphWidth(ch, h);
        float s = Math.max(1.2f, h * 0.19f);
        float r = Math.max(0.5f, s * 0.22f);
        switch (ch) {
            case 'F' -> {
                FabiDraw.fillRounded(g, x, y, s, h, r, color);
                FabiDraw.fillRounded(g, x, y, w, s, r, color);
                FabiDraw.fillRounded(g, x, y + (h - s) * 0.48f, w * 0.80f, s * 0.94f, r, color);
            }
            case 'A' -> {
                float topW = s * 1.15f;
                float topL = x + (w - topW) * 0.5f;
                float topR = topL + topW;
                // Pierna izquierda y derecha con inclinación simétrica
                FabiDraw.fillQuad(g, topL, y, x, y + h, x + s * 1.05f, y + h, topL + s * 0.68f, y, color);
                FabiDraw.fillQuad(g, topR - s * 0.68f, y, x + w - s * 1.05f, y + h, x + w, y + h, topR, y, color);
                // Tapa superior y barra media
                FabiDraw.fillRounded(g, topL, y, topW, s * 0.92f, r, color);
                FabiDraw.fillRounded(g, x + w * 0.18f, y + h * 0.58f, w * 0.64f, s * 0.88f, r, color);
            }
            case 'B' -> {
                float upperH = h * 0.54f;
                float lowerY = y + h * 0.46f;
                float lowerH = h - h * 0.46f;
                float bowR = Math.min(w * 0.42f, upperH * 0.50f);
                FabiDraw.strokeRounded(g, x, y, w * 0.94f, upperH, bowR, s, color);
                FabiDraw.strokeRounded(g, x, lowerY, w, lowerH, bowR * 1.05f, s, color);
                // Refuerzo del lomo izquierdo recto
                FabiDraw.fillRounded(g, x, y, s, h, r, color);
            }
            case 'I' -> {
                FabiDraw.fillRounded(g, x, y, w, h, r, color);
            }
            case 'C' -> {
                float rad = Math.min(w * 0.48f, h * 0.48f);
                // Barras superior, inferior y arco izquierdo
                FabiDraw.fillRounded(g, x, y, s, h, r, color);
                FabiDraw.fillRounded(g, x, y, w, s, r, color);
                FabiDraw.fillRounded(g, x, y + h - s, w, s, r, color);
                // Pequeños remates en las puntas derechas
                FabiDraw.fillRounded(g, x + w - s * 0.92f, y, s * 0.92f, s * 1.35f, r, color);
                FabiDraw.fillRounded(g, x + w - s * 0.92f, y + h - s * 1.35f, s * 0.92f, s * 1.35f, r, color);
                // Suavizado ligero en esquinas exteriores mediante stroke parcial
                if (rad > s) {
                    FabiDraw.fillRounded(g, x, y, s * 1.1f, s * 1.1f, r * 1.3f, color);
                    FabiDraw.fillRounded(g, x, y + h - s * 1.1f, s * 1.1f, s * 1.1f, r * 1.3f, color);
                }
            }
            case 'L' -> {
                FabiDraw.fillRounded(g, x, y, s, h, r, color);
                FabiDraw.fillRounded(g, x, y + h - s, w, s, r, color);
            }
            case 'E' -> {
                FabiDraw.fillRounded(g, x, y, s, h, r, color);
                FabiDraw.fillRounded(g, x, y, w, s, r, color);
                FabiDraw.fillRounded(g, x, y + (h - s) * 0.50f, w * 0.82f, s * 0.92f, r, color);
                FabiDraw.fillRounded(g, x, y + h - s, w, s, r, color);
            }
            case 'N' -> {
                FabiDraw.fillRounded(g, x, y, s, h, r, color);
                FabiDraw.fillRounded(g, x + w - s, y, s, h, r, color);
                FabiDraw.fillQuad(g, x + s * 0.15f, y, x + s * 0.95f, y, x + w - s * 0.15f, y + h, x + w - s * 0.95f, y + h, color);
            }
            case 'T' -> {
                FabiDraw.fillRounded(g, x, y, w, s, r, color);
                FabiDraw.fillRounded(g, x + (w - s) * 0.5f, y, s, h, r, color);
            }
            default -> {
                FabiDraw.fillRounded(g, x, y, w, h, r, color);
            }
        }
    }

    private static float clamp01(float v) {
        return v <= 0f ? 0f : (v >= 1f ? 1f : v);
    }

    private static float smooth(float t) {
        float x = clamp01(t);
        return x * x * (3f - 2f * x);
    }

    private static float easeOutCubic(float t) {
        float u = 1f - clamp01(t);
        return 1f - u * u * u;
    }

    private static int argb(float alpha, int rgb) {
        int a = Math.round(255f * clamp01(alpha));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private static int lerpArgb(int a, int b, float t) {
        float u = clamp01(t);
        int aa = (a >>> 24) & 0xFF;
        int ar = (a >>> 16) & 0xFF;
        int ag = (a >>> 8) & 0xFF;
        int ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF;
        int br = (b >>> 16) & 0xFF;
        int bg = (b >>> 8) & 0xFF;
        int bb = b & 0xFF;
        int oa = Math.round(aa + (ba - aa) * u);
        int or = Math.round(ar + (br - ar) * u);
        int og = Math.round(ag + (bg - ag) * u);
        int ob = Math.round(ab + (bb - ab) * u);
        return (oa << 24) | (or << 16) | (og << 8) | ob;
    }
}

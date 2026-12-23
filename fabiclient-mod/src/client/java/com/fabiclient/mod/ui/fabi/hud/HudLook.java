/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.hud;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Estilo visual unificado de los módulos HUD inspirado en Velo Client.
 * Sigue la configuración del módulo {@code hud_style} (fuente, fondo, acento,
 * sombra y esquinas redondeadas) con un aspecto limpio en vidrio oscuro translúcido
 * y tipografía Inter por defecto.
 */
public final class HudLook {

    private static final int PAD_X = 7;
    private static final int PAD_Y = 4;
    private static final int GLASS_BG = 0x900E1016;
    private static final int GLASS_BORDER = 0x26FFFFFF;
    private static final int GLASS_TOP_LINE = 0x22FFFFFF;
    private static final int SOLID_BG = 0xF0141418;
    private static final int SOLID_BORDER = 0x20FFFFFF;
    private static final int SHADOW_GLASS = 0x48000000;
    private static final int SHADOW_SOLID = 0x56000000;
    public static final int MUTED_TEXT = 0xFFB4B4BE;

    private static final Map<String, String> FONT_IDS = Map.of(
        "Sora", "hud_sora",
        "Space Grotesk", "hud_space_grotesk",
        "Poppins", "hud_poppins",
        "IBM Plex Sans", "hud_plex",
        "JetBrains Mono", "hud_mono",
        "Audiowide", "hud_audiowide"
    );

    private record Prepared(FormattedCharSequence ordered, int width) {}

    private static final Map<String, Component> VALUE_TEXTS = new HashMap<>();
    private static final Map<String, Component> LABEL_TEXTS = new HashMap<>();
    private static final Map<Component, Prepared> PREPARED = new IdentityHashMap<>();
    private static String preparedFont = "";

    private HudLook() {}

    private static FabiModule styleModule() {
        try {
            var registry = FabiClientMod.modules();
            return registry == null ? null : registry.get("hud_style");
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Verdadero cuando el estilo Velo del HUD está activo. */
    public static boolean on() {
        FabiModule mod = styleModule();
        return mod == null || mod.isEnabled();
    }

    public static String font() {
        FabiModule mod = styleModule();
        if (mod == null || !mod.isEnabled()) {
            return "Inter";
        }
        return mod.strOpt("font", "Inter");
    }

    public static String background() {
        FabiModule mod = styleModule();
        if (mod == null || !mod.isEnabled()) {
            return "Glass";
        }
        return mod.strOpt("background", "Glass");
    }

    public static boolean rounded() {
        FabiModule mod = styleModule();
        return mod == null || !mod.isEnabled() || mod.boolOpt("rounded", true);
    }

    public static boolean dropShadow() {
        FabiModule mod = styleModule();
        return mod == null || !mod.isEnabled() || mod.boolOpt("shadow", true);
    }

    public static boolean hasBackground() {
        return !"None".equalsIgnoreCase(background());
    }

    public static int accent() {
        FabiModule mod = styleModule();
        if (mod != null && mod.isEnabled()) {
            return mod.intOpt("accent", 0xFFE0262E) | 0xFF000000;
        }
        return FabiClientMod.config().accentColor() | 0xFF000000;
    }

    /**
     * Respeta el color propio de un módulo si el usuario lo cambió respecto a su valor por defecto;
     * de lo contrario aplica el color estilizado global.
     */
    public static int own(int value, int moduleDefault, int styled) {
        return value != moduleDefault || !on() ? value : styled;
    }

    public static int radiusFor(int h) {
        return rounded() ? Math.min(Math.max(2, h / 2), 7) : 2;
    }

    public static int padX() {
        return hasBackground() ? PAD_X : 0;
    }

    public static int padY() {
        return hasBackground() ? PAD_Y : 0;
    }

    /** Vista previa de texto en la fuente seleccionada (usada por el selector de fuente). */
    public static Component preview(String fontName, String fallback) {
        String text = fallback == null ? fontName : fallback;
        if (fontName == null) {
            return Component.literal(text);
        }
        String id = FONT_IDS.get(fontName);
        if (id != null) {
            return MenuKit.inNamedFont(text, id);
        }
        return "Inter".equals(fontName) ? MenuKit.uiBold(text) : Component.literal(text);
    }

    private static boolean fontActive() {
        return !"Minecraft".equalsIgnoreCase(font());
    }

    private static Component shared(boolean value, String s) {
        String safe = s == null ? "" : s;
        String f = font();
        if (!f.equals(preparedFont) || VALUE_TEXTS.size() + LABEL_TEXTS.size() > 2048) {
            VALUE_TEXTS.clear();
            LABEL_TEXTS.clear();
            PREPARED.clear();
            preparedFont = f;
        }
        Map<String, Component> map = value ? VALUE_TEXTS : LABEL_TEXTS;
        Component c = map.get(safe);
        if (c == null) {
            c = value ? makeValue(safe, f) : makeLabel(safe, f);
            map.put(safe, c);
            PREPARED.put(c, null);
        }
        return c;
    }

    private static Component makeValue(String s, String f) {
        return preview(f, s);
    }

    private static Component makeLabel(String s, String f) {
        return switch (f) {
            case "Inter", "Sora" -> MenuKit.ui(s);
            case "Minecraft" -> Component.literal(s);
            default -> preview(f, s);
        };
    }

    private static Component inHudFont(Component t) {
        String f = font();
        if ("Minecraft".equalsIgnoreCase(f)) {
            return t;
        }
        String id = FONT_IDS.get(f);
        return id != null ? MenuKit.inNamedFont(t, id) : MenuKit.inFont(t, false);
    }

    private static Prepared prepared(Component c) {
        if (!PREPARED.containsKey(c)) {
            return null;
        }
        Prepared p = PREPARED.get(c);
        if (p == null) {
            FormattedCharSequence ordered = c.getVisualOrderText();
            Font fontRenderer = Minecraft.getInstance().font;
            p = new Prepared(ordered, fontRenderer.width(ordered));
            PREPARED.put(c, p);
        }
        return p;
    }

    public static Component value(String s) {
        return shared(true, s);
    }

    public static Component label(String s) {
        return shared(false, s);
    }

    public static int lineHeight() {
        return "Minecraft".equalsIgnoreCase(font()) ? Minecraft.getInstance().font.lineHeight - 1 : MenuKit.H_UI;
    }

    public static int width(Component c) {
        if (c == null) return 0;
        Prepared p = prepared(c);
        return p != null ? p.width() : Minecraft.getInstance().font.width(c);
    }

    public static float exactWidth(Component c) {
        return width(c);
    }

    public static int measure(String s) {
        if (s == null || s.isEmpty()) return 0;
        return fontActive() ? width(value(s)) : Minecraft.getInstance().font.width(s);
    }

    public static int measureLabel(String s) {
        if (s == null || s.isEmpty()) return 0;
        return fontActive() ? width(label(s)) : Minecraft.getInstance().font.width(s);
    }

    public static int measure(Component c) {
        if (c == null) return 0;
        return fontActive() ? width(inHudFont(c)) : Minecraft.getInstance().font.width(c);
    }

    public static String fit(String s, int maxWidth) {
        if (s == null || s.isEmpty()) return "";
        if (measure(s) <= maxWidth) return s;
        String dots = "…";
        int dotsW = measure(dots);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            String next = out.toString() + s.charAt(i);
            if (measure(next) + dotsW > maxWidth) {
                break;
            }
            out.append(s.charAt(i));
        }
        return out.toString().stripTrailing() + dots;
    }

    public static void text(GuiGraphics gfx, Component c, int x, int y, int color) {
        Font fr = Minecraft.getInstance().font;
        boolean sh = dropShadow();
        Prepared p = prepared(c);
        if (p != null) {
            if (sh) {
                gfx.drawString(fr, p.ordered(), x, y, color, true);
            } else {
                MenuKit.textOrdered(gfx, fr, p.ordered(), x, y, color);
            }
            return;
        }
        if (sh) {
            gfx.drawString(fr, c, x, y, color, true);
        } else {
            MenuKit.text(gfx, fr, c, x, y, color);
        }
    }

    public static void draw(GuiGraphics gfx, String s, int x, int y, int color) {
        if (s == null || s.isEmpty()) return;
        if (!fontActive()) {
            gfx.drawString(Minecraft.getInstance().font, s, x, y, color, dropShadow());
            return;
        }
        text(gfx, value(s), x, y + 1, color);
    }

    public static void drawLabel(GuiGraphics gfx, String s, int x, int y, int color) {
        if (s == null || s.isEmpty()) return;
        if (!fontActive()) {
            gfx.drawString(Minecraft.getInstance().font, s, x, y, color, dropShadow());
            return;
        }
        text(gfx, label(s), x, y + 1, color);
    }

    public static void draw(GuiGraphics gfx, Component c, int x, int y, int color) {
        if (c == null) return;
        if (!fontActive()) {
            gfx.drawString(Minecraft.getInstance().font, c, x, y, color, dropShadow());
            return;
        }
        text(gfx, inHudFont(c), x, y + 1, color);
    }

    /** Dibuja un panel estilo Velo respetando la opción de fondo de {@code hud_style}. */
    public static void panel(GuiGraphics gfx, int x, int y, int w, int h) {
        if (!hasBackground()) return;
        panel(gfx, x, y, w, h, radiusFor(h));
    }

    /** Dibuja un panel estilo Velo con radio personalizado, o nada si el fondo está en None. */
    public static void panel(GuiGraphics gfx, int x, int y, int w, int h, int radius) {
        String bg = background();
        if ("None".equalsIgnoreCase(bg)) return;
        drawPanel(gfx, x, y, w, h, rounded() ? radius : Math.min(2, radius), "Solid".equalsIgnoreCase(bg));
    }

    /** Siempre dibuja un panel Velo (vidrio si {@code hud_style} tiene fondo en None). */
    public static void stylePanel(GuiGraphics gfx, int x, int y, int w, int h) {
        stylePanel(gfx, x, y, w, h, radiusFor(h));
    }

    public static void stylePanel(GuiGraphics gfx, int x, int y, int w, int h, int radius) {
        boolean solid = "Solid".equalsIgnoreCase(background());
        drawPanel(gfx, x, y, w, h, rounded() ? radius : Math.min(2, radius), solid);
    }

    /** Dibuja un panel con color personalizado pero respetando sombras, esquinas redondeadas y borde Velo. */
    public static void tintedPanel(GuiGraphics gfx, int x, int y, int w, int h, int radius, int fillColor, int borderColor) {
        int r = rounded() ? Math.max(0, Math.min(radius, Math.min(w, h) / 2)) : Math.min(2, radius);
        if ((fillColor >>> 24) > 24 && dropShadow()) {
            FabiDraw.shadow(gfx, x, y, w, h, r, 5, 2, SHADOW_GLASS);
        }
        FabiDraw.fillRounded(gfx, x, y, w, h, r, fillColor);
        if ((borderColor >>> 24) > 0) {
            FabiDraw.strokeRounded(gfx, x, y, w, h, r, borderColor);
        }
    }

    private static void drawPanel(GuiGraphics gfx, int x, int y, int w, int h, int radius, boolean solid) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (dropShadow()) {
            FabiDraw.shadow(gfx, x, y, w, h, r, 5, 2, solid ? SHADOW_SOLID : SHADOW_GLASS);
        }
        if (solid) {
            FabiDraw.fillRounded(gfx, x, y, w, h, r, SOLID_BG);
            FabiDraw.strokeRounded(gfx, x, y, w, h, r, SOLID_BORDER);
        } else {
            FabiDraw.fillRounded(gfx, x, y, w, h, r, GLASS_BG);
            if (w > r * 2 + 4 && h > 6) {
                gfx.fill(x + r + 1, y + 1, x + w - r - 1, y + 2, GLASS_TOP_LINE);
            }
            FabiDraw.strokeRounded(gfx, x, y, w, h, r, GLASS_BORDER);
        }
    }

    public static int statWidth(String val, String unit) {
        return statWidth(val, unit, hasBackground());
    }

    public static int statWidth(String val, String unit, boolean withPanel) {
        int w = width(value(val));
        if (unit != null && !unit.isEmpty()) {
            w += 3 + width(label(unit));
        }
        return w + (withPanel ? PAD_X * 2 : 0);
    }

    public static int statHeight() {
        return statHeight(hasBackground());
    }

    public static int statHeight(boolean withPanel) {
        return lineHeight() + (withPanel ? PAD_Y * 2 : 0);
    }

    /** Dibuja un indicador estilo Velo ("247 FPS", "18 ms"): valor en negrita y unidad atenuada. */
    public static void stat(GuiGraphics gfx, int x, int y, String val, String unit, int valColor) {
        stat(gfx, x, y, val, unit, valColor, hasBackground());
    }

    public static void stat(GuiGraphics gfx, int x, int y, String val, String unit, int valColor, boolean drawBg) {
        int w = statWidth(val, unit, drawBg);
        int h = statHeight(drawBg);
        if (drawBg) {
            stylePanel(gfx, x, y, w, h, radiusFor(h));
        }
        int tx = x + (drawBg ? PAD_X : 0);
        int ty = y + (drawBg ? PAD_Y : 0) + (fontActive() ? 1 : 0);
        Component v = value(val);
        text(gfx, v, tx, ty, valColor);
        if (unit != null && !unit.isEmpty()) {
            text(gfx, label(unit), tx + width(v) + 3, ty, on() ? MUTED_TEXT : valColor);
        }
    }

    public static int lineWidth(String s) {
        return width(value(s)) + padX() * 2;
    }

    public static void line(GuiGraphics gfx, int x, int y, String s, int color) {
        Component t = value(s);
        int w = width(t) + padX() * 2;
        int h = statHeight();
        panel(gfx, x, y, w, h);
        text(gfx, t, x + padX(), y + padY() + (fontActive() ? 1 : 0), color);
    }

    /**
     * Separa cadenas como "247 FPS", "18 ms" o "Combo: 5" en par {valor, unidad} para
     * dar jerarquía visual al estilo Velo.
     */
    public static String[] splitStat(String raw) {
        if (raw == null || raw.isEmpty()) return new String[] { "", "" };
        int colon = raw.indexOf(':');
        if (colon > 0 && colon < raw.length() - 1) {
            String left = raw.substring(0, colon).trim();
            String right = raw.substring(colon + 1).trim();
            if (!left.isEmpty() && !right.isEmpty()) {
                return new String[] { right, left };
            }
        }
        int sp = raw.lastIndexOf(' ');
        if (sp > 0 && sp < raw.length() - 1) {
            String left = raw.substring(0, sp).trim();
            String right = raw.substring(sp + 1).trim();
            if (right.length() <= 8) {
                return new String[] { left, right };
            }
        }
        return new String[] { raw, "" };
    }
}

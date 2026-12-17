/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.menu;

import java.util.Calendar;
import java.util.Objects;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.EdgeShade;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.visual.menu.MenuLogo;
import net.millida.core.hud.visual.menu.MenuSnow;
import net.millida.core.hud.visual.menu.MenuSnowMode;
import net.millida.core.hud.visual.menu.MenuVariant;
import net.millida.core.hud.visual.menu.MenuWordmark;

public final class MenuStyle {
    public static final int FADE_MS = 700;
    public static final int CARD_HEIGHT = 26;
    static final int CARD_MARGIN = 4;
    static final int GREEN = -10826138;
    static final int DARK = -16051698;
    static final int CARD_HOVER_FILL = -433578213;
    static final int CARD_HOVER_EDGE = 1509421546;
    static final String EDITION = "Minecraft \u00b7 Java Edition";
    public static final int ICON_BUTTON = 20;
    public static final int ICON_GAP = 4;
    public static final int ON_GREEN = -15853045;

    private MenuStyle() {
    }

    public static boolean enabled() {
        ModuleState state = HudHooks.state("menu_style");
        return state != null && HudHooks.active("menu_style") && !state.bool("classic");
    }

    public static boolean cardShown() {
        ModuleState state = HudHooks.state("menu_style");
        return state != null && state.bool("card");
    }

    public static boolean snowing(Calendar now) {
        ModuleState state = HudHooks.state("menu_style");
        MenuSnowMode mode = state == null ? MenuSnowMode.DECEMBER : MenuSnowMode.of(state.text("snow"));
        return mode.snowing(now.get(2));
    }

    static boolean snowOn(Kind kind) {
        return kind == Kind.TITLE;
    }

    public static Layout layout(Kind kind, int width, int height, boolean card, int cardWidth) {
        int cw = card && cardWidth > 0 && width >= cardWidth + 8 ? cardWidth : 0;
        int ch = MenuVariant.current().cardHeight;
        return new Layout(width - cw - 4, 4, cw, cw > 0 ? ch : 0);
    }

    public static int iconX(int index) {
        return 4 + index * 24;
    }

    public static int iconY() {
        return 4;
    }

    public static boolean iconsFit(int count, int width) {
        return width >= MenuStyle.iconX(count) + 160;
    }

    public static int cardWidth(HudCanvas canvas, Account account) {
        int text = canvas.textWidth(account.name);
        return Math.max(56, Math.min(150, MenuVariant.current().cardHeight + text + 6 + (account.plus ? 30 : 0)));
    }

    public static Layout paint(HudCanvas canvas, Kind kind, int width, int height, long millis, Account account, String gameVersion, boolean snow) {
        return MenuStyle.paint(canvas, kind, width, height, millis, account, gameVersion, snow, false, -1, -1);
    }

    public static Layout paint(HudCanvas canvas, Kind kind, int width, int height, long millis, Account account, String gameVersion, boolean snow, boolean cardClickable, int mouseX, int mouseY) {
        if (canvas == null || width <= 0 || height <= 0) {
            return null;
        }
        if (kind != Kind.LOADING) {
            MenuStyle.vignette(canvas, width, height);
        }
        if (snow && MenuStyle.snowOn(kind)) {
            MenuSnow.paint(canvas, width, height, millis, 1.0f);
        }
        boolean showCard = account != null && account.signedIn && kind != Kind.LOADING && MenuStyle.cardShown();
        Layout at = MenuStyle.layout(kind, width, height, showCard, showCard ? MenuStyle.cardWidth(canvas, account) : 0);
        if (at.cardWidth > 0) {
            MenuStyle.card(canvas, at, account, cardClickable && at.insideCard(mouseX, mouseY));
        }
        if (kind != Kind.LOADING) {
            MenuStyle.footer(canvas, width, height, gameVersion);
        }
        return at;
    }

    public static float fade(long sinceMillis) {
        float t = Math.max(0.0f, Math.min(1.0f, (float)sinceMillis / 700.0f));
        return 1.0f - (1.0f - t) * (1.0f - t);
    }

    public static void logoGlow(HudCanvas canvas, int width, float alpha) {
        Objects.requireNonNull(MenuVariant.current());
        int strength = 0;
        if (alpha <= 0.0f || strength <= 0) {
            return;
        }
        int left = (width - 256) / 2;
        int top = 30;
        int right = left + 256;
        int bottom = top + 44;
        for (int i = 5; i >= 1; --i) {
            int a = Math.round((float)(20 + (5 - i) * 4) * alpha * (strength >= 2 ? 1.4f : 1.0f));
            canvas.fill(left - i * 4, top - i * 2, right + i * 4, bottom + i * 2, a << 24);
        }
        canvas.fill(left + 12, bottom + 5, right - 12, bottom + 6, MenuLogo.withAlpha(-10826138, (strength >= 2 ? 0.8f : 0.5f) * alpha));
        canvas.fill(left + 28, bottom + 6, right - 28, bottom + 7, MenuLogo.withAlpha(-10826138, (strength >= 2 ? 0.45f : 0.25f) * alpha));
    }

    static void vignette(HudCanvas canvas, int width, int height) {
        Objects.requireNonNull(MenuVariant.current());
        int strength = 2;
        if (strength <= 0) {
            return;
        }
        float depth = (float)Math.max(2, Math.min(width, height) / 48) * 8.0f;
        EdgeShade.paint(canvas, 0.0f, 0.0f, width, height, depth, 0, MenuStyle.vignetteEdge(strength));
    }

    static int vignetteEdge(int strength) {
        return Math.round(58.0f * (strength >= 2 ? 1.5f : 1.0f));
    }

    static void frame(HudCanvas canvas, int x, int y, int right, int bottom, int fill) {
        canvas.fill(x + 1, y, right - 1, bottom, -16051698);
        canvas.fill(x, y + 1, right, bottom - 1, -16051698);
        canvas.fill(x + 2, y + 1, right - 2, bottom - 1, fill);
        canvas.fill(x + 1, y + 2, right - 1, bottom - 2, fill);
        canvas.fill(x + 2, y + 1, right - 2, y + 2, -12821950);
        canvas.fill(x + 1, y + 2, x + 2, bottom - 2, -12821950);
        canvas.fill(x + 2, bottom - 2, right - 2, bottom - 1, -16447482);
        canvas.fill(right - 2, y + 2, right - 1, bottom - 2, -16447482);
    }

    public static int[] faceRect(Layout at) {
        if (at == null || at.cardWidth <= 0) {
            return null;
        }
        int head = at.cardHeight - 6;
        return new int[]{at.cardX + 4, at.cardY + 3, head};
    }

    public static void faceBlock(HudCanvas canvas, int[] face) {
        if (face == null) {
            return;
        }
        canvas.fill(face[0] - 1, face[1] - 1, face[0] + face[2] + 1, face[1] + face[2] + 1, -16051698);
    }

    static void card(HudCanvas canvas, Layout at, Account account, boolean hover) {
        int x = at.cardX;
        int y = at.cardY;
        int right = x + at.cardWidth;
        int bottom = y + at.cardHeight;
        int fill = hover ? -433578213 : 0x66000000;
        canvas.fill(x + 1, y, right - 1, bottom, fill);
        canvas.fill(x, y + 1, right, bottom - 1, fill);
        if (hover) {
            canvas.fill(x + 1, y, right - 1, y + 1, 1509421546);
            canvas.fill(x + 1, bottom - 1, right - 1, bottom, 1509421546);
            canvas.fill(x, y + 1, x + 1, bottom - 1, 1509421546);
            canvas.fill(right - 1, y + 1, right, bottom - 1, 1509421546);
        }
        int[] face = MenuStyle.faceRect(at);
        MenuStyle.faceBlock(canvas, face);
        int tx = face[0] + face[2] + 5;
        int ty = y + (at.cardHeight - 8) / 2;
        canvas.text(account.name, tx + 1, ty + 1, -15065316);
        canvas.text(account.name, tx, ty, -1);
        if (account.plus) {
            String plus = "PLUS";
            int pw = canvas.textWidth(plus);
            int px = right - pw - 7;
            canvas.fill(px - 2, ty - 1, px + pw + 2, ty + 9, -2051510);
            canvas.text(plus, px, ty, -15068155);
        }
    }

    public static void smallLabel(HudCanvas canvas, String text, int centerX, int top, float alpha) {
        float scale = 0.75f;
        int width = Math.round((float)canvas.textWidth(text) * scale);
        canvas.push();
        canvas.translate((float)centerX - (float)width / 2.0f, top);
        canvas.scale(scale);
        canvas.text(text, 1, 1, MenuLogo.withAlpha(-15065316, alpha));
        canvas.text(text, 0, 0, MenuLogo.withAlpha(-570425345, alpha));
        canvas.pop();
    }

    static void footer(HudCanvas canvas, int width, int height, String gameVersion) {
        String text = "Minecraft " + (gameVersion == null ? "" : gameVersion) + " \u00b7 Millida Client";
        canvas.text(text, 5, height - 11, 0x66000000);
        canvas.text(text, 4, height - 12, -1275068417);
        int cell = 1;
        MenuLogo.wordmark(canvas, width - MenuWordmark.width(cell) - 6, height - MenuWordmark.height(cell) - 6, cell, 0.28f);
    }

    public static void plate(HudCanvas canvas, int x, int y, int width, int height, boolean hover, boolean active, float alpha) {
        int ringColor = MenuLogo.withAlpha(hover ? -9738399 : -12962512, alpha);
        int fill = MenuLogo.withAlpha(hover ? -433578213 : -871100659, alpha);
        int cut = Math.min(5, Math.min(width, height) / 3);
        int ring = 1;
        for (int r = 0; r < height; ++r) {
            int edge = Math.min(r, height - 1 - r);
            int inset = Math.max(0, cut - edge);
            int left = x + inset;
            int right = x + width - inset;
            int top = y + r;
            if (edge < ring) {
                canvas.fill(left, top, right, top + 1, ringColor);
                continue;
            }
            canvas.fill(left, top, left + ring, top + 1, ringColor);
            canvas.fill(right - ring, top, right, top + 1, ringColor);
            canvas.fill(left + ring, top, right - ring, top + 1, fill);
        }
    }

    public static void label(HudCanvas canvas, String text, int centerX, int top, boolean active, float alpha) {
        MenuStyle.label(canvas, text, null, centerX - 100, top - 6, 200, 20, active, alpha);
    }

    public static void label(HudCanvas canvas, String text, String icon, int x, int y, int width, int height, boolean active, float alpha) {
        MenuStyle.label(canvas, text, icon, x, y, width, height, alpha, active ? -1 : -7695475);
    }

    public static String smallIcon(String key) {
        if (key == null) {
            return null;
        }
        if (key.contains("eedback")) {
            return "msg";
        }
        if (key.contains("eportBugs") || key.contains("bug")) {
            return "alert";
        }
        if (key.contains("layerReporting") || key.contains("report")) {
            return "flag";
        }
        if (key.contains("server_links") || key.contains("link")) {
            return "link";
        }
        if (key.contains("social")) {
            return "users";
        }
        return "info";
    }

    public static void label(HudCanvas canvas, String text, String icon, int x, int y, int width, int height, float alpha, int ink) {
        float iconWidth;
        float textWidth;
        float size = Math.max(6.0f, Math.min(9.0f, (float)height * 0.45f));
        float iconSize = Math.max(8.0f, Math.min(12.0f, (float)height * 0.55f));
        int colour = MenuLogo.withAlpha(ink, alpha);
        float room = (float)width - 8.0f;
        String words = text == null ? "" : text;
        float f = textWidth = words.isEmpty() ? 0.0f : Type.width(canvas, words, Type.Face.BOLD, size);
        float f2 = icon == null ? 0.0f : (iconWidth = iconSize + (words.isEmpty() ? 0.0f : 4.0f));
        if (icon != null && textWidth + iconWidth > room && (float)width <= (float)height * 2.5f) {
            words = "";
            textWidth = 0.0f;
            iconWidth = iconSize = Math.max(8.0f, Math.min(16.0f, (float)Math.min(width, height) * 0.7f));
        }
        if (icon != null && !words.isEmpty() && textWidth + iconWidth > room) {
            icon = null;
            iconWidth = 0.0f;
        }
        if (textWidth > room) {
            words = Type.fit(canvas, words, Type.Face.BOLD, size, room);
            textWidth = Type.width(canvas, words, Type.Face.BOLD, size);
        }
        float left = (float)x + ((float)width - textWidth - iconWidth) / 2.0f;
        float middle = (float)y + (float)height / 2.0f;
        if (icon != null) {
            PxArt.icon(canvas, icon, Math.round(left), Math.round(middle - iconSize / 2.0f), iconSize, true, colour);
        }
        if (!words.isEmpty()) {
            float top = middle - Type.figureMiddle(canvas, Type.Face.BOLD, size);
            Type.draw(canvas, words, left + iconWidth, top + 0.5f, Type.Face.BOLD, size, MenuLogo.withAlpha(-1728053248, alpha));
            Type.draw(canvas, words, left + iconWidth, top, Type.Face.BOLD, size, colour);
        }
    }

    public static void caption(HudCanvas canvas, String text, float centreX, float middle, float room, boolean title, int colour) {
        if (text == null || text.isEmpty()) {
            return;
        }
        Type.Face face = title ? Type.Face.BOLD : Type.Face.REGULAR;
        float size = title ? 9.0f : 7.5f;
        String words = text.replace('\u202f', ' ').replace('\u00a0', ' ').replace('\u2007', ' ');
        if (room > 0.0f && Type.width(canvas, words, face, size) > room) {
            words = Type.fit(canvas, words, face, size, room);
        }
        float width = Type.width(canvas, words, face, size);
        float top = middle - Type.figureMiddle(canvas, face, size);
        int ink = colour >>> 24 == 0 ? colour | 0xFF000000 : colour;
        Type.draw(canvas, words, centreX - width / 2.0f, top, face, size, title ? -1 : ink);
    }

    public static void hover(HudCanvas canvas, int x, int y, int width, int height) {
        canvas.fill(x - 1, y - 1, x + width + 1, y, -10826138);
        canvas.fill(x - 1, y + height, x + width + 1, y + height + 1, -10826138);
        canvas.fill(x - 1, y, x, y + height, -10826138);
        canvas.fill(x + width, y, x + width + 1, y + height, -10826138);
    }

    public static void tab(HudCanvas canvas, int x, int y, int width, int height, boolean chosen, boolean hover, float alpha) {
        if (!chosen) {
            MenuStyle.plate(canvas, x, y, width, height, hover, true, alpha);
            return;
        }
        int ringColor = MenuLogo.withAlpha(-13665758, alpha);
        int fill = MenuLogo.withAlpha(hover ? -9512071 : -10826138, alpha);
        int sole = MenuLogo.withAlpha(-12674512, alpha);
        int cut = Math.min(5, Math.min(width, height) / 3);
        for (int r = 0; r < height; ++r) {
            int edge = Math.min(r, height - 1 - r);
            int inset = Math.max(0, cut - edge);
            int left = x + inset;
            int right = x + width - inset;
            int top = y + r;
            if (edge < 1) {
                canvas.fill(left, top, right, top + 1, ringColor);
                continue;
            }
            canvas.fill(left, top, left + 1, top + 1, ringColor);
            canvas.fill(right - 1, top, right, top + 1, ringColor);
            canvas.fill(left + 1, top, right - 1, top + 1, r >= height - 3 ? sole : fill);
        }
    }

    public static void accent(HudCanvas canvas, int x, int y, int width, int height) {
        canvas.fill(x, y + height - 2, x + width, y + height, -10826138);
        canvas.fill(x, y, x + 2, y + 2, -10826138);
        canvas.fill(x + width - 2, y, x + width, y + 2, -10826138);
    }

    public static enum Kind {
        TITLE,
        PAUSE,
        LOADING;

    }

    public static final class Layout {
        public final int cardX;
        public final int cardY;
        public final int cardWidth;
        public final int cardHeight;

        Layout(int cardX, int cardY, int cardWidth, int cardHeight) {
            this.cardX = cardX;
            this.cardY = cardY;
            this.cardWidth = cardWidth;
            this.cardHeight = cardHeight;
        }

        public boolean insideCard(int x, int y) {
            return this.cardWidth > 0 && x >= this.cardX && x < this.cardX + this.cardWidth && y >= this.cardY && y < this.cardY + this.cardHeight;
        }
    }

    public static final class Account {
        public final String name;
        public final boolean plus;
        public final boolean signedIn;

        public Account(String name, boolean plus, boolean signedIn) {
            this.name = name == null || name.isEmpty() ? "Player" : name;
            this.plus = plus;
            this.signedIn = signedIn;
        }
    }
}


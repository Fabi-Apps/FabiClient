/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.class_1068
 *  net.minecraft.class_10799
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_342
 *  net.minecraft.class_344
 *  net.minecraft.class_347
 *  net.minecraft.class_364
 *  net.minecraft.class_3928
 *  net.minecraft.class_4069
 *  net.minecraft.class_412
 *  net.minecraft.class_4286
 *  net.minecraft.class_433
 *  net.minecraft.class_435
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_7532
 *  net.minecraft.class_8209
 *  net.minecraft.class_8662
 *  net.minecraft.class_8685
 */
package net.millida.mod.ui;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.visual.menu.MenuStyle;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.millida.mod.ui.ButtonIcons;
import net.millida.mod.ui.MenuTitleWidgets;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_1068;
import net.minecraft.class_10799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_344;
import net.minecraft.class_347;
import net.minecraft.class_364;
import net.minecraft.class_3928;
import net.minecraft.class_4069;
import net.minecraft.class_412;
import net.minecraft.class_4286;
import net.minecraft.class_433;
import net.minecraft.class_435;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_7532;
import net.minecraft.class_8209;
import net.minecraft.class_8662;
import net.minecraft.class_8685;

public final class MenuStyleDraw {
    private static final ScreenPaint PAINT = new ScreenPaint();
    private static Supplier<class_8685> lookup;
    private static boolean failed;
    private static long titleOpened;
    private static class_332 current;
    private static Consumer<class_437> accounts;
    private static MenuStyle.Layout cardAt;
    private static class_437 cardScreen;
    public static volatile Predicate<class_437> styled;
    private static class_339 rowName;
    private static final int BUTTON_HEIGHT = 20;
    private static final int TAB_HEIGHT = 18;

    private MenuStyleDraw() {
    }

    public static MenuStyle.Kind kind(class_437 screen) {
        if (screen instanceof class_442) {
            return MenuStyle.Kind.TITLE;
        }
        if (screen instanceof class_433) {
            return MenuStyle.Kind.PAUSE;
        }
        if (screen instanceof class_3928 || screen instanceof class_412 || screen instanceof class_435) {
            return MenuStyle.Kind.LOADING;
        }
        return null;
    }

    public static boolean replacesLogo() {
        return !failed && Millida.started() && MenuStyle.enabled();
    }

    static boolean sprite(String id, int x, int y, int size) {
        class_332 graphics = current;
        if (graphics == null) {
            return false;
        }
        try {
            PAINT.flush();
            graphics.method_52706(class_10799.field_56883, Compat.id("minecraft", id), x, y, size, size);
            return true;
        }
        catch (LinkageError | RuntimeException missing) {
            return false;
        }
    }

    private static String nick(class_310 client) {
        String stand = System.getProperty("millida.menuNick");
        return stand == null || stand.isEmpty() ? client.method_1548().method_1676() : stand;
    }

    static void open(class_437 screen) {
        class_310.method_1551().method_1507(screen);
    }

    public static void accounts(Consumer<class_437> open) {
        accounts = open;
    }

    public static boolean cardClick(class_437 screen, double mouseX, double mouseY) {
        Consumer<class_437> open = accounts;
        MenuStyle.Layout at = cardAt;
        if (open == null || at == null || screen != cardScreen || MenuStyleDraw.kind(screen) != MenuStyle.Kind.PAUSE || !MenuStyleDraw.replacesLogo() || !at.insideCard((int)mouseX, (int)mouseY)) {
            return false;
        }
        open.accept(screen);
        return true;
    }

    public static int cardBottom(class_437 screen) {
        MenuStyle.Layout at = cardAt;
        if (at == null || screen != cardScreen || at.cardWidth <= 0) {
            return 0;
        }
        return at.cardY + at.cardHeight;
    }

    public static float fade() {
        return MenuStyle.fade(System.currentTimeMillis() - titleOpened);
    }

    public static List<class_339> icons(class_437 screen, List<class_339> all, int width, int height) {
        MenuStyle.Kind kind = MenuStyleDraw.kind(screen);
        if (kind == null || !MenuStyleDraw.replacesLogo()) {
            return new ArrayList<class_339>();
        }
        try {
            if (kind == MenuStyle.Kind.TITLE) {
                titleOpened = System.currentTimeMillis();
                return MenuTitleWidgets.arrange(screen, all, width, height);
            }
        }
        catch (LinkageError | RuntimeException broken) {
            MenuStyleDraw.fail(broken);
        }
        return new ArrayList<class_339>();
    }

    private static void fail(Throwable broken) {
        failed = true;
        Millida.platform().logger().warn("FabiClient menu style is off: " + String.valueOf(broken));
    }

    public static void logoGlow(class_332 graphics, int width) {
        if (!MenuStyleDraw.replacesLogo()) {
            return;
        }
        try {
            MenuStyle.logoGlow(PAINT.bind(graphics, class_310.method_1551().field_1772), width, MenuStyleDraw.fade());
            PAINT.flush();
        }
        catch (LinkageError | RuntimeException broken) {
            MenuStyleDraw.fail(broken);
        }
    }

    static boolean vanillaMenu() {
        if (!MenuStyleDraw.replacesLogo()) {
            return false;
        }
        class_310 client = class_310.method_1551();
        class_437 screen = client.field_1755;
        return screen != null && (client.field_1687 == null || styled.test(screen)) && MenuStyleDraw.kind(screen) == null && !screen.getClass().getSimpleName().equals("MenuScreen");
    }

    public static void worldRow(class_339 name) {
        rowName = name;
    }

    public static boolean caption(class_339 widget, class_332 graphics) {
        if (!MenuStyleDraw.vanillaMenu()) {
            return false;
        }
        try {
            boolean title;
            boolean row;
            class_310 client = class_310.method_1551();
            boolean bl = row = rowName != null;
            if (!row && !MenuStyleDraw.onScreen(client.field_1755, widget)) {
                return false;
            }
            String text = widget.method_25369().getString().replace('\u202f', ' ').replace('\u00a0', ' ');
            title = row ? widget == rowName : text.equals(client.field_1755.method_25440().getString());
            if (row) {
                PAINT.bind(graphics, client.field_1772);
                Type.Face face = title ? Type.Face.BOLD : Type.Face.REGULAR;
                float size = title ? 9.0f : 7.5f;
                float lineWidth = Math.min((float)widget.method_25368() + 8.0f, Type.width(PAINT, text, face, size));
                MenuStyle.caption(PAINT, text, (float)widget.method_46426() + lineWidth / 2.0f, (float)widget.method_46427() + (float)widget.method_25364() / 2.0f, (float)widget.method_25368() + 8.0f, title, -6314334);
                PAINT.flush();
                return true;
            }
            PAINT.bind(graphics, client.field_1772);
            float room = (float)Math.max(widget.method_25368(), client.field_1772.method_1727(text)) + 8.0f;
            float width = title ? 0.0f : Math.min(room, Type.width(PAINT, text, Type.Face.REGULAR, 7.5f));
            float centre = title ? (float)widget.method_46426() + (float)widget.method_25368() / 2.0f : (float)widget.method_46426() + width / 2.0f;
            MenuStyle.caption(PAINT, text, centre, (float)widget.method_46427() + (float)widget.method_25364() / 2.0f, room, title, -3748664);
            PAINT.flush();
            return true;
        }
        catch (LinkageError | RuntimeException broken) {
            MenuStyleDraw.fail(broken);
            return false;
        }
    }

    public static boolean title(class_332 graphics, class_327 font, class_2561 text, int x, int y) {
        if (text == null || !MenuStyleDraw.vanillaMenu()) {
            return false;
        }
        try {
            class_437 screen = class_310.method_1551().field_1755;
            String words = text.getString();
            if (!words.equals(screen.method_25440().getString())) {
                return false;
            }
            PAINT.bind(graphics, font);
            float f = x;
            float f2 = y;
            Objects.requireNonNull(font);
            MenuStyle.caption(PAINT, words, f, f2 + 9.0f / 2.0f, (float)screen.field_22789 - 16.0f, true, -1);
            PAINT.flush();
            return true;
        }
        catch (LinkageError | RuntimeException broken) {
            MenuStyleDraw.fail(broken);
            return false;
        }
    }

    public static boolean slider(class_339 widget, class_332 graphics, double value) {
        if (!MenuStyleDraw.replacesLogo()) {
            return false;
        }
        class_310 client = class_310.method_1551();
        class_437 screen = client.field_1755;
        if (screen == null || !styled.test(screen) || !MenuStyleDraw.onScreen(screen, widget)) {
            return false;
        }
        try {
            PAINT.bind(graphics, client.field_1772);
            int x = widget.method_46426();
            int y = widget.method_46427();
            int w = widget.method_25368();
            int h = widget.method_25364();
            boolean hot = widget.method_25367() && widget.field_22763;
            MenuStyle.plate(PAINT, x, y, w, h, hot, widget.field_22763, 1.0f);
            int handle = 6;
            int hx = x + 3 + (int)Math.round(Math.max(0.0, Math.min(1.0, value)) * (double)(w - 6 - handle));
            PAINT.fill(hx, y + 3, hx + handle, y + h - 3, hot ? -527894 : -4607318);
            PAINT.fill(hx, y + h - 4, hx + handle, y + h - 3, -9738399);
            MenuStyle.label((HudCanvas)PAINT, widget.method_25369().getString(), null, x, y, w, h, 1.0f, widget.field_22763 ? -1 : -7695475);
            PAINT.flush();
            return true;
        }
        catch (LinkageError | RuntimeException broken) {
            MenuStyleDraw.fail(broken);
            return false;
        }
    }

    public static boolean plate(class_339 widget, class_332 graphics) {
        boolean menuContext;
        if (!MenuStyleDraw.replacesLogo()) {
            return false;
        }
        class_310 client = class_310.method_1551();
        class_437 screen = client.field_1755;
        MenuStyle.Kind kind = screen == null ? null : MenuStyleDraw.kind(screen);
        boolean bl = menuContext = screen != null && (client.field_1687 == null || styled.test(screen)) && kind == null && !screen.getClass().getSimpleName().equals("MenuScreen");
        if (kind != MenuStyle.Kind.TITLE && kind != MenuStyle.Kind.PAUSE && !menuContext) {
            return false;
        }
        if (!(widget instanceof class_8209) && !MenuStyleDraw.onScreen(screen, widget)) {
            return false;
        }
        if (widget instanceof class_4286 || widget instanceof class_8662 || widget instanceof class_344 || widget instanceof class_347 || widget instanceof class_342) {
            return false;
        }
        try {
            int ink;
            boolean chosen;
            boolean tab = widget instanceof class_8209;
            boolean bl2 = chosen = tab && ((class_8209)widget).method_49611();
            boolean hot = kind == MenuStyle.Kind.TITLE ? MenuTitleWidgets.hot(widget) || widget.method_25370() : widget.method_25367();
            float alpha = 1.0f;
            PAINT.bind(graphics, client.field_1772);
            int x = widget.method_46426();
            int y = widget.method_46427();
            int w = widget.method_25368();
            int h = widget.method_25364();
            if (tab) {
                ++x;
                w -= 2;
                y += (h - 18) / 2;
                h = 18;
            }
            if (tab) {
                MenuStyle.tab(PAINT, x, y, w, h, chosen, hot && widget.field_22763, alpha);
            } else {
                MenuStyle.plate(PAINT, x, y, w, h, hot && widget.field_22763, widget.field_22763, alpha);
            }
            String label = widget.method_25369().getString();
            ink = chosen ? -15853045 : widget.field_22763 ? -1 : -7695475;
            if (tab) {
                MenuStyle.label((HudCanvas)PAINT, label, null, x, y + (h - 20) / 2, w, 20, alpha, ink);
            } else {
                MenuStyle.label((HudCanvas)PAINT, label, kind != MenuStyle.Kind.TITLE ? ButtonIcons.of(widget) : null, x, y, w, h, alpha, ink);
            }
            PAINT.flush();
            return true;
        }
        catch (LinkageError | RuntimeException broken) {
            MenuStyleDraw.fail(broken);
            return false;
        }
    }

    public static boolean field(class_332 graphics, int x, int y, int width, int height, boolean hot, String icon, String hint) {
        if (!MenuStyleDraw.replacesLogo()) {
            return false;
        }
        try {
            class_310 client = class_310.method_1551();
            PAINT.bind(graphics, client.field_1772);
            MenuStyle.plate(PAINT, x, y, width, height, hot, true, 1.0f);
            float iconSize = Math.max(8.0f, Math.min(12.0f, (float)height * 0.55f));
            PxArt.icon(PAINT, icon, x + 7, Math.round((float)y + ((float)height - iconSize) / 2.0f), iconSize, true, -3748664);
            if (hint != null && !hint.isEmpty()) {
                Type.Face face = Type.Face.BOLD;
                float size = Math.max(6.0f, Math.min(9.0f, (float)height * 0.45f));
                float left = (float)(x + 7) + iconSize + 6.0f;
                String words = Type.fit(PAINT, hint, face, size, (float)(x + width - 6) - left);
                float top = (float)y + (float)height / 2.0f - Type.figureMiddle(PAINT, face, size);
                Type.draw(PAINT, words, left, top + 0.5f, face, size, -1728053248);
                Type.draw(PAINT, words, left, top, face, size, -4607318);
            }
            PAINT.flush();
            return true;
        }
        catch (LinkageError | RuntimeException broken) {
            MenuStyleDraw.fail(broken);
            return false;
        }
    }

    public static void draw(class_437 screen, class_332 graphics, int mouseX, int mouseY) {
        MenuStyle.Kind kind = MenuStyleDraw.kind(screen);
        if (kind == null || !MenuStyleDraw.replacesLogo()) {
            return;
        }
        class_310 client = class_310.method_1551();
        current = graphics;
        try {
            class_8685 skin;
            MenuStyle.Layout at;
            boolean snow = MenuStyle.snowing(Calendar.getInstance());
            MenuStyle.Account account = new MenuStyle.Account(MenuStyleDraw.nick(client), MenuStyleDraw.plus(), MenuStyleDraw.signedIn());
            boolean clickable = kind == MenuStyle.Kind.PAUSE && accounts != null;
            cardAt = at = MenuStyle.paint(PAINT.bind(graphics, client.field_1772), kind, screen.field_22789, screen.field_22790, System.currentTimeMillis(), account, Millida.platform().gameVersion(), snow, clickable, mouseX, mouseY);
            cardScreen = screen;
            if (kind == MenuStyle.Kind.TITLE) {
                MenuTitleWidgets.paintOver(PAINT, screen, mouseX, mouseY, MenuStyleDraw.fade());
            }
            PAINT.flush();
            int[] face = MenuStyle.faceRect(at);
            class_8685 class_86852 = skin = face == null ? null : MenuStyleDraw.skin(client);
            if (skin != null) {
                class_7532.method_52722((class_332)graphics, (class_8685)skin, (int)face[0], (int)face[1], (int)face[2]);
            }
        }
        catch (LinkageError | RuntimeException broken) {
            MenuStyleDraw.fail(broken);
        }
    }

    private static boolean plus() {
        try {
            return Millida.core().plus().active();
        }
        catch (RuntimeException absent) {
            return false;
        }
    }

    private static boolean signedIn() {
        if (System.getProperty("millida.menuNick") != null) {
            return true;
        }
        try {
            String token = Millida.settings().token();
            return token != null && !token.isEmpty();
        }
        catch (RuntimeException absent) {
            return false;
        }
    }

    private static class_8685 skin(class_310 client) {
        try {
            class_8685 skin;
            if (client.field_1724 != null) {
                return client.field_1724.method_52814();
            }
            if (lookup == null) {
                lookup = client.method_1582().method_73544(client.method_53462(), false);
            }
            class_8685 base = (skin = lookup.get()) != null ? skin : class_1068.method_52854((GameProfile)client.method_53462());
            return Millida.started() && base != null ? Millida.skins().apply(client.method_53462(), base) : base;
        }
        catch (RuntimeException absent) {
            return null;
        }
    }

    static boolean onScreen(class_437 screen, class_339 widget) {
        return screen != null && MenuStyleDraw.within(screen.method_25396(), widget, 0);
    }

    private static boolean within(List<? extends class_364> list, class_339 widget, int depth) {
        for (class_364 class_3642 : list) {
            if (class_3642 == widget) {
                return true;
            }
            if (depth >= 4 || !(class_3642 instanceof class_4069) || !MenuStyleDraw.within(((class_4069)class_3642).method_25396(), widget, depth + 1)) continue;
            return true;
        }
        return false;
    }

    static {
        styled = screen -> false;
    }
}


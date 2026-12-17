/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2588
 *  net.minecraft.class_339
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_7417
 *  net.minecraft.class_7919
 *  net.minecraft.class_8662
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.menu.MenuIcons;
import net.millida.core.hud.visual.menu.TitleLayout;
import net.millida.core.menu.MenuLang;
import net.millida.mod.ui.HudScreen;
import net.millida.mod.ui.MenuStyleDraw;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_339;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_7417;
import net.minecraft.class_7919;
import net.minecraft.class_8662;

final class MenuTitleWidgets {
    private static final List<Slot> SLOTS = new ArrayList<Slot>();
    private static class_437 arranged;
    private static class_339 hovering;

    private MenuTitleWidgets() {
    }

    private static String key(class_339 widget) {
        class_7417 contents = widget.method_25369().method_10851();
        return contents instanceof class_2588 ? ((class_2588)contents).method_11022() : "";
    }

    private static void place(class_339 widget, int x, int y, int width, int height) {
        widget.method_46421(x);
        widget.method_46419(y);
        widget.method_25358(width);
        widget.method_53533(height);
    }

    private static void square(class_339 widget, String tip, int x, int y, int size) {
        MenuTitleWidgets.place(widget, x, y, size, size);
        widget.method_25355((class_2561)class_2561.method_43473());
        widget.method_47400(class_7919.method_47407((class_2561)class_2561.method_43470((String)tip)));
    }

    private static class_339 made(String tip, Runnable action, boolean active, int x, int y, int size) {
        class_4185 button = class_4185.method_46430((class_2561)class_2561.method_43473(), self -> action.run()).method_46434(x, y, size, size).method_46436(class_7919.method_47407((class_2561)class_2561.method_43470((String)tip))).method_46431();
        button.field_22763 = active;
        return button;
    }

    private static Slot labelled(Slot slot, String label) {
        slot.label = label;
        return slot;
    }

    private static void drawIcon(HudCanvas canvas, MenuIcons icon, int x, int y, float alpha) {
        icon.paint(canvas, x, y, 1, alpha);
    }

    static boolean hot(class_339 widget) {
        return widget == hovering;
    }

    static List<class_339> arrange(class_437 screen, List<class_339> all, int width, int height) {
        SLOTS.clear();
        arranged = null;
        hovering = null;
        ArrayList<class_339> added = new ArrayList<class_339>();
        if (!MenuStyleDraw.replacesLogo()) {
            return added;
        }
        TitleLayout at = TitleLayout.of(width, height);
        class_339 single = null;
        class_339 multi = null;
        class_339 options = null;
        class_339 quit = null;
        class_339 language = null;
        ArrayList<class_339> others = new ArrayList<class_339>();
        ArrayList<class_339> hidden = new ArrayList<class_339>();
        for (class_339 widget : all) {
            String key = MenuTitleWidgets.key(widget);
            String text = widget.method_25369().getString();
            if (key.equals("menu.singleplayer")) {
                single = widget;
                continue;
            }
            if (key.equals("menu.multiplayer")) {
                multi = widget;
                continue;
            }
            if (key.equals("menu.options")) {
                options = widget;
                continue;
            }
            if (key.equals("menu.quit")) {
                quit = widget;
                continue;
            }
            if (key.equals("menu.online") || key.equals("title.credits") || text.contains("Mojang")) {
                hidden.add(widget);
                continue;
            }
            if (widget instanceof class_8662) {
                if (language == null || widget.method_46426() < language.method_46426()) {
                    if (language != null) {
                        hidden.add(language);
                    }
                    language = widget;
                    continue;
                }
                hidden.add(widget);
                continue;
            }
            if (!widget.field_22764 || widget.method_25368() < 96 || widget.method_25364() < 20) continue;
            others.add(widget);
        }
        for (class_339 widget : hidden) {
            widget.field_22764 = false;
            widget.field_22763 = false;
        }
        if (single == null || multi == null || !at.fits) {
            return added;
        }
        arranged = screen;
        single.method_25355((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.main.single")));
        multi.method_25355((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.main.multi")));
        MenuTitleWidgets.place(single, at.firstX, at.firstY, at.bigWidth, at.bigHeight);
        int n = at.firstX;
        int n2 = at.firstY;
        int n3 = at.bigWidth;
        int n4 = at.bigHeight;
        Objects.requireNonNull(at.variant);
        SLOTS.add(new Slot(single, n, n2, n3, n4, null));
        MenuTitleWidgets.place(multi, at.secondX, at.secondY, at.bigWidth, at.bigHeight);
        int n5 = at.secondX;
        int n6 = at.secondY;
        int n7 = at.bigWidth;
        int n8 = at.bigHeight;
        Objects.requireNonNull(at.variant);
        SLOTS.add(new Slot(multi, n5, n6, n7, n8, null));
        int sq = at.square;
        if (options != null) {
            String settings = MenuLang.text("menu23.main.settings");
            MenuTitleWidgets.square(options, settings, at.slotX(0), at.slotY(0), sq);
            SLOTS.add(MenuTitleWidgets.labelled(new Slot(options, at.slotX(0), at.slotY(0), sq, sq, MenuIcons.GEAR), settings));
        }
        String wardrobeName = MenuLang.text("menu23.main.wardrobe");
        String friendsName = MenuLang.text("menu23.main.friends");
        class_339 wardrobe = MenuTitleWidgets.made(wardrobeName, () -> MenuStyleDraw.open(HudScreen.cosmetics()), true, at.slotX(1), at.slotY(1), sq);
        class_339 friends = MenuTitleWidgets.made(friendsName, () -> MenuStyleDraw.open(HudScreen.friends()), true, at.slotX(2), at.slotY(2), sq);
        String modsName = MenuLang.text("menu23.tip.mods");
        class_339 mods = MenuTitleWidgets.made(modsName, () -> MenuStyleDraw.open(HudScreen.mods()), true, at.slotX(3), at.slotY(3), sq);
        added.add(wardrobe);
        added.add(friends);
        added.add(mods);
        SLOTS.add(MenuTitleWidgets.labelled(new Slot(wardrobe, wardrobe.method_46426(), wardrobe.method_46427(), sq, sq, MenuIcons.WARDROBE), wardrobeName));
        SLOTS.add(MenuTitleWidgets.labelled(new Slot(friends, friends.method_46426(), friends.method_46427(), sq, sq, MenuIcons.FRIENDS), friendsName));
        SLOTS.add(MenuTitleWidgets.labelled(new Slot(mods, mods.method_46426(), mods.method_46427(), sq, sq, MenuIcons.MODS), modsName));
        if (language != null) {
            String languageName = MenuLang.text("menu23.tip.language");
            MenuTitleWidgets.square(language, languageName, at.slotX(4), at.slotY(4), sq);
            SLOTS.add(MenuTitleWidgets.labelled(new Slot(language, language.method_46426(), language.method_46427(), sq, sq, MenuIcons.GLOBE), languageName));
        }
        if (quit != null) {
            String quitName = MenuLang.text("menu23.tip.quit");
            MenuTitleWidgets.square(quit, quitName, at.slotX(5), at.slotY(5), sq);
            SLOTS.add(MenuTitleWidgets.labelled(new Slot(quit, quit.method_46426(), quit.method_46427(), sq, sq, MenuIcons.EXIT), quitName));
        }
        int below = at.slotY(0) + sq + 6;
        for (class_339 extra : others) {
            MenuTitleWidgets.place(extra, at.firstX, below, Math.min(at.bigWidth, 200), 20);
            below += 24;
        }
        return added;
    }

    static boolean arranged(class_437 screen) {
        return screen == arranged && arranged != null;
    }

    static void paintOver(HudCanvas canvas, class_437 screen, int mouseX, int mouseY, float fade) {
        if (screen != arranged) {
            return;
        }
        hovering = null;
        for (Slot slot : SLOTS) {
            boolean over;
            class_339 widget = slot.widget;
            boolean bl = over = widget.field_22764 && widget.field_22763 && mouseX >= slot.x && mouseX < slot.x + slot.width && mouseY >= slot.y - 1 && mouseY < slot.y + slot.height;
            if (over) {
                hovering = widget;
            }
            widget.method_46419(over ? slot.y - 1 : slot.y);
            widget.method_25350(fade);
            float alpha = (widget.field_22763 ? 1.0f : 0.4f) * fade;
            if (slot.icon == null) continue;
            int ix = slot.width >= 100 ? widget.method_46426() + 9 : widget.method_46426() + (slot.width - 16) / 2;
            MenuTitleWidgets.drawIcon(canvas, slot.icon, ix, widget.method_46427() + (slot.height - 16) / 2, alpha);
        }
    }

    private static final class Slot {
        final class_339 widget;
        final int x;
        final int y;
        final int width;
        final int height;
        final MenuIcons icon;
        String label = "";

        Slot(class_339 widget, int x, int y, int width, int height, MenuIcons icon) {
            this.widget = widget;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.icon = icon;
        }
    }
}


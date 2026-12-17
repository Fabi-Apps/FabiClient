/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
 *  net.fabricmc.fabric.api.client.screen.v1.Screens
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 *  net.minecraft.class_440
 *  net.minecraft.class_442
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.millida.core.hud.view.PartyPause;
import net.millida.mod.Millida;
import net.millida.mod.ui.HostHint;
import net.millida.mod.ui.HudScreen;
import net.millida.mod.ui.MenuPanel;
import net.millida.mod.ui.MenuStyleDraw;
import net.millida.mod.ui.MenuTitleWidgets;
import net.millida.mod.ui.PacksButton;
import net.millida.mod.ui.ScreenPaint;
import net.millida.mod.ui.ServerTabsHook;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_440;
import net.minecraft.class_442;

public final class MenuButton {
    private static final int WIDTH = 84;
    private static final int HEIGHT = 20;
    private static final int GAP = 4;
    private static final int MIN_WIDTH = 60;
    private static final ScreenPaint PAINT = new ScreenPaint();
    private static class_339 own;

    private MenuButton() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            PacksButton.add(screen);
            ServerTabsHook.add(screen, Screens.getButtons((class_437)screen), Screens.getButtons((class_437)screen)::add);
            if (HostHint.add(screen, Screens.getButtons((class_437)screen), Screens.getButtons((class_437)screen)::add)) {
                ScreenEvents.afterRender((class_437)screen).register((shown, graphics, mouseX, mouseY, delta) -> HostHint.draw(shown, graphics));
            }
            if (MenuStyleDraw.kind(screen) != null) {
                ScreenEvents.afterRender((class_437)screen).register((shown, graphics, mouseX, mouseY, delta) -> MenuStyleDraw.draw(shown, graphics, mouseX, mouseY));
                ScreenMouseEvents.allowMouseClick((class_437)screen).register((shown, event) -> event.method_74245() != 0 || !MenuStyleDraw.cardClick(shown, event.comp_4798(), event.comp_4799()));
            }
            Screens.getButtons((class_437)screen).addAll(MenuStyleDraw.icons(screen, Screens.getButtons((class_437)screen), width, height));
            if (!(screen instanceof class_442 || screen instanceof class_433 || screen instanceof class_440)) {
                return;
            }
            ScreenEvents.afterRender((class_437)screen).register((shown, graphics, mouseX, mouseY, delta) -> MenuButton.party(shown, graphics, mouseX, mouseY));
            List widgets = Screens.getButtons((class_437)screen);
            if (screen instanceof class_442 && MenuTitleWidgets.arranged(screen)) {
                return;
            }
            int panel = MenuPanel.left(screen);
            if (panel >= 0) {
                widgets.add(MenuButton.build(screen, panel, MenuPanel.top(screen) + MenuPanel.height(screen) + 8, MenuPanel.width(screen)));
                return;
            }
            MenuButton.place(screen, widgets, MenuButton.bottomRow(widgets, height));
        });
    }

    private static void party(class_437 screen, class_332 graphics, int mouseX, int mouseY) {
        if (!(screen instanceof class_433)) {
            return;
        }
        ArrayList<int[]> taken = new ArrayList<int[]>();
        for (class_364 child : screen.method_25396()) {
            if (!(child instanceof class_339) || !((class_339)child).field_22764) continue;
            class_339 widget = (class_339)child;
            taken.add(new int[]{widget.method_46426(), widget.method_46427(), widget.method_25368(), widget.method_25364()});
        }
        PartyPause.draw(PAINT.bind(graphics, class_310.method_1551().field_1772), screen.field_22789, screen.field_22790, taken, mouseX, mouseY);
        PAINT.flush();
    }

    private static int bottomRow(List<class_339> widgets, int height) {
        int y = Integer.MIN_VALUE;
        for (class_339 widget : widgets) {
            if (!widget.field_22764 || widget.method_25364() < 20) continue;
            y = Math.max(y, widget.method_46427());
        }
        return y == Integer.MIN_VALUE ? height - 20 - 24 : y;
    }

    private static void place(class_437 screen, List<class_339> widgets, int rowY) {
        int leftmost = Integer.MAX_VALUE;
        for (class_339 widget : widgets) {
            if (!widget.field_22764 || widget.method_25364() < 20 || widget.method_46427() + widget.method_25364() <= rowY) continue;
            leftmost = Math.min(leftmost, widget.method_46426());
        }
        int edge = leftmost == Integer.MAX_VALUE ? screen.field_22789 : leftmost;
        int room = edge - 8;
        if (room >= 60) {
            int width = Math.min(84, room);
            widgets.add((class_339)MenuButton.build(screen, edge - 4 - width, rowY, width));
            return;
        }
        widgets.add((class_339)MenuButton.build(screen, 4, rowY - 20 - 4, 84));
    }

    private static class_4185 build(class_437 screen, int x, int y, int width) {
        class_4185 button = class_4185.method_46430((class_2561)class_2561.method_43471((String)"millida.menu.cosmetics"), self -> MenuButton.open(screen)).method_46434(x, y, width, 20).method_46431();
        own = button;
        return button;
    }

    static boolean ours(class_339 widget) {
        return widget == own;
    }

    private static void open(class_437 screen) {
        if (!Millida.started()) {
            return;
        }
        Screens.getClient((class_437)screen).method_1507((class_437)HudScreen.cosmetics());
    }
}


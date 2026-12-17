/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.hud.view.HudInterface;
import net.millida.core.hud.view.HudMenu;

class HubPageApp
extends HubApp {
    private final HudMenu.Page page;
    private HudMenu menu;
    private Hud owner;

    HubPageApp(String id, String titleKey, String icon, int colour, int width, int height, HudMenu.Page page) {
        super(id, titleKey, icon, colour, width, height);
        this.page = page;
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return HubWindow.centred(hubWidth, hubHeight, this.defaultWidth(), Math.min(this.defaultHeight(), hubHeight - 240), 2);
    }

    final HudMenu menu() {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return null;
        }
        if (this.menu == null || this.owner != hud) {
            this.owner = hud;
            this.menu = new HudMenu(hud, new HudInterface(hud, true));
            this.menu.embed(this.page);
        }
        return this.menu;
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        HudMenu shown = this.menu();
        if (shown == null) {
            return;
        }
        shown.renderEmbedded(frame.canvas, frame.look, frame.screenWidth, frame.screenHeight, x, y, width, height, frame.mouseX, frame.mouseY, frame.now);
    }

    @Override
    boolean click(int x, int y, int button) {
        HudMenu shown = this.menu();
        return shown != null && shown.click(x, y, button);
    }

    @Override
    boolean drag(int x, int y) {
        HudMenu shown = this.menu();
        return shown != null && shown.drag(x, y);
    }

    @Override
    void release() {
        HudMenu shown = this.menu();
        if (shown != null) {
            shown.release();
        }
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        HudMenu shown = this.menu();
        return shown != null && shown.scroll(x, y, amount);
    }

    @Override
    boolean key(int code, boolean enter) {
        HudMenu shown = this.menu();
        return shown != null && shown.keyEmbedded(code);
    }

    @Override
    boolean type(char character) {
        HudMenu shown = this.menu();
        return shown != null && shown.typeEmbedded(character);
    }

    @Override
    boolean backspace() {
        HudMenu shown = this.menu();
        return shown != null && shown.backspace();
    }

    @Override
    boolean typing() {
        HudMenu shown = this.menu;
        return shown != null && shown.typing();
    }

    @Override
    void closed() {
        this.hidden();
    }

    @Override
    void hidden() {
        HudMenu shown = this.menu;
        if (shown != null) {
            shown.closed();
            Hud hud = HudHooks.hud();
            if (hud != null) {
                hud.save();
            }
        }
    }
}


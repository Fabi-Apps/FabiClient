/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.io.File;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.hud.view.ModScreenView;

final class HubModsApp
extends HubApp {
    static final int COLOUR = -5212104;
    private ModScreenView view;
    private Hud owner;

    HubModsApp() {
        super("mods", "hub.app.mods", "h-mods", -5212104, 1000, 640);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return HubWindow.centred(hubWidth, hubHeight, this.defaultWidth(), Math.min(this.defaultHeight(), hubHeight - 240), 2);
    }

    private ModScreenView view() {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return null;
        }
        if (this.view == null || this.owner != hud) {
            this.owner = hud;
            this.view = new ModScreenView(hud, new ModScreenView.Host(){

                @Override
                public void close() {
                }

                @Override
                public void open(String url) {
                    Hub.openLink(url);
                }

                @Override
                public void openFolder(File folder) {
                    Hub.openFile(folder);
                }

                @Override
                public boolean drops() {
                    return false;
                }
            }, true);
        }
        return this.view;
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        ModScreenView shown = this.view();
        if (shown != null) {
            shown.renderIn(frame.canvas, frame.look, frame.screenWidth, frame.screenHeight, x, y, width, height, frame.mouseX, frame.mouseY, frame.now);
        }
    }

    @Override
    boolean click(int x, int y, int button) {
        ModScreenView shown = this.view();
        return shown != null && shown.click(x, y, button);
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        ModScreenView shown = this.view();
        return shown != null && shown.scroll(x, y, amount);
    }

    @Override
    boolean key(int code, boolean enter) {
        ModScreenView shown = this.view();
        return shown != null && shown.key(code);
    }

    @Override
    boolean type(char character) {
        ModScreenView shown = this.view();
        return shown != null && shown.type(character);
    }

    @Override
    boolean backspace() {
        ModScreenView shown = this.view();
        return shown != null && shown.backspace();
    }

    @Override
    boolean escape() {
        ModScreenView shown = this.view;
        return shown != null && shown.back();
    }

    @Override
    boolean typing() {
        ModScreenView shown = this.view;
        return shown != null && shown.typing();
    }
}


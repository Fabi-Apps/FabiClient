/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.i18n.Lang;

class HubStubApp
extends HubApp {
    private final String emptyIcon;
    private final String hintKey;

    HubStubApp(String id, String titleKey, String icon, int colour, int width, int height, String emptyIcon, String hintKey) {
        super(id, titleKey, icon, colour, width, height);
        this.emptyIcon = emptyIcon;
        this.hintKey = hintKey;
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        frame.empty(x, y, width, height, this.emptyIcon, Lang.tr("hub.stub.title"), Lang.tr(this.hintKey));
    }

    @Override
    boolean pinnable() {
        return false;
    }
}


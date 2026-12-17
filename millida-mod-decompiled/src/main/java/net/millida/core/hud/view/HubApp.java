/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.i18n.Lang;
import net.millida.core.web.WebCursor;

abstract class HubApp {
    private final String id;
    private final String titleKey;
    private final String icon;
    private final int colour;
    private final int width;
    private final int height;

    HubApp(String id, String titleKey, String icon, int colour, int width, int height) {
        this.id = id;
        this.titleKey = titleKey;
        this.icon = icon;
        this.colour = colour;
        this.width = width;
        this.height = height;
    }

    final String id() {
        return this.id;
    }

    String title() {
        return Lang.tr(this.titleKey);
    }

    final String icon() {
        return this.icon;
    }

    final int colour() {
        return this.colour;
    }

    final int defaultWidth() {
        return this.width;
    }

    final int defaultHeight() {
        return this.height;
    }

    int[] place(int hubWidth, int hubHeight) {
        return HubWindow.centred(hubWidth, hubHeight, this.width, this.height, 0);
    }

    abstract void render(HubFrame var1, int var2, int var3, int var4, int var5);

    void tick(long now) {
    }

    void opened() {
    }

    void closed() {
    }

    void hidden() {
    }

    boolean click(int x, int y, int button) {
        return false;
    }

    boolean drag(int x, int y) {
        return false;
    }

    void release() {
    }

    boolean escape() {
        return false;
    }

    boolean scroll(int x, int y, double amount) {
        return false;
    }

    boolean key(int code, boolean enter) {
        return false;
    }

    void keyUp(int code) {
    }

    boolean type(char character) {
        return false;
    }

    WebCursor cursor(int x, int y) {
        return WebCursor.ARROW;
    }

    boolean backspace() {
        return false;
    }

    boolean silentAt(int x, int y) {
        return false;
    }

    boolean typing() {
        return false;
    }

    int badge() {
        return 0;
    }

    boolean pinnable() {
        return true;
    }
}


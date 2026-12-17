/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudInterface;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.Motion;
import net.millida.core.hud.view.ScrollPane;

abstract class MenuPage {
    final HudMenu menu;
    final Hud hud;
    final HudInterface host;
    final Hits hits;
    final Motion motion;
    int scroll;
    int scrollMax;
    private final List<ScrollPane> panes = new ArrayList<ScrollPane>();

    MenuPage(HudMenu menu) {
        this.menu = menu;
        this.hud = menu.hud();
        this.host = menu.host();
        this.hits = menu.hits();
        this.motion = menu.motion();
    }

    abstract void render(HudCanvas var1, Theme var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, long var10);

    void entered() {
        this.scroll = 0;
        this.resetPanes();
    }

    ScrollPane pane() {
        ScrollPane pane = new ScrollPane();
        this.panes.add(pane);
        return pane;
    }

    void resetPanes() {
        for (ScrollPane pane : this.panes) {
            pane.reset();
        }
    }

    void framePanes(long now) {
        for (ScrollPane pane : this.panes) {
            pane.frame(now);
        }
    }

    ScrollPane barAt(int x, int y) {
        for (ScrollPane pane : this.panes) {
            if (!pane.onBar(x, y)) continue;
            return pane;
        }
        return null;
    }

    private ScrollPane paneAt(int x, int y) {
        for (ScrollPane pane : this.panes) {
            if (!pane.over(x, y)) continue;
            return pane;
        }
        return null;
    }

    boolean immersive() {
        return false;
    }

    boolean back() {
        return false;
    }

    void closed() {
    }

    String memory() {
        return null;
    }

    void recall(String value) {
    }

    boolean typing() {
        return false;
    }

    void left() {
    }

    boolean click(int x, int y, int button) {
        return false;
    }

    boolean drag(int x, int y) {
        return false;
    }

    void release() {
    }

    boolean scroll(int x, int y, double amount) {
        ScrollPane pane = this.paneAt(x, y);
        return pane != null && pane.wheel(x, y, amount);
    }

    int wheelStep(int x, int y) {
        ScrollPane pane = this.paneAt(x, y);
        return pane == null ? -1 : pane.wheelStep(x, y);
    }

    boolean type(char character) {
        return false;
    }

    boolean selectAll() {
        return false;
    }

    String copied() {
        return null;
    }

    boolean backspace() {
        return false;
    }

    boolean key(int code, boolean enter) {
        return false;
    }

    void say(String text, long now) {
        this.menu.say(text, now);
    }

    int sections(HudCanvas canvas, Theme theme, int x, int y, String[] labels, int current, int mouseX, int mouseY, HudMenu.SectionPick pick) {
        return this.menu.sections(canvas, theme, x, y, labels, current, mouseX, mouseY, pick);
    }

    void empty(HudCanvas canvas, Theme theme, int x, int top, int width, int bottom, String title, String hint) {
        this.menu.empty(canvas, theme, x, top, width, bottom, title, hint);
    }

    void scrollbar(HudCanvas canvas, Theme theme, int x, int top, int height, int content) {
        this.menu.scrollbarAt(canvas, theme, x, top, height, content, this.scroll);
    }

    int switchRow(HudCanvas canvas, Theme theme, int x, int y, int width, String title, String hint, boolean on, int mouseX, int mouseY, long now, String key, Runnable action) {
        return this.menu.switchRow(canvas, theme, x, y, width, title, hint, on, mouseX, mouseY, now, key, action);
    }

    void toggle(HudCanvas canvas, Theme theme, int x, int y, boolean on, boolean hover, String key, long now) {
        this.menu.toggle(canvas, theme, x, y, on, hover, key, now);
    }

    int dropdownControl(HudCanvas canvas, Theme theme, int right, int y, int room, String label, int mouseX, int mouseY, boolean live, List<String> labels, int selected, HudMenu.Pick pick) {
        return this.menu.dropdownControl(canvas, theme, right, y, room, label, mouseX, mouseY, live, labels, selected, pick);
    }

    void slider(HudCanvas canvas, Theme theme, int right, int y, int room, float fraction, String value, int mouseX, int mouseY, boolean live, HudMenu.Slider slider) {
        this.menu.slider(canvas, theme, right, y, room, fraction, value, mouseX, mouseY, live, slider);
    }

    void settingsRows(HudCanvas canvas, Theme theme, HudModule module, int x, int top, int width, int bottom, int mouseX, int mouseY, long now) {
        ModuleState state = this.hud.state(module.id());
        List<HudMenu.Row> rows = this.menu.rows(module, state);
        int content = rows.size() * 24;
        this.scrollMax = Math.max(0, content - (bottom - top));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        canvas.clip(x - 2, top - 1, x + width + 2, bottom);
        int y = top - this.scroll;
        for (HudMenu.Row row : rows) {
            if (y + 24 >= top && y <= bottom) {
                row.draw(canvas, theme, x, y, width, mouseX, mouseY, now, mouseY >= top && mouseY < bottom);
            }
            y += 24;
        }
        canvas.unclip();
        this.scrollbar(canvas, theme, x + width + 6, top, bottom - top, content);
    }
}


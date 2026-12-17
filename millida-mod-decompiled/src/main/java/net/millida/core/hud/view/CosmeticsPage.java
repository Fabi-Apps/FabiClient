/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.hud.view.MenuPanel;
import net.millida.core.i18n.Lang;

final class CosmeticsPage
extends MenuPage {
    private boolean shown;

    CosmeticsPage(HudMenu menu) {
        super(menu);
    }

    private MenuPanel panel() {
        return this.host.embeddedWardrobe();
    }

    @Override
    void render(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        MenuPanel panel = this.panel();
        if (panel != null && this.menu.closing()) {
            return;
        }
        if (panel != null) {
            this.shown = true;
            panel.render(canvas, x, headerY, width, bottom - headerY, mouseX, mouseY, now);
            return;
        }
        this.launcher(canvas, theme, x, headerY, width, top, bottom, mouseX, mouseY);
    }

    private void launcher(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY) {
        this.sections(canvas, theme, x, headerY, new String[]{Lang.tr("menu.cosmetics.title")}, 0, mouseX, mouseY, new HudMenu.SectionPick(){

            @Override
            public void pick(int index) {
            }
        });
        theme.divider(canvas, x, headerY + 20 + 5, width);
        float iconSize = 26.0f;
        float cy = (float)(top + bottom) / 2.0f - 34.0f;
        theme.icon(canvas, 57802, (float)x + ((float)width - iconSize) / 2.0f, cy, iconSize, theme.accentColor());
        String title = Lang.tr("menu.cosmetics.wardrobe");
        String hint = Lang.tr("menu.cosmetics.hint");
        theme.label(canvas, title, (float)x + ((float)width - theme.labelWidth(canvas, title, 11.0f, true)) / 2.0f, cy + iconSize + 8.0f, 11.0f, true, theme.textColor());
        theme.label(canvas, hint, (float)x + ((float)width - theme.labelWidth(canvas, hint, 6.5f, false)) / 2.0f, cy + iconSize + 24.0f, 6.5f, false, theme.mutedColor());
        String label = Lang.tr("menu.cosmetics.open");
        int buttonWidth = Math.round(theme.labelWidth(canvas, label, 9.0f, false)) + 24;
        int bx = x + (width - buttonWidth) / 2;
        int by = Math.round(cy + iconSize + 40.0f);
        theme.button(canvas, bx, by, buttonWidth, 18, label, Hits.over(mouseX, mouseY, bx, by, buttonWidth, 18), true);
        this.hits.add(bx, by, buttonWidth, 18, new Runnable(){

            @Override
            public void run() {
                if (!CosmeticsPage.this.host.openWardrobe()) {
                    CosmeticsPage.this.say(Lang.tr("menu.cosmetics.in_game"), System.currentTimeMillis());
                }
            }
        });
    }

    @Override
    boolean click(int x, int y, int button) {
        MenuPanel panel = this.panel();
        return panel != null && button == 0 && panel.click(x, y, button);
    }

    @Override
    boolean drag(int x, int y) {
        MenuPanel panel = this.panel();
        return panel != null && panel.drag(x, y);
    }

    @Override
    void release() {
        MenuPanel panel = this.panel();
        if (panel != null) {
            panel.release();
        }
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        MenuPanel panel = this.panel();
        return panel != null && panel.scroll(x, y, amount);
    }

    @Override
    int wheelStep(int x, int y) {
        return this.panel() != null ? 0 : -1;
    }

    @Override
    boolean type(char character) {
        MenuPanel panel = this.panel();
        return panel != null && panel.type(character);
    }

    @Override
    boolean backspace() {
        MenuPanel panel = this.panel();
        return panel != null && panel.backspace();
    }

    @Override
    boolean key(int code, boolean enter) {
        MenuPanel panel = this.panel();
        return panel != null && enter && panel.enter();
    }

    @Override
    boolean typing() {
        MenuPanel panel = this.panel();
        return panel != null && panel.typing();
    }

    @Override
    boolean back() {
        MenuPanel panel = this.panel();
        return panel != null && panel.escape();
    }

    @Override
    void left() {
        this.hide();
    }

    @Override
    void closed() {
        this.hide();
    }

    private void hide() {
        MenuPanel panel = this.panel();
        if (panel != null && this.shown) {
            this.shown = false;
            panel.hidden();
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_1309
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.HudInterface;
import net.millida.core.hud.view.MenuFigure;
import net.millida.mod.Millida;
import net.millida.mod.ui.PlayerPreview;
import net.millida.mod.ui.ScreenPaint;
import net.millida.mod.ui.WardrobePanel;
import net.millida.mod.ui.WardrobeScreen;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1309;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class HudScreen
extends class_437 {
    private static final int KEY_ESCAPE = 256;
    private static final int KEY_BACKSPACE = 259;
    private static final long FIGURE_TURN_MILLIS = 9000L;
    private final HudInterface view;
    private final ScreenPaint paint = new ScreenPaint();
    private final WardrobePanel wardrobePanel = new WardrobePanel();
    private class_332 frame;
    private class_437 parent;

    public HudScreen(boolean editor) {
        super((class_2561)class_2561.method_43470((String)"\u041c\u043e\u0434\u0443\u043b\u0438 Millida"));
        this.view = new HudInterface(HudHooks.hud(), editor);
        this.view.embeddedWardrobe(this.wardrobePanel);
        this.view.figure(new MenuFigure(){

            @Override
            public void render(HudCanvas canvas, int x, int y, int width, int height, int mouseX, int mouseY, long now) {
                HudScreen.this.figure(x, y, width, height, mouseX, mouseY, now);
            }
        });
        this.view.links(this.paint::openLink);
        this.view.wardrobe(new Runnable(){

            @Override
            public void run() {
                HudScreen.this.field_22787.method_1507((class_437)new WardrobeScreen(Millida.wardrobe()));
            }
        });
        this.view.onClose(new Runnable(){

            @Override
            public void run() {
                HudScreen.this.method_25419();
            }
        });
    }

    public static HudScreen over(class_437 parent) {
        HudScreen screen = new HudScreen(false);
        screen.parent = parent;
        return screen;
    }

    public static HudScreen settings(class_437 parent) {
        HudScreen screen = HudScreen.over(parent);
        screen.view.openSettings();
        return screen;
    }

    public static HudScreen tab(class_437 parent, String name) {
        HudScreen screen = HudScreen.over(parent);
        screen.view.openTab(name);
        return screen;
    }

    public static HudScreen search(class_437 parent, String words) {
        HudScreen screen = HudScreen.over(parent);
        screen.view.openSearch(words);
        return screen;
    }

    public void method_25419() {
        if (this.parent != null) {
            this.field_22787.method_1507(this.parent);
        } else {
            super.method_25419();
        }
    }

    public static HudScreen cosmetics() {
        HudScreen screen = new HudScreen(false);
        screen.view.openCosmetics();
        return screen;
    }

    public static HudScreen friends() {
        HudScreen screen = new HudScreen(false);
        screen.view.openFriends();
        return screen;
    }

    public static HudScreen mods() {
        HudScreen screen = new HudScreen(false);
        screen.view.openMods();
        return screen;
    }

    public static HudScreen mods(class_437 parent) {
        HudScreen screen = HudScreen.over(parent);
        screen.view.openMods();
        return screen;
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        this.wardrobePanel.frame(graphics);
        this.frame = graphics;
        this.view.render(this.paint.bind(graphics, this.field_22793), this.field_22789, this.field_22790, mouseX, mouseY, System.currentTimeMillis());
        this.paint.flush();
    }

    private void figure(int x, int y, int width, int height, int mouseX, int mouseY, long now) {
        if (this.frame == null || width <= 0 || height <= 0) {
            return;
        }
        float yaw = (float)(now % 9000L) * 360.0f / 9000.0f;
        if (this.field_22787 != null && this.field_22787.field_1724 != null) {
            PlayerPreview.renderTurned(this.frame, x, y, x + width, y + height, yaw, 0.0f, 1.0f, mouseX, mouseY, (class_1309)this.field_22787.field_1724);
        } else {
            PlayerPreview.renderSkin(this.frame, x, y, x + width, y + height, yaw, 0.0f, 1.0f, mouseX, mouseY);
        }
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        return this.view.click((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245()) || super.method_25402(event, doubleClick);
    }

    public boolean method_25403(class_11909 event, double deltaX, double deltaY) {
        return this.view.drag((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245()) || super.method_25403(event, deltaX, deltaY);
    }

    public boolean method_25406(class_11909 event) {
        this.view.release((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245());
        return super.method_25406(event);
    }

    public boolean method_25401(double mouseX, double mouseY, double amountX, double amountY) {
        return this.view.scroll((int)mouseX, (int)mouseY, amountY) || super.method_25401(mouseX, mouseY, amountX, amountY);
    }

    public boolean method_25400(class_11905 event) {
        boolean typed = false;
        for (char character : Character.toChars(event.comp_4793())) {
            typed |= this.view.type(character);
        }
        return typed || super.method_25400(event);
    }

    public boolean method_25404(class_11908 event) {
        if (event.comp_4795() == 259 && this.view.backspace()) {
            return true;
        }
        if (event.comp_4795() == 256 && this.view.escape()) {
            return true;
        }
        if (this.view.key(event.comp_4795())) {
            return true;
        }
        return super.method_25404(event);
    }

    public void method_25432() {
        this.view.closed();
        super.method_25432();
    }

    public boolean method_25421() {
        return false;
    }

    void openModule(String moduleId) {
        this.view.openModule(moduleId);
    }

    public static HudScreen rewind() {
        HudScreen screen = new HudScreen(false);
        screen.view.openRewind();
        return screen;
    }

    public static HudScreen voice() {
        HudScreen screen = new HudScreen(false);
        screen.view.openVoice();
        return screen;
    }

    public static HudScreen guide() {
        HudScreen screen = new HudScreen(false);
        screen.view.openGuide();
        return screen;
    }
}


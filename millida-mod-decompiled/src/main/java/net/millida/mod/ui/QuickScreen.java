/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.LanguageView;
import net.millida.core.hud.view.PackSetsView;
import net.millida.core.hud.view.QuickView;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class QuickScreen
extends class_437 {
    private static final int KEY_ESCAPE = 256;
    private static final int KEY_BACKSPACE = 259;
    private static final int KEY_ENTER = 257;
    private static final int KEY_PAD_ENTER = 335;
    private final class_437 under;
    private final ScreenPaint paint = new ScreenPaint();
    private QuickView view;

    private QuickScreen(class_437 under) {
        super((class_2561)class_2561.method_43470((String)"FabiClient"));
        this.under = under instanceof QuickScreen ? ((QuickScreen)under).under : under;
    }

    public static QuickScreen languages(class_437 under) {
        QuickScreen screen = new QuickScreen(under);
        screen.view = new LanguageView(HudHooks.hud(), screen::back);
        return screen;
    }

    public static QuickScreen packSets(class_437 under) {
        QuickScreen screen = new QuickScreen(under);
        screen.view = new PackSetsView(HudHooks.hud(), screen::back);
        return screen;
    }

    private void back() {
        class_310.method_1551().method_1507(this.under);
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        this.view.render(this.paint.bind(graphics, this.field_22793), this.field_22789, this.field_22790, mouseX, mouseY, System.currentTimeMillis());
        this.paint.flush();
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        return this.view.click((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245());
    }

    public boolean method_25401(double mouseX, double mouseY, double amountX, double amountY) {
        return this.view.scroll((int)mouseX, (int)mouseY, amountY);
    }

    public boolean method_25400(class_11905 event) {
        boolean typed = false;
        for (char character : Character.toChars(event.comp_4793())) {
            if (Character.isDigit(character) && !(this.view instanceof LanguageView)) continue;
            typed |= this.view.type(character);
        }
        return typed || super.method_25400(event);
    }

    public boolean method_25404(class_11908 event) {
        int digit;
        int key = event.comp_4795();
        if (key == 256) {
            this.view.back();
            return true;
        }
        if (key == 259 && this.view.backspace()) {
            return true;
        }
        int n = digit = key >= 48 && key <= 57 ? key - 48 : (key >= 320 && key <= 329 ? key - 320 : -1);
        if (this.view.key(key, key == 257 || key == 335, digit)) {
            return true;
        }
        return super.method_25404(event);
    }

    public void method_25419() {
        this.back();
    }

    public boolean method_25421() {
        return true;
    }
}


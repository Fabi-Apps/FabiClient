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

import net.millida.core.menu.MenuApp;
import net.millida.mod.ui.MenuV23;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class MusicScreen
extends class_437 {
    private final class_437 parent;
    private final MenuApp app;
    private final ScreenPaint paint = new ScreenPaint();

    public MusicScreen(class_437 parent) {
        super((class_2561)class_2561.method_43470((String)"FabiClient"));
        this.parent = parent;
        this.app = MenuV23.app();
        this.app.open(MenuApp.Page.MUSIC);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        class_310 client = class_310.method_1551();
        graphics.method_25294(0, 0, this.field_22789, this.field_22790, -536147705);
        int framebufferWidth = client.method_22683().method_4489();
        int screenWidth = client.method_22683().method_4480();
        int ratio = MenuV23.pixelRatio() > 0 ? MenuV23.pixelRatio() : Math.max(1, Math.min(2, Math.round((float)framebufferWidth / (float)Math.max(1, screenWidth))));
        screenWidth = framebufferWidth / ratio;
        int screenHeight = client.method_22683().method_4506() / ratio;
        try {
            this.app.render(this.paint.bind(graphics, this.field_22793), client.method_22683().method_4486(), client.method_22683().method_4502(), screenWidth, screenHeight, mouseX, mouseY);
        }
        finally {
            this.paint.flush();
        }
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    private void leave() {
        this.app.back();
        class_310.method_1551().method_1507(this.parent);
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        if (this.app.page() != MenuApp.Page.MUSIC) {
            this.leave();
            return true;
        }
        return this.app.click((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245()) || super.method_25402(event, doubleClick);
    }

    public boolean method_25403(class_11909 event, double deltaX, double deltaY) {
        return this.app.drag((int)event.comp_4798(), (int)event.comp_4799()) || super.method_25403(event, deltaX, deltaY);
    }

    public boolean method_25406(class_11909 event) {
        this.app.release((int)event.comp_4798(), (int)event.comp_4799());
        return super.method_25406(event);
    }

    public boolean method_25401(double mouseX, double mouseY, double amountX, double amountY) {
        return this.app.scroll((int)mouseX, (int)mouseY, amountY) || super.method_25401(mouseX, mouseY, amountX, amountY);
    }

    public boolean method_25400(class_11905 event) {
        return super.method_25400(event);
    }

    public boolean method_25404(class_11908 event) {
        if (event.comp_4795() == 256) {
            this.leave();
            return true;
        }
        return super.method_25404(event);
    }

    public boolean method_25422() {
        return false;
    }

    public boolean method_25421() {
        return true;
    }
}


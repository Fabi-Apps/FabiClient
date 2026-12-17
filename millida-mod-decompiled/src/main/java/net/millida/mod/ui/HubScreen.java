/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 */
package net.millida.mod.ui;

import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubView;
import net.millida.mod.hud.HudConnect;
import net.millida.mod.ui.HubCursor;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_442;

public final class HubScreen
extends class_437 {
    private static final int KEY_ESCAPE = 256;
    private static final int KEY_BACKSPACE = 259;
    private final HubView view;
    private final ScreenPaint paint = new ScreenPaint();

    public HubScreen() {
        super((class_2561)class_2561.method_43470((String)"Control Hub"));
        this.view = Hub.view();
        if (this.view != null) {
            this.view.onClose(() -> ((HubScreen)this).method_25419());
            this.view.onQuit(new Runnable(){

                @Override
                public void run() {
                    if (HubScreen.this.field_22787 != null) {
                        HudConnect.leave(HubScreen.this.field_22787, (class_437)new class_442());
                    }
                }
            });
            this.view.opened();
        }
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        if (this.view == null) {
            this.method_25419();
            return;
        }
        this.view.render(this.paint.bind(graphics, this.field_22793), this.field_22789, this.field_22790, mouseX, mouseY, System.currentTimeMillis());
        this.paint.flush();
        graphics.method_74037(HubCursor.of(this.view.cursor(mouseX, mouseY)));
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        return this.view != null && this.view.click((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245()) || super.method_25402(event, doubleClick);
    }

    public boolean method_25403(class_11909 event, double deltaX, double deltaY) {
        return this.view != null && this.view.drag((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245()) || super.method_25403(event, deltaX, deltaY);
    }

    public boolean method_25406(class_11909 event) {
        if (this.view != null) {
            this.view.release((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245());
        }
        return super.method_25406(event);
    }

    public boolean method_25401(double mouseX, double mouseY, double amountX, double amountY) {
        return this.view != null && this.view.scroll((int)mouseX, (int)mouseY, amountY) || super.method_25401(mouseX, mouseY, amountX, amountY);
    }

    public boolean method_25400(class_11905 event) {
        boolean typed = false;
        if (this.view != null) {
            for (char character : Character.toChars(event.comp_4793())) {
                typed |= this.view.type(character);
            }
        }
        return typed || super.method_25400(event);
    }

    public boolean method_25404(class_11908 event) {
        if (this.view == null) {
            return super.method_25404(event);
        }
        if (event.comp_4795() == 256) {
            return this.view.escape();
        }
        if (event.comp_4795() == 259 && this.view.backspace()) {
            return true;
        }
        if (this.view.key(event.comp_4795()) || this.view.typing()) {
            return true;
        }
        return super.method_25404(event);
    }

    public boolean method_16803(class_11908 event) {
        if (this.view != null) {
            this.view.keyReleased(event.comp_4795());
        }
        return super.method_16803(event);
    }

    public void method_25432() {
        if (this.view != null) {
            this.view.closed();
        }
        super.method_25432();
    }

    public boolean method_25421() {
        return false;
    }
}


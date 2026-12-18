/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.millida.core.cosmetics.CosmeticItem;
import net.millida.mod.Millida;
import net.millida.mod.ui.EmoteWheel;
import net.millida.mod.ui.EmoteWheelView;
import net.millida.mod.ui.HudScreen;
import net.millida.mod.ui.PoseScale;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class EmoteWheelScreen
extends class_437 {
    private final EmoteWheelView view = new EmoteWheelView();
    private final ScreenPaint paint = new ScreenPaint();

    public EmoteWheelScreen() {
        super((class_2561)class_2561.method_43471((String)"millida.wheel.title"));
    }

    protected void method_25426() {
        if (this.field_22787 != null && this.field_22787.field_1724 != null) {
            String nick = this.field_22787.method_1548() == null ? null : this.field_22787.method_1548().method_1676();
            Millida.wardrobe().bind(this.field_22787.field_1724.method_5667(), nick);
        }
        this.view.open();
    }

    private int real(double gui) {
        return (int)Math.round(gui * (this.field_22787 == null ? 1.0 : (double)this.field_22787.method_22683().method_4495()));
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        PoseScale.push(graphics);
        PoseScale.scale(graphics, (float)(1.0 / (this.field_22787 == null ? 1.0 : (double)this.field_22787.method_22683().method_4495())));
        this.view.render(this.paint.bind(graphics, this.field_22793), this.real(this.field_22789), this.real(this.field_22790), this.real(mouseX), this.real(mouseY));
        this.paint.flush();
        PoseScale.pop(graphics);
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        EmoteWheelView.Click click = this.view.click(this.real(event.comp_4798()), this.real(event.comp_4799()));
        if (click == EmoteWheelView.Click.CLOSE) {
            this.method_25419();
            return true;
        }
        if (click == EmoteWheelView.Click.HANDLED) {
            return true;
        }
        int place = this.view.place(this.real(event.comp_4798()), this.real(event.comp_4799()));
        if (place >= 0) {
            CosmeticItem picked = this.view.pick(this.real(event.comp_4798()), this.real(event.comp_4799()));
            if (picked != null) {
                Millida.wardrobe().toggle(picked);
                this.method_25419();
                return true;
            }
            EmoteWheel.fillFrom(place);
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)HudScreen.cosmetics());
            }
            return true;
        }
        return super.method_25402(event, doubleClick);
    }

    public boolean method_25404(class_11908 event) {
        EmoteWheelView.Click click = this.view.key(event.comp_4795());
        if (click == EmoteWheelView.Click.CLOSE) {
            this.method_25419();
            return true;
        }
        return click == EmoteWheelView.Click.HANDLED || super.method_25404(event);
    }

    public EmoteWheelView view() {
        return this.view;
    }

    public boolean method_25421() {
        return false;
    }
}


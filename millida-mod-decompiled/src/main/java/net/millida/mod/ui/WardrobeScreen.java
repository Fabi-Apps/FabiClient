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
 */
package net.millida.mod.ui;

import java.util.UUID;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.selftest.SelfTest;
import net.millida.mod.ui.PoseScale;
import net.millida.mod.ui.ScreenPaint;
import net.millida.mod.ui.WardrobePanel;
import net.millida.mod.ui.WardrobeView;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class WardrobeScreen
extends class_437 {
    private static final int KEY_ESCAPE = 256;
    private static final int KEY_BACKSPACE = 259;
    private static final int KEY_ENTER = 257;
    private static final int KEY_PAD_ENTER = 335;
    private final WardrobeView view;
    private final ScreenPaint paint = new ScreenPaint();

    public WardrobeScreen(Wardrobe wardrobe) {
        super((class_2561)class_2561.method_43470((String)"FabiClient"));
        this.view = new WardrobeView(wardrobe);
        this.view.onBack(new Runnable(){

            @Override
            public void run() {
                WardrobeScreen.this.method_25419();
            }
        });
    }

    private UUID owner() {
        if (this.field_22787 == null) {
            return null;
        }
        if (this.field_22787.field_1724 != null) {
            return this.field_22787.field_1724.method_5667();
        }
        return this.field_22787.method_1548() == null ? null : this.field_22787.method_1548().method_44717();
    }

    private String ownerName() {
        if (this.field_22787 == null || this.field_22787.method_1548() == null) {
            return null;
        }
        return this.field_22787.method_1548().method_1676();
    }

    protected void method_25426() {
        this.view.wardrobe().bind(this.owner(), this.ownerName());
    }

    private double scale() {
        return this.field_22787 == null ? 1.0 : (double)this.field_22787.method_22683().method_4495();
    }

    private int real(double gui) {
        return (int)Math.round(gui * this.scale());
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        double scale = this.scale();
        PoseScale.push(graphics);
        PoseScale.scale(graphics, (float)(1.0 / scale));
        this.view.render(this.paint.bind(graphics, this.field_22793), this.real(this.field_22789), this.real(this.field_22790), this.real(mouseX), this.real(mouseY));
        this.paint.flush();
        PoseScale.pop(graphics);
        int[] stage = this.view.stage();
        SelfTest.stage(stage);
        SelfTest.view(this.view.yaw(), this.view.pitch(), this.view.zoom());
        if (SelfTest.figureHidden()) {
            return;
        }
        if (stage == null) {
            return;
        }
        int left = (int)Math.ceil((double)stage[0] / scale);
        int top = (int)Math.ceil((double)stage[1] / scale);
        int right = (int)Math.floor((double)stage[2] / scale);
        int bottom = (int)Math.floor((double)stage[3] / scale);
        WardrobePanel.figure(graphics, this.view, left, top, right, bottom, mouseX, mouseY);
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        return this.view.click(this.real(event.comp_4798()), this.real(event.comp_4799())) || super.method_25402(event, doubleClick);
    }

    public boolean method_25403(class_11909 event, double deltaX, double deltaY) {
        return this.view.drag(this.real(event.comp_4798()), this.real(event.comp_4799())) || super.method_25403(event, deltaX, deltaY);
    }

    public boolean method_25406(class_11909 event) {
        this.view.release();
        return super.method_25406(event);
    }

    public boolean method_25401(double mouseX, double mouseY, double amountX, double amountY) {
        return this.view.scroll(this.real(mouseX), this.real(mouseY), amountY) || super.method_25401(mouseX, mouseY, amountX, amountY);
    }

    public boolean method_25400(class_11905 event) {
        boolean typed = false;
        for (char character : Character.toChars(event.comp_4793())) {
            typed |= this.view.type(character);
        }
        return typed || super.method_25400(event);
    }

    public boolean method_25404(class_11908 event) {
        if ((event.comp_4795() == 257 || event.comp_4795() == 335) && this.view.enter()) {
            return true;
        }
        if (event.comp_4795() == 259 && this.view.backspace()) {
            return true;
        }
        if (event.comp_4795() == 256 && this.view.escape()) {
            return true;
        }
        return super.method_25404(event);
    }

    public void method_25432() {
        this.view.close();
        super.method_25432();
    }

    public WardrobeView view() {
        return this.view;
    }

    public boolean method_25421() {
        return false;
    }
}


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

import net.millida.core.hud.view.HubWheel;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class HubWheelScreen
extends class_437 {
    private static final int KEY_ESCAPE = 256;
    private static final int MOUSE_LEFT = 0;
    private static final int MOUSE_MIDDLE = 2;
    private final ScreenPaint paint = new ScreenPaint();
    private boolean done;

    public HubWheelScreen() {
        super((class_2561)class_2561.method_43470((String)"FabiClient"));
        HubWheel.overGame(true);
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        HubWheel wheel = HubWheel.shared();
        if (!wheel.isOpen()) {
            this.finish(false);
            return;
        }
        wheel.render(this.paint.bind(graphics, this.field_22793), this.field_22789, this.field_22790, mouseX, mouseY, System.currentTimeMillis());
        this.paint.flush();
        if (wheel.holding() && this.field_22787 != null && !this.field_22787.field_1729.method_35707()) {
            this.finish(true);
        }
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        if (event.method_74245() == 0 && !HubWheel.shared().holding()) {
            this.finish(true);
        }
        return true;
    }

    public boolean method_25406(class_11909 event) {
        if (event.method_74245() == 2 && HubWheel.shared().holding()) {
            this.finish(true);
        }
        return true;
    }

    public boolean method_25404(class_11908 event) {
        if (event.comp_4795() == 256) {
            this.finish(false);
            return true;
        }
        return super.method_25404(event);
    }

    private void finish(boolean place) {
        if (this.done) {
            return;
        }
        this.done = true;
        if (place) {
            HubWheel.shared().commit(System.currentTimeMillis());
        } else {
            HubWheel.shared().cancel();
        }
        this.method_25419();
    }

    public void method_25432() {
        HubWheel.overGame(false);
        if (!this.done) {
            this.done = true;
            HubWheel.shared().cancel();
        }
        super.method_25432();
    }

    public boolean method_25421() {
        return false;
    }
}


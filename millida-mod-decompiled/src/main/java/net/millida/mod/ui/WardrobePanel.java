/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package net.millida.mod.ui;

import java.util.UUID;
import net.millida.mod.ui.EmbeddedWardrobe;
import net.millida.mod.ui.PlayerPreview;
import net.millida.mod.ui.WardrobeView;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_332;

final class WardrobePanel
extends EmbeddedWardrobe {
    private class_332 graphics;

    WardrobePanel() {
    }

    WardrobePanel frame(class_332 value) {
        this.graphics = value;
        return this;
    }

    @Override
    protected UUID owner() {
        class_310 minecraft = class_310.method_1551();
        if (minecraft.field_1724 != null) {
            return minecraft.field_1724.method_5667();
        }
        return minecraft.method_1548() == null ? null : minecraft.method_1548().method_44717();
    }

    @Override
    protected String ownerName() {
        class_310 minecraft = class_310.method_1551();
        return minecraft.method_1548() == null ? null : minecraft.method_1548().method_1676();
    }

    @Override
    protected int screenHeight() {
        return class_310.method_1551().method_22683().method_4506();
    }

    @Override
    protected void figure(WardrobeView view, int[] gui, int[] screen, int mouseX, int mouseY) {
        if (this.graphics != null) {
            WardrobePanel.figure(this.graphics, view, gui[0], gui[1], gui[2], gui[3], mouseX, mouseY);
        }
    }

    static void figure(class_332 graphics, WardrobeView view, int left, int top, int right, int bottom, int mouseX, int mouseY) {
        class_310 minecraft = class_310.method_1551();
        if (minecraft.field_1724 != null) {
            PlayerPreview.renderTurned(graphics, left, top, right, bottom, view.yaw(), view.pitch(), view.zoom(), mouseX, mouseY, (class_1309)minecraft.field_1724);
        } else {
            PlayerPreview.renderSkin(graphics, left, top, right, bottom, view.yaw(), view.pitch(), view.zoom(), mouseX, mouseY);
        }
    }
}


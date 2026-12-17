/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_342
 */
package net.millida.mod.ui;

import net.millida.mod.ui.MenuStyleDraw;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_342;

final class SearchBox
extends class_342 {
    static final int LEAD = 25;
    private static final int TAIL = 6;
    private final String hint;

    SearchBox(class_327 font, int height, String hint, class_2561 name) {
        super(font, 0, 6, 100, height, name);
        this.hint = hint;
        this.method_1858(false);
    }

    void plate(int x, int y, int width) {
        this.method_46421(x + 25);
        this.method_46419(y);
        this.method_25358(Math.max(20, width - 25 - 6));
    }

    int plateX() {
        return this.method_46426() - 25;
    }

    int plateWidth() {
        return this.method_25368() + 25 + 6;
    }

    public void method_48579(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        boolean empty = this.method_1882().isEmpty();
        boolean styled = MenuStyleDraw.field(graphics, this.plateX(), this.method_46427(), this.plateWidth(), this.method_25364(), this.method_25367(), "search", empty ? this.hint : null);
        this.method_1887(!styled && empty ? this.hint : null);
        if (!styled) {
            this.method_47404((class_2561)class_2561.method_43470((String)this.hint).method_27692(class_124.field_1080));
        }
        super.method_48579(graphics, mouseX, mouseY, partialTick);
    }
}


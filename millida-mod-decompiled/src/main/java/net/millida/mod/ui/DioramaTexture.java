/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1044
 *  net.minecraft.class_12137
 *  net.minecraft.class_276
 */
package net.millida.mod.ui;

import net.minecraft.class_1044;
import net.minecraft.class_12137;
import net.minecraft.class_276;

final class DioramaTexture
extends class_1044 {
    DioramaTexture() {
    }

    void show(class_276 target, class_12137 filter) {
        this.field_56974 = target.method_30277();
        this.field_60597 = target.method_71639();
        this.field_63613 = filter;
    }

    public void close() {
        this.field_56974 = null;
        this.field_60597 = null;
    }
}


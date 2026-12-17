/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_1044
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 */
package net.millida.mod.hub;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.class_1044;
import net.minecraft.class_2960;
import net.minecraft.class_310;

final class McefTexture
extends class_1044 {
    private final class_2960 id;
    private boolean registered;

    McefTexture(String path) {
        this.id = class_2960.method_60655((String)"millida", (String)path);
    }

    Object id() {
        return this.id;
    }

    boolean show(GpuTexture frame, GpuTextureView view) {
        if (frame == null || view == null) {
            return false;
        }
        this.field_56974 = frame;
        this.field_60597 = view;
        this.field_63613 = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
        if (!this.registered) {
            class_310.method_1551().method_1531().method_4616(this.id, (class_1044)this);
            this.registered = true;
        }
        return true;
    }

    void release() {
        if (this.registered) {
            class_310.method_1551().method_1531().method_4615(this.id);
            this.registered = false;
        }
    }

    public void close() {
        this.field_56974 = null;
        this.field_60597 = null;
    }
}


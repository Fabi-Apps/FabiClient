/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1163
 *  net.minecraft.class_1920
 *  net.minecraft.class_1944
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2586
 *  net.minecraft.class_2680
 *  net.minecraft.class_3568
 *  net.minecraft.class_3610
 *  net.minecraft.class_6539
 */
package net.millida.mod.ui;

import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.SceneLight;
import net.minecraft.class_1163;
import net.minecraft.class_1920;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3568;
import net.minecraft.class_3610;
import net.minecraft.class_6539;

final class SceneLevel
implements class_1920 {
    private static final int WATER = 4159204;
    private static final int GRASS = 7979098;
    private static final int FOLIAGE = 5877296;
    private static final int DRY_FOLIAGE = 10518860;
    private static final class_2680 OUTSIDE = class_2246.field_10340.method_9564();
    private static final int HEADROOM = 16;
    private final BlockScene scene;
    private final class_2680[] states;
    private SceneLight light;

    SceneLevel(BlockScene scene, class_2680[] states) {
        this.scene = scene;
        this.states = states;
    }

    void light(SceneLight computed) {
        this.light = computed;
    }

    public class_2680 method_8320(class_2338 pos) {
        if (!this.scene.inside(pos.method_10263(), pos.method_10264(), pos.method_10260())) {
            return OUTSIDE;
        }
        return this.states[this.scene.cell(pos.method_10263(), pos.method_10264(), pos.method_10260())];
    }

    public class_3610 method_8316(class_2338 pos) {
        return this.method_8320(pos).method_26227();
    }

    public class_2586 method_8321(class_2338 pos) {
        return null;
    }

    public float method_24852(class_2350 direction, boolean shade) {
        if (!shade) {
            return 1.0f;
        }
        switch (direction) {
            case field_11033: {
                return 0.5f;
            }
            case field_11036: {
                return 1.0f;
            }
            case field_11043: 
            case field_11035: {
                return 0.8f;
            }
        }
        return 0.6f;
    }

    public class_3568 method_22336() {
        return class_3568.field_52658;
    }

    public int method_23752(class_2338 pos, class_6539 resolver) {
        if (resolver == class_1163.field_5666) {
            return this.scene.tint(2, pos.method_10263(), pos.method_10260(), 4159204);
        }
        if (resolver == class_1163.field_5665) {
            return this.scene.tint(0, pos.method_10263(), pos.method_10260(), 7979098);
        }
        if (resolver == class_1163.field_5664) {
            return this.scene.tint(1, pos.method_10263(), pos.method_10260(), 5877296);
        }
        if (resolver == class_1163.field_57104) {
            return this.scene.tint(3, pos.method_10263(), pos.method_10260(), 10518860);
        }
        return 0xFFFFFF;
    }

    public int method_8314(class_1944 layer, class_2338 pos) {
        if (this.light == null) {
            return 0;
        }
        return layer == class_1944.field_9284 ? this.light.skyLevel(pos.method_10263(), pos.method_10264(), pos.method_10260()) : this.light.blockLevel(pos.method_10263(), pos.method_10264(), pos.method_10260());
    }

    public int method_22335(class_2338 pos, int darkening) {
        return Math.max(this.method_8314(class_1944.field_9284, pos) - darkening, this.method_8314(class_1944.field_9282, pos));
    }

    public int method_31605() {
        return this.scene.height + 16;
    }

    public int method_31607() {
        return 0;
    }
}


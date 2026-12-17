/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2338
 *  net.minecraft.class_3486
 */
package net.millida.mod.actions.tune;

import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_3486;

public final class WaterNear {
    private WaterNear() {
    }

    public static boolean touching(class_1297 var0) {
        if (var0.method_5799()) {
            return true;
        }
        class_2338 var1 = class_2338.method_49637((double)var0.method_23317(), (double)(var0.method_23318() - 0.25), (double)var0.method_23321());
        return var0.method_73183().method_8316(var0.method_24515()).method_15767(class_3486.field_15517) || var0.method_73183().method_8316(var1).method_15767(class_3486.field_15517);
    }

    public static boolean near(class_1297 var0) {
        if (var0.method_5799()) {
            return true;
        }
        class_2338 var1 = var0.method_24515();
        return var0.method_73183().method_8316(var1).method_15767(class_3486.field_15517) || var0.method_73183().method_8316(var1.method_10074()).method_15767(class_3486.field_15517);
    }
}


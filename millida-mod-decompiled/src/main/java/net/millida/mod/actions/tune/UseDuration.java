/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1309
 *  net.minecraft.class_1764
 *  net.minecraft.class_1799
 */
package net.millida.mod.actions.tune;

import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.tune.GlideState;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1764;
import net.minecraft.class_1799;

public final class UseDuration {
    private static final boolean ON = !"false".equalsIgnoreCase(System.getProperty("ans.bedrockUseDuration", "true"));

    private UseDuration() {
    }

    static double remaining(class_1309 var0, float var1) {
        return Math.max(0.001, (double)((float)var0.method_6014() - var1));
    }

    static boolean crossbowFull(class_1309 var0) {
        if (var0 != null && var0.method_6115()) {
            class_1799 var1 = var0.method_6030();
            return !(var1.method_7909() instanceof class_1764) ? false : var0.method_6048() >= class_1764.method_7775((class_1799)var1, (class_1309)var0);
        }
        return false;
    }

    public static void install() {
        MolangQueries.simple("is_gliding", var0 -> var0.entity != null && GlideState.gliding(var0.entity) ? 1.0 : 0.0);
        MolangQueries.simple("item_is_charged", var0 -> {
            if (var0.entity == null) {
                return 0.0;
            }
            class_1799 var1 = var0.entity.method_6047();
            if (!(var1.method_7909() instanceof class_1764)) {
                return 0.0;
            }
            return !class_1764.method_7781((class_1799)var1) && (!UseDuration.crossbowFull(var0.entity) || var0.entity.method_6030() != var1) ? 0.0 : 1.0;
        });
        if (ON) {
            MolangQueries.simple("main_hand_item_use_duration", var0 -> var0.entity != null && var0.entity.method_6115() && !UseDuration.crossbowFull(var0.entity) ? UseDuration.remaining(var0.entity, var0.partialTick) : 0.0);
            MolangQueries.registerFor(EntityTypes.PLAYER, "main_hand_item_use_duration", var0 -> var0.method_6115() && var0.method_6058() == class_1268.field_5808 && !UseDuration.crossbowFull((class_1309)var0) ? UseDuration.remaining((class_1309)var0, MolangContext.current().partialTick) : 0.0);
            MolangQueries.simple("main_hand_item_max_duration", var0 -> {
                if (var0.entity == null) {
                    return 0.0;
                }
                class_1799 var1 = var0.entity.method_6047();
                return var1.method_7909() instanceof class_1764 ? (double)Math.max(1, class_1764.method_7775((class_1799)var1, (class_1309)var0.entity)) : (double)var1.method_7935(var0.entity);
            });
        }
    }
}


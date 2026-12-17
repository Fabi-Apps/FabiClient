/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1531
 */
package net.millida.mod.actions.tune;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_1531;

public final class ArmorStandHurt {
    private static final Map<class_1531, long[]> STATE = new WeakHashMap<class_1531, long[]>();

    private ArmorStandHurt() {
    }

    public static synchronized double direction(class_1531 var0) {
        long[] var1 = STATE.get(var0);
        if (var1 == null) {
            var1 = new long[]{var0.field_7112, 0L};
            STATE.put(var0, var1);
        }
        if (var0.field_7112 != var1[0]) {
            var1[0] = var0.field_7112;
            var1[1] = var1[1] < 0L ? 1L : -1L;
        }
        return var1[1];
    }
}


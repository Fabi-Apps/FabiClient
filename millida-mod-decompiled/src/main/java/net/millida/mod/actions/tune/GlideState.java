/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 */
package net.millida.mod.actions.tune;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_1309;

public final class GlideState {
    private static final int GRACE = Integer.getInteger("ans.glideGrace", 6);
    private static final Map<class_1309, long[]> M = new WeakHashMap<class_1309, long[]>();

    private GlideState() {
    }

    public static synchronized boolean gliding(class_1309 var0) {
        long var1 = var0.field_6012;
        long[] var3 = M.get(var0);
        if (var0.method_6128()) {
            if (var3 != null && var1 - var3[0] <= (long)GRACE) {
                var3[0] = var1;
            } else {
                M.put(var0, new long[]{var1, var1});
            }
            return true;
        }
        return GRACE > 0 && var3 != null && var1 - var3[0] <= (long)GRACE && !var0.method_24828() && !var0.method_5799();
    }

    public static synchronized float ticks(class_1309 var0, float var1) {
        long[] var2 = M.get(var0);
        return var2 == null ? 0.0f : (float)((long)var0.field_6012 - var2[1]) + var1;
    }
}


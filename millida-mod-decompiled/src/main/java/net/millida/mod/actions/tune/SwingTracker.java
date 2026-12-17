/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_310
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package net.millida.mod.actions.tune;

import java.util.Map;
import java.util.WeakHashMap;
import net.millida.mod.actions.compat.Gfx;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SwingTracker {
    private static final Logger LOG = LoggerFactory.getLogger((String)"ans_swing");
    private static final boolean DEBUG = !"false".equalsIgnoreCase(System.getProperty("ans.swingLog", "false"));
    private static final Map<class_1309, long[]> STARTS = new WeakHashMap<class_1309, long[]>();
    private static final Map<class_1309, long[]> PENDING = new WeakHashMap<class_1309, long[]>();
    private static final int MIN_GAP = Integer.getInteger("ans.swingMinGap", 6);

    private static int eff(int var0) {
        return Math.max(var0, MIN_GAP);
    }

    private SwingTracker() {
    }

    public static synchronized void started(class_1309 var0, boolean var1) {
        boolean var7;
        long var2 = var0.field_6012;
        long[] var4 = STARTS.get(var0);
        int var6 = Gfx.swingTicks(var0);
        boolean bl = var7 = var1 && (var4 == null || var2 != var4[0]);
        if (DEBUG && var1 && var0 == class_310.method_1551().field_1724) {
            LOG.info("[ans_swing] golpe tick={} aceptado={} nuevo={} ticks_desde_el_anterior={} duracion={}", new Object[]{var2, var1, var7, var4 == null ? -1L : var2 - var4[0], var6});
        }
        if (var7 && var4 != null && MIN_GAP > 0 && var2 - var4[0] > 0L && var2 - var4[0] < (long)MIN_GAP) {
            PENDING.put(var0, new long[]{var4[0] + (long)MIN_GAP, SwingTracker.eff(var6)});
        } else if (var7) {
            STARTS.put(var0, new long[]{var2, SwingTracker.eff(var6)});
            PENDING.remove(var0);
        }
    }

    public static synchronized double attackTime(class_1309 var0, float var1) {
        long[] var3;
        long[] var2 = PENDING.get(var0);
        if (var2 != null && (long)var0.field_6012 >= var2[0]) {
            STARTS.put(var0, var2);
            PENDING.remove(var0);
        }
        if ((var3 = STARTS.get(var0)) == null) {
            return -1.0;
        }
        double var4 = ((float)((long)var0.field_6012 - var3[0]) + var1) / (float)var3[1];
        return !(var4 >= 1.0) && !(var4 < 0.0) ? var4 : 0.0;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1606
 *  net.minecraft.class_2940
 *  net.minecraft.class_7094
 */
package net.millida.mod.actions.mob.misc;

import java.util.Map;
import java.util.WeakHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.mixin.client.ShulkerAccessor;
import net.millida.mod.actions.molang.MolangContext;
import net.minecraft.class_1297;
import net.minecraft.class_1606;
import net.minecraft.class_2940;
import net.minecraft.class_7094;

public final class MiscState {
    private static final int SWING_TICKS = 6;
    private static final Map<class_1297, Integer> COMBAT = new WeakHashMap<class_1297, Integer>();
    private static class_2940<Byte> shulkerPeek;
    private static boolean shulkerPeekResolved;

    private MiscState() {
    }

    public static float elapsedTicks(class_7094 state, class_1297 entity) {
        if (!state.method_41327()) {
            return -1.0f;
        }
        float age = (float)entity.field_6012 + MolangContext.current().partialTick;
        return (float)state.method_61400(age) / 50.0f;
    }

    public static float remainingTicks(class_7094 state, class_1297 entity, int duration) {
        float t = MiscState.elapsedTicks(state, entity);
        return !(t < 0.0f) && !(t >= (float)duration) ? (float)duration - t : 0.0f;
    }

    public static double swing(class_7094 state, class_1297 entity) {
        float t = MiscState.elapsedTicks(state, entity);
        return !(t < 0.0f) && !(t >= 6.0f) ? Math.max(0.01, (double)(t / 6.0f)) : 0.0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean recentlyInCombat(class_1297 entity, boolean inCombat, int memoryTicks) {
        Map<class_1297, Integer> map = COMBAT;
        synchronized (map) {
            if (inCombat) {
                COMBAT.put(entity, entity.field_6012);
                return true;
            }
            // MONITOREXIT @DISABLED, blocks:[0, 1] lbl9 : MonitorExitStatement: MONITOREXIT : var3_3
            Integer last = COMBAT.get(entity);
            return last != null && entity.field_6012 - last <= memoryTicks && entity.field_6012 >= last;
        }
    }

    public static int shulkerRawPeek(class_1606 shulker) {
        if (!shulkerPeekResolved) {
            shulkerPeekResolved = true;
            try {
                shulkerPeek = ShulkerAccessor.actions$peek();
            }
            catch (LinkageError | RuntimeException var2) {
                ActionsCommon.LOGGER.warn("[ans] shulker peek data unavailable ({}); q.has_target falls back to the peek amount", (Object)var2.toString());
            }
        }
        if (shulkerPeek != null) {
            return ((Byte)shulker.method_5841().method_12789(shulkerPeek)).byteValue();
        }
        return shulker.method_7116(1.0f) > 0.5f ? 100 : 0;
    }
}


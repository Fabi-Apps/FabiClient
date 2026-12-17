/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.util.Map;
import java.util.WeakHashMap;

public final class PartShift {
    public static final int SIZE = 6;
    private static final Map<Object, float[]> MEMO = new WeakHashMap<Object, float[]>();

    private PartShift() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void undo(Object part, float[] pose) {
        float[] memo;
        Map<Object, float[]> map = MEMO;
        synchronized (map) {
            memo = MEMO.get(part);
        }
        if (memo == null) {
            return;
        }
        for (int i = 0; i < 6; ++i) {
            if (Float.floatToIntBits(pose[i]) != Float.floatToIntBits(memo[6 + i])) continue;
            pose[i] = memo[i];
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void remember(Object part, float[] base, float[] applied) {
        float[] memo = new float[12];
        System.arraycopy(base, 0, memo, 0, 6);
        System.arraycopy(applied, 0, memo, 6, 6);
        Map<Object, float[]> map = MEMO;
        synchronized (map) {
            MEMO.put(part, memo);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void forget(Object part) {
        Map<Object, float[]> map = MEMO;
        synchronized (map) {
            MEMO.remove(part);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static int size() {
        Map<Object, float[]> map = MEMO;
        synchronized (map) {
            return MEMO.size();
        }
    }
}


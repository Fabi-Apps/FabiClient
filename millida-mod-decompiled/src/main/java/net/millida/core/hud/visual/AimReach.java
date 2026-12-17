/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class AimReach {
    public static final int MIN = 2;
    public static final int MAX = 6;
    public static final int DEFAULT = 3;

    private AimReach() {
    }

    public static boolean within(double distance, int limit) {
        return distance >= 0.0 && distance <= (double)limit;
    }
}


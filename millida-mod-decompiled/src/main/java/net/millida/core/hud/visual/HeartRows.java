/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class HeartRows {
    public static final int PER_ROW = 10;
    public static final int POINTS_PER_ROW = 20;
    public static final int LAPS = 8;
    private static final int[] HEALTH = new int[]{-1950917, -1013212, -863941, -10958513, -12531496, -11895832, -6003738, -1547084};
    private static final int[] ABSORPTION = new int[]{-670440, -6528, -2516480};
    public static final int EMPTY = -12967388;

    private HeartRows() {
    }

    public static Slot[] slots() {
        Slot[] out = new Slot[10];
        for (int i = 0; i < out.length; ++i) {
            out[i] = new Slot();
        }
        return out;
    }

    public static int laps(float points) {
        int whole = points <= 0.0f ? 0 : (int)Math.ceil(points);
        return Math.max(1, (whole + 20 - 1) / 20);
    }

    public static int present(float max) {
        if (max > 20.0f) {
            return 10;
        }
        return Math.max(1, Math.min(10, (int)Math.ceil(Math.max(0.0f, max) / 2.0f)));
    }

    public static void layout(float points, float max, Slot[] out) {
        int hp = points <= 0.0f ? 0 : (int)Math.ceil(points);
        int present = HeartRows.present(Math.max(max, points));
        int laps = HeartRows.laps(hp);
        block0: for (int i = 0; i < out.length; ++i) {
            Slot slot = out[i];
            slot.present = i < present;
            slot.top = -1;
            slot.topHalves = 0;
            slot.under = -1;
            slot.underHalves = 0;
            for (int lap = laps - 1; lap >= 0; --lap) {
                int halves = HeartRows.halves(hp, lap, i);
                if (halves <= 0) continue;
                slot.top = lap;
                slot.topHalves = halves;
                if (lap <= 0) continue block0;
                slot.under = lap - 1;
                slot.underHalves = HeartRows.halves(hp, lap - 1, i);
                continue block0;
            }
        }
    }

    static int halves(int hp, int lap, int slot) {
        return Math.max(0, Math.min(2, hp - lap * 20 - slot * 2));
    }

    public static int healthColor(int lap) {
        return HEALTH[Math.floorMod(lap, HEALTH.length)];
    }

    public static int absorptionColor(int lap) {
        return ABSORPTION[Math.floorMod(lap, ABSORPTION.length)];
    }

    public static final class Slot {
        public boolean present;
        public int top = -1;
        public int topHalves;
        public int under = -1;
        public int underHalves;
    }
}


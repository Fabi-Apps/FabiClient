/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_1676
 */
package net.millida.mod.actions.mob.nether;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_1309;
import net.minecraft.class_1676;

public final class ShotTracker {
    private static final Map<class_1309, State> STATES = new WeakHashMap<class_1309, State>();
    private static final int FRESH = 3;

    private ShotTracker() {
    }

    public static synchronized State update(class_1309 e, boolean charged, Class<? extends class_1676> projectile, double range) {
        boolean recent;
        boolean flipped;
        State s = STATES.computeIfAbsent(e, var0x -> new State());
        int now = e.field_6012;
        boolean bl = flipped = charged != s.charged;
        if (flipped) {
            if (charged) {
                s.chargeStart = now;
                s.shotThisCharge = false;
            } else {
                s.chargeEnd = now;
            }
            s.charged = charged;
        }
        boolean bl2 = recent = charged || now - s.chargeEnd <= 20;
        if (recent && (flipped || s.scannedTick != now)) {
            boolean fired;
            s.scannedTick = now;
            boolean bl3 = fired = !e.method_73183().method_8390(projectile, e.method_5829().method_1014(range), p -> p.field_6012 < 3 && p.method_24921() == e).isEmpty();
            if (fired) {
                s.lastShot = now;
                if (charged) {
                    s.shotThisCharge = true;
                }
            }
        }
        return s;
    }

    public static final class State {
        public boolean charged;
        public boolean shotThisCharge;
        public int chargeStart = -1073741824;
        public int chargeEnd = -1073741824;
        public int lastShot = -1073741824;
        private int scannedTick = Integer.MIN_VALUE;

        public int sinceChargeEnd(class_1309 e) {
            return e.field_6012 - this.chargeEnd;
        }

        public int sinceShot(class_1309 e) {
            return e.field_6012 - this.lastShot;
        }
    }
}


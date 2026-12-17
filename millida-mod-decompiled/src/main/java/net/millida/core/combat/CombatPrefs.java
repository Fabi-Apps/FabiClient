/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.combat;

import net.millida.core.combat.CombatTag;

public final class CombatPrefs {
    public static final int DEFAULT_LOCAL_SECONDS = 15;
    public static final int MIN_LOCAL_SECONDS = 1;
    public static final int MAX_LOCAL_SECONDS = 120;
    private static volatile Mode mode = Mode.AUTO;
    private static volatile int localSeconds = 15;

    private CombatPrefs() {
    }

    public static Mode mode() {
        return mode;
    }

    public static void mode(Mode value) {
        mode = value == null ? Mode.AUTO : value;
    }

    public static int localSeconds() {
        return localSeconds;
    }

    public static void localSeconds(int value) {
        localSeconds = Math.max(1, Math.min(120, value));
    }

    public static long localMillis() {
        return (long)localSeconds * 1000L;
    }

    public static boolean accepts(Mode mode, CombatTag.Source source) {
        if (mode == null || source == null || mode == Mode.OFF) {
            return false;
        }
        return mode == Mode.AUTO || source == CombatTag.Source.SERVER;
    }

    public static CombatTag.State shown(long now) {
        CombatTag.State state = CombatTag.current(now);
        return state != null && CombatPrefs.accepts(CombatPrefs.mode(), state.source) ? state : null;
    }

    public static enum Mode {
        AUTO,
        SERVER_ONLY,
        OFF;

    }
}


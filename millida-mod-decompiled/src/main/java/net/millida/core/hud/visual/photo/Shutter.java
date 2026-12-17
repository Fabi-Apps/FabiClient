/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.photo;

import java.io.File;

public final class Shutter {
    public static final long SETTLE_MS = 150L;
    public static final long GIVE_UP_MS = 5000L;
    private static volatile Lens lens;
    private static File file;
    private static Taken taken;
    private static long requestedAt;

    private Shutter() {
    }

    public static void lens(Lens value) {
        lens = value;
    }

    public static boolean ready() {
        return lens != null;
    }

    public static synchronized boolean request(File target, Taken done, long now) {
        if (target == null || done == null || lens == null || Shutter.pending()) {
            return false;
        }
        file = target;
        taken = done;
        requestedAt = now;
        return true;
    }

    public static synchronized boolean pending() {
        return file != null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void poll(long now) {
        Lens current = lens;
        Class<Shutter> clazz = Shutter.class;
        synchronized (Shutter.class) {
            if (file == null || now - requestedAt < 150L) {
                // ** MonitorExit[var5_2] (shouldn't be in output)
                return;
            }
            File target = file;
            Taken done = taken;
            file = null;
            taken = null;
            // ** MonitorExit[var5_2] (shouldn't be in output)
            if (current == null) {
                done.taken(false, "no lens", 0, 0);
                return;
            }
            try {
                current.capture(target, done);
            }
            catch (RuntimeException failed) {
                done.taken(false, failed.toString(), 0, 0);
            }
            return;
        }
    }

    public static synchronized void cancelStale(long now) {
        if (file != null && now - requestedAt > 5000L) {
            Taken done = taken;
            file = null;
            taken = null;
            done.taken(false, "the game did not take the picture", 0, 0);
        }
    }

    static {
        requestedAt = Long.MIN_VALUE;
    }

    public static interface Lens {
        public void capture(File var1, Taken var2);
    }

    public static interface Taken {
        public void taken(boolean var1, String var2, int var3, int var4);
    }
}


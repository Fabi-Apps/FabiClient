/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods.hot;

import java.io.File;

public interface Hotload {
    public Verdict check(File var1);

    public Result load(File var1);

    public static void install(Hotload impl) {
        Slot.current = impl;
    }

    public static Hotload current() {
        return Slot.current;
    }

    public static final class Slot {
        static volatile Hotload current;

        private Slot() {
        }
    }

    public static final class Result {
        public final boolean ok;
        public final String reasonKey;

        public Result(boolean ok, String reasonKey) {
            this.ok = ok;
            this.reasonKey = reasonKey;
        }

        public static Result loaded() {
            return new Result(true, null);
        }

        public static Result failed(String reasonKey) {
            return new Result(false, reasonKey);
        }
    }

    public static final class Verdict {
        public final boolean ok;
        public final String reasonKey;

        public Verdict(boolean ok, String reasonKey) {
            this.ok = ok;
            this.reasonKey = reasonKey;
        }

        public static Verdict yes() {
            return new Verdict(true, null);
        }

        public static Verdict no(String reasonKey) {
            return new Verdict(false, reasonKey);
        }
    }
}


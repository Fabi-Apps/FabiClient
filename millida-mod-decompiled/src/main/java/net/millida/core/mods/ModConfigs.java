/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

public interface ModConfigs {
    public boolean has(String var1);

    public boolean open(String var1);

    public static void install(ModConfigs impl) {
        Slot.current = impl;
    }

    public static ModConfigs current() {
        return Slot.current;
    }

    public static final class Slot {
        static volatile ModConfigs current;

        private Slot() {
        }
    }
}


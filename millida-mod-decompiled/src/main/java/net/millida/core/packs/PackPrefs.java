/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.packs;

import java.util.prefs.Preferences;

public final class PackPrefs {
    private PackPrefs() {
    }

    private static Preferences node() {
        try {
            return Preferences.userRoot().node("net/millida/packs");
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    public static boolean classic() {
        Preferences node = PackPrefs.node();
        return node != null && node.getBoolean("classic", false);
    }

    public static void classic(boolean on) {
        Preferences node = PackPrefs.node();
        if (node == null) {
            return;
        }
        try {
            node.putBoolean("classic", on);
            node.flush();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}


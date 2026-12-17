/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.menu;

public final class MenuEntries {
    private static volatile Runnable hosting;

    private MenuEntries() {
    }

    public static void hosting(Runnable opener) {
        hosting = opener;
    }

    public static boolean hostingReady() {
        return hosting != null;
    }

    public static boolean openHosting() {
        Runnable opener = hosting;
        if (opener == null) {
            return false;
        }
        opener.run();
        return true;
    }
}


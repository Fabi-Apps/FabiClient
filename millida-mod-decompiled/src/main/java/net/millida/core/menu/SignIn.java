/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

public final class SignIn {
    private static volatile Opener opener;

    private SignIn() {
    }

    public static void opener(Opener value) {
        opener = value;
    }

    public static boolean open(Runnable after) {
        Opener each = opener;
        if (each == null) {
            return false;
        }
        each.open(after);
        return true;
    }

    public static interface Opener {
        public void open(Runnable var1);
    }
}


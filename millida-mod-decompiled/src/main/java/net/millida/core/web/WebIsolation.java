/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

import java.util.ArrayList;
import java.util.Locale;

public final class WebIsolation {
    static final String SWITCH = "--disable-web-security";
    private static volatile boolean enforced;

    private WebIsolation() {
    }

    public static String[] strip(String[] args) {
        if (args == null) {
            return null;
        }
        ArrayList<String> kept = new ArrayList<String>(args.length);
        for (String arg : args) {
            if (WebIsolation.disables(arg)) continue;
            kept.add(arg);
        }
        return kept.toArray(new String[0]);
    }

    public static String[] enforce(String[] args) {
        String[] kept = WebIsolation.strip(args);
        enforced = true;
        return kept;
    }

    public static boolean enforced() {
        return enforced;
    }

    static void reset() {
        enforced = false;
    }

    private static boolean disables(String arg) {
        if (arg == null) {
            return false;
        }
        String trimmed = arg.trim();
        return trimmed.equalsIgnoreCase(SWITCH) || trimmed.toLowerCase(Locale.ROOT).startsWith("--disable-web-security=");
    }
}


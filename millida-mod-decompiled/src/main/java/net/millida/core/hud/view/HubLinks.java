/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.Locale;
import java.util.function.Consumer;

public final class HubLinks {
    private static volatile Consumer<String> opener;

    private HubLinks() {
    }

    public static void use(Consumer<String> value) {
        opener = value;
    }

    static boolean available() {
        return opener != null;
    }

    static boolean open(String url) {
        Consumer<String> open = opener;
        if (open == null || !HubLinks.allowed(url)) {
            return false;
        }
        try {
            open.accept(url);
            return true;
        }
        catch (RuntimeException refused) {
            return false;
        }
    }

    static boolean allowed(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.startsWith("https://") || lower.startsWith("millida://");
    }
}


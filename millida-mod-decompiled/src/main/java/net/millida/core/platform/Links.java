/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.platform;

import java.awt.Desktop;
import java.net.URI;
import java.util.Locale;

public final class Links {
    private Links() {
    }

    public static boolean allowed(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.startsWith("millida://") || lower.startsWith("https://");
    }

    public static void open(final String url) {
        if (!Links.allowed(url)) {
            return;
        }
        Thread opener = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    Desktop.getDesktop().browse(new URI(url));
                }
                catch (Exception unavailable) {
                    System.err.println("FabiClient: link not opened, open it by hand: " + url + " (" + unavailable + ")");
                }
            }
        }, "millida-link");
        opener.setDaemon(true);
        opener.start();
    }
}


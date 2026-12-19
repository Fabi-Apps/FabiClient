/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.io.IOException;
import java.util.Locale;
import java.util.regex.Pattern;
import net.millida.core.hud.HudHooks;
import net.millida.core.platform.ModLogger;

public final class MenuLinks {
    private static final Pattern LAUNCHER = Pattern.compile("millida://[A-Za-z0-9._:/?=&%-]{1,512}");

    private MenuLinks() {
    }

    public static boolean allowed(String url) {
        return url != null && (url.startsWith("https://") && url.indexOf(32) < 0 && url.length() <= 2048 || LAUNCHER.matcher(url).matches());
    }

    public static void open(String url) {
        block7: {
            if (!MenuLinks.allowed(url)) {
                return;
            }
            String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            try {
                if (os.contains("mac")) {
                    new ProcessBuilder("open", url).start();
                } else if (os.contains("win")) {
                    new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
                } else {
                    new ProcessBuilder("xdg-open", url).start();
                }
            }
            catch (IOException failed) {
                ModLogger logger = HudHooks.logger();
                if (logger == null) break block7;
                logger.warn("FabiClient: link " + url + " could not be opened: " + failed);
            }
        }
    }
}


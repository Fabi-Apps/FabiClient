/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.platform;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import net.millida.core.platform.ModLogger;

public final class Folders {
    private Folders() {
    }

    public static String[] command(String os, File folder) {
        String name;
        String path = folder.getAbsolutePath();
        String string = name = os == null ? "" : os.toLowerCase(Locale.ROOT);
        if (name.contains("win")) {
            return new String[]{"explorer.exe", path};
        }
        if (name.contains("mac")) {
            return new String[]{"open", path};
        }
        return new String[]{"xdg-open", path};
    }

    public static boolean open(final File folder, final ModLogger logger) {
        if (folder == null || !folder.isDirectory() && !folder.mkdirs()) {
            return false;
        }
        final String[] command = Folders.command(System.getProperty("os.name", ""), folder);
        Thread opener = new Thread(new Runnable(){

            @Override
            public void run() {
                block2: {
                    try {
                        new ProcessBuilder(command).redirectErrorStream(true).start().getInputStream().close();
                    }
                    catch (IOException unavailable) {
                        if (logger == null) break block2;
                        logger.warn("FabiClient: folder not opened, open it by hand: " + folder.getAbsolutePath() + " (" + unavailable + ")");
                    }
                }
            }
        }, "millida-folder");
        opener.setDaemon(true);
        opener.start();
        return true;
    }
}


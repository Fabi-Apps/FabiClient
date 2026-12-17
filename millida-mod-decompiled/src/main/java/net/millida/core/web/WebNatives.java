/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

import java.io.File;

public final class WebNatives {
    private static final String ARCHIVE = ".tar.gz";
    private static final String CHECKSUM = ".tar.gz.sha256";
    private static final String WINDOWS = "windows";
    private static final String[] WINDOWS_LIBRARIES = new String[]{"chrome_elf.dll", "d3dcompiler_47.dll", "icudtl.dat", "jcef.dll", "jcef_helper.exe", "libcef.dll", "libEGL.dll", "libGLESv2.dll"};

    private WebNatives() {
    }

    public static boolean forgetIncomplete(File libraries) {
        File checksum = WebNatives.beside(libraries, CHECKSUM);
        return checksum.isFile() && !WebNatives.complete(libraries) && checksum.delete();
    }

    static boolean complete(File libraries) {
        if (!libraries.isDirectory() || WebNatives.beside(libraries, ARCHIVE).exists()) {
            return false;
        }
        if (!libraries.getName().startsWith(WINDOWS)) {
            String[] entries = libraries.list();
            return entries != null && entries.length > 0;
        }
        for (String library : WINDOWS_LIBRARIES) {
            if (new File(libraries, library).length() != 0L) continue;
            return false;
        }
        return true;
    }

    private static File beside(File libraries, String suffix) {
        return new File(libraries.getParentFile(), libraries.getName() + suffix);
    }
}


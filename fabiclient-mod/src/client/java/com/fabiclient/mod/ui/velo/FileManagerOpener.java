/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo;

import java.io.File;
import java.util.function.Consumer;

/** FabiClient shim for Velo's FileManagerOpener (opens a folder in the OS file manager). */
public final class FileManagerOpener {

    private FileManagerOpener() {
    }

    public static void open(File folder, Consumer<String> status) {
        try {
            String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
            String[] command = os.contains("win") ? new String[] {"explorer", folder.getAbsolutePath()}
                    : os.contains("mac") ? new String[] {"open", folder.getAbsolutePath()}
                    : new String[] {"xdg-open", folder.getAbsolutePath()};
            new ProcessBuilder(command).start();
            status.accept("Carpeta abierta");
        } catch (Exception e) {
            status.accept("No se pudo abrir la carpeta");
        }
    }
}

/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import net.millida.core.MillidaSettings;

public final class SettingsFile {
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private SettingsFile() {
    }

    public static MillidaSettings load(Path file) {
        if (file == null || !Files.isRegularFile(file, new LinkOption[0])) {
            return new MillidaSettings();
        }
        try {
            return MillidaSettings.fromJson(new String(Files.readAllBytes(file), UTF8));
        }
        catch (IOException e) {
            System.err.println("FabiClient: settings file unreadable, defaults used: " + e);
            return new MillidaSettings();
        }
    }

    public static void save(Path file, MillidaSettings settings) {
        if (file != null) {
            SettingsFile.writeAtomically(file, settings.toJson(), "settings");
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean writeAtomically(Path file, String text, String what) {
        Path temp = null;
        try {
            Files.createDirectories(file.getParent(), new FileAttribute[0]);
            temp = Files.createTempFile(file.getParent(), "millida", ".part", new FileAttribute[0]);
            Files.write(temp, text.getBytes(UTF8), new OpenOption[0]);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        }
        catch (IOException e) {
            boolean bl2;
            try {
                System.err.println("FabiClient: " + what + " not saved: " + e);
                bl2 = false;
                if (temp == null) return bl2;
            }
            catch (Throwable throwable) {
                if (temp == null) throw throwable;
                try {
                    Files.deleteIfExists(temp);
                    throw throwable;
                }
                catch (IOException stuck) {
                    System.err.println("FabiClient: temporary " + what + " file left behind: " + stuck);
                }
                throw throwable;
            }
            try {
                Files.deleteIfExists(temp);
                return bl2;
            }
            catch (IOException stuck) {
                System.err.println("FabiClient: temporary " + what + " file left behind: " + stuck);
            }
            return bl2;
        }
    }
}


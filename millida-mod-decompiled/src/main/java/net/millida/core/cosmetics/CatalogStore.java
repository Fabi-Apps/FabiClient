/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import net.millida.core.cache.TextureStore;

public final class CatalogStore {
    static final int MAX_FILE_BYTES = 0x800000;
    private static final int MAX_ETAG_LENGTH = 256;
    private static final String FORMAT = "millida-catalog-1";
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private final Path file;
    private final String modVersion;

    public CatalogStore(Path file, String modVersion) {
        this.file = file;
        this.modVersion = modVersion;
    }

    Entry read(String request) {
        try {
            if (!Files.isRegularFile(this.file, new LinkOption[0]) || Files.size(this.file) > 0x800000L) {
                return null;
            }
            String[] parts = new String(Files.readAllBytes(this.file), UTF8).split("\n", 5);
            if (parts.length != 5 || !FORMAT.equals(parts[0]) || !this.requestKey(request).equals(parts[1])) {
                return null;
            }
            String etag = parts[2];
            String body = parts[4];
            return CatalogStore.sendable(etag) && CatalogStore.seal(etag, body).equals(parts[3]) ? new Entry(etag, body) : null;
        }
        catch (IOException unreadable) {
            return null;
        }
        catch (RuntimeException refused) {
            return null;
        }
    }

    void write(String request, String etag, String body) {
        if (!CatalogStore.sendable(etag)) {
            return;
        }
        byte[] bytes = ("millida-catalog-1\n" + this.requestKey(request) + '\n' + etag + '\n' + CatalogStore.seal(etag, body) + '\n' + body).getBytes(UTF8);
        if (bytes.length > 0x800000) {
            return;
        }
        Path part = null;
        try {
            Files.createDirectories(this.file.getParent(), new FileAttribute[0]);
            part = Files.createTempFile(this.file.getParent(), "catalog", ".part", new FileAttribute[0]);
            Files.write(part, bytes, new OpenOption[0]);
            try {
                Files.move(part, this.file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(part, this.file, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException unwritable) {
            CatalogStore.drop(part);
        }
        catch (RuntimeException refused) {
            CatalogStore.drop(part);
        }
    }

    private static void drop(Path part) {
        if (part != null) {
            part.toFile().delete();
        }
    }

    private String requestKey(String request) {
        return TextureStore.digest((request + '\n' + this.modVersion).getBytes(UTF8));
    }

    private static String seal(String etag, String body) {
        return TextureStore.digest((etag + '\n' + body).getBytes(UTF8));
    }

    private static boolean sendable(String etag) {
        if (etag == null || etag.isEmpty() || etag.length() > 256) {
            return false;
        }
        for (int i = 0; i < etag.length(); ++i) {
            if (etag.charAt(i) >= ' ' && etag.charAt(i) <= '~') continue;
            return false;
        }
        return true;
    }

    static final class Entry {
        final String etag;
        final String body;

        Entry(String etag, String body) {
            this.etag = etag;
            this.body = body;
        }
    }
}


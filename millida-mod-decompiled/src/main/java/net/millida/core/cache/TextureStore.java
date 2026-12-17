/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cache;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class TextureStore {
    private final Path root;
    private static final int MAX_KEYS = 4096;
    private static final Map<String, String> KEYS = new ConcurrentHashMap<String, String>();

    public TextureStore(Path root) {
        this.root = root;
    }

    public static String digest(byte[] data) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return TextureStore.hex(sha.digest(data));
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 missing", e);
        }
    }

    public static String keyOf(String identity) {
        String known = KEYS.get(identity);
        if (known != null) {
            return known;
        }
        if (KEYS.size() >= 4096) {
            KEYS.clear();
        }
        String key = TextureStore.digest(identity.getBytes(Charset.forName("UTF-8")));
        KEYS.put(identity, key);
        return key;
    }

    static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            out.append(Character.forDigit(value >> 4 & 0xF, 16));
            out.append(Character.forDigit(value & 0xF, 16));
        }
        return out.toString();
    }

    public Path pathFor(String key) {
        String safe = TextureStore.sanitise(key);
        return this.root.resolve(safe.substring(0, 2)).resolve(safe + ".png");
    }

    public byte[] read(String key) {
        Path file = this.pathFor(key);
        if (!Files.isRegularFile(file, new LinkOption[0])) {
            return null;
        }
        try {
            return Files.readAllBytes(file);
        }
        catch (IOException e) {
            return null;
        }
    }

    public Path write(String key, byte[] data) {
        Path file = this.pathFor(key);
        try {
            Files.createDirectories(file.getParent(), new FileAttribute[0]);
            Path temp = Files.createTempFile(file.getParent(), "tex", ".part", new FileAttribute[0]);
            Files.write(temp, data, new OpenOption[0]);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return file;
        }
        catch (IOException e) {
            return null;
        }
    }

    public Path store(byte[] data) {
        return this.write(TextureStore.digest(data), data);
    }

    static String sanitise(String key) {
        StringBuilder out = new StringBuilder();
        for (char c : key.toCharArray()) {
            if (c >= 'a' && c <= 'z' || c >= '0' && c <= '9') {
                out.append(c);
                continue;
            }
            if (c < 'A' || c > 'Z') continue;
            out.append(Character.toLowerCase(c));
        }
        String safe = out.toString();
        if (safe.length() < 8) {
            safe = TextureStore.digest(key.getBytes(Charset.forName("UTF-8")));
        }
        return safe.length() > 64 ? safe.substring(0, 64) : safe;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

public final class SkinTexture {
    private final String url;
    private final Path file;
    private final String stamp;
    private final boolean body;

    private SkinTexture(String url, Path file, String stamp, boolean body) {
        this.url = url;
        this.file = file;
        this.stamp = stamp;
        this.body = body;
    }

    public static SkinTexture remote(String url) {
        return url == null || url.trim().isEmpty() ? null : new SkinTexture(url.trim(), null, "", false);
    }

    public static SkinTexture local(Path file) {
        return file == null ? null : new SkinTexture(null, file, SkinTexture.stampOf(file), false);
    }

    static String stampOf(Path file) {
        try {
            BasicFileAttributes attributes = Files.readAttributes(file, BasicFileAttributes.class, new LinkOption[0]);
            return attributes.size() + "-" + attributes.lastModifiedTime().toMillis();
        }
        catch (IOException e) {
            return "0-0";
        }
    }

    public String url() {
        return this.url;
    }

    public Path file() {
        return this.file;
    }

    public SkinTexture asBody() {
        return this.body ? this : new SkinTexture(this.url, this.file, this.stamp, true);
    }

    public boolean isBody() {
        return this.body;
    }

    public boolean isRemote() {
        return this.url != null;
    }

    public String identity() {
        return this.url != null ? this.url : this.file + "@" + this.stamp;
    }

    public boolean equals(Object other) {
        if (!(other instanceof SkinTexture)) {
            return false;
        }
        SkinTexture texture = (SkinTexture)other;
        return SkinTexture.equal(this.url, texture.url) && SkinTexture.equal(this.file, texture.file) && SkinTexture.equal(this.stamp, texture.stamp) && this.body == texture.body;
    }

    private static boolean equal(Object left, Object right) {
        return left == null ? right == null : left.equals(right);
    }

    public int hashCode() {
        int result = this.url == null ? 0 : this.url.hashCode();
        result = 31 * result + (this.file == null ? 0 : this.file.hashCode());
        result = 31 * result + (this.stamp == null ? 0 : this.stamp.hashCode());
        return 31 * result + (this.body ? 1 : 0);
    }

    public String toString() {
        return "SkinTexture[" + this.identity() + "]";
    }
}


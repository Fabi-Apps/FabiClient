/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

public final class Track {
    public final String id;
    public final String title;
    public final String artist;
    public final String file;
    public final int seconds;
    public final String license;
    public final String source;
    public final String sha;

    public Track(String id, String title, String artist, String file, int seconds, String license, String source, String sha) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.file = file;
        this.seconds = Math.max(0, seconds);
        this.license = license;
        this.source = source;
        this.sha = sha == null ? "" : sha;
    }

    public long millis() {
        return (long)this.seconds * 1000L;
    }

    public int seed() {
        int h = 17;
        for (int i = 0; i < this.id.length(); ++i) {
            h = h * 31 + this.id.charAt(i);
        }
        return h;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

public final class MediaState {
    public static final int MAX_COVER = 64;
    public final String title;
    public final String artist;
    public final String app;
    public final int coverSize;
    public final int[] cover;
    public final String coverKey;
    public final long positionMillis;
    public final long durationMillis;
    public final boolean playing;
    public final boolean canSeek;
    public final long sampledAt;

    public MediaState(String title, String artist, int coverSize, int[] cover, String coverKey, long positionMillis, long durationMillis, boolean playing, long sampledAt) {
        this(title, artist, coverSize, cover, coverKey, positionMillis, durationMillis, playing, false, sampledAt);
    }

    public MediaState(String title, String artist, int coverSize, int[] cover, String coverKey, long positionMillis, long durationMillis, boolean playing, boolean canSeek, long sampledAt) {
        this(title, artist, "", coverSize, cover, coverKey, positionMillis, durationMillis, playing, canSeek, sampledAt);
    }

    public MediaState(String title, String artist, String app, int coverSize, int[] cover, String coverKey, long positionMillis, long durationMillis, boolean playing, boolean canSeek, long sampledAt) {
        this.title = title == null ? "" : title.trim();
        this.artist = artist == null ? "" : artist.trim();
        this.app = app == null ? "" : app.trim();
        boolean validCover = cover != null && coverSize > 0 && coverSize <= 64 && cover.length == coverSize * coverSize && coverKey != null && !coverKey.isEmpty();
        this.coverSize = validCover ? coverSize : 0;
        this.cover = (int[])(validCover ? cover : null);
        this.coverKey = validCover ? coverKey : null;
        this.durationMillis = Math.max(0L, durationMillis);
        this.positionMillis = Math.max(0L, positionMillis);
        this.playing = playing;
        this.canSeek = canSeek && this.durationMillis > 0L;
        this.sampledAt = sampledAt;
    }

    public boolean hasCover() {
        return this.cover != null;
    }

    public long position(long now) {
        long at = this.playing ? this.positionMillis + Math.max(0L, now - this.sampledAt) : this.positionMillis;
        return this.durationMillis > 0L ? Math.min(at, this.durationMillis) : at;
    }

    public MediaState seekedTo(long position, long now) {
        long at = this.durationMillis > 0L ? Math.min(Math.max(0L, position), this.durationMillis) : Math.max(0L, position);
        return new MediaState(this.title, this.artist, this.app, this.coverSize, this.cover, this.coverKey, at, this.durationMillis, this.playing, this.canSeek, now);
    }

    public float progress(long now) {
        return this.durationMillis <= 0L ? 0.0f : (float)this.position(now) / (float)this.durationMillis;
    }
}


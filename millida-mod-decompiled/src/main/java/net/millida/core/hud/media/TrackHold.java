/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import net.millida.core.hud.media.MediaState;

final class TrackHold {
    static final long GRACE_MILLIS = 1500L;
    private MediaState shown;
    private MediaState pending;
    private boolean waiting;
    private long waitingSince;

    TrackHold() {
    }

    synchronized void offer(MediaState next, long now) {
        if (this.shown == null || next != null && TrackHold.sameTrack(this.shown, next)) {
            this.shown = next;
            this.waiting = false;
            this.pending = null;
            return;
        }
        if (next != null && TrackHold.complete(next, this.shown)) {
            this.shown = next;
            this.waiting = false;
            this.pending = null;
            return;
        }
        if (!this.waiting) {
            this.waiting = true;
            this.waitingSince = now;
        }
        this.pending = next;
    }

    synchronized MediaState shown(long now) {
        if (this.waiting && now - this.waitingSince >= 1500L) {
            this.shown = this.pending;
            this.waiting = false;
            this.pending = null;
        }
        return this.shown;
    }

    synchronized void replace(MediaState state) {
        this.shown = state;
        this.waiting = false;
        this.pending = null;
    }

    static boolean sameTrack(MediaState a, MediaState b) {
        return a.title.equals(b.title) && a.artist.equals(b.artist);
    }

    static boolean complete(MediaState next, MediaState current) {
        return !(!next.hasCover() && current.hasCover() || next.durationMillis <= 0L && current.durationMillis > 0L);
    }
}


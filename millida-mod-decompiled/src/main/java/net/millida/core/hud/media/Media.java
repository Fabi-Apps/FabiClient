/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import java.util.Collections;
import java.util.List;
import net.millida.core.hud.media.MediaOrigin;
import net.millida.core.hud.media.MediaSource;
import net.millida.core.hud.media.MediaState;
import net.millida.core.hud.media.NoMedia;

public final class Media {
    private static volatile MediaSource source = NoMedia.INSTANCE;

    private Media() {
    }

    public static void use(MediaSource value) {
        source = value == null ? NoMedia.INSTANCE : value;
    }

    public static MediaSource source() {
        return source;
    }

    public static MediaState state() {
        try {
            MediaState state = source.state();
            return state == null || state.title.isEmpty() ? null : state;
        }
        catch (RuntimeException broken) {
            return null;
        }
    }

    public static void next() {
        try {
            source.next();
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static void previous() {
        try {
            source.previous();
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static void seek(float fraction) {
        MediaState state = Media.state();
        if (state == null || !state.canSeek) {
            return;
        }
        float clamped = Math.max(0.0f, Math.min(1.0f, fraction));
        try {
            source.seek(Math.round((double)clamped * (double)state.durationMillis));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static int volume() {
        try {
            return source.volume();
        }
        catch (RuntimeException broken) {
            return -1;
        }
    }

    public static void volume(int percent) {
        try {
            source.volume(Math.max(0, Math.min(100, percent)));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static List<MediaOrigin> origins() {
        try {
            List<MediaOrigin> found = source.origins();
            return found == null ? Collections.emptyList() : found;
        }
        catch (RuntimeException broken) {
            return Collections.emptyList();
        }
    }

    public static void origin(String id) {
        if (id == null || id.isEmpty()) {
            return;
        }
        try {
            source.origin(id);
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static void toggle() {
        MediaState state = Media.state();
        try {
            if (state != null && state.playing) {
                source.pause();
            } else {
                source.play();
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }
}


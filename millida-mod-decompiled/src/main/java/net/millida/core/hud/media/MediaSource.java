/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import java.util.Collections;
import java.util.List;
import net.millida.core.hud.media.MediaOrigin;
import net.millida.core.hud.media.MediaState;

public interface MediaSource {
    public MediaState state();

    public void play();

    public void pause();

    public void next();

    public void previous();

    default public void seek(long positionMillis) {
    }

    default public int volume() {
        return -1;
    }

    default public void volume(int percent) {
    }

    default public List<MediaOrigin> origins() {
        return Collections.emptyList();
    }

    default public void origin(String id) {
    }
}


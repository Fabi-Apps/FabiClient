/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import net.millida.core.hud.media.MediaSource;
import net.millida.core.hud.media.MediaState;

public final class NoMedia
implements MediaSource {
    public static final NoMedia INSTANCE = new NoMedia();

    private NoMedia() {
    }

    @Override
    public MediaState state() {
        return null;
    }

    @Override
    public void play() {
    }

    @Override
    public void pause() {
    }

    @Override
    public void next() {
    }

    @Override
    public void previous() {
    }
}


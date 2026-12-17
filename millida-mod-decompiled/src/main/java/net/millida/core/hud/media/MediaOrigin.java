/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

public final class MediaOrigin {
    public final String id;
    public final String name;
    public final boolean playing;
    public final boolean current;

    public MediaOrigin(String id, String name, boolean playing, boolean current) {
        this.id = id == null ? "" : id;
        this.name = name == null || name.trim().isEmpty() ? this.id : name.trim();
        this.playing = playing;
        this.current = current;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.event;

import net.millida.core.hud.HudSnapshot;

public final class TickEvent {
    public final HudSnapshot game;
    public final long now;

    public TickEvent(HudSnapshot game, long now) {
        this.game = game;
        this.now = now;
    }
}


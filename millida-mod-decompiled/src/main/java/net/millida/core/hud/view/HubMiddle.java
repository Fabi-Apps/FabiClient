/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.view.Hub;

public final class HubMiddle {
    static final long HOLD_MILLIS = 180L;
    private static final HubMiddle SHARED = new HubMiddle();
    private boolean wasDown;
    private boolean waiting;
    private boolean pickAsked;
    private long since;

    HubMiddle() {
    }

    public static HubMiddle shared() {
        return SHARED;
    }

    public boolean defersPick(boolean down) {
        if (!down || !Hub.wheelOnMiddle()) {
            return false;
        }
        this.pickAsked = true;
        return true;
    }

    public Step tick(boolean down, boolean inWorld, long now) {
        return this.step(down, inWorld && Hub.wheelOnMiddle(), now);
    }

    Step step(boolean down, boolean ready, long now) {
        boolean pressed = down && !this.wasDown;
        this.wasDown = down;
        if (!ready) {
            this.waiting = false;
            this.pickAsked = false;
            return Step.NONE;
        }
        if (pressed) {
            this.waiting = true;
            this.since = now;
        }
        if (down) {
            if (!this.waiting || now - this.since < 180L) {
                return Step.NONE;
            }
            this.waiting = false;
            this.pickAsked = false;
            return Step.WHEEL;
        }
        boolean pick = this.pickAsked;
        this.waiting = false;
        this.pickAsked = false;
        return pick ? Step.PICK : Step.NONE;
    }

    public static enum Step {
        NONE,
        WHEEL,
        PICK;

    }
}


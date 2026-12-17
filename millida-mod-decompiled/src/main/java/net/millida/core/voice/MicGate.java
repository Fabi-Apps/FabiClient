/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

public final class MicGate {
    public static final long PTT_HOLD_MILLIS = 15000L;
    public static final long METER_LEASE_MILLIS = 2000L;
    private volatile boolean keyDown;
    private volatile long releasedAt = -4611686018427387904L;
    private volatile long meterAt = -4611686018427387904L;

    public void key(boolean down, long now) {
        if (this.keyDown && !down) {
            this.releasedAt = now;
        }
        this.keyDown = down;
    }

    public void meter(long now) {
        this.meterAt = now;
    }

    public boolean meterVisible(long now) {
        return now - this.meterAt < 2000L;
    }

    public boolean open(long now, boolean onboarded, boolean pushToTalk, boolean muted, boolean deafened) {
        boolean keyHeld;
        if (this.meterVisible(now)) {
            return true;
        }
        if (muted || deafened) {
            return false;
        }
        boolean bl = keyHeld = this.keyDown || now - this.releasedAt < 15000L;
        if (keyHeld) {
            return true;
        }
        return onboarded && !pushToTalk;
    }

    public void reset() {
        this.keyDown = false;
        this.releasedAt = -4611686018427387904L;
    }
}


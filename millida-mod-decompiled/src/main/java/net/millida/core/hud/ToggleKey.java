/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

public final class ToggleKey {
    private boolean on;
    private boolean forced;

    public boolean tick(boolean enabled, int presses, boolean blocked) {
        if (!enabled) {
            this.on = false;
        } else if (presses % 2 == 1) {
            this.on = !this.on;
        }
        this.forced = this.on && !blocked;
        return this.forced;
    }

    public boolean on() {
        return this.on;
    }

    public boolean forced() {
        return this.forced;
    }

    public void reset() {
        this.on = false;
        this.forced = false;
    }
}


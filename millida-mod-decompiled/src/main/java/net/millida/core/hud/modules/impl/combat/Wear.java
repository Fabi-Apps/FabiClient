/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

final class Wear {
    static final int GOOD = -10566067;
    static final int FAIR = -11170;
    static final int POOR = -24243;
    static final int BAD = -38050;

    private Wear() {
    }

    static int color(float fraction) {
        if (fraction > 0.6f) {
            return -10566067;
        }
        if (fraction > 0.35f) {
            return -11170;
        }
        return fraction > 0.15f ? -24243 : -38050;
    }
}


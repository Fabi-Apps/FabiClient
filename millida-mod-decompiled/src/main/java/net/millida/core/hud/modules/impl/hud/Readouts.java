/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

final class Readouts {
    static final String DASH = "\u2014";

    private Readouts() {
    }

    static String labelled(boolean label, String name, String value) {
        return label ? name + ": " + value : value;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

public interface Labeled {
    public String label();

    default public boolean plus() {
        return false;
    }
}


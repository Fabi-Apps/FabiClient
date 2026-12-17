/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.overlay;

final class HealthBarLook {
    static final String HURT = "hurt";
    static final String AIM = "aim";
    static final String HURT_OR_AIM = "hurt_or_aim";
    static final String ALWAYS = "always";
    boolean players = true;
    boolean mobs = true;
    String when = "hurt_or_aim";
    int range = 32;
    int size = 100;
    boolean gradient = true;
    int color = -11151782;
    boolean chip = true;
    boolean absorption = true;

    HealthBarLook() {
    }
}


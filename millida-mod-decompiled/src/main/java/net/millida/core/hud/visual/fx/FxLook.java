/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;

public final class FxLook {
    public String style = "";
    public String colorMode = "solid";
    public int color = -1;
    public int color2 = -1;
    public int size = 5;
    public int count = 10;
    public int speed = 5;
    public int length = 5;
    public int life = 5;
    public float glow = 0.6f;
    public float opacity = 1.0f;
    public boolean sparks;
    public boolean redHit;
    public String texture = "";
    public int entity = -1;
    public boolean player;
    public String fall = "";
    public float turbulence;
    public String blend = "";

    public FxLook set(String lookStyle, String mode, int first, int second) {
        this.style = lookStyle == null ? "" : lookStyle;
        this.colorMode = mode == null ? "solid" : mode;
        this.color = first;
        this.color2 = second;
        return this;
    }

    public int pick(float t, long now) {
        return FxColor.pick(this.colorMode, this.color, this.color2, t, now);
    }

    public boolean is(String value) {
        return value.equals(this.style);
    }
}


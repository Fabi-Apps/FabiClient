/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.anim;

import net.millida.core.hud.modules.impl.visuals.Animations;

public final class Poses {
    public static final float SCREEN_SCALE = 0.96f;
    public static final float SCREEN_RISE = 4.0f;
    public static final float SCREEN_SLIDE = 16.0f;
    public static final float CHAT_RISE = 14.0f;
    public static final float TAB_SCALE = 1.0f;
    public static final float TAB_DROP = 0.0f;
    public static final float TITLE_SCALE = 1.0f;
    public static final float BOSS_DROP = -14.0f;
    public static final float SCOREBOARD_SHIFT = 40.0f;
    public static final float SCREEN_CINEMA_SCALE = 1.12f;
    public static final float SCREEN_SHARDS_SCALE = 0.985f;

    private Poses() {
    }

    public static float[] screen(float progress, Animations.ScreenStyle style) {
        return new float[]{1.0f, 0.0f};
    }

    public static float[] screen(float progress, boolean slide) {
        return new float[]{1.0f, 0.0f};
    }
}


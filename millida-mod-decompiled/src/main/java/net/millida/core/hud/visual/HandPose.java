/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.ModuleState;

public final class HandPose {
    public static final String VANILLA = "vanilla";
    public static final String SMOOTH = "smooth";
    public static final String SLIDE = "slide";
    public static final String PUNCH = "punch";
    public static final String SPIN = "spin";
    public static final String LOW = "low";
    public static final String CHOP = "chop";
    public static final String JUICY = "juicy";
    public static final String SMASH = "smash";
    public static final String BLOCK_HIT = "block_hit";
    public static final String DOWN = "down";
    public static final String EXHIBITION = "exhibition";
    static final float JUICY_MAIN = 0.8f;
    public static final int TX = 0;
    public static final int TY = 1;
    public static final int TZ = 2;
    public static final int YAW = 3;
    public static final int ROLL = 4;
    public static final int PITCH = 5;
    public static final int YAW_BACK = 6;
    public static final int SWING_SIZE = 7;
    public static final int SCALE = 3;
    public static final int ROT_X = 4;
    public static final int ROT_Y = 5;
    public static final int ROT_Z = 6;
    public static final int PLACE_SIZE = 7;
    static final float OFFSET_UNIT = 0.01f;

    private HandPose() {
    }

    public static String[] styles() {
        return new String[]{VANILLA, "\u041e\u0431\u044b\u0447\u043d\u044b\u0439", SMOOTH, "\u041f\u043b\u0430\u0432\u043d\u044b\u0439", SLIDE, "\u0421\u043a\u043e\u043b\u044c\u0436\u0435\u043d\u0438\u0435", PUNCH, "\u0422\u044b\u0447\u043e\u043a", SPIN, "\u0412\u0440\u0430\u0449\u0435\u043d\u0438\u0435", LOW, "\u041d\u0438\u0437\u043a\u0438\u0439", CHOP, "\u0420\u0443\u0431\u044f\u0449\u0438\u0439", JUICY, "\u0421\u043e\u0447\u043d\u044b\u0439 \u0443\u0434\u0430\u0440", SMASH, "\u0421\u043c\u044d\u0448", BLOCK_HIT, "\u0411\u043b\u043e\u043a 1.7", DOWN, "\u0423\u0434\u0430\u0440 \u0432\u043d\u0438\u0437", EXHIBITION, "Exhibition"};
    }

    public static String[] plusStyles() {
        return new String[]{SMASH, EXHIBITION};
    }

    public static void swing(String style, float progress, int side, float[] out) {
        float p = Math.max(0.0f, Math.min(1.0f, progress));
        float square = (float)Math.sin((double)(p * p) * Math.PI);
        float root = (float)Math.sin(Math.sqrt(p) * Math.PI);
        out[0] = 0.0f;
        out[1] = 0.0f;
        out[2] = 0.0f;
        out[3] = (float)side * 45.0f;
        out[4] = 0.0f;
        out[5] = 0.0f;
        out[6] = (float)side * -45.0f;
        if (SMOOTH.equals(style)) {
            out[3] = (float)side * (45.0f - root * 20.0f);
            out[4] = (float)side * root * -20.0f;
            out[5] = root * -65.0f;
        } else if (SLIDE.equals(style)) {
            out[1] = -0.08f * root;
            out[4] = (float)side * root * -35.0f;
            out[5] = root * -30.0f;
        } else if (PUNCH.equals(style)) {
            out[2] = -0.3f * root;
            out[5] = root * -15.0f;
        } else if (SPIN.equals(style)) {
            out[5] = -360.0f * p;
        } else if (LOW.equals(style)) {
            out[1] = -0.15f * root;
            out[3] = (float)side * (45.0f - square * 20.0f);
            out[4] = (float)side * root * -20.0f;
            out[5] = root * -50.0f;
        } else if (CHOP.equals(style)) {
            out[4] = (float)side * root * -10.0f;
            out[5] = root * -110.0f;
        } else if (JUICY.equals(style)) {
            HandPose.juicy(p, side, out);
        } else if (SMASH.equals(style)) {
            HandPose.smash(p, side, out);
        } else if (BLOCK_HIT.equals(style)) {
            HandPose.blockHit(p, side, root, square, out);
        } else if (DOWN.equals(style)) {
            out[1] = -0.22f * root;
            out[2] = -0.12f * (float)Math.sin((double)p * Math.PI);
            out[3] = (float)side * (45.0f - square * 10.0f);
            out[4] = (float)side * root * -8.0f;
            out[5] = root * -55.0f;
        } else if (EXHIBITION.equals(style)) {
            HandPose.exhibition(p, side, root, out);
        } else {
            out[3] = (float)side * (45.0f + square * -20.0f);
            out[4] = (float)side * root * -20.0f;
            out[5] = root * -80.0f;
        }
    }

    static void juicy(float p, int side, float[] out) {
        float main = Math.min(1.0f, p / 0.8f);
        float arc = (float)Math.sin(Math.sqrt(main) * Math.PI);
        float early = (float)Math.sin((double)(main * main) * Math.PI);
        float thrust = (float)Math.sin((double)main * Math.PI);
        float settle = p <= 0.8f ? 0.0f : (float)Math.sin((double)((p - 0.8f) / 0.19999999f) * Math.PI);
        out[0] = (float)side * -0.06f * thrust;
        out[1] = -0.06f * arc + 0.02f * settle;
        out[2] = -0.36f * thrust + 0.05f * settle;
        out[3] = (float)side * (45.0f - early * 28.0f);
        out[4] = (float)side * (arc * -28.0f + settle * 5.0f);
        out[5] = arc * -100.0f + settle * 12.0f;
    }

    static void smash(float p, int side, float[] out) {
        float windUp = HandPose.phase(p, 0.0f, 0.25f) * (1.0f - HandPose.phase(p, 0.25f, 0.4f));
        float hit = HandPose.phase(p, 0.25f, 0.5f) * (1.0f - HandPose.phase(p, 0.6f, 1.0f));
        out[1] = 0.08f * windUp - 0.14f * hit;
        out[2] = -0.12f * hit;
        out[3] = (float)side * (45.0f - hit * 15.0f);
        out[4] = (float)side * hit * -15.0f;
        out[5] = windUp * 30.0f - hit * 125.0f;
    }

    static void blockHit(float p, int side, float root, float square, float[] out) {
        float stance = (float)Math.sin((double)p * Math.PI);
        out[0] = (float)side * -0.14f * stance;
        out[1] = 0.08f * stance - 0.05f * root;
        out[3] = (float)side * (45.0f - stance * 15.0f - square * 20.0f);
        out[4] = (float)side * root * -20.0f;
        out[5] = stance * -80.0f - root * 30.0f;
        out[6] = (float)side * (-45.0f + stance * 105.0f);
    }

    static void exhibition(float p, int side, float root, float[] out) {
        float stance = (float)Math.sin((double)p * Math.PI);
        out[0] = (float)side * -0.14f * stance;
        out[1] = 0.08f * stance + 0.12f * root;
        out[3] = (float)side * (45.0f - stance * 15.0f);
        out[4] = (float)side * root * -28.0f;
        out[5] = stance * -80.0f - root * 41.0f;
        out[6] = (float)side * (-45.0f + stance * 105.0f);
    }

    static float phase(float p, float from, float to) {
        if (p <= from) {
            return 0.0f;
        }
        if (p >= to) {
            return 1.0f;
        }
        float t = (p - from) / (to - from);
        return t * t * (3.0f - 2.0f * t);
    }

    public static void place(ModuleState state, int side, float[] out) {
        String prefix = side > 0 ? "right" : "left";
        out[0] = (float)(side * state.integer(prefix + "X")) * 0.01f;
        out[1] = (float)state.integer(prefix + "Y") * 0.01f;
        out[2] = (float)state.integer(prefix + "Z") * 0.01f;
        out[3] = (float)state.integer(prefix + "Scale") / 100.0f;
        out[4] = state.integer("pitch");
        out[5] = side * state.integer("yaw");
        out[6] = side * state.integer("roll");
    }

    public static int swingTicks(int vanillaTicks, int speedPercent) {
        if (speedPercent <= 0) {
            return vanillaTicks;
        }
        return Math.max(2, Math.round((float)vanillaTicks * 100.0f / (float)speedPercent));
    }

    public static void swordBlock(int side, float[] out) {
        out[0] = (float)side * -0.14f;
        out[1] = 0.08f;
        out[2] = 0.0f;
        out[3] = (float)side * 30.0f;
        out[4] = 0.0f;
        out[5] = -80.0f;
        out[6] = (float)side * 60.0f;
    }

    public static void useSwing(float progress, int side, float[] out) {
        float p = Math.max(0.0f, Math.min(1.0f, progress));
        float root = (float)Math.sin(Math.sqrt(p) * Math.PI);
        out[0] = (float)side * -0.4f * root;
        out[1] = 0.2f * (float)Math.sin(Math.sqrt(p) * Math.PI * 2.0);
        out[2] = -0.2f * (float)Math.sin((double)p * Math.PI);
        out[3] = 0.0f;
        out[4] = (float)side * root * -20.0f;
        out[5] = root * -80.0f;
        out[6] = 0.0f;
    }
}


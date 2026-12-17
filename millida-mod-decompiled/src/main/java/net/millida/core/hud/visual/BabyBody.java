/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.VisualEffects;

public final class BabyBody {
    public static final float HEAD_Y = 16.0f;
    public static final float HEAD_Z = 0.0f;
    public static final float HEAD_SCALE = 0.75f;
    public static final float BODY_Y = 24.0f;
    public static final float BODY_SCALE = 0.5f;
    static final float NECK = 24.0f;
    static final float HEAD_SIZE = 8.0f;
    public static final int X = 0;
    public static final int Y = 1;
    public static final int Z = 2;
    public static final int SCALE = 3;
    public static final int POSE_SIZE = 4;

    private BabyBody() {
    }

    public static void head(float[] pose) {
        pose[0] = pose[0] * 0.75f;
        pose[1] = (pose[1] + 16.0f) * 0.75f;
        pose[2] = (pose[2] + 0.0f) * 0.75f;
        pose[3] = pose[3] * 0.75f;
    }

    public static void body(float[] pose) {
        pose[0] = pose[0] * 0.5f;
        pose[1] = (pose[1] + 24.0f) * 0.5f;
        pose[2] = pose[2] * 0.5f;
        pose[3] = pose[3] * 0.5f;
    }

    public static float scale(boolean head) {
        return head ? 0.75f : 0.5f;
    }

    public static float drop(boolean head) {
        return head ? 16.0f : 24.0f;
    }

    public static float[] part(float[] matrix, boolean head) {
        float scale = BabyBody.scale(head);
        int i = 0;
        while (i < 12) {
            int n = i++;
            matrix[n] = matrix[n] * scale;
        }
        matrix[7] = matrix[7] + BabyBody.drop(head) * scale;
        return matrix;
    }

    public static float heightShare() {
        float[] pose = new float[]{0.0f, 0.0f, 0.0f, 1.0f};
        BabyBody.head(pose);
        float babyTop = 24.0f - (pose[1] - 8.0f * pose[3]);
        return babyTop / 32.0f;
    }

    public static float move(float grown) {
        return grown * 0.5f;
    }

    public static boolean wanted(boolean self) {
        ModuleState state = VisualEffects.state("baby_mode");
        return state != null && state.bool(self ? "self" : "others");
    }
}


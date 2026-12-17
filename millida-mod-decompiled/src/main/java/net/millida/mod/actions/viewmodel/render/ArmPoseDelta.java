/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions.viewmodel.render;

import net.millida.mod.actions.viewmodel.config.ViewmodelConfig;
import net.millida.mod.actions.viewmodel.config.ViewmodelSetting;

public final class ArmPoseDelta {
    public static final String BASE_POSE_ANIMATION = "animation.player.first_person_empty_hand";
    public static final String[] ARM_BONES = new String[]{"rightarm", "leftarm"};
    public static final int RIGHT = 0;
    public static final int LEFT = 1;
    private static final float[] ROTATION_SIGN = new float[]{-1.0f, -1.0f, 1.0f};
    private static final float DEG_TO_RAD = (float)Math.PI / 180;
    private static final ViewmodelSetting[] OFFSET = new ViewmodelSetting[]{ViewmodelSetting.OFFSET_X, ViewmodelSetting.OFFSET_Y, ViewmodelSetting.OFFSET_Z};
    private static final ViewmodelSetting[] SCALE = new ViewmodelSetting[]{ViewmodelSetting.SCALE_X, ViewmodelSetting.SCALE_Y, ViewmodelSetting.SCALE_Z};
    private static final ViewmodelSetting[] ROTATION = new ViewmodelSetting[]{ViewmodelSetting.ROTATION_X, ViewmodelSetting.ROTATION_Y, ViewmodelSetting.ROTATION_Z};
    private static final float[][] CONTRIBUTION = new float[2][9];

    private ArmPoseDelta() {
    }

    public static void beginFrame() {
        for (float[] var3 : CONTRIBUTION) {
            var3[5] = 0.0f;
            var3[4] = 0.0f;
            var3[3] = 0.0f;
            var3[2] = 0.0f;
            var3[1] = 0.0f;
            var3[0] = 0.0f;
            var3[8] = 1.0f;
            var3[7] = 1.0f;
            var3[6] = 1.0f;
        }
    }

    public static void apply(ViewmodelConfig var0, int var1, float[] var2, float var3) {
        float[] var4 = CONTRIBUTION[var1];
        for (int var5 = 0; var5 < 3; ++var5) {
            float var6 = var0.get(var1, ROTATION[var5]);
            float var7 = var0.get(var1, OFFSET[var5]);
            float var8 = var0.get(var1, SCALE[var5]);
            float var9 = var3 * ROTATION_SIGN[var5] * var6 * ((float)Math.PI / 180);
            int n = var5;
            var2[n] = var2[n] + var9;
            int n2 = var5;
            var4[n2] = var4[n2] + var9;
            float var10 = var3 * var7;
            var2[3 + var5] = var2[3 + var5] + var10;
            var4[3 + var5] = var4[3 + var5] + var10;
            float var11 = 1.0f + var3 * var8;
            var2[6 + var5] = var2[6 + var5] * var11;
            var4[6 + var5] = var4[6 + var5] * var11;
        }
    }

    static float[] contribution(int var0) {
        return CONTRIBUTION[var0];
    }

    public static float[] lastContribution(int var0) {
        return (float[])CONTRIBUTION[var0].clone();
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_1068
 *  net.minecraft.class_1453$class_7989
 *  net.minecraft.class_8685
 */
package net.millida.mod.actions.mob.player;

import net.minecraft.class_10055;
import net.minecraft.class_1068;
import net.minecraft.class_1453;
import net.minecraft.class_8685;

public final class PlayerRenderState
extends class_10055 {
    public class_8685 skin = class_1068.method_62620();
    public boolean showCape = true;
    public boolean isSpectator;
    public float fallFlyingTimeInTicks;
    public float cameraFade = 1.0f;
    public class_1453.class_7989 parrotOnLeftShoulder;
    public class_1453.class_7989 parrotOnRightShoulder;

    public float method_64259() {
        return Math.clamp(this.fallFlyingTimeInTicks * this.fallFlyingTimeInTicks / 100.0f, 0.0f, 1.0f);
    }
}


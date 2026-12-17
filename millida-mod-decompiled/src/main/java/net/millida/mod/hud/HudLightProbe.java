/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_1944
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.overlay.LightProbe;
import net.minecraft.class_1922;
import net.minecraft.class_1944;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudLightProbe
implements LightProbe {
    private final class_2338.class_2339 at = new class_2338.class_2339();

    @Override
    public int light(int x, int y, int z) {
        class_310 client = class_310.method_1551();
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null) {
            return -1;
        }
        this.at.method_10103(x, y, z);
        class_2680 space = level.method_8320((class_2338)this.at);
        if (!space.method_26220((class_1922)level, (class_2338)this.at).method_1110() || !space.method_26227().method_15769() || space.method_26219()) {
            return -1;
        }
        this.at.method_10103(x, y - 1, z);
        class_2680 ground = level.method_8320((class_2338)this.at);
        if (ground.method_26215() || !ground.method_26170((class_1922)level, (class_2338)this.at, player.method_5864())) {
            return -1;
        }
        this.at.method_10103(x, y, z);
        return level.method_8314(class_1944.field_9282, (class_2338)this.at);
    }
}


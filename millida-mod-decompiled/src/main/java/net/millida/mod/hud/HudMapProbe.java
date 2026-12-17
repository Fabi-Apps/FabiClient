/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2680
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_310
 *  net.minecraft.class_3610
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.map.MapProbe;
import net.millida.core.hud.map.MiniMap;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2902;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudMapProbe
implements MapProbe {
    private static final int SEE_THROUGH = 48;
    private static final int MAX_DEPTH = 32;
    private static final HudMapProbe PROBE = new HudMapProbe();
    private final class_2338.class_2339 at = new class_2338.class_2339();

    private HudMapProbe() {
    }

    static void tick(class_310 client, class_746 player) {
        int world = System.identityHashCode(client.field_1687);
        MiniMap.tick(PROBE, world == 0 ? 1 : world, player.method_23317(), player.method_23321(), player.method_5705(1.0f));
    }

    @Override
    public boolean loaded(int chunkX, int chunkZ) {
        class_638 level = class_310.method_1551().field_1687;
        return level != null && level.method_8393(chunkX, chunkZ);
    }

    @Override
    public void column(int x, int z, int[] out) {
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return;
        }
        int y = level.method_8624(class_2902.class_2903.field_13202, x, z);
        for (int step = 0; step < 48; ++step) {
            this.at.method_10103(x, --y, z);
            class_2680 state = level.method_8320((class_2338)this.at);
            class_3610 fluid = state.method_26227();
            if (!fluid.method_15769()) {
                out[0] = fluid.method_15759().method_26205((class_1922)level, (class_2338)this.at).field_16011;
                out[1] = y;
                out[2] = this.depth(level, x, y, z);
                return;
            }
            int color = state.method_26205((class_1922)level, (class_2338)this.at).field_16011;
            if (color == 0) continue;
            out[0] = color;
            out[1] = y;
            out[2] = 0;
            return;
        }
    }

    private int depth(class_638 level, int x, int top, int z) {
        int depth;
        for (depth = 1; depth < 32 && !level.method_8320((class_2338)this.at.method_10103(x, top - depth, z)).method_26227().method_15769(); ++depth) {
        }
        return depth;
    }
}


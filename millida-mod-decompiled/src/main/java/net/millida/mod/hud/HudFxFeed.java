/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1937
 *  net.minecraft.class_1944
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.fx.FxGround;
import net.millida.core.hud.visual.fx.FxShots;
import net.millida.mod.hud.HudBlockLook;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudFxFeed {
    static final int NO_TINT = 0xFFFFFF;
    static final double GROUND_PROBE = 0.2;
    static final int GROUND_DEPTH = 3;
    private static final float[] UV = new float[4];

    private HudFxFeed() {
    }

    public static void tick(class_638 level, class_746 player, long now) {
        HudFxFeed.shots(level, player, now);
        HudFxFeed.ground(level);
    }

    private static void shots(class_638 level, class_746 player, long now) {
        FxShots shots = FxShots.client();
        if (!FxShots.wanted()) {
            shots.reset();
            return;
        }
        shots.begin(player.method_23317(), player.method_23320(), player.method_23321());
        for (class_1297 entity : level.method_18112()) {
            int kind = HudFxFeed.kind(entity);
            if (kind == -1) continue;
            shots.see(entity.method_5628(), kind, entity.method_23317(), entity.method_23318(), entity.method_23321(), entity.field_6012);
        }
        shots.end(now);
    }

    private static int kind(class_1297 entity) {
        String id = entity.method_5864().method_5882();
        if (id.endsWith(".arrow") || id.endsWith(".spectral_arrow")) {
            return 0;
        }
        if (id.endsWith(".trident")) {
            return 1;
        }
        if (id.endsWith(".ender_pearl")) {
            return 2;
        }
        if (id.endsWith(".snowball") || id.endsWith(".egg")) {
            return 3;
        }
        return -1;
    }

    private static void ground(class_638 level) {
        FxGround ground = FxGround.client();
        int requests = ground.size();
        for (int i = 0; i < requests; ++i) {
            int tint;
            int x = (int)Math.floor(ground.x(i));
            int z = (int)Math.floor(ground.z(i));
            class_2338 pos = new class_2338(x, (int)Math.floor(ground.y(i) - 0.2), z);
            class_2680 state = level.method_8320(pos);
            for (int depth = 0; depth < 3 && state.method_26215(); ++depth) {
                pos = new class_2338(x, pos.method_10264() - 1, z);
                state = level.method_8320(pos);
            }
            if (!state.method_26215() && HudBlockLook.sprite(state, UV)) {
                tint = HudBlockLook.tint(state, (class_1937)level, pos);
            } else {
                if (!HudBlockLook.sprite(class_2246.field_10340.method_9564(), UV)) continue;
                tint = 0xFFFFFF;
            }
            class_2338 above = new class_2338(x, pos.method_10264() + 1, z);
            int light = level.method_8314(class_1944.field_9284, above) << 20 | level.method_8314(class_1944.field_9282, above) << 4;
            ground.resolve(i, (double)pos.method_10264() + 1.0, UV[0], UV[1], UV[2], UV[3], tint & 0xFFFFFF, light);
        }
        ground.clear();
    }
}


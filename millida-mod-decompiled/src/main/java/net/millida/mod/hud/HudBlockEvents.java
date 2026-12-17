/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_1944
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350
 *  net.minecraft.class_2404
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_3486
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.world.BlockActions;
import net.millida.core.hud.visual.world.WaterDepth;
import net.millida.core.hud.visual.world.WorldGlows;
import net.millida.mod.hud.HudBlockLook;
import net.millida.mod.hud.HudChunkFade;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2404;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudBlockEvents {
    static final int NO_TINT = 0xFFFFFF;
    private static final float[] UV = new float[4];

    private HudBlockEvents() {
    }

    public static boolean broken(class_2338 pos, class_2680 state) {
        class_310 client = class_310.method_1551();
        if (!client.method_18854() || !BlockActions.breaksWanted() || state == null || state.method_26215()) {
            return false;
        }
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null || !BlockActions.near((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5, player.method_23317(), player.method_23318(), player.method_23321())) {
            return false;
        }
        if (!HudBlockLook.sprite(state, UV)) {
            return false;
        }
        BlockActions.broken(pos.method_10263(), pos.method_10264(), pos.method_10260(), UV[0], UV[1], UV[2], UV[3], HudBlockLook.tint(state, (class_1937)level, pos) & 0xFFFFFF, HudBlockEvents.light((class_1937)level, pos));
        return BlockActions.replaceBreaks();
    }

    public static void changed(class_2338 pos, class_2680 before, class_2680 after) {
        class_2680 shown;
        class_310 client = class_310.method_1551();
        if (!client.method_18854() || !BlockActions.changesWanted() || before == null || after == null) {
            return;
        }
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null || !BlockActions.near((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5, player.method_23317(), player.method_23318(), player.method_23321())) {
            return;
        }
        int what = BlockActions.kind(before.method_26204().method_63499(), HudBlockEvents.open(before), after.method_26204().method_63499(), HudBlockEvents.open(after));
        if (what == 0) {
            return;
        }
        class_2680 class_26802 = shown = what == 4 ? before : after;
        if (!HudBlockLook.sprite(shown, UV)) {
            HudBlockEvents.UV[0] = 0.0f;
            HudBlockEvents.UV[1] = 0.0f;
            HudBlockEvents.UV[2] = 0.0f;
            HudBlockEvents.UV[3] = 0.0f;
        }
        BlockActions.changed(what, pos.method_10263(), pos.method_10264(), pos.method_10260(), HudBlockLook.tint(shown, (class_1937)level, pos) & 0xFFFFFF, UV[0], UV[1], UV[2], UV[3], HudBlockEvents.light((class_1937)level, pos));
    }

    public static boolean hideCrystal() {
        return WorldGlows.hideCrystalModel();
    }

    public static int water(Object source, class_2338 pos, int rgb) {
        if (!WaterDepth.on() || !(source instanceof class_1922) || pos == null) {
            return rgb;
        }
        class_1922 level = (class_1922)source;
        class_2338.class_2339 below = new class_2338.class_2339();
        int depth = 0;
        int step = 1;
        while (step <= 12) {
            below.method_10103(pos.method_10263(), pos.method_10264() - step, pos.method_10260());
            if (!level.method_8320((class_2338)below).method_26227().method_15767(class_3486.field_15517)) break;
            depth = step++;
        }
        return WaterDepth.tint(rgb, depth);
    }

    static void tick(class_310 client) {
        HudChunkFade.tick(client);
        if (WaterDepth.refresh() && client.field_1769 != null && client.field_1687 != null) {
            HudChunkFade.rebuild(client);
        }
    }

    private static boolean open(class_2680 state) {
        return state.method_26215() || state.method_26204() instanceof class_2404;
    }

    private static int light(class_1937 level, class_2338 pos) {
        int sky = level.method_8314(class_1944.field_9284, pos);
        int block = level.method_8314(class_1944.field_9282, pos);
        class_2338.class_2339 side = new class_2338.class_2339();
        for (class_2350 direction : class_2350.values()) {
            side.method_10103(pos.method_10263() + direction.method_10148(), pos.method_10264() + direction.method_10164(), pos.method_10260() + direction.method_10165());
            sky = Math.max(sky, level.method_8314(class_1944.field_9284, (class_2338)side));
            block = Math.max(block, level.method_8314(class_1944.field_9282, (class_2338)side));
        }
        return sky << 20 | block << 4;
    }
}


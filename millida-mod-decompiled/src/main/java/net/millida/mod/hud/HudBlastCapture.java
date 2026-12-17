/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1937
 *  net.minecraft.class_1944
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 */
package net.millida.mod.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.millida.core.hud.visual.blast.BlastEffects;
import net.millida.mod.hud.HudBlockLook;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;

public final class HudBlastCapture {
    static final int REACH = 6;
    static final int MAX_STATES = 256;
    static final long RESOLVE_MS = 100L;
    static final long FORGET_MS = 3000L;
    static final int NO_TINT = 0xFFFFFF;
    private static final List<Pending> PENDING = new ArrayList<Pending>();
    private static final Random RANDOM = new Random();
    private static final float[] UV = new float[4];
    private static final int[] PICKED = new int[256];

    private HudBlastCapture() {
    }

    public static void explode(double x, double y, double z, float radius) {
        class_310 client = class_310.method_1551();
        if (!client.method_18854()) {
            return;
        }
        int pieces = BlastEffects.explode(x, y, z, radius);
        class_638 level = client.field_1687;
        if (pieces <= 0 || level == null) {
            return;
        }
        if (PENDING.size() >= 3) {
            PENDING.remove(0);
        }
        Pending pending = new Pending();
        pending.x = x;
        pending.y = y;
        pending.z = z;
        pending.radius = BlastEffects.size(radius);
        pending.pieces = pieces;
        pending.at = System.currentTimeMillis();
        pending.level = level;
        HudBlastCapture.snapshot((class_1937)level, pending);
        PENDING.add(pending);
    }

    static void snapshot(class_1937 level, Pending pending) {
        int reach = Math.max(1, Math.min(6, (int)Math.ceil(pending.radius)));
        double limit = ((double)reach + 0.5) * ((double)reach + 0.5);
        int cx = (int)Math.floor(pending.x);
        int cy = (int)Math.floor(pending.y);
        int cz = (int)Math.floor(pending.z);
        for (int dx = -reach; dx <= reach; ++dx) {
            for (int dy = -reach; dy <= reach; ++dy) {
                for (int dz = -reach; dz <= reach; ++dz) {
                    class_2338 pos;
                    class_2680 state;
                    if ((double)(dx * dx + dy * dy + dz * dz) > limit || (state = level.method_8320(pos = new class_2338(cx + dx, cy + dy, cz + dz))).method_26215() || !state.method_26227().method_15769()) continue;
                    HudBlastCapture.keep(pending, pos, state);
                }
            }
        }
    }

    private static void keep(Pending pending, class_2338 pos, class_2680 state) {
        ++pending.seen;
        if (pending.size < 256) {
            pending.positions[pending.size] = pos;
            pending.states[pending.size] = state;
            ++pending.size;
            return;
        }
        int slot = RANDOM.nextInt(pending.seen);
        if (slot < 256) {
            pending.positions[slot] = pos;
            pending.states[slot] = state;
        }
    }

    public static void frame() {
        if (PENDING.isEmpty()) {
            return;
        }
        class_638 level = class_310.method_1551().field_1687;
        long now = System.currentTimeMillis();
        for (int i = PENDING.size() - 1; i >= 0; --i) {
            Pending pending = PENDING.get(i);
            if (level == null || level != pending.level || now - pending.at >= 3000L) {
                PENDING.remove(i);
                continue;
            }
            if (now - pending.at < 100L) continue;
            PENDING.remove(i);
            HudBlastCapture.resolve((class_1937)level, pending);
        }
    }

    static void resolve(class_1937 level, Pending pending) {
        int i;
        if (pending.size == 0) {
            return;
        }
        int picked = 0;
        for (i = 0; i < pending.size; ++i) {
            if (!level.method_8320(pending.positions[i]).method_26215()) continue;
            HudBlastCapture.PICKED[picked++] = i;
        }
        if (picked == 0) {
            i = 0;
            while (i < pending.size) {
                HudBlastCapture.PICKED[picked++] = i++;
            }
        }
        for (int n = 0; n < pending.pieces; ++n) {
            int tint;
            int index = PICKED[RANDOM.nextInt(picked)];
            class_2338 pos = pending.positions[index];
            class_2680 state = pending.states[index];
            if (HudBlockLook.sprite(state, UV)) {
                tint = HudBlockLook.tint(state, level, pos);
            } else if (HudBlockLook.sprite(class_2246.field_10340.method_9564(), UV)) {
                tint = BlastEffects.fallbackTint();
            } else {
                return;
            }
            int light = level.method_8314(class_1944.field_9284, pos) << 20 | level.method_8314(class_1944.field_9282, pos) << 4;
            if (BlastEffects.chunk(pending.x, pending.y, pending.z, pending.radius, (double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5, UV[0], UV[1], UV[2], UV[3], tint & 0xFFFFFF, light)) continue;
            return;
        }
    }

    private static final class Pending {
        final class_2338[] positions = new class_2338[256];
        final class_2680[] states = new class_2680[256];
        double x;
        double y;
        double z;
        float radius;
        int pieces;
        int size;
        int seen;
        long at;
        class_1937 level;

        private Pending() {
        }
    }
}


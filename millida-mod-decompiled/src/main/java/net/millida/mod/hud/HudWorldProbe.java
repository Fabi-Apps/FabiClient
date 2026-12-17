/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1163
 *  net.minecraft.class_1297
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1922
 *  net.minecraft.class_1944
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_238
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_310
 *  net.minecraft.class_3481
 *  net.minecraft.class_3486
 *  net.minecraft.class_3609
 *  net.minecraft.class_3610
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import java.util.List;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.mod.hud.GameSoundOutput;
import net.millida.mod.hud.HudArrowOwner;
import net.millida.mod.hud.HudFoliage;
import net.minecraft.class_1163;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2902;
import net.minecraft.class_310;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3609;
import net.minecraft.class_3610;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudWorldProbe
implements WorldProbe {
    private static final int BIRCH = 8431445;
    private static final int SPRUCE = 0x619961;
    private final class_2338.class_2339 at = new class_2338.class_2339();

    @Override
    public int kind(int x, int y, int z) {
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return 0;
        }
        this.at.method_10103(x, y, z);
        class_2680 state = level.method_8320((class_2338)this.at);
        if (state.method_26215()) {
            return 0;
        }
        class_3610 fluid = state.method_26227();
        if (fluid.method_15767(class_3486.field_15517)) {
            return fluid.method_15772() instanceof class_3609 && (Boolean)fluid.method_11654((class_2769)class_3609.field_15902) != false ? 3 : 2;
        }
        if (fluid.method_15767(class_3486.field_15518)) {
            return 4;
        }
        if (state.method_26164(class_3481.field_15503)) {
            return 5;
        }
        class_2248 block = state.method_26204();
        if (block == class_2246.field_10219) {
            return 7;
        }
        if (!state.method_26220((class_1922)level, (class_2338)this.at).method_1110()) {
            return 1;
        }
        return state.method_26164(class_3481.field_20339) || block == class_2246.field_10214 || block == class_2246.field_10112 || block == class_2246.field_10313 ? 6 : 0;
    }

    @Override
    public String stepSound(int x, int y, int z) {
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return "";
        }
        class_2680 state = level.method_8320((class_2338)this.at.method_10103(x, y, z));
        return state.method_26215() ? "" : GameSoundOutput.id(state.method_26231().method_10594());
    }

    @Override
    public int skyLight(int x, int y, int z) {
        class_638 level = class_310.method_1551().field_1687;
        return level == null ? 0 : level.method_8314(class_1944.field_9284, (class_2338)this.at.method_10103(x, y, z));
    }

    @Override
    public int blockLight(int x, int y, int z) {
        class_638 level = class_310.method_1551().field_1687;
        return level == null ? 0 : level.method_8314(class_1944.field_9282, (class_2338)this.at.method_10103(x, y, z));
    }

    @Override
    public int top(int x, int z) {
        class_638 level = class_310.method_1551().field_1687;
        return level == null ? -2147483647 : level.method_8624(class_2902.class_2903.field_13197, x, z);
    }

    @Override
    public int foliage(int x, int y, int z) {
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return 0;
        }
        this.at.method_10103(x, y, z);
        class_2680 state = level.method_8320((class_2338)this.at);
        if (!state.method_26164(class_3481.field_15503)) {
            return 0;
        }
        class_2248 block = state.method_26204();
        if (block == class_2246.field_10539) {
            return 8431445;
        }
        if (block == class_2246.field_9988) {
            return 0x619961;
        }
        int own = HudFoliage.own(state, level, (class_2338)this.at);
        return own != 0 ? own : level.method_23752((class_2338)this.at, class_1163.field_5664) & 0xFFFFFF;
    }

    @Override
    public String biome(int x, int y, int z) {
        class_638 level = class_310.method_1551().field_1687;
        return level == null ? "" : HudFoliage.biome(level, (class_2338)this.at.method_10103(x, y, z));
    }

    @Override
    public boolean rainsAt(int x, int y, int z) {
        class_638 level = class_310.method_1551().field_1687;
        return level != null && level.method_8520((class_2338)this.at.method_10103(x, y, z));
    }

    @Override
    public int bodies(double x, double y, double z, double radius, double[] out) {
        class_310 client = class_310.method_1551();
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null) {
            return 0;
        }
        List near = level.method_8335((class_1297)null, new class_238(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
        int room = out.length / 5;
        int count = 0;
        for (int i = 0; i < near.size() && count < room; ++i) {
            class_1297 entity = (class_1297)near.get(i);
            if (entity.method_7325() || entity.method_5765() || entity.method_5756((class_1657)player)) continue;
            int offset = count++ * 5;
            out[offset] = entity.method_5628();
            out[offset + 1] = entity.method_23317();
            out[offset + 2] = entity.method_23318();
            out[offset + 3] = entity.method_23321();
            out[offset + 4] = entity.method_17681();
        }
        return count;
    }

    @Override
    public int things(double x, double y, double z, double radius, double[] out, String[] ids) {
        class_310 client = class_310.method_1551();
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null) {
            return 0;
        }
        List near = level.method_8335((class_1297)null, new class_238(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
        int room = Math.min(out.length / 6, ids.length);
        int count = 0;
        for (int i = 0; i < near.size() && count < room; ++i) {
            String id;
            int detail;
            int kind;
            class_1297 entity = (class_1297)near.get(i);
            if (!entity.method_5805() || entity.method_5756((class_1657)player)) continue;
            if (entity instanceof class_1542) {
                class_1799 stack = ((class_1542)entity).method_6983();
                if (stack.method_7960()) continue;
                kind = 1;
                detail = stack.method_7932().ordinal() + (stack.method_7942() ? 10 : 0);
                id = stack.method_7909().method_7876();
            } else {
                id = entity.method_5864().method_5882();
                if (!id.endsWith("end_crystal")) continue;
                kind = 2;
                detail = 0;
            }
            int offset = count * 6;
            out[offset] = kind;
            out[offset + 1] = entity.method_23317();
            out[offset + 2] = entity.method_23318();
            out[offset + 3] = entity.method_23321();
            out[offset + 4] = detail;
            out[offset + 5] = entity.method_5628();
            ids[count] = id;
            ++count;
        }
        return count;
    }

    @Override
    public String itemName(int entityId) {
        class_1297 entity;
        class_638 level = class_310.method_1551().field_1687;
        class_1297 class_12972 = entity = level == null ? null : level.method_8469(entityId);
        if (!(entity instanceof class_1542)) {
            return "";
        }
        class_1799 stack = ((class_1542)entity).method_6983();
        return stack.method_7960() ? "" : stack.method_7964().getString();
    }

    @Override
    public String blockId(int x, int y, int z) {
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return "";
        }
        class_2680 state = level.method_8320((class_2338)this.at.method_10103(x, y, z));
        return state.method_26215() ? "" : state.method_26204().method_63499();
    }

    @Override
    public int arrows(double x, double y, double z, double radius, double[] out, String[] owners) {
        class_310 client = class_310.method_1551();
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null) {
            return 0;
        }
        List near = level.method_8335((class_1297)null, new class_238(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
        int room = Math.min(out.length / 6, owners.length);
        int count = 0;
        for (int i = 0; i < near.size() && count < room; ++i) {
            int kind;
            class_1297 entity = (class_1297)near.get(i);
            if (!entity.method_5805() || entity.method_5756((class_1657)player)) continue;
            String id = entity.method_5864().method_5882();
            int n = id.endsWith("spectral_arrow") ? 1 : (id.endsWith("trident") ? 2 : (kind = id.endsWith(".arrow") ? 0 : -1));
            if (kind < 0) continue;
            int offset = count * 6;
            out[offset] = entity.method_5628();
            out[offset + 1] = entity.method_23317();
            out[offset + 2] = entity.method_23318();
            out[offset + 3] = entity.method_23321();
            out[offset + 4] = kind;
            String owner = HudArrowOwner.name(entity);
            out[offset + 5] = owner != null && owner.equals(player.method_5477().getString()) ? 1.0 : 0.0;
            owners[count] = owner;
            ++count;
        }
        return count;
    }

    @Override
    public int players(double x, double y, double z, double radius, double[] out) {
        class_310 client = class_310.method_1551();
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null) {
            return 0;
        }
        int room = out.length / 4;
        int count = 0;
        double reach = radius * radius;
        for (class_1657 other : level.method_18456()) {
            double dz;
            double dy;
            double dx;
            if (count >= room) break;
            if (other.method_7325() || other.method_5765() || other.method_5756((class_1657)player) || (dx = other.method_23317() - x) * dx + (dy = other.method_23318() - y) * dy + (dz = other.method_23321() - z) * dz > reach) continue;
            int offset = count++ * 4;
            out[offset] = other.method_5628();
            out[offset + 1] = other.method_23317();
            out[offset + 2] = other.method_23318();
            out[offset + 3] = other.method_23321();
        }
        return count;
    }
}


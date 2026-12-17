/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1132
 *  net.minecraft.class_1937
 *  net.minecraft.class_2259
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2680
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  net.minecraft.class_642
 */
package net.millida.mod.ui;

import net.millida.core.hud.map.diorama.DioramaProbe;
import net.millida.core.hud.visual.scene.WorldMemory;
import net.minecraft.class_1132;
import net.minecraft.class_1937;
import net.minecraft.class_2259;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2902;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_642;

final class DioramaWorld
implements DioramaProbe {
    private final class_2338.class_2339 at = new class_2338.class_2339();

    DioramaWorld() {
    }

    @Override
    public int world() {
        int identity = System.identityHashCode(class_310.method_1551().field_1687);
        return identity == 0 ? 1 : identity;
    }

    @Override
    public String place() {
        class_310 client = class_310.method_1551();
        class_1132 local = client.method_1576();
        if (local != null) {
            return WorldMemory.worldKey(local.method_27728().method_150());
        }
        class_642 server = client.method_1558();
        return server == null || server.field_3761 == null ? null : WorldMemory.serverKey(server.field_3761);
    }

    @Override
    public int dimension() {
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return 0;
        }
        return level.method_27983() == class_1937.field_25180 ? 1 : (level.method_27983() == class_1937.field_25181 ? 2 : 0);
    }

    @Override
    public long dayTime() {
        class_638 level = class_310.method_1551().field_1687;
        return level == null ? 6000L : level.method_8532();
    }

    @Override
    public boolean loaded(int chunkX, int chunkZ) {
        class_638 level = class_310.method_1551().field_1687;
        return level != null && level.method_8393(chunkX, chunkZ);
    }

    @Override
    public int top(int x, int z) {
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return Integer.MIN_VALUE;
        }
        int y = level.method_8624(class_2902.class_2903.field_13202, x, z) - 1;
        return y < level.method_31607() ? Integer.MIN_VALUE : y;
    }

    @Override
    public Object block(int x, int y, int z) {
        class_638 level = class_310.method_1551().field_1687;
        return level == null ? null : level.method_8320((class_2338)this.at.method_10103(x, y, z));
    }

    @Override
    public boolean air(Object state) {
        return ((class_2680)state).method_26215();
    }

    @Override
    public boolean opaque(Object state) {
        return ((class_2680)state).method_26225();
    }

    @Override
    public String name(Object state) {
        return class_2259.method_9685((class_2680)((class_2680)state));
    }
}


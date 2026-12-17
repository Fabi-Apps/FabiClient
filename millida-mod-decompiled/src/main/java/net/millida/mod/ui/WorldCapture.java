/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1132
 *  net.minecraft.class_1163
 *  net.minecraft.class_1920
 *  net.minecraft.class_1937
 *  net.minecraft.class_2259
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  net.minecraft.class_642
 *  net.minecraft.class_746
 */
package net.millida.mod.ui;

import net.millida.core.hud.visual.scene.WorldMemory;
import net.minecraft.class_1132;
import net.minecraft.class_1163;
import net.minecraft.class_1920;
import net.minecraft.class_1937;
import net.minecraft.class_2259;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_642;
import net.minecraft.class_746;

public final class WorldCapture
implements WorldMemory.Probe {
    private WorldCapture() {
    }

    public static void install() {
        WorldMemory.install(new WorldCapture());
    }

    @Override
    public WorldMemory.Spot spot() {
        String key;
        class_310 client = class_310.method_1551();
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null) {
            return null;
        }
        class_1132 local = client.method_1576();
        if (local != null) {
            key = WorldMemory.worldKey(local.method_27728().method_150());
        } else {
            class_642 server = client.method_1558();
            if (server == null || server.field_3761 == null) {
                return null;
            }
            key = WorldMemory.serverKey(server.field_3761);
        }
        int dimension = level.method_27983() == class_1937.field_25180 ? 1 : (level.method_27983() == class_1937.field_25181 ? 2 : 0);
        return new WorldMemory.Spot(key, local == null, player.method_23317(), player.method_23318(), player.method_23321(), player.method_5705(1.0f), dimension, level.method_8532(), new Sight(level));
    }

    private static final class Sight
    implements WorldMemory.Sight {
        private final class_638 level;
        private final class_2338.class_2339 at = new class_2338.class_2339();
        private final class_2338.class_2339 tinted = new class_2338.class_2339();

        Sight(class_638 level) {
            this.level = level;
        }

        @Override
        public Object block(int x, int y, int z) {
            return this.level.method_8320((class_2338)this.at.method_10103(x, y, z));
        }

        @Override
        public boolean air(Object state) {
            return ((class_2680)state).method_26215();
        }

        @Override
        public String name(Object state) {
            return class_2259.method_9685((class_2680)((class_2680)state));
        }

        @Override
        public int tint(int kind, int x, int y, int z) {
            switch (kind) {
                case 0: {
                    return class_1163.method_4962((class_1920)this.level, (class_2338)this.tinted.method_10103(x, y, z));
                }
                case 1: {
                    return class_1163.method_4966((class_1920)this.level, (class_2338)this.tinted.method_10103(x, y, z));
                }
                case 2: {
                    return class_1163.method_4961((class_1920)this.level, (class_2338)this.tinted.method_10103(x, y, z));
                }
                case 3: {
                    return class_1163.method_68163((class_1920)this.level, (class_2338)this.tinted.method_10103(x, y, z));
                }
            }
            return -1;
        }

        @Override
        public boolean opaque(Object state) {
            return ((class_2680)state).method_26225();
        }

        @Override
        public boolean fluid(Object state) {
            return !((class_2680)state).method_26227().method_15769();
        }

        @Override
        public int emission(Object state) {
            return ((class_2680)state).method_26213();
        }
    }
}


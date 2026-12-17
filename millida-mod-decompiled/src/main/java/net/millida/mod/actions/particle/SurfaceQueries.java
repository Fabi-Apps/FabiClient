/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1058
 *  net.minecraft.class_1297
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 */
package net.millida.mod.actions.particle;

import net.millida.mod.actions.compat.Mc;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.molang.MolangStruct;
import net.minecraft.class_1058;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2680;

final class SurfaceQueries {
    private SurfaceQueries() {
    }

    static void install() {
        MolangQueries.registerString("surface_particle_texture_coordinate", var0 -> new Struct(0));
        MolangQueries.registerString("surface_particle_texture_size", var0 -> new Struct(1));
        MolangQueries.registerString("surface_particle_color", var0 -> new Struct(2));
    }

    private record Struct(int kind) implements MolangQueries.Bound
    {
        @Override
        public double eval(MolangContext c) {
            return 0.0;
        }

        @Override
        public Object value(MolangContext c) {
            class_1058 sprite;
            class_1297 actor = c.actor;
            class_1937 level = actor == null ? null : actor.method_73183();
            class_2338 pos = null;
            class_2680 state = null;
            if (level != null && (state = level.method_8320(pos = class_2338.method_49637((double)actor.method_23317(), (double)(actor.method_23318() - 0.2), (double)actor.method_23321()))).method_26215()) {
                pos = pos.method_10074();
                state = level.method_8320(pos);
            }
            MolangStruct s = new MolangStruct();
            if (this.kind == 2) {
                float[] rgb = Struct.color(state, level, pos);
                return s.put("r", rgb[0]).put("g", rgb[1]).put("b", rgb[2]).put("a", 1.0);
            }
            class_1058 class_10582 = sprite = state != null && !state.method_26215() ? Mc.particleSprite(state) : null;
            if (sprite == null) {
                return s.put("u", 0.0).put("v", 0.0);
            }
            return this.kind == 0 ? s.put("u", sprite.method_4594()).put("v", sprite.method_4593()) : s.put("u", sprite.method_4577() - sprite.method_4594()).put("v", sprite.method_4575() - sprite.method_4593());
        }

        private static float[] color(class_2680 state, class_1937 level, class_2338 pos) {
            if (state != null && level != null && pos != null) {
                int col = Mc.terrainTint(state, level, pos);
                if (col != -1) {
                    return new float[]{(float)(col >> 16 & 0xFF) / 255.0f, (float)(col >> 8 & 0xFF) / 255.0f, (float)(col & 0xFF) / 255.0f};
                }
                return new float[]{1.0f, 1.0f, 1.0f};
            }
            return new float[]{1.0f, 1.0f, 1.0f};
        }
    }
}


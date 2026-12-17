/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10889
 *  net.minecraft.class_11515
 *  net.minecraft.class_1920
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350
 *  net.minecraft.class_2404
 *  net.minecraft.class_2464
 *  net.minecraft.class_2680
 *  net.minecraft.class_287
 *  net.minecraft.class_290
 *  net.minecraft.class_310
 *  net.minecraft.class_3610
 *  net.minecraft.class_4587
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 *  net.minecraft.class_4696
 *  net.minecraft.class_5819
 *  net.minecraft.class_776
 *  net.minecraft.class_778
 *  net.minecraft.class_9799
 *  net.minecraft.class_9801
 */
package net.millida.mod.ui;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.SceneLight;
import net.millida.mod.ui.LitConsumer;
import net.millida.mod.ui.SceneLevel;
import net.minecraft.class_10889;
import net.minecraft.class_11515;
import net.minecraft.class_1920;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2404;
import net.minecraft.class_2464;
import net.minecraft.class_2680;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_4696;
import net.minecraft.class_5819;
import net.minecraft.class_776;
import net.minecraft.class_778;
import net.minecraft.class_9799;
import net.minecraft.class_9801;

final class SceneMesher {
    private static final int START_BYTES = 0x100000;
    private static final int GLOW_PER_LEVEL = 9;

    private SceneMesher() {
    }

    static Meshes build(BlockScene scene, class_2680[] states) {
        int[] emission = new int[states.length];
        boolean[] opaque = new boolean[states.length];
        for (int i = 0; i < states.length; ++i) {
            emission[i] = states[i].method_26213();
            opaque[i] = states[i].method_26225();
        }
        SceneLight light = SceneLight.compute(scene, emission, opaque);
        SceneLevel level = new SceneLevel(scene, states);
        level.light(light);
        class_9799 solidBytes = new class_9799(0x100000);
        class_9799 clearBytes = new class_9799(0x100000);
        try {
            LitConsumer solid = new LitConsumer(new class_287(solidBytes, VertexFormat.class_5596.field_27382, class_290.field_1590), light);
            LitConsumer clear = new LitConsumer(new class_287(clearBytes, VertexFormat.class_5596.field_27382, class_290.field_1590), light);
            SceneMesher.tessellate(scene, states, level, solid, clear);
            Meshes meshes = new Meshes(solidBytes, clearBytes);
            meshes.solid = solid.written() > 0 ? solid.build() : null;
            meshes.clear = clear.written() > 0 ? clear.build() : null;
            return meshes;
        }
        catch (RuntimeException broken) {
            solidBytes.close();
            clearBytes.close();
            throw broken;
        }
    }

    private static void tessellate(BlockScene scene, class_2680[] states, SceneLevel level, LitConsumer solid, LitConsumer clear) {
        class_776 dispatcher = class_310.method_1551().method_1541();
        class_778 models = dispatcher.method_3350();
        class_4587 pose = new class_4587();
        class_5819 random = class_5819.method_43047();
        ArrayList parts = new ArrayList();
        class_2338.class_2339 pos = new class_2338.class_2339();
        for (int y = 0; y < scene.height; ++y) {
            for (int z = 0; z < scene.depth; ++z) {
                for (int x = 0; x < scene.width; ++x) {
                    LitConsumer out;
                    class_2680 state;
                    int id = scene.cell(x, y, z);
                    if (id == 0 || (state = states[id]).method_26215() || SceneMesher.buried(scene, states, x, y, z)) continue;
                    pos.method_10103(x, y, z);
                    int glow = state.method_26213() * 9;
                    class_3610 fluid = state.method_26227();
                    int sway = scene.swayKey(id, x, y, z);
                    if (!fluid.method_15769() && (state.method_26204() instanceof class_2404 || scene.wet(id))) {
                        out = SceneMesher.translucent(class_4696.method_23680((class_3610)fluid)) ? clear : solid;
                        out.begin(x & 0xFFFFFFF0, y & 0xFFFFFFF0, z & 0xFFFFFFF0, glow, 0);
                        dispatcher.method_3352((class_2338)pos, (class_1920)level, (class_4588)out, state, fluid);
                        out.finish();
                    }
                    if (state.method_26217() != class_2464.field_11458) continue;
                    parts.clear();
                    random.method_43052(state.method_26190((class_2338)pos));
                    dispatcher.method_3349(state).method_68513(random, parts);
                    if (parts.isEmpty()) continue;
                    out = SceneMesher.translucent(class_4696.method_23679((class_2680)state)) ? clear : solid;
                    out.begin(0.0f, 0.0f, 0.0f, glow, sway);
                    pose.method_22903();
                    pose.method_46416((float)x, (float)y, (float)z);
                    if (state.method_26213() == 0 && ((class_10889)parts.get(0)).comp_3751()) {
                        models.method_3361((class_1920)level, parts, state, (class_2338)pos, pose, (class_4588)out, true, class_4608.field_21444);
                    } else {
                        models.method_3373((class_1920)level, parts, state, (class_2338)pos, pose, (class_4588)out, true, class_4608.field_21444);
                    }
                    pose.method_22909();
                    out.finish();
                }
            }
        }
    }

    private static boolean buried(BlockScene scene, class_2680[] states, int x, int y, int z) {
        if (!states[scene.cell(x, y, z)].method_26216()) {
            return false;
        }
        for (class_2350 side : class_2350.values()) {
            int nz;
            int ny;
            int nx = x + side.method_10148();
            if (!scene.inside(nx, ny = y + side.method_10164(), nz = z + side.method_10165()) || states[scene.cell(nx, ny, nz)].method_26216()) continue;
            return false;
        }
        return true;
    }

    private static boolean translucent(class_11515 layer) {
        return layer == class_11515.field_60926 || layer == class_11515.field_60927;
    }

    static final class Meshes
    implements AutoCloseable {
        private final class_9799 solidBytes;
        private final class_9799 clearBytes;
        class_9801 solid;
        class_9801 clear;

        Meshes(class_9799 solidBytes, class_9799 clearBytes) {
            this.solidBytes = solidBytes;
            this.clearBytes = clearBytes;
        }

        @Override
        public void close() {
            if (this.solid != null) {
                this.solid.close();
            }
            if (this.clear != null) {
                this.clear.close();
            }
            this.solidBytes.close();
            this.clearBytes.close();
        }
    }
}


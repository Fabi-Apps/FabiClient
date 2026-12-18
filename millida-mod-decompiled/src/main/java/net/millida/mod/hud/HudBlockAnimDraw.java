/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1058
 *  net.minecraft.class_1087
 *  net.minecraft.class_10889
 *  net.minecraft.class_11659
 *  net.minecraft.class_11791
 *  net.minecraft.class_1920
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_3610
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_4696
 *  net.minecraft.class_5819
 *  net.minecraft.class_638
 *  net.minecraft.class_777
 *  org.joml.Vector3fc
 */
package net.millida.mod.hud;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.visual.blocks.BlockSplit;
import net.minecraft.class_1058;
import net.minecraft.class_1087;
import net.minecraft.class_10889;
import net.minecraft.class_11659;
import net.minecraft.class_11791;
import net.minecraft.class_1920;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_4696;
import net.minecraft.class_5819;
import net.minecraft.class_638;
import net.minecraft.class_777;
import org.joml.Vector3fc;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudBlockAnimDraw {
    public static final boolean SUPPORTED = true;
    public static final boolean PARTS = true;
    private static final class_2350[] SIDES = new class_2350[]{null, class_2350.field_11033, class_2350.field_11036, class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034};

    private HudBlockAnimDraw() {
    }

    public static float[] look(class_4184 camera) {
        Vector3fc forward = camera.method_19335();
        return new float[]{forward.x(), forward.y(), forward.z()};
    }

    public static void whole(class_4587 pose, class_11659 collector, class_638 level, class_2338 pos, class_2680 state) {
        Neighboured block = new Neighboured(level);
        block.field_62245 = pos;
        block.field_62246 = pos;
        block.field_62247 = state;
        block.field_62248 = level.method_23753(pos);
        block.field_62249 = level;
        collector.method_73485(pose, (class_11791)block);
    }

    public static float[] centroids(class_2680 state, class_2338 pos) {
        List<class_10889> parts = HudBlockAnimDraw.parts(state, pos);
        ArrayList<Float> points = new ArrayList<Float>();
        for (class_10889 part : parts) {
            for (class_2350 side : SIDES) {
                for (class_777 quad : part.method_68509(side)) {
                    float[] center = HudBlockAnimDraw.center(quad);
                    points.add(Float.valueOf(center[0]));
                    points.add(Float.valueOf(center[1]));
                    points.add(Float.valueOf(center[2]));
                }
            }
        }
        float[] out = new float[points.size()];
        for (int i = 0; i < out.length; ++i) {
            out[i] = ((Float)points.get(i)).floatValue();
        }
        return out;
    }

    public static void part(class_4587 pose, class_11659 collector, class_638 level, class_2338 pos, class_2680 state, BlockSplit split, int group) {
        ArrayList<Picked> picked = new ArrayList<Picked>();
        for (class_10889 part : HudBlockAnimDraw.parts(state, pos)) {
            picked.add(new Picked(part, split, group));
        }
        Neighboured world = new Neighboured(level);
        world.field_62245 = pos;
        world.field_62246 = pos;
        world.field_62247 = state;
        world.field_62248 = level.method_23753(pos);
        world.field_62249 = level;
        collector.method_73483(pose, class_4696.method_29359((class_2680)state), (last, consumer) -> {
            class_4587 stack = new class_4587();
            stack.method_23760().method_66521(last);
            class_310.method_1551().method_1541().method_3350().method_3374((class_1920)world, (List)picked, world.field_62247, world.field_62246, stack, consumer, false, class_4608.field_21444);
        });
    }

    private static List<class_10889> parts(class_2680 state, class_2338 pos) {
        class_1087 model = class_310.method_1551().method_1541().method_3349(state);
        return model.method_68512(class_5819.method_43049((long)state.method_26190(pos)));
    }

    private static float[] center(class_777 quad) {
        float[] sum = new float[3];
        for (int i = 0; i < 4; ++i) {
            Vector3fc corner = quad.method_76648(i);
            sum[0] = sum[0] + corner.x() * 0.25f;
            sum[1] = sum[1] + corner.y() * 0.25f;
            sum[2] = sum[2] + corner.z() * 0.25f;
        }
        return sum;
    }

    private static final class Neighboured
    extends class_11791 {
        private final class_638 world;

        Neighboured(class_638 world) {
            this.world = world;
        }

        public class_2680 method_8320(class_2338 at) {
            return at.equals((Object)this.field_62246) ? this.field_62247 : this.world.method_8320(at);
        }

        public class_3610 method_8316(class_2338 at) {
            return at.equals((Object)this.field_62246) ? this.field_62247.method_26227() : this.world.method_8316(at);
        }
    }

    private static final class Picked
    implements class_10889 {
        private final class_10889 source;
        private final BlockSplit split;
        private final int group;

        Picked(class_10889 source, BlockSplit split, int group) {
            this.source = source;
            this.split = split;
            this.group = group;
        }

        public List<class_777> method_68509(class_2350 side) {
            List all = this.source.method_68509(side);
            ArrayList<class_777> out = new ArrayList<class_777>(all.size());
            for (Object quadIter : all) {
                class_777 quad = (class_777)quadIter;
                float[] center = HudBlockAnimDraw.center(quad);
                if (this.split.group(center[0], center[1], center[2]) != this.group) continue;
                out.add(quad);
            }
            return out;
        }

        public boolean comp_3751() {
            return this.source.comp_3751();
        }

        public class_1058 comp_3752() {
            return this.source.comp_3752();
        }
    }
}

